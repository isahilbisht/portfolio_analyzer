package com.sahil.portfolioanalyzer.testutil

import app.cash.turbine.ReceiveTurbine
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

val FIXED_INSTANT: Instant = Instant.parse("2025-12-04T10:00:00Z")
val fixedClock: Clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC)

/**
 * Builds a holding with quantity 1, so [currentValue] and [investedValue] are the prices.
 */
fun holding(
    name: String,
    currentValue: Double,
    investedValue: Double = currentValue,
    type: AssetType = AssetType.EQUITY,
    sector: String? = null,
    id: Long = 0,
    symbol: String? = null,
): Holding = Holding(
    id = id,
    name = name,
    symbol = symbol,
    assetType = type,
    quantity = 1.0,
    avgBuyPrice = investedValue,
    currentPrice = currentValue,
    sector = sector,
    updatedAt = FIXED_INSTANT.toEpochMilli(),
)

/** Skips intermediate StateFlow emissions until one matches [predicate]. */
suspend fun <T> ReceiveTurbine<T>.awaitItemMatching(predicate: (T) -> Boolean): T {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}
