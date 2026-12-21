package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlaybackStatus
import com.example.model.PlaybackUiState
import com.example.ui.components.AnalogFrequencyDial
import com.example.ui.components.EqualizerBars
import com.example.ui.components.StationArtwork
import com.example.ui.components.formatCountdown
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

@Composable
fun NowPlayingSheet(
    playbackState: PlaybackUiState,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleFavorite: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenSleepTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val station = playbackState.currentStation ?: return
    val context = LocalContext.current
    val shareTemplate = stringResource(R.string.share_text, station.name, station.streamUrl)

    BackHandler(onBack = onDismiss)

    val isPlaying = playbackState.status == PlaybackStatus.PLAYING
    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to BroadcastAmberContainer.copy(alpha = 0.72f),
                    0.38f to ObsidianBg.copy(alpha = 0.97f),
                    1f to ObsidianBg
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.action_close_player),
                        tint = WarmWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.now_playing_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold
                    )
                    Text(
                        text = station.technicalBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSilver
                    )
                }

                IconButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareTemplate)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    },
                    modifier = Modifier.testTag("player_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.action_share),
                        tint = WarmWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Glowing Artwork centerpiece
            Box(
                modifier = Modifier.size(252.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(236.dp)
                            .scale(pulseScale)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        BroadcastAmber.copy(alpha = 0.28f),
                                        BroadcastAmber.copy(alpha = 0.0f)
                                    )
                                ),
                                CircleShape
                            )
                    )
                }

                StationArtwork(
                    station = station,
                    size = 216.dp,
                    cornerRadius = 32.dp,
                    useVinylFallback = true,
                    isActive = isPlaying
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Status pill
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (playbackState.status) {
                        PlaybackStatus.PLAYING -> {
                            EqualizerBars(
                                isPlaying = true,
                                barCount = 4,
                                barColor = BroadcastAmber,
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.status_live),
                                style = MaterialTheme.typography.labelMedium,
                                color = LiveCrimson
                            )
                        }
                        PlaybackStatus.BUFFERING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                color = BroadcastAmber,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = stringResource(R.string.status_buffering),
                                style = MaterialTheme.typography.labelMedium,
                                color = BrassGold
                            )
                        }
                        PlaybackStatus.ERROR -> {
                            Text(
                                text = stringResource(R.string.status_error),
                                style = MaterialTheme.typography.labelMedium,
                                color = LiveCrimson
                            )
                        }
                        else -> {
                            Text(
                                text = stringResource(R.string.status_paused),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSilver
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Station Name & Live Track ICY Metadata
            Text(
                text = station.name,
                style = MaterialTheme.typography.headlineLarge,
                color = WarmWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = playbackState.errorMessage
                    ?: playbackState.nowPlayingTitle
                    ?: "${station.primaryGenre} • ${station.subtitleLocation}",
                style = MaterialTheme.typography.bodyLarge,
                color = if (playbackState.status == PlaybackStatus.ERROR) LiveCrimson else WarmSilver,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee()
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Interactive Analog FM Frequency Dial
            AnalogFrequencyDial(
                frequencyLabel = station.dialFrequencyLabel,
                onStepNext = onNext,
                onStepPrevious = onPrevious
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Main Transport Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("player_previous_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = stringResource(R.string.action_previous),
                        tint = WarmWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }

                FilledIconButton(
                    onClick = onTogglePlayPause,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = BroadcastAmber,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .size(76.dp)
                        .testTag("player_play_pause_button")
                ) {
                    when (playbackState.status) {
                        PlaybackStatus.BUFFERING -> CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = ObsidianBg,
                            strokeWidth = 3.dp
                        )
                        PlaybackStatus.PLAYING -> Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = stringResource(R.string.action_pause),
                            modifier = Modifier.size(38.dp)
                        )
                        PlaybackStatus.ERROR -> Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.action_retry),
                            modifier = Modifier.size(34.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.action_play),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("player_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = stringResource(R.string.action_next),
                        tint = WarmWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Volume Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.volume_label),
                    tint = WarmSilver,
                    modifier = Modifier.size(20.dp)
                )
                Slider(
                    value = playbackState.volume,
                    onValueChange = onVolumeChange,
                    colors = SliderDefaults.colors(
                        thumbColor = BroadcastAmber,
                        activeTrackColor = BroadcastAmber,
                        inactiveTrackColor = StudioSurfaceHigh
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("player_volume_slider")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Utility Row: Favorite & Sleep Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onToggleFavorite,
                    shape = RoundedCornerShape(16.dp),
                    color = if (isFavorite) BroadcastAmberContainer else StudioSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isFavorite) BroadcastAmber else StudioBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("player_favorite_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 13.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) BroadcastAmber else WarmWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.tab_favorites),
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmWhite
                        )
                    }
                }

                val timerSeconds = playbackState.sleepTimerRemainingSeconds
                Surface(
                    onClick = onOpenSleepTimer,
                    shape = RoundedCornerShape(16.dp),
                    color = if (timerSeconds != null) BroadcastAmberContainer else StudioSurface,
                    border = BorderStroke(
                        1.dp,
                        if (timerSeconds != null) BrassGold else StudioBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("player_sleep_timer_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 13.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = null,
                            tint = if (timerSeconds != null) BrassGold else WarmWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = timerSeconds?.let { formatCountdown(it) }
                                ?: stringResource(R.string.sleep_timer_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (timerSeconds != null) BrassGold else WarmWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
