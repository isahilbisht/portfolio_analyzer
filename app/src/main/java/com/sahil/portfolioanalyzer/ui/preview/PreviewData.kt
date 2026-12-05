package com.sahil.portfolioanalyzer.ui.preview

import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.model.RiskLevel
import com.sahil.portfolioanalyzer.domain.usecase.AnalyzePortfolioUseCase
import com.sahil.portfolioanalyzer.domain.usecase.LoadSamplePortfolioUseCase

/** Fake data for @Preview functions. */
object PreviewData {
    private const val NOW = 1_764_806_400_000L // 2025-12-04

    val holdings: List<Holding> = LoadSamplePortfolioUseCase.sampleHoldings(NOW)
        .mapIndexed { index, holding -> holding.copy(id = index + 1L) }

    val summary: PortfolioSummary = AnalyzePortfolioUseCase()(holdings)

    val insight = AiInsight(
        overallAssessment = "A growth-tilted portfolio with a solid large-cap core and some " +
            "diversifiers. Concentration in the index fund and a meaningful crypto slice raise volatility.",
        strengths = listOf(
            "Large-cap equity core across energy, banking and IT.",
            "Gold and debt holdings provide diversification.",
            "An emergency fund is kept separately in cash.",
        ),
        concerns = listOf(
            "The index fund alone is over a quarter of the portfolio.",
            "Crypto above 10% can cause large swings.",
        ),
        suggestions = listOf(
            "Set target weights per asset class and rebalance yearly.",
            "Consider capping crypto at a level you can afford to lose.",
            "Keep 6 months of expenses in liquid instruments.",
        ),
        riskLevel = RiskLevel.MEDIUM,
        generatedAt = NOW,
    )

    val extracted = listOf(
        ExtractedHolding("Infosys", "INFY", AssetType.EQUITY, 15.0, 1450.2, 1610.0, "Information Technology"),
        ExtractedHolding("HDFC Bank", "HDFCBANK", AssetType.EQUITY, 20.0, null, 1985.0, null),
        ExtractedHolding("Parag Parikh Flexi Cap Fund", null, AssetType.MUTUAL_FUND, null, null, 82.4, null),
    )
}
