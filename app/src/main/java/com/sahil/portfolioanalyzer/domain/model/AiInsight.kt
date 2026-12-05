package com.sahil.portfolioanalyzer.domain.model

enum class RiskLevel {
    LOW, MEDIUM, HIGH;

    companion object {
        fun fromRaw(raw: String?): RiskLevel =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: MEDIUM
    }
}

/**
 * AI-generated, educational commentary on a portfolio summary.
 *
 * @property generatedAt epoch milliseconds when the insight was produced.
 */
data class AiInsight(
    val overallAssessment: String,
    val strengths: List<String>,
    val concerns: List<String>,
    val suggestions: List<String>,
    val riskLevel: RiskLevel,
    val generatedAt: Long,
)
