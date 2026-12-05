package com.sahil.portfolioanalyzer.domain.model

/** The user's appearance preference. SYSTEM follows the device's dark-theme setting. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    /** Resolves this preference against the device setting. */
    fun isDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        /** The app's default when nothing is stored: dark is the brand's hero look. */
        val DEFAULT = DARK

        /** Lenient parser for stored values; unknown or missing values give [DEFAULT]. */
        fun fromStorage(raw: String?): ThemeMode = entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}
