package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.ThemeMode
import com.sahil.portfolioanalyzer.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/** Streams the user's theme preference. */
class GetThemeModeUseCase @Inject constructor(
    private val repository: ThemeRepository,
) {
    operator fun invoke(): Flow<ThemeMode> = repository.observeThemeMode().distinctUntilChanged()
}

/** Saves the user's theme preference. */
class SetThemeModeUseCase @Inject constructor(
    private val repository: ThemeRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}
