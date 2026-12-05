package com.sahil.portfolioanalyzer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [HoldingEntity::class, InsightEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class PortfolioDatabase : RoomDatabase() {
    abstract fun holdingDao(): HoldingDao
    abstract fun insightDao(): InsightDao

    companion object {
        const val NAME = "portfolio.db"
    }
}
