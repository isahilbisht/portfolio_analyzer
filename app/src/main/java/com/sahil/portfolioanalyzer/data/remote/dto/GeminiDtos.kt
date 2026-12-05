package com.sahil.portfolioanalyzer.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Request ----------

@Serializable
data class GenerateContentRequest(
    val contents: List<ContentDto>,
    val systemInstruction: ContentDto? = null,
    val generationConfig: GenerationConfigDto? = null,
)

@Serializable
data class ContentDto(
    val role: String? = null,
    val parts: List<PartDto> = emptyList(),
)

@Serializable
data class PartDto(
    val text: String? = null,
    @SerialName("inline_data") val inlineData: InlineDataDto? = null,
    /** Set by "thinking" models on reasoning parts, which are not part of the answer. */
    val thought: Boolean? = null,
)

@Serializable
data class InlineDataDto(
    @SerialName("mime_type") val mimeType: String,
    val data: String,
)

@Serializable
data class GenerationConfigDto(
    val temperature: Double? = null,
    val responseMimeType: String? = null,
    val responseSchema: SchemaDto? = null,
)

/** Subset of the OpenAPI schema object that Gemini accepts for structured output. */
@Serializable
data class SchemaDto(
    val type: String,
    val description: String? = null,
    val nullable: Boolean? = null,
    @SerialName("enum") val enumValues: List<String>? = null,
    val items: SchemaDto? = null,
    val properties: Map<String, SchemaDto>? = null,
    val required: List<String>? = null,
    val propertyOrdering: List<String>? = null,
)

// ---------- Response ----------

@Serializable
data class GenerateContentResponse(
    val candidates: List<CandidateDto>? = null,
    val promptFeedback: PromptFeedbackDto? = null,
)

@Serializable
data class CandidateDto(
    val content: ContentDto? = null,
    val finishReason: String? = null,
)

@Serializable
data class PromptFeedbackDto(
    val blockReason: String? = null,
)

// ---------- Structured payloads ----------

/** One row of the screenshot-extraction response. */
@Serializable
data class ExtractedHoldingDto(
    val name: String? = null,
    val symbol: String? = null,
    val assetType: String? = null,
    val quantity: Double? = null,
    val avgBuyPrice: Double? = null,
    val currentPrice: Double? = null,
    val sector: String? = null,
)

/** The insights response. */
@Serializable
data class AiInsightDto(
    val overallAssessment: String = "",
    val strengths: List<String> = emptyList(),
    val concerns: List<String> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val riskLevel: String = "MEDIUM",
)

/** Anonymised portfolio summary sent for insights: percentages and totals only. */
@Serializable
data class PortfolioSummaryPayload(
    val currency: String = "INR",
    val holdingCount: Int,
    val totalInvested: Double,
    val totalCurrentValue: Double,
    val totalPnlPercent: Double,
    val diversificationScore: Int,
    val allocationByAssetType: List<AllocationPayload>,
    val allocationBySector: List<AllocationPayload>,
    val topHoldings: List<TopHoldingPayload>,
    val riskFlags: List<String>,
)

@Serializable
data class AllocationPayload(
    val label: String,
    val percent: Double,
)

@Serializable
data class TopHoldingPayload(
    val instrument: String,
    val assetType: String,
    val sector: String,
    val weightPercent: Double,
    val pnlPercent: Double,
)
