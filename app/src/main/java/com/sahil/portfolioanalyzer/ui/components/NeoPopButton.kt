package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopButtonColors
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import kotlin.math.roundToInt

enum class NeoPopVariant { Primary, Secondary }

/**
 * NeoPOP 3D button. Anatomy: a flat face plus a right edge and a bottom edge drawn as
 * parallelograms [depth] deep. On press the face springs [depth] down-right into the edges,
 * which shrink to nothing, with a haptic tick. Labels are uppercase.
 *
 * @param shimmer a diagonal white sweep every 3s; use it on the screen's main call to action.
 */
@Composable
fun NeoPopButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NeoPopVariant = NeoPopVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    shimmer: Boolean = false,
    trailingArrow: Boolean = false,
    leadingIcon: ImageVector? = null,
    fillWidth: Boolean = true,
) {
    NeoPopButton(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        enabled = enabled,
        loading = loading,
        shimmer = shimmer,
        leadingIcon = leadingIcon,
        fillWidth = fillWidth,
    ) { color ->
        Text(
            text = text.uppercase() + if (trailingArrow) " →" else "",
            style = AppTheme.typography.labelLarge,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Slot version of [NeoPopButton], for labels that animate (for example a changing count). */
@Composable
fun NeoPopButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NeoPopVariant = NeoPopVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    shimmer: Boolean = false,
    leadingIcon: ImageVector? = null,
    fillWidth: Boolean = true,
    label: @Composable RowScope.(contentColor: Color) -> Unit,
) {
    val colors = when (variant) {
        NeoPopVariant.Primary -> AppTheme.colors.primaryButton
        NeoPopVariant.Secondary -> AppTheme.colors.secondaryButton
    }
    val active = enabled && !loading
    val contentColor = if (enabled) colors.content else colors.content.copy(alpha = 0.55f)
    NeoPopSurface(
        onClick = onClick,
        colors = colors,
        modifier = if (fillWidth) modifier.fillMaxWidth() else modifier,
        enabled = active,
        dimmed = !enabled,
        shimmer = shimmer,
        faceModifier = (if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .height(BUTTON_HEIGHT),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = contentColor,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                }
                leadingIcon != null -> {
                    Icon(leadingIcon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
            }
            label(contentColor)
        }
    }
}

/** Square NeoPOP icon button, for example the pink "+" FAB. */
@Composable
fun NeoPopIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NeoPopVariant = NeoPopVariant.Primary,
    size: Dp = 56.dp,
    iconRotation: Float = 0f,
) {
    val colors = when (variant) {
        NeoPopVariant.Primary -> AppTheme.colors.primaryButton
        NeoPopVariant.Secondary -> AppTheme.colors.secondaryButton
    }
    NeoPopSurface(
        onClick = onClick,
        colors = colors,
        modifier = modifier,
        faceModifier = Modifier.size(size),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.content,
            modifier = Modifier
                .size(24.dp)
                .rotate(iconRotation),
        )
    }
}

/**
 * 48dp square outlined icon button for top bars. With [bevel] it gets 3dp violet NeoPOP edges
 * and the press motion (the theme toggle); without, it is flat (close buttons).
 */
@Composable
fun NeoIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bevel: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = AppTheme.colors
    NeoPopSurface(
        onClick = onClick,
        onLongClick = onLongClick,
        onLongClickLabel = onLongClickLabel,
        colors = NeoPopButtonColors(
            face = if (colors.isDark) colors.surfaceElevated else colors.card,
            content = colors.textPrimary,
            edgeRight = NeoPopColors.VioletEdgeRight,
            edgeBottom = NeoPopColors.VioletEdgeBottom,
            border = colors.cardBorder,
        ),
        modifier = modifier,
        depth = if (bevel) 3.dp else 0.dp,
        faceModifier = Modifier.size(48.dp),
        content = content,
    )
}

/**
 * The drawing and press behaviour shared by every NeoPOP control. The layout reserves
 * [depth] on the right and bottom for the bevel; [faceModifier] sizes the face.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NeoPopSurface(
    onClick: () -> Unit,
    colors: NeoPopButtonColors,
    modifier: Modifier = Modifier,
    faceModifier: Modifier = Modifier,
    enabled: Boolean = true,
    dimmed: Boolean = !enabled,
    shimmer: Boolean = false,
    depth: Dp = 5.dp,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    role: Role = Role.Button,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberHaptics()
    LaunchedEffect(pressed) {
        if (pressed && enabled) haptics.tick()
    }
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "neoPopPress",
    )
    val sweep = rememberShimmerSweep(shimmer && enabled && !AppTheme.reduceMotion)
    val alpha = if (dimmed) 0.45f else 1f

    Box(
        modifier = modifier
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = role,
                onLongClick = onLongClick,
                onLongClickLabel = onLongClickLabel,
                onClick = onClick,
            )
            .drawBehind {
                val d = depth.toPx()
                val s = d * press
                val faceW = size.width - d
                val faceH = size.height - d
                if (d - s > 0.5f) {
                    val right = Path().apply {
                        moveTo(s + faceW, s)
                        lineTo(d + faceW, d)
                        lineTo(d + faceW, d + faceH)
                        lineTo(s + faceW, s + faceH)
                        close()
                    }
                    val bottom = Path().apply {
                        moveTo(s, s + faceH)
                        lineTo(s + faceW, s + faceH)
                        lineTo(d + faceW, d + faceH)
                        lineTo(d, d + faceH)
                        close()
                    }
                    drawPath(right, colors.edgeRight, alpha = alpha)
                    drawPath(bottom, colors.edgeBottom, alpha = alpha)
                }
                drawRect(colors.face, topLeft = Offset(s, s), size = Size(faceW, faceH), alpha = alpha)
                colors.border?.let { border ->
                    val stroke = 1.5.dp.toPx()
                    drawRect(
                        color = border,
                        topLeft = Offset(s + stroke / 2, s + stroke / 2),
                        size = Size(faceW - stroke, faceH - stroke),
                        style = Stroke(stroke),
                        alpha = alpha,
                    )
                }
                if (sweep != null) {
                    clipRect(left = s, top = s, right = s + faceW, bottom = s + faceH) {
                        val band = faceW * 0.45f
                        val x = s + faceW * sweep.value
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.25f), Color.Transparent),
                                start = Offset(x, s),
                                end = Offset(x + band, s + faceH),
                            ),
                            topLeft = Offset(s, s),
                            size = Size(faceW, faceH),
                        )
                    }
                }
            }
            .padding(end = depth, bottom = depth),
    ) {
        Box(
            modifier = faceModifier.offset {
                val shift = (depth.toPx() * press).roundToInt()
                IntOffset(shift, shift)
            },
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** Progress of the shimmer band: sweeps across in 1.35s, then rests until the 3s loop ends. */
@Composable
private fun rememberShimmerSweep(active: Boolean): State<Float>? {
    if (!active) return null
    val transition = rememberInfiniteTransition(label = "shimmer")
    return transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3_000
                -0.6f at 0 using LinearEasing
                1.6f at 1_350 using LinearEasing
            },
        ),
        label = "shimmerSweep",
    )
}

private val BUTTON_HEIGHT = 52.dp

@ThemePreviews
@Composable
private fun NeoPopButtonPreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                NeoPopButton("Generate AI insights", onClick = {}, shimmer = true, trailingArrow = true)
                NeoPopButton("Import screenshot", onClick = {}, variant = NeoPopVariant.Secondary)
                NeoPopButton("Saving", onClick = {}, loading = true, leadingIcon = Icons.Outlined.AutoAwesome)
                NeoPopButton("Disabled", onClick = {}, enabled = false)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    NeoPopIconButton(Icons.Filled.Add, "Add", onClick = {})
                    NeoIconButton(onClick = {}, bevel = true) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = AppTheme.colors.textPrimary)
                    }
                }
            }
        }
    }
}
