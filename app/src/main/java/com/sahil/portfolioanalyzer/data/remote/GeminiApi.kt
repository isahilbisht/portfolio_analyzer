package com.sahil.portfolioanalyzer.data.remote

import com.sahil.portfolioanalyzer.data.remote.dto.GenerateContentRequest
import com.sahil.portfolioanalyzer.data.remote.dto.GenerateContentResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Gemini REST API. The API key is added as the `x-goog-api-key` header by
 * [ApiKeyInterceptor], so it never appears in a URL or a log line.
 */
interface GeminiApi {

    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Body request: GenerateContentRequest,
    ): GenerateContentResponse

    companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/"
    }
}
