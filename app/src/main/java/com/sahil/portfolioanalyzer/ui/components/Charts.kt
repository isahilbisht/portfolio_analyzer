package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import com.sahil.portfolioanalyzer.ui.theme.accentGradientHorizontal
import com.sahil.portfolioanalyzer.ui.theme.chartColor
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.hypot

/** One donut segment. [value] is any non-negative weight; percentages are derived. */
@Immutable
data class ChartSlice(
    val label: String,
    val value: Float,
    val color: Color,
)

/**
 * Allocation donut drawn on a Canvas: 16dp stroke, butt caps, 2° gaps, an animated sweep.
 * Tap a segment to show its share in the centre (the largest is shown first).
 */
@Composable
fun DonutChart(
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
    thickness: Dp = 16.dp,
    gapDegrees: Float = 2f,
) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat()
    val reduceMotion = AppTheme.reduceMotion
    val sweep = remember(slices) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(slices) {
        sweep.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }
    val largest = slices.indices.maxByOrNull { slices[it].value } ?: -1
    var selected by rememberSaveable(slices.size) { mutableIntStateOf(largest) }
    val trackColor = AppTheme.colors.border
    val description = remember(slices) {
        slices.joinToString(prefix = "Allocation: ") {
            "${it.label} ${percentText(it.value, total)}"
        }
    }

    Box(
        modifier = modifier.semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(slices) {
                    detectTapGestures { tap ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outer = minOf(size.width, size.height) / 2f
                        val distance = hypot(tap.x - center.x, tap.y - center.y)
                        if (total <= 0f || distance > outer || distance < outer - thickness.toPx() * 2f) {
                            return@detectTapGestures
                        }
                        // Angle measured clockwise from 12 o'clock, matching the drawing.
                        var angle = Math.toDegrees(atan2((tap.y - center.y).toDouble(), (tap.x - center.x).toDouble())).toFloat() + 90f
                        if (angle < 0f) angle += 360f
                        var start = 0f
                        slices.forEachIndexed { index, slice ->
                            val extent = 360f * slice.value / total
                            if (angle >= start && angle < start + extent) {
                                selected = index
                                return@detectTapGestures
                            }
                            start += extent
                        }
                    }
                },
        ) {
            val stroke = thickness.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            if (total <= 0f) {
                drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                return@Canvas
            }
            val visible = slices.count { it.value > 0f }
            val gap = if (visible > 1) gapDegrees else 0f
            var start = -90f
            slices.forEach { slice ->
                val extent = 360f * (slice.value / total)
                val drawn = (extent - gap).coerceAtLeast(0f) * sweep.value
                if (drawn > 0f) {
                    drawArc(
                        color = slice.color,
                        startAngle = start + gap / 2f,
                        sweepAngle = drawn,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt),
                    )
                }
                start += extent
            }
        }
        slices.getOrNull(selected)?.let { slice ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = percentText(slice.value, total, decimals = 0),
                    style = AppTheme.typography.number,
                    color = AppTheme.colors.textPrimary,
                )
                Text(
                    text = slice.label.uppercase(),
                    style = AppTheme.typography.label,
                    color = AppTheme.colors.textTertiary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun percentText(value: Float, total: Float, decimals: Int = 1): String {
    val percent = if (total > 0f) value / total * 100f else 0f
    return String.format(Locale.US, "%.${decimals}f%%", percent)
}

/** Donut colours for a list of slices, in palette order. */
fun chartSlices(labels: List<String>, values: List<Float>): List<ChartSlice> =
    labels.zip(values).mapIndexed { index, (label, value) -> ChartSlice(label, value, chartColor(index)) }

/** Short verdict for a diversification score. */
fun diversificationLabel(score: Int): String = when {
    score >= 80 -> "Well diversified"
    score >= 60 -> "Moderately diversified"
    score >= 40 -> "Somewhat concentrated"
    else -> "Highly concentrated"
}

/**
 * Score bar: a track in the border colour and a violet → pink fill that animates in.
 * [score] is 0..100.
 */
@Composable
fun ScoreBar(
    score: Int,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
) {
    val target = score.coerceIn(0, 100) / 100f
    val reduceMotion = AppTheme.reduceMotion
    val fill = remember { Animatable(if (reduceMotion) target else 0f) }
    LaunchedEffect(target) {
        fill.animateTo(target, tween(durationMillis = 900, delayMillis = 150, easing = FastOutSlowInEasing))
    }
    val track = AppTheme.colors.border
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(track)
            .drawBehind {
                drawRect(brush = accentGradientHorizontal, size = Size(size.width * fill.value, size.height))
            }
            .semantics { contentDescription = "Diversification score $score out of 100" },
    )
}

/**
 * Sparkline: a pink line with a fading area fill beneath it. [values] are plotted left to
 * right, scaled to fit.
 */
@Composable
fun Sparkline(
    values: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = NeoPopColors.BrandPink,
    strokeWidth: Dp = 2.5.dp,
) {
    Canvas(modifier) {
        if (values.isEmpty()) return@Canvas
        val points = if (values.size == 1) listOf(values[0], values[0]) else values
        val min = points.min()
        val max = points.max()
        val range = (max - min).takeIf { it > 0f } ?: 1f
        val stroke = strokeWidth.toPx()
        val usableHeight = size.height - stroke * 2
        val stepX = size.width / (points.size - 1)
        fun y(value: Float) = stroke + usableHeight * (1f - (value - min) / range)

        val line = Path().apply {
            points.forEachIndexed { index, value ->
                val x = index * stepX
                if (index == 0) moveTo(x, y(value)) else lineTo(x, y(value))
            }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = area,
            brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.32f), color.copy(alpha = 0f))),
        )
        drawPath(
            path = line,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter),
        )
    }
}

@ThemePreviews
@Composable
private fun ChartsPreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                DonutChart(
                    slices = chartSlices(
                        listOf("Equity", "Mutual fund", "Gold", "ETF", "Crypto", "Cash"),
                        listOf(38f, 24f, 12f, 14f, 6f, 6f),
                    ),
                    modifier = Modifier.size(120.dp),
                )
                ScoreBar(78)
                Sparkline(listOf(-4f, -1f, 2f, 5f, 9f, 11f, 18f, 24f), Modifier.fillMaxWidth().height(56.dp))
            }
        }
    }
}
