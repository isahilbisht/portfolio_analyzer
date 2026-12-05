package com.sahil.portfolioanalyzer.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface InsightDao {

    @Query("SELECT * FROM ai_insights WHERE id = ${InsightEntity.LATEST_ID}")
    fun observeLatest(): Flow<InsightEntity?>

    @Upsert
    suspend fun upsert(insight: InsightEntity)

    @Query("DELETE FROM ai_insights")
    suspend fun clear()
}
