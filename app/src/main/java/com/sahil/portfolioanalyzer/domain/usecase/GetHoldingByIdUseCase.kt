package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import javax.inject.Inject

class GetHoldingByIdUseCase @Inject constructor(
    private val repository: PortfolioRepository,
) {
    suspend operator fun invoke(id: Long): Holding? = repository.getHolding(id)
}
