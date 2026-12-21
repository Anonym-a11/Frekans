package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RadioRepository
import com.example.data.ai.AiAssistantRepository
import com.example.data.ai.AssistantMessage
import com.example.data.ai.GeminiAiAssistantRepository
import com.example.data.ai.MessageSender
import com.example.data.local.AppSettings
import com.example.data.local.FrekansDatabase
import com.example.data.local.UserPreferences
import com.example.model.BrowseRegion
import com.example.model.BrowseSort
import com.example.model.PlaybackUiState
import com.example.model.RadioGenre
import com.example.model.RadioStation
import com.example.model.StationListState
import com.example.player.RadioPlayerManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class RadioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FrekansDatabase.getInstance(application)
    private val preferences = UserPreferences(application)
    private val repository = RadioRepository(database.stationDao(), preferences)
    private val playerManager = RadioPlayerManager(application)
    private val aiAssistant: AiAssistantRepository = GeminiAiAssistantRepository()

    val isAssistantPlaceholder: Boolean = aiAssistant.isUsingPlaceholder

    val playbackState: StateFlow<PlaybackUiState> = playerManager.state

    val favorites: StateFlow<List<RadioStation>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val recentHistory: StateFlow<List<RadioStation>> = repository.recentHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customStations: StateFlow<List<RadioStation>> = repository.customStations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    private val _isSettingsLoaded = MutableStateFlow(false)
    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded.asStateFlow()

    // Discover screen state
    private val _selectedHomeGenre = MutableStateFlow(RadioGenre.ALL)
    val selectedHomeGenre: StateFlow<RadioGenre> = _selectedHomeGenre.asStateFlow()

    private val _discoverState = MutableStateFlow<StationListState>(StationListState.Loading)
    val discoverState: StateFlow<StationListState> = _discoverState.asStateFlow()

    // Browse/Search screen state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _browseRegion = MutableStateFlow(BrowseRegion.TURKEY)
    val browseRegion: StateFlow<BrowseRegion> = _browseRegion.asStateFlow()

    private val _browseSort = MutableStateFlow(BrowseSort.POPULAR)
    val browseSort: StateFlow<BrowseSort> = _browseSort.asStateFlow()

    private val _browseGenre = MutableStateFlow(RadioGenre.ALL)
    val browseGenre: StateFlow<RadioGenre> = _browseGenre.asStateFlow()

    private val _browseState = MutableStateFlow<StationListState>(StationListState.Loading)
    val browseState: StateFlow<StationListState> = _browseState.asStateFlow()

    // Assistant screen state
    private val _assistantMessages = MutableStateFlow<List<AssistantMessage>>(emptyList())
    val assistantMessages: StateFlow<List<AssistantMessage>> = _assistantMessages.asStateFlow()

    private val _assistantQuickReplies = MutableStateFlow<List<String>>(emptyList())
    val assistantQuickReplies: StateFlow<List<String>> = _assistantQuickReplies.asStateFlow()

    private val _isAssistantThinking = MutableStateFlow(false)
    val isAssistantThinking: StateFlow<Boolean> = _isAssistantThinking.asStateFlow()

    // Active station queue for next/previous tuning and analog dial
    private val _activeQueue = MutableStateFlow<List<RadioStation>>(emptyList())
    val activeQueue: StateFlow<List<RadioStation>> = _activeQueue.asStateFlow()

    private var discoverJob: Job? = null
    private var browseJob: Job? = null
    private var searchDebounceJob: Job? = null

    init {
        viewModelScope.launch {
            val savedSettings = runCatching {
                kotlinx.coroutines.withTimeoutOrNull(1_500L) {
                    repository.settings.first()
                }
            }.getOrNull() ?: AppSettings()
            _browseRegion.value = savedSettings.defaultRegion
            _isSettingsLoaded.value = true
            restartAssistant(savedSettings.userName)
            loadDiscoverStations(savedSettings.highQualityOnly)
            loadBrowseStations(savedSettings.highQualityOnly)
        }
    }

    // --- Local Simulated Email Registration ---
    fun registerLocalAccount(email: String, displayName: String) {
        viewModelScope.launch {
            repository.saveLocalAccount(email, displayName)
            restartAssistant(displayName)
        }
    }

    fun signOutLocalAccount() {
        viewModelScope.launch {
            repository.signOutLocalAccount()
            _assistantMessages.value = emptyList()
            _assistantQuickReplies.value = emptyList()
        }
    }

    // --- AI Assistant ---
    fun restartAssistant(nameOverride: String? = null) {
        val name = nameOverride ?: settings.value.userName
        val greeting = aiAssistant.createGreeting(name)
        _assistantMessages.value = listOf(
            AssistantMessage(
                id = UUID.randomUUID().toString(),
                sender = MessageSender.ASSISTANT,
                text = greeting.replyText
            )
        )
        _assistantQuickReplies.value = greeting.quickReplies
        _isAssistantThinking.value = false
    }

    fun sendAssistantMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank() || _isAssistantThinking.value) return

        val previousHistory = _assistantMessages.value
        val userMessage = AssistantMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.USER,
            text = trimmed
        )
        _assistantMessages.value = previousHistory + userMessage
        _assistantQuickReplies.value = emptyList()
        _isAssistantThinking.value = true

        viewModelScope.launch {
            val pool = when (val state = _discoverState.value) {
                is StationListState.Success -> state.stations
                else -> recentHistory.value + favorites.value
            }

            try {
                val result = aiAssistant.respond(
                    userName = settings.value.userName,
                    history = previousHistory.filter { !it.isError },
                    userInput = trimmed,
                    availableStations = pool,
                    resolveStationByGenre = { genre ->
                        val regional = repository.fetchStations(
                            region = settings.value.defaultRegion,
                            genre = genre,
                            sort = BrowseSort.POPULAR,
                            highQualityOnly = settings.value.highQualityOnly,
                            limit = 15
                        ).getOrNull().orEmpty()
                        val matched = if (regional.isNotEmpty()) {
                            regional
                        } else {
                            repository.fetchStations(
                                region = BrowseRegion.WORLD,
                                genre = genre,
                                sort = BrowseSort.POPULAR,
                                highQualityOnly = settings.value.highQualityOnly,
                                limit = 15
                            ).getOrNull().orEmpty()
                        }
                        matched.firstOrNull() ?: pool.firstOrNull()
                    }
                )

                if (result.quickReplies.size >= 5 && result.recommendedStation == null) {
                    _assistantMessages.value = listOf(
                        AssistantMessage(
                            id = UUID.randomUUID().toString(),
                            sender = MessageSender.ASSISTANT,
                            text = result.replyText
                        )
                    )
                } else {
                    _assistantMessages.value = _assistantMessages.value + AssistantMessage(
                        id = UUID.randomUUID().toString(),
                        sender = MessageSender.ASSISTANT,
                        text = result.replyText,
                        suggestedStation = result.recommendedStation,
                        suggestionReason = result.recommendationReason,
                        suggestedGenre = result.recommendedGenre
                    )
                }
                _assistantQuickReplies.value = result.quickReplies
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _assistantMessages.value = _assistantMessages.value + AssistantMessage(
                    id = UUID.randomUUID().toString(),
                    sender = MessageSender.ASSISTANT,
                    text = e.message ?: "Yapay zeka yanıtı alınamadı. Lütfen tekrar dene.",
                    isError = true
                )
                _assistantQuickReplies.value = listOf("Yeniden başla")
            } finally {
                _isAssistantThinking.value = false
            }
        }
    }

    // --- Discovery & Browse ---
    fun selectHomeGenre(genre: RadioGenre) {
        if (_selectedHomeGenre.value == genre && _discoverState.value is StationListState.Success) return
        _selectedHomeGenre.value = genre
        loadDiscoverStations()
    }

    fun loadDiscoverStations(highQualityOverride: Boolean? = null) {
        discoverJob?.cancel()
        discoverJob = viewModelScope.launch {
            _discoverState.value = StationListState.Loading
            val highQuality = highQualityOverride ?: settings.value.highQualityOnly
            val result = repository.fetchStations(
                region = settings.value.defaultRegion,
                genre = _selectedHomeGenre.value,
                sort = BrowseSort.POPULAR,
                highQualityOnly = highQuality,
                limit = 50
            )
            result.onSuccess { stations ->
                _discoverState.value = StationListState.Success(stations)
                if (_activeQueue.value.isEmpty() && stations.isNotEmpty()) {
                    _activeQueue.value = stations
                }
            }.onFailure { err ->
                _discoverState.value = StationListState.Error(
                    err.localizedMessage ?: "İstasyonlar yüklenemedi."
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(380)
            loadBrowseStations()
        }
    }

    fun selectBrowseRegion(region: BrowseRegion) {
        _browseRegion.value = region
        loadBrowseStations()
    }

    fun selectBrowseSort(sort: BrowseSort) {
        _browseSort.value = sort
        loadBrowseStations()
    }

    fun selectBrowseGenre(genre: RadioGenre) {
        _browseGenre.value = genre
        loadBrowseStations()
    }

    fun loadBrowseStations(highQualityOverride: Boolean? = null) {
        browseJob?.cancel()
        browseJob = viewModelScope.launch {
            _browseState.value = StationListState.Loading
            val highQuality = highQualityOverride ?: settings.value.highQualityOnly
            val result = repository.fetchStations(
                query = _searchQuery.value,
                region = _browseRegion.value,
                genre = _browseGenre.value,
                sort = _browseSort.value,
                highQualityOnly = highQuality,
                limit = 60
            )
            result.onSuccess { stations ->
                _browseState.value = StationListState.Success(stations)
            }.onFailure { err ->
                _browseState.value = StationListState.Error(
                    err.localizedMessage ?: "Arama sırasında hata oluştu."
                )
            }
        }
    }

    fun playStation(station: RadioStation, queue: List<RadioStation>? = null) {
        if (!queue.isNullOrEmpty()) {
            _activeQueue.value = queue
        } else if (_activeQueue.value.none { it.id == station.id }) {
            _activeQueue.value = listOf(station) + _activeQueue.value
        }
        playerManager.playStation(station)
        viewModelScope.launch {
            repository.recordPlayed(station)
        }
    }

    fun playRandomStation() {
        val pool = when (val state = _discoverState.value) {
            is StationListState.Success -> state.stations
            else -> favorites.value + recentHistory.value
        }
        if (pool.isNotEmpty()) {
            val currentId = playbackState.value.currentStation?.id
            val candidates = pool.filter { it.id != currentId }.ifEmpty { pool }
            val picked = candidates.random()
            playStation(picked, pool)
        }
    }

    fun resumeLastOrFirst() {
        val current = playbackState.value.currentStation
        if (current != null) {
            playerManager.togglePlayPause()
            return
        }
        val last = recentHistory.value.firstOrNull()
        if (last != null) {
            playStation(last)
        } else {
            playRandomStation()
        }
    }

    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }

    fun retryPlayback() {
        playerManager.retry()
    }

    fun playNext() {
        val queue = _activeQueue.value
        if (queue.isEmpty()) return
        val currentId = playbackState.value.currentStation?.id
        val index = queue.indexOfFirst { it.id == currentId }
        val nextIndex = if (index < 0) 0 else (index + 1) % queue.size
        playStation(queue[nextIndex])
    }

    fun playPrevious() {
        val queue = _activeQueue.value
        if (queue.isEmpty()) return
        val currentId = playbackState.value.currentStation?.id
        val index = queue.indexOfFirst { it.id == currentId }
        val prevIndex = if (index <= 0) queue.lastIndex else index - 1
        playStation(queue[prevIndex])
    }

    fun setVolume(volume: Float) {
        playerManager.setVolume(volume)
    }

    fun setSleepTimer(minutes: Int?) {
        playerManager.setSleepTimer(minutes)
    }

    fun toggleFavorite(station: RadioStation) {
        viewModelScope.launch {
            repository.toggleFavorite(station)
        }
    }

    fun addCustomStation(name: String, streamUrl: String, genre: String, autoPlay: Boolean = true) {
        viewModelScope.launch {
            val created = repository.addCustomStation(name, streamUrl, genre)
            if (autoPlay) {
                playStation(created, listOf(created) + customStations.value)
            }
        }
    }

    fun deleteCustomStation(stationId: String) {
        viewModelScope.launch {
            repository.deleteCustomStation(stationId)
        }
    }

    fun setHighQualityOnly(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHighQualityOnly(enabled)
            loadDiscoverStations(enabled)
            loadBrowseStations(enabled)
        }
    }

    fun setDefaultRegion(region: BrowseRegion) {
        viewModelScope.launch {
            repository.setDefaultRegion(region)
            _browseRegion.value = region
            loadDiscoverStations()
            loadBrowseStations()
        }
    }

    override fun onCleared() {
        playerManager.release()
        super.onCleared()
    }
}
