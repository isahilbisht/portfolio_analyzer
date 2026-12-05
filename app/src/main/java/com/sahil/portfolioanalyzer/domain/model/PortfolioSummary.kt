package com.sahil.portfolioanalyzer.domain.model

/** One slice of an allocation breakdown. [percent] is 0–100 of the total current value. */
data class AllocationSlice(
    val label: String,
    val value: Double,
    val percent: Double,
)

/**
 * The deterministic analysis of a portfolio, produced by
 * [com.sahil.portfolioanalyzer.domain.usecase.AnalyzePortfolioUseCase].
 *
 * @property diversificationScore 0 (everything in one holding) to 100 (spread thinly across
 * many holdings). See the use case's KDoc for the formula.
 */
data class PortfolioSummary(
    val totalInvested: Double,
    val totalCurrent: Double,
    val totalPnl: Double,
    val totalPnlPercent: Double,
    val allocationByAssetType: List<AllocationSlice>,
    val allocationBySector: List<AllocationSlice>,
    val topHoldings: List<Holding>,
    val diversificationScore: Int,
    val riskFlags: List<RiskFlag>,
    val holdingCount: Int,
) {
    companion object {
        val EMPTY = PortfolioSummary(
            totalInvested = 0.0,
            totalCurrent = 0.0,
            totalPnl = 0.0,
            totalPnlPercent = 0.0,
            allocationByAssetType = emptyList(),
            allocationBySector = emptyList(),
            topHoldings = emptyList(),
            diversificationScore = 0,
            riskFlags = emptyList(),
            holdingCount = 0,
        )
    }
}
