package com.sahil.portfolioanalyzer.data.remote

import com.sahil.portfolioanalyzer.data.remote.dto.AiInsightDto
import com.sahil.portfolioanalyzer.data.remote.dto.CandidateDto
import com.sahil.portfolioanalyzer.data.remote.dto.ContentDto
import com.sahil.portfolioanalyzer.data.remote.dto.ExtractedHoldingDto
import com.sahil.portfolioanalyzer.data.remote.dto.GenerateContentResponse
import com.sahil.portfolioanalyzer.data.remote.dto.PartDto
import com.sahil.portfolioanalyzer.data.remote.dto.PromptFeedbackDto
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiResponseParserTest {

    private val parser = GeminiResponseParser(GeminiJson)
    private val holdingsSerializer = ListSerializer(ExtractedHoldingDto.serializer())

    private fun responseWithText(vararg texts: String, finishReason: String? = "STOP") = GenerateContentResponse(
        candidates = listOf(
            CandidateDto(
                content = ContentDto(role = "model", parts = texts.map { PartDto(text = it) }),
                finishReason = finishReason,
            ),
        ),
    )

    private val validJson = """
        [
          {"name": "Infosys", "symbol": "INFY", "assetType": "EQUITY", "quantity": 15,
           "avgBuyPrice": 1450.2, "currentPrice": 1610.0, "sector": "Information Technology"},
          {"name": "HDFC Bank", "symbol": null, "assetType": "EQUITY", "quantity": 20,
           "avgBuyPrice": null, "currentPrice": 1985.5, "sector": null}
        ]
    """.trimIndent()

    @Test
    fun `parses a valid JSON array`() {
        val result = parser.parse(responseWithText(validJson), holdingsSerializer)

        assertTrue(result is AppResult.Success)
        val rows = (result as AppResult.Success).data
        assertEquals(2, rows.size)
        assertEquals("INFY", rows[0].symbol)
        assertEquals(15.0, rows[0].quantity!!, 0.0)
        assertNull(rows[1].avgBuyPrice)
        assertNull(rows[1].symbol)
    }

    @Test
    fun `parses JSON wrapped in a markdown fence`() {
        val fenced = "```json\n$validJson\n```"
        val result = parser.parse(responseWithText(fenced), holdingsSerializer)
        assertEquals(2, (result as AppResult.Success).data.size)
    }

    @Test
    fun `parses fenced JSON surrounded by prose`() {
        val text = "Here are the holdings I found:\n```\n$validJson\n```\nLet me know if you need more."
        val result = parser.parse(responseWithText(text), holdingsSerializer)
        assertEquals(2, (result as AppResult.Success).data.size)
    }

    @Test
    fun `joins text split across multiple parts and skips thought parts`() {
        val response = GenerateContentResponse(
            candidates = listOf(
                CandidateDto(
                    content = ContentDto(
                        parts = listOf(
                            PartDto(text = "thinking about the image…", thought = true),
                            PartDto(text = validJson.substring(0, 40)),
                            PartDto(text = validJson.substring(40)),
                        ),
                    ),
                ),
            ),
        )
        val result = parser.parse(response, holdingsSerializer)
        assertEquals(2, (result as AppResult.Success).data.size)
    }
    @Test
    fun `parses an insights object`() {
        val json = """
            {"overallAssessment": "Growth tilted.", "strengths": ["Large caps"],
             "concerns": ["Crypto"], "suggestions": ["Rebalance"], "riskLevel": "HIGH"}
        """.trimIndent()
        val result = parser.parse(responseWithText(json), AiInsightDto.serializer())
        val dto = (result as AppResult.Success).data
        assertEquals("HIGH", dto.riskLevel)
        assertEquals(listOf("Large caps"), dto.strengths)
    }

    @Test
    fun `malformed JSON returns MalformedResponse`() {
        val result = parser.parse(responseWithText("[{\"name\": \"Infosys\", \"quantity\": }"), holdingsSerializer)
        assertTrue((result as AppResult.Error).error is AppError.MalformedResponse)
    }

    @Test
    fun `plain prose without JSON returns MalformedResponse`() {
        val result = parser.parse(responseWithText("I could not read this image."), holdingsSerializer)
        assertTrue((result as AppResult.Error).error is AppError.MalformedResponse)
    }

    @Test
    fun `empty candidates returns EmptyResponse`() {
        val result = parser.parse(GenerateContentResponse(candidates = emptyList()), holdingsSerializer)
        assertEquals(AppResult.Error(AppError.EmptyResponse), result)
    }

    @Test
    fun `missing candidates returns EmptyResponse`() {
        val result = parser.parse(GenerateContentResponse(candidates = null), holdingsSerializer)
        assertEquals(AppResult.Error(AppError.EmptyResponse), result)
    }

    @Test
    fun `blank text returns EmptyResponse`() {
        val result = parser.parse(responseWithText("   "), holdingsSerializer)
        assertEquals(AppResult.Error(AppError.EmptyResponse), result)
    }

    @Test
    fun `blocked prompt returns SafetyBlocked with the reason`() {
        val response = GenerateContentResponse(promptFeedback = PromptFeedbackDto(blockReason = "SAFETY"))
        val result = parser.parse(response, holdingsSerializer)
        assertEquals(AppResult.Error(AppError.SafetyBlocked("SAFETY")), result)
    }

    @Test
    fun `candidate stopped for safety returns SafetyBlocked`() {
        val result = parser.parse(responseWithText("", finishReason = "PROHIBITED_CONTENT"), holdingsSerializer)
        assertEquals(AppResult.Error(AppError.SafetyBlocked("PROHIBITED_CONTENT")), result)
    }

    @Test
    fun `truncated empty answer returns MalformedResponse`() {
        val result = parser.parse(responseWithText("", finishReason = "MAX_TOKENS"), holdingsSerializer)
        assertTrue((result as AppResult.Error).error is AppError.MalformedResponse)
    }

    @Test
    fun `cleanJson strips fences and surrounding text`() {
        assertEquals("{\"a\":1}", GeminiResponseParser.cleanJson("```json\n{\"a\":1}\n```"))
        assertEquals("[1,2]", GeminiResponseParser.cleanJson("Result: [1,2] done"))
        assertEquals("no json here", GeminiResponseParser.cleanJson("  no json here  "))
    }

    @Test
    fun `decodes a real-world style Gemini response body`() {
        val body = """
            {
              "candidates": [{
                "content": {"parts": [{"text": "[{\"name\":\"TCS\",\"assetType\":\"EQUITY\",\"quantity\":5,\"avgBuyPrice\":3650,\"currentPrice\":3420}]"}], "role": "model"},
                "finishReason": "STOP",
                "safetyRatings": [{"category": "HARM_CATEGORY_HARASSMENT", "probability": "NEGLIGIBLE"}]
              }],
              "usageMetadata": {"promptTokenCount": 1290, "candidatesTokenCount": 40},
              "modelVersion": "gemini-2.5-flash"
            }
        """.trimIndent()
        val response = GeminiJson.decodeFromString(GenerateContentResponse.serializer(), body)
        val rows = (parser.parse(response, holdingsSerializer) as AppResult.Success).data
        assertEquals("TCS", rows.single().name)
        assertEquals(3420.0, rows.single().currentPrice!!, 0.0)
    }
}
