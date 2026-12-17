package com.example.os.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.model.OsNotification
import com.example.os.model.QuickTogglesState
import com.example.os.model.SystemAppId
import com.example.os.model.SystemTelemetry
import java.util.Locale

private data class QuickActionItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val isActive: Boolean,
    val onClick: () -> Unit
)

/**
 * Exact Windows 10 Mobile Lumia Action Center (Notification Bar):
 * - Top status bar stays pinned at top
 * - Scrollable app-grouped notifications + "Clear all" in the upper area
 * - "Expand / Collapse" + Brightness slider + 4-col Quick Action tiles docked at the bottom
 * - Classic centered horizontal grabber handle to pull shut
 */
@Composable
fun ActionCenterSheet(
    visible: Boolean,
    currentTimeMillis: Long,
    use24Hour: Boolean,
    quickToggles: QuickTogglesState,
    telemetry: SystemTelemetry,
    notifications: List<OsNotification>,
    unreadMailCount: Int,
    unreadMessageCount: Int,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleLocation: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onLockDevice: () -> Unit,
    onOpenSettings: () -> Unit,
    onNotificationClick: (OsNotification) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(180)),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(260, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(160)),
        modifier = modifier
    ) {
        var expanded by remember { mutableStateOf(true) }

        val quickItems = remember(quickToggles) {
            listOf(
                QuickActionItem("wifi", "Wi-Fi", Icons.Filled.Wifi, quickToggles.wifiEnabled, onToggleWifi),
                QuickActionItem("bt", "Bluetooth", Icons.Filled.Bluetooth, quickToggles.bluetoothEnabled, onToggleBluetooth),
                QuickActionItem("flash", "Flashlight", Icons.Filled.FlashlightOn, quickToggles.flashlightEnabled, onToggleFlashlight),
                QuickActionItem("plane", "Airplane mode", Icons.Filled.AirplanemodeActive, quickToggles.airplaneMode, onToggleAirplane),
                QuickActionItem("loc", "Location", Icons.Filled.LocationOn, quickToggles.locationEnabled, onToggleLocation),
                QuickActionItem("saver", "Battery saver", Icons.Filled.BatterySaver, quickToggles.batterySaver, onToggleBatterySaver),
                QuickActionItem("rot", "Rotation lock", Icons.Filled.ScreenRotation, !quickToggles.autoRotate, onToggleAutoRotate),
                QuickActionItem("lock", "Lock screen", Icons.Filled.Lock, false, onLockDevice),
                QuickActionItem("settings", "All settings", Icons.Filled.Settings, false, onOpenSettings)
            )
        }

        val groupedNotifications = remember(notifications) {
            notifications.groupBy { it.appName }
        }

        val shadeBg = if (MaterialTheme.colorScheme.background == Color.Black) {
            Color(0xD9080A0D)
        } else {
            Color(0xDCF2F4F7)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(shadeBg)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                .navigationBarsPadding()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -28f) onClose()
                    }
                }
                .testTag("action_center_sheet")
        ) {
            // Exact Windows 10 Mobile Status Bar at top of Notification Shade
            MetroStatusBar(
                currentTimeMillis = currentTimeMillis,
                use24Hour = use24Hour,
                telemetry = telemetry,
                quickToggles = quickToggles,
                unreadMailCount = unreadMailCount,
                unreadMessageCount = unreadMessageCount,
                onOpenActionCenter = onClose,
                transparentBackground = false
            )

            // Top action bar: "Clear all" right-aligned like Windows 10 Mobile
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${telemetry.networkLabel} · ${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (notifications.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onClearAllNotifications)
                            .padding(horizontal = 8.dp)
                            .testTag("clear_all_notifications_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Clear all",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Spacer(Modifier.height(48.dp))
                }
            }

            // Notifications List (grouped by app, Windows 10 Mobile style)
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No new notifications",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    groupedNotifications.forEach { (appName, itemsInGroup) ->
                        val targetApp = itemsInGroup.firstOrNull()?.targetApp
                        item(key = "grp_$appName") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(
                                            targetApp?.let { Color(it.defaultHex) }
                                                ?: MaterialTheme.colorScheme.primary
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = targetApp?.iconVector() ?: Icons.Outlined.Notifications,
                                        contentDescription = appName,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        items(itemsInGroup, key = { it.id }) { notif ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onNotificationClick(notif) }
                                    .padding(start = 12.dp, top = 8.dp, bottom = 10.dp, end = 2.dp)
                                    .testTag("notification_item_${notif.id}"),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = notif.timeLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = notif.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onDismissNotification(notif.id) },
                                    modifier = Modifier.testTag("dismiss_notif_${notif.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss notification",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom-anchored Windows 10 Mobile Quick Actions Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                // Expand / Collapse + Brightness strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { expanded = !expanded }
                            .padding(end = 12.dp)
                            .testTag("action_center_expand_btn"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = if (expanded) "Collapse" else "Expand",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Brightness6,
                            contentDescription = "Brightness",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Slider(
                            value = quickToggles.brightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0.2f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        )
                        Text(
                            text = "${(quickToggles.brightness * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 4-column Windows 10 Mobile Quick Action Grid (1 row collapsed, 2-3 rows expanded)
                val displayed = if (expanded) quickItems else quickItems.take(4)
                val rows = displayed.chunked(4)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowItems.forEach { item ->
                                val tileBg = if (item.isActive) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                                val tileFg = if (item.isActive) Color.White else MaterialTheme.colorScheme.onSurface

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .background(tileBg)
                                        .clickable(onClick = item.onClick)
                                        .padding(7.dp)
                                        .testTag("quick_action_${item.id}"),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = tileFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                                        color = tileFg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Classic Windows 10 Mobile Action Center pull-up grabber bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(onClick = onClose)
                        .testTag("close_action_center_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(3.dp)
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f))
                    )
                }
            }
        }
    }
}
