package com.sahil.portfolioanalyzer.data.mapper

import com.sahil.portfolioanalyzer.data.local.InsightEntity
import com.sahil.portfolioanalyzer.data.remote.dto.AiInsightDto
import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.RiskLevel

fun InsightEntity.toDomain(): AiInsight = AiInsight(
    overallAssessment = overallAssessment,
    strengths = strengths,
    concerns = concerns,
    suggestions = suggestions,
    riskLevel = RiskLevel.fromRaw(riskLevel),
    generatedAt = generatedAt,
)

fun AiInsight.toEntity(): InsightEntity = InsightEntity(
    overallAssessment = overallAssessment,
    strengths = strengths,
    concerns = concerns,
    suggestions = suggestions,
    riskLevel = riskLevel.name,
    generatedAt = generatedAt,
)

fun AiInsightDto.toDomain(generatedAt: Long): AiInsight = AiInsight(
    overallAssessment = overallAssessment.trim(),
    strengths = strengths.cleanBullets(),
    concerns = concerns.cleanBullets(),
    suggestions = suggestions.cleanBullets(),
    riskLevel = RiskLevel.fromRaw(riskLevel),
    generatedAt = generatedAt,
)

private fun List<String>.cleanBullets(): List<String> =
    map { it.trim().removePrefix("-").removePrefix("•").trim() }.filter { it.isNotEmpty() }
