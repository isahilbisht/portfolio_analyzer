package com.sahil.portfolioanalyzer.domain.model

import java.util.Locale

/** A rule-based warning about portfolio construction. */
sealed interface RiskFlag {
    val severity: Severity
    val title: String
    val detail: String

    enum class Severity { LOW, MEDIUM, HIGH }

    /** A single holding is more than 20% of the portfolio. */
    data class HoldingConcentration(val holdingName: String, val percent: Double) : RiskFlag {
        override val severity = if (percent >= 35.0) Severity.HIGH else Severity.MEDIUM
        override val title = "$holdingName is ${percent.pct()} of your portfolio"
        override val detail =
            "A single position above 20% means one bad result can hurt the whole portfolio."
    }

    /** A single sector is more than 40% of the portfolio. */
    data class SectorConcentration(val sector: String, val percent: Double) : RiskFlag {
        override val severity = if (percent >= 60.0) Severity.HIGH else Severity.MEDIUM
        override val title = "$sector sector is ${percent.pct()} of your portfolio"
        override val detail =
            "Heavy exposure to one sector makes returns depend on a single part of the economy."
    }

    /** Crypto is more than 10% of the portfolio. */
    data class HighCryptoExposure(val percent: Double) : RiskFlag {
        override val severity = if (percent >= 25.0) Severity.HIGH else Severity.MEDIUM
        override val title = "Crypto is ${percent.pct()} of your portfolio"
        override val detail =
            "Crypto is highly volatile; many planners suggest keeping it under 5–10%."
    }

    /** Fewer than five holdings. */
    data class TooFewHoldings(val count: Int) : RiskFlag {
        override val severity = Severity.MEDIUM
        override val title = "Only $count holding${if (count == 1) "" else "s"}"
        override val detail =
            "With fewer than 5 holdings, a single position can move the whole portfolio."
    }

    /** No bond or debt-fund allocation. */
    data object NoDebtAllocation : RiskFlag {
        override val severity = Severity.LOW
        override val title = "No debt or bond allocation"
        override val detail =
            "Debt funds, bonds or deposits can cushion equity drawdowns and fund short-term goals."
    }
}

private fun Double.pct(): String = String.format(Locale.US, "%.1f%%", this)
