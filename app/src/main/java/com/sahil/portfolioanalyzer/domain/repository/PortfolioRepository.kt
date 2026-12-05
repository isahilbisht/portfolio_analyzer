package com.sahil.portfolioanalyzer.domain.repository

import com.sahil.portfolioanalyzer.domain.model.Holding
import kotlinx.coroutines.flow.Flow

interface PortfolioRepository {
    fun observeHoldings(): Flow<List<Holding>>

    suspend fun getHolding(id: Long): Holding?

    /** Inserts or updates the holding and returns its id. */
    suspend fun upsertHolding(holding: Holding): Long

    suspend fun upsertHoldings(holdings: List<Holding>)

    suspend fun deleteHolding(id: Long)
}
