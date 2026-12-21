package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlaybackUiState
import com.example.model.RadioStation
import com.example.ui.components.StationRowCard
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

private enum class LibraryTab(val labelRes: Int) {
    FAVORITES(R.string.tab_favorites),
    HISTORY(R.string.tab_history),
    CUSTOM(R.string.tab_custom)
}

@Composable
fun LibraryScreen(
    favorites: List<RadioStation>,
    recentHistory: List<RadioStation>,
    customStations: List<RadioStation>,
    favoriteIds: Set<String>,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onPlayStation: (RadioStation, List<RadioStation>) -> Unit,
    onToggleFavorite: (RadioStation) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onOpenAddStation: () -> Unit,
    onNavigateDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(LibraryTab.FAVORITES) }

    val displayedStations = when (selectedTab) {
        LibraryTab.FAVORITES -> favorites
        LibraryTab.HISTORY -> recentHistory
        LibraryTab.CUSTOM -> customStations
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 14.dp,
                bottom = bottomContentPadding + 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "library_title") {
                Text(
                    text = stringResource(R.string.favorites_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = WarmWhite,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "library_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LibraryTab.entries.forEach { tab ->
                        val active = selectedTab == tab
                        val count = when (tab) {
                            LibraryTab.FAVORITES -> favorites.size
                            LibraryTab.HISTORY -> recentHistory.size
                            LibraryTab.CUSTOM -> customStations.size
                        }
                        FilterChip(
                            selected = active,
                            onClick = { selectedTab = tab },
                            label = {
                                Text("${stringResource(tab.labelRes)} ($count)")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BroadcastAmberContainer,
                                selectedLabelColor = BroadcastAmberLight,
                                containerColor = StudioSurface,
                                labelColor = WarmSilver
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = StudioBorder.copy(alpha = 0.7f),
                                selectedBorderColor = BroadcastAmber
                            ),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.testTag("library_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            if (displayedStations.isEmpty()) {
                item(key = "library_empty") {
                    LibraryEmptyState(
                        tab = selectedTab,
                        onPrimaryAction = {
                            if (selectedTab == LibraryTab.CUSTOM) onOpenAddStation()
                            else onNavigateDiscover()
                        }
                    )
                }
            } else {
                items(displayedStations, key = { "${selectedTab.name}_${it.id}" }) { station ->
                    val isCurrent = playbackState.currentStation?.id == station.id
                    StationRowCard(
                        station = station,
                        isCurrent = isCurrent,
                        playbackStatus = playbackState.status,
                        isFavorite = favoriteIds.contains(station.id),
                        onClick = { onPlayStation(station, displayedStations) },
                        onToggleFavorite = { onToggleFavorite(station) },
                        onDeleteCustom = if (station.isCustom) {
                            { onDeleteCustom(station.id) }
                        } else null,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onOpenAddStation,
            containerColor = BroadcastAmber,
            contentColor = ObsidianBg,
            shape = RoundedCornerShape(18.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.add_station_fab)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = bottomContentPadding + 14.dp)
                .testTag("add_custom_station_fab")
        )
    }
}

@Composable
private fun LibraryEmptyState(
    tab: LibraryTab,
    onPrimaryAction: () -> Unit
) {
    val (titleRes, bodyRes, actionRes) = when (tab) {
        LibraryTab.FAVORITES -> Triple(
            R.string.empty_favorites_title,
            R.string.empty_favorites_body,
            R.string.explore_button
        )
        LibraryTab.HISTORY -> Triple(
            R.string.empty_history_title,
            R.string.empty_history_body,
            R.string.explore_button
        )
        LibraryTab.CUSTOM -> Triple(
            R.string.empty_custom_title,
            R.string.empty_custom_body,
            R.string.add_station_fab
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.img_empty_radio_1797867457957),
            contentDescription = stringResource(R.string.cd_empty_illustration),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(168.dp)
                .clip(RoundedCornerShape(28.dp))
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = WarmWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(bodyRes),
            style = MaterialTheme.typography.bodyMedium,
            color = WarmSilver,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onPrimaryAction,
            colors = ButtonDefaults.buttonColors(
                containerColor = BroadcastAmber,
                contentColor = ObsidianBg
            ),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier.testTag("library_empty_action_button")
        ) {
            Text(stringResource(actionRes))
        }
    }
}
