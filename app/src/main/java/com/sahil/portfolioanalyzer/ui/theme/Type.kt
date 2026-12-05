package com.sahil.portfolioanalyzer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sahil.portfolioanalyzer.R

/** Instrument Serif (OFL): display numbers and screen titles. */
val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular, FontWeight.Normal))

/**
 * Manrope (OFL) ships as one variable font. Each weight below picks its instance through the
 * `wght` axis, which works on every supported API level (minSdk 26).
 */
@OptIn(ExperimentalTextApi::class)
val Manrope = FontFamily(
    manropeWeight(FontWeight.Normal),
    manropeWeight(FontWeight.Medium),
    manropeWeight(FontWeight.SemiBold),
    manropeWeight(FontWeight.Bold),
)

@OptIn(ExperimentalTextApi::class)
private fun manropeWeight(weight: FontWeight) = Font(
    resId = R.font.manrope_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Tabular figures keep columns of money aligned. */
private const val TABULAR = "tnum"

/** The NeoPOP type scale. Read it with `AppTheme.typography`. */
@Immutable
data class AppTypography(
    /** Portfolio total: serif 44sp. */
    val display: TextStyle,
    /** Screen titles: serif 34sp. */
    val headline: TextStyle,
    /** Card numbers: serif 30sp. */
    val number: TextStyle,
    /** Row values: serif 18sp. */
    val numberSmall: TextStyle,
    /** List titles and button-like text: Manrope SemiBold 16sp. */
    val title: TextStyle,
    val bodyLarge: TextStyle,
    /** Body copy: Manrope 14sp with tabular figures. */
    val body: TextStyle,
    /** Button labels: Manrope SemiBold 13sp, 0.06em tracking. */
    val labelLarge: TextStyle,
    /** Uppercase section labels: Manrope Medium 11sp, 0.12em tracking. */
    val label: TextStyle,
)

val PortfolioTypography = AppTypography(
    display = TextStyle(
        fontFamily = InstrumentSerif,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = TABULAR,
    ),
    headline = TextStyle(
        fontFamily = InstrumentSerif,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.25).sp,
    ),
    number = TextStyle(
        fontFamily = InstrumentSerif,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontFeatureSettings = TABULAR,
    ),
    numberSmall = TextStyle(
        fontFamily = InstrumentSerif,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = TABULAR,
    ),
    title = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Manrope,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    body = TextStyle(
        fontFamily = Manrope,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = TABULAR,
    ),
    labelLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.06.em,
    ),
    label = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.12.em,
    ),
)

/** Material typography mapped onto the NeoPOP scale, for any Material component we still use. */
fun AppTypography.toMaterialTypography(): Typography =
    Typography(
        displayLarge = display,
        displayMedium = display.copy(fontSize = 38.sp, lineHeight = 44.sp),
        displaySmall = headline,
        headlineLarge = headline,
        headlineMedium = number,
        headlineSmall = number.copy(fontSize = 24.sp, lineHeight = 30.sp),
        titleLarge = title.copy(fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = title,
        titleSmall = title.copy(fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = bodyLarge,
        bodyMedium = body,
        bodySmall = body.copy(fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = labelLarge,
        labelMedium = label.copy(fontSize = 12.sp),
        labelSmall = label,
    )
