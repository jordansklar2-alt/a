package com.example.os.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.os.model.AuraAccent
import com.example.os.model.LauncherSettings
import com.example.os.model.LiveTileFlipCadence
import com.example.os.model.StartTile
import com.example.os.model.TileColorStyle
import com.example.os.model.TileSize

@Composable
fun TileEditDock(
    visible: Boolean,
    selectedTile: StartTile?,
    onResizeTile: (String, TileSize) -> Unit,
    onUpdateTileColor: (String, Long?) -> Unit,
    onToggleTileFlip: (String) -> Unit,
    onMoveTile: (String, Int) -> Unit,
    onUnpinTile: (String) -> Unit,
    onExitEditMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedTile?.let { "Editing: ${it.title}" } ?: "Select any tile to customize",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onExitEditMode)
                            .padding(horizontal = 16.dp)
                            .testTag("edit_done_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                if (selectedTile != null) {
                    Spacer(Modifier.height(10.dp))

                    // Size selector row (Small, Medium, Wide, Large)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TileSize.entries.forEach { sizeOption ->
                            val isCurrent = selectedTile.size == sizeOption
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .background(
                                        if (isCurrent) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { onResizeTile(selectedTile.id, sizeOption) }
                                    .padding(horizontal = 14.dp)
                                    .testTag("resize_${sizeOption.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sizeOption.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Per-tile color swatches row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isAutoColor = selectedTile.customHexColor == null
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    if (isAutoColor) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onUpdateTileColor(selectedTile.id, null) }
                                .padding(horizontal = 12.dp)
                                .testTag("tile_color_auto"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Auto",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isAutoColor) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        AuraAccent.entries.forEach { swatch ->
                            val isSelectedColor = selectedTile.customHexColor == swatch.hex
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clickable { onUpdateTileColor(selectedTile.id, swatch.hex) }
                                    .padding(4.dp)
                                    .background(Color(swatch.hex))
                                    .then(
                                        if (isSelectedColor) Modifier.border(2.dp, MaterialTheme.colorScheme.onBackground)
                                        else Modifier
                                    )
                                    .testTag("tile_color_${swatch.name}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelectedColor) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = swatch.displayName,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Flip toggle + Reorder + Unpin actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    if (selectedTile.liveFlipEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    1.dp,
                                    if (selectedTile.liveFlipEnabled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                                .clickable { onToggleTileFlip(selectedTile.id) }
                                .padding(horizontal = 12.dp)
                                .testTag("tile_toggle_flip"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Autorenew,
                                contentDescription = "Toggle live tile flip",
                                tint = if (selectedTile.liveFlipEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (selectedTile.liveFlipEnabled) "Live flip: On" else "Live flip: Off",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = { onMoveTile(selectedTile.id, -1) },
                                modifier = Modifier.testTag("move_tile_up")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ArrowUpward,
                                    contentDescription = "Move tile earlier",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onMoveTile(selectedTile.id, 1) },
                                modifier = Modifier.testTag("move_tile_down")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ArrowDownward,
                                    contentDescription = "Move tile later",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onUnpinTile(selectedTile.id) },
                                modifier = Modifier.testTag("dock_unpin_tile")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Unpin tile",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickPersonalizeSheet(
    visible: Boolean,
    settings: LauncherSettings,
    hasCustomTileColors: Boolean,
    onUpdateAccent: (AuraAccent) -> Unit,
    onUpdateTileColorStyle: (TileColorStyle) -> Unit,
    onUpdateLiveAnimations: (Boolean) -> Unit,
    onUpdateFlipCadence: (LiveTileFlipCadence) -> Unit,
    onUpdateTileTransparency: (Float) -> Unit,
    onUpdateShowMoreTiles: (Boolean) -> Unit,
    onClearCustomTileColors: () -> Unit,
    onOpenFullSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary)
                .testTag("quick_personalize_sheet")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "personalize tiles",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_quick_personalize")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close personalization",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Accent swatches
                Text(
                    text = "Accent color (${settings.accent.displayName})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                .testTag("quick_accent_${accent.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = accent.displayName, tint = Color.White)
                            }
                        }
                    }
                }

                // Tile color style
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TileColorStyle.entries.forEach { style ->
                        val selected = settings.tileColorStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onUpdateTileColorStyle(style) }
                                .testTag("quick_color_style_${style.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Live tile animations & cadence
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Live Tile flipping", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Periodic 3D flip animations",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.liveTileAnimationsEnabled,
                        onCheckedChange = onUpdateLiveAnimations,
                        modifier = Modifier.testTag("quick_live_flip_switch")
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
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { onUpdateFlipCadence(cadence) }
                                    .testTag("quick_cadence_${cadence.name}"),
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

                // Dense grid & transparency
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Show more tiles (6-col)", style = MaterialTheme.typography.titleMedium)
                    Switch(
                        checked = settings.showMoreTiles,
                        onCheckedChange = onUpdateShowMoreTiles,
                        modifier = Modifier.testTag("quick_more_tiles_switch")
                    )
                }

                Column {
                    Text(
                        text = "Tile transparency (${(settings.tileTransparency * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodyMedium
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasCustomTileColors) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline)
                                .clickable(onClick = onClearCustomTileColors)
                                .testTag("quick_reset_tile_colors"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Reset tile colors", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(1.dp, MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onOpenFullSettings)
                            .testTag("quick_all_settings"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All personalization",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
