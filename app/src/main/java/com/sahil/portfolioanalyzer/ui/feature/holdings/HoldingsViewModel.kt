package com.sahil.portfolioanalyzer.ui.feature.holdings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.usecase.DeleteHoldingUseCase
import com.sahil.portfolioanalyzer.domain.usecase.GetHoldingsUseCase
import com.sahil.portfolioanalyzer.util.UiState
import com.sahil.portfolioanalyzer.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HoldingsViewModel @Inject constructor(
    private val getHoldings: GetHoldingsUseCase,
    private val deleteHolding: DeleteHoldingUseCase,
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val sort = MutableStateFlow(HoldingSort.VALUE)
    private val selectedTypes = MutableStateFlow<Set<AssetType>>(emptySet())
    private val query = MutableStateFlow("")
    private val recentlyDeleted = MutableStateFlow<Holding?>(null)
    private val actionError = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val holdings: Flow<UiState<List<Holding>>> = reloadTrigger.flatMapLatest {
        getHoldings()
            .map<List<Holding>, UiState<List<Holding>>> { UiState.Success(it) }
            .onStart { emit(UiState.Loading) }
            .catch { emit(UiState.Error(it.toUserMessage())) }
    }

    private val listOptions: Flow<ListOptions> = combine(sort, selectedTypes, query) { sort, types, query ->
        ListOptions(sort, types, query)
    }

    val uiState: StateFlow<HoldingsUiState> = combine(
        holdings,
        listOptions,
        recentlyDeleted,
        actionError,
    ) { load, options, deleted, error ->
        when (load) {
            UiState.Loading, UiState.Empty -> HoldingsUiState(
                isLoading = true,
                sort = options.sort,
                selectedTypes = options.types,
                query = options.query,
            )
            is UiState.Error -> HoldingsUiState(isLoading = false, errorMessage = load.message, sort = options.sort, query = options.query)
            is UiState.Success -> buildState(load.data, options, deleted, error)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HoldingsUiState())

    fun onEvent(event: HoldingsEvent) {
        when (event) {
            is HoldingsEvent.SortChanged -> sort.value = event.sort
            is HoldingsEvent.QueryChanged -> query.value = event.query
            is HoldingsEvent.FilterToggled -> selectedTypes.update { current ->
                if (event.type in current) current - event.type else current + event.type
            }
            HoldingsEvent.ClearFilters -> selectedTypes.value = emptySet()
            is HoldingsEvent.Delete -> delete(event.holding)
            HoldingsEvent.UndoDelete -> undo()
            HoldingsEvent.UndoDismissed -> recentlyDeleted.value = null
            HoldingsEvent.Retry -> {
                actionError.value = null
                reloadTrigger.update { it + 1 }
            }
        }
    }

    private fun delete(holding: Holding) {
        viewModelScope.launch {
            runCatchingNonCancel { deleteHolding(holding) }
                .onSuccess { recentlyDeleted.value = holding }
                .onFailure { actionError.value = it.toUserMessage() }
        }
    }

    private fun undo() {
        val holding = recentlyDeleted.value ?: return
        recentlyDeleted.value = null
        viewModelScope.launch {
            runCatchingNonCancel { deleteHolding.undo(holding) }
                .onFailure { actionError.value = it.toUserMessage() }
        }
    }

    private fun buildState(
        all: List<Holding>,
        options: ListOptions,
        deleted: Holding?,
        error: String?,
    ): HoldingsUiState {
        val available = all.map { it.assetType }.distinct().sortedBy { it.ordinal }
        val activeFilters = options.types.intersect(available.toSet())
        val needle = options.query.trim()
        val visible = all
            .filter { activeFilters.isEmpty() || it.assetType in activeFilters }
            .filter { needle.isEmpty() || it.matches(needle) }
            .let { list ->
                when (options.sort) {
                    HoldingSort.VALUE -> list.sortedByDescending { it.currentValue }
                    HoldingSort.PNL_PERCENT -> list.sortedByDescending { it.pnlPercent }
                    HoldingSort.NAME -> list.sortedBy { it.name.lowercase() }
                }
            }
        return HoldingsUiState(
            isLoading = false,
            errorMessage = error,
            holdings = visible,
            totalCount = all.size,
            visibleValue = visible.sumOf { it.currentValue },
            sort = options.sort,
            query = options.query,
            selectedTypes = activeFilters,
            availableTypes = available,
            recentlyDeleted = deleted,
        )
    }

    private fun Holding.matches(needle: String): Boolean =
        name.contains(needle, ignoreCase = true) ||
            symbol?.contains(needle, ignoreCase = true) == true ||
            sector?.contains(needle, ignoreCase = true) == true

    private data class ListOptions(val sort: HoldingSort, val types: Set<AssetType>, val query: String)

    private inline fun runCatchingNonCancel(block: () -> Unit): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
