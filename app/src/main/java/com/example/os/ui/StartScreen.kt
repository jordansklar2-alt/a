package com.example.os.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.model.AuraAccent
import com.example.os.model.InstalledApp
import com.example.os.model.LauncherSettings
import com.example.os.model.LiveTileFlipCadence
import com.example.os.model.StartTile
import com.example.os.model.TileColorStyle
import com.example.os.model.TileSize
import kotlinx.coroutines.launch

internal data class PlacedTile(
    val tile: StartTile,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int
)

internal fun packMetroTiles(tiles: List<StartTile>, columns: Int): Pair<List<PlacedTile>, Int> {
    val occupied = mutableListOf<BooleanArray>()

    fun ensureRows(neededRows: Int) {
        while (occupied.size < neededRows) {
            occupied.add(BooleanArray(columns))
        }
    }

    fun fits(r: Int, c: Int, w: Int, h: Int): Boolean {
        if (c + w > columns) return false
        ensureRows(r + h)
        for (rr in r until r + h) {
            for (cc in c until c + w) {
                if (occupied[rr][cc]) return false
            }
        }
        return true
    }

    fun occupy(r: Int, c: Int, w: Int, h: Int) {
        ensureRows(r + h)
        for (rr in r until r + h) {
            for (cc in c until c + w) {
                occupied[rr][cc] = true
            }
        }
    }

    val placed = mutableListOf<PlacedTile>()
    var maxRow = 0

    for (tile in tiles) {
        val w = tile.size.colSpan.coerceAtMost(columns)
        val h = tile.size.rowSpan
        var r = 0
        var placedHere = false
        while (!placedHere) {
            for (c in 0..columns - w) {
                if (fits(r, c, w, h)) {
                    occupy(r, c, w, h)
                    placed.add(PlacedTile(tile, c, r, w, h))
                    maxRow = maxOf(maxRow, r + h)
                    placedHere = true
                    break
                }
            }
            if (!placedHere) r++
        }
    }

    return placed to maxRow
}

@Composable
fun StartScreen(
    tiles: List<StartTile>,
    feed: LiveTileFeed,
    installedAppsByPackage: Map<String, InstalledApp>,
    settings: LauncherSettings,
    isEditMode: Boolean,
    isQuickPersonalizeOpen: Boolean,
    selectedEditTileId: String?,
    onTileClick: (StartTile) -> Unit,
    onTileLongPress: (StartTile) -> Unit,
    onCycleTileSize: (String) -> Unit,
    onResizeTile: (String, TileSize) -> Unit,
    onUpdateTileColor: (String, Long?) -> Unit,
    onToggleTileFlip: (String) -> Unit,
    onMoveTile: (String, Int) -> Unit,
    onUnpinTile: (String) -> Unit,
    onExitEditMode: () -> Unit,
    onEnterEditMode: () -> Unit,
    onToggleQuickPersonalize: (Boolean) -> Unit,
    onUpdateAccent: (AuraAccent) -> Unit,
    onUpdateTileColorStyle: (TileColorStyle) -> Unit,
    onUpdateLiveAnimations: (Boolean) -> Unit,
    onUpdateFlipCadence: (LiveTileFlipCadence) -> Unit,
    onUpdateTileTransparency: (Float) -> Unit,
    onUpdateShowMoreTiles: (Boolean) -> Unit,
    onClearCustomTileColors: () -> Unit,
    onOpenFullSettings: () -> Unit,
    onNavigateAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val columns = if (settings.showMoreTiles) 6 else 4
    val (placedTiles, totalRows) = remember(tiles, columns) {
        packMetroTiles(tiles, columns)
    }
    val selectedTile = remember(tiles, selectedEditTileId) {
        tiles.firstOrNull { it.id == selectedEditTileId }
    }
    val hasCustomColors = remember(tiles) { tiles.any { it.customHexColor != null } }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val overscrollOffset = remember { Animatable(0f) }

    val kineticScrollConnection = remember(isEditMode, isQuickPersonalizeOpen) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    scope.launch {
                        val next = (overscrollOffset.value + available.y * 0.35f).coerceIn(-110f, 110f)
                        overscrollOffset.snapTo(next)
                    }
                    return Offset(0f, available.y * 0.5f)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (overscrollOffset.value < -68f && !isEditMode && !isQuickPersonalizeOpen) {
                    overscrollOffset.snapTo(0f)
                    onNavigateAllApps()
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(kineticScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = overscrollOffset.value }
                .verticalScroll(scrollState)
                .padding(
                    bottom = when {
                        isEditMode -> 240.dp
                        isQuickPersonalizeOpen -> 360.dp
                        else -> 28.dp
                    }
                )
        ) {
            // Iconic lowercase Metro "start" header + customize controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "start",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleQuickPersonalize(!isQuickPersonalizeOpen) },
                        modifier = Modifier.testTag("quick_personalize_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "Customize accent color and live tiles",
                            tint = if (isQuickPersonalizeOpen) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                        )
                    }

                    IconButton(
                        onClick = { if (isEditMode) onExitEditMode() else onEnterEditMode() },
                        modifier = Modifier.testTag("toggle_edit_start_button")
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Filled.Check else Icons.Filled.Tune,
                            contentDescription = if (isEditMode) "Done editing tiles" else "Resize and organize tiles",
                            tint = if (isEditMode) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            if (isEditMode) {
                Text(
                    text = "Tap a tile to resize (S/M/W/L), pick color, toggle flip, or reorder",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Responsive Metro Live Tile Grid
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                val gap: Dp = 6.dp
                val unitSize: Dp = (maxWidth - gap * (columns - 1)) / columns
                val gridHeight: Dp = if (totalRows == 0) 120.dp else unitSize * totalRows + gap * (totalRows - 1)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                ) {
                    placedTiles.forEach { placed ->
                        val targetX = (unitSize + gap) * placed.col
                        val targetY = (unitSize + gap) * placed.row
                        val targetW = unitSize * placed.colSpan + gap * (placed.colSpan - 1)
                        val targetH = unitSize * placed.rowSpan + gap * (placed.rowSpan - 1)

                        val animX by animateDpAsState(
                            targetValue = targetX,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "tx_${placed.tile.id}"
                        )
                        val animY by animateDpAsState(
                            targetValue = targetY,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "ty_${placed.tile.id}"
                        )
                        val animW by animateDpAsState(
                            targetValue = targetW,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "tw_${placed.tile.id}"
                        )
                        val animH by animateDpAsState(
                            targetValue = targetH,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "th_${placed.tile.id}"
                        )

                        val tileFeed = remember(feed, placed.tile.installedPackageName) {
                            val pkg = placed.tile.installedPackageName
                            if (pkg != null) {
                                feed.copy(installedApp = installedAppsByPackage[pkg])
                            } else {
                                feed
                            }
                        }

                        LiveTile(
                            tile = placed.tile,
                            feed = tileFeed,
                            settings = settings,
                            isEditMode = isEditMode,
                            isSelectedInEdit = selectedEditTileId == placed.tile.id,
                            onClick = { onTileClick(placed.tile) },
                            onLongPress = { onTileLongPress(placed.tile) },
                            onCycleSize = { onCycleTileSize(placed.tile.id) },
                            onUnpin = { onUnpinTile(placed.tile.id) },
                            modifier = Modifier
                                .offset(x = animX, y = animY)
                                .width(animW)
                                .height(animH)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Iconic Windows 10 Mobile "All apps" slide-up & pivot action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -18f) onNavigateAllApps()
                            }
                        }
                        .clickable(onClick = onNavigateAllApps)
                        .padding(horizontal = 8.dp)
                        .testTag("slide_up_apps_hint"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Swipe up for all apps",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Swipe up for apps",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                    )
                }

                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onNavigateAllApps)
                        .padding(horizontal = 12.dp)
                        .testTag("all_apps_link"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "All apps",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Go to All apps",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        TileEditDock(
            visible = isEditMode,
            selectedTile = selectedTile,
            onResizeTile = onResizeTile,
            onUpdateTileColor = onUpdateTileColor,
            onToggleTileFlip = onToggleTileFlip,
            onMoveTile = onMoveTile,
            onUnpinTile = onUnpinTile,
            onExitEditMode = onExitEditMode,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )

        QuickPersonalizeSheet(
            visible = isQuickPersonalizeOpen && !isEditMode,
            settings = settings,
            hasCustomTileColors = hasCustomColors,
            onUpdateAccent = onUpdateAccent,
            onUpdateTileColorStyle = onUpdateTileColorStyle,
            onUpdateLiveAnimations = onUpdateLiveAnimations,
            onUpdateFlipCadence = onUpdateFlipCadence,
            onUpdateTileTransparency = onUpdateTileTransparency,
            onUpdateShowMoreTiles = onUpdateShowMoreTiles,
            onClearCustomTileColors = onClearCustomTileColors,
            onOpenFullSettings = onOpenFullSettings,
            onClose = { onToggleQuickPersonalize(false) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
