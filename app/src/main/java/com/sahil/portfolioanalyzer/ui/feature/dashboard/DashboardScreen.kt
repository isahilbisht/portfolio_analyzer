package com.sahil.portfolioanalyzer.ui.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahil.portfolioanalyzer.domain.model.AllocationSlice
import com.sahil.portfolioanalyzer.domain.model.PortfolioSummary
import com.sahil.portfolioanalyzer.domain.usecase.AnalyzePortfolioUseCase
import com.sahil.portfolioanalyzer.ui.components.AnimatedAmount
import com.sahil.portfolioanalyzer.ui.components.AppBackground
import com.sahil.portfolioanalyzer.ui.components.BentoCard
import com.sahil.portfolioanalyzer.ui.components.ChangeBadge
import com.sahil.portfolioanalyzer.ui.components.ChartSlice
import com.sahil.portfolioanalyzer.ui.components.DonutChart
import com.sahil.portfolioanalyzer.ui.components.EmptyState
import com.sahil.portfolioanalyzer.ui.components.ErrorState
import com.sahil.portfolioanalyzer.ui.components.HeroCard
import com.sahil.portfolioanalyzer.ui.components.HoldingRow
import com.sahil.portfolioanalyzer.ui.components.LoadingState
import com.sahil.portfolioanalyzer.ui.components.NeoPopButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopVariant
import com.sahil.portfolioanalyzer.ui.components.RiskFlagCard
import com.sahil.portfolioanalyzer.ui.components.ScoreBar
import com.sahil.portfolioanalyzer.ui.components.SectionLabel
import com.sahil.portfolioanalyzer.ui.components.Sparkline
import com.sahil.portfolioanalyzer.ui.components.TextAction
import com.sahil.portfolioanalyzer.ui.components.ThemeToggleButton
import com.sahil.portfolioanalyzer.ui.components.diversificationLabel
import com.sahil.portfolioanalyzer.ui.components.signedCompact
import com.sahil.portfolioanalyzer.ui.components.staggeredEntrance
import com.sahil.portfolioanalyzer.ui.preview.PreviewData
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ScreenPreviews
import com.sahil.portfolioanalyzer.ui.theme.chartColor
import com.sahil.portfolioanalyzer.ui.theme.pnl
import com.sahil.portfolioanalyzer.util.CurrencyFormatter
import com.sahil.portfolioanalyzer.util.UiState
import kotlinx.coroutines.delay
import java.time.LocalTime

@Composable
fun DashboardScreen(
    onAddHolding: () -> Unit,
    onImportScreenshot: () -> Unit,
    onHoldingClick: (Long) -> Unit,
    onSeeAllHoldings: () -> Unit,
    onOpenInsights: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardContent(
        state = state,
        onEvent = viewModel::onEvent,
        onAddHolding = onAddHolding,
        onImportScreenshot = onImportScreenshot,
        onHoldingClick = onHoldingClick,
        onSeeAllHoldings = onSeeAllHoldings,
        onOpenInsights = onOpenInsights,
    )
}

@Composable
fun DashboardContent(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    onAddHolding: () -> Unit,
    onImportScreenshot: () -> Unit,
    onHoldingClick: (Long) -> Unit,
    onSeeAllHoldings: () -> Unit,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppBackground(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Greeting(Modifier.padding(start = AppTheme.spacing.screen, end = AppTheme.spacing.screen, top = AppTheme.spacing.lg))
            val contentModifier = Modifier
                .fillMaxWidth()
                .weight(1f)
            when (val content = state.content) {
                UiState.Loading -> LoadingState(contentModifier)
                is UiState.Error -> ErrorState(
                    message = content.message,
                    onRetry = { onEvent(DashboardEvent.Retry) },
                    modifier = contentModifier,
                )
                UiState.Empty -> DashboardEmpty(
                    canLoadSample = state.canLoadSample,
                    isLoadingSample = state.isLoadingSample,
                    onAddHolding = onAddHolding,
                    onImportScreenshot = onImportScreenshot,
                    onLoadSample = { onEvent(DashboardEvent.LoadSamplePortfolio) },
                    modifier = contentModifier,
                )
                is UiState.Success -> DashboardBody(
                    summary = content.data,
                    onHoldingClick = onHoldingClick,
                    onSeeAllHoldings = onSeeAllHoldings,
                    onOpenInsights = onOpenInsights,
                    onImportScreenshot = onImportScreenshot,
                    modifier = contentModifier,
                )
            }
        }
    }
}

/** "good afternoon" in lowercase, plus the theme toggle. */
@Composable
private fun Greeting(modifier: Modifier = Modifier) {
    val greeting = remember { greetingFor(LocalTime.now().hour) }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = greeting,
            style = AppTheme.typography.bodyLarge,
            color = AppTheme.colors.textSecondary,
            modifier = Modifier.weight(1f),
        )
        ThemeToggleButton()
    }
}

internal fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "good morning"
    in 12..16 -> "good afternoon"
    in 17..21 -> "good evening"
    else -> "hello, night owl"
}

@Composable
private fun DashboardEmpty(
    canLoadSample: Boolean,
    isLoadingSample: Boolean,
    onAddHolding: () -> Unit,
    onImportScreenshot: () -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = "let's build your portfolio",
        message = "Add your investments by hand or import a screenshot from Zerodha, Groww, " +
            "Upstox or INDmoney to see allocation, diversification and risk at a glance.",
        modifier = modifier,
    ) {
        NeoPopButton("Add holding", onClick = onAddHolding, leadingIcon = Icons.Outlined.Add)
        NeoPopButton(
            "Import screenshot",
            onClick = onImportScreenshot,
            variant = NeoPopVariant.Secondary,
            leadingIcon = Icons.Outlined.AddPhotoAlternate,
        )
        if (canLoadSample) {
            NeoPopButton(
                text = "Load sample portfolio",
                onClick = onLoadSample,
                variant = NeoPopVariant.Secondary,
                loading = isLoadingSample,
                leadingIcon = Icons.Outlined.Science,
                modifier = Modifier.testTag("load_sample"),
            )
        }
    }
}

@Composable
private fun DashboardBody(
    summary: PortfolioSummary,
    onHoldingClick: (Long) -> Unit,
    onSeeAllHoldings: () -> Unit,
    onOpenInsights: () -> Unit,
    onImportScreenshot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Stagger the entrance on first composition only; later recompositions and scrolls don't replay it.
    var entrancePlayed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(ENTRANCE_WINDOW_MS)
        entrancePlayed = true
    }
    val animate = !entrancePlayed && !AppTheme.reduceMotion
    val screen = AppTheme.spacing.screen

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xl),
    ) {
        item(key = "hero") {
            PortfolioHero(summary, Modifier.padding(horizontal = screen).staggeredEntrance(0, animate))
        }
        item(key = "spread") {
            ReturnsSpreadCard(summary, Modifier.padding(horizontal = screen).staggeredEntrance(1, animate))
        }
        item(key = "bento") {
            BentoGrid(summary, Modifier.padding(horizontal = screen).staggeredEntrance(2, animate))
        }
        item(key = "risks") {
            RiskFlagsRow(summary, Modifier.staggeredEntrance(3, animate))
        }
        item(key = "top") {
            TopHoldings(
                summary = summary,
                onHoldingClick = onHoldingClick,
                onSeeAll = onSeeAllHoldings,
                modifier = Modifier.padding(horizontal = screen).staggeredEntrance(4, animate),
            )
        }
        item(key = "actions") {
            Column(
                modifier = Modifier.padding(horizontal = screen).staggeredEntrance(5, animate),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NeoPopButton(
                    text = "Generate AI insights",
                    onClick = onOpenInsights,
                    shimmer = true,
                    trailingArrow = true,
                    modifier = Modifier.testTag("open_insights"),
                )
                NeoPopButton("Import screenshot", onClick = onImportScreenshot, variant = NeoPopVariant.Secondary)
            }
        }
    }
}

private const val ENTRANCE_WINDOW_MS = 1_000L

/** Hero block: total value counting up, the lime change badge and all-time P&L. */
@Composable
private fun PortfolioHero(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    HeroCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Total value", color = Color.White.copy(alpha = 0.9f), modifier = Modifier.weight(1f))
            ChangeBadge(summary.totalPnlPercent, onHero = true)
        }
        Spacer(Modifier.height(8.dp))
        AnimatedAmount(
            amount = summary.totalCurrent,
            style = AppTheme.typography.display,
            color = Color.White,
            fractionColor = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.testTag("total_value"),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${signedCompact(summary.totalPnl)} all time",
            style = AppTheme.typography.body,
            color = Color.White.copy(alpha = 0.85f),
        )
    }
}

/**
 * Sparkline of returns across the top holdings, lowest to highest. The app stores no price
 * history, so instead of inventing a time series this shows the real spread of returns.
 */
@Composable
private fun ReturnsSpreadCard(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    val returns = remember(summary) { summary.topHoldings.map { it.pnlPercent.toFloat() }.sorted() }
    if (returns.size < 2) return
    BentoCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Returns spread · top ${returns.size}", modifier = Modifier.weight(1f))
            Text(
                text = "${CurrencyFormatter.formatPercent(returns.first().toDouble())} → ${CurrencyFormatter.formatPercent(returns.last().toDouble())}",
                style = AppTheme.typography.body,
                color = AppTheme.colors.pnl(returns.last().toDouble()),
            )
        }
        Spacer(Modifier.height(8.dp))
        Sparkline(returns, Modifier.fillMaxWidth().height(56.dp))
    }
}

/**
 * Bento grid: score and holdings count side by side, the allocation donut full width, then
 * invested and returns. At 600dp and wider the four small cards share one row.
 */
@Composable
private fun BentoGrid(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val wide = maxWidth >= 600.dp
        val gap = AppTheme.spacing.md
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    ScoreCard(summary, Modifier.weight(1f))
                    HoldingsCountCard(summary, Modifier.weight(1f))
                    InvestedCard(summary, Modifier.weight(1f))
                    ReturnsCard(summary, Modifier.weight(1f))
                }
                AllocationCard(summary.allocationByAssetType)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    ScoreCard(summary, Modifier.weight(1f))
                    HoldingsCountCard(summary, Modifier.weight(1f))
                }
                AllocationCard(summary.allocationByAssetType)
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    InvestedCard(summary, Modifier.weight(1f))
                    ReturnsCard(summary, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ScoreCard(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    BentoCard(modifier.height(CARD_HEIGHT), label = "Score") {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${summary.diversificationScore}", style = AppTheme.typography.number, color = AppTheme.colors.textPrimary)
            Text(
                "/100",
                style = AppTheme.typography.body,
                color = AppTheme.colors.textTertiary,
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        ScoreBar(summary.diversificationScore)
        Spacer(Modifier.height(6.dp))
        Text(
            diversificationLabel(summary.diversificationScore).lowercase(),
            style = AppTheme.typography.body,
            color = AppTheme.colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HoldingsCountCard(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    val topSector = summary.allocationBySector.firstOrNull {
        it.label != AnalyzePortfolioUseCase.UNCLASSIFIED && it.label != AnalyzePortfolioUseCase.DIVERSIFIED
    }
    BentoCard(modifier.height(CARD_HEIGHT), label = "Holdings") {
        Text("${summary.holdingCount}", style = AppTheme.typography.number, color = AppTheme.colors.textPrimary)
        Spacer(Modifier.weight(1f))
        if (topSector != null) {
            Text(
                text = "top: ${topSector.label.lowercase()}",
                style = AppTheme.typography.body,
                color = AppTheme.colors.accentSoft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InvestedCard(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    BentoCard(modifier, label = "Invested") {
        Text(
            CurrencyFormatter.formatCompact(summary.totalInvested),
            style = AppTheme.typography.number,
            color = AppTheme.colors.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ReturnsCard(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    BentoCard(modifier, label = "Returns") {
        Text(
            signedCompact(summary.totalPnl),
            style = AppTheme.typography.number,
            color = AppTheme.colors.pnl(summary.totalPnl),
            maxLines = 1,
        )
    }
}

private val CARD_HEIGHT = 140.dp

@Composable
private fun AllocationCard(slices: List<AllocationSlice>) {
    val chartSlices = remember(slices) {
        slices.mapIndexed { index, slice -> ChartSlice(slice.label, slice.value.toFloat(), chartColor(index)) }
    }
    BentoCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Allocation", modifier = Modifier.weight(1f))
            Text(
                "${slices.size} ${if (slices.size == 1) "class" else "classes"}",
                style = AppTheme.typography.body,
                color = AppTheme.colors.textTertiary,
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DonutChart(chartSlices, Modifier.size(124.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                slices.forEachIndexed { index, slice ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(10.dp)
                                .background(chartColor(index)),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            slice.label,
                            style = AppTheme.typography.body,
                            color = AppTheme.colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            CurrencyFormatter.formatPercent(slice.percent, signed = false),
                            style = AppTheme.typography.body,
                            color = AppTheme.colors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RiskFlagsRow(summary: PortfolioSummary, modifier: Modifier = Modifier) {
    val screen = AppTheme.spacing.screen
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Risk flags", modifier = Modifier.padding(horizontal = screen))
        if (summary.riskFlags.isEmpty()) {
            BentoCard(
                modifier = Modifier
                    .padding(horizontal = screen)
                    .fillMaxWidth(),
                stripe = AppTheme.colors.gain,
            ) {
                Text("No red flags. Allocation looks balanced.", style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = screen),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(summary.riskFlags, key = { it.title }) { flag -> RiskFlagCard(flag, Modifier.width(200.dp)) }
            }
        }
    }
}

@Composable
private fun TopHoldings(
    summary: PortfolioSummary,
    onHoldingClick: (Long) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Top holdings", modifier = Modifier.weight(1f))
            TextAction("See all →", onClick = onSeeAll)
        }
        BentoCard(Modifier.fillMaxWidth(), contentPadding = 0.dp) {
            summary.topHoldings.forEachIndexed { index, holding ->
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = AppTheme.colors.border)
                HoldingRow(holding, onClick = { onHoldingClick(holding.id) })
            }
        }
    }
}

// ---------- Previews ----------

@ScreenPreviews
@Composable
private fun DashboardContentPreview() {
    PortfolioAnalyzerTheme {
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
}

@ScreenPreviews
@Composable
private fun DashboardEmptyPreview() {
    PortfolioAnalyzerTheme {
        DashboardContent(
            state = DashboardUiState(content = UiState.Empty, canLoadSample = true),
            onEvent = {},
            onAddHolding = {},
            onImportScreenshot = {},
            onHoldingClick = {},
            onSeeAllHoldings = {},
            onOpenInsights = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun DashboardLoadingPreview() {
    PortfolioAnalyzerTheme {
        DashboardContent(
            state = DashboardUiState(content = UiState.Loading),
            onEvent = {},
            onAddHolding = {},
            onImportScreenshot = {},
            onHoldingClick = {},
            onSeeAllHoldings = {},
            onOpenInsights = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun DashboardErrorPreview() {
    PortfolioAnalyzerTheme {
        DashboardContent(
            state = DashboardUiState(content = UiState.Error("Could not read your portfolio.")),
            onEvent = {},
            onAddHolding = {},
            onImportScreenshot = {},
            onHoldingClick = {},
            onSeeAllHoldings = {},
            onOpenInsights = {},
        )
    }
}

