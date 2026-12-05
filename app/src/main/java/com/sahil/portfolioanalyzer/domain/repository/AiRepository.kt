package com.sahil.portfolioanalyzer.domain.repository

import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.util.AppResult
import kotlinx.coroutines.flow.Flow

interface AiRepository {
    /** False when no API key was configured at build time. */
    val isConfigured: Boolean

    /**
     * Reads holdings from a screenshot.
     *
     * @param imageUri a content URI string from the photo picker.
     */
    suspend fun extractHoldings(imageUri: String): AppResult<List<ExtractedHolding>>

    /** Generates insights for an anonymised summary and caches the result. */
    suspend fun generateInsights(summary: PortfolioSummary): AppResult<AiInsight>

    fun observeLatestInsight(): Flow<AiInsight?>
}
