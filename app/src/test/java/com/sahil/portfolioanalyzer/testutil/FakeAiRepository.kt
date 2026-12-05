package com.sahil.portfolioanalyzer.testutil

import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAiRepository(
    override var isConfigured: Boolean = true,
) : AiRepository {

    var extractResult: AppResult<List<ExtractedHolding>> = AppResult.Success(emptyList())
    var insightResult: AppResult<AiInsight> = AppResult.Error(AppError.Unknown("not set"))

    /** When set, extraction suspends until the deferred completes, so tests can see "analyzing". */
    var extractGate: CompletableDeferred<Unit>? = null

    var extractCalls = 0
        private set
    val requestedUris = mutableListOf<String>()

    private val latestInsight = MutableStateFlow<AiInsight?>(null)

    override suspend fun extractHoldings(imageUri: String): AppResult<List<ExtractedHolding>> {
        extractCalls++
        requestedUris += imageUri
        extractGate?.await()
        return extractResult
    }

    override suspend fun generateInsights(summary: PortfolioSummary): AppResult<AiInsight> {
        val result = insightResult
        if (result is AppResult.Success) latestInsight.value = result.data
        return result
    }

    override fun observeLatestInsight(): Flow<AiInsight?> = latestInsight
}
