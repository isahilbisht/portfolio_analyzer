package com.sahil.portfolioanalyzer.domain.usecase

import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.repository.PortfolioRepository
import java.time.Clock
import javax.inject.Inject

/**
 * Seeds a realistic Indian demo portfolio so the app can be shown without a screenshot.
 * The UI offers this action only in debug builds.
 */
class LoadSamplePortfolioUseCase @Inject constructor(
    private val repository: PortfolioRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke() {
        repository.upsertHoldings(sampleHoldings(clock.millis()))
    }

    companion object {
        /** Illustrative prices only, not market data. */
        fun sampleHoldings(now: Long): List<Holding> = listOf(
            sample("Reliance Industries", "RELIANCE", AssetType.EQUITY, 40.0, 2450.0, 2920.0, "Energy", now),
            sample("HDFC Bank", "HDFCBANK", AssetType.EQUITY, 60.0, 1520.0, 1985.0, "Financial Services", now),
            sample("Infosys", "INFY", AssetType.EQUITY, 70.0, 1480.0, 1610.0, "Information Technology", now),
            sample("Tata Consultancy Services", "TCS", AssetType.EQUITY, 25.0, 3650.0, 3420.0, "Information Technology", now),
            sample("UTI Nifty 50 Index Fund - Direct Growth", null, AssetType.MUTUAL_FUND, 1800.0, 142.5, 171.3, "Diversified", now),
            sample("Nippon India ETF Gold BeES", "GOLDBEES", AssetType.GOLD, 1500.0, 52.4, 78.6, "Commodities", now),
            sample("Parag Parikh Liquid Fund - Direct Growth", null, AssetType.MUTUAL_FUND, 30.0, 1350.0, 1420.0, "Debt", now),
            sample("Bharat Bond ETF April 2030", "EBBETF0430", AssetType.BOND, 80.0, 1180.0, 1335.0, "Debt", now),
            sample("Bitcoin", "BTC", AssetType.CRYPTO, 0.016, 3_900_000.0, 8_600_000.0, "Crypto", now),
            sample("Emergency Fund (Savings)", null, AssetType.CASH, 50_000.0, 1.0, 1.0, "Cash", now),
        )

        private fun sample(
            name: String,
            symbol: String?,
            type: AssetType,
            quantity: Double,
            avg: Double,
            current: Double,
            sector: String,
            now: Long,
        ) = Holding(
            name = name,
            symbol = symbol,
            assetType = type,
            quantity = quantity,
            avgBuyPrice = avg,
            currentPrice = current,
            sector = sector,
            updatedAt = now,
        )
    }
}
