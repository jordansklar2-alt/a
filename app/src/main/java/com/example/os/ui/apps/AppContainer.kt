package com.example.os.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.MetroViewModel
import com.example.os.model.AlarmItem
import com.example.os.model.LauncherSettings
import com.example.os.model.OsCalendarEvent
import com.example.os.model.OsCallEntry
import com.example.os.model.OsContact
import com.example.os.model.OsMailItem
import com.example.os.model.OsMessageThread
import com.example.os.model.OsMusicTrack
import com.example.os.model.OsNote
import com.example.os.model.SystemAppId
import com.example.os.model.SystemTelemetry
import com.example.os.model.TerminalLine
import com.example.os.model.WeatherSnapshot

@Composable
fun ActiveAppContainer(
    activeApp: SystemAppId?,
    viewModel: MetroViewModel,
    settings: LauncherSettings,
    currentTimeMillis: Long,
    telemetry: SystemTelemetry,
    weather: WeatherSnapshot,
    isWeatherLoading: Boolean,
    callLogs: List<OsCallEntry>,
    contacts: List<OsContact>,
    messages: List<OsMessageThread>,
    mails: List<OsMailItem>,
    calendarEvents: List<OsCalendarEvent>,
    notes: List<OsNote>,
    alarms: List<AlarmItem>,
    musicTracks: List<OsMusicTrack>,
    activeTrackId: String,
    isMusicPlaying: Boolean,
    terminalLines: List<TerminalLine>,
    onCloseApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = activeApp != null,
        enter = slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(320, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(200)),
        exit = slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = tween(260, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        if (activeApp != null) {
            BackHandler { onCloseApp() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCloseApp,
                        modifier = Modifier.testTag("app_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Start",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = activeApp.title.lowercase(),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activeApp) {
                        SystemAppId.PHONE -> PhoneApp(
                            callLogs = callLogs,
                            onDial = { number, name, launchSys ->
                                viewModel.dialNumber(number, name, launchSys)
                            }
                        )
                        SystemAppId.PEOPLE -> PeopleApp(
                            contacts = contacts,
                            onCallContact = { c -> viewModel.dialNumber(c.phone, c.name, false) },
                            onAddContact = viewModel::addContact
                        )
                        SystemAppId.MESSAGING -> MessagingApp(
                            threads = messages,
                            onMarkRead = viewModel::markThreadRead,
                            onSendReply = viewModel::sendMessageReply,
                            onOpenSystemSms = viewModel::openSystemSms
                        )
                        SystemAppId.MAIL -> MailApp(
                            mails = mails,
                            onMarkRead = viewModel::markMailRead
                        )
                        SystemAppId.CALENDAR -> CalendarApp(
                            events = calendarEvents,
                            onAddEvent = viewModel::addCalendarEvent
                        )
                        SystemAppId.WEATHER -> WeatherApp(
                            weather = weather,
                            isLoading = isWeatherLoading,
                            onSelectCity = { city -> viewModel.refreshWeather(city) },
                            onRefresh = { viewModel.refreshWeather(weather.city) }
                        )
                        SystemAppId.PHOTOS -> PhotosApp(
                            onApplyWallpaper = { preset ->
                                viewModel.updateWallpaper(preset, null)
                                viewModel.showToast("Applied ${preset.displayName} wallpaper")
                            }
                        )
                        SystemAppId.CAMERA -> CameraApp()
                        SystemAppId.NOTES -> NotesApp(
                            notes = notes,
                            onSaveNote = viewModel::saveNote,
                            onDeleteNote = viewModel::deleteNote
                        )
                        SystemAppId.CLOCK -> ClockApp(
                            currentTimeMillis = currentTimeMillis,
                            use24Hour = settings.use24HourClock,
                            alarms = alarms,
                            onToggleAlarm = viewModel::toggleAlarm,
                            onAddAlarm = viewModel::addAlarm
                        )
                        SystemAppId.MUSIC -> MusicApp(
                            tracks = musicTracks,
                            activeTrackId = activeTrackId,
                            isPlaying = isMusicPlaying,
                            onSelectTrack = viewModel::selectTrack,
                            onTogglePlay = viewModel::toggleMusicPlay
                        )
                        SystemAppId.STORE -> StoreApp(
                            onPinApp = viewModel::pinSystemApp,
                            onOpenApp = viewModel::openSystemApp
                        )
                        SystemAppId.MAPS -> MapsApp()
                        SystemAppId.INTERNET -> InternetApp()
                        SystemAppId.CALCULATOR -> CalculatorApp()
                        SystemAppId.SYSTEM_MONITOR -> DeviceHealthApp(telemetry = telemetry)
                        SystemAppId.TERMINAL -> PowerShellApp(
                            lines = terminalLines,
                            onExecuteCommand = viewModel::runTerminalCommand
                        )
                        SystemAppId.SETTINGS -> SettingsApp(
                            settings = settings,
                            onUpdateAccent = viewModel::updateAccent,
                            onUpdateDarkTheme = viewModel::updateDarkTheme,
                            onUpdateBackgroundMode = viewModel::updateBackgroundMode,
                            onUpdateWallpaper = viewModel::updateWallpaper,
                            onUpdateTileTransparency = viewModel::updateTileTransparency,
                            onUpdateShowMoreTiles = viewModel::updateShowMoreTiles,
                            onUpdateUse24h = viewModel::updateUse24h,
                            onUpdateTileColorStyle = viewModel::updateTileColorStyle,
                            onUpdateLiveTileAnimations = viewModel::updateLiveTileAnimations,
                            onUpdateFlipCadence = viewModel::updateFlipCadence,
                            onClearCustomTileColors = viewModel::clearAllCustomTileColors,
                            onCustomizeStartTiles = {
                                onCloseApp()
                                viewModel.enterEditMode(null)
                            },
                            onResetStartTiles = viewModel::resetStartLayout,
                            onSetDefaultHome = viewModel::openDefaultHomeSettings
                        )
                    }
                }
            }
        }
    }
}
