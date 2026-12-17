package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.os.model.AuraAccent

// Crisp Metro / Windows 10 Mobile square-edged geometry
private val Windows10Shapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

fun AuraAccent.toColor(): Color = when (this) {
    AuraAccent.CYAN -> AccentLumiaCyan
    AuraAccent.COBALT -> AccentWindowsBlue
    AuraAccent.EMERALD -> AccentEmerald
    AuraAccent.CRIMSON -> AccentCrimson
    AuraAccent.AMBER -> AccentAmber
    AuraAccent.VIOLET -> AccentViolet
    AuraAccent.MAGENTA -> AccentMagenta
    AuraAccent.LIME -> AccentLime
    AuraAccent.TEAL -> AccentTeal
    AuraAccent.STEEL -> AccentSteel
    AuraAccent.CORAL -> AccentCoral
    AuraAccent.INDIGO -> AccentIndigo
}

@Composable
fun Metro10Theme(
    accent: AuraAccent = AuraAccent.COBALT,
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val primary = accent.toColor()
    val secondary = when (accent) {
        AuraAccent.CYAN -> AccentWindowsBlue
        AuraAccent.COBALT -> AccentLumiaCyan
        AuraAccent.EMERALD -> AccentLumiaCyan
        AuraAccent.CRIMSON -> AccentAmber
        AuraAccent.AMBER -> AccentCrimson
        AuraAccent.VIOLET -> AccentMagenta
        AuraAccent.MAGENTA -> AccentViolet
        AuraAccent.LIME -> AccentEmerald
        AuraAccent.TEAL -> AccentWindowsBlue
        AuraAccent.STEEL -> AccentLumiaCyan
        AuraAccent.CORAL -> AccentAmber
        AuraAccent.INDIGO -> AccentMagenta
    }

    val colorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.28f),
            onPrimaryContainer = LumiaDarkTextPrimary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = LumiaDarkElevated,
            onSecondaryContainer = LumiaDarkTextPrimary,
            tertiary = AccentAmber,
            onTertiary = LumiaBlack,
            background = LumiaBlack,
            onBackground = LumiaDarkTextPrimary,
            surface = LumiaDarkSurface,
            onSurface = LumiaDarkTextPrimary,
            surfaceVariant = LumiaDarkElevated,
            onSurfaceVariant = LumiaDarkTextSecondary,
            outline = LumiaDarkOutline,
            outlineVariant = LumiaDarkChrome,
            error = MetroDanger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.16f),
            onPrimaryContainer = LumiaLightTextPrimary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = LumiaLightElevated,
            onSecondaryContainer = LumiaLightTextPrimary,
            tertiary = AccentAmber,
            onTertiary = LumiaWhite,
            background = LumiaWhite,
            onBackground = LumiaLightTextPrimary,
            surface = LumiaLightSurface,
            onSurface = LumiaLightTextPrimary,
            surfaceVariant = LumiaLightElevated,
            onSurfaceVariant = LumiaLightTextSecondary,
            outline = LumiaLightOutline,
            outlineVariant = LumiaLightChrome,
            error = MetroDanger,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MetroTypography,
        shapes = Windows10Shapes,
        content = content
    )
}
