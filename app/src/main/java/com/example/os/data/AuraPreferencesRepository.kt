package com.example.os.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.os.model.AlarmItem
import com.example.os.model.AuraAccent
import com.example.os.model.BackgroundMode
import com.example.os.model.LauncherSettings
import com.example.os.model.LiveTileFlipCadence
import com.example.os.model.OsNote
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import com.example.os.model.TileColorStyle
import com.example.os.model.TileSize
import com.example.os.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.metroDataStore: DataStore<Preferences> by preferencesDataStore(name = "metro10_os_prefs")

class AuraPreferencesRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val ACCENT = stringPreferencesKey("accent")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val BACKGROUND_MODE = stringPreferencesKey("background_mode")
        val TILE_TRANSPARENCY = floatPreferencesKey("tile_transparency")
        val SHOW_MORE_TILES = booleanPreferencesKey("show_more_tiles")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val PINNED_PACKAGES = stringSetPreferencesKey("pinned_packages")
        val START_TILES_JSON = stringPreferencesKey("start_tiles_json")
        val NOTES_JSON = stringPreferencesKey("notes_json")
        val ALARMS_JSON = stringPreferencesKey("alarms_json")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val TILE_COLOR_STYLE = stringPreferencesKey("tile_color_style")
        val LIVE_TILE_ANIMATIONS = booleanPreferencesKey("live_tile_animations")
        val FLIP_CADENCE = stringPreferencesKey("flip_cadence")
    }

    val settingsFlow: Flow<LauncherSettings> = context.metroDataStore.data.map { prefs ->
        val presetName = prefs[Keys.WALLPAPER_PRESET] ?: WallpaperPreset.HERO_BLUE.name
        val accentName = prefs[Keys.ACCENT] ?: AuraAccent.COBALT.name
        val bgModeName = prefs[Keys.BACKGROUND_MODE] ?: BackgroundMode.FULL_SCREEN.name
        val colorStyleName = prefs[Keys.TILE_COLOR_STYLE] ?: TileColorStyle.ACCENT_UNIFIED.name
        val cadenceName = prefs[Keys.FLIP_CADENCE] ?: LiveTileFlipCadence.NORMAL.name
        LauncherSettings(
            wallpaperPreset = runCatching { WallpaperPreset.valueOf(presetName) }
                .getOrDefault(WallpaperPreset.HERO_BLUE),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            accent = runCatching { AuraAccent.valueOf(accentName) }
                .getOrDefault(AuraAccent.COBALT),
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            backgroundMode = runCatching { BackgroundMode.valueOf(bgModeName) }
                .getOrDefault(BackgroundMode.FULL_SCREEN),
            tileTransparency = (prefs[Keys.TILE_TRANSPARENCY] ?: 0.28f).coerceIn(0f, 0.85f),
            showMoreTiles = prefs[Keys.SHOW_MORE_TILES] ?: true,
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
            pinnedPackages = prefs[Keys.PINNED_PACKAGES] ?: emptySet(),
            tileColorStyle = runCatching { TileColorStyle.valueOf(colorStyleName) }
                .getOrDefault(TileColorStyle.ACCENT_UNIFIED),
            liveTileAnimationsEnabled = prefs[Keys.LIVE_TILE_ANIMATIONS] ?: true,
            flipCadence = runCatching { LiveTileFlipCadence.valueOf(cadenceName) }
                .getOrDefault(LiveTileFlipCadence.NORMAL)
        )
    }

    val startTilesFlow: Flow<List<StartTile>> = context.metroDataStore.data.map { prefs ->
        val raw = prefs[Keys.START_TILES_JSON]
        if (raw.isNullOrBlank()) defaultStartTiles() else parseStartTilesJson(raw)
    }

    val notesFlow: Flow<List<OsNote>> = context.metroDataStore.data.map { prefs ->
        val raw = prefs[Keys.NOTES_JSON]
        if (raw.isNullOrBlank()) defaultNotes() else parseNotesJson(raw)
    }

    val alarmsFlow: Flow<List<AlarmItem>> = context.metroDataStore.data.map { prefs ->
        val raw = prefs[Keys.ALARMS_JSON]
        if (raw.isNullOrBlank()) defaultAlarms() else parseAlarmsJson(raw)
    }

    val weatherCityFlow: Flow<String> = context.metroDataStore.data.map { prefs ->
        prefs[Keys.WEATHER_CITY] ?: "Seattle"
    }

    suspend fun updateWallpaper(preset: WallpaperPreset, customUri: String? = null) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_PRESET] = preset.name
            if (customUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
            }
        }
    }

    suspend fun updateAccent(accent: AuraAccent) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.ACCENT] = accent.name
        }
    }

    suspend fun updateDarkTheme(isDark: Boolean) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = isDark
        }
    }

    suspend fun updateBackgroundMode(mode: BackgroundMode) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.BACKGROUND_MODE] = mode.name
        }
    }

    suspend fun updateTileTransparency(transparency: Float) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.TILE_TRANSPARENCY] = transparency.coerceIn(0f, 0.85f)
        }
    }

    suspend fun updateShowMoreTiles(showMore: Boolean) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.SHOW_MORE_TILES] = showMore
        }
    }

    suspend fun updateUse24HourClock(use24h: Boolean) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.USE_24H_CLOCK] = use24h
        }
    }

    suspend fun updateWeatherCity(city: String) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.WEATHER_CITY] = city
        }
    }

    suspend fun updateTileColorStyle(style: TileColorStyle) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.TILE_COLOR_STYLE] = style.name
        }
    }

    suspend fun updateLiveTileAnimations(enabled: Boolean) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.LIVE_TILE_ANIMATIONS] = enabled
        }
    }

    suspend fun updateFlipCadence(cadence: LiveTileFlipCadence) {
        context.metroDataStore.edit { prefs ->
            prefs[Keys.FLIP_CADENCE] = cadence.name
        }
    }

    suspend fun saveStartTiles(tiles: List<StartTile>) {
        val array = JSONArray()
        tiles.forEach { tile ->
            val obj = JSONObject()
                .put("id", tile.id)
                .put("title", tile.title)
                .put("size", tile.size.name)
                .put("flip", tile.liveFlipEnabled)
            if (tile.appId != null) obj.put("appId", tile.appId.name)
            if (tile.installedPackageName != null) obj.put("pkg", tile.installedPackageName)
            if (tile.customHexColor != null) obj.put("hex", tile.customHexColor)
            array.put(obj)
        }
        val pinned = tiles.mapNotNull { it.installedPackageName }.toSet()
        context.metroDataStore.edit { prefs ->
            prefs[Keys.START_TILES_JSON] = array.toString()
            prefs[Keys.PINNED_PACKAGES] = pinned
        }
    }

    suspend fun resetStartTiles(): List<StartTile> {
        val defaults = defaultStartTiles()
        saveStartTiles(defaults)
        return defaults
    }

    suspend fun saveNotes(notes: List<OsNote>) {
        val array = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject()
                .put("id", note.id)
                .put("title", note.title)
                .put("body", note.body)
                .put("updatedAt", note.updatedAt)
            array.put(obj)
        }
        context.metroDataStore.edit { prefs ->
            prefs[Keys.NOTES_JSON] = array.toString()
        }
    }

    suspend fun saveAlarms(alarms: List<AlarmItem>) {
        val array = JSONArray()
        alarms.forEach { alarm ->
            val obj = JSONObject()
                .put("id", alarm.id)
                .put("timeLabel", alarm.timeLabel)
                .put("label", alarm.label)
                .put("daysLabel", alarm.daysLabel)
                .put("isEnabled", alarm.isEnabled)
            array.put(obj)
        }
        context.metroDataStore.edit { prefs ->
            prefs[Keys.ALARMS_JSON] = array.toString()
        }
    }

    private fun parseStartTilesJson(raw: String): List<StartTile> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val appIdStr = obj.optString("appId").takeIf { it.isNotBlank() }
                    val appId = appIdStr?.let { runCatching { SystemAppId.valueOf(it) }.getOrNull() }
                    val pkg = obj.optString("pkg").takeIf { it.isNotBlank() }
                    val size = runCatching { TileSize.valueOf(obj.optString("size")) }
                        .getOrDefault(TileSize.MEDIUM)
                    val hex = if (obj.has("hex")) obj.optLong("hex") else null
                    val flip = if (obj.has("flip")) obj.optBoolean("flip", true) else true
                    add(
                        StartTile(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            size = size,
                            appId = appId,
                            installedPackageName = pkg,
                            customHexColor = hex,
                            liveFlipEnabled = flip
                        )
                    )
                }
            }.ifEmpty { defaultStartTiles() }
        }.getOrElse { defaultStartTiles() }
    }

    private fun parseNotesJson(raw: String): List<OsNote> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        OsNote(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            body = obj.optString("body"),
                            updatedAt = obj.optLong("updatedAt")
                        )
                    )
                }
            }
        }.getOrElse { defaultNotes() }
    }

    private fun parseAlarmsJson(raw: String): List<AlarmItem> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        AlarmItem(
                            id = obj.optString("id"),
                            timeLabel = obj.optString("timeLabel"),
                            label = obj.optString("label"),
                            daysLabel = obj.optString("daysLabel"),
                            isEnabled = obj.optBoolean("isEnabled")
                        )
                    )
                }
            }
        }.getOrElse { defaultAlarms() }
    }

    companion object {
        fun defaultStartTiles(): List<StartTile> = listOf(
            StartTile("tile_calendar", "Calendar", TileSize.MEDIUM, appId = SystemAppId.CALENDAR),
            StartTile("tile_weather", "Weather", TileSize.WIDE, appId = SystemAppId.WEATHER),
            StartTile("tile_messaging", "Messaging", TileSize.MEDIUM, appId = SystemAppId.MESSAGING),
            StartTile("tile_mail", "Mail", TileSize.MEDIUM, appId = SystemAppId.MAIL),
            StartTile("tile_phone", "Phone", TileSize.SMALL, appId = SystemAppId.PHONE),
            StartTile("tile_camera", "Camera", TileSize.SMALL, appId = SystemAppId.CAMERA),
            StartTile("tile_clock", "Clock", TileSize.SMALL, appId = SystemAppId.CLOCK),
            StartTile("tile_calc", "Calc", TileSize.SMALL, appId = SystemAppId.CALCULATOR),
            StartTile("tile_photos", "Photos", TileSize.LARGE, appId = SystemAppId.PHOTOS),
            StartTile("tile_people", "People", TileSize.MEDIUM, appId = SystemAppId.PEOPLE),
            StartTile("tile_music", "Music", TileSize.MEDIUM, appId = SystemAppId.MUSIC),
            StartTile("tile_health", "Device Health", TileSize.WIDE, appId = SystemAppId.SYSTEM_MONITOR),
            StartTile("tile_notes", "OneNote", TileSize.MEDIUM, appId = SystemAppId.NOTES),
            StartTile("tile_store", "Store", TileSize.SMALL, appId = SystemAppId.STORE),
            StartTile("tile_maps", "Maps", TileSize.SMALL, appId = SystemAppId.MAPS),
            StartTile("tile_ie", "Internet", TileSize.SMALL, appId = SystemAppId.INTERNET),
            StartTile("tile_settings", "Settings", TileSize.SMALL, appId = SystemAppId.SETTINGS),
            StartTile("tile_shell", "PowerShell", TileSize.SMALL, appId = SystemAppId.TERMINAL)
        )

        fun defaultNotes(): List<OsNote> = listOf(
            OsNote(
                id = "welcome_note",
                title = "Metro 10 Quick Guide",
                body = "Long-press any Live Tile on Start to resize it (Small, Medium, Wide), reorder, or unpin. Swipe down from the status bar for Action Center, or swipe left for the All Apps A-Z list.",
                updatedAt = System.currentTimeMillis()
            ),
            OsNote(
                id = "lumia_tips",
                title = "Personalization Tips",
                body = "Open Settings -> Personalization to switch between Full Screen wallpaper, classic Tile Picture parallax, or pure black OLED tiles.",
                updatedAt = System.currentTimeMillis() - 3_600_000L
            )
        )

        fun defaultAlarms(): List<AlarmItem> = listOf(
            AlarmItem("alarm_1", "07:00", "Morning Standup", "Weekdays", true),
            AlarmItem("alarm_2", "08:30", "Design Review", "Tue, Thu", false),
            AlarmItem("alarm_3", "21:30", "Wind Down", "Every day", true)
        )
    }
}
