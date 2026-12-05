package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AllocationSlice
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.model.RiskFlag
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Turns a list of holdings into a [PortfolioSummary]. Pure and deterministic: no I/O and no
 * clock, so the same input always gives the same output.
 *
 * ## Diversification score (Herfindahl-Hirschman Index)
 *
 * For holdings with current values v₁…vₙ and total V, each weight is wᵢ = vᵢ / V and
 *
 * ```
 * HHI   = Σ wᵢ²                     (1/n ≤ HHI ≤ 1)
 * score = round(100 × (1 − HHI))    clamped to 0..100
 * ```
 *
 * HHI is 1 when everything sits in one holding (score 0) and falls towards 0 as money is
 * spread across more, evenly weighted holdings. For n equal holdings the score is
 * 100 × (1 − 1/n): 2 → 50, 5 → 80, 10 → 90, 20 → 95. Holdings with a current value of
 * zero or less carry no weight.
 *
 * ## Risk flags
 * - a single holding above [MAX_SINGLE_HOLDING_PERCENT]
 * - a single classified sector above [MAX_SECTOR_PERCENT] ("Diversified" and "Unclassified"
 *   buckets are ignored, since they are not real sectors)
 * - crypto above [MAX_CRYPTO_PERCENT]
 * - fewer than [MIN_HOLDINGS] holdings
 * - no bond or debt exposure
 */
class AnalyzePortfolioUseCase @Inject constructor() {

    operator fun invoke(holdings: List<Holding>): PortfolioSummary {
        if (holdings.isEmpty()) return PortfolioSummary.EMPTY

        val totalInvested = holdings.sumOf { it.investedValue }
        val totalCurrent = holdings.sumOf { it.currentValue }
        val totalPnl = totalCurrent - totalInvested
        val totalPnlPercent = if (totalInvested > 0.0) totalPnl / totalInvested * 100.0 else 0.0

        val byAssetType = allocation(holdings, totalCurrent) { it.assetType.displayName }
        val bySector = allocation(holdings, totalCurrent) { sectorOf(it) }

        return PortfolioSummary(
            totalInvested = totalInvested,
            totalCurrent = totalCurrent,
            totalPnl = totalPnl,
            totalPnlPercent = totalPnlPercent,
            allocationByAssetType = byAssetType,
            allocationBySector = bySector,
            topHoldings = holdings.sortedByDescending { it.currentValue }.take(TOP_HOLDINGS_COUNT),
            diversificationScore = diversificationScore(holdings),
            riskFlags = riskFlags(holdings, totalCurrent, bySector),
            holdingCount = holdings.size,
        )
    }

    /** Herfindahl-Hirschman Index over holding weights; see the class KDoc. */
    fun herfindahlIndex(holdings: List<Holding>): Double {
        val values = holdings.map { it.currentValue }.filter { it > 0.0 }
        val total = values.sum()
        if (total <= 0.0) return 1.0
        return values.sumOf { (it / total) * (it / total) }
    }

    fun diversificationScore(holdings: List<Holding>): Int {
        if (holdings.none { it.currentValue > 0.0 }) return 0
        return (100.0 * (1.0 - herfindahlIndex(holdings))).roundToInt().coerceIn(0, 100)
    }

    private fun allocation(
        holdings: List<Holding>,
        total: Double,
        keySelector: (Holding) -> String,
    ): List<AllocationSlice> {
        if (total <= 0.0) return emptyList()
        return holdings
            .groupBy(keySelector)
            .map { (label, group) ->
                val value = group.sumOf { it.currentValue }
                AllocationSlice(label = label, value = value, percent = value / total * 100.0)
            }
            .filter { it.value > 0.0 }
            .sortedWith(compareByDescending<AllocationSlice> { it.value }.thenBy { it.label })
    }

    private fun riskFlags(
        holdings: List<Holding>,
        total: Double,
        bySector: List<AllocationSlice>,
    ): List<RiskFlag> {
        val flags = mutableListOf<RiskFlag>()
        if (total > 0.0) {
            holdings
                .map { it to it.currentValue / total * 100.0 }
                .filter { (_, percent) -> percent > MAX_SINGLE_HOLDING_PERCENT }
                .sortedByDescending { (_, percent) -> percent }
                .forEach { (holding, percent) ->
                    flags += RiskFlag.HoldingConcentration(holding.displayLabel, percent)
                }

            bySector
                .filter { it.label !in NON_SECTOR_BUCKETS && it.percent > MAX_SECTOR_PERCENT }
                .forEach { flags += RiskFlag.SectorConcentration(it.label, it.percent) }

            val cryptoPercent = holdings
                .filter { it.assetType == AssetType.CRYPTO }
                .sumOf { it.currentValue } / total * 100.0
            if (cryptoPercent > MAX_CRYPTO_PERCENT) flags += RiskFlag.HighCryptoExposure(cryptoPercent)
        }

        if (holdings.size < MIN_HOLDINGS) flags += RiskFlag.TooFewHoldings(holdings.size)
        if (holdings.none(::isDebt)) flags += RiskFlag.NoDebtAllocation

        return flags
    }

    private fun isDebt(holding: Holding): Boolean {
        if (holding.assetType == AssetType.BOND) return true
        val sector = holding.sector?.lowercase() ?: return false
        return DEBT_KEYWORDS.any { it in sector }
    }

    companion object {
        const val MAX_SINGLE_HOLDING_PERCENT = 20.0
        const val MAX_SECTOR_PERCENT = 40.0
        const val MAX_CRYPTO_PERCENT = 10.0
        const val MIN_HOLDINGS = 5
        const val TOP_HOLDINGS_COUNT = 5

        const val UNCLASSIFIED = "Unclassified"
        const val DIVERSIFIED = "Diversified"
        private val NON_SECTOR_BUCKETS = setOf(UNCLASSIFIED, DIVERSIFIED)
        private val DEBT_KEYWORDS = listOf("debt", "liquid", "bond", "gilt", "fixed income")

        /** Sector used for allocation: the user's sector, or a sensible default per asset type. */
        fun sectorOf(holding: Holding): String =
            holding.sector?.trim()?.takeIf { it.isNotEmpty() } ?: when (holding.assetType) {
                AssetType.MUTUAL_FUND, AssetType.ETF -> DIVERSIFIED
                AssetType.GOLD -> "Commodities"
                AssetType.BOND -> "Debt"
                AssetType.CRYPTO -> "Crypto"
                AssetType.CASH -> "Cash"
                AssetType.EQUITY, AssetType.OTHER -> UNCLASSIFIED
            }
    }
}
