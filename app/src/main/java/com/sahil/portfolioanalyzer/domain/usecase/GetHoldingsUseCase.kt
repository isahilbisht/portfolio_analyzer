package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHoldingsUseCase @Inject constructor(
    private val repository: PortfolioRepository,
) {
    operator fun invoke(): Flow<List<Holding>> = repository.observeHoldings()
}
