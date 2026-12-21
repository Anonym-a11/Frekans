package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MoodArabesk
import com.example.ui.theme.MoodClassic
import com.example.ui.theme.MoodElectronic
import com.example.ui.theme.MoodJazz
import com.example.ui.theme.MoodNews
import com.example.ui.theme.MoodNostalgia
import com.example.ui.theme.MoodPop
import com.example.ui.theme.MoodRock
import com.example.ui.theme.MoodSlow
import com.example.ui.theme.MoodTurku

data class RadioStation(
    val id: String,
    val name: String,
    val streamUrl: String,
    val faviconUrl: String,
    val tags: List<String>,
    val country: String,
    val countryCode: String,
    val state: String,
    val language: String,
    val bitrate: Int,
    val codec: String,
    val votes: Int,
    val clickCount: Int,
    val isCustom: Boolean = false
) {
    val primaryGenre: String
        get() = tags.firstOrNull()
            ?.replaceFirstChar { it.uppercase() }
            ?: if (isCustom) "Özel Yayın" else "Canlı Radyo"

    val technicalBadge: String
        get() = buildString {
            if (codec.isNotBlank()) append(codec.uppercase())
            if (bitrate > 0) {
                if (isNotEmpty()) append(" · ")
                append("${bitrate}k")
            }
            if (isEmpty()) append("CANLI")
        }

    val subtitleLocation: String
        get() = listOf(state, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
            .ifBlank { if (isCustom) "Özel Bağlantı" else "Canlı Yayın" }

    // Deterministic aesthetic FM frequency label for the analog tuner dial (87.5–108.0)
    val dialFrequencyLabel: String
        get() {
            val hash = kotlin.math.abs(id.hashCode())
            val tenths = 875 + (hash % 205) // 87.5 to 107.9
            val whole = tenths / 10
            val decimal = tenths % 10
            return "$whole.$decimal"
        }
}

enum class RadioGenre(
    val id: String,
    val displayName: String,
    val apiTag: String,
    val tint: Color
) {
    ALL("all", "Tümü", "", MoodPop),
    POP("pop", "Pop", "pop", MoodPop),
    NEWS("news", "Haber", "news", MoodNews),
    ROCK("rock", "Rock", "rock", MoodRock),
    ARABESK("arabesk", "Arabesk", "arabesk", MoodArabesk),
    TURKU("turku", "Türkü", "folk", MoodTurku),
    SLOW("slow", "Slow", "slow", MoodSlow),
    NOSTALGIA("nostalgia", "Nostalji", "80s", MoodNostalgia),
    JAZZ("jazz", "Caz", "jazz", MoodJazz),
    CLASSIC("classic", "Klasik", "classical", MoodClassic),
    ELECTRONIC("electronic", "Elektronik", "electronic", MoodElectronic),
}

enum class BrowseRegion(val label: String, val countryCode: String?) {
    TURKEY("Türkiye", "TR"),
    WORLD("Dünya", null)
}

enum class BrowseSort(val label: String, val apiOrder: String) {
    POPULAR("Popüler", "clickcount"),
    VOTES("En Sevilen", "votes"),
    QUALITY("Yüksek Kalite", "bitrate")
}

sealed interface StationListState {
    data object Loading : StationListState
    data class Success(val stations: List<RadioStation>) : StationListState
    data class Error(val message: String) : StationListState
}

enum class PlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR
}

data class PlaybackUiState(
    val currentStation: RadioStation? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val nowPlayingTitle: String? = null,
    val errorMessage: String? = null,
    val volume: Float = 0.8f,
    val sleepTimerRemainingSeconds: Int? = null
)
