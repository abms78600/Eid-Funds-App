package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EidFundColorScheme = lightColorScheme(
    primary = DeepIslamicGreen,
    onPrimary = CardWhite,
    primaryContainer = SoftMint,
    onPrimaryContainer = DeepIslamicGreen,
    secondary = EmeraldGreen,
    onSecondary = CardWhite,
    secondaryContainer = CategoryMasjidBg,
    onSecondaryContainer = DeepIslamicGreen,
    tertiary = PremiumGold,
    onTertiary = DarkText,
    tertiaryContainer = PremiumGoldSoft,
    onTertiaryContainer = DarkText,
    background = AppBackground,
    onBackground = DarkText,
    surface = CardWhite,
    onSurface = DarkText,
    surfaceVariant = SoftMint,
    onSurfaceVariant = MutedText,
    outline = MintBorder,
    outlineVariant = SubtleDivider,
    error = DangerRed,
    onError = CardWhite,
    errorContainer = DangerRedBg,
    onErrorContainer = DangerRed
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EidFundManagerTheme(
    isUrdu: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EidFundColorScheme,
        typography = buildAppTypography(isUrdu = isUrdu),
        shapes = AppShapes,
        content = content
    )
}
