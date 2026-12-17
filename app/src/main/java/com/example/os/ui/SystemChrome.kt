package com.example.os.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.os.model.BackgroundMode
import com.example.os.model.InstalledApp
import com.example.os.model.LauncherSettings
import com.example.os.model.QuickTogglesState
import com.example.os.model.SystemAppId
import com.example.os.model.SystemTelemetry
import com.example.os.model.WallpaperPreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MetroWallpaperBackdrop(
    settings: LauncherSettings,
    blurIntensity: Float = 0.35f,
    modifier: Modifier = Modifier
) {
    val baseBg = MaterialTheme.colorScheme.background
    val accentColor = MaterialTheme.colorScheme.primary
    val clampedIntensity = blurIntensity.coerceIn(0f, 1f)
    val animatedBlurDp by androidx.compose.animation.core.animateDpAsState(
        targetValue = (8f + 18f * clampedIntensity).dp,
        animationSpec = androidx.compose.animation.core.tween(320),
        label = "backdrop_blur"
    )
    val blurMod = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        Modifier.blur(animatedBlurDp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        if (settings.backgroundMode == BackgroundMode.FULL_SCREEN) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
            ) {
                if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(settings.customWallpaperUri),
                        contentDescription = "Custom wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (settings.wallpaperPreset.resId != null) {
                    Image(
                        painter = painterResource(id = settings.wallpaperPreset.resId),
                        contentDescription = settings.wallpaperPreset.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Signature Windows 10 Mobile translucent accent-colored frosted wash
            val accentWashAlpha = (0.20f + 0.16f * clampedIntensity).coerceIn(0.18f, 0.42f)
            val baseScrimAlpha = if (settings.isDarkTheme) {
                (0.38f + 0.24f * clampedIntensity).coerceIn(0.35f, 0.68f)
            } else {
                (0.28f + 0.22f * clampedIntensity).coerceIn(0.25f, 0.56f)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = accentWashAlpha),
                                if (settings.isDarkTheme) Color.Black.copy(alpha = baseScrimAlpha)
                                else Color.White.copy(alpha = baseScrimAlpha),
                                accentColor.copy(alpha = accentWashAlpha * 0.85f)
                            )
                        )
                    )
            )
        } else {
            // Subtle accent glow in solid/tile-picture modes when overlay/app list is active
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (settings.isDarkTheme) 0.14f + 0.08f * clampedIntensity else 0.09f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Authentic Windows 10 Mobile (Lumia) Status Bar:
 * Left: 5-bar cellular signal + LTE/data + Wi-Fi + active BT/Location + unread notification glyphs
 * Right: Battery % + horizontal Lumia battery icon + clock
 */
@Composable
fun MetroStatusBar(
    currentTimeMillis: Long,
    use24Hour: Boolean,
    telemetry: SystemTelemetry,
    quickToggles: QuickTogglesState,
    unreadMailCount: Int,
    unreadMessageCount: Int,
    onOpenActionCenter: () -> Unit,
    modifier: Modifier = Modifier,
    transparentBackground: Boolean = false
) {
    val pattern = if (use24Hour) "HH:mm" else "h:mm"
    val timeText = remember(currentTimeMillis / 1000L, use24Hour) {
        SimpleDateFormat(pattern, Locale.US).format(Date(currentTimeMillis))
    }
    val fg = if (transparentBackground) Color.White else MaterialTheme.colorScheme.onBackground
    val barBg = if (transparentBackground) Color.Transparent else MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(26.dp)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount > 10f) onOpenActionCenter()
                    }
                }
                .clickable(onClick = onOpenActionCenter)
                .padding(horizontal = 10.dp)
                .testTag("status_bar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Signal bars + LTE + Wi-Fi + tiny status glyphs + notification badges
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (quickToggles.airplaneMode) {
                    Icon(
                        imageVector = Icons.Filled.AirplanemodeActive,
                        contentDescription = "Airplane mode",
                        tint = fg,
                        modifier = Modifier.size(13.dp)
                    )
                } else {
                    LumiaSignalBars(tint = fg, activeBars = 4)
                    Text(
                        text = if (telemetry.networkLabel.equals("Offline", true)) "" else "LTE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        ),
                        color = fg
                    )
                }

                if (quickToggles.wifiEnabled && !quickToggles.airplaneMode) {
                    Icon(
                        imageVector = Icons.Filled.Wifi,
                        contentDescription = "Wi-Fi",
                        tint = fg,
                        modifier = Modifier.size(13.dp)
                    )
                }

                if (quickToggles.bluetoothEnabled && !quickToggles.airplaneMode) {
                    Icon(
                        imageVector = Icons.Filled.Bluetooth,
                        contentDescription = "Bluetooth on",
                        tint = fg.copy(alpha = 0.85f),
                        modifier = Modifier.size(11.dp)
                    )
                }

                if (quickToggles.locationEnabled) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Location active",
                        tint = fg.copy(alpha = 0.85f),
                        modifier = Modifier.size(11.dp)
                    )
                }

                if (unreadMailCount > 0) {
                    Icon(
                        imageVector = Icons.Outlined.MailOutline,
                        contentDescription = "Unread mail",
                        tint = fg,
                        modifier = Modifier.size(12.dp)
                    )
                }

                if (unreadMessageCount > 0) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Unread messages",
                        tint = fg,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Right: Battery % + Windows 10 horizontal battery + Time
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = fg
                    )
                    if (telemetry.isCharging) {
                        Icon(
                            imageVector = Icons.Filled.BatteryChargingFull,
                            contentDescription = "Charging",
                            tint = fg,
                            modifier = Modifier.size(13.dp)
                        )
                    } else {
                        MetroBatteryGlyph(
                            percent = telemetry.batteryPercent,
                            batterySaver = quickToggles.batterySaver,
                            tint = fg
                        )
                    }
                }

                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = fg,
                    modifier = Modifier.testTag("status_bar_clock")
                )
            }
        }
    }
}

@Composable
private fun LumiaSignalBars(tint: Color, activeBars: Int = 4) {
    Canvas(modifier = Modifier.size(width = 16.dp, height = 10.dp)) {
        val barCount = 5
        val gap = 1.3.dp.toPx()
        val barW = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val fraction = (i + 1) / barCount.toFloat()
            val h = size.height * (0.28f + 0.72f * fraction)
            val x = i * (barW + gap)
            val y = size.height - h
            drawRect(
                color = if (i < activeBars) tint else tint.copy(alpha = 0.3f),
                topLeft = Offset(x, y),
                size = Size(barW, h)
            )
        }
    }
}

@Composable
private fun MetroBatteryGlyph(
    percent: Int,
    batterySaver: Boolean,
    tint: Color
) {
    Canvas(modifier = Modifier.size(width = 19.dp, height = 9.dp)) {
        val bodyW = size.width - 2.5.dp.toPx()
        drawRect(
            color = tint,
            topLeft = Offset.Zero,
            size = Size(bodyW, size.height),
            style = Stroke(width = 1.15.dp.toPx())
        )
        val innerPad = 1.8.dp.toPx()
        val maxFill = (bodyW - innerPad * 2).coerceAtLeast(1f)
        val fillW = (maxFill * (percent.coerceIn(0, 100) / 100f)).coerceAtLeast(1.5.dp.toPx())
        val fillColor = when {
            batterySaver -> Color(0xFFF0A30A)
            percent <= 15 -> Color(0xFFE81123)
            else -> tint
        }
        drawRect(
            color = fillColor,
            topLeft = Offset(innerPad, innerPad),
            size = Size(fillW, size.height - innerPad * 2)
        )
        drawRect(
            color = tint,
            topLeft = Offset(bodyW + 0.6.dp.toPx(), size.height * 0.28f),
            size = Size(1.9.dp.toPx(), size.height * 0.44f)
        )
    }
}

/**
 * Authentic Lumia on-screen Windows 10 Mobile navigation bar:
 * Back chevron (←), Windows 10 perspective 4-pane Start button, Search magnifying glass.
 */
@Composable
fun MetroHardwareNavBar(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barBg = MaterialTheme.colorScheme.background
    val fg = MaterialTheme.colorScheme.onBackground

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f), thickness = 0.8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(48.dp)
                .padding(horizontal = 42.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("hw_back_button")
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.62f, size.height * 0.16f)
                        lineTo(size.width * 0.24f, size.height * 0.50f)
                        lineTo(size.width * 0.62f, size.height * 0.84f)
                        moveTo(size.width * 0.26f, size.height * 0.50f)
                        lineTo(size.width * 0.86f, size.height * 0.50f)
                    }
                    drawPath(
                        path = path,
                        color = fg,
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            IconButton(
                onClick = onHome,
                modifier = Modifier.testTag("hw_start_button")
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val gap = 1.6.dp.toPx()
                    val midX = size.width * 0.44f
                    val midY = size.height * 0.50f
                    // Top-left pane
                    drawPath(
                        Path().apply {
                            moveTo(size.width * 0.10f, size.height * 0.20f)
                            lineTo(midX - gap * 0.5f, size.height * 0.14f)
                            lineTo(midX - gap * 0.5f, midY - gap * 0.5f)
                            lineTo(size.width * 0.10f, midY - gap * 0.5f)
                            close()
                        },
                        color = fg
                    )
                    // Top-right pane
                    drawPath(
                        Path().apply {
                            moveTo(midX + gap * 0.5f, size.height * 0.13f)
                            lineTo(size.width * 0.90f, size.height * 0.06f)
                            lineTo(size.width * 0.90f, midY - gap * 0.5f)
                            lineTo(midX + gap * 0.5f, midY - gap * 0.5f)
                            close()
                        },
                        color = fg
                    )
                    // Bottom-left pane
                    drawPath(
                        Path().apply {
                            moveTo(size.width * 0.10f, midY + gap * 0.5f)
                            lineTo(midX - gap * 0.5f, midY + gap * 0.5f)
                            lineTo(midX - gap * 0.5f, size.height * 0.86f)
                            lineTo(size.width * 0.10f, size.height * 0.80f)
                            close()
                        },
                        color = fg
                    )
                    // Bottom-right pane
                    drawPath(
                        Path().apply {
                            moveTo(midX + gap * 0.5f, midY + gap * 0.5f)
                            lineTo(size.width * 0.90f, midY + gap * 0.5f)
                            lineTo(size.width * 0.90f, size.height * 0.94f)
                            lineTo(midX + gap * 0.5f, size.height * 0.87f)
                            close()
                        },
                        color = fg
                    )
                }
            }

            IconButton(
                onClick = onSearch,
                modifier = Modifier.testTag("hw_search_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = fg,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
fun MetroSearchOverlay(
    visible: Boolean,
    installedApps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onOpenSystemApp: (SystemAppId) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        var query by remember { mutableStateOf("") }
        val q = query.trim().lowercase()

        val matchingSystem = remember(q) {
            val all = SystemAppId.entries.sortedBy { it.title.lowercase() }
            if (q.isEmpty()) all.take(6) else all.filter { it.title.lowercase().contains(q) }
        }
        val matchingInstalled = remember(q, installedApps) {
            if (q.isEmpty()) emptyList()
            else installedApps.filter { it.label.lowercase().contains(q) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "search",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close search",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps, settings, commands…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (matchingSystem.isNotEmpty()) {
                    item {
                        Text(
                            text = if (q.isEmpty()) "suggested" else "lumia apps",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                    items(matchingSystem, key = { it.name }) { appId ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable { onOpenSystemApp(appId) }
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(appId.defaultHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = appId.iconVector(),
                                    contentDescription = appId.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = appId.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (matchingInstalled.isNotEmpty()) {
                    item {
                        Text(
                            text = "device apps",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                        )
                    }
                    items(matchingInstalled, key = { "${it.packageName}/${it.activityName}" }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable { onLaunchInstalledApp(app) }
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.label.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
