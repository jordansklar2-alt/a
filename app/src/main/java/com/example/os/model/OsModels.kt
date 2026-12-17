package com.example.os.model

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import com.example.R

enum class SystemAppId(val title: String, val shortLabel: String, val defaultHex: Long) {
    CALENDAR("Calendar", "Calendar", 0xFF6B69D6),
    WEATHER("Weather", "Weather", 0xFF2D89EF),
    PHONE("Phone", "Phone", 0xFF00A300),
    MESSAGING("Messaging", "Messaging", 0xFF1BA1E2),
    MAIL("Mail", "Mail", 0xFF0078D7),
    CAMERA("Camera", "Camera", 0xFF5F5F63),
    PHOTOS("Photos", "Photos", 0xFFE3008C),
    PEOPLE("People", "People", 0xFF00ABA9),
    STORE("Store", "Store", 0xFFFF8C00),
    MAPS("Maps", "Maps", 0xFFE51400),
    INTERNET("Internet Explorer", "Internet", 0xFF0050EF),
    SETTINGS("Settings", "Settings", 0xFF5F5F63),
    CLOCK("Clock", "Clock", 0xFF00B294),
    CALCULATOR("Calculator", "Calc", 0xFFA200FF),
    MUSIC("Music", "Music", 0xFFC239B3),
    NOTES("OneNote", "OneNote", 0xFF7719AA),
    SYSTEM_MONITOR("Device Health", "Health", 0xFF107C10),
    TERMINAL("PowerShell", "Shell", 0xFF012456)
}

enum class TileSize(val label: String, val colSpan: Int, val rowSpan: Int) {
    SMALL("Small", 1, 1),
    MEDIUM("Medium", 2, 2),
    WIDE("Wide", 4, 2),
    LARGE("Large", 4, 4);

    fun next(): TileSize = when (this) {
        SMALL -> MEDIUM
        MEDIUM -> WIDE
        WIDE -> LARGE
        LARGE -> SMALL
    }
}

data class StartTile(
    val id: String,
    val title: String,
    val size: TileSize,
    val appId: SystemAppId? = null,
    val installedPackageName: String? = null,
    val customHexColor: Long? = null,
    val liveFlipEnabled: Boolean = true
)

enum class WallpaperPreset(val displayName: String, @DrawableRes val resId: Int?) {
    HERO_BLUE("Windows Hero", R.drawable.img_lumia_hero_blue_1797467043370),
    LUMIA_WAVES("Lumia Silk", R.drawable.img_lumia_waves_teal_1797467043809),
    AURORA("Aurora Glass", R.drawable.img_wallpaper_aurora_1797466901839),
    NEBULA("Obsidian Rim", R.drawable.img_wallpaper_nebula_1797466901114),
    HORIZON("Twilight Dune", R.drawable.img_wallpaper_horizon_1797466902357),
    CUSTOM("Custom Photo", null)
}

enum class BackgroundMode(val displayName: String, val description: String) {
    FULL_SCREEN("Full screen picture", "Wallpaper stretches behind translucent tiles"),
    TILE_PICTURE("Tile picture", "Wallpaper peeks cleanly inside your tiles"),
    NONE("Solid color", "Classic pure black or white backdrop with bold tiles")
}

enum class AuraAccent(val displayName: String, val hex: Long) {
    COBALT("Windows Blue", 0xFF0078D7),
    CYAN("Lumia Cyan", 0xFF00ABA9),
    TEAL("Metro Teal", 0xFF008299),
    EMERALD("Emerald", 0xFF008A00),
    LIME("Lime", 0xFFA4C400),
    AMBER("Amber", 0xFFF0A30A),
    CORAL("Coral Orange", 0xFFFA6800),
    CRIMSON("Crimson", 0xFFE51400),
    MAGENTA("Magenta", 0xFFD80073),
    VIOLET("Violet", 0xFFAA00FF),
    INDIGO("Indigo", 0xFF6A00FF),
    STEEL("Titanium Steel", 0xFF647687)
}

enum class TileColorStyle(val displayName: String, val description: String) {
    ACCENT_UNIFIED("System accent", "Tiles adopt your chosen Windows 10 accent color"),
    BRAND_MIX("App colors", "Each built-in app uses its classic Lumia tile color")
}

enum class LiveTileFlipCadence(val displayName: String, val speedMultiplier: Float) {
    BRISK("Brisk", 0.6f),
    NORMAL("Normal", 1.0f),
    RELAXED("Relaxed", 1.6f)
}

data class InstalledApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable?
)

data class SystemTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val networkLabel: String = "LTE",
    val isWifiConnected: Boolean = true,
    val usedRamMb: Long = 0L,
    val totalRamMb: Long = 1L,
    val freeStorageGb: Float = 0f,
    val totalStorageGb: Float = 1f,
    val deviceModel: String = "Lumia 950 XL",
    val androidVersion: String = "14",
    val sdkInt: Int = 34,
    val cpuAbi: String = "arm64-v8a",
    val uptimeSeconds: Long = 0L
)

data class OsNote(
    val id: String,
    val title: String,
    val body: String,
    val updatedAt: Long
)

data class OsNotification(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val targetApp: SystemAppId? = null
)

data class OsContact(
    val id: String,
    val name: String,
    val phone: String,
    val role: String,
    val status: String,
    val colorHex: Long
)

data class OsCallEntry(
    val id: String,
    val name: String,
    val phone: String,
    val typeLabel: String,
    val timeLabel: String,
    val isMissed: Boolean = false
)

data class OsMessageThread(
    val id: String,
    val senderName: String,
    val phone: String,
    val preview: String,
    val timeLabel: String,
    val unreadCount: Int = 0,
    val messages: List<ChatBubble> = emptyList()
)

data class ChatBubble(
    val id: String,
    val text: String,
    val isOutgoing: Boolean,
    val timestamp: String
)

data class OsMailItem(
    val id: String,
    val sender: String,
    val subject: String,
    val preview: String,
    val timeLabel: String,
    val isUnread: Boolean = true
)

data class OsCalendarEvent(
    val id: String,
    val title: String,
    val timeRange: String,
    val location: String,
    val dayOfMonth: String,
    val dayOfWeek: String
)

data class OsMusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationLabel: String,
    val colorHex: Long
)

data class WeatherForecastDay(
    val day: String,
    val condition: String,
    val highC: Int,
    val lowC: Int
)

data class WeatherSnapshot(
    val city: String,
    val tempC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val forecast: List<WeatherForecastDay>
)

data class AlarmItem(
    val id: String,
    val timeLabel: String,
    val label: String,
    val daysLabel: String,
    val isEnabled: Boolean
)

data class TerminalLine(
    val id: String,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false
)

data class QuickTogglesState(
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val flashlightEnabled: Boolean = false,
    val airplaneMode: Boolean = false,
    val locationEnabled: Boolean = true,
    val batterySaver: Boolean = false,
    val autoRotate: Boolean = true,
    val brightness: Float = 0.78f
)

data class LauncherSettings(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.HERO_BLUE,
    val customWallpaperUri: String? = null,
    val accent: AuraAccent = AuraAccent.COBALT,
    val isDarkTheme: Boolean = true,
    val backgroundMode: BackgroundMode = BackgroundMode.FULL_SCREEN,
    val tileTransparency: Float = 0.28f,
    val showMoreTiles: Boolean = true,
    val use24HourClock: Boolean = false,
    val pinnedPackages: Set<String> = emptySet(),
    val tileColorStyle: TileColorStyle = TileColorStyle.ACCENT_UNIFIED,
    val liveTileAnimationsEnabled: Boolean = true,
    val flipCadence: LiveTileFlipCadence = LiveTileFlipCadence.NORMAL
)
