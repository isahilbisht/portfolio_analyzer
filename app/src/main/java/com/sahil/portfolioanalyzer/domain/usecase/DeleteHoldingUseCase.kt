package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import javax.inject.Inject

class DeleteHoldingUseCase @Inject constructor(
    private val repository: PortfolioRepository,
) {
    suspend operator fun invoke(holding: Holding) = repository.deleteHolding(holding.id)

    /** Puts a deleted holding back with its original id and timestamp (used by "Undo"). */
    suspend fun undo(holding: Holding) {
        repository.upsertHolding(holding)
    }
}
