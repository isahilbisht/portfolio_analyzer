package com.sahil.portfolioanalyzer.data.remote

/** Values read from BuildConfig at build time (see app/build.gradle.kts). */
data class GeminiConfig(
    val apiKey: String,
    val model: String,
) {
    val isConfigured: Boolean get() = apiKey.isNotBlank()
}
