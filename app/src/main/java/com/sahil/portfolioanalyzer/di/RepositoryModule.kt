package com.sahil.portfolioanalyzer.di

import com.sahil.portfolioanalyzer.data.remote.AndroidImageEncoder
import com.sahil.portfolioanalyzer.data.remote.ImageEncoder
import com.sahil.portfolioanalyzer.data.repository.AiRepositoryImpl
import com.sahil.portfolioanalyzer.data.repository.PortfolioRepositoryImpl
import com.sahil.portfolioanalyzer.data.repository.ThemeRepositoryImpl
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import com.sahil.portfolioanalyzer.domain.repository.ThemeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPortfolioRepository(impl: PortfolioRepositoryImpl): PortfolioRepository

    @Binds
    @Singleton
    abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository

    @Binds
    @Singleton
    abstract fun bindThemeRepository(impl: ThemeRepositoryImpl): ThemeRepository

    @Binds
    abstract fun bindImageEncoder(impl: AndroidImageEncoder): ImageEncoder
}
