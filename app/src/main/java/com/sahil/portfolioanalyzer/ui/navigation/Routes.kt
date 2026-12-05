package com.sahil.portfolioanalyzer.ui.navigation

import kotlinx.serialization.Serializable

// Type-safe Navigation Compose destinations.

@Serializable
data object DashboardRoute

@Serializable
data object HoldingsRoute

@Serializable
data object InsightsRoute

/** @property holdingId id of the holding to edit, or [NEW_HOLDING] to add a new one. */
@Serializable
data class AddEditHoldingRoute(val holdingId: Long = NEW_HOLDING) {
    companion object {
        const val NEW_HOLDING = -1L
    }
}

@Serializable
data object ImportScreenshotRoute
