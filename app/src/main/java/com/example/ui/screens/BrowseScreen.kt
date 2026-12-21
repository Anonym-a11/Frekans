package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BrowseRegion
import com.example.model.BrowseSort
import com.example.model.PlaybackUiState
import com.example.model.RadioGenre
import com.example.model.RadioStation
import com.example.model.StationListState
import com.example.ui.components.StationRowCard
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastAmberLight
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

@Composable
fun BrowseScreen(
    searchQuery: String,
    region: BrowseRegion,
    sort: BrowseSort,
    selectedGenre: RadioGenre,
    stationState: StationListState,
    favoriteIds: Set<String>,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSelectRegion: (BrowseRegion) -> Unit,
    onSelectSort: (BrowseSort) -> Unit,
    onSelectGenre: (RadioGenre) -> Unit,
    onPlayStation: (RadioStation, List<RadioStation>) -> Unit,
    onToggleFavorite: (RadioStation) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moodGenres = RadioGenre.entries.filter { it != RadioGenre.ALL }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 14.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "title") {
            Text(
                text = stringResource(R.string.browse_title),
                style = MaterialTheme.typography.headlineLarge,
                color = WarmWhite,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Search Bar
        item(key = "search_bar") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = WarmSilver
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = BroadcastAmber
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty() || selectedGenre != RadioGenre.ALL) {
                        IconButton(
                            onClick = {
                                onSearchQueryChange("")
                                onSelectGenre(RadioGenre.ALL)
                            },
                            modifier = Modifier.testTag("browse_clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.clear_search),
                                tint = WarmSilver
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurfaceHigh,
                    unfocusedContainerColor = StudioSurface,
                    focusedBorderColor = BroadcastAmber,
                    unfocusedBorderColor = StudioBorder.copy(alpha = 0.7f),
                    focusedTextColor = WarmWhite,
                    unfocusedTextColor = WarmWhite,
                    cursorColor = BroadcastAmber
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("browse_search_input")
            )
        }

        // Region & Sort Controls
        item(key = "filters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BrowseRegion.entries, key = { "region_${it.name}" }) { itemRegion ->
                    val active = region == itemRegion
                    FilterChip(
                        selected = active,
                        onClick = { onSelectRegion(itemRegion) },
                        label = { Text(itemRegion.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastAmber,
                            selectedLabelColor = ObsidianBg,
                            containerColor = StudioSurface,
                            labelColor = WarmSilver
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = active,
                            borderColor = StudioBorder,
                            selectedBorderColor = BroadcastAmber
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("region_chip_${itemRegion.name}")
                    )
                }

                items(BrowseSort.entries, key = { "sort_${it.name}" }) { itemSort ->
                    val active = sort == itemSort
                    FilterChip(
                        selected = active,
                        onClick = { onSelectSort(itemSort) },
                        label = { Text(itemSort.label) },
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
                        modifier = Modifier.testTag("sort_chip_${itemSort.name}")
                    )
                }
            }
        }

        // Visual Mood / Genre Cards when browsing freely
        if (searchQuery.isBlank() && selectedGenre == RadioGenre.ALL) {
            item(key = "genres_header") {
                Text(
                    text = stringResource(R.string.section_genres),
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            items(moodGenres.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { genre ->
                        MoodGenreCard(
                            genre = genre,
                            onClick = { onSelectGenre(genre) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Results Section Header
        item(key = "results_header") {
            val heading = when {
                searchQuery.isNotBlank() -> "\"$searchQuery\""
                selectedGenre != RadioGenre.ALL -> "${selectedGenre.displayName} • ${region.label}"
                else -> "${region.label} • ${sort.label}"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite
                )
                if (selectedGenre != RadioGenre.ALL) {
                    Text(
                        text = "Tümü",
                        style = MaterialTheme.typography.labelLarge,
                        color = BroadcastAmber,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectGenre(RadioGenre.ALL) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        when (stationState) {
            is StationListState.Loading -> {
                item(key = "browse_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BroadcastAmber)
                    }
                }
            }
            is StationListState.Error -> {
                item(key = "browse_error") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.error_loading_stations),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSilver
                        )
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BroadcastAmber,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Text(stringResource(R.string.retry_button))
                        }
                    }
                }
            }
            is StationListState.Success -> {
                if (stationState.stations.isEmpty()) {
                    item(key = "browse_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Radio,
                                contentDescription = null,
                                tint = WarmSilver,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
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
                    items(stationState.stations, key = { "browse_${it.id}" }) { station ->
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
private fun MoodGenreCard(
    genre: RadioGenre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, genre.tint.copy(alpha = 0.4f)),
        color = Color.Transparent,
        modifier = modifier
            .height(72.dp)
            .testTag("mood_card_${genre.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            genre.tint.copy(alpha = 0.65f),
                            genre.tint.copy(alpha = 0.22f)
                        )
                    )
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = genre.displayName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = WarmWhite
            )
        }
    }
}
