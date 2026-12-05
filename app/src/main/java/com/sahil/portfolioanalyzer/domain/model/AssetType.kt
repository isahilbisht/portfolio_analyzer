package com.sahil.portfolioanalyzer.domain.model

enum class AssetType(val displayName: String) {
    EQUITY("Equity"),
    MUTUAL_FUND("Mutual Fund"),
    ETF("ETF"),
    GOLD("Gold"),
    BOND("Bond"),
    CRYPTO("Crypto"),
    CASH("Cash"),
    OTHER("Other");

    companion object {
        /**
         * Lenient parser for values coming from the database or the AI. Accepts enum names,
         * display names and common synonyms, and falls back to [OTHER].
         */
        fun fromRaw(raw: String?): AssetType {
            val normalized = raw?.trim()?.uppercase()?.replace(Regex("[\\s-]+"), "_")
                ?: return OTHER
            entries.firstOrNull { it.name == normalized }?.let { return it }
            return when (normalized) {
                "STOCK", "STOCKS", "SHARE", "SHARES", "EQUITIES" -> EQUITY
                "MF", "MUTUALFUND", "MUTUAL_FUNDS", "FUND", "INDEX_FUND" -> MUTUAL_FUND
                "ETFS" -> ETF
                "SGB", "GOLD_BOND", "DIGITAL_GOLD" -> GOLD
                "BONDS", "DEBT", "FD", "FIXED_DEPOSIT", "GSEC", "G_SEC" -> BOND
                "CRYPTOCURRENCY", "BTC", "ETH" -> CRYPTO
                "SAVINGS", "LIQUID_CASH" -> CASH
                else -> OTHER
            }
        }
    }
}
