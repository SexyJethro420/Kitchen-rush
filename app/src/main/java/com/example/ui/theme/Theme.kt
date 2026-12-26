package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightKitchenColorScheme = lightColorScheme(
    primary = ChiliRed,
    onPrimary = WarmIvory,
    primaryContainer = ChiliRedLight,
    onPrimaryContainer = ChiliRedDark,
    secondary = CheddarGold,
    onSecondary = EspressoInk,
    secondaryContainer = CheddarGoldLight,
    onSecondaryContainer = EspressoInk,
    tertiary = BasilGreen,
    onTertiary = WarmIvory,
    tertiaryContainer = BasilGreenLight,
    onTertiaryContainer = BasilGreenDark,
    background = ParchmentCream,
    onBackground = EspressoInk,
    surface = WarmIvory,
    onSurface = EspressoInk,
    surfaceVariant = ButcherBlock,
    onSurfaceVariant = CocoaText,
    outline = EspressoInk,
    outlineVariant = ToastBorder,
    error = ChiliRedDark,
    onError = WarmIvory
)

private val DarkKitchenColorScheme = darkColorScheme(
    primary = ChiliRed,
    onPrimary = WarmIvory,
    primaryContainer = ChiliRedDark,
    onPrimaryContainer = ChiliRedLight,
    secondary = CheddarGold,
    onSecondary = EspressoInk,
    secondaryContainer = CheddarGoldDark,
    onSecondaryContainer = CheddarGoldLight,
    tertiary = BasilGreen,
    onTertiary = WarmIvory,
    tertiaryContainer = BasilGreenDark,
    onTertiaryContainer = BasilGreenLight,
    background = HearthNight,
    onBackground = CreamInk,
    surface = HearthSurface,
    onSurface = CreamInk,
    surfaceVariant = HearthCard,
    onSurfaceVariant = ButcherBlock,
    outline = CheddarGold,
    outlineVariant = ToastBorder,
    error = ChiliRed,
    onError = WarmIvory
)

val KitchenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KitchenRushTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkKitchenColorScheme else LightKitchenColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KitchenTypography,
        shapes = KitchenShapes,
        content = content
    )
}
