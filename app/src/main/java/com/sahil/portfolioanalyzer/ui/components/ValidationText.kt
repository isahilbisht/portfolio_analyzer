package com.sahil.portfolioanalyzer.ui.components

import com.sahil.portfolioanalyzer.domain.model.ValidationError

/** Text shown under a form field for each validation error. */
fun ValidationError.message(): String = when (this) {
    ValidationError.REQUIRED -> "Required"
    ValidationError.NOT_A_NUMBER -> "Enter a valid number"
    ValidationError.MUST_BE_POSITIVE -> "Must be greater than 0"
    ValidationError.MUST_NOT_BE_NEGATIVE -> "Cannot be negative"
    ValidationError.TOO_LONG -> "Too long"
}
