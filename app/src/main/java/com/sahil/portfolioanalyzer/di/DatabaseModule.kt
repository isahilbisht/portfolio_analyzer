package com.sahil.portfolioanalyzer.di

import android.content.Context
import androidx.room.Room
import com.sahil.portfolioanalyzer.data.local.HoldingDao
import com.sahil.portfolioanalyzer.data.local.InsightDao
import com.sahil.portfolioanalyzer.data.local.PortfolioDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PortfolioDatabase =
        Room.databaseBuilder(context, PortfolioDatabase::class.java, PortfolioDatabase.NAME)
            // Schema v1. Add real migrations (exported schemas live in app/schemas) before v2.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideHoldingDao(database: PortfolioDatabase): HoldingDao = database.holdingDao()

    @Provides
    fun provideInsightDao(database: PortfolioDatabase): InsightDao = database.insightDao()
}
