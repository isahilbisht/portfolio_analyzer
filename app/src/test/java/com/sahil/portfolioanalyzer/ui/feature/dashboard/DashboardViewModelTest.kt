package com.sahil.portfolioanalyzer.ui.feature.dashboard

import app.cash.turbine.test
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.usecase.AnalyzePortfolioUseCase
import com.sahil.portfolioanalyzer.domain.usecase.GetHoldingsUseCase
import com.sahil.portfolioanalyzer.domain.usecase.LoadSamplePortfolioUseCase
import com.sahil.portfolioanalyzer.testutil.FakePortfolioRepository
import com.sahil.portfolioanalyzer.testutil.MainDispatcherRule
import com.sahil.portfolioanalyzer.testutil.awaitItemMatching
import com.sahil.portfolioanalyzer.testutil.fixedClock
import com.sahil.portfolioanalyzer.testutil.holding
import com.sahil.portfolioanalyzer.util.AppConfig
import com.sahil.portfolioanalyzer.util.UiState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        repository: FakePortfolioRepository,
        sampleDataEnabled: Boolean = true,
    ) = DashboardViewModel(
        getHoldings = GetHoldingsUseCase(repository),
        analyzePortfolio = AnalyzePortfolioUseCase(),
        loadSamplePortfolio = LoadSamplePortfolioUseCase(repository, fixedClock),
        appConfig = AppConfig(sampleDataEnabled = sampleDataEnabled),
        defaultDispatcher = mainDispatcherRule.testDispatcher,
    )

    @Test
    fun `starts in loading state`() = runTest {
        val viewModel = createViewModel(FakePortfolioRepository())
        assertEquals(UiState.Loading, viewModel.uiState.value.content)
    }

    @Test
    fun `shows empty state when there are no holdings`() = runTest {
        val viewModel = createViewModel(FakePortfolioRepository())

        viewModel.uiState.test {
            val state = awaitItemMatching { it.content != UiState.Loading }
            assertEquals(UiState.Empty, state.content)
            assertTrue(state.canLoadSample)
        }
    }

    @Test
    fun `hides sample action when disabled`() = runTest {
        val viewModel = createViewModel(FakePortfolioRepository(), sampleDataEnabled = false)

        viewModel.uiState.test {
            val state = awaitItemMatching { it.content == UiState.Empty }
            assertFalse(state.canLoadSample)
        }
    }

    @Test
    fun `shows analysed summary when holdings exist`() = runTest {
        val repository = FakePortfolioRepository(
            listOf(holding("A", currentValue = 1_500.0, investedValue = 1_000.0), holding("B", 500.0)),
        )
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItemMatching { it.content is UiState.Success }
            val summary = (state.content as UiState.Success<PortfolioSummary>).data
            assertEquals(2_000.0, summary.totalCurrent, 0.001)
            assertEquals(500.0, summary.totalPnl, 0.001)
            assertEquals(2, summary.holdingCount)
        }
    }

    @Test
    fun `summary updates when holdings change`() = runTest {
        val repository = FakePortfolioRepository(listOf(holding("A", 1_000.0)))
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            awaitItemMatching { it.content is UiState.Success }
            repository.upsertHolding(holding("B", 1_000.0))
            val updated = awaitItemMatching {
                ((it.content as? UiState.Success)?.data?.holdingCount ?: 0) == 2
            }
            assertEquals(50, (updated.content as UiState.Success).data.diversificationScore)
        }
    }

    @Test
    fun `loading the sample portfolio fills the dashboard`() = runTest {
        val repository = FakePortfolioRepository()
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            awaitItemMatching { it.content == UiState.Empty }
            viewModel.onEvent(DashboardEvent.LoadSamplePortfolio)
            val state = awaitItemMatching { it.content is UiState.Success && !it.isLoadingSample }
            val summary = (state.content as UiState.Success).data
            assertEquals(LoadSamplePortfolioUseCase.sampleHoldings(0).size, summary.holdingCount)
            assertTrue(summary.riskFlags.isNotEmpty())
        }
    }

    @Test
    fun `shows error and recovers on retry`() = runTest {
        val repository = FakePortfolioRepository(listOf(holding("A", 1_000.0)))
        repository.observeError = IOException("database unavailable")
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            val error = awaitItemMatching { it.content is UiState.Error }
            assertTrue((error.content as UiState.Error).message.isNotBlank())

            repository.observeError = null
            viewModel.onEvent(DashboardEvent.Retry)
            awaitItemMatching { it.content is UiState.Success }
        }
    }
}
