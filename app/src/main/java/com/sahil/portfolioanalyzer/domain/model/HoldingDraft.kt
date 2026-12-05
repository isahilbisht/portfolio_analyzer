package com.sahil.portfolioanalyzer.domain.model

/**
 * Raw user input for a holding, before validation. Numbers are kept as text so validation can
 * tell "missing" apart from "not a number".
 *
 * @property id 0 for a new holding, otherwise the id of the holding being edited.
 */
data class HoldingDraft(
    val id: Long = 0,
    val name: String = "",
    val symbol: String = "",
    val assetType: AssetType = AssetType.EQUITY,
    val quantity: String = "",
    val avgBuyPrice: String = "",
    val currentPrice: String = "",
    val sector: String = "",
)

enum class HoldingField { NAME, SYMBOL, QUANTITY, AVG_BUY_PRICE, CURRENT_PRICE, SECTOR }

enum class ValidationError { REQUIRED, NOT_A_NUMBER, MUST_BE_POSITIVE, MUST_NOT_BE_NEGATIVE, TOO_LONG }
