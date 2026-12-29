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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SukoonDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = MidnightBlack,
    primaryContainer = Color(0xFF282319),
    onPrimaryContainer = SoftGold,
    secondary = EmeraldGlow,
    onSecondary = MidnightBlack,
    secondaryContainer = DeepForestGreen,
    onSecondaryContainer = SoftIvory,
    tertiary = WarmSandstone,
    onTertiary = MidnightBlack,
    background = MidnightBlack,
    onBackground = SoftIvory,
    surface = DeepNavy,
    onSurface = SoftIvory,
    surfaceVariant = TransparentCharcoal,
    onSurfaceVariant = WarmBeige,
    outline = GlassRimSubtle,
    outlineVariant = Color(0x18F7F2E8),
    error = SerenityError,
    onError = Color.White,
    errorContainer = SerenityErrorContainer,
    onErrorContainer = Color(0xFFF6D2CE),
)

private val SukoonLightColorScheme = lightColorScheme(
    primary = DeepGold,
    onPrimary = SoftIvory,
    primaryContainer = Color(0xFFEDE1C9),
    onPrimaryContainer = Color(0xFF3A2A10),
    secondary = ForestGreen,
    onSecondary = SoftIvory,
    secondaryContainer = Color(0xFFD2E2D9),
    onSecondaryContainer = Color(0xFF0E241C),
    tertiary = WarmSandstone,
    onTertiary = CharcoalInk,
    background = IvoryCanvas,
    onBackground = CharcoalInk,
    surface = ParchmentSurface,
    onSurface = CharcoalInk,
    surfaceVariant = LinenCard,
    onSurfaceVariant = MutedSlateText,
    outline = GlassBorderLight,
    outlineVariant = Color(0x1A0D1B2A),
    error = Color(0xFFB34036),
    onError = Color.White,
    errorContainer = Color(0xFFF6DDD9),
    onErrorContainer = Color(0xFF4F130E),
)

val SukoonShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/**
 * Scene-adaptive Liquid Glass optical properties tuned to match every nature scene's
 * luminance, color temperature, and contrast requirements.
 */
@Immutable
data class LiquidGlassPalette(
    val isDark: Boolean,
    val baseFillTop: Color,
    val baseFillBottom: Color,
    val strongFillTop: Color,
    val strongFillBottom: Color,
    val navCapsuleFillTop: Color,
    val navCapsuleFillBottom: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentSecondary: Color,
    val rimTopLeft: Color,
    val rimMid: Color,
    val rimBottomRight: Color,
    val specularTint: Color,
    val scrimTint: Color,
    val scrimExtra: Float,
    val primaryText: Color,
    val secondaryText: Color,
)

fun liquidGlassPaletteFor(environmentId: String, darkTheme: Boolean): LiquidGlassPalette {
    val lightBoost = if (darkTheme) 0f else 0.06f
    return when (environmentId) {
        "forest", "lake_trees", "cabin" -> LiquidGlassPalette(
            isDark = darkTheme,
            baseFillTop = Color(0xFF132620).copy(alpha = if (darkTheme) 0.56f else 0.48f),
            baseFillBottom = Color(0xFF0A1412).copy(alpha = if (darkTheme) 0.68f else 0.58f),
            strongFillTop = Color(0xFF162C25).copy(alpha = 0.72f),
            strongFillBottom = Color(0xFF0A1311).copy(alpha = 0.84f),
            navCapsuleFillTop = Color(0xFF193028).copy(alpha = 0.64f),
            navCapsuleFillBottom = Color(0xFF0A1411).copy(alpha = 0.78f),
            accent = ChampagneGold,
            accentSoft = SoftGold,
            accentSecondary = EmeraldSoft,
            rimTopLeft = PureHighlight.copy(alpha = 0.44f + lightBoost),
            rimMid = SoftIvory.copy(alpha = 0.12f),
            rimBottomRight = EmeraldSoft.copy(alpha = 0.28f),
            specularTint = PureHighlight.copy(alpha = 0.16f),
            scrimTint = Color(0xFF060E0C),
            scrimExtra = 0f,
            primaryText = SoftIvory,
            secondaryText = WarmBeige.copy(alpha = 0.82f),
        )
        "desert_gold", "mountain_sunrise" -> LiquidGlassPalette(
            isDark = darkTheme,
            baseFillTop = Color(0xFF211B16).copy(alpha = if (darkTheme) 0.56f else 0.50f),
            baseFillBottom = Color(0xFF110D0A).copy(alpha = if (darkTheme) 0.68f else 0.60f),
            strongFillTop = Color(0xFF282019).copy(alpha = 0.72f),
            strongFillBottom = Color(0xFF120E0B).copy(alpha = 0.84f),
            navCapsuleFillTop = Color(0xFF292119).copy(alpha = 0.66f),
            navCapsuleFillBottom = Color(0xFF100C09).copy(alpha = 0.80f),
            accent = ChampagneGold,
            accentSoft = SoftGold,
            accentSecondary = WarmSandstone,
            rimTopLeft = Color(0xFFFFF4DC).copy(alpha = 0.48f + lightBoost),
            rimMid = WarmSandstone.copy(alpha = 0.14f),
            rimBottomRight = ChampagneGold.copy(alpha = 0.30f),
            specularTint = Color(0xFFFFF5DF).copy(alpha = 0.16f),
            scrimTint = Color(0xFF0F0B08),
            scrimExtra = 0.08f,
            primaryText = SoftIvory,
            secondaryText = WarmBeige.copy(alpha = 0.86f),
        )
        "desert_night", "night_sky" -> LiquidGlassPalette(
            isDark = darkTheme,
            baseFillTop = Color(0xFF141D2A).copy(alpha = if (darkTheme) 0.54f else 0.46f),
            baseFillBottom = Color(0xFF080D14).copy(alpha = if (darkTheme) 0.66f else 0.56f),
            strongFillTop = Color(0xFF172231).copy(alpha = 0.72f),
            strongFillBottom = Color(0xFF090F17).copy(alpha = 0.84f),
            navCapsuleFillTop = Color(0xFF1B2738).copy(alpha = 0.64f),
            navCapsuleFillBottom = Color(0xFF080E16).copy(alpha = 0.78f),
            accent = ChampagneGold,
            accentSoft = SoftGold,
            accentSecondary = Color(0xFF8FB4D8),
            rimTopLeft = PureHighlight.copy(alpha = 0.46f + lightBoost),
            rimMid = SoftIvory.copy(alpha = 0.12f),
            rimBottomRight = Color(0xFF9AC2E6).copy(alpha = 0.24f),
            specularTint = PureHighlight.copy(alpha = 0.17f),
            scrimTint = Color(0xFF050910),
            scrimExtra = -0.02f,
            primaryText = SoftIvory,
            secondaryText = WarmBeige.copy(alpha = 0.82f),
        )
        else -> LiquidGlassPalette( // ocean_sunset, mountain_mist, rain_window
            isDark = darkTheme,
            baseFillTop = Color(0xFF162028).copy(alpha = if (darkTheme) 0.56f else 0.48f),
            baseFillBottom = Color(0xFF0B1116).copy(alpha = if (darkTheme) 0.68f else 0.58f),
            strongFillTop = Color(0xFF1A252E).copy(alpha = 0.72f),
            strongFillBottom = Color(0xFF0A1015).copy(alpha = 0.84f),
            navCapsuleFillTop = Color(0xFF1D2A34).copy(alpha = 0.66f),
            navCapsuleFillBottom = Color(0xFF090F14).copy(alpha = 0.80f),
            accent = ChampagneGold,
            accentSoft = SoftGold,
            accentSecondary = EmeraldSoft,
            rimTopLeft = PureHighlight.copy(alpha = 0.46f + lightBoost),
            rimMid = SoftIvory.copy(alpha = 0.13f),
            rimBottomRight = ChampagneGold.copy(alpha = 0.25f),
            specularTint = PureHighlight.copy(alpha = 0.16f),
            scrimTint = Color(0xFF070C11),
            scrimExtra = 0.04f,
            primaryText = SoftIvory,
            secondaryText = WarmBeige.copy(alpha = 0.84f),
        )
    }
}

val LocalLiquidGlass = staticCompositionLocalOf {
    liquidGlassPaletteFor(environmentId = "forest", darkTheme = true)
}

@Composable
fun SukoonTheme(
    darkTheme: Boolean = true,
    isRtl: Boolean = true,
    environmentId: String = "forest",
    effectsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SukoonDarkColorScheme else SukoonLightColorScheme
    val glassPalette = liquidGlassPaletteFor(environmentId, darkTheme)
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLiquidGlass provides glassPalette,
        LocalReducedMotion provides !effectsEnabled,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SukoonTypography,
            shapes = SukoonShapes,
            content = content,
        )
    }
}

val LocalReducedMotion = staticCompositionLocalOf { false }
