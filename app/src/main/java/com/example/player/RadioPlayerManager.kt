package com.example.player

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.model.PlaybackStatus
import com.example.model.PlaybackUiState
import com.example.model.RadioStation
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RadioPlayerManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var pendingStation: RadioStation? = null
    private var sleepTimerJob: Job? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPlaybackState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlaybackState()
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            syncPlaybackState()
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val currentName = _state.value.currentStation?.name.orEmpty()
            val candidateTitle = mediaMetadata.title?.toString()?.trim().orEmpty()
            val candidateArtist = mediaMetadata.artist?.toString()?.trim().orEmpty()

            val liveTrack = when {
                candidateArtist.isNotBlank() && candidateTitle.isNotBlank() &&
                    !candidateTitle.equals(currentName, ignoreCase = true) ->
                    "$candidateArtist – $candidateTitle"
                candidateTitle.isNotBlank() &&
                    !candidateTitle.equals(currentName, ignoreCase = true) ->
                    candidateTitle
                else -> null
            }

            _state.update { it.copy(nowPlayingTitle = liveTrack) }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    status = PlaybackStatus.ERROR,
                    errorMessage = "Bu yayına şu anda bağlanılamıyor. Başka bir kanal dene."
                )
            }
        }
    }

    private fun connectController() {
        runCatching {
            val sessionToken = SessionToken(
                context,
                ComponentName(context, RadioPlaybackService::class.java)
            )
            val future = MediaController.Builder(context, sessionToken).buildAsync()
            controllerFuture = future
            future.addListener(
                {
                    runCatching { future.get() }.onSuccess { mediaController ->
                        controller = mediaController
                        mediaController.volume = _state.value.volume
                        mediaController.addListener(playerListener)
                        pendingStation?.let { station ->
                            pendingStation = null
                            playStationInternal(mediaController, station)
                        } ?: syncPlaybackState()
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }
    }

    fun playStation(station: RadioStation) {
        _state.update {
            it.copy(
                currentStation = station,
                status = PlaybackStatus.BUFFERING,
                nowPlayingTitle = null,
                errorMessage = null
            )
        }

        val activeController = controller
        if (activeController != null) {
            playStationInternal(activeController, station)
        } else {
            pendingStation = station
            if (controllerFuture == null) connectController()
        }
    }

    private fun playStationInternal(mediaController: MediaController, station: RadioStation) {
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist(station.primaryGenre)
            .setAlbumTitle(station.subtitleLocation)
            .setIsBrowsable(false)
            .setIsPlayable(true)

        if (station.faviconUrl.isNotBlank()) {
            runCatching { station.faviconUrl.toUri() }.getOrNull()?.let {
                metadataBuilder.setArtworkUri(it)
            }
        }

        val mediaItem = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.streamUrl)
            .setMediaMetadata(metadataBuilder.build())
            .build()

        mediaController.volume = _state.value.volume
        mediaController.setMediaItem(mediaItem)
        mediaController.prepare()
        mediaController.play()
    }

    fun togglePlayPause() {
        val activeController = controller
        val current = _state.value.currentStation ?: return

        if (activeController == null) {
            playStation(current)
            return
        }

        when (_state.value.status) {
            PlaybackStatus.PLAYING, PlaybackStatus.BUFFERING -> {
                activeController.pause()
                _state.update { it.copy(status = PlaybackStatus.PAUSED) }
            }
            PlaybackStatus.ERROR, PlaybackStatus.IDLE -> {
                playStation(current)
            }
            PlaybackStatus.PAUSED -> {
                if (activeController.mediaItemCount == 0) {
                    playStation(current)
                } else {
                    // For live streams, seekToDefaultPosition keeps stream live instead of stale buffer
                    activeController.seekToDefaultPosition()
                    activeController.prepare()
                    activeController.play()
                }
            }
        }
    }

    fun retry() {
        val current = _state.value.currentStation ?: return
        playStation(current)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        controller?.volume = clamped
        _state.update { it.copy(volume = clamped) }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null

        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSeconds = null) }
            return
        }

        val totalSeconds = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSeconds = totalSeconds) }

        sleepTimerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1_000)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSeconds = remaining) }

                // Gentle 5-second fade out before stopping playback
                if (remaining in 1..5) {
                    val baseVol = _state.value.volume
                    controller?.volume = baseVol * (remaining / 5f)
                }
            }
            controller?.pause()
            controller?.volume = _state.value.volume
            _state.update {
                it.copy(
                    status = PlaybackStatus.PAUSED,
                    sleepTimerRemainingSeconds = null
                )
            }
        }
    }

    private fun syncPlaybackState() {
        val c = controller ?: return
        val status = when {
            c.playerError != null -> PlaybackStatus.ERROR
            c.playbackState == Player.STATE_BUFFERING && c.playWhenReady -> PlaybackStatus.BUFFERING
            c.isPlaying -> PlaybackStatus.PLAYING
            c.playbackState == Player.STATE_READY && !c.playWhenReady -> PlaybackStatus.PAUSED
            c.playbackState == Player.STATE_IDLE && _state.value.currentStation != null -> PlaybackStatus.PAUSED
            else -> PlaybackStatus.IDLE
        }
        _state.update {
            it.copy(
                status = if (_state.value.currentStation == null) PlaybackStatus.IDLE else status
            )
        }
    }

    fun release() {
        sleepTimerJob?.cancel()
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
        scope.cancel()
    }
}
