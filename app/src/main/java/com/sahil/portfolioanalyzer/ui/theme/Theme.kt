package com.sahil.portfolioanalyzer.ui.theme

import android.content.res.Configuration
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview

val LocalPortfolioColors = staticCompositionLocalOf { DarkPortfolioColors }
val LocalAppTypography = staticCompositionLocalOf { PortfolioTypography }
val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }

/**
 * True when the user turned animations off (system animator scale 0). Decorative motion
 * (glow drift, shimmer, typewriter, staggered entrance) is skipped in that case.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * NeoPOP theme. Dynamic colour is deliberately off: the brand palette is the look.
 * The colours are also mapped onto MaterialTheme so stock Material components match.
 */
@Composable
fun PortfolioAnalyzerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkPortfolioColors else LightPortfolioColors
    val reduceMotion = rememberReduceMotion()
    CompositionLocalProvider(
        LocalPortfolioColors provides colors,
        LocalAppTypography provides PortfolioTypography,
        LocalAppSpacing provides AppSpacing(),
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = PortfolioTypography.toMaterialTypography(),
            shapes = PortfolioMaterialShapes,
            content = content,
        )
    }
}

/** Shortcuts: `AppTheme.colors.gain`, `AppTheme.typography.display`, `AppTheme.spacing.screen`. */
object AppTheme {
    val colors: PortfolioColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPortfolioColors.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current

    val spacing: AppSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalAppSpacing.current

    val reduceMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReduceMotion.current
}

/** Maps the NeoPOP palette onto Material 3 roles. */
fun PortfolioColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = NeoPopColors.BrandViolet,
        onPrimary = NeoPopColors.Ink,
        primaryContainer = NeoPopColors.HeroViolet,
        onPrimaryContainer = NeoPopColors.Paper,
        secondary = NeoPopColors.BrandSoftPink,
        onSecondary = NeoPopColors.Ink,
        secondaryContainer = NeoPopColors.PinkEdgeBottom,
        onSecondaryContainer = NeoPopColors.Paper,
        tertiary = NeoPopColors.Pop,
        onTertiary = NeoPopColors.OnPop,
        error = loss,
        onError = onLoss,
        errorContainer = lossContainer,
        onErrorContainer = onLossContainer,
        background = background,
        onBackground = textPrimary,
        surface = background,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceElevated,
        surfaceContainerHighest = surfaceElevated,
        outline = textTertiary,
        outlineVariant = border,
        inverseSurface = snackbar,
        inverseOnSurface = onSnackbar,
        inversePrimary = NeoPopColors.HeroViolet,
        scrim = NeoPopColors.Ink,
    )
} else {
    lightColorScheme(
        primary = NeoPopColors.HeroViolet,
        onPrimary = NeoPopColors.White,
        primaryContainer = NeoPopColors.VioletEdgeRight,
        onPrimaryContainer = NeoPopColors.White,
        secondary = NeoPopColors.PinkEdgeRight,
        onSecondary = NeoPopColors.White,
        secondaryContainer = NeoPopColors.BrandSoftPink,
        onSecondaryContainer = NeoPopColors.Ink,
        tertiary = NeoPopColors.OnPop,
        onTertiary = NeoPopColors.White,
        error = loss,
        onError = onLoss,
        errorContainer = lossContainer,
        onErrorContainer = onLossContainer,
        background = background,
        onBackground = textPrimary,
        surface = background,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = card,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceElevated,
        surfaceContainerHighest = surfaceElevated,
        outline = cardBorder,
        outlineVariant = border,
        inverseSurface = snackbar,
        inverseOnSurface = onSnackbar,
        inversePrimary = NeoPopColors.BrandViolet,
        scrim = NeoPopColors.Ink,
    )
}

@Composable
private fun rememberReduceMotion(): Boolean {
    if (LocalInspectionMode.current) return false
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/** Renders a preview in both the light and the dark theme. */
@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFF6F1EA)
@Preview(
    name = "Dark",
    showBackground = true,
    backgroundColor = 0xFF0D0B14,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class ThemePreviews

/** Same as [ThemePreviews], at phone-screen size for full screens. */
@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFF6F1EA, widthDp = 390, heightDp = 860)
@Preview(
    name = "Dark",
    showBackground = true,
    backgroundColor = 0xFF0D0B14,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 390,
    heightDp = 860,
)
annotation class ScreenPreviews
