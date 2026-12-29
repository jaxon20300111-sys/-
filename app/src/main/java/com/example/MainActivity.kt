package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.CatalogLoadState
import com.example.data.SukoonEnvironments
import com.example.data.stringsFor
import com.example.ui.SukoonViewModel
import com.example.ui.components.AmbientBackground
import com.example.ui.components.LiquidGlassNavBar
import com.example.ui.components.LiquidNavItem
import com.example.ui.screens.EnvironmentsScreen
import com.example.ui.screens.FocusSessionScreen
import com.example.ui.screens.FullPlayerSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.ReciterProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.SukoonTheme
import com.example.ui.theme.WarmBeige

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SukoonViewModel = viewModel()
            SukoonApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun SukoonApp(viewModel: SukoonViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val isFocusOpen by viewModel.isFocusSessionOpen.collectAsStateWithLifecycle()
    val isFullPlayerOpen by viewModel.isFullPlayerOpen.collectAsStateWithLifecycle()
    val openProfileReciterId by viewModel.openProfileReciterId.collectAsStateWithLifecycle()
    val showCustomDurationDialog by viewModel.showCustomDurationDialog.collectAsStateWithLifecycle()
    val ambientPlayingEffective by viewModel.ambientPlayingEffective.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val scene = remember(prefs.selectedEnvironmentId) { SukoonEnvironments.byId(prefs.selectedEnvironmentId) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBannerMessage()
    }

    val destinations = remember(strings) {
        listOf(
            LiquidNavItem(AppTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
            LiquidNavItem(AppTab.QURAN, strings.navQuran, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
            LiquidNavItem(AppTab.ENVIRONMENTS, strings.navEnvironments, Icons.Rounded.Landscape, Icons.Outlined.Landscape),
            LiquidNavItem(AppTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings),
        )
    }

    BackHandler(enabled = selectedTab != AppTab.HOME && !isFocusOpen && !isFullPlayerOpen && openProfileReciterId == null) {
        viewModel.selectTab(AppTab.HOME)
    }

    SukoonTheme(
        darkTheme = prefs.darkTheme,
        isRtl = prefs.language.isRtl,
        environmentId = scene.id,
        effectsEnabled = prefs.ambientEffectsEnabled,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 720.dp

            Box(modifier = Modifier.fillMaxSize()) {
                AmbientBackground(
                    scene = scene,
                    effectsEnabled = prefs.ambientEffectsEnabled,
                    extraScrimAlpha = if (selectedTab == AppTab.HOME) 0f else 0.12f,
                )

                val snackbarOverlay: @Composable () -> Unit = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = Color(0xEB0E151B),
                            contentColor = SoftIvory,
                            shape = RoundedCornerShape(20.dp),
                        )
                    }
                }

                if (useNavigationRail) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                containerColor = Color(0x880B1217),
                                contentColor = SoftIvory,
                            ) {
                                destinations.forEach { dest ->
                                    val active = selectedTab == dest.tab
                                    NavigationRailItem(
                                        selected = active,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (active) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MidnightBlack,
                                            selectedTextColor = SoftGold,
                                            indicatorColor = ChampagneGold,
                                            unselectedIconColor = WarmBeige.copy(alpha = 0.72f),
                                            unselectedTextColor = WarmBeige.copy(alpha = 0.72f),
                                        ),
                                        modifier = Modifier.testTag("nav_rail_${dest.tab.name.lowercase()}"),
                                    )
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                TabContent(
                                    selectedTab = selectedTab,
                                    prefs = prefs,
                                    strings = strings,
                                    timerState = timerState,
                                    playback = playback,
                                    catalogState = catalogState,
                                    ambientPlayingEffective = ambientPlayingEffective,
                                    showCustomDurationDialog = showCustomDurationDialog,
                                    viewModel = viewModel,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp),
                        ) {
                            snackbarOverlay()
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .then(
                                    if (selectedTab == AppTab.HOME) {
                                        Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(bottom = 90.dp)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            TabContent(
                                selectedTab = selectedTab,
                                prefs = prefs,
                                strings = strings,
                                timerState = timerState,
                                playback = playback,
                                catalogState = catalogState,
                                ambientPlayingEffective = ambientPlayingEffective,
                                showCustomDurationDialog = showCustomDurationDialog,
                                viewModel = viewModel,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(bottom = 94.dp),
                        ) {
                            snackbarOverlay()
                        }

                        LiquidGlassNavBar(
                            items = destinations,
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars),
                        )
                    }
                }

                // Focus Session overlay
                AnimatedVisibility(
                    visible = isFocusOpen,
                    enter = fadeIn(tween(260)),
                    exit = fadeOut(tween(220)),
                ) {
                    FocusSessionScreen(
                        scene = scene,
                        prefs = prefs,
                        strings = strings,
                        timerState = timerState,
                        playback = playback,
                        onExit = viewModel::closeFocusSession,
                        onStartOrPause = viewModel::startOrPauseTimer,
                        onReset = viewModel::resetTimer,
                        onExpandPlayer = viewModel::openFullPlayer,
                        onToggleQuranPlay = viewModel::togglePlayPause,
                    )
                }

                // Full-screen Liquid Glass Quran player modal
                AnimatedVisibility(
                    visible = isFullPlayerOpen,
                    enter = slideInVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.86f),
                    ) { it } + fadeIn(tween(220)),
                    exit = slideOutVertically(
                        animationSpec = tween(260),
                    ) { it } + fadeOut(tween(180)),
                ) {
                    FullPlayerSheet(
                        scene = scene,
                        prefs = prefs,
                        strings = strings,
                        playback = playback,
                        onClose = viewModel::closeFullPlayer,
                        onOpenReciterProfile = { reciterId ->
                            viewModel.closeFullPlayer()
                            viewModel.openReciterProfile(reciterId)
                        },
                        onTogglePlay = viewModel::togglePlayPause,
                        onNext = viewModel::nextSurah,
                        onPrevious = viewModel::previousSurah,
                        onSeekForward = viewModel::seekForward,
                        onSeekBackward = viewModel::seekBackward,
                        onSeekTo = viewModel::seekTo,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onSetSpeed = viewModel::setPlaybackSpeed,
                        onToggleFavorite = {
                            viewModel.toggleFavorite(playback.reciter.id, playback.surah.number)
                        },
                        onSetVolume = viewModel::setQuranVolume,
                        onRetry = viewModel::retryPlayback,
                    )
                }

                // Dedicated Reciter Profile overlay
                AnimatedVisibility(
                    visible = openProfileReciterId != null,
                    enter = slideInVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.86f),
                    ) { it } + fadeIn(tween(220)),
                    exit = slideOutVertically(
                        animationSpec = tween(260),
                    ) { it } + fadeOut(tween(180)),
                ) {
                    openProfileReciterId?.let { profileId ->
                        val editions = remember(profileId, catalogState) {
                            viewModel.getEditionsForReciter(profileId)
                        }
                        ReciterProfileScreen(
                            reciterId = profileId,
                            scene = scene,
                            prefs = prefs,
                            strings = strings,
                            playback = playback,
                            editions = editions,
                            onClose = viewModel::closeReciterProfile,
                            onSelectEdition = viewModel::selectEdition,
                            onPlaySurah = { recId, surahNum, resumeMs, editionId ->
                                viewModel.playSurah(recId, surahNum, resumeMs, preferredEditionId = editionId)
                            },
                            onTogglePlay = viewModel::togglePlayPause,
                            onToggleFavoriteSurah = viewModel::toggleFavorite,
                            onToggleFavoriteReciter = viewModel::toggleFavoriteReciter,
                            onRetryCatalog = viewModel::refreshCatalog,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    selectedTab: AppTab,
    prefs: com.example.data.SukoonPreferences,
    strings: com.example.data.SukoonStrings,
    timerState: com.example.timer.TimerState,
    playback: com.example.audio.QuranPlaybackState,
    catalogState: CatalogLoadState,
    ambientPlayingEffective: Boolean,
    showCustomDurationDialog: Boolean,
    viewModel: SukoonViewModel,
) {
    Crossfade(
        targetState = selectedTab,
        animationSpec = tween(240),
        label = "tab_crossfade",
    ) { tab ->
        when (tab) {
            AppTab.HOME -> HomeScreen(
                prefs = prefs,
                strings = strings,
                timerState = timerState,
                playback = playback,
                showCustomDurationDialog = showCustomDurationDialog,
                onSetMode = viewModel::setTimerMode,
                onSelectPreset = viewModel::selectPresetDuration,
                onShowCustomDuration = { viewModel.setCustomDurationDialogVisible(true) },
                onDismissCustomDuration = { viewModel.setCustomDurationDialogVisible(false) },
                onStartOrPause = viewModel::startOrPauseTimer,
                onReset = viewModel::resetTimer,
                onOpenFocusSession = viewModel::openFocusSession,
                onOpenEnvironments = { viewModel.selectTab(AppTab.ENVIRONMENTS) },
                onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                onExpandPlayer = viewModel::openFullPlayer,
                onToggleQuranPlay = viewModel::togglePlayPause,
            )

            AppTab.QURAN -> QuranScreen(
                prefs = prefs,
                strings = strings,
                playback = playback,
                catalogState = catalogState,
                ambientPlayingEffective = ambientPlayingEffective,
                onRetryCatalog = viewModel::refreshCatalog,
                onOpenReciterProfile = viewModel::openReciterProfile,
                onPlayFeatured = viewModel::playFeatured,
                onPlaySurah = { recId, surahNum, resumeMs ->
                    viewModel.playSurah(recId, surahNum, resumeMs)
                },
                onToggleFavorite = viewModel::toggleFavorite,
                onToggleFavoriteReciter = viewModel::toggleFavoriteReciter,
                onTogglePlay = viewModel::togglePlayPause,
                onExpandPlayer = viewModel::openFullPlayer,
                onSelectAmbient = viewModel::selectAmbientSound,
                onStopAllAmbient = viewModel::stopAllAmbient,
                onSetAmbientVolume = viewModel::setAmbientVolume,
            )

            AppTab.ENVIRONMENTS -> EnvironmentsScreen(
                prefs = prefs,
                strings = strings,
                onSelectEnvironment = viewModel::selectEnvironment,
                onToggleEffects = viewModel::setAmbientEffectsEnabled,
            )

            AppTab.SETTINGS -> SettingsScreen(
                prefs = prefs,
                strings = strings,
                onSetLanguage = viewModel::setLanguage,
                onSetDarkTheme = viewModel::setDarkTheme,
                onSetDefaultDuration = viewModel::selectPresetDuration,
                onSetDefaultReciter = viewModel::selectReciter,
                onSetAutoPlay = viewModel::setAutoPlayOnStart,
                onSetAutoStop = viewModel::setAutoStopOnFinish,
                onSetMuteAmbient = viewModel::setMuteAmbientDuringQuran,
                onSetNotifications = viewModel::setNotificationsEnabled,
                onSetQuranVolume = viewModel::setQuranVolume,
                onSetAmbientVolume = viewModel::setAmbientVolume,
                onResetPreferences = viewModel::resetPreferences,
            )
        }
    }
}
