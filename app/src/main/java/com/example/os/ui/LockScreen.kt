package com.example.os.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.os.model.LauncherSettings
import com.example.os.model.OsCalendarEvent
import com.example.os.model.QuickTogglesState
import com.example.os.model.SystemTelemetry
import com.example.os.model.WallpaperPreset
import com.example.os.model.WeatherSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreen(
    visible: Boolean,
    currentTimeMillis: Long,
    settings: LauncherSettings,
    telemetry: SystemTelemetry,
    quickToggles: QuickTogglesState,
    weather: WeatherSnapshot,
    unreadMailCount: Int,
    unreadMessageCount: Int,
    missedCallCount: Int,
    nextEvent: OsCalendarEvent?,
    onOpenActionCenter: () -> Unit,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(420, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(240)),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(420, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(240)),
        modifier = modifier
    ) {
        var dragOffset by remember { mutableFloatStateOf(0f) }

        val timePattern = if (settings.use24HourClock) "HH:mm" else "h:mm"
        val dateObj = remember(currentTimeMillis / 1000L) { Date(currentTimeMillis) }
        val timeText = remember(currentTimeMillis / 1000L, settings.use24HourClock) {
            SimpleDateFormat(timePattern, Locale.US).format(dateObj)
        }
        val dateText = remember(currentTimeMillis / 60_000L) {
            SimpleDateFormat("EEEE, MMMM d", Locale.US).format(dateObj)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A2B42))
                .graphicsLayer {
                    translationY = dragOffset.coerceAtMost(0f)
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffset < -90f) {
                                onUnlock()
                            }
                            dragOffset = 0f
                        },
                        onDragCancel = { dragOffset = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragOffset = (dragOffset + dragAmount).coerceAtMost(0f)
                        }
                    )
                }
                .clickable(onClick = onUnlock)
                .testTag("lock_screen")
        ) {
            // Lock screen wallpaper
            if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(settings.customWallpaperUri),
                    contentDescription = "Lock screen wallpaper",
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

            // Atmospheric gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )

            // Windows 10 Mobile transparent Lock Screen Status Bar + bottom-anchored clock
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                MetroStatusBar(
                    currentTimeMillis = currentTimeMillis,
                    use24Hour = settings.use24HourClock,
                    telemetry = telemetry,
                    quickToggles = quickToggles,
                    unreadMailCount = unreadMailCount,
                    unreadMessageCount = unreadMessageCount,
                    onOpenActionCenter = onOpenActionCenter,
                    transparentBackground = true
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    // Live Weather Pill at top
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${weather.tempC}° · ${weather.condition} · ${weather.city}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                Spacer(Modifier.weight(1f))

                // Iconic Windows 10 Mobile giant light clock & date
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 86.sp,
                        lineHeight = 88.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2.5).sp
                    ),
                    color = Color.White,
                    modifier = Modifier.testTag("lock_clock_text")
                )

                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = Color.White.copy(alpha = 0.95f)
                )

                if (nextEvent != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${nextEvent.title} · ${nextEvent.timeRange}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Detailed badge strip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LockBadgeCounter(Icons.Outlined.MailOutline, unreadMailCount, "Unread mail")
                    LockBadgeCounter(Icons.Outlined.ChatBubbleOutline, unreadMessageCount, "Unread messages")
                    LockBadgeCounter(Icons.Outlined.Phone, missedCallCount, "Missed calls")
                }

                Spacer(Modifier.height(26.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Swipe up or tap to unlock",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun LockBadgeCounter(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    description: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
            color = Color.White
        )
    }
}
