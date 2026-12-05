package com.sahil.portfolioanalyzer.ui.feature.insights

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahil.portfolioanalyzer.domain.model.AiInsight
import com.sahil.portfolioanalyzer.domain.model.RiskLevel
import com.sahil.portfolioanalyzer.ui.components.AppBackground
import com.sahil.portfolioanalyzer.ui.components.BentoCard
import com.sahil.portfolioanalyzer.ui.components.HeroCard
import com.sahil.portfolioanalyzer.ui.components.LoadingState
import com.sahil.portfolioanalyzer.ui.components.MessageBanner
import com.sahil.portfolioanalyzer.ui.components.NeoPopButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopVariant
import com.sahil.portfolioanalyzer.ui.components.NeoSnackbarHost
import com.sahil.portfolioanalyzer.ui.components.SectionLabel
import com.sahil.portfolioanalyzer.ui.preview.PreviewData
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.NeoShapes
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ScreenPreviews
import com.sahil.portfolioanalyzer.util.AppError
import kotlinx.coroutines.delay
import kotlin.math.min

const val DISCLAIMER = "Educational insights, not financial advice."

@Composable
fun InsightsScreen(
    onAddHoldings: () -> Unit,
    viewModel: InsightsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsContent(state = state, onEvent = viewModel::onEvent, onAddHoldings = onAddHoldings)
}

@Composable
fun InsightsContent(
    state: InsightsUiState,
    onEvent: (InsightsEvent) -> Unit,
    onAddHoldings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnEvent by rememberUpdatedState(onEvent)
    // With an insight on screen, errors go to a snackbar; without one they are shown inline.
    LaunchedEffect(state.errorMessage, state.insight != null) {
        val message = state.errorMessage ?: return@LaunchedEffect
        if (state.insight != null) {
            snackbarHostState.showSnackbar(message)
            currentOnEvent(InsightsEvent.ErrorDismissed)
        }
    }

    AppBackground(modifier) {
        val screen = AppTheme.spacing.screen
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = screen, end = screen, top = AppTheme.spacing.xl, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xl),
        ) {
            item(key = "header") { InsightsHeader() }
            when {
                state.isLoading -> item(key = "loading") { LoadingState(Modifier.height(480.dp)) }
                state.insight == null -> item(key = "none") { NoInsightYet(state, onEvent, onAddHoldings) }
                else -> insightBody(state, state.insight, onEvent)
            }
        }
        NeoSnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

/** Small gradient hero: sparkle, "AI INSIGHTS" and a serif title. */
@Composable
private fun InsightsHeader() {
    HeroCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            SectionLabel("AI insights", color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "your portfolio, decoded",
            style = AppTheme.typography.headline,
            color = Color.White,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun NoInsightYet(
    state: InsightsUiState,
    onEvent: (InsightsEvent) -> Unit,
    onAddHoldings: () -> Unit,
) {
    val message = when {
        !state.isAiConfigured -> AppError.MissingApiKey.userMessage
        !state.hasHoldings -> "Add some holdings first. Insights are based on your portfolio's " +
            "allocation, diversification and risk flags."
        else -> "Gemini reviews your allocation, diversification and risk flags and explains what " +
            "they mean. Only anonymised percentages and totals are sent."
    }
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.lg)) {
        BentoCard(Modifier.fillMaxWidth(), label = if (state.hasHoldings) "Ready when you are" else "Nothing to analyse") {
            Text(message, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
        }
        if (state.errorMessage != null) {
            MessageBanner(message = state.errorMessage, isError = true)
        }
        if (state.hasHoldings) {
            NeoPopButton(
                text = if (state.isGenerating) "Generating" else "Generate insights",
                onClick = { onEvent(InsightsEvent.Generate) },
                enabled = state.canGenerate,
                loading = state.isGenerating,
                shimmer = true,
                leadingIcon = Icons.Outlined.AutoAwesome,
                modifier = Modifier.testTag("generate_insights"),
            )
        } else {
            NeoPopButton("Go to holdings", onClick = onAddHoldings, trailingArrow = true)
        }
        Disclaimer()
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.insightBody(
    state: InsightsUiState,
    insight: AiInsight,
    onEvent: (InsightsEvent) -> Unit,
) {
    item(key = "meta") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RiskBadge(insight.riskLevel)
            Spacer(Modifier.weight(1f))
            Text(
                text = "updated " + DateUtils.getRelativeTimeSpanString(
                    insight.generatedAt,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS,
                ).toString().lowercase(),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textTertiary,
            )
        }
    }
    item(key = "overall") {
        BentoCard(Modifier.fillMaxWidth(), label = "Overall") {
            TypewriterText(text = insight.overallAssessment, playKey = insight.generatedAt)
        }
    }
    item(key = "sections") {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
            val colors = AppTheme.colors
            ExpandableSection("Strengths", colors.gain, insight.strengths, initiallyExpanded = true)
            ExpandableSection("Concerns", colors.loss, insight.concerns, initiallyExpanded = false)
            ExpandableSection("Suggestions", NeoPopColors.BrandViolet, insight.suggestions, initiallyExpanded = false, labelColor = colors.accent)
        }
    }
    item(key = "actions") {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
            if (!state.isAiConfigured) MessageBanner(message = AppError.MissingApiKey.userMessage, isError = true)
            NeoPopButton(
                text = if (state.isGenerating) "Regenerating" else "Regenerate",
                onClick = { onEvent(InsightsEvent.Generate) },
                enabled = state.canGenerate,
                loading = state.isGenerating,
                variant = NeoPopVariant.Secondary,
                modifier = Modifier.testTag("generate_insights"),
            )
            Disclaimer()
        }
    }
}

/** Sharp risk badge: LOW on gain, MEDIUM on warning, HIGH on loss, each on its container. */
@Composable
private fun RiskBadge(level: RiskLevel) {
    val colors = AppTheme.colors
    val (background, foreground) = when (level) {
        RiskLevel.LOW -> colors.gainContainer to colors.onGainContainer
        RiskLevel.MEDIUM -> colors.warningContainer to colors.onWarningContainer
        RiskLevel.HIGH -> colors.lossContainer to colors.onLossContainer
    }
    Text(
        text = "${level.name} risk".uppercase(),
        style = AppTheme.typography.label,
        color = foreground,
        modifier = Modifier
            .testTag("risk_badge")
            .background(background, NeoShapes.chip)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

/**
 * Reveals [text] character by character the first time it is shown for [playKey]. The full
 * string is always laid out (the rest is transparent), so nothing jumps, and screen readers
 * read it all at once.
 */
@Composable
private fun TypewriterText(text: String, playKey: Long) {
    val reduceMotion = AppTheme.reduceMotion
    var played by rememberSaveable(playKey) { mutableStateOf(reduceMotion) }
    var visible by remember(playKey) { mutableIntStateOf(if (played) text.length else 0) }
    LaunchedEffect(playKey) {
        if (played) return@LaunchedEffect
        val step = (1_600L / text.length.coerceAtLeast(1)).coerceIn(6L, 24L)
        while (visible < text.length) {
            delay(step)
            visible = min(text.length, visible + 2)
        }
        played = true
    }
    val shown = if (played) text.length else visible
    val colors = AppTheme.colors
    Text(
        text = buildAnnotatedString {
            append(text.substring(0, shown))
            withStyle(SpanStyle(color = Color.Transparent)) { append(text.substring(shown)) }
        },
        style = AppTheme.typography.body.copy(lineHeight = AppTheme.typography.bodyLarge.lineHeight),
        color = colors.textPrimary,
    )
}

/** Bento card with a coloured left stripe that expands to show its bullets. */
@Composable
private fun ExpandableSection(
    title: String,
    accent: Color,
    bullets: List<String>,
    initiallyExpanded: Boolean,
    labelColor: Color = accent,
) {
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val arrowRotation by animateFloatAsState(if (expanded) 180f else 0f, label = "arrow")
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        stripe = accent,
        onClick = { expanded = !expanded },
        onClickLabel = if (expanded) "Collapse $title" else "Expand $title",
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(title, color = labelColor, modifier = Modifier.weight(1f))
            if (!expanded) {
                Text(
                    "${bullets.size} ${if (bullets.size == 1) "item" else "items"}",
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.textTertiary,
                )
                Spacer(Modifier.width(8.dp))
            }
            Icon(
                Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = AppTheme.colors.textTertiary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(arrowRotation),
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (bullets.isEmpty()) {
                    Text("Nothing to note.", style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
                }
                bullets.forEach { bullet ->
                    Row {
                        Box(
                            Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .background(accent),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(bullet, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun Disclaimer() {
    Text(
        text = DISCLAIMER.removeSuffix(".").uppercase(),
        style = AppTheme.typography.label,
        color = AppTheme.colors.textTertiary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("disclaimer"),
    )
}

// ---------- Previews ----------

@ScreenPreviews
@Composable
private fun InsightsContentPreview() {
    PortfolioAnalyzerTheme {
        InsightsContent(
            state = InsightsUiState(isLoading = false, insight = PreviewData.insight, hasHoldings = true),
            onEvent = {},
            onAddHoldings = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun InsightsEmptyPreview() {
    PortfolioAnalyzerTheme {
        InsightsContent(InsightsUiState(isLoading = false, hasHoldings = true), {}, {})
    }
}

@ScreenPreviews
@Composable
private fun InsightsNoHoldingsPreview() {
    PortfolioAnalyzerTheme {
        InsightsContent(InsightsUiState(isLoading = false, hasHoldings = false), {}, {})
    }
}

@ScreenPreviews
@Composable
private fun InsightsErrorPreview() {
    PortfolioAnalyzerTheme {
        InsightsContent(
            InsightsUiState(isLoading = false, hasHoldings = true, errorMessage = "Gemini is busy. Try again in a minute."),
            {},
            {},
        )
    }
}

@ScreenPreviews
@Composable
private fun InsightsLoadingPreview() {
    PortfolioAnalyzerTheme {
        InsightsContent(InsightsUiState(isLoading = true), {}, {})
    }
}
