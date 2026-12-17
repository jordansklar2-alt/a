package com.example.os

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.os.data.AuraPreferencesRepository
import com.example.os.data.SystemBridge
import com.example.os.data.WeatherRepository
import com.example.os.model.AlarmItem
import com.example.os.model.AuraAccent
import com.example.os.model.BackgroundMode
import com.example.os.model.ChatBubble
import com.example.os.model.InstalledApp
import com.example.os.model.LauncherSettings
import com.example.os.model.LiveTileFlipCadence
import com.example.os.model.OsCalendarEvent
import com.example.os.model.OsCallEntry
import com.example.os.model.OsContact
import com.example.os.model.OsMailItem
import com.example.os.model.OsMessageThread
import com.example.os.model.OsMusicTrack
import com.example.os.model.OsNote
import com.example.os.model.OsNotification
import com.example.os.model.QuickTogglesState
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import com.example.os.model.SystemTelemetry
import com.example.os.model.TerminalLine
import com.example.os.model.TileColorStyle
import com.example.os.model.TileSize
import com.example.os.model.WallpaperPreset
import com.example.os.model.WeatherSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MetroViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AuraPreferencesRepository(application.applicationContext)

    val settings: StateFlow<LauncherSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherSettings()
    )

    val startTiles: StateFlow<List<StartTile>> = prefs.startTilesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuraPreferencesRepository.defaultStartTiles()
    )

    val notes: StateFlow<List<OsNote>> = prefs.notesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuraPreferencesRepository.defaultNotes()
    )

    val alarms: StateFlow<List<AlarmItem>> = prefs.alarmsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuraPreferencesRepository.defaultAlarms()
    )

    private val _isLocked = MutableStateFlow(true)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _isActionCenterOpen = MutableStateFlow(false)
    val isActionCenterOpen: StateFlow<Boolean> = _isActionCenterOpen.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _activeApp = MutableStateFlow<SystemAppId?>(null)
    val activeApp: StateFlow<SystemAppId?> = _activeApp.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _isQuickPersonalizeOpen = MutableStateFlow(false)
    val isQuickPersonalizeOpen: StateFlow<Boolean> = _isQuickPersonalizeOpen.asStateFlow()

    private val _isAllAppsOpen = MutableStateFlow(false)
    val isAllAppsOpen: StateFlow<Boolean> = _isAllAppsOpen.asStateFlow()

    private val _selectedEditTileId = MutableStateFlow<String?>(null)
    val selectedEditTileId: StateFlow<String?> = _selectedEditTileId.asStateFlow()

    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    val currentTimeMillis: StateFlow<Long> = _currentTimeMillis.asStateFlow()

    private val _telemetry = MutableStateFlow(SystemBridge.readTelemetry(application.applicationContext))
    val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _weather = MutableStateFlow(WeatherRepository.fallbackSnapshot("Seattle"))
    val weather: StateFlow<WeatherSnapshot> = _weather.asStateFlow()

    private val _isWeatherLoading = MutableStateFlow(false)
    val isWeatherLoading: StateFlow<Boolean> = _isWeatherLoading.asStateFlow()

    private val _quickToggles = MutableStateFlow(QuickTogglesState())
    val quickToggles: StateFlow<QuickTogglesState> = _quickToggles.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private val _notifications = MutableStateFlow(seedNotifications())
    val notifications: StateFlow<List<OsNotification>> = _notifications.asStateFlow()

    private val _messages = MutableStateFlow(seedMessageThreads())
    val messages: StateFlow<List<OsMessageThread>> = _messages.asStateFlow()

    private val _mails = MutableStateFlow(seedMails())
    val mails: StateFlow<List<OsMailItem>> = _mails.asStateFlow()

    private val _callLogs = MutableStateFlow(seedCallLogs())
    val callLogs: StateFlow<List<OsCallEntry>> = _callLogs.asStateFlow()

    private val _contacts = MutableStateFlow(seedContacts())
    val contacts: StateFlow<List<OsContact>> = _contacts.asStateFlow()

    private val _calendarEvents = MutableStateFlow(seedCalendarEvents())
    val calendarEvents: StateFlow<List<OsCalendarEvent>> = _calendarEvents.asStateFlow()

    private val _musicTracks = MutableStateFlow(seedMusicTracks())
    val musicTracks: StateFlow<List<OsMusicTrack>> = _musicTracks.asStateFlow()

    private val _activeTrackId = MutableStateFlow("trk_1")
    val activeTrackId: StateFlow<String> = _activeTrackId.asStateFlow()

    private val _isMusicPlaying = MutableStateFlow(false)
    val isMusicPlaying: StateFlow<Boolean> = _isMusicPlaying.asStateFlow()

    private val _terminalLines = MutableStateFlow(
        listOf(
            TerminalLine("t0", "Windows PowerShell Mobile [Version 10.0.14393]"),
            TerminalLine("t1", "Lumia Hardware Shell • Type 'help' for commands.")
        )
    )
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

    init {
        viewModelScope.launch {
            _installedApps.value = SystemBridge.loadInstalledApps(getApplication())
        }
        viewModelScope.launch {
            val savedCity = prefs.weatherCityFlow.first()
            refreshWeather(savedCity)
        }
        viewModelScope.launch {
            while (true) {
                _currentTimeMillis.value = System.currentTimeMillis()
                delay(1_000L)
            }
        }
        viewModelScope.launch {
            while (true) {
                _telemetry.value = SystemBridge.readTelemetry(getApplication())
                delay(4_000L)
            }
        }
    }

    fun unlock() {
        _isLocked.value = false
    }

    fun lockDevice() {
        _isActionCenterOpen.value = false
        _isSearchOpen.value = false
        _isEditMode.value = false
        _isQuickPersonalizeOpen.value = false
        _isAllAppsOpen.value = false
        _selectedEditTileId.value = null
        _activeApp.value = null
        _isLocked.value = true
    }

    fun setActionCenterOpen(open: Boolean) {
        _isActionCenterOpen.value = open
    }

    fun setSearchOpen(open: Boolean) {
        _isSearchOpen.value = open
        if (open) {
            _isActionCenterOpen.value = false
            _isEditMode.value = false
            _isQuickPersonalizeOpen.value = false
            _isAllAppsOpen.value = false
        }
    }

    fun setQuickPersonalizeOpen(open: Boolean) {
        _isQuickPersonalizeOpen.value = open
        if (open) {
            _isEditMode.value = false
            _selectedEditTileId.value = null
            _isActionCenterOpen.value = false
            _isSearchOpen.value = false
            _isAllAppsOpen.value = false
        }
    }

    fun setAllAppsOpen(open: Boolean) {
        _isAllAppsOpen.value = open
        if (open) {
            _isEditMode.value = false
            _selectedEditTileId.value = null
            _isQuickPersonalizeOpen.value = false
            _isActionCenterOpen.value = false
            _isSearchOpen.value = false
        }
    }

    fun openSystemApp(appId: SystemAppId) {
        _isEditMode.value = false
        _isQuickPersonalizeOpen.value = false
        _isAllAppsOpen.value = false
        _selectedEditTileId.value = null
        _isActionCenterOpen.value = false
        _isSearchOpen.value = false
        _activeApp.value = appId
    }

    fun closeActiveApp() {
        _activeApp.value = null
    }

    fun launchInstalledApp(app: InstalledApp) {
        _isEditMode.value = false
        _isQuickPersonalizeOpen.value = false
        _isAllAppsOpen.value = false
        _isSearchOpen.value = false
        _isActionCenterOpen.value = false
        val launched = SystemBridge.launchApp(getApplication(), app)
        if (!launched) {
            showToast("Unable to launch ${app.label}")
        }
    }

    fun launchTile(tile: StartTile) {
        if (_isEditMode.value) {
            _selectedEditTileId.value = tile.id
            return
        }
        if (tile.appId != null) {
            openSystemApp(tile.appId)
        } else if (tile.installedPackageName != null) {
            val match = _installedApps.value.firstOrNull { it.packageName == tile.installedPackageName }
            if (match != null) {
                launchInstalledApp(match)
            } else {
                showToast("${tile.title} is not installed")
            }
        }
    }

    fun enterEditMode(tileId: String? = null) {
        _isQuickPersonalizeOpen.value = false
        _isEditMode.value = true
        _selectedEditTileId.value = tileId
    }

    fun exitEditMode() {
        _isEditMode.value = false
        _selectedEditTileId.value = null
    }

    fun resizeTile(tileId: String, newSize: TileSize) {
        viewModelScope.launch {
            val updated = startTiles.value.map { tile ->
                if (tile.id == tileId) tile.copy(size = newSize) else tile
            }
            prefs.saveStartTiles(updated)
            _selectedEditTileId.value = tileId
        }
    }

    fun cycleTileSize(tileId: String) {
        viewModelScope.launch {
            val updated = startTiles.value.map { tile ->
                if (tile.id == tileId) tile.copy(size = tile.size.next()) else tile
            }
            prefs.saveStartTiles(updated)
            _selectedEditTileId.value = tileId
        }
    }

    fun updateTileColor(tileId: String, customHexColor: Long?) {
        viewModelScope.launch {
            val updated = startTiles.value.map { tile ->
                if (tile.id == tileId) tile.copy(customHexColor = customHexColor) else tile
            }
            prefs.saveStartTiles(updated)
            _selectedEditTileId.value = tileId
        }
    }

    fun toggleTileLiveFlip(tileId: String) {
        viewModelScope.launch {
            val updated = startTiles.value.map { tile ->
                if (tile.id == tileId) tile.copy(liveFlipEnabled = !tile.liveFlipEnabled) else tile
            }
            prefs.saveStartTiles(updated)
            _selectedEditTileId.value = tileId
        }
    }

    fun clearAllCustomTileColors() {
        viewModelScope.launch {
            val updated = startTiles.value.map { tile ->
                if (tile.customHexColor != null) tile.copy(customHexColor = null) else tile
            }
            prefs.saveStartTiles(updated)
            showToast("All custom tile colors reset")
        }
    }

    fun moveTile(tileId: String, delta: Int) {
        viewModelScope.launch {
            val list = startTiles.value.toMutableList()
            val idx = list.indexOfFirst { it.id == tileId }
            if (idx == -1) return@launch
            val target = (idx + delta).coerceIn(0, list.lastIndex)
            if (target == idx) return@launch
            val item = list.removeAt(idx)
            list.add(target, item)
            prefs.saveStartTiles(list)
            _selectedEditTileId.value = tileId
        }
    }

    fun unpinTile(tileId: String) {
        viewModelScope.launch {
            val updated = startTiles.value.filterNot { it.id == tileId }
            prefs.saveStartTiles(updated)
            if (_selectedEditTileId.value == tileId) {
                _selectedEditTileId.value = null
            }
            showToast("Unpinned from Start")
        }
    }

    fun pinSystemApp(appId: SystemAppId) {
        viewModelScope.launch {
            val existing = startTiles.value
            if (existing.any { it.appId == appId }) {
                showToast("${appId.title} is already on Start")
                return@launch
            }
            val newTile = StartTile(
                id = "tile_${appId.name.lowercase()}_${System.currentTimeMillis()}",
                title = appId.shortLabel,
                size = TileSize.MEDIUM,
                appId = appId
            )
            prefs.saveStartTiles(existing + newTile)
            showToast("Pinned ${appId.title} to Start")
        }
    }

    fun togglePinInstalledApp(app: InstalledApp) {
        viewModelScope.launch {
            val existing = startTiles.value
            val already = existing.firstOrNull { it.installedPackageName == app.packageName }
            if (already != null) {
                prefs.saveStartTiles(existing.filterNot { it.id == already.id })
                showToast("Unpinned ${app.label}")
            } else {
                val newTile = StartTile(
                    id = "tile_pkg_${app.packageName}",
                    title = app.label,
                    size = TileSize.MEDIUM,
                    installedPackageName = app.packageName
                )
                prefs.saveStartTiles(existing + newTile)
                showToast("Pinned ${app.label} to Start")
            }
        }
    }

    fun resetStartLayout() {
        viewModelScope.launch {
            prefs.resetStartTiles()
            showToast("Start screen layout restored")
        }
    }

    fun refreshWeather(city: String = _weather.value.city) {
        viewModelScope.launch {
            _isWeatherLoading.value = true
            prefs.updateWeatherCity(city)
            val result = WeatherRepository.fetchWeather(city)
            _weather.value = result.getOrElse { WeatherRepository.fallbackSnapshot(city) }
            _isWeatherLoading.value = false
        }
    }

    fun markThreadRead(threadId: String) {
        _messages.update { threads ->
            threads.map { t -> if (t.id == threadId) t.copy(unreadCount = 0) else t }
        }
    }

    fun sendMessageReply(threadId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val nowStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        _messages.update { threads ->
            threads.map { t ->
                if (t.id == threadId) {
                    val bubble = ChatBubble(
                        id = "msg_${UUID.randomUUID()}",
                        text = trimmed,
                        isOutgoing = true,
                        timestamp = nowStr
                    )
                    t.copy(
                        preview = "You: $trimmed",
                        timeLabel = "Now",
                        unreadCount = 0,
                        messages = t.messages + bubble
                    )
                } else t
            }
        }
    }

    fun openSystemSms(phone: String, body: String = "") {
        val ctx = getApplication<Application>()
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).apply {
                if (body.isNotBlank()) putExtra("sms_body", body)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            ctx.startActivity(intent)
        }.onFailure {
            showToast("No external SMS app available")
        }
    }

    fun markMailRead(mailId: String) {
        _mails.update { list ->
            list.map { item -> if (item.id == mailId) item.copy(isUnread = false) else item }
        }
    }

    fun dialNumber(number: String, contactName: String? = null, launchSystemDialer: Boolean = false) {
        val clean = number.trim()
        if (clean.isEmpty()) return
        val matchedName = contactName
            ?: _contacts.value.firstOrNull { it.phone.replace("[^0-9+]".toRegex(), "") == clean.replace("[^0-9+]".toRegex(), "") }?.name
            ?: clean
        val nowStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        _callLogs.update { logs ->
            listOf(
                OsCallEntry(
                    id = "call_${UUID.randomUUID()}",
                    name = matchedName,
                    phone = clean,
                    typeLabel = "outgoing · $nowStr",
                    timeLabel = nowStr,
                    isMissed = false
                )
            ) + logs
        }
        if (launchSystemDialer) {
            val ctx = getApplication<Application>()
            runCatching {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                ctx.startActivity(intent)
            }.onFailure {
                showToast("Dialer unavailable")
            }
        } else {
            showToast("Calling $matchedName…")
        }
    }

    fun addCalendarEvent(title: String, timeRange: String, location: String) {
        if (title.isBlank()) return
        val now = Date()
        val dom = SimpleDateFormat("d", Locale.US).format(now)
        val dow = SimpleDateFormat("EEEE", Locale.US).format(now)
        val item = OsCalendarEvent(
            id = "ev_${UUID.randomUUID()}",
            title = title.trim(),
            timeRange = timeRange.ifBlank { "5:00 pm" },
            location = location.ifBlank { "Lumia Calendar" },
            dayOfMonth = dom,
            dayOfWeek = dow
        )
        _calendarEvents.update { it + item }
        showToast("Event added to Calendar")
    }

    fun addContact(name: String, phone: String, role: String) {
        if (name.isBlank() || phone.isBlank()) return
        val colors = listOf(0xFF0078D7, 0xFF00ABA9, 0xFFE3008C, 0xFF008A00, 0xFFF0A30A)
        val contact = OsContact(
            id = "c_${UUID.randomUUID()}",
            name = name.trim(),
            phone = phone.trim(),
            role = role.ifBlank { "mobile" },
            status = "Available on Metro 10",
            colorHex = colors[_contacts.value.size % colors.size]
        )
        _contacts.update { (it + contact).sortedBy { c -> c.name.lowercase() } }
        showToast("Saved ${contact.name}")
    }

    fun saveNote(id: String?, title: String, body: String) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { "Untitled Note" }
            val current = notes.value.toMutableList()
            val idx = if (id != null) current.indexOfFirst { it.id == id } else -1
            val note = OsNote(
                id = id ?: "note_${UUID.randomUUID()}",
                title = cleanTitle,
                body = body.trim(),
                updatedAt = System.currentTimeMillis()
            )
            if (idx >= 0) current[idx] = note else current.add(0, note)
            prefs.saveNotes(current)
            showToast("Note saved")
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            prefs.saveNotes(notes.value.filterNot { it.id == id })
            showToast("Note deleted")
        }
    }

    fun toggleAlarm(id: String) {
        viewModelScope.launch {
            val updated = alarms.value.map { a ->
                if (a.id == id) a.copy(isEnabled = !a.isEnabled) else a
            }
            prefs.saveAlarms(updated)
        }
    }

    fun addAlarm(timeLabel: String, label: String, daysLabel: String) {
        viewModelScope.launch {
            val alarm = AlarmItem(
                id = "alarm_${UUID.randomUUID()}",
                timeLabel = timeLabel.ifBlank { "09:00" },
                label = label.ifBlank { "Alarm" },
                daysLabel = daysLabel.ifBlank { "Once" },
                isEnabled = true
            )
            prefs.saveAlarms(alarms.value + alarm)
            showToast("Alarm set for ${alarm.timeLabel}")
        }
    }

    fun selectTrack(trackId: String) {
        _activeTrackId.value = trackId
        _isMusicPlaying.value = true
    }

    fun toggleMusicPlay() {
        _isMusicPlaying.update { !it }
    }

    fun dismissNotification(id: String) {
        _notifications.update { list -> list.filterNot { it.id == id } }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    fun pushDemoNotification(
        appName: String,
        title: String,
        body: String,
        targetApp: SystemAppId? = null
    ) {
        val nowStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val notif = OsNotification(
            id = "n_${UUID.randomUUID()}",
            appName = appName,
            title = title,
            body = body,
            timeLabel = nowStr,
            targetApp = targetApp
        )
        _notifications.update { listOf(notif) + it }
    }

    fun toggleWifi() {
        _quickToggles.update { it.copy(wifiEnabled = !it.wifiEnabled) }
    }

    fun toggleBluetooth() {
        _quickToggles.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
    }

    fun toggleFlashlight() {
        val next = !_quickToggles.value.flashlightEnabled
        val result = SystemBridge.toggleFlashlight(getApplication(), next)
        _quickToggles.update { it.copy(flashlightEnabled = next) }
        if (result.isFailure) {
            showToast("Flashlight toggled (emulated)")
        }
    }

    fun toggleAirplane() {
        _quickToggles.update {
            val next = !it.airplaneMode
            it.copy(
                airplaneMode = next,
                wifiEnabled = if (next) false else true,
                bluetoothEnabled = if (next) false else true
            )
        }
    }

    fun toggleLocation() {
        _quickToggles.update { it.copy(locationEnabled = !it.locationEnabled) }
    }

    fun toggleBatterySaver() {
        _quickToggles.update { it.copy(batterySaver = !it.batterySaver) }
    }

    fun toggleAutoRotate() {
        _quickToggles.update { it.copy(autoRotate = !it.autoRotate) }
    }

    fun updateBrightness(value: Float) {
        _quickToggles.update { it.copy(brightness = value.coerceIn(0.15f, 1f)) }
    }

    fun updateAccent(accent: AuraAccent) {
        viewModelScope.launch { prefs.updateAccent(accent) }
    }

    fun updateDarkTheme(isDark: Boolean) {
        viewModelScope.launch { prefs.updateDarkTheme(isDark) }
    }

    fun updateBackgroundMode(mode: BackgroundMode) {
        viewModelScope.launch { prefs.updateBackgroundMode(mode) }
    }

    fun updateWallpaper(preset: WallpaperPreset, customUri: String? = null) {
        viewModelScope.launch { prefs.updateWallpaper(preset, customUri) }
    }

    fun updateTileTransparency(value: Float) {
        viewModelScope.launch { prefs.updateTileTransparency(value) }
    }

    fun updateShowMoreTiles(showMore: Boolean) {
        viewModelScope.launch { prefs.updateShowMoreTiles(showMore) }
    }

    fun updateUse24h(use24h: Boolean) {
        viewModelScope.launch { prefs.updateUse24HourClock(use24h) }
    }

    fun updateTileColorStyle(style: TileColorStyle) {
        viewModelScope.launch { prefs.updateTileColorStyle(style) }
    }

    fun updateLiveTileAnimations(enabled: Boolean) {
        viewModelScope.launch { prefs.updateLiveTileAnimations(enabled) }
    }

    fun updateFlipCadence(cadence: LiveTileFlipCadence) {
        viewModelScope.launch { prefs.updateFlipCadence(cadence) }
    }

    fun openDefaultHomeSettings() {
        val ok = SystemBridge.openSystemSettings(getApplication(), Settings.ACTION_HOME_SETTINGS)
        if (!ok) {
            SystemBridge.openSystemSettings(getApplication(), Settings.ACTION_SETTINGS)
        }
    }

    fun runTerminalCommand(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        val cmdLine = TerminalLine("c_${UUID.randomUUID()}", "PS C:\\Lumia> $cmd", isCommand = true)
        val lower = cmd.lowercase()
        if (lower == "clear" || lower == "cls") {
            _terminalLines.value = listOf(
                TerminalLine("t_clr", "Console cleared. Type 'help' for commands.")
            )
            return
        }
        val output: List<TerminalLine> = when {
            lower == "help" -> listOf(
                TerminalLine(id(), "Available commands:"),
                TerminalLine(id(), "  neofetch  - Metro 10 & hardware summary"),
                TerminalLine(id(), "  sysinfo   - Live RAM, battery & storage telemetry"),
                TerminalLine(id(), "  weather   - Current Live Tile weather snapshot"),
                TerminalLine(id(), "  apps      - Count installed Android + Lumia apps"),
                TerminalLine(id(), "  notify    - Push a live notification to Action Center"),
                TerminalLine(id(), "  theme     - Toggle Dark / Light Metro theme"),
                TerminalLine(id(), "  lock      - Lock the device immediately"),
                TerminalLine(id(), "  clear     - Clear terminal output")
            )
            lower == "neofetch" -> {
                val t = _telemetry.value
                listOf(
                    TerminalLine(id(), "  +----+----+   OS: Metro 10 Mobile (Build 14393)"),
                    TerminalLine(id(), "  |    |    |   Host: ${t.deviceModel}"),
                    TerminalLine(id(), "  +----+----+   Kernel: Android ${t.androidVersion} (API ${t.sdkInt})"),
                    TerminalLine(id(), "  |    |    |   RAM: ${t.usedRamMb}MB / ${t.totalRamMb}MB"),
                    TerminalLine(id(), "  +----+----+   Accent: ${settings.value.accent.displayName}")
                )
            }
            lower == "sysinfo" -> {
                val t = _telemetry.value
                listOf(
                    TerminalLine(id(), "Battery : ${t.batteryPercent}% (${if (t.isCharging) "Charging" else "Discharging"})"),
                    TerminalLine(id(), "Network : ${t.networkLabel}"),
                    TerminalLine(id(), "Memory  : ${t.usedRamMb} MB / ${t.totalRamMb} MB"),
                    TerminalLine(id(), "Storage : ${String.format(Locale.US, "%.1f", t.freeStorageGb)} GB free / ${String.format(Locale.US, "%.1f", t.totalStorageGb)} GB"),
                    TerminalLine(id(), "Uptime  : ${t.uptimeSeconds}s (${t.cpuAbi})")
                )
            }
            lower == "weather" -> {
                val w = _weather.value
                listOf(
                    TerminalLine(id(), "${w.city}: ${w.tempC}°C (${w.condition})"),
                    TerminalLine(id(), "High ${w.highC}° · Low ${w.lowC}° · Wind ${w.windKmh} km/h")
                )
            }
            lower == "apps" -> listOf(
                TerminalLine(id(), "Built-in Lumia hubs : ${SystemAppId.entries.size}"),
                TerminalLine(id(), "Android apps found  : ${_installedApps.value.size}"),
                TerminalLine(id(), "Pinned Start tiles  : ${startTiles.value.size}")
            )
            lower == "notify" -> {
                pushDemoNotification(
                    appName = "PowerShell",
                    title = "Shell Trigger",
                    body = "Live notification dispatched to Action Center & Tiles.",
                    targetApp = SystemAppId.TERMINAL
                )
                listOf(TerminalLine(id(), "Dispatched notification to Action Center."))
            }
            lower == "theme" -> {
                val nextDark = !settings.value.isDarkTheme
                updateDarkTheme(nextDark)
                listOf(TerminalLine(id(), "Switched theme to ${if (nextDark) "Dark" else "Light"}."))
            }
            lower == "lock" -> {
                lockDevice()
                emptyList()
            }
            else -> listOf(
                TerminalLine(id(), "Unknown command '$cmd'. Type 'help'.", isError = true)
            )
        }
        _terminalLines.update { (it + cmdLine + output).takeLast(60) }
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _statusToast.value = message
            delay(2_400L)
            if (_statusToast.value == message) {
                _statusToast.value = null
            }
        }
    }

    private fun id() = "ln_${UUID.randomUUID()}"

    private fun seedNotifications() = listOf(
        OsNotification("n1", "Mail", "Work · Q1 planning notes", "Updated Lumia roadmap slides attached for review.", "10m", SystemAppId.MAIL),
        OsNotification("n2", "Messaging", "Mom", "Dinner at 7? Let me know if you're free.", "22m", SystemAppId.MESSAGING),
        OsNotification("n3", "Calendar", "Team standup", "Today at 9:00 am · Studio Room 4", "1h", SystemAppId.CALENDAR),
        OsNotification("n4", "Phone", "Missed call", "Alex Morgan tried to reach you", "Yesterday", SystemAppId.PHONE)
    )

    private fun seedMessageThreads() = listOf(
        OsMessageThread(
            id = "m1",
            senderName = "Mom",
            phone = "+1 206 555 0142",
            preview = "Dinner at 7?",
            timeLabel = "10:42 am",
            unreadCount = 1,
            messages = listOf(
                ChatBubble("b1", "Hey! Are you around tonight?", false, "10:40 am"),
                ChatBubble("b2", "Dinner at 7?", false, "10:42 am")
            )
        ),
        OsMessageThread(
            id = "m2",
            senderName = "Alex Morgan",
            phone = "+1 206 555 0198",
            preview = "Sent you the photos from the hike",
            timeLabel = "9:15 am",
            unreadCount = 1,
            messages = listOf(
                ChatBubble("b3", "Sent you the photos from the hike", false, "9:15 am"),
                ChatBubble("b4", "Awesome, checking Photos tile now!", true, "9:18 am")
            )
        ),
        OsMessageThread(
            id = "m3",
            senderName = "Sam Patel",
            phone = "+1 206 555 0175",
            preview = "On my way to the coffee shop",
            timeLabel = "Yesterday",
            unreadCount = 0,
            messages = listOf(
                ChatBubble("b5", "On my way to the coffee shop", false, "Yesterday")
            )
        )
    )

    private fun seedMails() = listOf(
        OsMailItem("mail1", "Work Team", "Q1 planning notes", "Hi team, attached are the updated Metro 10 design milestones and tile specs.", "10:15 am", true),
        OsMailItem("mail2", "Lumia Insider", "Weekly picks for you", "Explore fresh photography presets and wallpaper drops for your Start screen.", "8:30 am", true),
        OsMailItem("mail3", "Jordan Lee", "Re: weekend plans", "Saturday morning ferry sounds great—let's check the Weather tile Friday night.", "Yesterday", true),
        OsMailItem("mail4", "Cloud Sync", "Backup complete", "Your OneNote notebooks and Start tile layout are safely synced.", "Mon", false)
    )

    private fun seedCallLogs() = listOf(
        OsCallEntry("cl1", "Mom", "+1 206 555 0142", "mobile · 10:42 am", "10:42 am", false),
        OsCallEntry("cl2", "Alex Morgan", "+1 206 555 0198", "missed · yesterday", "Yesterday", true),
        OsCallEntry("cl3", "Dentist Office", "+1 206 555 0110", "outgoing · Monday", "Mon", false)
    )

    private fun seedContacts() = listOf(
        OsContact("c1", "Alex Morgan", "+1 206 555 0198", "mobile", "Hiking at Snoqualmie Pass", 0xFF0078D7),
        OsContact("c2", "Jordan Lee", "+1 206 555 0164", "work", "Reviewing Metro 10 builds", 0xFF00ABA9),
        OsContact("c3", "Mom", "+1 206 555 0142", "mobile", "Available", 0xFFE3008C),
        OsContact("c4", "Sam Patel", "+1 206 555 0175", "home", "In a meeting until 3 pm", 0xFF008A00)
    )

    private fun seedCalendarEvents(): List<OsCalendarEvent> {
        val now = Date()
        val dom = SimpleDateFormat("d", Locale.US).format(now)
        val dow = SimpleDateFormat("EEEE", Locale.US).format(now)
        return listOf(
            OsCalendarEvent("e1", "Team standup", "9:00 am – 9:30 am", "Studio Room 4", dom, dow),
            OsCalendarEvent("e2", "Lunch with Sam", "12:30 pm – 1:15 pm", "Pike Market Cafe", dom, dow),
            OsCalendarEvent("e3", "Dentist appointment", "3:00 pm – 3:45 pm", "Downtown Clinic", dom, dow),
            OsCalendarEvent("e4", "Dinner with Mom", "7:30 pm – 9:00 pm", "Waterfront Bistro", dom, dow)
        )
    }

    private fun seedMusicTracks() = listOf(
        OsMusicTrack("trk_1", "Blue Hour", "Northline", "Midnight Glass", "3:42", 0xFF0078D7),
        OsMusicTrack("trk_2", "Glass Coast", "Mira Vale", "Tidal Echoes", "4:15", 0xFF00ABA9),
        OsMusicTrack("trk_3", "Night Transit", "Echo Park", "Metro Lines", "3:18", 0xFFC239B3),
        OsMusicTrack("trk_4", "Cyan Horizon", "Lumia Collective", "PureTone", "5:04", 0xFFE3008C)
    )
}
