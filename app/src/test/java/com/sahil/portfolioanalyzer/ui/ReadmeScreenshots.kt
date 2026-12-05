package com.sahil.portfolioanalyzer.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase
import com.sahil.portfolioanalyzer.ui.feature.addholding.AddEditHoldingContent
import com.sahil.portfolioanalyzer.ui.feature.addholding.AddEditHoldingUiState
import com.sahil.portfolioanalyzer.ui.feature.dashboard.DashboardContent
import com.sahil.portfolioanalyzer.ui.feature.dashboard.DashboardUiState
import com.sahil.portfolioanalyzer.ui.feature.holdings.HoldingsContent
import com.sahil.portfolioanalyzer.ui.feature.holdings.HoldingsUiState
import com.sahil.portfolioanalyzer.ui.feature.importscreenshot.ImportPhase
import com.sahil.portfolioanalyzer.ui.feature.importscreenshot.ImportScreenshotContent
import com.sahil.portfolioanalyzer.ui.feature.importscreenshot.ImportUiState
import com.sahil.portfolioanalyzer.ui.feature.importscreenshot.ReviewItem
import com.sahil.portfolioanalyzer.ui.feature.insights.InsightsContent
import com.sahil.portfolioanalyzer.ui.feature.insights.InsightsUiState
import com.sahil.portfolioanalyzer.ui.preview.PreviewData
import com.sahil.portfolioanalyzer.ui.theme.LocalReduceMotion
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.util.UiState
import org.junit.Rule
import org.junit.Test

/**
 * Renders the README screenshots on the JVM with Paparazzi, from the same sample portfolio the
 * previews use. Each screen is shot in dark and light. Reduce motion is on so count-ups and
 * entrances are drawn in their final state.
 *
 * Regenerate with `./gradlew recordPaparazziDebug copyReadmeScreenshots`.
 */
class ReadmeScreenshots {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6,
        theme = "android:Theme.Material.NoActionBar",
        maxPercentDifference = 0.1,
    )

    private fun shoot(content: @Composable () -> Unit) {
        listOf(true to "dark", false to "light").forEach { (dark, name) ->
            paparazzi.snapshot(name) {
                PortfolioAnalyzerTheme(darkTheme = dark) {
                    CompositionLocalProvider(LocalReduceMotion provides true) { content() }
                }
            }
        }
    }

    @Test
    fun dashboard() = shoot {
        DashboardContent(
            state = DashboardUiState(content = UiState.Success(PreviewData.summary)),
            onEvent = {},
            onAddHolding = {},
            onImportScreenshot = {},
            onHoldingClick = {},
            onSeeAllHoldings = {},
            onOpenInsights = {},
        )
    }

    @Test
    fun holdings() = shoot {
        val holdings = PreviewData.holdings.sortedByDescending { it.currentValue }
        HoldingsContent(
            state = HoldingsUiState(
                isLoading = false,
                holdings = holdings,
                totalCount = holdings.size,
                visibleValue = holdings.sumOf { it.currentValue },
                availableTypes = holdings.map { it.assetType }.distinct(),
            ),
            onEvent = {},
            onAddManually = {},
            onImportScreenshot = {},
            onHoldingClick = {},
        )
    }

    @Test
    fun add_holding() = shoot {
        AddEditHoldingContent(
            state = AddEditHoldingUiState(
                draft = HoldingDraft(
                    name = "Infosys",
                    symbol = "INFY",
                    quantity = "24",
                    avgBuyPrice = "1537.50",
                    currentPrice = "1756.25",
                    sector = "IT Services",
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }

    @Test
    fun import_review() = shoot {
        val items = PreviewData.extracted.mapIndexed { index, holding ->
            ReviewItem(
                key = index,
                selected = true,
                draft = HoldingDraft(
                    name = holding.name,
                    symbol = holding.symbol.orEmpty(),
                    assetType = holding.assetType,
                    quantity = UpsertHoldingUseCase.formatForInput(holding.quantity),
                    avgBuyPrice = UpsertHoldingUseCase.formatForInput(holding.avgBuyPrice),
                    currentPrice = UpsertHoldingUseCase.formatForInput(holding.currentPrice),
                    sector = holding.sector.orEmpty(),
                ),
            )
        }
        ImportScreenshotContent(
            state = ImportUiState(phase = ImportPhase.REVIEW, items = items),
            onEvent = {},
            onPickImage = {},
            onBack = {},
        )
    }

    @Test
    fun insights() = shoot {
        InsightsContent(
            state = InsightsUiState(isLoading = false, insight = PreviewData.insight, hasHoldings = true),
            onEvent = {},
            onAddHoldings = {},
        )
    }
}
