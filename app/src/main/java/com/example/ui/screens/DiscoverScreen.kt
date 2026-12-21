package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BrowseRegion
import com.example.model.PlaybackStatus
import com.example.model.PlaybackUiState
import com.example.model.RadioGenre
import com.example.model.RadioStation
import com.example.model.StationListState
import com.example.ui.components.EqualizerBars
import com.example.ui.components.StationArtwork
import com.example.ui.components.StationRowCard
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite
import java.util.Calendar

@Composable
fun DiscoverScreen(
    userName: String,
    stationState: StationListState,
    selectedGenre: RadioGenre,
    defaultRegion: BrowseRegion,
    recentHistory: List<RadioStation>,
    favoriteIds: Set<String>,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSelectGenre: (RadioGenre) -> Unit,
    onPlayStation: (RadioStation, List<RadioStation>) -> Unit,
    onToggleFavorite: (RadioStation) -> Unit,
    onPlayRandom: () -> Unit,
    onResumeLast: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greetingRes = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> R.string.greeting_morning
            in 12..17 -> R.string.greeting_afternoon
            in 18..22 -> R.string.greeting_evening
            else -> R.string.greeting_night
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Header Row
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(BroadcastAmber, CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmWhite
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("discover_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.refresh_stations),
                            tint = WarmSilver
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("discover_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = WarmSilver
                        )
                    }
                }
            }
        }

        // Editorial Studio Hero Banner
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(224.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(StudioSurface)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_studio_1797867457864),
                    contentDescription = stringResource(R.string.cd_hero_image),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Atmospheric dark left-to-right gradient scrim for crisp Turkish typography
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to ObsidianBg.copy(alpha = 0.94f),
                                0.58f to ObsidianBg.copy(alpha = 0.72f),
                                1f to ObsidianBg.copy(alpha = 0.18f)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .background(
                                    LiveCrimson.copy(alpha = 0.18f),
                                    RoundedCornerShape(50.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(LiveCrimson, CircleShape)
                            )
                            Text(
                                text = stringResource(R.string.status_live),
                                style = MaterialTheme.typography.labelSmall,
                                color = LiveCrimson
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val baseGreeting = stringResource(greetingRes)
                        val displayGreeting = if (userName.isNotBlank()) "$baseGreeting, $userName" else baseGreeting
                        Text(
                            text = displayGreeting,
                            style = MaterialTheme.typography.displaySmall,
                            color = WarmWhite,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSilver,
                            modifier = Modifier.fillMaxWidth(0.75f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onResumeLast,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BroadcastAmber,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(50.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_resume_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_resume),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = onPlayRandom,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, StudioBorder.copy(alpha = 0.9f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianBg.copy(alpha = 0.45f),
                                contentColor = WarmWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_random_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_random_station),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Genre Filter Chips
        item(key = "genres") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RadioGenre.entries, key = { it.id }) { genre ->
                    val selected = selectedGenre == genre
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGenre(genre) },
                        label = {
                            Text(
                                text = genre.displayName,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastAmberContainer,
                            selectedLabelColor = BroadcastAmberLight,
                            containerColor = StudioSurface,
                            labelColor = WarmSilver
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = StudioBorder.copy(alpha = 0.7f),
                            selectedBorderColor = BroadcastAmber
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("genre_chip_${genre.id}")
                    )
                }
            }
        }

        // Recently Played Horizontal Shelf
        if (recentHistory.isNotEmpty()) {
            item(key = "recent_header") {
                Text(
                    text = stringResource(R.string.section_recent),
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            item(key = "recent_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentHistory.take(10), key = { "recent_${it.id}" }) { station ->
                        val isCurrent = playbackState.currentStation?.id == station.id
                        RecentStationTile(
                            station = station,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playbackState.status == PlaybackStatus.PLAYING,
                            onClick = { onPlayStation(station, recentHistory) }
                        )
                    }
                }
            }
        }

        // Main Station Section Header
        item(key = "popular_header") {
            val headerTitle = when {
                selectedGenre != RadioGenre.ALL -> "${selectedGenre.displayName} Radyoları"
                defaultRegion == BrowseRegion.WORLD -> stringResource(R.string.section_global_stations)
                else -> stringResource(R.string.section_popular_tr)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite
                )
                if (stationState is StationListState.Success) {
                    Text(
                        text = "${stationState.stations.size} kanal",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSilver
                    )
                }
            }
        }

        // Live Station States
        when (stationState) {
            is StationListState.Loading -> {
                item(key = "loading") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = BroadcastAmber,
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = stringResource(R.string.loading_stations),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSilver
                        )
                    }
                }
            }

            is StationListState.Error -> {
                item(key = "error") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = BroadcastAmber,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(R.string.error_loading_stations),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSilver
                            )
                            Button(
                                onClick = onRefresh,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BroadcastAmber,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier.testTag("discover_retry_button")
                            ) {
                                Text(stringResource(R.string.retry_button))
                            }
                        }
                    }
                }
            }

            is StationListState.Success -> {
                if (stationState.stations.isEmpty()) {
                    item(key = "empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.no_results_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.no_results_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSilver
                            )
                        }
                    }
                } else {
                    items(stationState.stations, key = { it.id }) { station ->
                        val isCurrent = playbackState.currentStation?.id == station.id
                        StationRowCard(
                            station = station,
                            isCurrent = isCurrent,
                            playbackStatus = playbackState.status,
                            isFavorite = favoriteIds.contains(station.id),
                            onClick = { onPlayStation(station, stationState.stations) },
                            onToggleFavorite = { onToggleFavorite(station) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentStationTile(
    station: RadioStation,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrent) BroadcastAmberContainer.copy(alpha = 0.6f) else StudioSurfaceHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrent) BroadcastAmber else StudioBorder.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                StationArtwork(
                    station = station,
                    size = 76.dp,
                    cornerRadius = 16.dp,
                    isActive = isCurrent
                )
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .background(ObsidianBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                    ) {
                        EqualizerBars(
                            isPlaying = true,
                            barCount = 3,
                            barColor = BroadcastAmber,
                            modifier = Modifier
                                .width(12.dp)
                                .height(10.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = station.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) BroadcastAmberLight else WarmWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = station.primaryGenre,
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
