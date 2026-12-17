package com.example.os.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.os.model.AlarmItem
import com.example.os.model.InstalledApp
import com.example.os.model.OsCalendarEvent
import com.example.os.model.OsCallEntry
import com.example.os.model.OsContact
import com.example.os.model.OsMailItem
import com.example.os.model.OsMessageThread
import com.example.os.model.OsMusicTrack
import com.example.os.model.OsNote
import com.example.os.model.OsNotification
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import com.example.os.model.SystemTelemetry
import com.example.os.model.TerminalLine
import com.example.os.model.TileSize
import com.example.os.model.WeatherSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LiveTileFeed(
    val currentTimeMillis: Long,
    val use24Hour: Boolean,
    val weather: WeatherSnapshot,
    val notifications: List<OsNotification>,
    val messages: List<OsMessageThread>,
    val mails: List<OsMailItem>,
    val callLogs: List<OsCallEntry>,
    val contacts: List<OsContact>,
    val calendarEvents: List<OsCalendarEvent>,
    val alarms: List<AlarmItem>,
    val notes: List<OsNote>,
    val telemetry: SystemTelemetry,
    val activeTrack: OsMusicTrack?,
    val isMusicPlaying: Boolean,
    val lastTerminalLine: TerminalLine?,
    val installedApp: InstalledApp?
)

internal val LumiaShowcasePhotos = listOf(
    R.drawable.img_lumia_hero_blue_1797467043370,
    R.drawable.img_lumia_waves_teal_1797467043809,
    R.drawable.img_wallpaper_aurora_1797466901839,
    R.drawable.img_wallpaper_horizon_1797466902357,
    R.drawable.img_wallpaper_nebula_1797466901114
)

@Composable
internal fun TileFrontFace(
    tile: StartTile,
    feed: LiveTileFeed
) {
    val badgeCount = remember(tile.appId, feed.notifications, feed.messages, feed.mails, feed.callLogs) {
        when (tile.appId) {
            SystemAppId.MESSAGING -> feed.messages.sumOf { it.unreadCount }
            SystemAppId.MAIL -> feed.mails.count { it.isUnread }
            SystemAppId.PHONE -> feed.callLogs.count { it.isMissed }
            null -> 0
            else -> feed.notifications.count { it.targetApp == tile.appId }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (tile.size == TileSize.SMALL) 6.dp else 10.dp)
    ) {
        when {
            tile.size == TileSize.SMALL -> {
                if (tile.appId != null) {
                    Icon(
                        imageVector = tile.appId.iconVector(),
                        contentDescription = tile.title,
                        tint = Color.White,
                        modifier = Modifier
                            .size(26.dp)
                            .align(Alignment.Center)
                    )
                } else {
                    InstalledAppTileGlyph(feed.installedApp, tile.title, Modifier.align(Alignment.Center))
                }
                if (badgeCount > 0) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                    )
                }
            }

            tile.appId == SystemAppId.WEATHER -> {
                Icon(
                    imageVector = SystemAppId.WEATHER.iconVector(),
                    contentDescription = "Weather",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .size(if (tile.size == TileSize.LARGE) 28.dp else 22.dp)
                        .align(Alignment.TopEnd)
                )
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text(
                        text = "${feed.weather.tempC}°",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = when (tile.size) {
                                TileSize.LARGE -> 64.sp
                                TileSize.WIDE -> 48.sp
                                else -> 42.sp
                            },
                            fontWeight = FontWeight.Light
                        ),
                        color = Color.White
                    )
                    Text(
                        text = feed.weather.condition,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (tile.size == TileSize.LARGE) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "H ${feed.weather.highC}° · L ${feed.weather.lowC}° · Wind ${feed.weather.windKmh} km/h",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            feed.weather.forecast.take(4).forEach { day ->
                                Column {
                                    Text(day.day, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.78f))
                                    Text("${day.highC}°", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                            }
                        }
                    }
                }
                TileBottomLabel("${feed.weather.city} · Weather", Modifier.align(Alignment.BottomStart))
            }

            tile.appId == SystemAppId.CALENDAR -> {
                val date = Date(feed.currentTimeMillis)
                val dayNum = SimpleDateFormat("d", Locale.US).format(date)
                val weekday = SimpleDateFormat("EEEE", Locale.US).format(date)
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text(
                        text = weekday,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = if (tile.size == TileSize.LARGE) 54.sp else 44.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = Color.White
                    )
                    if (tile.size == TileSize.LARGE && feed.calendarEvents.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        feed.calendarEvents.take(3).forEach { event ->
                            Text(
                                text = "${event.timeRange.substringBefore(" –")} · ${event.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                        }
                    }
                }
                if (tile.size == TileSize.WIDE && feed.calendarEvents.isNotEmpty()) {
                    val next = feed.calendarEvents.first()
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(start = 76.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = next.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = next.timeRange,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                TileBottomLabel(tile.title, Modifier.align(Alignment.BottomStart))
            }

            tile.appId == SystemAppId.PEOPLE -> {
                val badgeLimit = if (tile.size == TileSize.WIDE || tile.size == TileSize.LARGE) 4 else 3
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        feed.contacts.take(badgeLimit).forEach { contact ->
                            Box(
                                modifier = Modifier
                                    .size(if (tile.size == TileSize.LARGE) 36.dp else 28.dp)
                                    .background(Color(contact.colorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contact.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    feed.contacts.take(if (tile.size == TileSize.LARGE) 4 else 2).forEach { c ->
                        Text(
                            text = if (tile.size == TileSize.LARGE) "${c.name} — ${c.status}" else c.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TileBottomLabel(tile.title, Modifier.align(Alignment.BottomStart))
            }

            tile.appId == SystemAppId.SYSTEM_MONITOR -> {
                val ramPct = ((feed.telemetry.usedRamMb.toFloat() / feed.telemetry.totalRamMb.toFloat()) * 100f)
                    .toInt().coerceIn(0, 100)
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text(
                        text = "${feed.telemetry.batteryPercent}% BAT · $ramPct% RAM",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f", feed.telemetry.freeStorageGb)} GB free · ${feed.telemetry.networkLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (tile.size == TileSize.LARGE) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${feed.telemetry.deviceModel} · Android ${feed.telemetry.androidVersion}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                        Text(
                            text = "Uptime: ${feed.telemetry.uptimeSeconds / 60} min · ${feed.telemetry.cpuAbi}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
                Icon(
                    imageVector = SystemAppId.SYSTEM_MONITOR.iconVector(),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.TopEnd)
                )
                TileBottomLabel(tile.title, Modifier.align(Alignment.BottomStart))
            }

            tile.appId == SystemAppId.PHOTOS -> {
                TileBottomLabel("Photos", Modifier.align(Alignment.BottomStart))
            }

            else -> {
                if (tile.size == TileSize.LARGE && tile.appId == SystemAppId.MESSAGING) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = if (badgeCount > 0) "$badgeCount unread" else "Messaging",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        feed.messages.take(3).forEach { thread ->
                            Text(
                                text = "${thread.senderName}: ${thread.preview}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                } else if (tile.size == TileSize.LARGE && tile.appId == SystemAppId.MAIL) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = if (badgeCount > 0) "$badgeCount unread" else "Inbox",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        feed.mails.take(3).forEach { mail ->
                            Text(
                                text = "${mail.sender} · ${mail.subject}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                } else if (tile.appId != null) {
                    Icon(
                        imageVector = tile.appId.iconVector(),
                        contentDescription = tile.title,
                        tint = Color.White,
                        modifier = Modifier
                            .size(if (tile.size == TileSize.LARGE) 48.dp else 34.dp)
                            .align(Alignment.Center)
                    )
                } else {
                    InstalledAppTileGlyph(feed.installedApp, tile.title, Modifier.align(Alignment.Center))
                }
                if (badgeCount > 0) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = Color.White,
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
                TileBottomLabel(tile.title, Modifier.align(Alignment.BottomStart))
            }
        }
    }
}

@Composable
internal fun TileBackFace(
    tile: StartTile,
    feed: LiveTileFeed,
    cycleStep: Int
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (tile.size == TileSize.SMALL) 6.dp else 10.dp)
    ) {
        when (tile.appId) {
            SystemAppId.WEATHER -> {
                if (tile.size == TileSize.SMALL) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${feed.weather.tempC}°",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                            color = Color.White
                        )
                        Text(
                            text = feed.weather.city,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1
                        )
                    }
                } else {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = "H ${feed.weather.highC}° · L ${feed.weather.lowC}°",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Wind ${feed.weather.windKmh} km/h · Hum ${feed.weather.humidityPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            feed.weather.forecast.take(if (tile.size == TileSize.WIDE || tile.size == TileSize.LARGE) 4 else 3).forEach { day ->
                                Column {
                                    Text(day.day, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                                    Text("${day.highC}°", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                    TileBottomLabel("Forecast", Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.CALENDAR -> {
                val event = if (feed.calendarEvents.isNotEmpty()) {
                    feed.calendarEvents[cycleStep % feed.calendarEvents.size]
                } else null
                if (tile.size == TileSize.SMALL) {
                    val day = SimpleDateFormat("d", Locale.US).format(Date(feed.currentTimeMillis))
                    Text(
                        text = day,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (event != null) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = event.timeRange,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1
                        )
                    }
                    TileBottomLabel("${feed.calendarEvents.size} today", Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.MESSAGING -> {
                val thread = if (feed.messages.isNotEmpty()) {
                    feed.messages[cycleStep % feed.messages.size]
                } else null
                if (tile.size == TileSize.SMALL) {
                    Text(
                        text = thread?.senderName?.split(" ")?.firstOrNull() ?: "SMS",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (thread != null) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = thread.senderName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = thread.preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = if (tile.size == TileSize.LARGE) 5 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TileBottomLabel(thread.timeLabel, Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.MAIL -> {
                val mail = if (feed.mails.isNotEmpty()) {
                    feed.mails[cycleStep % feed.mails.size]
                } else null
                if (tile.size == TileSize.SMALL) {
                    Text(
                        text = "${feed.mails.count { it.isUnread }} new",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (mail != null) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = mail.sender,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = mail.subject,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.95f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mail.preview,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = if (tile.size == TileSize.LARGE) 4 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TileBottomLabel("Mail", Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.PHONE -> {
                val call = if (feed.callLogs.isNotEmpty()) {
                    feed.callLogs[cycleStep % feed.callLogs.size]
                } else null
                if (tile.size == TileSize.SMALL) {
                    Text(
                        text = call?.name?.split(" ")?.firstOrNull() ?: "Call",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (call != null) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = call.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = call.typeLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    TileBottomLabel("Recent", Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.PEOPLE -> {
                val contact = if (feed.contacts.isNotEmpty()) {
                    feed.contacts[cycleStep % feed.contacts.size]
                } else null
                if (contact != null) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = contact.status,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = if (tile.size == TileSize.LARGE) 4 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TileBottomLabel(contact.role, Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.PHOTOS -> {
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text(
                        text = "Lumia Camera Roll",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${LumiaShowcasePhotos.size} curated shots",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
                TileBottomLabel("Photos", Modifier.align(Alignment.BottomStart))
            }

            SystemAppId.CLOCK -> {
                val fmt = if (feed.use24Hour) "HH:mm" else "h:mm"
                val timeStr = SimpleDateFormat(fmt, Locale.US).format(Date(feed.currentTimeMillis))
                val nextAlarm = feed.alarms.firstOrNull { it.isEnabled }
                if (tile.size == TileSize.SMALL) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = nextAlarm?.let { "Next: ${it.timeLabel} · ${it.label}" } ?: "No active alarms",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2
                        )
                    }
                    TileBottomLabel("Clock", Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.MUSIC -> {
                val track = feed.activeTrack
                if (tile.size == TileSize.SMALL) {
                    Icon(
                        imageVector = if (feed.isMusicPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                        contentDescription = "Music",
                        tint = Color.White,
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.Center)
                    )
                } else {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (feed.isMusicPlaying) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = "Playing",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = track?.title ?: "Groove Music",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (track != null) {
                            Text(
                                text = "${track.artist} · ${track.album}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2
                            )
                        }
                    }
                    TileBottomLabel("Music", Modifier.align(Alignment.BottomStart))
                }
            }

            SystemAppId.NOTES -> {
                val note = if (feed.notes.isNotEmpty()) {
                    feed.notes[cycleStep % feed.notes.size]
                } else null
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text(
                        text = note?.title ?: "OneNote",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (note != null) {
                        Text(
                            text = note.body,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = if (tile.size == TileSize.LARGE) 6 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TileBottomLabel("${feed.notes.size} notes", Modifier.align(Alignment.BottomStart))
            }

            SystemAppId.SYSTEM_MONITOR -> {
                if (tile.size == TileSize.SMALL) {
                    Text(
                        text = "${feed.telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = feed.telemetry.deviceModel,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Android ${feed.telemetry.androidVersion} · API ${feed.telemetry.sdkInt}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "Uptime: ${feed.telemetry.uptimeSeconds / 60}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                    TileBottomLabel("Device Health", Modifier.align(Alignment.BottomStart))
                }
            }

            else -> {
                val matchingNotif = feed.notifications.firstOrNull { it.targetApp == tile.appId }
                Column(modifier = Modifier.align(Alignment.TopStart)) {
                    Text(
                        text = matchingNotif?.title ?: tile.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = matchingNotif?.body ?: "Tap to open ${tile.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TileBottomLabel(tile.title, Modifier.align(Alignment.BottomStart))
            }
        }
    }
}

@Composable
internal fun InstalledAppTileGlyph(
    installedApp: InstalledApp?,
    fallbackLabel: String,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(installedApp?.packageName) {
        runCatching { installedApp?.icon?.toBitmap(96, 96)?.asImageBitmap() }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = fallbackLabel,
            modifier = modifier.size(34.dp)
        )
    } else {
        Text(
            text = fallbackLabel.take(2).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = modifier
        )
    }
}

@Composable
internal fun TileBottomLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp
        ),
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
