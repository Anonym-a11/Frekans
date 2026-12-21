package com.example.data

import com.example.data.local.AppSettings
import com.example.data.local.SavedStationEntity
import com.example.data.local.StationDao
import com.example.data.local.UserPreferences
import com.example.data.remote.RadioNetworkClient
import com.example.data.remote.RadioStationDto
import com.example.model.BrowseRegion
import com.example.model.BrowseSort
import com.example.model.RadioGenre
import com.example.model.RadioStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class RadioRepository(
    private val stationDao: StationDao,
    private val userPreferences: UserPreferences
) {
    val favorites: Flow<List<RadioStation>> = stationDao.observeFavorites()
        .map { list -> list.map { it.toDomain() } }

    val favoriteIds: Flow<Set<String>> = stationDao.observeFavoriteIds()
        .map { it.toSet() }

    val recentHistory: Flow<List<RadioStation>> = stationDao.observeRecentHistory()
        .map { list -> list.map { it.toDomain() } }

    val customStations: Flow<List<RadioStation>> = stationDao.observeCustomStations()
        .map { list -> list.map { it.toDomain() } }

    val settings: Flow<AppSettings> = userPreferences.settings

    suspend fun fetchStations(
        query: String = "",
        region: BrowseRegion = BrowseRegion.TURKEY,
        genre: RadioGenre = RadioGenre.ALL,
        sort: BrowseSort = BrowseSort.POPULAR,
        highQualityOnly: Boolean = false,
        limit: Int = 60
    ): Result<List<RadioStation>> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmedQuery = query.trim().ifBlank { null }
            val tag = genre.apiTag.ifBlank { null }

            val raw = RadioNetworkClient.executeWithFallback { api ->
                api.searchStations(
                    name = trimmedQuery,
                    countryCode = region.countryCode,
                    tag = tag,
                    order = sort.apiOrder,
                    reverse = true,
                    hideBroken = true,
                    limit = limit
                )
            }

            raw.mapNotNull { it.toDomainOrNull() }
                .distinctBy { it.streamUrl.lowercase() }
                .filter { if (highQualityOnly) it.bitrate >= 128 || it.bitrate == 0 else true }
                .sortedWith(
                    compareByDescending<RadioStation> { it.streamUrl.startsWith("https://") }
                        .thenByDescending {
                            when (sort) {
                                BrowseSort.POPULAR -> it.clickCount
                                BrowseSort.VOTES -> it.votes
                                BrowseSort.QUALITY -> it.bitrate
                            }
                        }
                )
        }
    }

    suspend fun toggleFavorite(station: RadioStation): Boolean = withContext(Dispatchers.IO) {
        val existing = stationDao.getById(station.id)
        if (existing != null) {
            val newStatus = !existing.isFavorite
            stationDao.updateFavoriteStatus(
                id = station.id,
                isFavorite = newStatus,
                addedAt = System.currentTimeMillis()
            )
            newStatus
        } else {
            stationDao.upsert(
                SavedStationEntity.fromDomain(
                    station = station,
                    isFavorite = true,
                    lastPlayedAt = 0L
                )
            )
            true
        }
    }

    suspend fun recordPlayed(station: RadioStation) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = stationDao.getById(station.id)
        if (existing != null) {
            stationDao.updateLastPlayed(station.id, now)
        } else {
            stationDao.upsert(
                SavedStationEntity.fromDomain(
                    station = station,
                    isFavorite = false,
                    lastPlayedAt = now
                )
            )
        }

        if (!station.isCustom) {
            runCatching {
                RadioNetworkClient.executeWithFallback { it.reportStationClick(station.id) }
            }
        }
    }

    suspend fun addCustomStation(
        name: String,
        streamUrl: String,
        genre: String
    ): RadioStation = withContext(Dispatchers.IO) {
        val cleanGenre = genre.trim().ifBlank { "Özel Yayın" }
        val station = RadioStation(
            id = "custom_${UUID.randomUUID()}",
            name = name.trim(),
            streamUrl = streamUrl.trim(),
            faviconUrl = "",
            tags = listOf(cleanGenre),
            country = "Özel",
            countryCode = "",
            state = "",
            language = "tr",
            bitrate = 0,
            codec = when {
                streamUrl.contains(".m3u8", ignoreCase = true) -> "HLS"
                streamUrl.contains(".aac", ignoreCase = true) -> "AAC"
                else -> "CANLI"
            },
            votes = 0,
            clickCount = 0,
            isCustom = true
        )
        stationDao.upsert(
            SavedStationEntity.fromDomain(
                station = station,
                isFavorite = true,
                lastPlayedAt = 0L
            )
        )
        station
    }

    suspend fun deleteCustomStation(stationId: String) = withContext(Dispatchers.IO) {
        stationDao.deleteCustomStation(stationId)
    }

    suspend fun setHighQualityOnly(enabled: Boolean) {
        userPreferences.setHighQualityOnly(enabled)
    }

    suspend fun setDefaultRegion(region: BrowseRegion) {
        userPreferences.setDefaultRegion(region)
    }

    suspend fun saveLocalAccount(email: String, displayName: String) {
        userPreferences.saveLocalAccount(email, displayName)
    }

    suspend fun signOutLocalAccount() {
        userPreferences.signOutLocalAccount()
    }

    private fun RadioStationDto.toDomainOrNull(): RadioStation? {
        val cleanName = name.trim().replace(Regex("\\s+"), " ")
        val resolvedUrl = urlResolved.ifBlank { url }.trim()
        if (cleanName.isBlank() || resolvedUrl.isBlank()) return null
        if (!resolvedUrl.startsWith("http://") && !resolvedUrl.startsWith("https://")) return null
        // Skip playlist container files ExoPlayer doesn't directly parse reliably as single audio stream
        val lower = resolvedUrl.lowercase()
        if (lower.endsWith(".pls") || lower.endsWith(".asx") || lower.endsWith(".ram")) return null

        val parsedTags = tags
            .split(",")
            .map { it.trim() }
            .filter { it.length in 2..24 }
            .distinct()
            .take(4)

        return RadioStation(
            id = stationUuid.ifBlank { resolvedUrl.hashCode().toString() },
            name = cleanName,
            streamUrl = resolvedUrl,
            faviconUrl = favicon.trim().takeIf {
                it.startsWith("https://") || it.startsWith("http://")
            }.orEmpty(),
            tags = parsedTags,
            country = country.trim(),
            countryCode = countryCode.trim().uppercase(),
            state = state.trim(),
            language = language.trim(),
            bitrate = bitrate.coerceAtLeast(0),
            codec = codec.trim(),
            votes = votes.coerceAtLeast(0),
            clickCount = clickCount.coerceAtLeast(0),
            isCustom = false
        )
    }
}
