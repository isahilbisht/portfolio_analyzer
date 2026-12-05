package com.sahil.portfolioanalyzer.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

/**
 * INR formatting using the Indian numbering system (lakh / crore grouping), for example
 * ₹12,34,567.89. `NumberFormat` is not thread-safe, so a new instance is made on each call.
 */
object CurrencyFormatter {

    private val indiaLocale: Locale = Locale("en", "IN")

    private const val LAKH = 1_00_000.0
    private const val CRORE = 1_00_00_000.0

    /** Full amount, for example ₹1,23,456.50. */
    fun format(amount: Double, fractionDigits: Int = 2): String {
        val formatter = NumberFormat.getCurrencyInstance(indiaLocale).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        return formatter.format(amount)
    }

    /** Short amount for headline numbers: ₹12.35 L, ₹1.20 Cr, or the full amount below one lakh. */
    fun formatCompact(amount: Double): String {
        val sign = if (amount < 0) "-" else ""
        val value = abs(amount)
        return when {
            value >= CRORE -> "$sign₹${String.format(indiaLocale, "%.2f", value / CRORE)} Cr"
            value >= LAKH -> "$sign₹${String.format(indiaLocale, "%.2f", value / LAKH)} L"
            else -> format(amount, fractionDigits = 0)
        }
    }

    /** Signed amount for profit and loss, for example +₹1,200.00 or -₹350.00. */
    fun formatSigned(amount: Double): String {
        val prefix = if (amount > 0) "+" else if (amount < 0) "-" else ""
        return prefix + format(abs(amount))
    }

    /** Percent with an explicit sign, for example +12.40% or -3.10%. */
    fun formatPercent(percent: Double, signed: Boolean = true): String {
        val pattern = if (signed) "%+.2f%%" else "%.2f%%"
        return String.format(indiaLocale, pattern, percent)
    }

    /** Quantity without trailing zeros: 10, 0.0125, 1,250.5. */
    fun formatQuantity(quantity: Double): String {
        val formatter = NumberFormat.getNumberInstance(indiaLocale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 6
        }
        return formatter.format(quantity)
    }
}
