package com.sahil.portfolioanalyzer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahil.portfolioanalyzer.domain.model.ThemeMode
import com.sahil.portfolioanalyzer.domain.usecase.GetThemeModeUseCase
import com.sahil.portfolioanalyzer.domain.usecase.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ThemeUiState {
    /** The stored preference has not been read yet; the splash screen stays up meanwhile. */
    data object Loading : ThemeUiState

    data class Ready(val mode: ThemeMode) : ThemeUiState
}

sealed interface ThemeEvent {
    data class SetMode(val mode: ThemeMode) : ThemeEvent
}

/**
 * App-wide theme preference. A newly picked mode is applied at once (so the reveal animation
 * shows the new theme straight away) while it is written to DataStore in the background.
 */
@HiltViewModel
class ThemeViewModel @Inject constructor(
    getThemeMode: GetThemeModeUseCase,
    private val setThemeMode: SetThemeModeUseCase,
) : ViewModel() {

    private val pending = MutableStateFlow<ThemeMode?>(null)

    val uiState: StateFlow<ThemeUiState> = combine(getThemeMode(), pending) { stored, picked ->
        ThemeUiState.Ready(picked ?: stored)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeUiState.Loading)

    fun onEvent(event: ThemeEvent) {
        when (event) {
            is ThemeEvent.SetMode -> {
                pending.value = event.mode
                viewModelScope.launch { setThemeMode(event.mode) }
            }
        }
    }
}
