package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.model.RiskFlag
import com.sahil.portfolioanalyzer.testutil.holding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyzePortfolioUseCaseTest {

    private val analyze = AnalyzePortfolioUseCase()

    /** 10 equal holdings across different sectors, including a bond: no flags expected. */
    private val healthyPortfolio = listOf(
        holding("A", 10_000.0, type = AssetType.EQUITY, sector = "Energy"),
        holding("B", 10_000.0, type = AssetType.EQUITY, sector = "Financial Services"),
        holding("C", 10_000.0, type = AssetType.EQUITY, sector = "Information Technology"),
        holding("D", 10_000.0, type = AssetType.EQUITY, sector = "FMCG"),
        holding("E", 10_000.0, type = AssetType.EQUITY, sector = "Pharma"),
        holding("F", 10_000.0, type = AssetType.MUTUAL_FUND, sector = "Diversified"),
        holding("G", 10_000.0, type = AssetType.MUTUAL_FUND, sector = "Diversified"),
        holding("H", 10_000.0, type = AssetType.GOLD, sector = "Commodities"),
        holding("I", 10_000.0, type = AssetType.BOND, sector = "Debt"),
        holding("J", 10_000.0, type = AssetType.CASH, sector = "Cash"),
    )

    @Test
    fun `empty portfolio returns EMPTY summary`() {
        assertEquals(PortfolioSummary.EMPTY, analyze(emptyList()))
    }

    @Test
    fun `computes totals and P&L`() {
        val summary = analyze(
            listOf(
                holding("A", currentValue = 1_200.0, investedValue = 1_000.0),
                holding("B", currentValue = 900.0, investedValue = 1_000.0),
            ),
        )
        assertEquals(2_000.0, summary.totalInvested, 0.001)
        assertEquals(2_100.0, summary.totalCurrent, 0.001)
        assertEquals(100.0, summary.totalPnl, 0.001)
        assertEquals(5.0, summary.totalPnlPercent, 0.001)
        assertEquals(2, summary.holdingCount)
    }

    @Test
    fun `holding level P&L percent is relative to invested value`() {
        val h = holding("A", currentValue = 150.0, investedValue = 100.0)
        assertEquals(50.0, h.pnl, 0.001)
        assertEquals(50.0, h.pnlPercent, 0.001)
    }

    @Test
    fun `allocation by asset type sums to 100 and is sorted by value`() {
        val summary = analyze(
            listOf(
                holding("A", 600.0, type = AssetType.EQUITY),
                holding("B", 300.0, type = AssetType.MUTUAL_FUND),
                holding("C", 100.0, type = AssetType.GOLD),
                holding("D", 200.0, type = AssetType.EQUITY),
            ),
        )
        val slices = summary.allocationByAssetType
        assertEquals(listOf("Equity", "Mutual Fund", "Gold"), slices.map { it.label })
        assertEquals(800.0, slices[0].value, 0.001)
        assertEquals(66.667, slices[0].percent, 0.01)
        assertEquals(100.0, slices.sumOf { it.percent }, 0.001)
    }

    @Test
    fun `allocation by sector falls back to defaults per asset type`() {
        val summary = analyze(
            listOf(
                holding("Gold ETF", 100.0, type = AssetType.GOLD, sector = null),
                holding("Unknown stock", 100.0, type = AssetType.EQUITY, sector = "  "),
            ),
        )
        assertEquals(
            setOf("Commodities", AnalyzePortfolioUseCase.UNCLASSIFIED),
            summary.allocationBySector.map { it.label }.toSet(),
        )
    }

    @Test
    fun `top holdings are the five largest by current value`() {
        val holdings = (1..7).map { holding("H$it", it * 100.0) }
        val summary = analyze(holdings)
        assertEquals(listOf("H7", "H6", "H5", "H4", "H3"), summary.topHoldings.map { it.name })
    }

    // ---------- Diversification score (HHI) ----------

    @Test
    fun `single holding has HHI 1 and score 0`() {
        val holdings = listOf(holding("A", 1_000.0))
        assertEquals(1.0, analyze.herfindahlIndex(holdings), 1e-9)
        assertEquals(0, analyze(holdings).diversificationScore)
    }

    @Test
    fun `four equal holdings give HHI 0_25 and score 75`() {
        val holdings = (1..4).map { holding("H$it", 250.0) }
        assertEquals(0.25, analyze.herfindahlIndex(holdings), 1e-9)
        assertEquals(75, analyze(holdings).diversificationScore)
    }

    @Test
    fun `ten equal holdings score 90`() {
        assertEquals(90, analyze(healthyPortfolio).diversificationScore)
    }

    @Test
    fun `uneven weights lower the score`() {
        // Weights 0.75 and 0.25 -> HHI = 0.5625 + 0.0625 = 0.625 -> score = round(37.5) = 38
        val holdings = listOf(holding("A", 750.0), holding("B", 250.0))
        assertEquals(0.625, analyze.herfindahlIndex(holdings), 1e-9)
        assertEquals(38, analyze(holdings).diversificationScore)
    }

    @Test
    fun `zero value holdings carry no weight`() {
        val holdings = listOf(holding("A", 500.0), holding("B", 500.0), holding("Zero", 0.0))
        assertEquals(50, analyze(holdings).diversificationScore)
    }

    // ---------- Risk flags ----------

    @Test
    fun `healthy portfolio has no risk flags`() {
        assertTrue(analyze(healthyPortfolio).riskFlags.isEmpty())
    }

    @Test
    fun `flags a single holding above 20 percent`() {
        val holdings = healthyPortfolio.dropLast(1) + holding("Big", 30_000.0, type = AssetType.CASH, sector = "Cash")
        val flags = analyze(holdings).riskFlags
        val flag = flags.filterIsInstance<RiskFlag.HoldingConcentration>().single()
        assertEquals("Big", flag.holdingName)
        assertEquals(25.0, flag.percent, 0.001) // 30k of 120k
    }

    @Test
    fun `exactly 20 percent is not flagged`() {
        val holdings = (1..5).map { holding("H$it", 100.0, type = if (it == 1) AssetType.BOND else AssetType.EQUITY, sector = "S$it") }
        assertTrue(analyze(holdings).riskFlags.none { it is RiskFlag.HoldingConcentration })
    }

    @Test
    fun `flags a sector above 40 percent`() {
        val holdings = listOf(
            holding("INFY", 25_000.0, sector = "Information Technology"),
            holding("TCS", 25_000.0, sector = "Information Technology"),
            holding("HDFC", 15_000.0, sector = "Financial Services"),
            holding("RELIANCE", 15_000.0, sector = "Energy"),
            holding("Bond", 20_000.0, type = AssetType.BOND, sector = "Debt"),
        )
        val flag = analyze(holdings).riskFlags.filterIsInstance<RiskFlag.SectorConcentration>().single()
        assertEquals("Information Technology", flag.sector)
        assertEquals(50.0, flag.percent, 0.001)
    }

    @Test
    fun `diversified bucket is never flagged as a sector`() {
        val holdings = listOf(
            holding("Index fund", 60_000.0, type = AssetType.MUTUAL_FUND, sector = null),
            holding("B", 10_000.0, sector = "Energy"),
            holding("C", 10_000.0, sector = "FMCG"),
            holding("D", 10_000.0, sector = "Pharma"),
            holding("E", 10_000.0, type = AssetType.BOND),
        )
        assertTrue(analyze(holdings).riskFlags.none { it is RiskFlag.SectorConcentration })
    }

    @Test
    fun `flags crypto above 10 percent`() {
        val holdings = healthyPortfolio.dropLast(1) + holding("BTC", 15_000.0, type = AssetType.CRYPTO, sector = "Crypto")
        val flag = analyze(holdings).riskFlags.filterIsInstance<RiskFlag.HighCryptoExposure>().single()
        assertEquals(15_000.0 / 105_000.0 * 100, flag.percent, 0.001)
    }

    @Test
    fun `crypto at 10 percent is not flagged`() {
        val holdings = healthyPortfolio.dropLast(1) + holding("BTC", 10_000.0, type = AssetType.CRYPTO, sector = "Crypto")
        assertTrue(analyze(holdings).riskFlags.none { it is RiskFlag.HighCryptoExposure })
    }

    @Test
    fun `flags fewer than five holdings`() {
        val holdings = healthyPortfolio.take(3) + healthyPortfolio[8] // includes the bond
        val flag = analyze(holdings).riskFlags.filterIsInstance<RiskFlag.TooFewHoldings>().single()
        assertEquals(4, flag.count)
    }

    @Test
    fun `flags missing debt allocation`() {
        val holdings = healthyPortfolio.filterNot { it.assetType == AssetType.BOND } +
            holding("K", 10_000.0, sector = "Auto")
        assertTrue(RiskFlag.NoDebtAllocation in analyze(holdings).riskFlags)
    }

    @Test
    fun `debt mutual fund counts as debt allocation`() {
        val holdings = healthyPortfolio.filterNot { it.assetType == AssetType.BOND } +
            holding("Liquid fund", 10_000.0, type = AssetType.MUTUAL_FUND, sector = "Liquid")
        assertFalse(RiskFlag.NoDebtAllocation in analyze(holdings).riskFlags)
    }

    @Test
    fun `analysis is deterministic`() {
        assertEquals(analyze(healthyPortfolio), analyze(healthyPortfolio))
    }
}
