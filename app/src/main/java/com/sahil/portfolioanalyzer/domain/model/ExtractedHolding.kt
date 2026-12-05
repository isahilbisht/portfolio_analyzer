package com.sahil.portfolioanalyzer.domain.model

/**
 * A holding read from a screenshot by the AI. Numbers are nullable because the model is told
 * to return null instead of guessing when a value is not visible; the user fills the gaps on
 * the review screen.
 */
data class ExtractedHolding(
    val name: String,
    val symbol: String?,
    val assetType: AssetType,
    val quantity: Double?,
    val avgBuyPrice: Double?,
    val currentPrice: Double?,
    val sector: String?,
)
