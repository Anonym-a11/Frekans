package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ai.AssistantMessage
import com.example.ui.components.AddStationDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SleepTimerSheet
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.EmailSignUpScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NowPlayingSheet
import com.example.ui.state.RadioViewModel
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.WarmSilver
import com.example.ui.theme.WarmWhite

private enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DISCOVER(R.string.nav_discover, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
    BROWSE(R.string.nav_browse, Icons.Filled.Radio, Icons.Outlined.Radio, "nav_browse"),
    ASSISTANT(R.string.nav_assistant, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_assistant"),
    LIBRARY(R.string.nav_favorites, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_library")
}

@Composable
fun FrekansApp(viewModel: RadioViewModel) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsStateWithLifecycle()

    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val customStations by viewModel.customStations.collectAsStateWithLifecycle()

    val selectedHomeGenre by viewModel.selectedHomeGenre.collectAsStateWithLifecycle()
    val discoverState by viewModel.discoverState.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val browseRegion by viewModel.browseRegion.collectAsStateWithLifecycle()
    val browseSort by viewModel.browseSort.collectAsStateWithLifecycle()
    val browseGenre by viewModel.browseGenre.collectAsStateWithLifecycle()
    val browseState by viewModel.browseState.collectAsStateWithLifecycle()

    val assistantMessages by viewModel.assistantMessages.collectAsStateWithLifecycle()
    val assistantQuickReplies by viewModel.assistantQuickReplies.collectAsStateWithLifecycle()
    val isAssistantThinking by viewModel.isAssistantThinking.collectAsStateWithLifecycle()

    if (!isSettingsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = WarmWhite
                )
                Spacer(modifier = Modifier.height(14.dp))
                androidx.compose.material3.CircularProgressIndicator(
                    color = BroadcastAmber,
                    strokeWidth = 3.dp
                )
            }
        }
        return
    }

    if (!settings.isRegistered) {
        EmailSignUpScreen(
            onRegister = { email, displayName ->
                viewModel.registerLocalAccount(email, displayName)
            }
        )
        return
    }

    var currentTab by rememberSaveable { mutableStateOf(AppDestination.DISCOVER) }
    var isPlayerExpanded by rememberSaveable { mutableStateOf(false) }
    var showSleepTimerSheet by rememberSaveable { mutableStateOf(false) }
    var showAddStationDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    val hasMiniPlayer = playbackState.currentStation != null
    val contentBottomPadding = if (hasMiniPlayer) 78.dp else 12.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = StudioSurface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    AppDestination.entries.forEach { dest ->
                        val selected = currentTab == dest
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = dest },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BroadcastAmber,
                                selectedTextColor = WarmWhite,
                                indicatorColor = BroadcastAmberContainer,
                                unselectedIconColor = WarmSilver,
                                unselectedTextColor = WarmSilver
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        MainContentHost(
                            currentTab = currentTab,
                            userName = settings.userName,
                            discoverState = discoverState,
                            selectedHomeGenre = selectedHomeGenre,
                            defaultRegion = settings.defaultRegion,
                            recentHistory = recentHistory,
                            searchQuery = searchQuery,
                            browseRegion = browseRegion,
                            browseSort = browseSort,
                            browseGenre = browseGenre,
                            browseState = browseState,
                            assistantMessages = assistantMessages,
                            assistantQuickReplies = assistantQuickReplies,
                            isAssistantThinking = isAssistantThinking,
                            showAssistantPlaceholderNotice = viewModel.isAssistantPlaceholder,
                            favorites = favorites,
                            customStations = customStations,
                            favoriteIds = favoriteIds,
                            playbackState = playbackState,
                            bottomContentPadding = contentBottomPadding,
                            viewModel = viewModel,
                            onOpenSettings = { showSettingsDialog = true },
                            onOpenAddStation = { showAddStationDialog = true },
                            onNavigateDiscover = { currentTab = AppDestination.DISCOVER }
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = hasMiniPlayer,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 640.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onExpand = { isPlayerExpanded = true },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNext = viewModel::playNext
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    MainContentHost(
                        currentTab = currentTab,
                        userName = settings.userName,
                        discoverState = discoverState,
                        selectedHomeGenre = selectedHomeGenre,
                        defaultRegion = settings.defaultRegion,
                        recentHistory = recentHistory,
                        searchQuery = searchQuery,
                        browseRegion = browseRegion,
                        browseSort = browseSort,
                        browseGenre = browseGenre,
                        browseState = browseState,
                        assistantMessages = assistantMessages,
                        assistantQuickReplies = assistantQuickReplies,
                        isAssistantThinking = isAssistantThinking,
                        showAssistantPlaceholderNotice = viewModel.isAssistantPlaceholder,
                        favorites = favorites,
                        customStations = customStations,
                        favoriteIds = favoriteIds,
                        playbackState = playbackState,
                        bottomContentPadding = contentBottomPadding,
                        viewModel = viewModel,
                        onOpenSettings = { showSettingsDialog = true },
                        onOpenAddStation = { showAddStationDialog = true },
                        onNavigateDiscover = { currentTab = AppDestination.DISCOVER }
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = hasMiniPlayer,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onExpand = { isPlayerExpanded = true },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNext = viewModel::playNext
                        )
                    }
                }

                NavigationBar(
                    containerColor = StudioSurface,
                    windowInsets = WindowInsets.navigationBars,
                    tonalElevation = 0.dp
                ) {
                    AppDestination.entries.forEach { dest ->
                        val selected = currentTab == dest
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = dest },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BroadcastAmber,
                                selectedTextColor = WarmWhite,
                                indicatorColor = BroadcastAmberContainer,
                                unselectedIconColor = WarmSilver,
                                unselectedTextColor = WarmSilver
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }
        }

        // Full-screen Now Playing Player Overlay
        AnimatedVisibility(
            visible = isPlayerExpanded && playbackState.currentStation != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            val currentId = playbackState.currentStation?.id
            NowPlayingSheet(
                playbackState = playbackState,
                isFavorite = currentId != null && favoriteIds.contains(currentId),
                onDismiss = { isPlayerExpanded = false },
                onTogglePlayPause = viewModel::togglePlayPause,
                onNext = viewModel::playNext,
                onPrevious = viewModel::playPrevious,
                onToggleFavorite = {
                    playbackState.currentStation?.let { viewModel.toggleFavorite(it) }
                },
                onVolumeChange = viewModel::setVolume,
                onOpenSleepTimer = { showSleepTimerSheet = true }
            )
        }
    }

    if (showSleepTimerSheet) {
        SleepTimerSheet(
            remainingSeconds = playbackState.sleepTimerRemainingSeconds,
            onSelectMinutes = { minutes ->
                viewModel.setSleepTimer(minutes)
                if (minutes != null) {
                    Toast.makeText(
                        context,
                        resources.getString(R.string.sleep_timer_set_toast, minutes),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { showSleepTimerSheet = false }
        )
    }

    if (showAddStationDialog) {
        AddStationDialog(
            onDismiss = { showAddStationDialog = false },
            onAdd = { name, url, genre ->
                viewModel.addCustomStation(name, url, genre)
                showAddStationDialog = false
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = settings,
            onToggleHighQuality = viewModel::setHighQualityOnly,
            onSelectRegion = viewModel::setDefaultRegion,
            onSignOut = {
                showSettingsDialog = false
                viewModel.signOutLocalAccount()
            },
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@Composable
private fun MainContentHost(
    currentTab: AppDestination,
    userName: String,
    discoverState: com.example.model.StationListState,
    selectedHomeGenre: com.example.model.RadioGenre,
    defaultRegion: com.example.model.BrowseRegion,
    recentHistory: List<com.example.model.RadioStation>,
    searchQuery: String,
    browseRegion: com.example.model.BrowseRegion,
    browseSort: com.example.model.BrowseSort,
    browseGenre: com.example.model.RadioGenre,
    browseState: com.example.model.StationListState,
    assistantMessages: List<AssistantMessage>,
    assistantQuickReplies: List<String>,
    isAssistantThinking: Boolean,
    showAssistantPlaceholderNotice: Boolean,
    favorites: List<com.example.model.RadioStation>,
    customStations: List<com.example.model.RadioStation>,
    favoriteIds: Set<String>,
    playbackState: com.example.model.PlaybackUiState,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    viewModel: RadioViewModel,
    onOpenSettings: () -> Unit,
    onOpenAddStation: () -> Unit,
    onNavigateDiscover: () -> Unit
) {
    when (currentTab) {
        AppDestination.DISCOVER -> DiscoverScreen(
            userName = userName,
            stationState = discoverState,
            selectedGenre = selectedHomeGenre,
            defaultRegion = defaultRegion,
            recentHistory = recentHistory,
            favoriteIds = favoriteIds,
            playbackState = playbackState,
            bottomContentPadding = bottomContentPadding,
            onSelectGenre = viewModel::selectHomeGenre,
            onPlayStation = viewModel::playStation,
            onToggleFavorite = viewModel::toggleFavorite,
            onPlayRandom = viewModel::playRandomStation,
            onResumeLast = viewModel::resumeLastOrFirst,
            onRefresh = { viewModel.loadDiscoverStations() },
            onOpenSettings = onOpenSettings
        )

        AppDestination.BROWSE -> BrowseScreen(
            searchQuery = searchQuery,
            region = browseRegion,
            sort = browseSort,
            selectedGenre = browseGenre,
            stationState = browseState,
            favoriteIds = favoriteIds,
            playbackState = playbackState,
            bottomContentPadding = bottomContentPadding,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onSelectRegion = viewModel::selectBrowseRegion,
            onSelectSort = viewModel::selectBrowseSort,
            onSelectGenre = viewModel::selectBrowseGenre,
            onPlayStation = viewModel::playStation,
            onToggleFavorite = viewModel::toggleFavorite,
            onRetry = { viewModel.loadBrowseStations() }
        )

        AppDestination.ASSISTANT -> AssistantScreen(
            messages = assistantMessages,
            quickReplies = assistantQuickReplies,
            isThinking = isAssistantThinking,
            showPlaceholderNotice = showAssistantPlaceholderNotice,
            bottomContentPadding = bottomContentPadding,
            onSendMessage = viewModel::sendAssistantMessage,
            onRestart = { viewModel.restartAssistant() },
            onPlayStation = { station -> viewModel.playStation(station) }
        )

        AppDestination.LIBRARY -> LibraryScreen(
            favorites = favorites,
            recentHistory = recentHistory,
            customStations = customStations,
            favoriteIds = favoriteIds,
            playbackState = playbackState,
            bottomContentPadding = bottomContentPadding,
            onPlayStation = viewModel::playStation,
            onToggleFavorite = viewModel::toggleFavorite,
            onDeleteCustom = viewModel::deleteCustomStation,
            onOpenAddStation = onOpenAddStation,
            onNavigateDiscover = onNavigateDiscover
        )
    }
}
