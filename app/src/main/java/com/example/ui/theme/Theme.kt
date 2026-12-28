package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MinikRadyoDarkColors = darkColorScheme(
    primary = AmberGlow,
    onPrimary = OnAmberDark,
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = AmberBright,
    secondary = SignalMint,
    onSecondary = OnSignalMintDark,
    secondaryContainer = SignalMintContainerDark,
    onSecondaryContainer = SignalMint,
    tertiary = WarmCoral,
    onTertiary = OnAmberDark,
    tertiaryContainer = WarmCoralContainerDark,
    onTertiaryContainer = WarmCoral,
    background = DarkBackground,
    onBackground = CreamInk,
    surface = DarkSurface,
    onSurface = CreamInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = CreamInkMuted,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = WarmCoral,
    onError = OnAmberDark,
    errorContainer = WarmCoralContainerDark,
    onErrorContainer = WarmCoral
)

private val MinikRadyoLightColors = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracottaLight,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = TerracottaPrimary,
    secondary = PineSignal,
    onSecondary = OnTerracottaLight,
    secondaryContainer = PineSignalContainerLight,
    onSecondaryContainer = PineSignal,
    tertiary = CrimsonLight,
    onTertiary = OnTerracottaLight,
    tertiaryContainer = CrimsonContainerLight,
    onTertiaryContainer = CrimsonLight,
    background = LightBackground,
    onBackground = EspressoInk,
    surface = LightSurface,
    onSurface = EspressoInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = EspressoInkMuted,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = CrimsonLight,
    onError = OnTerracottaLight,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = CrimsonLight
)

val MinikRadyoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MinikRadyoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MinikRadyoDarkColors else MinikRadyoLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MinikRadyoTypography,
        shapes = MinikRadyoShapes,
        content = content
    )
}
