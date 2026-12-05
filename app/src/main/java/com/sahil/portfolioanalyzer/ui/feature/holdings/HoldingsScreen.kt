package com.sahil.portfolioanalyzer.ui.feature.holdings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.ui.components.AppBackground
import com.sahil.portfolioanalyzer.ui.components.EmptyState
import com.sahil.portfolioanalyzer.ui.components.ErrorState
import com.sahil.portfolioanalyzer.ui.components.HoldingRow
import com.sahil.portfolioanalyzer.ui.components.LoadingState
import com.sahil.portfolioanalyzer.ui.components.MessageBanner
import com.sahil.portfolioanalyzer.ui.components.NeoChip
import com.sahil.portfolioanalyzer.ui.components.NeoPopButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopIconButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopVariant
import com.sahil.portfolioanalyzer.ui.components.NeoSegmentedControl
import com.sahil.portfolioanalyzer.ui.components.NeoSnackbarHost
import com.sahil.portfolioanalyzer.ui.components.NeoTextField
import com.sahil.portfolioanalyzer.ui.components.ScreenHeader
import com.sahil.portfolioanalyzer.ui.components.SectionLabel
import com.sahil.portfolioanalyzer.ui.components.rememberHaptics
import com.sahil.portfolioanalyzer.ui.preview.PreviewData
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ScreenPreviews
import com.sahil.portfolioanalyzer.util.CurrencyFormatter

@Composable
fun HoldingsScreen(
    onAddManually: () -> Unit,
    onImportScreenshot: () -> Unit,
    onHoldingClick: (Long) -> Unit,
    viewModel: HoldingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HoldingsContent(
        state = state,
        onEvent = viewModel::onEvent,
        onAddManually = onAddManually,
        onImportScreenshot = onImportScreenshot,
        onHoldingClick = onHoldingClick,
    )
}

@Composable
fun HoldingsContent(
    state: HoldingsUiState,
    onEvent: (HoldingsEvent) -> Unit,
    onAddManually: () -> Unit,
    onImportScreenshot: () -> Unit,
    onHoldingClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnEvent by rememberUpdatedState(onEvent)
    var fabExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.recentlyDeleted) {
        val deleted = state.recentlyDeleted ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = "Deleted ${deleted.displayLabel}",
            actionLabel = "Undo",
            duration = SnackbarDuration.Short,
        )
        currentOnEvent(
            if (result == SnackbarResult.ActionPerformed) HoldingsEvent.UndoDelete else HoldingsEvent.UndoDismissed,
        )
    }

    AppBackground(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            val screen = AppTheme.spacing.screen
            val subtitle = if (state.totalCount > 0) {
                "${state.holdings.size} of ${state.totalCount} assets · ${CurrencyFormatter.formatCompact(state.visibleValue)}"
            } else {
                null
            }
            ScreenHeader(
                title = "Holdings",
                subtitle = subtitle,
                modifier = Modifier.padding(start = screen, end = screen, top = AppTheme.spacing.xl, bottom = AppTheme.spacing.lg),
            )
            val contentModifier = Modifier
                .fillMaxWidth()
                .weight(1f)
            when {
                state.isLoading -> LoadingState(contentModifier)
                state.errorMessage != null && state.totalCount == 0 -> ErrorState(
                    message = state.errorMessage,
                    onRetry = { onEvent(HoldingsEvent.Retry) },
                    modifier = contentModifier,
                )
                state.isEmpty -> EmptyState(
                    title = "No holdings yet",
                    message = "Add your first investment, or import a screenshot from your broker app.",
                    modifier = contentModifier.testTag("holdings_empty"),
                ) {
                    NeoPopButton("Add holding", onClick = onAddManually, leadingIcon = Icons.Filled.Add)
                    NeoPopButton(
                        "Import screenshot",
                        onClick = onImportScreenshot,
                        variant = NeoPopVariant.Secondary,
                        leadingIcon = Icons.Outlined.AddPhotoAlternate,
                    )
                }
                else -> HoldingsList(
                    state = state,
                    onEvent = onEvent,
                    onHoldingClick = onHoldingClick,
                    modifier = contentModifier,
                )
            }
        }

        if (!state.isLoading && !state.isEmpty && state.totalCount > 0) {
            AddHoldingFab(
                expanded = fabExpanded,
                onToggle = { fabExpanded = !fabExpanded },
                onAddManually = {
                    fabExpanded = false
                    onAddManually()
                },
                onImportScreenshot = {
                    fabExpanded = false
                    onImportScreenshot()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = AppTheme.spacing.screen, bottom = 20.dp),
            )
        }
        NeoSnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun HoldingsList(
    state: HoldingsUiState,
    onEvent: (HoldingsEvent) -> Unit,
    onHoldingClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screen = AppTheme.spacing.screen
    Column(modifier) {
        Column(
            modifier = Modifier.padding(horizontal = screen),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeoTextField(
                value = state.query,
                onValueChange = { onEvent(HoldingsEvent.QueryChanged(it)) },
                placeholder = "search stocks, funds…",
                leadingIcon = Icons.Outlined.Search,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                fieldTag = "holdings_search",
            )
            NeoSegmentedControl(
                options = HoldingSort.entries.map { it.label },
                selectedIndex = state.sort.ordinal,
                onSelected = { onEvent(HoldingsEvent.SortChanged(HoldingSort.entries[it])) },
            )
        }
        if (state.availableTypes.size > 1) {
            AssetTypeFilters(
                available = state.availableTypes,
                selected = state.selectedTypes,
                onToggle = { onEvent(HoldingsEvent.FilterToggled(it)) },
                onClear = { onEvent(HoldingsEvent.ClearFilters) },
            )
        } else {
            Spacer(Modifier.height(12.dp))
        }
        if (state.errorMessage != null) {
            MessageBanner(
                message = state.errorMessage,
                isError = true,
                modifier = Modifier.padding(horizontal = screen, vertical = 4.dp),
            )
        }
        if (state.isFilteredEmpty) {
            EmptyState(
                title = "No matches",
                message = if (state.query.isNotBlank()) {
                    "Nothing matches \"${state.query.trim()}\" with the current filters."
                } else {
                    "No holdings match the selected asset types."
                },
                modifier = Modifier.weight(1f),
            ) {
                NeoPopButton(
                    "Clear search and filters",
                    onClick = {
                        onEvent(HoldingsEvent.QueryChanged(""))
                        onEvent(HoldingsEvent.ClearFilters)
                    },
                    variant = NeoPopVariant.Secondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("holdings_list"),
                contentPadding = PaddingValues(start = screen, end = screen, top = 4.dp, bottom = 120.dp),
            ) {
                itemsIndexed(state.holdings, key = { _, holding -> holding.id }) { index, holding ->
                    SwipeToDeleteRow(
                        holding = holding,
                        isFirst = index == 0,
                        isLast = index == state.holdings.lastIndex,
                        onDelete = { onEvent(HoldingsEvent.Delete(holding)) },
                        onClick = { onHoldingClick(holding.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AssetTypeFilters(
    available: List<AssetType>,
    selected: Set<AssetType>,
    onToggle: (AssetType) -> Unit,
    onClear: () -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = AppTheme.spacing.screen, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            NeoChip("All", selected = selected.isEmpty(), onClick = onClear)
        }
        items(available, key = { it.name }) { type ->
            NeoChip(type.displayName, selected = type in selected, onClick = { onToggle(type) })
        }
    }
}

/**
 * Row inside the list "card": card fill, side borders, a top border on the first row, a bottom
 * border on the last, and hairline dividers between. Swiping left reveals a loss-coloured
 * delete block; a haptic plays when the swipe passes the threshold.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteRow(
    holding: Holding,
    isFirst: Boolean,
    isLast: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val haptics = rememberHaptics()
    val currentOnDelete by rememberUpdatedState(onDelete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                currentOnDelete()
                true
            } else {
                false
            }
        },
    )
    LaunchedEffect(dismissState.targetValue) {
        if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) haptics.threshold()
    }
    val borderWidth = colors.cardBorderWidth
    val border = colors.cardBorder
    val divider = colors.border
    SwipeToDismissBox(
        state = dismissState,
        // Border drawn over the content, so the 1dp gap either side of the row never shows
        // whatever sits behind it.
        modifier = modifier.drawWithContent {
            drawContent()
            val w = borderWidth.toPx()
            drawRect(border, Offset.Zero, Size(w, size.height))
            drawRect(border, Offset(size.width - w, 0f), Size(w, size.height))
            if (isFirst) drawRect(border, Offset.Zero, Size(size.width, w))
            if (isLast) {
                drawRect(border, Offset(0f, size.height - w), Size(size.width, w))
            } else {
                drawRect(divider, Offset(w, size.height - 1.dp.toPx()), Size(size.width - 2 * w, 1.dp.toPx()))
            }
        },
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            // Only paint the delete block while the row is being swiped left.
            if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.loss),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Column(
                        modifier = Modifier.padding(end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = null, tint = colors.onLoss, modifier = Modifier.size(22.dp))
                        SectionLabel("Delete", color = colors.onLoss)
                    }
                }
            }
        },
    ) {
        HoldingRow(
            holding = holding,
            onClick = onClick,
            // Opaque, so a half-swiped row never shows the delete block through it.
            background = colors.card.compositeOver(colors.background),
            modifier = Modifier.padding(horizontal = borderWidth),
        )
    }
}

/** Square pink "+" that expands into two stacked NeoPOP buttons. */
@Composable
private fun AddHoldingFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddManually: () -> Unit,
    onImportScreenshot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(if (expanded) 45f else 0f, label = "fabRotation")
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        ) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                NeoPopButton(
                    text = "Import screenshot",
                    onClick = onImportScreenshot,
                    variant = NeoPopVariant.Secondary,
                    leadingIcon = Icons.Outlined.AddPhotoAlternate,
                    fillWidth = false,
                    modifier = Modifier.width(232.dp),
                )
                NeoPopButton(
                    text = "Add manually",
                    onClick = onAddManually,
                    variant = NeoPopVariant.Secondary,
                    leadingIcon = Icons.Outlined.Edit,
                    fillWidth = false,
                    modifier = Modifier.width(232.dp),
                )
            }
        }
        Row {
            NeoPopIconButton(
                icon = Icons.Filled.Add,
                contentDescription = if (expanded) "Close add options" else "Add holding options",
                onClick = onToggle,
                iconRotation = rotation,
                modifier = Modifier.testTag("holdings_fab"),
            )
        }
    }
}

// ---------- Previews ----------

private val previewState = HoldingsUiState(
    isLoading = false,
    holdings = PreviewData.holdings.sortedByDescending { it.currentValue },
    totalCount = PreviewData.holdings.size,
    visibleValue = PreviewData.holdings.sumOf { it.currentValue },
    availableTypes = PreviewData.holdings.map { it.assetType }.distinct(),
)

@ScreenPreviews
@Composable
private fun HoldingsContentPreview() {
    PortfolioAnalyzerTheme {
        HoldingsContent(previewState, {}, {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun HoldingsEmptyPreview() {
    PortfolioAnalyzerTheme {
        HoldingsContent(HoldingsUiState(isLoading = false), {}, {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun HoldingsNoMatchesPreview() {
    PortfolioAnalyzerTheme {
        HoldingsContent(previewState.copy(holdings = emptyList(), query = "tata", visibleValue = 0.0), {}, {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun HoldingsLoadingPreview() {
    PortfolioAnalyzerTheme {
        HoldingsContent(HoldingsUiState(isLoading = true), {}, {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun HoldingsErrorPreview() {
    PortfolioAnalyzerTheme {
        HoldingsContent(HoldingsUiState(isLoading = false, errorMessage = "Could not load holdings."), {}, {}, {}, {})
    }
}
