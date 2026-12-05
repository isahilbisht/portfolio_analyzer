package com.sahil.portfolioanalyzer.ui.feature.addholding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.usecase.GetHoldingByIdUseCase
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingResult
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase
import com.sahil.portfolioanalyzer.ui.navigation.AddEditHoldingRoute
import com.sahil.portfolioanalyzer.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditHoldingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHoldingById: GetHoldingByIdUseCase,
    private val upsertHolding: UpsertHoldingUseCase,
) : ViewModel() {

    private val holdingId: Long = savedStateHandle.toRoute<AddEditHoldingRoute>().holdingId

    private val _uiState = MutableStateFlow(
        AddEditHoldingUiState(
            isEditMode = holdingId != AddEditHoldingRoute.NEW_HOLDING,
            isLoading = holdingId != AddEditHoldingRoute.NEW_HOLDING,
        ),
    )
    val uiState: StateFlow<AddEditHoldingUiState> = _uiState.asStateFlow()

    init {
        if (holdingId != AddEditHoldingRoute.NEW_HOLDING) loadHolding()
    }

    fun onEvent(event: AddEditHoldingEvent) {
        when (event) {
            is AddEditHoldingEvent.FieldChanged -> _uiState.update {
                it.copy(draft = it.draft.withField(event.field, event.value), errors = it.errors - event.field)
            }
            is AddEditHoldingEvent.AssetTypeChanged -> _uiState.update {
                it.copy(draft = it.draft.copy(assetType = event.type))
            }
            AddEditHoldingEvent.Save -> save()
            AddEditHoldingEvent.ErrorShown -> _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun loadHolding() {
        viewModelScope.launch {
            val holding = try {
                getHoldingById(holdingId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toUserMessage()) }
                return@launch
            }
            _uiState.update { state ->
                if (holding == null) {
                    state.copy(isLoading = false, notFound = true)
                } else {
                    state.copy(
                        isLoading = false,
                        draft = HoldingDraft(
                            id = holding.id,
                            name = holding.name,
                            symbol = holding.symbol.orEmpty(),
                            assetType = holding.assetType,
                            quantity = UpsertHoldingUseCase.formatForInput(holding.quantity),
                            avgBuyPrice = UpsertHoldingUseCase.formatForInput(holding.avgBuyPrice),
                            currentPrice = UpsertHoldingUseCase.formatForInput(holding.currentPrice),
                            sector = holding.sector.orEmpty(),
                        ),
                    )
                }
            }
        }
    }

    private fun save() {
        val current = _uiState.value
        if (current.isSaving || current.isLoading) return
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = upsertHolding(_uiState.value.draft)) {
                is UpsertHoldingResult.Success -> _uiState.update { it.copy(isSaving = false, isSaved = true) }
                is UpsertHoldingResult.Invalid -> _uiState.update { it.copy(isSaving = false, errors = result.errors) }
                is UpsertHoldingResult.Failure -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.error.userMessage)
                }
            }
        }
    }
}
