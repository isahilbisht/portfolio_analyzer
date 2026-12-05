package com.sahil.portfolioanalyzer.ui.feature.holdings

import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding

enum class HoldingSort(val label: String) {
    VALUE("Value"),
    PNL_PERCENT("Returns"),
    NAME("A–Z"),
}

data class HoldingsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    /** Holdings after filtering and sorting, ready to display. */
    val holdings: List<Holding> = emptyList(),
    /** Number of holdings before filtering. */
    val totalCount: Int = 0,
    /** Current value of the visible holdings. */
    val visibleValue: Double = 0.0,
    val sort: HoldingSort = HoldingSort.VALUE,
    /** Search text matched against name, symbol and sector. */
    val query: String = "",
    val selectedTypes: Set<AssetType> = emptySet(),
    val availableTypes: List<AssetType> = emptyList(),
    /** Set right after a swipe-to-delete so the screen can offer "Undo". */
    val recentlyDeleted: Holding? = null,
) {
    val isEmpty: Boolean get() = !isLoading && errorMessage == null && totalCount == 0
    val isFilteredEmpty: Boolean get() = !isLoading && totalCount > 0 && holdings.isEmpty()
}

sealed interface HoldingsEvent {
    data class SortChanged(val sort: HoldingSort) : HoldingsEvent
    data class QueryChanged(val query: String) : HoldingsEvent
    data class FilterToggled(val type: AssetType) : HoldingsEvent
    data object ClearFilters : HoldingsEvent
    data class Delete(val holding: Holding) : HoldingsEvent
    data object UndoDelete : HoldingsEvent
    data object UndoDismissed : HoldingsEvent
    data object Retry : HoldingsEvent
}
