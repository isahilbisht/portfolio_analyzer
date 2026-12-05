package com.sahil.portfolioanalyzer.data.mapper

import com.sahil.portfolioanalyzer.data.remote.dto.AllocationPayload
import com.sahil.portfolioanalyzer.data.remote.dto.PortfolioSummaryPayload
import com.sahil.portfolioanalyzer.data.remote.dto.TopHoldingPayload
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.usecase.AnalyzePortfolioUseCase
import kotlin.math.roundToLong

/**
 * Builds the payload sent to Gemini for insights. It contains only aggregates, percentages and
 * public instrument names: no account numbers, broker names or other personal data.
 */
fun PortfolioSummary.toPayload(): PortfolioSummaryPayload = PortfolioSummaryPayload(
    holdingCount = holdingCount,
    totalInvested = totalInvested.roundToLong().toDouble(),
    totalCurrentValue = totalCurrent.roundToLong().toDouble(),
    totalPnlPercent = totalPnlPercent.round1(),
    diversificationScore = diversificationScore,
    allocationByAssetType = allocationByAssetType.map { AllocationPayload(it.label, it.percent.round1()) },
    allocationBySector = allocationBySector.map { AllocationPayload(it.label, it.percent.round1()) },
    topHoldings = topHoldings.map { holding ->
        TopHoldingPayload(
            instrument = holding.displayLabel,
            assetType = holding.assetType.name,
            sector = AnalyzePortfolioUseCase.sectorOf(holding),
            weightPercent = if (totalCurrent > 0) (holding.currentValue / totalCurrent * 100).round1() else 0.0,
            pnlPercent = holding.pnlPercent.round1(),
        )
    },
    riskFlags = riskFlags.map { it.title },
)

private fun Double.round1(): Double = (this * 10).roundToLong() / 10.0
