package com.example.os.ui.apps

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.model.AuraAccent
import com.example.os.model.BackgroundMode
import com.example.os.model.LauncherSettings
import com.example.os.model.LiveTileFlipCadence
import com.example.os.model.SystemTelemetry
import com.example.os.model.TerminalLine
import com.example.os.model.TileColorStyle
import com.example.os.model.WallpaperPreset
import java.util.Locale

@Composable
fun CalculatorApp() {
    var expression by remember { mutableStateOf("") }

    fun evaluateExpr(raw: String): String {
        if (raw.isBlank()) return "0"
        return runCatching {
            val tokens = raw.replace("×", "*").replace("÷", "/").replace("−", "-")
            val result = simpleEval(tokens)
            if (result % 1.0 == 0.0) result.toLong().toString()
            else String.format(Locale.US, "%.6f", result).trimEnd('0').trimEnd('.')
        }.getOrElse { "Error" }
    }

    val rows = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "−"),
        listOf("C", "0", ".", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = expression.ifEmpty { "0" },
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                maxLines = 2
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    when (key) {
                                        "C" -> expression = ""
                                        else -> {
                                            if (expression == "Error") expression = ""
                                            expression += key
                                        }
                                    }
                                }
                                .testTag("calc_key_$key"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { expression = evaluateExpr(expression) }
                    .testTag("calc_key_equals"),
                contentAlignment = Alignment.Center
            ) {
                Text("=", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
        }
    }
}

private fun simpleEval(expr: String): Double {
    var pos = -1
    var ch = 0

    fun nextChar() {
        pos++
        ch = if (pos < expr.length) expr[pos].code else -1
    }

    fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parseExpression(): Double {
        var x: Double
        fun parseTerm(): Double {
            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()
                val startPos = pos
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                if (startPos == pos) throw IllegalArgumentException("Unexpected char")
                return expr.substring(startPos, pos).toDouble()
            }
            var t = parseFactor()
            while (true) {
                t = when {
                    eat('*'.code) -> t * parseFactor()
                    eat('/'.code) -> t / parseFactor()
                    else -> return t
                }
            }
        }
        x = parseTerm()
        while (true) {
            x = when {
                eat('+'.code) -> x + parseTerm()
                eat('-'.code) -> x - parseTerm()
                else -> return x
            }
        }
    }

    nextChar()
    val res = parseExpression()
    if (pos < expr.length) throw IllegalArgumentException("Trailing chars")
    return res
}

@Composable
fun DeviceHealthApp(telemetry: SystemTelemetry) {
    val ramProgress = (telemetry.usedRamMb.toFloat() / telemetry.totalRamMb.toFloat()).coerceIn(0f, 1f)
    val usedStorage = (telemetry.totalStorageGb - telemetry.freeStorageGb).coerceAtLeast(0f)
    val storageProgress = (usedStorage / telemetry.totalStorageGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HealthGaugeCard(
            title = "Battery",
            value = "${telemetry.batteryPercent}% · ${if (telemetry.isCharging) "Charging" else "On battery"}",
            progress = telemetry.batteryPercent / 100f
        )
        HealthGaugeCard(
            title = "Memory (RAM)",
            value = "${telemetry.usedRamMb} MB / ${telemetry.totalRamMb} MB",
            progress = ramProgress
        )
        HealthGaugeCard(
            title = "Internal Storage",
            value = "${String.format(Locale.US, "%.1f", telemetry.freeStorageGb)} GB free of ${String.format(Locale.US, "%.1f", telemetry.totalStorageGb)} GB",
            progress = storageProgress
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("hardware & os", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Device: ${telemetry.deviceModel}", style = MaterialTheme.typography.bodyLarge)
            Text("Kernel: Android ${telemetry.androidVersion} (API ${telemetry.sdkInt})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Architecture: ${telemetry.cpuAbi}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Network: ${telemetry.networkLabel}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Uptime: ${telemetry.uptimeSeconds / 60} min", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HealthGaugeCard(title: String, value: String, progress: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light))
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

@Composable
fun PowerShellApp(
    lines: List<TerminalLine>,
    onExecuteCommand: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val quickCommands = listOf("neofetch", "sysinfo", "weather", "notify", "theme", "clear")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF01162E))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickCommands.forEach { cmd ->
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .background(Color(0xFF0B3566))
                        .clickable { onExecuteCommand(cmd) }
                        .padding(horizontal = 12.dp)
                        .testTag("ps_chip_$cmd"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(cmd, style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(lines, key = { it.id }) { line ->
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = when {
                        line.isError -> Color(0xFFFF6B6B)
                        line.isCommand -> Color(0xFF56B6C2)
                        else -> Color(0xFFE6EDF3)
                    }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF082240))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("PS> ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF56B6C2))
            Box(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                if (input.isEmpty()) {
                    Text("type command (help)…", style = MaterialTheme.typography.labelSmall, color = Color(0xFF7B93B0))
                }
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 13.sp),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("powershell_input")
                )
            }
            IconButton(
                onClick = {
                    onExecuteCommand(input)
                    input = ""
                },
                modifier = Modifier.testTag("powershell_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Run command", tint = Color.White)
            }
        }
    }
}

@Composable
fun SettingsApp(
    settings: LauncherSettings,
    onUpdateAccent: (AuraAccent) -> Unit,
    onUpdateDarkTheme: (Boolean) -> Unit,
    onUpdateBackgroundMode: (BackgroundMode) -> Unit,
    onUpdateWallpaper: (WallpaperPreset, String?) -> Unit,
    onUpdateTileTransparency: (Float) -> Unit,
    onUpdateShowMoreTiles: (Boolean) -> Unit,
    onUpdateUse24h: (Boolean) -> Unit,
    onUpdateTileColorStyle: (TileColorStyle) -> Unit,
    onUpdateLiveTileAnimations: (Boolean) -> Unit,
    onUpdateFlipCadence: (LiveTileFlipCadence) -> Unit,
    onClearCustomTileColors: () -> Unit,
    onCustomizeStartTiles: () -> Unit,
    onResetStartTiles: () -> Unit,
    onSetDefaultHome: () -> Unit
) {
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateWallpaper(WallpaperPreset.CUSTOM, uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dark / Light Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Dark theme", style = MaterialTheme.typography.titleMedium)
                Text("OLED black vs crisp daylight Metro", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = settings.isDarkTheme,
                onCheckedChange = onUpdateDarkTheme,
                modifier = Modifier.testTag("switch_dark_theme")
            )
        }

        // Accent Swatches
        Column {
            Text("Accent color", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuraAccent.entries.forEach { accent ->
                    val selected = settings.accent == accent
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(accent.hex))
                            .then(
                                if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onBackground)
                                else Modifier
                            )
                            .clickable { onUpdateAccent(accent) }
                            .testTag("accent_${accent.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = accent.displayName, tint = Color.White)
                        }
                    }
                }
            }
        }

        // Tile Color Style
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tile color mode", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            TileColorStyle.entries.forEach { style ->
                val selected = settings.tileColorStyle == style
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        .clickable { onUpdateTileColorStyle(style) }
                        .padding(12.dp)
                        .testTag("tile_color_style_${style.name}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(style.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(style.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Live Tile Animations & Cadence
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Tile flipping", style = MaterialTheme.typography.titleMedium)
                    Text("Periodic 3D flip animations on Start", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = settings.liveTileAnimationsEnabled,
                    onCheckedChange = onUpdateLiveTileAnimations,
                    modifier = Modifier.testTag("switch_live_tile_animations")
                )
            }
            if (settings.liveTileAnimationsEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LiveTileFlipCadence.entries.forEach { cadence ->
                        val selected = settings.flipCadence == cadence
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onUpdateFlipCadence(cadence) }
                                .testTag("settings_cadence_${cadence.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cadence.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Background Mode
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Start background", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            BackgroundMode.entries.forEach { mode ->
                val selected = settings.backgroundMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        .clickable { onUpdateBackgroundMode(mode) }
                        .padding(12.dp)
                        .testTag("bg_mode_${mode.name}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(mode.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Wallpaper Presets + Photo Picker
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Wallpaper", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperPreset.entries.filter { it.resId != null }.forEach { preset ->
                    val selected = settings.wallpaperPreset == preset
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onUpdateWallpaper(preset, null) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .border(1.dp, MaterialTheme.colorScheme.primary)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("Pick photo", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Tile Transparency
        Column {
            Text(
                text = "Tile transparency (${(settings.tileTransparency * 100).toInt()}%)",
                style = MaterialTheme.typography.titleMedium
            )
            Slider(
                value = settings.tileTransparency,
                onValueChange = onUpdateTileTransparency,
                valueRange = 0f..0.72f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        // Show More Tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Show more tiles", style = MaterialTheme.typography.titleMedium)
                Text("6-column dense Lumia grid vs classic 4-column", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = settings.showMoreTiles,
                onCheckedChange = onUpdateShowMoreTiles,
                modifier = Modifier.testTag("switch_more_tiles")
            )
        }

        // 24h Clock
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("24-hour clock", style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = settings.use24HourClock,
                onCheckedChange = onUpdateUse24h
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        // Start Layout Actions
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onCustomizeStartTiles)
                    .testTag("settings_resize_tiles_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text("Resize Start tiles", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline)
                    .clickable(onClick = onResetStartTiles)
                    .testTag("settings_reset_tiles_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text("Reset layout", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .clickable(onClick = onClearCustomTileColors)
                .testTag("settings_clear_tile_colors_btn"),
            contentAlignment = Alignment.Center
        ) {
            Text("Reset per-tile custom colors", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(1.dp, MaterialTheme.colorScheme.primary)
                .clickable(onClick = onSetDefaultHome)
                .testTag("set_default_home_btn"),
            contentAlignment = Alignment.Center
        ) {
            Text("Set Metro 10 as Default Home Launcher", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(16.dp))
    }
}
