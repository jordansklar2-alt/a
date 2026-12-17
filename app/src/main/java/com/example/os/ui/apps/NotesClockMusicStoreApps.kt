package com.example.os.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.model.AlarmItem
import com.example.os.model.OsMusicTrack
import com.example.os.model.OsNote
import com.example.os.model.SystemAppId
import com.example.os.ui.iconVector
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesApp(
    notes: List<OsNote>,
    onSaveNote: (id: String?, title: String, body: String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    if (!isEditing) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${notes.size} notebooks", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(
                    onClick = {
                        editingId = null
                        isEditing = true
                    },
                    modifier = Modifier.testTag("new_note_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "New note", tint = MaterialTheme.colorScheme.primary)
                }
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(notes, key = { it.id }) { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingId = note.id
                                isEditing = true
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(note.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light))
                            Text(
                                text = note.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }
    } else {
        val current = notes.firstOrNull { it.id == editingId }
        var title by remember(editingId) { mutableStateOf(current?.title ?: "") }
        var body by remember(editingId) { mutableStateOf(current?.body ?: "") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { isEditing = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                IconButton(
                    onClick = {
                        onSaveNote(editingId, title, body)
                        isEditing = false
                    },
                    modifier = Modifier.testTag("save_note_btn")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Save note", tint = MaterialTheme.colorScheme.primary)
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Content") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun ClockApp(
    currentTimeMillis: Long,
    use24Hour: Boolean,
    alarms: List<AlarmItem>,
    onToggleAlarm: (String) -> Unit,
    onAddAlarm: (time: String, label: String, days: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddAlarm by remember { mutableStateOf(false) }

    var swRunning by remember { mutableStateOf(false) }
    var swElapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(swRunning) {
        while (swRunning) {
            delay(100L)
            swElapsedMs += 100L
        }
    }

    val timeStr = remember(currentTimeMillis / 1000L, use24Hour) {
        SimpleDateFormat(if (use24Hour) "HH:mm:ss" else "h:mm:ss a", Locale.US).format(Date(currentTimeMillis))
    }
    val dateStr = remember(currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEEE, MMMM d", Locale.US).format(Date(currentTimeMillis))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            listOf("alarms", "stopwatch").forEachIndexed { idx, tab ->
                val active = selectedTab == idx
                Text(
                    text = tab,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = if (active) FontWeight.Normal else FontWeight.Light
                    ),
                    color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { selectedTab = idx }
                        .padding(vertical = 6.dp)
                )
            }
        }

        if (selectedTab == 0) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("alarms", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = { showAddAlarm = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add alarm", tint = MaterialTheme.colorScheme.primary)
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(alarms, key = { it.id }) { alarm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = alarm.timeLabel,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
                                color = if (alarm.isEnabled) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${alarm.label} · ${alarm.daysLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = alarm.isEnabled,
                            onCheckedChange = { onToggleAlarm(alarm.id) }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        } else {
            val totalSec = swElapsedMs / 1000L
            val mins = totalSec / 60L
            val secs = totalSec % 60L
            val tenths = (swElapsedMs % 1000L) / 100L

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths),
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { swRunning = !swRunning }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (swRunning) "Pause" else "Start", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline)
                            .clickable {
                                swRunning = false
                                swElapsedMs = 0L
                            }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Reset", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showAddAlarm) {
        var time by remember { mutableStateOf("09:00") }
        var label by remember { mutableStateOf("Reminder") }
        var days by remember { mutableStateOf("Once") }
        AlertDialog(
            onDismissRequest = { showAddAlarm = false },
            title = { Text("New alarm") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g. 07:30)") }, singleLine = true)
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label") }, singleLine = true)
                    OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Repeat") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddAlarm(time, label, days)
                    showAddAlarm = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddAlarm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MusicApp(
    tracks: List<OsMusicTrack>,
    activeTrackId: String,
    isPlaying: Boolean,
    onSelectTrack: (String) -> Unit,
    onTogglePlay: () -> Unit
) {
    val activeTrack = tracks.firstOrNull { it.id == activeTrackId } ?: tracks.first()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(activeTrack.colorHex))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPlaying) "NOW PLAYING" else "PAUSED",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = activeTrack.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "${activeTrack.artist} · ${activeTrack.album}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            IconButton(onClick = onTogglePlay) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(tracks, key = { it.id }) { track ->
                val selected = track.id == activeTrackId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectTrack(track.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(track.colorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(track.title.take(1), color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${track.artist} · ${track.album}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = track.durationLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            }
        }
    }
}

@Composable
fun StoreApp(
    onPinApp: (SystemAppId) -> Unit,
    onOpenApp: (SystemAppId) -> Unit
) {
    val catalog = remember {
        listOf(
            Triple(SystemAppId.NOTES, "OneNote Mobile", "Sync notebooks and quick lists to Start"),
            Triple(SystemAppId.SYSTEM_MONITOR, "Device Health", "Live RAM, battery & storage gauges"),
            Triple(SystemAppId.TERMINAL, "PowerShell Mobile", "Interactive Windows Phone command console"),
            Triple(SystemAppId.WEATHER, "MSN Weather", "Live Open-Meteo forecasts & Wide Live Tile"),
            Triple(SystemAppId.CALCULATOR, "Windows Calculator", "Fast Metro arithmetic utility")
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(catalog, key = { it.first.name }) { (appId, name, desc) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenApp(appId) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(Color(appId.defaultHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(appId.iconVector(), contentDescription = name, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onPinApp(appId) }) {
                    Icon(Icons.Filled.PushPin, contentDescription = "Pin to Start", tint = MaterialTheme.colorScheme.primary)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        }
    }
}

@Composable
fun MapsApp() {
    var selectedPlace by remember { mutableStateOf("Seattle Downtown · 47.6062° N, 122.3321° W") }
    val places = listOf(
        "Seattle Downtown · 47.6062° N, 122.3321° W",
        "Espoo Nokia Campus · 60.2055° N, 24.6559° E",
        "Space Needle · 47.6205° N, 122.3493° W"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF1A2820))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stepY = 38.dp.toPx()
                val stepX = 54.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(Color(0xFF2D4033), Offset(0f, y), Offset(size.width, y), strokeWidth = 3f)
                    y += stepY
                }
                var x = 0f
                while (x < size.width) {
                    drawLine(Color(0xFF2D4033), Offset(x, 0f), Offset(x, size.height), strokeWidth = 3f)
                    x += stepX
                }
                drawLine(Color(0xFF2E5C8A), Offset(0f, size.height * 0.72f), Offset(size.width, size.height * 0.62f), strokeWidth = 28f)
                drawCircle(Color(0xFFE51400), radius = 14.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.45f))
                drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.45f))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(12.dp)
            ) {
                Text(selectedPlace, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
        Spacer(Modifier.height(10.dp))
        places.forEach { p ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { selectedPlace = p }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(p, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        }
    }
}

@Composable
fun InternetApp() {
    var urlInput by remember { mutableStateOf("https://lumia.metro.local/start") }
    var activePage by remember { mutableStateOf("Metro Start News") }
    val favorites = listOf(
        "Metro Start News" to "Top headlines, Lumia photography highlights, and weather briefings.",
        "Weather Radar" to "Live North Pacific & Nordic coastal telemetry streams.",
        "Windows Insider" to "Build 14393 release notes: interactive Live Tiles and Action Center."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onBackground),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.height(14.dp))
        Text("favorites", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        favorites.forEach { (title, summary) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        activePage = title
                        urlInput = "https://metro.local/${title.lowercase().replace(" ", "-")}"
                    }
                    .padding(vertical = 10.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light))
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(14.dp)
        ) {
            Text(
                text = "Loaded: $activePage",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
