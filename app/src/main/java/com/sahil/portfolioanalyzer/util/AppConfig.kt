package com.sahil.portfolioanalyzer.util

/**
 * Build-time switches, injected rather than read from BuildConfig directly so ViewModels stay
 * testable.
 *
 * @property sampleDataEnabled shows the debug-only "Load sample portfolio" action.
 */
data class AppConfig(
    val sampleDataEnabled: Boolean,
)
