package com.sahil.portfolioanalyzer.data.remote

import kotlinx.serialization.json.Json

/** JSON configuration shared by Retrofit and [GeminiResponseParser]. */
val GeminiJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    isLenient = true
    coerceInputValues = true
}
