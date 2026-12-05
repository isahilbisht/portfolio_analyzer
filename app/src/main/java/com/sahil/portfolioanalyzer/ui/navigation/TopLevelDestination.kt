package com.sahil.portfolioanalyzer.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.reflect.KClass

/** The three bottom-navigation tabs. Icons are outlined, as the NeoPOP bar specifies. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val label: String,
    val icon: ImageVector,
) {
    DASHBOARD(DashboardRoute, DashboardRoute::class, "Dashboard", Icons.Outlined.Dashboard),
    HOLDINGS(HoldingsRoute, HoldingsRoute::class, "Holdings", Icons.Outlined.AccountBalanceWallet),
    INSIGHTS(InsightsRoute, InsightsRoute::class, "Insights", Icons.Outlined.AutoAwesome),
}
