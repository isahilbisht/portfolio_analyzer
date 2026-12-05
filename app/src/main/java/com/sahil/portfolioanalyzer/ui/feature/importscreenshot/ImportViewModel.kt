package com.sahil.portfolioanalyzer.ui.feature.importscreenshot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.usecase.ExtractHoldingsFromImageUseCase
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingsResult
import com.sahil.portfolioanalyzer.ui.feature.addholding.withField
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val extractHoldings: ExtractHoldingsFromImageUseCase,
    private val upsertHolding: UpsertHoldingUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState(isAiConfigured = extractHoldings.isAiConfigured))
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    private var analyzeJob: Job? = null

    fun onEvent(event: ImportEvent) {
        when (event) {
            is ImportEvent.ImagePicked -> {
                analyzeJob?.cancel()
                _uiState.update {
                    it.copy(imageUri = event.uri, phase = ImportPhase.IDLE, items = emptyList(), errorMessage = null)
                }
            }
            ImportEvent.Analyze -> analyze()
            is ImportEvent.ItemToggled -> updateItem(event.key) { it.copy(selected = !it.selected) }
            is ImportEvent.SelectAll -> _uiState.update { state ->
                state.copy(items = state.items.map { it.copy(selected = event.selected) })
            }
            is ImportEvent.FieldChanged -> updateItem(event.key) {
                it.copy(draft = it.draft.withField(event.field, event.value), errors = it.errors - event.field)
            }
            is ImportEvent.AssetTypeChanged -> updateItem(event.key) {
                it.copy(draft = it.draft.copy(assetType = event.type))
            }
            ImportEvent.SaveSelected -> saveSelected()
            ImportEvent.StartOver -> {
                analyzeJob?.cancel()
                _uiState.update { it.copy(phase = ImportPhase.IDLE, items = emptyList(), errorMessage = null) }
            }
            ImportEvent.ErrorDismissed -> _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun analyze() {
        val state = _uiState.value
        val uri = state.imageUri ?: return
        if (state.isBusy) return
        if (!state.isAiConfigured) {
            _uiState.update { it.copy(errorMessage = AppError.MissingApiKey.userMessage) }
            return
        }
        _uiState.update { it.copy(phase = ImportPhase.ANALYZING, errorMessage = null, items = emptyList()) }
        analyzeJob = viewModelScope.launch {
            when (val result = extractHoldings(uri)) {
                is AppResult.Success -> {
                    val items = result.data.mapIndexed { index, holding -> holding.toReviewItem(index) }
                    _uiState.update {
                        if (items.isEmpty()) {
                            it.copy(phase = ImportPhase.IDLE, errorMessage = NO_HOLDINGS_FOUND)
                        } else {
                            it.copy(phase = ImportPhase.REVIEW, items = items)
                        }
                    }
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(phase = ImportPhase.IDLE, errorMessage = result.error.userMessage)
                }
            }
        }
    }

    private fun saveSelected() {
        val state = _uiState.value
        if (state.phase != ImportPhase.REVIEW) return
        val selected = state.items.filter { it.selected }
        if (selected.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Select at least one holding to save.") }
            return
        }
        _uiState.update { it.copy(phase = ImportPhase.SAVING, errorMessage = null) }
        viewModelScope.launch {
            when (val result = upsertHolding.saveAll(selected.map { it.draft })) {
                is UpsertHoldingsResult.Success -> _uiState.update {
                    it.copy(phase = ImportPhase.SAVED, savedCount = result.count)
                }
                is UpsertHoldingsResult.Invalid -> {
                    val errorsByKey = result.errorsByIndex.mapKeys { (index, _) -> selected[index].key }
                    _uiState.update { current ->
                        current.copy(
                            phase = ImportPhase.REVIEW,
                            items = current.items.map { item -> item.copy(errors = errorsByKey[item.key].orEmpty()) },
                            errorMessage = "Fix the highlighted fields in ${errorsByKey.size} " +
                                "holding${if (errorsByKey.size == 1) "" else "s"} before saving.",
                        )
                    }
                }
                is UpsertHoldingsResult.Failure -> _uiState.update {
                    it.copy(phase = ImportPhase.REVIEW, errorMessage = result.error.userMessage)
                }
            }
        }
    }

    private fun updateItem(key: Int, transform: (ReviewItem) -> ReviewItem) {
        _uiState.update { state ->
            state.copy(items = state.items.map { if (it.key == key) transform(it) else it })
        }
    }

    private fun ExtractedHolding.toReviewItem(key: Int): ReviewItem {
        val draft = HoldingDraft(
            name = name,
            symbol = symbol.orEmpty(),
            assetType = assetType,
            quantity = UpsertHoldingUseCase.formatForInput(quantity),
            avgBuyPrice = UpsertHoldingUseCase.formatForInput(avgBuyPrice),
            currentPrice = UpsertHoldingUseCase.formatForInput(currentPrice),
            sector = sector.orEmpty(),
        )
        return ReviewItem(key = key, selected = true, draft = draft)
    }

    companion object {
        const val NO_HOLDINGS_FOUND =
            "No holdings were found in this screenshot. Try a clear screenshot of your holdings page."
    }
}
