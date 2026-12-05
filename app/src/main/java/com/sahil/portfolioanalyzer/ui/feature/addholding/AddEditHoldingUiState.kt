package com.sahil.portfolioanalyzer.ui.feature.addholding

import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.domain.model.ValidationError
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase

data class AddEditHoldingUiState(
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val draft: HoldingDraft = HoldingDraft(),
    val errors: Map<HoldingField, ValidationError> = emptyMap(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    /** Set when the holding being edited no longer exists. */
    val notFound: Boolean = false,
    val errorMessage: String? = null,
) {
    /** Live preview of invested and current value; null until both numbers parse. */
    val previewInvested: Double?
        get() = product(draft.quantity, draft.avgBuyPrice)
    val previewCurrent: Double?
        get() = product(draft.quantity, draft.currentPrice)

    private fun product(a: String, b: String): Double? {
        val x = UpsertHoldingUseCase.parseNumber(a) ?: return null
        val y = UpsertHoldingUseCase.parseNumber(b) ?: return null
        return x * y
    }
}

sealed interface AddEditHoldingEvent {
    data class FieldChanged(val field: HoldingField, val value: String) : AddEditHoldingEvent
    data class AssetTypeChanged(val type: AssetType) : AddEditHoldingEvent
    data object Save : AddEditHoldingEvent
    data object ErrorShown : AddEditHoldingEvent
}

/** Applies a text change to the matching draft field. Shared with the import review list. */
fun HoldingDraft.withField(field: HoldingField, value: String): HoldingDraft = when (field) {
    HoldingField.NAME -> copy(name = value)
    HoldingField.SYMBOL -> copy(symbol = value)
    HoldingField.QUANTITY -> copy(quantity = value)
    HoldingField.AVG_BUY_PRICE -> copy(avgBuyPrice = value)
    HoldingField.CURRENT_PRICE -> copy(currentPrice = value)
    HoldingField.SECTOR -> copy(sector = value)
}
