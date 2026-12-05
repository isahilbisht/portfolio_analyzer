package com.sahil.portfolioanalyzer.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sahil.portfolioanalyzer.ui.components.LocalNavAnimatedVisibilityScope
import com.sahil.portfolioanalyzer.ui.feature.addholding.AddEditHoldingScreen
import com.sahil.portfolioanalyzer.ui.feature.dashboard.DashboardScreen
import com.sahil.portfolioanalyzer.ui.feature.holdings.HoldingsScreen
import com.sahil.portfolioanalyzer.ui.feature.importscreenshot.ImportScreenshotScreen
import com.sahil.portfolioanalyzer.ui.feature.insights.InsightsScreen

/**
 * Tabs use fade-through with a 0.96 → 1 scale; pushed screens (add/edit, import) use a
 * shared-axis X slide. Each destination provides its AnimatedVisibilityScope for shared elements.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = DashboardRoute,
        modifier = modifier,
        enterTransition = { fadeThroughIn() },
        exitTransition = { fadeThroughOut() },
        popEnterTransition = { fadeThroughIn() },
        popExitTransition = { fadeThroughOut() },
    ) {
        composable<DashboardRoute> {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                DashboardScreen(
                    onAddHolding = { navController.navigate(AddEditHoldingRoute()) },
                    onImportScreenshot = { navController.navigate(ImportScreenshotRoute) },
                    onHoldingClick = { id -> navController.navigate(AddEditHoldingRoute(id)) },
                    onSeeAllHoldings = { navController.navigateToTopLevel(TopLevelDestination.HOLDINGS) },
                    onOpenInsights = { navController.navigateToTopLevel(TopLevelDestination.INSIGHTS) },
                )
            }
        }
        composable<HoldingsRoute> {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                HoldingsScreen(
                    onAddManually = { navController.navigate(AddEditHoldingRoute()) },
                    onImportScreenshot = { navController.navigate(ImportScreenshotRoute) },
                    onHoldingClick = { id -> navController.navigate(AddEditHoldingRoute(id)) },
                )
            }
        }
        composable<InsightsRoute> {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                InsightsScreen(
                    onAddHoldings = { navController.navigateToTopLevel(TopLevelDestination.HOLDINGS) },
                )
            }
        }
        composable<AddEditHoldingRoute>(
            enterTransition = { sharedAxisIn(forward = true) },
            exitTransition = { sharedAxisOut(forward = true) },
            popEnterTransition = { sharedAxisIn(forward = false) },
            popExitTransition = { sharedAxisOut(forward = false) },
        ) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                AddEditHoldingScreen(onBack = { navController.popBackStack() })
            }
        }
        composable<ImportScreenshotRoute>(
            enterTransition = { sharedAxisIn(forward = true) },
            exitTransition = { sharedAxisOut(forward = true) },
            popEnterTransition = { sharedAxisIn(forward = false) },
            popExitTransition = { sharedAxisOut(forward = false) },
        ) {
            CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                ImportScreenshotScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack()
                        navController.navigateToTopLevel(TopLevelDestination.HOLDINGS)
                    },
                )
            }
        }
    }
}

/** Switches tabs while keeping one copy of each tab and restoring its state. */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private const val ENTER_MS = 300
private const val EXIT_MS = 250

private fun fadeThroughIn(): EnterTransition =
    fadeIn(tween(ENTER_MS, delayMillis = 60, easing = FastOutSlowInEasing)) +
        scaleIn(tween(ENTER_MS, delayMillis = 60, easing = FastOutSlowInEasing), initialScale = 0.96f)

private fun fadeThroughOut(): ExitTransition = fadeOut(tween(EXIT_MS / 2, easing = FastOutSlowInEasing))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.sharedAxisIn(forward: Boolean): EnterTransition =
    slideInHorizontally(tween(ENTER_MS, easing = FastOutSlowInEasing)) { width -> if (forward) width / 5 else -width / 5 } +
        fadeIn(tween(ENTER_MS, easing = FastOutSlowInEasing))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.sharedAxisOut(forward: Boolean): ExitTransition =
    slideOutHorizontally(tween(EXIT_MS, easing = FastOutSlowInEasing)) { width -> if (forward) -width / 5 else width / 5 } +
        fadeOut(tween(EXIT_MS, easing = FastOutSlowInEasing))
