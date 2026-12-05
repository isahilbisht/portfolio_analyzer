package com.sahil.portfolioanalyzer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * PortfolioAnalyzer NeoPOP palette. This file is the single source of colour for the app:
 * screens and components read colours through AppTheme.colors and never hard-code them.
 * Values come from the Stitch design system "PortfolioAnalyzer NeoPOP".
 */

/** Fixed brand colours, identical in light and dark themes. */
object NeoPopColors {
    val Pop = Color(0xFFD4FF3A)
    val OnPop = Color(0xFF1A2200)

    val BrandViolet = Color(0xFFA855F7)
    val BrandPink = Color(0xFFFF2E7E)
    val BrandSoftPink = Color(0xFFFF7AB0)

    val HeroViolet = Color(0xFF6D28D9)
    val HeroMagenta = Color(0xFFA21CAF)
    val HeroPink = Color(0xFFFF2E7E)
    val HeroShadow = Color(0xFF2A0E4F)

    /** Bevel edges of the pink (primary) NeoPOP button. */
    val PinkEdgeRight = Color(0xFFB3125A)
    val PinkEdgeBottom = Color(0xFF8A0D45)

    /** Bevel edges of the light (secondary) NeoPOP button and raised segments. */
    val VioletEdgeRight = Color(0xFF7C3AED)
    val VioletEdgeBottom = Color(0xFF6D28D9)

    val ChartLavender = Color(0xFFC4B5FD)
    val ChartSlate = Color(0xFF4A4366)

    val Ink = Color(0xFF14111C)
    val Paper = Color(0xFFF4F1FA)
    val White = Color(0xFFFFFFFF)
}

/** Diagonal violet → magenta → pink block used for hero cards. */
val heroGradient: Brush = Brush.linearGradient(
    colors = listOf(NeoPopColors.HeroViolet, NeoPopColors.HeroMagenta, NeoPopColors.HeroPink),
)

/** Horizontal violet → pink used for score fills, the active nav bar and active steps. */
val accentGradientHorizontal: Brush = Brush.horizontalGradient(
    colors = listOf(NeoPopColors.BrandViolet, NeoPopColors.BrandPink),
)

/** Colours of one NeoPOP 3D button: the face, its label and the two bevel edges. */
@Immutable
data class NeoPopButtonColors(
    val face: Color,
    val content: Color,
    val edgeRight: Color,
    val edgeBottom: Color,
    /** Outline drawn around the face (light theme secondary buttons), or null for none. */
    val border: Color? = null,
)

/** Theme-dependent colours. Read them with `AppTheme.colors`. */
@Immutable
data class PortfolioColors(
    val isDark: Boolean,
    val background: Color,
    /** Fill of cards and inputs. */
    val card: Color,
    /** Outline of cards and inputs. */
    val cardBorder: Color,
    val cardBorderWidth: Dp,
    /** Raised surfaces inside cards: skeletons, segmented-control thumbs, expanded rows. */
    val surfaceElevated: Color,
    /** Solid strip behind the bottom bar and sticky footers. */
    val surface: Color,
    /** Hairline dividers and empty score tracks. */
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    /** Links and the suggestions accent: deep violet on cream, lavender on violet-black. */
    val accent: Color,
    /** Pink used for focused labels and highlighted words. */
    val accentSoft: Color,
    val focus: Color,
    val gain: Color,
    val gainContainer: Color,
    val onGainContainer: Color,
    val loss: Color,
    val onLoss: Color,
    val lossContainer: Color,
    val onLossContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val glowA: Color,
    val glowB: Color,
    val glowC: Color,
    val primaryButton: NeoPopButtonColors,
    val secondaryButton: NeoPopButtonColors,
    /** Snackbars are inverted: white on dark, ink on light. */
    val snackbar: Color,
    val onSnackbar: Color,
)

val DarkPortfolioColors = PortfolioColors(
    isDark = true,
    background = Color(0xFF0D0B14),
    card = Color(0xFF1E1A2B).copy(alpha = 0.85f),
    cardBorder = Color(0xFF2A2440),
    cardBorderWidth = 1.dp,
    surfaceElevated = Color(0xFF2A2440),
    surface = Color(0xFF16131F),
    border = Color(0xFF2A2440),
    textPrimary = Color(0xFFF4F1FA),
    textSecondary = Color(0xFFB9B3CC),
    textTertiary = Color(0xFF8E87A6),
    accent = NeoPopColors.ChartLavender,
    accentSoft = NeoPopColors.BrandSoftPink,
    focus = NeoPopColors.BrandPink,
    gain = Color(0xFF3DDC97),
    gainContainer = Color(0xFF0B3B28),
    onGainContainer = Color(0xFF3DDC97),
    loss = Color(0xFFFF6A3D),
    onLoss = Color(0xFF14111C),
    lossContainer = Color(0xFF5A1806),
    onLossContainer = Color(0xFFFFDAD7),
    warning = Color(0xFFFFC53D),
    warningContainer = Color(0xFF3F2B00),
    onWarningContainer = Color(0xFFFFC53D),
    glowA = NeoPopColors.HeroViolet.copy(alpha = 0.45f),
    glowB = NeoPopColors.BrandPink.copy(alpha = 0.30f),
    glowC = NeoPopColors.HeroViolet.copy(alpha = 0.25f),
    primaryButton = NeoPopButtonColors(
        face = NeoPopColors.BrandPink,
        content = NeoPopColors.Ink,
        edgeRight = NeoPopColors.PinkEdgeRight,
        edgeBottom = NeoPopColors.PinkEdgeBottom,
    ),
    secondaryButton = NeoPopButtonColors(
        face = NeoPopColors.Paper,
        content = NeoPopColors.Ink,
        edgeRight = NeoPopColors.VioletEdgeRight,
        edgeBottom = NeoPopColors.VioletEdgeBottom,
    ),
    snackbar = NeoPopColors.Paper,
    onSnackbar = NeoPopColors.Ink,
)

val LightPortfolioColors = PortfolioColors(
    isDark = false,
    background = Color(0xFFF6F1EA),
    card = Color(0xFFFFFFFF),
    cardBorder = NeoPopColors.Ink,
    cardBorderWidth = 1.5.dp,
    surfaceElevated = Color(0xFFE7DFCD),
    surface = Color(0xFFFFFDF9),
    border = Color(0xFF9A93AB),
    textPrimary = NeoPopColors.Ink,
    textSecondary = Color(0xFF5E5870),
    textTertiary = Color(0xFF6B6580),
    accent = Color(0xFF6D28D9),
    accentSoft = Color(0xFFB3125A),
    focus = NeoPopColors.BrandPink,
    gain = Color(0xFF006C49),
    gainContainer = Color(0xFF6FFBBE),
    onGainContainer = Color(0xFF002113),
    loss = Color(0xFFB91A24),
    onLoss = Color(0xFFFFFFFF),
    lossContainer = Color(0xFFFFDAD7),
    onLossContainer = Color(0xFF930013),
    warning = Color(0xFF855300),
    warningContainer = Color(0xFFFFDDB8),
    onWarningContainer = Color(0xFF2A1700),
    glowA = NeoPopColors.BrandViolet.copy(alpha = 0.20f),
    glowB = NeoPopColors.BrandPink.copy(alpha = 0.14f),
    glowC = NeoPopColors.BrandViolet.copy(alpha = 0.12f),
    primaryButton = NeoPopButtonColors(
        face = NeoPopColors.Ink,
        content = NeoPopColors.White,
        edgeRight = NeoPopColors.BrandPink,
        edgeBottom = NeoPopColors.PinkEdgeRight,
    ),
    secondaryButton = NeoPopButtonColors(
        face = NeoPopColors.White,
        content = NeoPopColors.Ink,
        edgeRight = NeoPopColors.VioletEdgeRight,
        edgeBottom = NeoPopColors.VioletEdgeBottom,
        border = NeoPopColors.Ink,
    ),
    snackbar = NeoPopColors.Ink,
    onSnackbar = NeoPopColors.White,
)

/**
 * Categorical chart palette. Lime appears once (third), so a donut never shows more than one
 * lime segment. Each colour reads on both the cream and the violet-black background.
 */
val ChartPalette: List<Color> = listOf(
    NeoPopColors.BrandViolet,
    NeoPopColors.BrandPink,
    NeoPopColors.Pop,
    NeoPopColors.ChartLavender,
    NeoPopColors.BrandSoftPink,
    NeoPopColors.ChartSlate,
    NeoPopColors.HeroMagenta,
    NeoPopColors.VioletEdgeRight,
    NeoPopColors.PinkEdgeRight,
)

/** Colour for the chart segment or legend entry at [index]. */
fun chartColor(index: Int): Color = ChartPalette[index % ChartPalette.size]

/** Avatar palette: the chart colours without lime, which is reserved for "pop" accents. */
val AvatarPalette: List<Color> = ChartPalette.filter { it != NeoPopColors.Pop }

/** Gain, loss or neutral text colour for a P&L amount. */
fun PortfolioColors.pnl(value: Double): Color = when {
    value > 0.0 -> gain
    value < 0.0 -> loss
    else -> textSecondary
}
