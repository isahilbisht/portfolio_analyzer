package com.sahil.portfolioanalyzer.data.repository

import com.sahil.portfolioanalyzer.data.local.InsightDao
import com.sahil.portfolioanalyzer.data.mapper.toDomain
import com.sahil.portfolioanalyzer.data.mapper.toDomainOrNull
import com.sahil.portfolioanalyzer.data.mapper.toEntity
import com.sahil.portfolioanalyzer.data.mapper.toPayload
import com.sahil.portfolioanalyzer.data.remote.GeminiApi
import com.sahil.portfolioanalyzer.data.remote.GeminiConfig
import com.sahil.portfolioanalyzer.data.remote.GeminiPrompts
import com.sahil.portfolioanalyzer.data.remote.GeminiResponseParser
import com.sahil.portfolioanalyzer.data.remote.ImageEncoder
import com.sahil.portfolioanalyzer.data.remote.dto.AiInsightDto
import com.sahil.portfolioanalyzer.data.remote.dto.ContentDto
import com.sahil.portfolioanalyzer.data.remote.dto.ExtractedHoldingDto
import com.sahil.portfolioanalyzer.data.remote.dto.GenerateContentRequest
import com.sahil.portfolioanalyzer.data.remote.dto.GenerationConfigDto
import com.sahil.portfolioanalyzer.data.remote.dto.InlineDataDto
import com.sahil.portfolioanalyzer.data.remote.dto.PartDto
import com.sahil.portfolioanalyzer.data.remote.dto.PortfolioSummaryPayload
import com.sahil.portfolioanalyzer.data.remote.toAppError
import com.sahil.portfolioanalyzer.di.IoDispatcher
import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.repository.AiRepository
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import com.sahil.portfolioanalyzer.util.map
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.time.Clock
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AiRepositoryImpl @Inject constructor(
    private val api: GeminiApi,
    private val config: GeminiConfig,
    private val parser: GeminiResponseParser,
    private val imageEncoder: ImageEncoder,
    private val insightDao: InsightDao,
    private val json: Json,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AiRepository {

    override val isConfigured: Boolean get() = config.isConfigured

    override suspend fun extractHoldings(imageUri: String): AppResult<List<ExtractedHolding>> =
        withContext(ioDispatcher) {
            if (!config.isConfigured) return@withContext AppResult.Error(AppError.MissingApiKey)

            val image = imageEncoder.encode(imageUri)
                ?: return@withContext AppResult.Error(AppError.ImageUnreadable)

            val request = GenerateContentRequest(
                contents = listOf(
                    ContentDto(
                        role = "user",
                        parts = listOf(
                            PartDto(inlineData = InlineDataDto(mimeType = image.mimeType, data = image.base64)),
                            PartDto(text = GeminiPrompts.EXTRACTION_PROMPT),
                        ),
                    ),
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.1,
                    responseMimeType = GeminiPrompts.JSON_MIME,
                    responseSchema = GeminiPrompts.EXTRACTION_SCHEMA,
                ),
            )

            safeCall {
                val response = api.generateContent(config.model, request)
                parser.parse(response, ListSerializer(ExtractedHoldingDto.serializer()))
                    .map { rows -> rows.mapNotNull { it.toDomainOrNull() } }
            }
        }

    override suspend fun generateInsights(summary: PortfolioSummary): AppResult<AiInsight> =
        withContext(ioDispatcher) {
            if (!config.isConfigured) return@withContext AppResult.Error(AppError.MissingApiKey)

            val summaryJson = json.encodeToString(PortfolioSummaryPayload.serializer(), summary.toPayload())
            val request = GenerateContentRequest(
                systemInstruction = ContentDto(parts = listOf(PartDto(text = GeminiPrompts.INSIGHTS_SYSTEM_INSTRUCTION))),
                contents = listOf(
                    ContentDto(role = "user", parts = listOf(PartDto(text = GeminiPrompts.insightsPrompt(summaryJson)))),
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.4,
                    responseMimeType = GeminiPrompts.JSON_MIME,
                    responseSchema = GeminiPrompts.INSIGHTS_SCHEMA,
                ),
            )

            safeCall {
                val response = api.generateContent(config.model, request)
                when (val parsed = parser.parse(response, AiInsightDto.serializer())) {
                    is AppResult.Error -> parsed
                    is AppResult.Success -> {
                        val dto = parsed.data
                        if (dto.overallAssessment.isBlank()) {
                            AppResult.Error(AppError.MalformedResponse("Missing overallAssessment"))
                        } else {
                            val insight = dto.toDomain(generatedAt = clock.millis())
                            insightDao.upsert(insight.toEntity())
                            AppResult.Success(insight)
                        }
                    }
                }
            }
        }

    override fun observeLatestInsight(): Flow<AiInsight?> =
        insightDao.observeLatest()
            .map { it?.toDomain() }
            .flowOn(ioDispatcher)

    private inline fun <T> safeCall(block: () -> AppResult<T>): AppResult<T> = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Error(e.toAppError())
    }
}
