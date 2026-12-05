package com.sahil.portfolioanalyzer

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahil.portfolioanalyzer.domain.model.ThemeMode
import com.sahil.portfolioanalyzer.ui.PortfolioApp
import com.sahil.portfolioanalyzer.ui.ThemeEvent
import com.sahil.portfolioanalyzer.ui.ThemeUiState
import com.sahil.portfolioanalyzer.ui.ThemeViewModel
import com.sahil.portfolioanalyzer.ui.components.ThemeRevealBox
import com.sahil.portfolioanalyzer.ui.components.rememberHaptics
import com.sahil.portfolioanalyzer.ui.theme.LocalThemeController
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemeController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Keep the splash up until the theme preference is read, so there is no wrong-theme flash.
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { themeViewModel.uiState.value is ThemeUiState.Loading }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val themeState by themeViewModel.uiState.collectAsStateWithLifecycle()
            val mode = (themeState as? ThemeUiState.Ready)?.mode ?: ThemeMode.DEFAULT
            val darkTheme = mode.isDark(systemIsDark = isSystemInDarkTheme())

            // System bar icons follow the resolved app theme, not the device setting.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
                onDispose {}
            }

            PortfolioAnalyzerTheme(darkTheme = darkTheme) {
                ThemeRevealBox { reveal ->
                    val haptics = rememberHaptics()
                    val controller = remember(mode, darkTheme, reveal) {
                        ThemeController(
                            mode = mode,
                            isDark = darkTheme,
                            onToggle = { origin ->
                                haptics.confirm()
                                val next = if (darkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                                reveal(origin) { themeViewModel.onEvent(ThemeEvent.SetMode(next)) }
                            },
                            onModeSelected = { picked, origin ->
                                if (picked != mode) {
                                    haptics.confirm()
                                    reveal(origin) { themeViewModel.onEvent(ThemeEvent.SetMode(picked)) }
                                }
                            },
                        )
                    }
                    CompositionLocalProvider(LocalThemeController provides controller) {
                        PortfolioApp()
                    }
                }
            }
        }
    }

    private companion object {
        // Scrims match the AndroidX defaults for 3-button navigation.
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
