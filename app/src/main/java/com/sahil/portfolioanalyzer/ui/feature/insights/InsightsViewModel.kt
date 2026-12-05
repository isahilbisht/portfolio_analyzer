package com.sahil.portfolioanalyzer.ui.feature.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahil.portfolioanalyzer.domain.usecase.GenerateAiInsightsUseCase
import com.sahil.portfolioanalyzer.domain.usecase.GetHoldingsUseCase
import com.sahil.portfolioanalyzer.domain.usecase.GetLatestInsightsUseCase
import com.sahil.portfolioanalyzer.util.AppResult
import com.sahil.portfolioanalyzer.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    getLatestInsights: GetLatestInsightsUseCase,
    getHoldings: GetHoldingsUseCase,
    private val generateInsights: GenerateAiInsightsUseCase,
) : ViewModel() {

    private data class Transient(val isGenerating: Boolean = false, val errorMessage: String? = null)

    private val transient = MutableStateFlow(Transient())

    val uiState: StateFlow<InsightsUiState> = combine(
        getLatestInsights(),
        getHoldings().map { it.isNotEmpty() },
        transient,
    ) { insight, hasHoldings, transient ->
        InsightsUiState(
            isLoading = false,
            insight = insight,
            hasHoldings = hasHoldings,
            isGenerating = transient.isGenerating,
            isAiConfigured = generateInsights.isAiConfigured,
            errorMessage = transient.errorMessage,
        )
    }
        .catch { emit(InsightsUiState(isLoading = false, errorMessage = it.toUserMessage())) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InsightsUiState(isAiConfigured = generateInsights.isAiConfigured),
        )

    fun onEvent(event: InsightsEvent) {
        when (event) {
            InsightsEvent.Generate -> generate()
            InsightsEvent.ErrorDismissed -> transient.update { it.copy(errorMessage = null) }
        }
    }

    private fun generate() {
        if (transient.value.isGenerating) return
        transient.value = Transient(isGenerating = true)
        viewModelScope.launch {
            // The new insight reaches the UI through the Room flow, so only errors need handling.
            val result = generateInsights()
            transient.value = Transient(
                isGenerating = false,
                errorMessage = (result as? AppResult.Error)?.error?.userMessage,
            )
        }
    }
}
