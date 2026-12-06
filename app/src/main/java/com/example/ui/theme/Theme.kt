package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MobiWorldDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepGoldSurface,
    onPrimaryContainer = RadiantGold,
    secondary = RadiantGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = SoftGraphite,
    onSecondaryContainer = PureAlabaster,
    tertiary = EmeraldActivated,
    onTertiary = ObsidianBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldActivated,
    background = ObsidianBlack,
    onBackground = PureAlabaster,
    surface = MatteCharcoal,
    onSurface = PureAlabaster,
    surfaceVariant = ElevatedCarbon,
    onSurfaceVariant = SoftPlatinum,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = MatteCharcoal,
    surfaceContainer = ElevatedCarbon,
    surfaceContainerHigh = SoftGraphite,
    surfaceContainerHighest = ColorTokens.HighestSurface,
    outline = HairlineBorder,
    outlineVariant = GoldBorderSubtle,
    error = CrimsonAlert,
    onError = ObsidianBlack,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

private object ColorTokens {
    val HighestSurface = SoftGraphite
}

val MobiWorldShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MobiWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MobiWorldDarkColorScheme,
        typography = MobiWorldTypography,
        shapes = MobiWorldShapes,
        content = content
    )
}
