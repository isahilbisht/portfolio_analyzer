package com.sahil.portfolioanalyzer.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.domain.model.ThemeMode
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.LocalReduceMotion
import com.sahil.portfolioanalyzer.ui.theme.LocalThemeController
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max

/**
 * Square outlined theme toggle. Tap flips light/dark (the sun/moon icon rotates and
 * crossfades); long-press opens a sheet with System / Light / Dark.
 */
@Composable
fun ThemeToggleButton(modifier: Modifier = Modifier) {
    val controller = LocalThemeController.current
    var center by remember { mutableStateOf(Offset.Zero) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (controller.isDark) 0f else 180f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "themeIconRotation",
    )
    NeoIconButton(
        onClick = { controller.onToggle(center) },
        onLongClick = { showSheet = true },
        onLongClickLabel = "Choose theme",
        bevel = true,
        modifier = modifier.onGloballyPositioned { center = it.boundsInRoot().center },
    ) {
        Crossfade(targetState = controller.isDark, label = "themeIcon") { dark ->
            Icon(
                imageVector = if (dark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                contentDescription = if (dark) "Switch to light theme" else "Switch to dark theme",
                tint = AppTheme.colors.textPrimary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotation),
            )
        }
    }
    if (showSheet) {
        ThemeModeSheet(
            mode = controller.mode,
            onSelect = { mode ->
                showSheet = false
                controller.onModeSelected(mode, center)
            },
            onDismiss = { showSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModeSheet(
    mode: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppTheme.colors.surface,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = AppTheme.spacing.screen)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionLabel("Appearance")
            Text("pick your look", style = AppTheme.typography.headline, color = AppTheme.colors.textPrimary)
            Spacer(Modifier.height(4.dp))
            NeoSegmentedControl(
                options = ThemeMode.entries.map { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                selectedIndex = mode.ordinal,
                onSelected = { onSelect(ThemeMode.entries[it]) },
            )
        }
    }
}

/**
 * Wraps the app and animates theme changes. Before the change it captures the current frame
 * into a graphics layer, then draws that old frame on top and clips a growing circle out of it
 * from the toggle, revealing the new theme underneath. Below Android 12 the old frame fades out
 * over 300ms instead. With animations off the theme simply switches.
 *
 * [content] receives `reveal(origin, change)`: call it with the change to animate.
 */
@Composable
fun ThemeRevealBox(
    modifier: Modifier = Modifier,
    content: @Composable (reveal: (origin: Offset, change: () -> Unit) -> Unit) -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    var snapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val progress = remember { Animatable(0f) }
    val circular = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val reveal: (Offset, () -> Unit) -> Unit = remember(layer, reduceMotion) {
        { from, change ->
            if (reduceMotion || snapshot != null) {
                change()
            } else {
                scope.launch {
                    val frame = runCatching { layer.toImageBitmap() }.getOrNull()
                    if (frame == null) {
                        change()
                        return@launch
                    }
                    origin = from
                    snapshot = frame
                    progress.snapTo(0f)
                    change()
                    try {
                        progress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = if (circular) 550 else 300, easing = FastOutSlowInEasing),
                        )
                    } finally {
                        snapshot = null
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
                val oldFrame = snapshot ?: return@drawWithContent
                if (circular) {
                    val maxRadius = hypot(
                        max(origin.x, size.width - origin.x),
                        max(origin.y, size.height - origin.y),
                    )
                    val hole = Path().apply { addOval(Rect(center = origin, radius = maxRadius * progress.value)) }
                    clipPath(hole, clipOp = ClipOp.Difference) { drawImage(oldFrame) }
                } else {
                    drawImage(oldFrame, alpha = 1f - progress.value)
                }
            },
    ) {
        content(reveal)
    }
}

@ThemePreviews
@Composable
private fun ThemeToggleButtonPreview() {
    PortfolioAnalyzerTheme {
        AppBackground(Modifier.size(120.dp)) {
            ThemeToggleButton(Modifier.padding(24.dp))
        }
    }
}
