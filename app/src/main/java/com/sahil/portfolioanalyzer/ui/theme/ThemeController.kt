package com.sahil.portfolioanalyzer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import com.sahil.portfolioanalyzer.domain.model.ThemeMode

/**
 * What the theme toggle needs from the app root, provided through [LocalThemeController] so
 * screens stay previewable without a ViewModel.
 */
@Immutable
data class ThemeController(
    val mode: ThemeMode,
    val isDark: Boolean,
    /** Flips between light and dark; [origin] (root coordinates) centres the reveal. */
    val onToggle: (origin: Offset) -> Unit,
    /** Picks System, Light or Dark from the long-press sheet. */
    val onModeSelected: (mode: ThemeMode, origin: Offset) -> Unit,
)

val LocalThemeController = staticCompositionLocalOf {
    ThemeController(
        mode = ThemeMode.DEFAULT,
        isDark = true,
        onToggle = {},
        onModeSelected = { _, _ -> },
    )
}
