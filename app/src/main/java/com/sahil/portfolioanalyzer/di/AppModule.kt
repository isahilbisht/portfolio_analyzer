package com.sahil.portfolioanalyzer.di

import com.sahil.portfolioanalyzer.BuildConfig
import com.sahil.portfolioanalyzer.util.AppConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()

    @Provides
    @Singleton
    fun provideAppConfig(): AppConfig = AppConfig(sampleDataEnabled = BuildConfig.DEBUG)
}
