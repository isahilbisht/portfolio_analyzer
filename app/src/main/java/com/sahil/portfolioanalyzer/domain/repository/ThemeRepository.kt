package com.sahil.portfolioanalyzer.domain.repository

import com.sahil.portfolioanalyzer.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Stores the user's theme preference. */
interface ThemeRepository {
    /** Emits the stored mode, then every change. */
    fun observeThemeMode(): Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}
