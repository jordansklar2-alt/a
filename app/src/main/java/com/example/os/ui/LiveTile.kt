package com.example.os.ui

import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.os.model.BackgroundMode
import com.example.os.model.LauncherSettings
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import com.example.os.model.TileColorStyle
import com.example.os.model.TileSize
import com.example.os.model.WallpaperPreset
import com.example.ui.theme.toColor
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiveTile(
    tile: StartTile,
    feed: LiveTileFeed,
    settings: LauncherSettings,
    isEditMode: Boolean,
    isSelectedInEdit: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onCycleSize: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val supportsFlip = remember(tile.id, tile.appId, tile.size) {
        tile.size != TileSize.SMALL || tile.appId in setOf(
            SystemAppId.WEATHER,
            SystemAppId.CALENDAR,
            SystemAppId.MESSAGING,
            SystemAppId.MAIL,
            SystemAppId.PHONE,
            SystemAppId.CLOCK,
            SystemAppId.SYSTEM_MONITOR,
            SystemAppId.MUSIC
        )
    }

    val flipActive = settings.liveTileAnimationsEnabled && tile.liveFlipEnabled && !isEditMode && supportsFlip

    var showBackFace by remember(tile.id) { mutableStateOf(false) }
    var cycleStep by remember(tile.id) { mutableIntStateOf(0) }

    LaunchedEffect(tile.id, flipActive, settings.flipCadence) {
        if (!flipActive) {
            showBackFace = false
            return@LaunchedEffect
        }
        val mult = settings.flipCadence.speedMultiplier
        val initialDelay = ((1400L + (abs(tile.id.hashCode()) % 7) * 580L) * mult).toLong()
        delay(initialDelay)
        while (true) {
            showBackFace = !showBackFace
            if (showBackFace) cycleStep++
            val baseHold = if (showBackFace) 4000L else 5200L + (abs(tile.id.hashCode()) % 4) * 650L
            delay((baseHold * mult).toLong().coerceAtLeast(1800L))
        }
    }

    // Slideshow photo cycling for Photos tile
    var photoIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(tile.appId, isEditMode, settings.liveTileAnimationsEnabled) {
        if (tile.appId == SystemAppId.PHOTOS && !isEditMode && settings.liveTileAnimationsEnabled) {
            while (true) {
                delay((3200L * settings.flipCadence.speedMultiplier).toLong().coerceAtLeast(1600L))
                photoIndex = (photoIndex + 1) % LumiaShowcasePhotos.size
            }
        }
    }

    val flipRotation by animateFloatAsState(
        targetValue = if (showBackFace && flipActive) 180f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "tile_flip_${tile.id}"
    )

    val flipDepthDip = 1f - 0.045f * sin((flipRotation / 180f) * PI).toFloat()

    val targetScale = when {
        isPressed -> 0.94f
        isEditMode && isSelectedInEdit -> 0.98f
        isEditMode -> 0.92f
        else -> 1f
    } * flipDepthDip

    val tileScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tile_scale_${tile.id}"
    )

    val baseAccentColor = remember(tile.customHexColor, tile.appId, settings.accent, settings.tileColorStyle) {
        when {
            tile.customHexColor != null -> Color(tile.customHexColor)
            settings.tileColorStyle == TileColorStyle.ACCENT_UNIFIED -> settings.accent.toColor()
            tile.appId != null -> Color(tile.appId.defaultHex)
            else -> settings.accent.toColor()
        }
    }

    val surfaceAlpha = when (settings.backgroundMode) {
        BackgroundMode.FULL_SCREEN -> (1f - settings.tileTransparency).coerceIn(0.28f, 0.96f)
        BackgroundMode.TILE_PICTURE -> 0.62f
        BackgroundMode.NONE -> 1f
    }

    val borderStrokeColor = when {
        isEditMode && isSelectedInEdit -> Color.White
        isEditMode -> Color.White.copy(alpha = 0.45f)
        settings.backgroundMode == BackgroundMode.FULL_SCREEN -> Color.White.copy(alpha = 0.16f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
                rotationX = flipRotation
                cameraDistance = 14f * density
            }
            .clipToBounds()
            .then(
                if (borderStrokeColor != Color.Transparent) {
                    Modifier.border(if (isSelectedInEdit) 2.dp else 0.8.dp, borderStrokeColor)
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick,
                onLongClick = onLongPress
            )
            .testTag("live_tile_${tile.id}")
    ) {
        val isShowingBack = flipRotation > 90f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isShowingBack) {
                        Modifier.graphicsLayer { rotationX = 180f }
                    } else {
                        Modifier
                    }
                )
        ) {
            // Tile background layer
            if (settings.backgroundMode == BackgroundMode.TILE_PICTURE) {
                TileWallpaperFill(settings = settings)
            }

            val tileTint = if (tile.appId == SystemAppId.PHOTOS && !isShowingBack) {
                Color.Black.copy(alpha = 0.22f)
            } else {
                baseAccentColor.copy(alpha = surfaceAlpha)
            }

            if (tile.appId == SystemAppId.PHOTOS && !isShowingBack) {
                Crossfade(
                    targetState = LumiaShowcasePhotos[photoIndex],
                    animationSpec = tween(900),
                    label = "photos_tile_fade"
                ) { resId ->
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "Photos live preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tileTint)
                )
            }

            // Tile content (Front vs Back face)
            if (!isShowingBack) {
                TileFrontFace(
                    tile = tile,
                    feed = feed
                )
            } else {
                TileBackFace(
                    tile = tile,
                    feed = feed,
                    cycleStep = cycleStep
                )
            }

            // Edit Mode corner controls
            if (isEditMode) {
                EditModeTileOverlay(
                    tile = tile,
                    onUnpin = onUnpin,
                    onCycleSize = onCycleSize
                )
            }
        }
    }
}

@Composable
private fun TileWallpaperFill(settings: LauncherSettings) {
    if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && !settings.customWallpaperUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(settings.customWallpaperUri),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else if (settings.wallpaperPreset.resId != null) {
        Image(
            painter = painterResource(id = settings.wallpaperPreset.resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun EditModeTileOverlay(
    tile: StartTile,
    onUnpin: () -> Unit,
    onCycleSize: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Top-left Unpin control with accessible 48.dp touch target
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .minimumInteractiveComponentSize()
                .clickable(onClick = onUnpin)
                .padding(4.dp)
                .testTag("tile_unpin_btn"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Unpin tile",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Top-right subtle indicator if tile has custom color
        if (tile.customHexColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(10.dp)
                    .background(Color(tile.customHexColor), CircleShape)
                    .border(1.dp, Color.White, CircleShape)
            )
        }

        // Bottom-right Resize cycle control with accessible 48.dp touch target
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .minimumInteractiveComponentSize()
                .clickable(onClick = onCycleSize)
                .padding(4.dp)
                .testTag("tile_resize_btn"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.75f))
                    .border(1.dp, Color.White.copy(alpha = 0.85f))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AspectRatio,
                    contentDescription = "Resize tile",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = tile.size.label.take(1),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = Color.White
                )
            }
        }
    }
}
