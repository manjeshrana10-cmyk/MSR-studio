package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AuraColorScheme = darkColorScheme(
    primary = NeonIcePrimary,
    onPrimary = Color(0xFF021626),
    primaryContainer = Color(0xFF14385C),
    onPrimaryContainer = NeonIceSoft,
    secondary = NeonAzure,
    onSecondary = Color(0xFF03172B),
    secondaryContainer = Color(0xFF112945),
    onSecondaryContainer = TextPrimary,
    tertiary = NeonCyanGlow,
    onTertiary = Color(0xFF011921),
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = MidnightDeep,
    onSurface = TextPrimary,
    surfaceVariant = SlateGlassBase,
    onSurfaceVariant = TextSecondary,
    outline = GlassRimBorder.copy(alpha = 0.35f),
    outlineVariant = GlassRimBorder.copy(alpha = 0.16f),
    error = ErrorCoral,
    onError = Color(0xFF28050B)
)

val AuraShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun AuraAtelierTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AuraColorScheme,
        typography = AuraTypography,
        shapes = AuraShapes,
        content = content
    )
}
