package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
data class BoletimSemanticColors(
    val productionBg: Color,
    val productionFg: Color,
    val stopBg: Color,
    val stopFg: Color,
    val supportBg: Color,
    val supportFg: Color,
    val productionHighlightBg: Color,
    val productionHighlightBorder: Color,
    val productionHighlightAccent: Color
)

private val LightSemanticColors = BoletimSemanticColors(
    productionBg = ProductionBgLight,
    productionFg = ProductionFgLight,
    stopBg = StopBgLight,
    stopFg = StopFgLight,
    supportBg = SupportBgLight,
    supportFg = SupportFgLight,
    productionHighlightBg = TotalBarBgLight,
    productionHighlightBorder = TotalBarBorderLight,
    productionHighlightAccent = TotalBarAccentLight
)

private val DarkSemanticColors = BoletimSemanticColors(
    productionBg = ProductionBgDark,
    productionFg = ProductionFgDark,
    stopBg = StopBgDark,
    stopFg = StopFgDark,
    supportBg = SupportBgDark,
    supportFg = SupportFgDark,
    productionHighlightBg = TotalBarBgDark,
    productionHighlightBorder = TotalBarBorderDark,
    productionHighlightAccent = TotalBarAccentDark
)

val LocalBoletimColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = CobaltOnPrimaryLight,
    primaryContainer = CobaltPrimaryContainerLight,
    onPrimaryContainer = CobaltOnPrimaryContainerLight,
    secondary = GraphiteSecondaryLight,
    onSecondary = GraphiteOnSecondaryLight,
    secondaryContainer = GraphiteSecondaryContainerLight,
    onSecondaryContainer = GraphiteOnSecondaryContainerLight,
    tertiary = SteelTertiaryLight,
    onTertiary = SteelOnTertiaryLight,
    tertiaryContainer = SteelTertiaryContainerLight,
    onTertiaryContainer = SteelOnTertiaryContainerLight,
    background = NeutralBackgroundLight,
    onBackground = CharcoalInkLight,
    surface = PureSurfaceLight,
    onSurface = CharcoalInkLight,
    surfaceVariant = NeutralSurfaceVariantLight,
    onSurfaceVariant = SlateInkVariantLight,
    surfaceContainerLowest = PureSurfaceLight,
    surfaceContainerLow = NeutralSurfaceContainerLight,
    surfaceContainer = NeutralSurfaceContainerLight,
    surfaceContainerHigh = NeutralSurfaceVariantLight,
    outline = HairlineOutlineLight,
    outlineVariant = HairlineOutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryDark,
    primaryContainer = CobaltPrimaryContainerDark,
    onPrimaryContainer = CobaltOnPrimaryContainerDark,
    secondary = GraphiteSecondaryDark,
    onSecondary = GraphiteOnSecondaryDark,
    secondaryContainer = GraphiteSecondaryContainerDark,
    onSecondaryContainer = GraphiteOnSecondaryContainerDark,
    tertiary = SteelTertiaryDark,
    onTertiary = SteelOnTertiaryDark,
    tertiaryContainer = SteelTertiaryContainerDark,
    onTertiaryContainer = SteelOnTertiaryContainerDark,
    background = NightBackgroundDark,
    onBackground = LightInkDark,
    surface = NightSurfaceDark,
    onSurface = LightInkDark,
    surfaceVariant = NightSurfaceVariantDark,
    onSurfaceVariant = MutedInkDark,
    surfaceContainerLowest = NightBackgroundDark,
    surfaceContainerLow = NightSurfaceContainerDark,
    surfaceContainer = NightSurfaceContainerDark,
    surfaceContainerHigh = NightSurfaceVariantDark,
    outline = HairlineOutlineDark,
    outlineVariant = HairlineOutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

private val BoletimShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

@Composable
fun BoletimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalBoletimColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BoletimTypography,
            shapes = BoletimShapes,
            content = content
        )
    }
}

object BoletimThemeTokens {
    val colors: BoletimSemanticColors
        @Composable
        get() = LocalBoletimColors.current
}
