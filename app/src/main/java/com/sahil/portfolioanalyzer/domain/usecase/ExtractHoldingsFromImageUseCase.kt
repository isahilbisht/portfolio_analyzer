package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import com.sahil.portfolioanalyzer.util.map
import javax.inject.Inject

/**
 * Sends a screenshot to the AI and cleans the result: blank names are dropped, negative numbers
 * are treated as unknown, and duplicate rows (same name and symbol) are merged.
 */
class ExtractHoldingsFromImageUseCase @Inject constructor(
    private val aiRepository: AiRepository,
) {
    val isAiConfigured: Boolean get() = aiRepository.isConfigured

    suspend operator fun invoke(imageUri: String): AppResult<List<ExtractedHolding>> {
        if (!aiRepository.isConfigured) return AppResult.Error(AppError.MissingApiKey)
        return aiRepository.extractHoldings(imageUri).map { holdings ->
            holdings
                .filter { it.name.isNotBlank() }
                .map { holding ->
                    holding.copy(
                        name = holding.name.trim(),
                        symbol = holding.symbol?.trim()?.uppercase()?.ifEmpty { null },
                        sector = holding.sector?.trim()?.ifEmpty { null },
                        quantity = holding.quantity?.takeIf { it > 0.0 },
                        avgBuyPrice = holding.avgBuyPrice?.takeIf { it >= 0.0 },
                        currentPrice = holding.currentPrice?.takeIf { it > 0.0 },
                    )
                }
                .distinctBy { it.name.lowercase() to it.symbol }
        }
    }
}
