package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.domain.model.ValidationError
import com.sahil.portfolioanalyzer.testutil.FIXED_INSTANT
import com.sahil.portfolioanalyzer.testutil.FakePortfolioRepository
import com.sahil.portfolioanalyzer.testutil.fixedClock
import com.sahil.portfolioanalyzer.util.AppError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class UpsertHoldingUseCaseTest {

    private val repository = FakePortfolioRepository()
    private val useCase = UpsertHoldingUseCase(repository, fixedClock)

    private val validDraft = HoldingDraft(
        name = "  Infosys  ",
        symbol = " infy ",
        assetType = AssetType.EQUITY,
        quantity = "10",
        avgBuyPrice = "1450.50",
        currentPrice = "1610",
        sector = " Information Technology ",
    )

    @Test
    fun `valid draft is saved with trimmed and normalised values`() = runTest {
        val result = useCase(validDraft)

        assertTrue(result is UpsertHoldingResult.Success)
        val saved = repository.holdings.single()
        assertEquals("Infosys", saved.name)
        assertEquals("INFY", saved.symbol)
        assertEquals("Information Technology", saved.sector)
        assertEquals(10.0, saved.quantity, 0.0)
        assertEquals(1450.5, saved.avgBuyPrice, 0.0)
        assertEquals(1610.0, saved.currentPrice, 0.0)
        assertEquals(FIXED_INSTANT.toEpochMilli(), saved.updatedAt)
    }

    @Test
    fun `blank optional fields become null`() = runTest {
        useCase(validDraft.copy(symbol = "  ", sector = ""))
        val saved = repository.holdings.single()
        assertNull(saved.symbol)
        assertNull(saved.sector)
    }

    @Test
    fun `missing required fields are reported`() {
        val errors = useCase.validate(HoldingDraft())
        assertEquals(ValidationError.REQUIRED, errors[HoldingField.NAME])
        assertEquals(ValidationError.REQUIRED, errors[HoldingField.QUANTITY])
        assertEquals(ValidationError.REQUIRED, errors[HoldingField.AVG_BUY_PRICE])
        assertEquals(ValidationError.REQUIRED, errors[HoldingField.CURRENT_PRICE])
        assertNull(errors[HoldingField.SYMBOL])
        assertNull(errors[HoldingField.SECTOR])
    }

    @Test
    fun `non numeric quantity is rejected`() {
        val errors = useCase.validate(validDraft.copy(quantity = "ten"))
        assertEquals(mapOf(HoldingField.QUANTITY to ValidationError.NOT_A_NUMBER), errors)
    }

    @Test
    fun `zero quantity and zero current price are rejected`() {
        val errors = useCase.validate(validDraft.copy(quantity = "0", currentPrice = "0"))
        assertEquals(ValidationError.MUST_BE_POSITIVE, errors[HoldingField.QUANTITY])
        assertEquals(ValidationError.MUST_BE_POSITIVE, errors[HoldingField.CURRENT_PRICE])
    }

    @Test
    fun `zero average price is allowed but negative is not`() {
        assertTrue(useCase.validate(validDraft.copy(avgBuyPrice = "0")).isEmpty())
        assertEquals(
            ValidationError.MUST_NOT_BE_NEGATIVE,
            useCase.validate(validDraft.copy(avgBuyPrice = "-5"))[HoldingField.AVG_BUY_PRICE],
        )
    }

    @Test
    fun `names and symbols that are too long are rejected`() {
        val errors = useCase.validate(validDraft.copy(name = "x".repeat(81), symbol = "y".repeat(21)))
        assertEquals(ValidationError.TOO_LONG, errors[HoldingField.NAME])
        assertEquals(ValidationError.TOO_LONG, errors[HoldingField.SYMBOL])
    }

    @Test
    fun `indian digit grouping and rupee sign are parsed`() {
        assertEquals(123456.5, UpsertHoldingUseCase.parseNumber("₹1,23,456.50")!!, 0.0)
        assertEquals(99.0, UpsertHoldingUseCase.parseNumber(" ₹ 99 ")!!, 0.0)
        assertNull(UpsertHoldingUseCase.parseNumber("NaN"))
        assertNull(UpsertHoldingUseCase.parseNumber("12.3.4"))
    }

    @Test
    fun `invalid draft is not saved`() = runTest {
        val result = useCase(validDraft.copy(name = ""))
        assertTrue(result is UpsertHoldingResult.Invalid)
        assertTrue(repository.holdings.isEmpty())
    }

    @Test
    fun `editing keeps the same id`() = runTest {
        val id = (useCase(validDraft) as UpsertHoldingResult.Success).id
        val result = useCase(validDraft.copy(id = id, currentPrice = "1700"))
        assertEquals(UpsertHoldingResult.Success(id), result)
        assertEquals(1700.0, repository.holdings.single().currentPrice, 0.0)
    }

    @Test
    fun `storage failure is returned as a typed error`() = runTest {
        repository.writeError = IOException("disk full")
        val result = useCase(validDraft)
        assertTrue(result is UpsertHoldingResult.Failure)
        assertTrue((result as UpsertHoldingResult.Failure).error is AppError.Storage)
    }

    @Test
    fun `saveAll reports errors by index and saves nothing`() = runTest {
        val drafts = listOf(validDraft, validDraft.copy(quantity = ""), validDraft.copy(name = ""))
        val result = useCase.saveAll(drafts)

        assertTrue(result is UpsertHoldingsResult.Invalid)
        val errors = (result as UpsertHoldingsResult.Invalid).errorsByIndex
        assertEquals(setOf(1, 2), errors.keys)
        assertEquals(ValidationError.REQUIRED, errors.getValue(1)[HoldingField.QUANTITY])
        assertTrue(repository.holdings.isEmpty())
    }

    @Test
    fun `saveAll saves every valid draft`() = runTest {
        val result = useCase.saveAll(listOf(validDraft, validDraft.copy(name = "TCS", symbol = "TCS")))
        assertEquals(UpsertHoldingsResult.Success(2), result)
        assertEquals(setOf("Infosys", "TCS"), repository.holdings.map { it.name }.toSet())
    }
}
