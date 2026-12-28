package com.minivinylswap.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MiniVinylLightColorScheme = lightColorScheme(
    primary = VibrantPurple,
    onPrimary = OnVibrantPurple,
    primaryContainer = SoftPurpleContainer,
    onPrimaryContainer = OnSoftPurpleContainer,
    secondary = BrightTeal,
    onSecondary = OnBrightTeal,
    secondaryContainer = SoftTealContainer,
    onSecondaryContainer = OnSoftTealContainer,
    tertiary = SunnyYellow,
    onTertiary = WarmAmberText,
    tertiaryContainer = SoftSunnyContainer,
    onTertiaryContainer = OnSoftSunnyContainer,
    background = LavenderOffWhiteBackground,
    onBackground = DeepInkText,
    surface = CrispWhiteSurface,
    onSurface = DeepInkText,
    surfaceVariant = SoftLavenderSurfaceContainer,
    onSurfaceVariant = MediumSlateText,
    surfaceContainerLowest = CrispWhiteSurface,
    surfaceContainerLow = SoftLavenderSurfaceLow,
    surfaceContainer = SoftLavenderSurfaceContainer,
    surfaceContainerHigh = SoftLavenderSurfaceHigh,
    surfaceContainerHighest = SoftLavenderSurfaceHighest,
    outline = SoftOutline,
    outlineVariant = SoftOutlineVariant,
    error = SoftError,
    onError = OnSoftError,
    errorContainer = SoftErrorContainer,
    onErrorContainer = OnSoftErrorContainer,
)

@Immutable
data class VinylExtendedColors(
    val verifiedAccent: Color,
    val verifiedContainer: Color,
    val coralAccent: Color,
    val coralContainer: Color,
    val onCoralContainer: Color,
    val yellowAccent: Color,
    val tealAccent: Color,
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val vinylDisc: Color,
    val vinylGroove: Color,
    val phoneBody: Color,
    val phoneHighlight: Color,
    val phoneCamera: Color,
    val rarityCommonBg: Color,
    val rarityCommonText: Color,
    val rarityUncommonBg: Color,
    val rarityUncommonText: Color,
    val rarityRareBg: Color,
    val rarityRareText: Color,
    val rarityExclusiveBg: Color,
    val rarityExclusiveText: Color,
)

private val DefaultVinylExtendedColors = VinylExtendedColors(
    verifiedAccent = VerifiedMint,
    verifiedContainer = VerifiedMintContainer,
    coralAccent = WarmCoral,
    coralContainer = SoftCoralContainer,
    onCoralContainer = OnSoftCoralContainer,
    yellowAccent = SunnyYellow,
    tealAccent = BrightTeal,
    gradientStart = IconGradientTurquoise,
    gradientMid = VibrantPurple,
    gradientEnd = IconGradientPurple,
    vinylDisc = VinylDiscCharcoal,
    vinylGroove = VinylDiscGroove,
    phoneBody = CartoonPhoneBody,
    phoneHighlight = CartoonPhoneHighlight,
    phoneCamera = CartoonPhoneCamera,
    rarityCommonBg = RarityCommonBg,
    rarityCommonText = RarityCommonText,
    rarityUncommonBg = RarityUncommonBg,
    rarityUncommonText = RarityUncommonText,
    rarityRareBg = RarityRareBg,
    rarityRareText = RarityRareText,
    rarityExclusiveBg = RarityExclusiveBg,
    rarityExclusiveText = RarityExclusiveText,
)

val LocalVinylExtendedColors = staticCompositionLocalOf {
    DefaultVinylExtendedColors
}

private val MiniVinylShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VinylNfcTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalVinylExtendedColors provides DefaultVinylExtendedColors) {
        MaterialTheme(
            colorScheme = MiniVinylLightColorScheme,
            typography = VinylTypography,
            shapes = MiniVinylShapes,
            content = content,
        )
    }
}
