package com.sahil.portfolioanalyzer.domain.model

/**
 * One position in the portfolio. Prices are per unit, in INR.
 *
 * Money is stored as [Double] for simplicity. A production ledger would use `BigDecimal` or
 * integer paise, but for analytics on a personal portfolio the rounding error is negligible.
 *
 * @property updatedAt epoch milliseconds of the last change.
 */
data class Holding(
    val id: Long = 0,
    val name: String,
    val symbol: String?,
    val assetType: AssetType,
    val quantity: Double,
    val avgBuyPrice: Double,
    val currentPrice: Double,
    val sector: String?,
    val updatedAt: Long,
) {
    val investedValue: Double get() = quantity * avgBuyPrice
    val currentValue: Double get() = quantity * currentPrice
    val pnl: Double get() = currentValue - investedValue

    /** Profit or loss as a percentage of the invested amount; 0 when nothing was invested. */
    val pnlPercent: Double get() = if (investedValue > 0.0) pnl / investedValue * 100.0 else 0.0

    /** Ticker when available, otherwise the name. */
    val displayLabel: String get() = symbol?.takeIf { it.isNotBlank() } ?: name
}
