package com.sahil.portfolioanalyzer.ui.feature.importscreenshot

import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.domain.model.ValidationError

enum class ImportPhase { IDLE, ANALYZING, REVIEW, SAVING, SAVED }

/** One extracted holding on the review list, editable before it is saved. */
data class ReviewItem(
    val key: Int,
    val selected: Boolean,
    val draft: HoldingDraft,
    val errors: Map<HoldingField, ValidationError> = emptyMap(),
) {
    /** True when the AI could not read every required number. */
    val hasMissingNumbers: Boolean
        get() = draft.quantity.isBlank() || draft.avgBuyPrice.isBlank() || draft.currentPrice.isBlank()
}

data class ImportUiState(
    val imageUri: String? = null,
    val phase: ImportPhase = ImportPhase.IDLE,
    val items: List<ReviewItem> = emptyList(),
    val errorMessage: String? = null,
    val isAiConfigured: Boolean = true,
    val savedCount: Int = 0,
) {
    val selectedCount: Int get() = items.count { it.selected }
    val isBusy: Boolean get() = phase == ImportPhase.ANALYZING || phase == ImportPhase.SAVING
    val canAnalyze: Boolean get() = imageUri != null && isAiConfigured && !isBusy
}

sealed interface ImportEvent {
    data class ImagePicked(val uri: String) : ImportEvent

    /** Starts analysis; also used for "Retry". */
    data object Analyze : ImportEvent
    data class ItemToggled(val key: Int) : ImportEvent
    data class SelectAll(val selected: Boolean) : ImportEvent
    data class FieldChanged(val key: Int, val field: HoldingField, val value: String) : ImportEvent
    data class AssetTypeChanged(val key: Int, val type: AssetType) : ImportEvent
    data object SaveSelected : ImportEvent

    /** Throws away the review list and goes back to choosing an image. */
    data object StartOver : ImportEvent
    data object ErrorDismissed : ImportEvent
}
