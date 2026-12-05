package com.sahil.portfolioanalyzer.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/** Adds the Gemini API key header to every request when a key is configured. */
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (apiKey.isBlank()) return chain.proceed(request)
        return chain.proceed(
            request.newBuilder()
                .header(HEADER, apiKey)
                .build(),
        )
    }

    companion object {
        const val HEADER = "x-goog-api-key"
    }
}
