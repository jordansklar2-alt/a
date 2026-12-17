package com.example.os.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessAlarm
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.os.model.SystemAppId

fun SystemAppId.iconVector(): ImageVector = when (this) {
    SystemAppId.CALENDAR -> Icons.Outlined.CalendarToday
    SystemAppId.WEATHER -> Icons.Outlined.WbSunny
    SystemAppId.PHONE -> Icons.Outlined.Phone
    SystemAppId.MESSAGING -> Icons.Outlined.ChatBubbleOutline
    SystemAppId.MAIL -> Icons.Outlined.MailOutline
    SystemAppId.CAMERA -> Icons.Outlined.PhotoCamera
    SystemAppId.PHOTOS -> Icons.Outlined.PhotoLibrary
    SystemAppId.PEOPLE -> Icons.Outlined.People
    SystemAppId.STORE -> Icons.Outlined.ShoppingBag
    SystemAppId.MAPS -> Icons.Outlined.Place
    SystemAppId.INTERNET -> Icons.Outlined.Public
    SystemAppId.SETTINGS -> Icons.Outlined.Settings
    SystemAppId.CLOCK -> Icons.Outlined.AccessAlarm
    SystemAppId.CALCULATOR -> Icons.Outlined.Calculate
    SystemAppId.MUSIC -> Icons.Outlined.MusicNote
    SystemAppId.NOTES -> Icons.Outlined.Description
    SystemAppId.SYSTEM_MONITOR -> Icons.Outlined.Memory
    SystemAppId.TERMINAL -> Icons.Outlined.Terminal
}
