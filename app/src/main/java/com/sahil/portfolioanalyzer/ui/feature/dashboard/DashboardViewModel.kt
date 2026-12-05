package com.sahil.portfolioanalyzer.ui.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahil.portfolioanalyzer.di.DefaultDispatcher
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.usecase.AnalyzePortfolioUseCase
import com.sahil.portfolioanalyzer.domain.usecase.GetHoldingsUseCase
import com.sahil.portfolioanalyzer.domain.usecase.LoadSamplePortfolioUseCase
import com.sahil.portfolioanalyzer.util.AppConfig
import com.sahil.portfolioanalyzer.util.UiState
import com.sahil.portfolioanalyzer.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getHoldings: GetHoldingsUseCase,
    private val analyzePortfolio: AnalyzePortfolioUseCase,
    private val loadSamplePortfolio: LoadSamplePortfolioUseCase,
    private val appConfig: AppConfig,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val isLoadingSample = MutableStateFlow(false)
    private val sampleError = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val content: Flow<UiState<PortfolioSummary>> = reloadTrigger
        .flatMapLatest {
            getHoldings()
                .map<List<Holding>, UiState<PortfolioSummary>> { holdings ->
                    if (holdings.isEmpty()) UiState.Empty else UiState.Success(analyzePortfolio(holdings))
                }
                .flowOn(defaultDispatcher)
                .onStart { emit(UiState.Loading) }
                .catch { emit(UiState.Error(it.toUserMessage())) }
        }

    val uiState: StateFlow<DashboardUiState> =
        combine(content, isLoadingSample, sampleError) { content, loadingSample, error ->
            DashboardUiState(
                content = if (error != null && content is UiState.Empty) UiState.Error(error) else content,
                canLoadSample = appConfig.sampleDataEnabled,
                isLoadingSample = loadingSample,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DashboardUiState(canLoadSample = appConfig.sampleDataEnabled),
        )

    fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.Retry -> {
                sampleError.value = null
                reloadTrigger.update { it + 1 }
            }
            DashboardEvent.LoadSamplePortfolio -> loadSample()
        }
    }

    private fun loadSample() {
        if (!appConfig.sampleDataEnabled || isLoadingSample.value) return
        viewModelScope.launch {
            isLoadingSample.value = true
            sampleError.value = null
            try {
                loadSamplePortfolio()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                sampleError.value = e.toUserMessage()
            } finally {
                isLoadingSample.value = false
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
