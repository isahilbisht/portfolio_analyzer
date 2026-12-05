package com.sahil.portfolioanalyzer.util

/**
 * Every failure the app can show to the user. Each error owns a friendly [userMessage] so the
 * UI never has to show a stack trace or a raw exception message.
 */
sealed interface AppError {
    val userMessage: String

    /** GEMINI_API_KEY is missing from local.properties. */
    data object MissingApiKey : AppError {
        override val userMessage =
            "AI features are disabled: add GEMINI_API_KEY to local.properties and rebuild the app."
    }

    data object NoHoldings : AppError {
        override val userMessage = "Add at least one holding before generating insights."
    }

    data object Network : AppError {
        override val userMessage = "No internet connection. Check your network and try again."
    }

    data object Timeout : AppError {
        override val userMessage = "The AI took too long to respond. Please try again."
    }

    data class Http(val code: Int) : AppError {
        override val userMessage: String = when (code) {
            400 -> "Gemini rejected the request (400). Check that GEMINI_MODEL is a valid model " +
                "and that the image is a normal screenshot."
            401, 403 -> "Gemini refused the API key ($code). Check GEMINI_API_KEY in local.properties."
            404 -> "The Gemini model was not found (404). Check GEMINI_MODEL in local.properties."
            429 -> "Gemini rate limit reached (429). Wait a minute and try again."
            in 500..599 -> "Gemini is temporarily unavailable ($code). Please try again shortly."
            else -> "Gemini returned an unexpected error ($code). Please try again."
        }
    }

    data class SafetyBlocked(val reason: String?) : AppError {
        override val userMessage =
            "The AI declined to process this request" +
                (reason?.let { " ($it)" } ?: "") + ". Try a different screenshot."
    }

    data object EmptyResponse : AppError {
        override val userMessage = "The AI returned an empty answer. Please try again."
    }

    data class MalformedResponse(val detail: String) : AppError {
        override val userMessage = "The AI response could not be understood. Please try again."
    }

    data object ImageUnreadable : AppError {
        override val userMessage = "That image could not be read. Pick a different screenshot."
    }

    data class Storage(val detail: String?) : AppError {
        override val userMessage = "Could not save to the on-device database. Please try again."
    }

    data class Unknown(val detail: String?) : AppError {
        override val userMessage = "Something went wrong. Please try again."
    }
}
