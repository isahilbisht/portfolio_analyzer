package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.NeoShapes
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import com.sahil.portfolioanalyzer.ui.theme.heroGradient
import com.sahil.portfolioanalyzer.util.CurrencyFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Hard NeoPOP shadow: the shape repeated [offset] down-right in a flat colour, no blur. */
fun Modifier.hardShadow(
    color: Color,
    offset: Dp = 6.dp,
    shape: Shape = NeoShapes.card,
): Modifier = this
    .padding(end = offset, bottom = offset)
    .drawBehind {
        val px = offset.toPx()
        val outline = shape.createOutline(size, layoutDirection, this)
        translate(px, px) { drawOutline(outline, color) }
    }

/** Violet → magenta → pink block with a hard 6dp offset shadow. Content is white. */
@Composable
fun HeroCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .hardShadow(NeoPopColors.HeroShadow)
            .background(heroGradient, NeoShapes.card)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * A rupee amount that counts from the previous value to the new one. Paise are smaller and
 * dimmer. Screen readers get the final amount, not every intermediate frame.
 */
@Composable
fun AnimatedAmount(
    amount: Double,
    style: TextStyle,
    color: Color,
    fractionColor: Color,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = AppTheme.reduceMotion
    val from = remember { mutableDoubleStateOf(if (reduceMotion) amount else 0.0) }
    val to = remember { mutableDoubleStateOf(if (reduceMotion) amount else 0.0) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(amount) {
        if (reduceMotion) {
            from.doubleValue = amount
            to.doubleValue = amount
            return@LaunchedEffect
        }
        // Start from whatever is on screen, so an update mid-count continues smoothly.
        from.doubleValue += (to.doubleValue - from.doubleValue) * progress.value
        to.doubleValue = amount
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }
    val shown = from.doubleValue + (to.doubleValue - from.doubleValue) * progress.value

    val formatted = CurrencyFormatter.format(shown)
    val dot = formatted.lastIndexOf('.')
    val text = buildAnnotatedString {
        if (dot < 0) {
            append(formatted)
        } else {
            append(formatted.substring(0, dot))
            withStyle(SpanStyle(fontSize = style.fontSize * 0.62f, color = fractionColor)) {
                append(formatted.substring(dot))
            }
        }
    }
    val finalText = CurrencyFormatter.format(amount)
    Text(
        text = text,
        style = style,
        color = color,
        maxLines = 1,
        modifier = modifier.clearAndSetSemantics { contentDescription = finalText },
    )
}

/**
 * Sharp ▲/▼ percentage badge. On the hero card it is the lime "pop" accent; elsewhere it uses
 * the gain or loss colour on its container.
 */
@Composable
fun ChangeBadge(
    percent: Double,
    modifier: Modifier = Modifier,
    onHero: Boolean = false,
) {
    val colors = AppTheme.colors
    val (background, foreground) = when {
        onHero -> NeoPopColors.Pop to NeoPopColors.OnPop
        percent > 0.0 -> colors.gainContainer to colors.onGainContainer
        percent < 0.0 -> colors.lossContainer to colors.onLossContainer
        else -> colors.surfaceElevated to colors.textSecondary
    }
    val arrow = when {
        percent > 0.0 -> "▲ "
        percent < 0.0 -> "▼ "
        else -> ""
    }
    val value = String.format(Locale.US, "%.2f%%", abs(percent))
    val spoken = when {
        percent > 0.0 -> "up $value"
        percent < 0.0 -> "down $value"
        else -> "unchanged"
    }
    Text(
        text = arrow + value,
        style = AppTheme.typography.label,
        color = foreground,
        maxLines = 1,
        modifier = modifier
            .background(background, NeoShapes.chip)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clearAndSetSemantics { contentDescription = spoken },
    )
}

/** Uppercase section label in the NeoPOP label style. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.textSecondary,
) {
    Text(
        text = text.uppercase(),
        style = AppTheme.typography.label,
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

/**
 * Bento card: card fill, card border, sharp corners, an optional uppercase [label] and an
 * optional coloured [stripe] on the left edge. Clickable cards move 2dp down-right on press.
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    label: String? = null,
    labelColor: Color = AppTheme.colors.textSecondary,
    stripe: Color? = null,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "bentoPress",
    )
    Column(
        modifier = modifier
            .offset {
                val shift = (2.dp.toPx() * press).roundToInt()
                IntOffset(shift, shift)
            }
            .background(colors.card, NeoShapes.card)
            .border(colors.cardBorderWidth, colors.cardBorder, NeoShapes.card)
            .drawWithContent {
                drawContent()
                if (stripe != null) drawRect(stripe, topLeft = Offset.Zero, size = Size(4.dp.toPx(), size.height))
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = onClickLabel,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(
                start = contentPadding + if (stripe != null) 4.dp else 0.dp,
                top = contentPadding,
                end = contentPadding,
                bottom = contentPadding,
            ),
    ) {
        if (label != null) {
            SectionLabel(label, color = labelColor)
            Spacer(Modifier.height(8.dp))
        }
        content()
    }
}

/** A small row of label + value used inside cards. */
@Composable
fun LabelValueRow(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = AppTheme.typography.body, color = valueColor)
    }
}

/** "+₹2.28 L" style signed compact amount for P&L lines. */
fun signedCompact(amount: Double): String {
    val sign = when {
        amount > 0.0 -> "+"
        amount < 0.0 -> "-"
        else -> ""
    }
    return sign + CurrencyFormatter.formatCompact(abs(amount))
}

@ThemePreviews
@Composable
private fun CardsPreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                HeroCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel("Total value", color = Color.White, modifier = Modifier.weight(1f))
                        ChangeBadge(2.34, onHero = true)
                    }
                    Spacer(Modifier.height(8.dp))
                    AnimatedAmount(
                        amount = 1_248_350.75,
                        style = AppTheme.typography.display,
                        color = Color.White,
                        fractionColor = Color.White.copy(alpha = 0.85f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoCard(Modifier.weight(1f), label = "Invested") {
                        Text("₹10.20 L", style = AppTheme.typography.number, color = AppTheme.colors.textPrimary)
                    }
                    BentoCard(Modifier.weight(1f), label = "Returns", stripe = AppTheme.colors.gain, onClick = {}) {
                        Text("+₹2.28 L", style = AppTheme.typography.number, color = AppTheme.colors.gain)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChangeBadge(6.4)
                    ChangeBadge(-2.1)
                    ChangeBadge(0.0)
                }
            }
        }
    }
}

