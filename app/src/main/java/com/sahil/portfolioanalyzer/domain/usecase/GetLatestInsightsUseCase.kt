package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLatestInsightsUseCase @Inject constructor(
    private val aiRepository: AiRepository,
) {
    operator fun invoke(): Flow<AiInsight?> = aiRepository.observeLatestInsight()
}
