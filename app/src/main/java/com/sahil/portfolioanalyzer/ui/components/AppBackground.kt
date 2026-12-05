package com.sahil.portfolioanalyzer.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Every screen sits on this: the theme background plus three large, soft radial glows
 * (violet top-left, pink right-middle, violet bottom-left) that drift ±24dp on a 20s loop.
 * On Android 13+ a 4% film grain is added with an AGSL shader.
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val phase = rememberGlowPhase(animate = !AppTheme.reduceMotion)
    val grain = rememberGrainBrush()
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(colors.background)
                drawGlows(phase.value, colors.glowA, colors.glowB, colors.glowC)
                if (grain != null) drawRect(grain)
            },
        content = content,
    )
}

@Composable
private fun rememberGlowPhase(animate: Boolean): State<Float> {
    if (!animate) return remember { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "glowDrift")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 20_000, easing = LinearEasing)),
        label = "glowPhase",
    )
}

private fun DrawScope.drawGlows(phase: Float, glowA: Color, glowB: Color, glowC: Color) {
    val drift = 24.dp.toPx()
    val dx = sin(phase) * drift
    val dy = cos(phase) * drift
    val radius = size.width * 0.7f
    glow(glowA, Offset(size.width * 0.05f + dx, size.height * 0.04f + dy), radius)
    glow(glowB, Offset(size.width * 0.98f - dy, size.height * 0.42f + dx), radius * 0.95f)
    glow(glowC, Offset(size.width * 0.02f + dy, size.height * 0.88f - dx), radius * 0.9f)
}

private fun DrawScope.glow(color: Color, center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = color.alpha * 0.4f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

@Composable
private fun rememberGrainBrush(): Brush? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || LocalInspectionMode.current) return null
    return remember { FilmGrain.brush() }
}

/** Static per-pixel noise at 4% opacity, drawn in one GPU pass. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object FilmGrain {
    private const val AGSL = """
        half4 main(float2 coord) {
            float n = fract(sin(dot(coord, float2(12.9898, 78.233))) * 43758.5453);
            half a = 0.04;
            return half4(half(n) * a, half(n) * a, half(n) * a, a);
        }
    """

    fun brush(): Brush = ShaderBrush(RuntimeShader(AGSL))
}

@ThemePreviews
@Composable
private fun AppBackgroundPreview() {
    PortfolioAnalyzerTheme {
        AppBackground(Modifier.size(360.dp, 640.dp)) {
            Text("AppBackground", color = AppTheme.colors.textPrimary, modifier = Modifier.align(Alignment.Center))
        }
    }
}
