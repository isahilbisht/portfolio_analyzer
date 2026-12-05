package com.sahil.portfolioanalyzer.data.remote

import com.sahil.portfolioanalyzer.data.remote.dto.SchemaDto
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.RiskLevel

/** Prompts and response schemas for the two Gemini calls. */
object GeminiPrompts {

    const val JSON_MIME = "application/json"

    val EXTRACTION_PROMPT = """
        You are a precise data-extraction engine. The image is a screenshot of a holdings or
        portfolio screen from an Indian investment app such as Zerodha Kite, Groww, Upstox or
        INDmoney. Extract every individual holding that is visible.

        For each holding return:
        - name: instrument name exactly as shown (for example "Reliance Industries" or
          "Parag Parikh Flexi Cap Fund").
        - symbol: NSE/BSE ticker if visible (for example RELIANCE, INFY, GOLDBEES), otherwise null.
        - assetType: one of ${AssetType.entries.joinToString { it.name }}. Mutual funds and index
          funds are MUTUAL_FUND, gold ETFs and sovereign gold bonds are GOLD, other exchange-traded
          funds are ETF, listed shares are EQUITY.
        - quantity: number of shares or units held.
        - avgBuyPrice: average buy price (or average NAV) per unit, in INR.
        - currentPrice: last traded price (LTP) or current NAV per unit, in INR.
        - sector: the business sector if it is obvious (for example "Information Technology",
          "Financial Services", "Energy"), otherwise null.

        Rules:
        - Write numbers as plain JSON numbers without currency symbols or digit grouping:
          ₹1,23,456.50 becomes 123456.5.
        - If a number is not visible, use null. Never invent, estimate or guess a missing number.
          The only allowed arithmetic is a per-unit price from visible totals, when quantity is
          visible: price = value / quantity.
        - Ignore portfolio totals, day P&L summary rows, watchlists, ads, tabs and other UI.
        - If no holdings are visible, return an empty array [].
    """.trimIndent()

    val EXTRACTION_SCHEMA = SchemaDto(
        type = "ARRAY",
        items = SchemaDto(
            type = "OBJECT",
            properties = mapOf(
                "name" to SchemaDto(type = "STRING"),
                "symbol" to SchemaDto(type = "STRING", nullable = true),
                "assetType" to SchemaDto(type = "STRING", enumValues = AssetType.entries.map { it.name }),
                "quantity" to SchemaDto(type = "NUMBER", nullable = true),
                "avgBuyPrice" to SchemaDto(type = "NUMBER", nullable = true),
                "currentPrice" to SchemaDto(type = "NUMBER", nullable = true),
                "sector" to SchemaDto(type = "STRING", nullable = true),
            ),
            required = listOf("name", "assetType"),
            propertyOrdering = listOf(
                "name", "symbol", "assetType", "quantity", "avgBuyPrice", "currentPrice", "sector",
            ),
        ),
    )

    val INSIGHTS_SYSTEM_INSTRUCTION = """
        You are an educational portfolio-analysis assistant for Indian retail investors.
        You explain portfolio construction (diversification, concentration, asset allocation,
        volatility, liquidity) in plain English. You never recommend buying or selling a
        specific security, never promise returns, and never claim to be a financial adviser.
    """.trimIndent()

    fun insightsPrompt(summaryJson: String): String = """
        Below is an anonymised JSON summary of a portfolio. Amounts are in INR, percentages are
        0–100, and diversificationScore is 0–100 (100 × (1 − Herfindahl-Hirschman Index of
        holding weights)). riskFlags were computed by rules on the device.

        $summaryJson

        Return JSON with:
        - overallAssessment: 2–3 sentences on how the portfolio is built.
        - strengths: 2–4 short bullets.
        - concerns: 2–4 short bullets.
        - suggestions: 2–5 short, general, educational suggestions (for example rebalancing
          principles, an emergency fund, debt allocation, SIP discipline, a cap on crypto).
        - riskLevel: one of ${RiskLevel.entries.joinToString { it.name }}.
        Keep every bullet under 30 words. Do not repeat numbers without interpreting them.
    """.trimIndent()

    val INSIGHTS_SCHEMA = SchemaDto(
        type = "OBJECT",
        properties = mapOf(
            "overallAssessment" to SchemaDto(type = "STRING"),
            "strengths" to SchemaDto(type = "ARRAY", items = SchemaDto(type = "STRING")),
            "concerns" to SchemaDto(type = "ARRAY", items = SchemaDto(type = "STRING")),
            "suggestions" to SchemaDto(type = "ARRAY", items = SchemaDto(type = "STRING")),
            "riskLevel" to SchemaDto(type = "STRING", enumValues = RiskLevel.entries.map { it.name }),
        ),
        required = listOf("overallAssessment", "strengths", "concerns", "suggestions", "riskLevel"),
        propertyOrdering = listOf("overallAssessment", "strengths", "concerns", "suggestions", "riskLevel"),
    )
}
