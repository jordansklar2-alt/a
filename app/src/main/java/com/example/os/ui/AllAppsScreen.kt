package com.example.os.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.os.model.InstalledApp
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import kotlinx.coroutines.launch

private sealed interface AllAppEntry {
    val label: String
    val letter: String

    data class BuiltIn(val appId: SystemAppId) : AllAppEntry {
        override val label: String = appId.title
        override val letter: String = appId.title.first().uppercaseChar().let {
            if (it in 'A'..'Z') it.toString() else "#"
        }
    }

    data class AndroidApp(val app: InstalledApp) : AllAppEntry {
        override val label: String = app.label
        override val letter: String = app.label.trim().firstOrNull()?.uppercaseChar()?.let {
            if (it in 'A'..'Z') it.toString() else "#"
        } ?: "#"
    }
}

private sealed interface DrawerListItem {
    data class Header(val letter: String) : DrawerListItem
    data class AppRow(val entry: AllAppEntry) : DrawerListItem
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllAppsScreen(
    installedApps: List<InstalledApp>,
    startTiles: List<StartTile>,
    onOpenSystemApp: (SystemAppId) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
    onPinSystemApp: (SystemAppId) -> Unit,
    onTogglePinInstalledApp: (InstalledApp) -> Unit,
    onDismissSlideUp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var showJumpOverlay by remember { mutableStateOf(false) }

    val pinnedSystemIds = remember(startTiles) { startTiles.mapNotNull { it.appId }.toSet() }
    val pinnedPackages = remember(startTiles) { startTiles.mapNotNull { it.installedPackageName }.toSet() }

    val allEntries = remember(installedApps) {
        val sys = SystemAppId.entries.map { AllAppEntry.BuiltIn(it) }
        val dev = installedApps.map { AllAppEntry.AndroidApp(it) }
        (sys + dev).sortedBy { it.label.lowercase() }
    }

    val filteredEntries = remember(allEntries, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allEntries
        else allEntries.filter { it.label.lowercase().contains(q) }
    }

    val drawerItems = remember(filteredEntries) {
        buildList {
            var lastLetter = ""
            filteredEntries.forEach { entry ->
                if (entry.letter != lastLetter) {
                    lastLetter = entry.letter
                    add(DrawerListItem.Header(lastLetter))
                }
                add(DrawerListItem.AppRow(entry))
            }
        }
    }

    val letterToIndex = remember(drawerItems) {
        buildMap {
            drawerItems.forEachIndexed { idx, item ->
                if (item is DrawerListItem.Header) {
                    put(item.letter, idx)
                }
            }
        }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val overscrollOffset = remember { Animatable(0f) }

    val kineticConnection = remember(onDismissSlideUp) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    scope.launch {
                        val next = (overscrollOffset.value + available.y * 0.35f).coerceIn(-90f, 120f)
                        overscrollOffset.snapTo(next)
                    }
                    return Offset(0f, available.y * 0.45f)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (overscrollOffset.value > 78f && onDismissSlideUp != null) {
                    overscrollOffset.snapTo(0f)
                    onDismissSlideUp()
                } else if (overscrollOffset.value != 0f) {
                    overscrollOffset.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                return Velocity.Zero
            }
        }
    }

    val sheetBackdrop = if (onDismissSlideUp != null) {
        if (MaterialTheme.colorScheme.background == Color.Black) {
            Color(0x9E04070B)
        } else {
            Color(0xB8F5F7FA)
        }
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(sheetBackdrop)
            .nestedScroll(kineticConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = overscrollOffset.value }
        ) {
            if (onDismissSlideUp != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 28f) onDismissSlideUp()
                            }
                        }
                        .clickable(onClick = onDismissSlideUp)
                        .padding(top = 6.dp, bottom = 2.dp)
                        .testTag("all_apps_slide_handle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(3.dp)
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.42f))
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "apps",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showJumpOverlay = true },
                        modifier = Modifier.testTag("open_az_jump_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SortByAlpha,
                            contentDescription = "Jump to letter",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (onDismissSlideUp != null) {
                        IconButton(
                            onClick = onDismissSlideUp,
                            modifier = Modifier.testTag("close_slide_up_apps_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Slide down to Start",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Search Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.82f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps…",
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
                        .testTag("all_apps_search_input")
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )

            Spacer(Modifier.height(8.dp))

            if (drawerItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching apps",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = drawerItems,
                        key = { item ->
                            when (item) {
                                is DrawerListItem.Header -> "hdr_${item.letter}"
                                is DrawerListItem.AppRow -> when (val e = item.entry) {
                                    is AllAppEntry.BuiltIn -> "sys_${e.appId.name}"
                                    is AllAppEntry.AndroidApp -> "pkg_${e.app.packageName}_${e.app.activityName}"
                                }
                            }
                        }
                    ) { item ->
                        when (item) {
                            is DrawerListItem.Header -> {
                                // Iconic tappable Metro A-Z letter box
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .border(1.5.dp, MaterialTheme.colorScheme.primary)
                                            .clickable { showJumpOverlay = true }
                                            .testTag("az_header_${item.letter}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.letter,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            is DrawerListItem.AppRow -> {
                                val entry = item.entry
                                val isPinned = when (entry) {
                                    is AllAppEntry.BuiltIn -> pinnedSystemIds.contains(entry.appId)
                                    is AllAppEntry.AndroidApp -> pinnedPackages.contains(entry.app.packageName)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .combinedClickable(
                                            onClick = {
                                                when (entry) {
                                                    is AllAppEntry.BuiltIn -> onOpenSystemApp(entry.appId)
                                                    is AllAppEntry.AndroidApp -> onLaunchInstalledApp(entry.app)
                                                }
                                            },
                                            onLongClick = {
                                                when (entry) {
                                                    is AllAppEntry.BuiltIn -> onPinSystemApp(entry.appId)
                                                    is AllAppEntry.AndroidApp -> onTogglePinInstalledApp(entry.app)
                                                }
                                            }
                                        )
                                        .padding(horizontal = 14.dp)
                                        .testTag("app_row_${entry.label}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    when (entry) {
                                        is AllAppEntry.BuiltIn -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .background(Color(entry.appId.defaultHex)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = entry.appId.iconVector(),
                                                    contentDescription = entry.label,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        is AllAppEntry.AndroidApp -> {
                                            val bmp = remember(entry.app.packageName) {
                                                runCatching {
                                                    entry.app.icon?.toBitmap(84, 84)?.asImageBitmap()
                                                }.getOrNull()
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (bmp != null) {
                                                    Image(
                                                        bitmap = bmp,
                                                        contentDescription = entry.label,
                                                        modifier = Modifier.size(30.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = entry.letter,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.label,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Light
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (entry is AllAppEntry.AndroidApp) {
                                            Text(
                                                text = "Android app",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            when (entry) {
                                                is AllAppEntry.BuiltIn -> onPinSystemApp(entry.appId)
                                                is AllAppEntry.AndroidApp -> onTogglePinInstalledApp(entry.app)
                                            }
                                        },
                                        modifier = Modifier.testTag("pin_toggle_${entry.label}")
                                    ) {
                                        Icon(
                                            imageVector = if (isPinned) Icons.Filled.Check else Icons.Filled.PushPin,
                                            contentDescription = if (isPinned) "Pinned to Start" else "Pin to Start",
                                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Authentic Windows 10 Mobile A-Z Alphabet Jump Grid Overlay
        AnimatedVisibility(
            visible = showJumpOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val letters = remember { listOf("#") + ('A'..'Z').map { it.toString() } }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.88f))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                    .clickable { showJumpOverlay = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(letters) { letter ->
                        val targetIdx = letterToIndex[letter]
                        val enabled = targetIdx != null
                        Box(
                            modifier = Modifier
                                .height(60.dp)
                                .background(
                                    if (enabled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                )
                                .clickable(enabled = enabled) {
                                    showJumpOverlay = false
                                    if (targetIdx != null) {
                                        scope.launch { listState.animateScrollToItem(targetIdx) }
                                    }
                                }
                                .testTag("az_jump_$letter"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}
