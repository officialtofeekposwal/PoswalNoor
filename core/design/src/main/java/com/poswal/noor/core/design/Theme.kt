package com.poswal.noor.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Colours that Material3 has no slot for.
data class PoswalExtras(
    // text/icons that may be gold on this theme (contrast-checked)
    val gold: Color,
    // decoration only, never text
    val goldDecor: Color,
    // high-priority summary card
    val surfaceTeal: Color,
    // "Source: ..." text on normal surfaces
    val sourceLine: Color,
    val link: Color,
    // primary text/icons ON surfaceTeal (fixes unreadable text on teal card)
    val onSurfaceTeal: Color,
    // secondary text and SourceLine ON surfaceTeal (>= 4.5:1)
    val onSurfaceTealSecondary: Color
)

val LocalPoswalExtras = staticCompositionLocalOf {
    PoswalExtras(
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified
    )
}

// Every slot Material3 components read is set, so no default purple can leak in.
private val DarkScheme = darkColorScheme(
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkOnSurfaceSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceDim = DarkBackground,
    surfaceBright = DarkSurfaceHigh,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkGold,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkSurfaceTeal,
    onPrimaryContainer = DarkOnBackground,
    secondary = DarkPrimary,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = DarkOnBackground,
    tertiary = DarkGold,
    onTertiary = DarkOnGold,
    error = DarkError,
    onError = DarkOnPrimary,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkError,
    scrim = Color.Black
)
private val LightScheme = lightColorScheme(
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceDim = LightSurfaceVariant,
    surfaceBright = LightSurface,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightPrimary,
    secondary = LightPrimary,
    onSecondary = LightOnPrimary,
    secondaryContainer = LightPrimaryContainer,
    onSecondaryContainer = LightPrimary,
    tertiary = LightGoldText,
    onTertiary = LightOnPrimary,
    error = LightError,
    onError = LightOnPrimary,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightError,
    scrim = Color.Black
)
private val DarkExtras = PoswalExtras(
    DarkGold,
    DarkGold,
    DarkSurfaceTeal,
    DarkOnSurfaceSecondary,
    DarkPrimary,
    onSurfaceTeal = DarkOnBackground,
    onSurfaceTealSecondary = DarkOnTealSecondary
)
private val LightExtras = PoswalExtras(
    LightGoldText,
    LightGoldDecor,
    LightPrimary,
    LightOnSurfaceSecondary,
    LightLink,
    onSurfaceTeal = LightOnPrimary,
    onSurfaceTealSecondary = LightOnTealSecondary
)

/** Exactly two themes: Light and Dark. [dark] comes from user setting; first launch default = device mode. */
@Composable
fun PoswalNoorTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPoswalExtras provides if (dark) DarkExtras else LightExtras) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
    }
}
