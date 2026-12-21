package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.RadioStation

@Entity(tableName = "saved_stations")
data class SavedStationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val streamUrl: String,
    val faviconUrl: String,
    val tagsCsv: String,
    val country: String,
    val countryCode: String,
    val state: String,
    val language: String,
    val bitrate: Int,
    val codec: String,
    val votes: Int,
    val clickCount: Int,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): RadioStation = RadioStation(
        id = id,
        name = name,
        streamUrl = streamUrl,
        faviconUrl = faviconUrl,
        tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        country = country,
        countryCode = countryCode,
        state = state,
        language = language,
        bitrate = bitrate,
        codec = codec,
        votes = votes,
        clickCount = clickCount,
        isCustom = isCustom
    )

    companion object {
        fun fromDomain(
            station: RadioStation,
            isFavorite: Boolean,
            lastPlayedAt: Long,
            addedAt: Long = System.currentTimeMillis()
        ): SavedStationEntity = SavedStationEntity(
            id = station.id,
            name = station.name,
            streamUrl = station.streamUrl,
            faviconUrl = station.faviconUrl,
            tagsCsv = station.tags.joinToString(","),
            country = station.country,
            countryCode = station.countryCode,
            state = station.state,
            language = station.language,
            bitrate = station.bitrate,
            codec = station.codec,
            votes = station.votes,
            clickCount = station.clickCount,
            isFavorite = isFavorite,
            isCustom = station.isCustom,
            lastPlayedAt = lastPlayedAt,
            addedAt = addedAt
        )
    }
}
