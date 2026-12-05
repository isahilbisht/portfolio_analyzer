package com.sahil.portfolioanalyzer.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sahil.portfolioanalyzer.ui.components.LocalSharedTransitionScope
import com.sahil.portfolioanalyzer.ui.components.NeoBottomBar
import com.sahil.portfolioanalyzer.ui.components.NeoNavItem
import com.sahil.portfolioanalyzer.ui.navigation.AppNavHost
import com.sahil.portfolioanalyzer.ui.navigation.TopLevelDestination
import com.sahil.portfolioanalyzer.ui.navigation.navigateToTopLevel
import com.sahil.portfolioanalyzer.ui.theme.AppTheme

/**
 * App shell: the nav host inside a SharedTransitionLayout, above the NeoPOP bottom bar. The bar
 * hides on full-screen flows (add/edit, import). Each screen draws its own AppBackground and
 * handles the status-bar inset; the bar handles the navigation-bar inset.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PortfolioApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val tabs = TopLevelDestination.entries
    val selectedTab = tabs.indexOfFirst { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true
    }
    val navItems = remember { tabs.map { NeoNavItem(it.label, it.icon) } }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background),
    ) {
        SharedTransitionLayout(Modifier.weight(1f)) {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                AppNavHost(navController = navController, modifier = Modifier.fillMaxSize())
            }
        }
        AnimatedVisibility(visible = selectedTab >= 0, enter = expandVertically(), exit = shrinkVertically()) {
            NeoBottomBar(
                items = navItems,
                selectedIndex = selectedTab,
                onSelect = { index -> navController.navigateToTopLevel(tabs[index]) },
            )
        }
    }
}
