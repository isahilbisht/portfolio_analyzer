package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.model.RiskLevel
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import com.sahil.portfolioanalyzer.testutil.holding
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GenerateAiInsightsUseCaseTest {

    private val portfolioRepository = mockk<PortfolioRepository>()
    private val aiRepository = mockk<AiRepository>()
    private val useCase = GenerateAiInsightsUseCase(portfolioRepository, aiRepository, AnalyzePortfolioUseCase())

    private val insight = AiInsight(
        overallAssessment = "Balanced.",
        strengths = listOf("Diversified"),
        concerns = emptyList(),
        suggestions = listOf("Rebalance yearly"),
        riskLevel = RiskLevel.LOW,
        generatedAt = 1L,
    )

    @Test
    fun `returns MissingApiKey without calling the AI when not configured`() = runTest {
        every { aiRepository.isConfigured } returns false

        assertEquals(AppResult.Error(AppError.MissingApiKey), useCase())
        coVerify(exactly = 0) { aiRepository.generateInsights(any()) }
    }

    @Test
    fun `returns NoHoldings for an empty portfolio`() = runTest {
        every { aiRepository.isConfigured } returns true
        every { portfolioRepository.observeHoldings() } returns flowOf(emptyList())

        assertEquals(AppResult.Error(AppError.NoHoldings), useCase())
        coVerify(exactly = 0) { aiRepository.generateInsights(any()) }
    }

    @Test
    fun `sends the analysed summary to the AI`() = runTest {
        val summary = slot<PortfolioSummary>()
        every { aiRepository.isConfigured } returns true
        every { portfolioRepository.observeHoldings() } returns flowOf(
            listOf(holding("A", 600.0), holding("B", 400.0)),
        )
        coEvery { aiRepository.generateInsights(capture(summary)) } returns AppResult.Success(insight)

        assertEquals(AppResult.Success(insight), useCase())
        assertEquals(2, summary.captured.holdingCount)
        assertEquals(1_000.0, summary.captured.totalCurrent, 0.001)
        assertEquals(48, summary.captured.diversificationScore) // 1 - (0.36 + 0.16) = 0.48
    }
}
