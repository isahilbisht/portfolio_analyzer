package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Analyses the current holdings on the device and asks the AI to comment on the resulting
 * summary. Only the aggregated [com.sahil.portfolioanalyzer.domain.model.PortfolioSummary]
 * leaves the device.
 */
class GenerateAiInsightsUseCase @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
    private val aiRepository: AiRepository,
    private val analyzePortfolio: AnalyzePortfolioUseCase,
) {
    val isAiConfigured: Boolean get() = aiRepository.isConfigured

    suspend operator fun invoke(): AppResult<AiInsight> {
        if (!aiRepository.isConfigured) return AppResult.Error(AppError.MissingApiKey)
        val holdings = portfolioRepository.observeHoldings().first()
        if (holdings.isEmpty()) return AppResult.Error(AppError.NoHoldings)
        return aiRepository.generateInsights(analyzePortfolio(holdings))
    }
}
