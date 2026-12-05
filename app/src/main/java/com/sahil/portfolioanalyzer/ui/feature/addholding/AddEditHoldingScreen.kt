package com.sahil.portfolioanalyzer.ui.feature.addholding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.ui.components.AppBackground
import com.sahil.portfolioanalyzer.ui.components.ChangeBadge
import com.sahil.portfolioanalyzer.ui.components.EmptyState
import com.sahil.portfolioanalyzer.ui.components.HeroCard
import com.sahil.portfolioanalyzer.ui.components.LoadingState
import com.sahil.portfolioanalyzer.ui.components.MonogramAvatar
import com.sahil.portfolioanalyzer.ui.components.NeoChip
import com.sahil.portfolioanalyzer.ui.components.NeoPopButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopVariant
import com.sahil.portfolioanalyzer.ui.components.NeoSnackbarHost
import com.sahil.portfolioanalyzer.ui.components.NeoTextField
import com.sahil.portfolioanalyzer.ui.components.SectionLabel
import com.sahil.portfolioanalyzer.ui.components.SharedKeys
import com.sahil.portfolioanalyzer.ui.components.SheetHeader
import com.sahil.portfolioanalyzer.ui.components.StackedSquares
import com.sahil.portfolioanalyzer.ui.components.message
import com.sahil.portfolioanalyzer.ui.components.rememberHaptics
import com.sahil.portfolioanalyzer.ui.components.sharedElementOrSelf
import com.sahil.portfolioanalyzer.ui.components.signedCompact
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ScreenPreviews
import com.sahil.portfolioanalyzer.util.CurrencyFormatter

@Composable
fun AddEditHoldingScreen(
    onBack: () -> Unit,
    viewModel: AddEditHoldingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)
    val haptics = rememberHaptics()
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            haptics.confirm()
            currentOnBack()
        }
    }
    AddEditHoldingContent(state = state, onEvent = viewModel::onEvent, onBack = onBack)
}

@Composable
fun AddEditHoldingContent(
    state: AddEditHoldingUiState,
    onEvent: (AddEditHoldingEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        currentOnEvent(AddEditHoldingEvent.ErrorShown)
    }

    AppBackground(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            SheetHeader(
                title = if (state.isEditMode) "Edit holding" else "Add holding",
                onClose = onBack,
                modifier = Modifier.padding(horizontal = AppTheme.spacing.screen, vertical = 12.dp),
            )
            val contentModifier = Modifier
                .fillMaxWidth()
                .weight(1f)
            when {
                state.isLoading -> LoadingState(contentModifier)
                state.notFound -> EmptyState(
                    title = "Holding not found",
                    message = "It may have been deleted.",
                    modifier = contentModifier,
                    illustration = { StackedSquares(showLime = false) },
                ) {
                    NeoPopButton("Go back", onClick = onBack, variant = NeoPopVariant.Secondary)
                }
                else -> {
                    HoldingForm(state = state, onEvent = onEvent, modifier = contentModifier)
                    SaveFooter(isSaving = state.isSaving, onSave = { onEvent(AddEditHoldingEvent.Save) })
                }
            }
        }
        NeoSnackbarHost(
            snackbarHostState,
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HoldingForm(
    state: AddEditHoldingUiState,
    onEvent: (AddEditHoldingEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = state.draft
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppTheme.spacing.screen)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.lg),
    ) {
        LivePreview(state)
        Spacer(Modifier.height(4.dp))
        FormField(state, HoldingField.NAME, "Name", draft.name, onEvent, placeholder = "e.g. Infosys", capitalization = KeyboardCapitalization.Words)
        FormField(state, HoldingField.SYMBOL, "Symbol (optional)", draft.symbol, onEvent, placeholder = "INFY", capitalization = KeyboardCapitalization.Characters)
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
            FormField(state, HoldingField.QUANTITY, "Quantity", draft.quantity, onEvent, numeric = true, modifier = Modifier.weight(1f))
            FormField(state, HoldingField.AVG_BUY_PRICE, "Avg buy price ₹", draft.avgBuyPrice, onEvent, numeric = true, modifier = Modifier.weight(1f))
        }
        FormField(state, HoldingField.CURRENT_PRICE, "Current price ₹", draft.currentPrice, onEvent, numeric = true)
        FormField(
            state,
            HoldingField.SECTOR,
            "Sector (optional)",
            draft.sector,
            onEvent,
            placeholder = "e.g. Information Technology",
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("Asset type")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssetType.entries.forEach { type ->
                    NeoChip(
                        text = type.displayName,
                        selected = draft.assetType == type,
                        onClick = { onEvent(AddEditHoldingEvent.AssetTypeChanged(type)) },
                    )
                }
            }
        }
    }
}

/** Live preview hero: invested, current value and P&L update as the user types. */
@Composable
private fun LivePreview(state: AddEditHoldingUiState) {
    val invested = state.previewInvested
    val current = state.previewCurrent
    val draft = state.draft
    val label = draft.symbol.ifBlank { draft.name }.ifBlank { "New holding" }
    val white = Color.White
    HeroCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonogramAvatar(
                label = label,
                size = 32.dp,
                modifier = if (state.isEditMode) Modifier.sharedElementOrSelf(SharedKeys.avatar(draft.id)) else Modifier,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = draft.name.ifBlank { "New holding" }.uppercase(),
                style = AppTheme.typography.label,
                color = white,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .then(if (state.isEditMode) Modifier.sharedElementOrSelf(SharedKeys.name(draft.id)) else Modifier),
            )
            if (invested != null && current != null && invested > 0.0) {
                ChangeBadge((current - invested) / invested * 100.0, onHero = true)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PreviewNumber("Invested", invested, Modifier.weight(1f))
            PreviewNumber("Current", current, Modifier.weight(1f))
        }
        if (invested != null && current != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${signedCompact(current - invested)} P&L",
                style = AppTheme.typography.body,
                color = white.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun PreviewNumber(label: String, value: Double?, modifier: Modifier = Modifier) {
    Column(modifier) {
        SectionLabel(label, color = Color.White.copy(alpha = 0.9f))
        Text(
            text = value?.let { CurrencyFormatter.formatCompact(it) } ?: "—",
            style = AppTheme.typography.number,
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun FormField(
    state: AddEditHoldingUiState,
    field: HoldingField,
    label: String,
    value: String,
    onEvent: (AddEditHoldingEvent) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    numeric: Boolean = false,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
) {
    NeoTextField(
        value = value,
        onValueChange = { onEvent(AddEditHoldingEvent.FieldChanged(field, it)) },
        label = label,
        placeholder = placeholder,
        error = state.errors[field]?.message(),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text,
            capitalization = capitalization,
            imeAction = imeAction,
        ),
        fieldTag = "field_${field.name.lowercase()}",
        modifier = modifier.fillMaxWidth(),
    )
}

/** Sticky footer above the keyboard and navigation bar. */
@Composable
private fun SaveFooter(isSaving: Boolean, onSave: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.background)
            .drawBehind { drawRect(colors.border, size = Size(size.width, 1.dp.toPx())) }
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = AppTheme.spacing.screen, vertical = 12.dp),
    ) {
        NeoPopButton(
            text = "Save holding",
            onClick = onSave,
            loading = isSaving,
            modifier = Modifier.testTag("save_holding"),
        )
    }
}

// ---------- Previews ----------

@ScreenPreviews
@Composable
private fun AddHoldingPreview() {
    PortfolioAnalyzerTheme {
        AddEditHoldingContent(
            state = AddEditHoldingUiState(
                draft = HoldingDraft(
                    name = "Infosys",
                    symbol = "INFY",
                    quantity = "24",
                    avgBuyPrice = "1,537.50",
                    currentPrice = "1756.25",
                    sector = "IT Services",
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun AddHoldingErrorsPreview() {
    PortfolioAnalyzerTheme {
        AddEditHoldingContent(
            state = AddEditHoldingUiState(
                draft = HoldingDraft(name = "", quantity = "abc"),
                errors = mapOf(
                    HoldingField.NAME to com.sahil.portfolioanalyzer.domain.model.ValidationError.REQUIRED,
                    HoldingField.QUANTITY to com.sahil.portfolioanalyzer.domain.model.ValidationError.NOT_A_NUMBER,
                ),
            ),
            onEvent = {},
            onBack = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun EditHoldingLoadingPreview() {
    PortfolioAnalyzerTheme {
        AddEditHoldingContent(AddEditHoldingUiState(isEditMode = true, isLoading = true), {}, {})
    }
}

@ScreenPreviews
@Composable
private fun EditHoldingNotFoundPreview() {
    PortfolioAnalyzerTheme {
        AddEditHoldingContent(AddEditHoldingUiState(isEditMode = true, notFound = true), {}, {})
    }
}
