package com.sahil.portfolioanalyzer.ui.feature.insights

import com.sahil.portfolioanalyzer.domain.model.AiInsight

data class InsightsUiState(
    val isLoading: Boolean = true,
    val insight: AiInsight? = null,
    val hasHoldings: Boolean = false,
    val isGenerating: Boolean = false,
    val isAiConfigured: Boolean = true,
    val errorMessage: String? = null,
) {
    val canGenerate: Boolean get() = isAiConfigured && hasHoldings && !isGenerating
}

sealed interface InsightsEvent {
    data object Generate : InsightsEvent
    data object ErrorDismissed : InsightsEvent
}
