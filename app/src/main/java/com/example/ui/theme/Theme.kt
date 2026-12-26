package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DevotionalPalette(
    val outerFrameTop: Color,
    val outerFrameBottom: Color,
    val pageTop: Color,
    val pageCenter: Color,
    val pageBottom: Color,
    val damaskColor: Color,
    val borderColor: Color,
    val cornerScrollColor: Color,
    val dividerRed: Color,
    val dividerDark: Color,
    val headingColor: Color,
    val subtitleColor: Color,
    val lyricsColor: Color,
    val verseMarkerColor: Color,
    val topBarBg: Color,
    val topBarContent: Color,
    val bottomBarBg: Color,
    val buttonSurface: Color,
    val placeholderBg: Color,
    val placeholderBorder: Color,
    val isDark: Boolean
)

private val LightDevotionalPalette = DevotionalPalette(
    outerFrameTop = SaffronBright,
    outerFrameBottom = SaffronEdge,
    pageTop = SaffronGoldTop,
    pageCenter = WarmGoldCenter,
    pageBottom = SaffronGoldTop,
    damaskColor = DamaskPatternLight,
    borderColor = OrnateRed,
    cornerScrollColor = KumkumMaroon,
    dividerRed = VermilionAccent,
    dividerDark = DeepInkMarathi,
    headingColor = KumkumMaroon,
    subtitleColor = WarmBrownSubtitle,
    lyricsColor = DeepInkMarathi,
    verseMarkerColor = KumkumMaroon,
    topBarBg = DeepSindoor,
    topBarContent = CreamHighlight,
    bottomBarBg = DeepSindoor,
    buttonSurface = CreamHighlight,
    placeholderBg = Color(0xFFFFE0B2),
    placeholderBorder = VermilionAccent,
    isDark = false
)

private val DarkDevotionalPalette = DevotionalPalette(
    outerFrameTop = Color(0xFF140A05),
    outerFrameBottom = Color(0xFF1E0F08),
    pageTop = NightTempleBg,
    pageCenter = NightTempleSurface,
    pageBottom = NightTempleBg,
    damaskColor = NightDamaskPattern,
    borderColor = NightBorderGold,
    cornerScrollColor = NightBorderGold,
    dividerRed = NightDivider,
    dividerDark = NightBorderGold,
    headingColor = NightTextHeading,
    subtitleColor = NightSubtitle,
    lyricsColor = NightTextGold,
    verseMarkerColor = Color(0xFFFF9800),
    topBarBg = NightMaroonBar,
    topBarContent = NightTextGold,
    bottomBarBg = NightMaroonBar,
    buttonSurface = NightTempleCard,
    placeholderBg = Color(0xFF3E2212),
    placeholderBorder = NightTextHeading,
    isDark = true
)

val LocalDevotionalPalette = staticCompositionLocalOf { LightDevotionalPalette }

private val LightColorScheme = lightColorScheme(
    primary = KumkumMaroon,
    onPrimary = CreamHighlight,
    primaryContainer = CreamHighlight,
    onPrimaryContainer = DeepSindoor,
    secondary = GoldLeaf,
    onSecondary = DeepInkMarathi,
    secondaryContainer = TurmericGoldMid,
    onSecondaryContainer = DeepInkMarathi,
    tertiary = VermilionAccent,
    onTertiary = Color.White,
    background = SaffronGoldTop,
    onBackground = DeepInkMarathi,
    surface = WarmGoldCenter,
    onSurface = DeepInkMarathi,
    surfaceVariant = ParchmentGold,
    onSurfaceVariant = WarmBrownSubtitle,
    outline = OrnateRed
)

private val DarkColorScheme = darkColorScheme(
    primary = NightTextHeading,
    onPrimary = NightTempleBg,
    primaryContainer = NightTempleCard,
    onPrimaryContainer = NightTextGold,
    secondary = NightBorderGold,
    onSecondary = NightTempleBg,
    secondaryContainer = NightDamaskPattern,
    onSecondaryContainer = NightTextGold,
    tertiary = NightKumkum,
    onTertiary = NightTextGold,
    background = NightTempleBg,
    onBackground = NightTextGold,
    surface = NightTempleSurface,
    onSurface = NightTextGold,
    surfaceVariant = NightTempleCard,
    onSurfaceVariant = NightSubtitle,
    outline = NightBorderGold
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun JiveshwarNityasevaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val devotionalPalette = if (darkTheme) DarkDevotionalPalette else LightDevotionalPalette

    CompositionLocalProvider(LocalDevotionalPalette provides devotionalPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
