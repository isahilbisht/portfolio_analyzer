package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.NeoShapes
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews

/** Skeleton block in the elevated surface colour with a violet-tinted shimmer. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val base = AppTheme.colors.surfaceElevated
    val tint = NeoPopColors.BrandViolet.copy(alpha = if (AppTheme.colors.isDark) 0.22f else 0.14f)
    val animate = !AppTheme.reduceMotion
    val progress = if (animate) {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = -1f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 1_400, easing = LinearEasing)),
            label = "skeletonSweep",
        )
    } else {
        null
    }
    Box(
        modifier = modifier
            .background(base, NeoShapes.card)
            .drawWithContent {
                drawContent()
                if (progress != null) {
                    val x = size.width * progress.value
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, tint, Color.Transparent),
                            start = Offset(x - size.width * 0.5f, 0f),
                            end = Offset(x, size.height),
                        ),
                    )
                }
            },
    )
}

/** Full-screen skeleton shaped like a dashboard: hero, bento pair, a tall card and rows. */
@Composable
fun LoadingState(modifier: Modifier = Modifier, message: String? = null) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = AppTheme.spacing.screen, vertical = AppTheme.spacing.lg)
            .testTag("loading"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (message != null) {
            Text(message, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        }
        ShimmerBox(Modifier.fillMaxWidth().height(150.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerBox(Modifier.weight(1f).height(96.dp))
            ShimmerBox(Modifier.weight(1f).height(96.dp))
        }
        ShimmerBox(Modifier.fillMaxWidth().height(160.dp))
        repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(64.dp)) }
    }
}

/**
 * Empty state: a bold illustration of stacked offset squares (violet, pink, lime), a serif
 * title, a subtitle and NeoPOP buttons from [actions].
 */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    illustration: @Composable () -> Unit = { StackedSquares() },
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppTheme.spacing.screen, vertical = AppTheme.spacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        illustration()
        Spacer(Modifier.height(28.dp))
        Text(
            text = title,
            style = AppTheme.typography.headline,
            color = AppTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = AppTheme.typography.body,
            color = AppTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = actions,
        )
    }
}

/** Three overlapping squares, NeoPOP style. Decorative, so hidden from screen readers. */
@Composable
fun StackedSquares(modifier: Modifier = Modifier, showLime: Boolean = true) {
    val outline = if (AppTheme.colors.isDark) Color.Transparent else NeoPopColors.Ink
    Canvas(
        modifier = modifier
            .size(120.dp)
            .clearAndSetSemantics {},
    ) {
        val square = size.width * 0.58f
        val step = (size.width - square) / 2f
        val layers = listOfNotNull(
            if (showLime) NeoPopColors.Pop else NeoPopColors.ChartLavender,
            NeoPopColors.BrandPink,
            NeoPopColors.HeroViolet,
        )
        layers.forEachIndexed { index, color ->
            val offset = step * (layers.size - 1 - index)
            drawRect(color, topLeft = Offset(offset, offset), size = Size(square, square))
            if (outline != Color.Transparent) {
                drawRect(outline, topLeft = Offset(offset, offset), size = Size(square, square), style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = "Something went wrong",
        message = message,
        modifier = modifier,
        illustration = { StackedSquares(showLime = false) },
    ) {
        if (onRetry != null) {
            NeoPopButton("Retry", onClick = onRetry, variant = NeoPopVariant.Secondary)
        }
    }
}

/** Inline notice that does not replace the screen, for example a missing API key. */
@Composable
fun MessageBanner(
    message: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val colors = AppTheme.colors
    val accent = if (isError) colors.loss else colors.warning
    BentoCard(modifier = modifier.fillMaxWidth(), stripe = accent) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(message, style = AppTheme.typography.body, color = colors.textPrimary)
        }
    }
}

@ThemePreviews
@Composable
private fun EmptyStatePreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            EmptyState(title = "No holdings yet", message = "Add a holding or import a screenshot.") {
                NeoPopButton("Add holding", onClick = {})
                NeoPopButton("Import screenshot", onClick = {}, variant = NeoPopVariant.Secondary)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ErrorStatePreview() {
    PortfolioAnalyzerTheme {
        AppBackground { ErrorState(message = "No internet connection.", onRetry = {}) }
    }
}

@ThemePreviews
@Composable
private fun LoadingStatePreview() {
    PortfolioAnalyzerTheme {
        AppBackground { LoadingState() }
    }
}

@ThemePreviews
@Composable
private fun MessageBannerPreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MessageBanner("Add GEMINI_API_KEY to local.properties to use AI features.", isError = true)
                MessageBanner("Only anonymised percentages are sent to Gemini.")
            }
        }
    }
}
