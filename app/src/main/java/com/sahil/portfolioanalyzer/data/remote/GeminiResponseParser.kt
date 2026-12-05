package com.sahil.portfolioanalyzer.data.remote

import com.sahil.portfolioanalyzer.data.remote.dto.GenerateContentResponse
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.AppResult
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * Turns a raw Gemini response into a typed value. It handles:
 * - prompts blocked by safety filters (`promptFeedback.blockReason`)
 * - empty `candidates`
 * - candidates stopped for safety, recitation or other policy reasons
 * - answers wrapped in markdown code fences, or with extra prose around the JSON
 * - malformed or truncated JSON
 */
class GeminiResponseParser @Inject constructor(
    private val json: Json,
) {

    fun <T> parse(response: GenerateContentResponse, deserializer: DeserializationStrategy<T>): AppResult<T> {
        val text = when (val extracted = extractText(response)) {
            is AppResult.Success -> extracted.data
            is AppResult.Error -> return extracted
        }
        return decode(text, deserializer)
    }

    /** Returns the answer text from the first candidate, skipping "thought" parts. */
    fun extractText(response: GenerateContentResponse): AppResult<String> {
        response.promptFeedback?.blockReason?.let {
            return AppResult.Error(AppError.SafetyBlocked(it))
        }
        val candidate = response.candidates?.firstOrNull()
            ?: return AppResult.Error(AppError.EmptyResponse)

        val finishReason = candidate.finishReason
        if (finishReason != null && finishReason in BLOCKING_FINISH_REASONS) {
            return AppResult.Error(AppError.SafetyBlocked(finishReason))
        }

        val text = candidate.content?.parts.orEmpty()
            .filter { it.thought != true }
            .mapNotNull { it.text }
            .joinToString(separator = "")
            .trim()

        if (text.isEmpty()) {
            return if (finishReason == "MAX_TOKENS") {
                AppResult.Error(AppError.MalformedResponse("Response truncated (MAX_TOKENS)"))
            } else {
                AppResult.Error(AppError.EmptyResponse)
            }
        }
        return AppResult.Success(text)
    }

    fun <T> decode(text: String, deserializer: DeserializationStrategy<T>): AppResult<T> {
        val cleaned = cleanJson(text)
        if (cleaned.isEmpty()) return AppResult.Error(AppError.EmptyResponse)
        return try {
            AppResult.Success(json.decodeFromString(deserializer, cleaned))
        } catch (e: SerializationException) {
            AppResult.Error(AppError.MalformedResponse(e.message ?: "Invalid JSON"))
        } catch (e: IllegalArgumentException) {
            AppResult.Error(AppError.MalformedResponse(e.message ?: "Invalid JSON"))
        }
    }

    companion object {
        private val FENCE_REGEX = Regex("```(?:json|JSON)?\\s*([\\s\\S]*?)\\s*```")

        private val BLOCKING_FINISH_REASONS = setOf(
            "SAFETY",
            "RECITATION",
            "BLOCKLIST",
            "PROHIBITED_CONTENT",
            "SPII",
            "IMAGE_SAFETY",
        )

        /**
         * Removes markdown fences and any prose before or after the JSON value.
         * "Here you go: ```json [..] ```" becomes "[..]".
         */
        fun cleanJson(text: String): String {
            val unfenced = FENCE_REGEX.find(text)?.groupValues?.get(1) ?: text
            val trimmed = unfenced.trim()
            val start = trimmed.indexOfFirst { it == '{' || it == '[' }
            if (start < 0) return trimmed
            val closing = if (trimmed[start] == '{') '}' else ']'
            val end = trimmed.lastIndexOf(closing)
            return if (end > start) trimmed.substring(start, end + 1) else trimmed.substring(start)
        }
    }
}
