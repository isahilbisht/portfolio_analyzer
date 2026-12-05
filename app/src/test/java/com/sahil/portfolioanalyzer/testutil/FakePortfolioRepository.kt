package com.sahil.portfolioanalyzer.testutil

import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

/** In-memory [PortfolioRepository] that behaves like the Room-backed one. */
class FakePortfolioRepository(initial: List<Holding> = emptyList()) : PortfolioRepository {

    private var nextId = 1L
    private val state = MutableStateFlow(initial.map { if (it.id == 0L) it.copy(id = nextId++) else it })

    /** When set, collecting [observeHoldings] throws this (checked at collection time). */
    var observeError: Throwable? = null

    /** When set, writes throw this. */
    var writeError: Exception? = null

    val holdings: List<Holding> get() = state.value

    override fun observeHoldings(): Flow<List<Holding>> = flow {
        observeError?.let { throw it }
        emitAll(state)
    }

    override suspend fun getHolding(id: Long): Holding? = state.value.firstOrNull { it.id == id }

    override suspend fun upsertHolding(holding: Holding): Long {
        writeError?.let { throw it }
        val id = if (holding.id == 0L) nextId++ else holding.id
        state.update { list -> list.filterNot { it.id == id } + holding.copy(id = id) }
        return id
    }

    override suspend fun upsertHoldings(holdings: List<Holding>) {
        writeError?.let { throw it }
        holdings.forEach { upsertHolding(it) }
    }

    override suspend fun deleteHolding(id: Long) {
        writeError?.let { throw it }
        state.update { list -> list.filterNot { it.id == id } }
    }
}
