package com.sahil.portfolioanalyzer.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cache of the most recent AI insight. Only one row is kept ([LATEST_ID]), so each new result
 * replaces the previous one.
 */
@Entity(tableName = "ai_insights")
data class InsightEntity(
    @PrimaryKey val id: Int = LATEST_ID,
    @ColumnInfo(name = "overall_assessment") val overallAssessment: String,
    val strengths: List<String>,
    val concerns: List<String>,
    val suggestions: List<String>,
    @ColumnInfo(name = "risk_level") val riskLevel: String,
    @ColumnInfo(name = "generated_at") val generatedAt: Long,
) {
    companion object {
        const val LATEST_ID = 1
    }
}
