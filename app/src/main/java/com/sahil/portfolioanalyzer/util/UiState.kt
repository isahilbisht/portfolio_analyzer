package com.sahil.portfolioanalyzer.util

/**
 * Generic load state for content-driven screens. Screens wrap it in their own state class
 * when they need extra fields (for example transient flags or form input).
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
}

/** Fallback message for unexpected exceptions that escape a flow. */
fun Throwable.toUserMessage(): String = when (this) {
    is java.io.IOException -> AppError.Storage(message).userMessage
    else -> AppError.Unknown(message).userMessage
}
