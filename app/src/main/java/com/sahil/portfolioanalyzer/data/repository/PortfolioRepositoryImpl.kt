package com.sahil.portfolioanalyzer.data.repository

import com.sahil.portfolioanalyzer.data.local.HoldingDao
import com.sahil.portfolioanalyzer.data.mapper.toDomain
import com.sahil.portfolioanalyzer.data.mapper.toEntity
import com.sahil.portfolioanalyzer.di.IoDispatcher
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PortfolioRepositoryImpl @Inject constructor(
    private val holdingDao: HoldingDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PortfolioRepository {

    override fun observeHoldings(): Flow<List<Holding>> =
        holdingDao.observeAll()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override suspend fun getHolding(id: Long): Holding? = withContext(ioDispatcher) {
        holdingDao.getById(id)?.toDomain()
    }

    override suspend fun upsertHolding(holding: Holding): Long = withContext(ioDispatcher) {
        val rowId = holdingDao.upsert(holding.toEntity())
        // Room returns -1 when the row already existed and was updated.
        if (rowId == -1L) holding.id else rowId
    }

    override suspend fun upsertHoldings(holdings: List<Holding>) = withContext(ioDispatcher) {
        holdingDao.upsertAll(holdings.map { it.toEntity() })
    }

    override suspend fun deleteHolding(id: Long) = withContext(ioDispatcher) {
        holdingDao.deleteById(id)
    }
}
