package com.sahil.portfolioanalyzer.ui.feature.importscreenshot

import app.cash.turbine.test
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.domain.model.ValidationError
import com.sahil.portfolioanalyzer.domain.usecase.ExtractHoldingsFromImageUseCase
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase
import com.sahil.portfolioanalyzer.testutil.FakeAiRepository
import com.sahil.portfolioanalyzer.testutil.FakePortfolioRepository
import com.sahil.portfolioanalyzer.testutil.MainDispatcherRule
import com.sahil.portfolioanalyzer.testutil.awaitItemMatching
import com.sahil.portfolioanalyzer.testutil.fixedClock
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ImportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val aiRepository = FakeAiRepository()
    private val portfolioRepository = FakePortfolioRepository()

    private fun createViewModel() = ImportViewModel(
        extractHoldings = ExtractHoldingsFromImageUseCase(aiRepository),
        upsertHolding = UpsertHoldingUseCase(portfolioRepository, fixedClock),
    )

    private val extracted = listOf(
        ExtractedHolding("Infosys", "INFY", AssetType.EQUITY, 15.0, 1450.2, 1610.0, "Information Technology"),
        ExtractedHolding("HDFC Bank", "HDFCBANK", AssetType.EQUITY, null, null, 1985.0, null),
    )

    private val imageUri = "content://media/picker/0/1"

    @Test
    fun `initial state reflects AI configuration`() {
        aiRepository.isConfigured = false
        val state = createViewModel().uiState.value
        assertFalse(state.isAiConfigured)
        assertEquals(ImportPhase.IDLE, state.phase)
        assertFalse(state.canAnalyze)
    }

    @Test
    fun `analyze shows loading then an editable review list`() = runTest {
        val gate = CompletableDeferred<Unit>()
        aiRepository.extractGate = gate
        aiRepository.extractResult = AppResult.Success(extracted)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(ImportPhase.IDLE, awaitItem().phase)
            viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
            assertEquals(imageUri, awaitItem().imageUri)

            viewModel.onEvent(ImportEvent.Analyze)
            assertEquals(ImportPhase.ANALYZING, awaitItem().phase)

            gate.complete(Unit)
            val review = awaitItemMatching { it.phase == ImportPhase.REVIEW }
            assertEquals(2, review.items.size)
            assertTrue(review.items.all { it.selected })
            assertEquals("15", review.items[0].draft.quantity)
            assertEquals("1450.2", review.items[0].draft.avgBuyPrice)
            // Missing numbers become empty fields for the user to fill, never zeros.
            assertEquals("", review.items[1].draft.quantity)
            assertTrue(review.items[1].hasMissingNumbers)
        }
        assertEquals(listOf(imageUri), aiRepository.requestedUris)
    }

    @Test
    fun `analysis error is shown and retry succeeds`() = runTest {
        aiRepository.extractResult = AppResult.Error(AppError.Http(429))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
            viewModel.onEvent(ImportEvent.Analyze)
            val failed = awaitItemMatching { it.errorMessage != null }
            assertEquals(AppError.Http(429).userMessage, failed.errorMessage)
            assertEquals(ImportPhase.IDLE, failed.phase)
            assertTrue(failed.canAnalyze)

            aiRepository.extractResult = AppResult.Success(extracted)
            viewModel.onEvent(ImportEvent.Analyze)
            val review = awaitItemMatching { it.phase == ImportPhase.REVIEW }
            assertNull(review.errorMessage)
        }
        assertEquals(2, aiRepository.extractCalls)
    }

    @Test
    fun `empty extraction tells the user nothing was found`() = runTest {
        aiRepository.extractResult = AppResult.Success(emptyList())
        val viewModel = createViewModel()

        viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
        viewModel.onEvent(ImportEvent.Analyze)

        viewModel.uiState.test {
            val state = awaitItemMatching { it.errorMessage != null }
            assertEquals(ImportViewModel.NO_HOLDINGS_FOUND, state.errorMessage)
            assertEquals(ImportPhase.IDLE, state.phase)
        }
    }

    @Test
    fun `missing API key blocks analysis without calling the AI`() = runTest {
        aiRepository.isConfigured = false
        val viewModel = createViewModel()

        viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
        viewModel.onEvent(ImportEvent.Analyze)

        assertEquals(AppError.MissingApiKey.userMessage, viewModel.uiState.value.errorMessage)
        assertEquals(0, aiRepository.extractCalls)
    }

    @Test
    fun `saving with missing values highlights the item and saves nothing`() = runTest {
        aiRepository.extractResult = AppResult.Success(extracted)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
            viewModel.onEvent(ImportEvent.Analyze)
            awaitItemMatching { it.phase == ImportPhase.REVIEW }

            viewModel.onEvent(ImportEvent.SaveSelected)
            val invalid = awaitItemMatching { it.phase == ImportPhase.REVIEW && it.errorMessage != null }
            assertTrue(invalid.items[0].errors.isEmpty())
            assertEquals(ValidationError.REQUIRED, invalid.items[1].errors[HoldingField.QUANTITY])
            assertEquals(ValidationError.REQUIRED, invalid.items[1].errors[HoldingField.AVG_BUY_PRICE])
            assertTrue(portfolioRepository.holdings.isEmpty())
        }
    }

    @Test
    fun `fixing values then saving persists only selected holdings`() = runTest {
        aiRepository.extractResult = AppResult.Success(extracted + ExtractedHolding("TCS", "TCS", AssetType.EQUITY, 5.0, 3650.0, 3420.0, null))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
            viewModel.onEvent(ImportEvent.Analyze)
            awaitItemMatching { it.phase == ImportPhase.REVIEW }

            viewModel.onEvent(ImportEvent.FieldChanged(key = 1, field = HoldingField.QUANTITY, value = "20"))
            viewModel.onEvent(ImportEvent.FieldChanged(key = 1, field = HoldingField.AVG_BUY_PRICE, value = "1,520"))
            viewModel.onEvent(ImportEvent.AssetTypeChanged(key = 1, type = AssetType.EQUITY))
            viewModel.onEvent(ImportEvent.ItemToggled(key = 2)) // untick TCS

            val beforeSave = awaitItemMatching { state -> state.items.count { it.selected } == 2 }
            assertEquals(2, beforeSave.selectedCount)

            viewModel.onEvent(ImportEvent.SaveSelected)
            val saved = awaitItemMatching { it.phase == ImportPhase.SAVED }
            assertEquals(2, saved.savedCount)
        }

        val names = portfolioRepository.holdings.map { it.name }.toSet()
        assertEquals(setOf("Infosys", "HDFC Bank"), names)
        val hdfc = portfolioRepository.holdings.first { it.name == "HDFC Bank" }
        assertEquals(20.0, hdfc.quantity, 0.0)
        assertEquals(1520.0, hdfc.avgBuyPrice, 0.0)
    }

    @Test
    fun `select all toggles every item`() = runTest {
        aiRepository.extractResult = AppResult.Success(extracted)
        val viewModel = createViewModel()
        viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
        viewModel.onEvent(ImportEvent.Analyze)

        viewModel.onEvent(ImportEvent.SelectAll(false))
        assertEquals(0, viewModel.uiState.value.selectedCount)

        viewModel.onEvent(ImportEvent.SaveSelected)
        assertEquals("Select at least one holding to save.", viewModel.uiState.value.errorMessage)

        viewModel.onEvent(ImportEvent.SelectAll(true))
        assertEquals(2, viewModel.uiState.value.selectedCount)
    }

    @Test
    fun `picking a new image clears the previous review`() = runTest {
        aiRepository.extractResult = AppResult.Success(extracted)
        val viewModel = createViewModel()
        viewModel.onEvent(ImportEvent.ImagePicked(imageUri))
        viewModel.onEvent(ImportEvent.Analyze)
        assertEquals(ImportPhase.REVIEW, viewModel.uiState.value.phase)

        viewModel.onEvent(ImportEvent.ImagePicked("content://media/picker/0/2"))
        val state = viewModel.uiState.value
        assertEquals(ImportPhase.IDLE, state.phase)
        assertTrue(state.items.isEmpty())
        assertEquals("content://media/picker/0/2", state.imageUri)
    }
}
