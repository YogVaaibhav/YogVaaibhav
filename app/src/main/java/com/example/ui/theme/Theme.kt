package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color(0xFFFFFBF2),
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = DeepGoldText,
    secondary = TempleGold,
    onSecondary = Color(0xFF1F1604),
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = DeepSaffronText,
    tertiary = VastuEmerald,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = DeepEmeraldText,
    background = WarmParchment,
    onBackground = InkPrimary,
    surface = CrispCream,
    onSurface = InkPrimary,
    surfaceVariant = SoftIvory,
    onSurfaceVariant = InkSecondary,
    outline = SandstoneBorder,
    outlineVariant = Color(0xFFEAE2D3),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousGold,
    onPrimary = DeepIndigo,
    primaryContainer = TwilightIndigo,
    onPrimaryContainer = Color(0xFFFCEBC2),
    secondary = SacredSaffron,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF472517),
    onSecondaryContainer = SaffronContainer,
    tertiary = Color(0xFF4EC2A5),
    onTertiary = DeepEmeraldText,
    tertiaryContainer = Color(0xFF134236),
    onTertiaryContainer = EmeraldContainer,
    background = DarkSurface,
    onBackground = DarkTextPrimary,
    surface = DarkSurfaceVariant,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF2B2447),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val YogVaaibhavShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YogVaaibhavTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = YogVaaibhavShapes,
        content = content
    )
}
