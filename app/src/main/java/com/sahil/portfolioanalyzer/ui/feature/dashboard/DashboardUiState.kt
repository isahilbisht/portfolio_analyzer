package com.sahil.portfolioanalyzer.ui.feature.dashboard

import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.util.UiState

data class DashboardUiState(
    val content: UiState<PortfolioSummary> = UiState.Loading,
    /** Debug builds only: show "Load sample portfolio" on the empty state. */
    val canLoadSample: Boolean = false,
    val isLoadingSample: Boolean = false,
)

sealed interface DashboardEvent {
    data object Retry : DashboardEvent
    data object LoadSamplePortfolio : DashboardEvent
}
