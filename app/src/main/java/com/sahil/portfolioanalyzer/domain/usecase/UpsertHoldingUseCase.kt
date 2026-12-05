package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.domain.model.ValidationError
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import com.sahil.portfolioanalyzer.util.AppError
import java.time.Clock
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

typealias FieldErrors = Map<HoldingField, ValidationError>

sealed interface UpsertHoldingResult {
    data class Success(val id: Long) : UpsertHoldingResult
    data class Invalid(val errors: FieldErrors) : UpsertHoldingResult
    data class Failure(val error: AppError) : UpsertHoldingResult
}

sealed interface UpsertHoldingsResult {
    data class Success(val count: Int) : UpsertHoldingsResult

    /** Errors keyed by the index of the draft in the input list. */
    data class Invalid(val errorsByIndex: Map<Int, FieldErrors>) : UpsertHoldingsResult
    data class Failure(val error: AppError) : UpsertHoldingsResult
}

/**
 * Validates raw form input and saves it.
 *
 * Rules: name is required (at most [MAX_NAME_LENGTH] characters); symbol is optional (at most
 * [MAX_SYMBOL_LENGTH], stored upper-case); quantity and current price must be positive numbers;
 * average buy price must be zero or more (bonus shares can cost nothing). Numbers may contain
 * Indian digit grouping and a ₹ sign, for example "₹1,23,456.50".
 */
class UpsertHoldingUseCase @Inject constructor(
    private val repository: PortfolioRepository,
    private val clock: Clock,
) {

    suspend operator fun invoke(draft: HoldingDraft): UpsertHoldingResult {
        val errors = validate(draft)
        if (errors.isNotEmpty()) return UpsertHoldingResult.Invalid(errors)
        return try {
            UpsertHoldingResult.Success(repository.upsertHolding(draft.toHolding()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpsertHoldingResult.Failure(AppError.Storage(e.message))
        }
    }

    /** Validates every draft first, and saves all of them only if each one is valid. */
    suspend fun saveAll(drafts: List<HoldingDraft>): UpsertHoldingsResult {
        val errorsByIndex = drafts
            .mapIndexed { index, draft -> index to validate(draft) }
            .filter { (_, errors) -> errors.isNotEmpty() }
            .toMap()
        if (errorsByIndex.isNotEmpty()) return UpsertHoldingsResult.Invalid(errorsByIndex)
        return try {
            repository.upsertHoldings(drafts.map { it.toHolding() })
            UpsertHoldingsResult.Success(drafts.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpsertHoldingsResult.Failure(AppError.Storage(e.message))
        }
    }

    fun validate(draft: HoldingDraft): FieldErrors = buildMap {
        val name = draft.name.trim()
        when {
            name.isEmpty() -> put(HoldingField.NAME, ValidationError.REQUIRED)
            name.length > MAX_NAME_LENGTH -> put(HoldingField.NAME, ValidationError.TOO_LONG)
        }
        if (draft.symbol.trim().length > MAX_SYMBOL_LENGTH) {
            put(HoldingField.SYMBOL, ValidationError.TOO_LONG)
        }
        if (draft.sector.trim().length > MAX_SECTOR_LENGTH) {
            put(HoldingField.SECTOR, ValidationError.TOO_LONG)
        }
        validateNumber(draft.quantity, allowZero = false)?.let { put(HoldingField.QUANTITY, it) }
        validateNumber(draft.avgBuyPrice, allowZero = true)?.let { put(HoldingField.AVG_BUY_PRICE, it) }
        validateNumber(draft.currentPrice, allowZero = false)?.let { put(HoldingField.CURRENT_PRICE, it) }
    }

    private fun validateNumber(raw: String, allowZero: Boolean): ValidationError? {
        if (raw.isBlank()) return ValidationError.REQUIRED
        val value = parseNumber(raw) ?: return ValidationError.NOT_A_NUMBER
        return when {
            value < 0.0 -> if (allowZero) ValidationError.MUST_NOT_BE_NEGATIVE else ValidationError.MUST_BE_POSITIVE
            value == 0.0 && !allowZero -> ValidationError.MUST_BE_POSITIVE
            else -> null
        }
    }

    private fun HoldingDraft.toHolding(): Holding = Holding(
        id = id,
        name = name.trim(),
        symbol = symbol.trim().uppercase().ifEmpty { null },
        assetType = assetType,
        quantity = requireNotNull(parseNumber(quantity)),
        avgBuyPrice = requireNotNull(parseNumber(avgBuyPrice)),
        currentPrice = requireNotNull(parseNumber(currentPrice)),
        sector = sector.trim().ifEmpty { null },
        updatedAt = clock.millis(),
    )

    companion object {
        const val MAX_NAME_LENGTH = 80
        const val MAX_SYMBOL_LENGTH = 20
        const val MAX_SECTOR_LENGTH = 40

        /** Parses "1,23,456.50", "₹ 99" or "12.5"; returns null for anything else. */
        fun parseNumber(raw: String): Double? =
            raw.trim()
                .replace(",", "")
                .replace("₹", "")
                .replace(" ", "")
                .toDoubleOrNull()
                ?.takeIf { it.isFinite() }

        /** Formats a number for an input field without scientific notation or trailing zeros. */
        fun formatForInput(value: Double?): String {
            if (value == null) return ""
            return value.toBigDecimal().stripTrailingZeros().toPlainString()
        }
    }
}
