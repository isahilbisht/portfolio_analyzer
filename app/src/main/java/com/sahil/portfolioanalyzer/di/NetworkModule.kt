package com.sahil.portfolioanalyzer.di

import com.sahil.portfolioanalyzer.BuildConfig
import com.sahil.portfolioanalyzer.data.remote.ApiKeyInterceptor
import com.sahil.portfolioanalyzer.data.remote.GeminiApi
import com.sahil.portfolioanalyzer.data.remote.GeminiConfig
import com.sahil.portfolioanalyzer.data.remote.GeminiJson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TIMEOUT_SECONDS = 60L

    @Provides
    @Singleton
    fun provideJson(): Json = GeminiJson

    @Provides
    @Singleton
    fun provideGeminiConfig(): GeminiConfig = GeminiConfig(
        apiKey = BuildConfig.GEMINI_API_KEY,
        model = BuildConfig.GEMINI_MODEL.ifBlank { "gemini-2.5-flash" },
    )

    @Provides
    @Singleton
    fun provideOkHttpClient(config: GeminiConfig): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(TIMEOUT_SECONDS * 2, TimeUnit.SECONDS)
            .addInterceptor(ApiKeyInterceptor(config.apiKey))

        if (BuildConfig.DEBUG) {
            // BASIC logs the request line and status only: no base64 images, and the API key
            // header is redacted.
            builder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                    redactHeader(ApiKeyInterceptor.HEADER)
                },
            )
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(GeminiApi.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideGeminiApi(retrofit: Retrofit): GeminiApi = retrofit.create(GeminiApi::class.java)
}
