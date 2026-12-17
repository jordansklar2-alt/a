package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.os.MetroViewModel
import com.example.os.ui.ActionCenterSheet
import com.example.os.ui.AllAppsScreen
import com.example.os.ui.LiveTileFeed
import com.example.os.ui.LockScreen
import com.example.os.ui.MetroHardwareNavBar
import com.example.os.ui.MetroSearchOverlay
import com.example.os.ui.MetroStatusBar
import com.example.os.ui.MetroWallpaperBackdrop
import com.example.os.ui.StartScreen
import com.example.os.ui.apps.ActiveAppContainer
import com.example.ui.theme.Metro10Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Metro10Shell()
        }
    }
}

@Composable
fun Metro10Shell(
    viewModel: MetroViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val startTiles by viewModel.startTiles.collectAsStateWithLifecycle()
    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
    val isActionCenterOpen by viewModel.isActionCenterOpen.collectAsStateWithLifecycle()
    val isSearchOpen by viewModel.isSearchOpen.collectAsStateWithLifecycle()
    val activeApp by viewModel.activeApp.collectAsStateWithLifecycle()
    val isEditMode by viewModel.isEditMode.collectAsStateWithLifecycle()
    val isQuickPersonalizeOpen by viewModel.isQuickPersonalizeOpen.collectAsStateWithLifecycle()
    val isAllAppsOpen by viewModel.isAllAppsOpen.collectAsStateWithLifecycle()
    val selectedEditTileId by viewModel.selectedEditTileId.collectAsStateWithLifecycle()
    val currentTimeMillis by viewModel.currentTimeMillis.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsStateWithLifecycle()
    val quickToggles by viewModel.quickToggles.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val mails by viewModel.mails.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val musicTracks by viewModel.musicTracks.collectAsStateWithLifecycle()
    val activeTrackId by viewModel.activeTrackId.collectAsStateWithLifecycle()
    val isMusicPlaying by viewModel.isMusicPlaying.collectAsStateWithLifecycle()
    val terminalLines by viewModel.terminalLines.collectAsStateWithLifecycle()

    val installedByPkg = remember(installedApps) {
        installedApps.associateBy { it.packageName }
    }

    val activeTrack = remember(musicTracks, activeTrackId) {
        musicTracks.firstOrNull { it.id == activeTrackId } ?: musicTracks.firstOrNull()
    }

    val tileFeed = remember(
        currentTimeMillis,
        settings.use24HourClock,
        weather,
        notifications,
        messages,
        mails,
        callLogs,
        contacts,
        calendarEvents,
        alarms,
        notes,
        telemetry,
        activeTrack,
        isMusicPlaying,
        terminalLines
    ) {
        LiveTileFeed(
            currentTimeMillis = currentTimeMillis,
            use24Hour = settings.use24HourClock,
            weather = weather,
            notifications = notifications,
            messages = messages,
            mails = mails,
            callLogs = callLogs,
            contacts = contacts,
            calendarEvents = calendarEvents,
            alarms = alarms,
            notes = notes,
            telemetry = telemetry,
            activeTrack = activeTrack,
            isMusicPlaying = isMusicPlaying,
            lastTerminalLine = terminalLines.lastOrNull(),
            installedApp = null
        )
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val scope = rememberCoroutineScope()

    fun handleHardwareBack() {
        when {
            isActionCenterOpen -> viewModel.setActionCenterOpen(false)
            isSearchOpen -> viewModel.setSearchOpen(false)
            activeApp != null -> viewModel.closeActiveApp()
            isEditMode -> viewModel.exitEditMode()
            isQuickPersonalizeOpen -> viewModel.setQuickPersonalizeOpen(false)
            isAllAppsOpen -> viewModel.setAllAppsOpen(false)
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    BackHandler(
        enabled = isActionCenterOpen || isSearchOpen || activeApp != null || isEditMode || isQuickPersonalizeOpen || isAllAppsOpen || pagerState.currentPage != 0
    ) {
        handleHardwareBack()
    }

    val blurIntensity = when {
        isActionCenterOpen || isSearchOpen || isAllAppsOpen || pagerState.currentPage == 1 -> 0.88f
        isQuickPersonalizeOpen || isEditMode -> 0.62f
        else -> 0.28f + kotlin.math.abs(pagerState.currentPageOffsetFraction).coerceIn(0f, 1f) * 0.55f
    }

    Metro10Theme(
        accent = settings.accent,
        isDarkTheme = settings.isDarkTheme
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MetroWallpaperBackdrop(
                settings = settings,
                blurIntensity = blurIntensity
            )

            Column(modifier = Modifier.fillMaxSize()) {
                MetroStatusBar(
                    currentTimeMillis = currentTimeMillis,
                    use24Hour = settings.use24HourClock,
                    telemetry = telemetry,
                    quickToggles = quickToggles,
                    unreadMailCount = mails.count { it.isUnread },
                    unreadMessageCount = messages.sumOf { it.unreadCount },
                    onOpenActionCenter = { viewModel.setActionCenterOpen(true) }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        if (page == 0) {
                            StartScreen(
                                tiles = startTiles,
                                feed = tileFeed,
                                installedAppsByPackage = installedByPkg,
                                settings = settings,
                                isEditMode = isEditMode,
                                isQuickPersonalizeOpen = isQuickPersonalizeOpen,
                                selectedEditTileId = selectedEditTileId,
                                onTileClick = { tile -> viewModel.launchTile(tile) },
                                onTileLongPress = { tile -> viewModel.enterEditMode(tile.id) },
                                onCycleTileSize = viewModel::cycleTileSize,
                                onResizeTile = viewModel::resizeTile,
                                onUpdateTileColor = viewModel::updateTileColor,
                                onToggleTileFlip = viewModel::toggleTileLiveFlip,
                                onMoveTile = viewModel::moveTile,
                                onUnpinTile = viewModel::unpinTile,
                                onExitEditMode = viewModel::exitEditMode,
                                onEnterEditMode = { viewModel.enterEditMode(null) },
                                onToggleQuickPersonalize = viewModel::setQuickPersonalizeOpen,
                                onUpdateAccent = viewModel::updateAccent,
                                onUpdateTileColorStyle = viewModel::updateTileColorStyle,
                                onUpdateLiveAnimations = viewModel::updateLiveTileAnimations,
                                onUpdateFlipCadence = viewModel::updateFlipCadence,
                                onUpdateTileTransparency = viewModel::updateTileTransparency,
                                onUpdateShowMoreTiles = viewModel::updateShowMoreTiles,
                                onClearCustomTileColors = viewModel::clearAllCustomTileColors,
                                onOpenFullSettings = {
                                    viewModel.openSystemApp(com.example.os.model.SystemAppId.SETTINGS)
                                },
                                onNavigateAllApps = {
                                    viewModel.setAllAppsOpen(true)
                                }
                            )
                        } else {
                            AllAppsScreen(
                                installedApps = installedApps,
                                startTiles = startTiles,
                                onOpenSystemApp = viewModel::openSystemApp,
                                onLaunchInstalledApp = viewModel::launchInstalledApp,
                                onPinSystemApp = viewModel::pinSystemApp,
                                onTogglePinInstalledApp = viewModel::togglePinInstalledApp
                            )
                        }
                    }

                    // Classic Windows 10 Mobile Slide-Up App List with alphabet indexing
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isAllAppsOpen,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(320, easing = FastOutSlowInEasing)
                        ) + fadeIn(tween(220)),
                        exit = slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(260, easing = FastOutSlowInEasing)
                        ) + fadeOut(tween(180))
                    ) {
                        AllAppsScreen(
                            installedApps = installedApps,
                            startTiles = startTiles,
                            onOpenSystemApp = viewModel::openSystemApp,
                            onLaunchInstalledApp = viewModel::launchInstalledApp,
                            onPinSystemApp = viewModel::pinSystemApp,
                            onTogglePinInstalledApp = viewModel::togglePinInstalledApp,
                            onDismissSlideUp = { viewModel.setAllAppsOpen(false) }
                        )
                    }

                    ActiveAppContainer(
                        activeApp = activeApp,
                        viewModel = viewModel,
                        settings = settings,
                        currentTimeMillis = currentTimeMillis,
                        telemetry = telemetry,
                        weather = weather,
                        isWeatherLoading = isWeatherLoading,
                        callLogs = callLogs,
                        contacts = contacts,
                        messages = messages,
                        mails = mails,
                        calendarEvents = calendarEvents,
                        notes = notes,
                        alarms = alarms,
                        musicTracks = musicTracks,
                        activeTrackId = activeTrackId,
                        isMusicPlaying = isMusicPlaying,
                        terminalLines = terminalLines,
                        onCloseApp = viewModel::closeActiveApp
                    )

                    MetroSearchOverlay(
                        visible = isSearchOpen,
                        installedApps = installedApps,
                        onDismiss = { viewModel.setSearchOpen(false) },
                        onOpenSystemApp = viewModel::openSystemApp,
                        onLaunchInstalledApp = viewModel::launchInstalledApp
                    )
                }

                MetroHardwareNavBar(
                    onBack = { handleHardwareBack() },
                    onHome = {
                        viewModel.setActionCenterOpen(false)
                        viewModel.setSearchOpen(false)
                        viewModel.setAllAppsOpen(false)
                        viewModel.setQuickPersonalizeOpen(false)
                        viewModel.closeActiveApp()
                        viewModel.exitEditMode()
                        viewModel.unlock()
                        scope.launch { pagerState.animateScrollToPage(0) }
                    },
                    onSearch = {
                        viewModel.setSearchOpen(!isSearchOpen)
                    }
                )
            }

            LockScreen(
                visible = isLocked,
                currentTimeMillis = currentTimeMillis,
                settings = settings,
                telemetry = telemetry,
                quickToggles = quickToggles,
                weather = weather,
                unreadMailCount = mails.count { it.isUnread },
                unreadMessageCount = messages.sumOf { it.unreadCount },
                missedCallCount = callLogs.count { it.isMissed },
                nextEvent = calendarEvents.firstOrNull(),
                onOpenActionCenter = { viewModel.setActionCenterOpen(true) },
                onUnlock = viewModel::unlock
            )

            ActionCenterSheet(
                visible = isActionCenterOpen,
                currentTimeMillis = currentTimeMillis,
                use24Hour = settings.use24HourClock,
                quickToggles = quickToggles,
                telemetry = telemetry,
                notifications = notifications,
                unreadMailCount = mails.count { it.isUnread },
                unreadMessageCount = messages.sumOf { it.unreadCount },
                onToggleWifi = viewModel::toggleWifi,
                onToggleBluetooth = viewModel::toggleBluetooth,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onToggleAirplane = viewModel::toggleAirplane,
                onToggleLocation = viewModel::toggleLocation,
                onToggleBatterySaver = viewModel::toggleBatterySaver,
                onToggleAutoRotate = viewModel::toggleAutoRotate,
                onBrightnessChange = viewModel::updateBrightness,
                onLockDevice = viewModel::lockDevice,
                onOpenSettings = {
                    viewModel.setActionCenterOpen(false)
                    viewModel.openSystemApp(com.example.os.model.SystemAppId.SETTINGS)
                },
                onNotificationClick = { notif ->
                    viewModel.setActionCenterOpen(false)
                    viewModel.unlock()
                    if (notif.targetApp != null) {
                        viewModel.openSystemApp(notif.targetApp)
                    }
                },
                onDismissNotification = viewModel::dismissNotification,
                onClearAllNotifications = viewModel::clearAllNotifications,
                onClose = { viewModel.setActionCenterOpen(false) }
            )

            // Metro Toast Notification Banner
            AnimatedVisibility(
                visible = statusToast != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            ) {
                statusToast?.let { msg ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .border(1.dp, Color.White.copy(alpha = 0.5f))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
