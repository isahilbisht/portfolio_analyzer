package com.sahil.portfolioanalyzer.ui.feature.importscreenshot

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.HoldingDraft
import com.sahil.portfolioanalyzer.domain.model.HoldingField
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase
import com.sahil.portfolioanalyzer.ui.components.AppBackground
import com.sahil.portfolioanalyzer.ui.components.MessageBanner
import com.sahil.portfolioanalyzer.ui.components.MonogramAvatar
import com.sahil.portfolioanalyzer.ui.components.NeoCheckbox
import com.sahil.portfolioanalyzer.ui.components.NeoChip
import com.sahil.portfolioanalyzer.ui.components.NeoIconButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopButton
import com.sahil.portfolioanalyzer.ui.components.NeoPopVariant
import com.sahil.portfolioanalyzer.ui.components.NeoTextField
import com.sahil.portfolioanalyzer.ui.components.SectionLabel
import com.sahil.portfolioanalyzer.ui.components.SheetHeader
import com.sahil.portfolioanalyzer.ui.components.TextAction
import com.sahil.portfolioanalyzer.ui.components.hardShadow
import com.sahil.portfolioanalyzer.ui.components.message
import com.sahil.portfolioanalyzer.ui.preview.PreviewData
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.NeoShapes
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ScreenPreviews
import com.sahil.portfolioanalyzer.ui.theme.accentGradientHorizontal
import com.sahil.portfolioanalyzer.util.AppError
import com.sahil.portfolioanalyzer.util.CurrencyFormatter
import kotlinx.coroutines.delay

@Composable
fun ImportScreenshotScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ImportViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnSaved by rememberUpdatedState(onSaved)
    LaunchedEffect(state.phase) {
        if (state.phase == ImportPhase.SAVED) currentOnSaved()
    }

    // Photo Picker: no storage permission needed. On devices without the system picker it
    // falls back to ACTION_OPEN_DOCUMENT automatically.
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onEvent(ImportEvent.ImagePicked(uri.toString()))
    }

    ImportScreenshotContent(
        state = state,
        onEvent = viewModel::onEvent,
        onPickImage = {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onBack = onBack,
    )
}

@Composable
fun ImportScreenshotContent(
    state: ImportUiState,
    onEvent: (ImportEvent) -> Unit,
    onPickImage: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reviewing = state.phase == ImportPhase.REVIEW || state.phase == ImportPhase.SAVING ||
        state.phase == ImportPhase.SAVED
    AppBackground(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            SheetHeader(
                title = "Import screenshot",
                onClose = onBack,
                closeDescription = "Back",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                trailing = {
                    if (reviewing) {
                        TextAction("Start over", onClick = { onEvent(ImportEvent.StartOver) }, enabled = !state.isBusy)
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }
                },
            )
            StepIndicator(
                current = currentStep(state),
                modifier = Modifier.padding(horizontal = AppTheme.spacing.screen, vertical = 8.dp),
            )
            if (reviewing) {
                ReviewList(state, onEvent, Modifier.weight(1f))
                SaveFooter(state, onEvent)
            } else {
                PickAndAnalyze(state, onEvent, onPickImage, Modifier.weight(1f))
            }
        }
    }
}

private enum class ImportStep(val label: String) { PICK("Pick"), ANALYZE("Analyze"), REVIEW("Review") }

private fun currentStep(state: ImportUiState): ImportStep = when (state.phase) {
    ImportPhase.IDLE -> if (state.imageUri == null) ImportStep.PICK else ImportStep.ANALYZE
    ImportPhase.ANALYZING -> ImportStep.ANALYZE
    ImportPhase.REVIEW, ImportPhase.SAVING, ImportPhase.SAVED -> ImportStep.REVIEW
}

/** PICK — ANALYZE — REVIEW. Done steps show a gain tick, the active one is filled with the gradient. */
@Composable
private fun StepIndicator(current: ImportStep, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ImportStep.entries.forEachIndexed { index, step ->
            val done = step.ordinal < current.ordinal
            val active = step == current
            val chipModifier = when {
                active -> Modifier.background(accentGradientHorizontal, NeoShapes.chip)
                done -> Modifier.background(colors.gainContainer, NeoShapes.chip)
                else -> Modifier.border(1.dp, colors.border, NeoShapes.chip)
            }
            val textColor = when {
                active -> Color.White
                done -> colors.onGainContainer
                else -> colors.textTertiary
            }
            Text(
                text = (if (done) "✓ " else "${index + 1} ") + step.label.uppercase(),
                style = AppTheme.typography.label,
                color = textColor,
                maxLines = 1,
                modifier = chipModifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
            if (index < ImportStep.entries.lastIndex) {
                Box(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .height(1.dp)
                        .background(if (done) colors.gain else colors.border),
                )
            }
        }
    }
}

// ---------- Pick and analyze ----------

@Composable
private fun PickAndAnalyze(
    state: ImportUiState,
    onEvent: (ImportEvent) -> Unit,
    onPickImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val analyzing = state.phase == ImportPhase.ANALYZING
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = AppTheme.spacing.screen, vertical = AppTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.lg),
    ) {
        if (!state.isAiConfigured) {
            MessageBanner(message = AppError.MissingApiKey.userMessage, isError = true)
        }

        ImageCard(imageUri = state.imageUri, analyzing = analyzing, onPickImage = onPickImage)

        if (analyzing) {
            AnalyzingStatus()
        } else {
            NeoPopButton(
                text = "Analyze with AI",
                onClick = { onEvent(ImportEvent.Analyze) },
                enabled = state.canAnalyze,
                shimmer = state.canAnalyze,
                leadingIcon = Icons.Outlined.AutoAwesome,
                modifier = Modifier.testTag("analyze_button"),
            )
            if (state.imageUri != null) {
                NeoPopButton(
                    text = "Choose another",
                    onClick = onPickImage,
                    variant = NeoPopVariant.Secondary,
                    leadingIcon = Icons.Outlined.AddPhotoAlternate,
                )
            }
        }

        if (state.errorMessage != null && !analyzing) {
            ErrorCard(
                message = state.errorMessage,
                showRetry = state.canAnalyze,
                onRetry = { onEvent(ImportEvent.Analyze) },
            )
        }

        Text(
            text = "Works best with a full holdings screen from Zerodha Kite, Groww, Upstox or " +
                "INDmoney. The image is sent to Google Gemini only when you tap Analyze, and " +
                "nothing is saved until you review it.",
            style = AppTheme.typography.body,
            color = AppTheme.colors.textTertiary,
        )
    }
}

/** Dashed-feel drop zone before a pick; the screenshot with a hard shadow after. */
@Composable
private fun ImageCard(imageUri: String?, analyzing: Boolean, onPickImage: () -> Unit) {
    val colors = AppTheme.colors
    if (imageUri == null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .hardShadow(NeoPopColors.HeroShadow)
                .background(colors.card, NeoShapes.card)
                .border(colors.cardBorderWidth, colors.cardBorder, NeoShapes.card)
                .clickable(onClickLabel = "Pick a screenshot", onClick = onPickImage)
                .padding(24.dp)
                .testTag("pick_image"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .hardShadow(NeoPopColors.BrandViolet, offset = 4.dp)
                    .background(NeoPopColors.BrandPink, NeoShapes.card),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = NeoPopColors.Ink, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Pick a portfolio screenshot", style = AppTheme.typography.title, color = colors.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                "From your gallery, with no storage permission needed",
                style = AppTheme.typography.body,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .hardShadow(NeoPopColors.HeroShadow)
                .background(colors.surface, NeoShapes.card)
                .border(colors.cardBorderWidth, colors.cardBorder, NeoShapes.card)
                .clipToBounds(),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Selected screenshot",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            if (analyzing) ScanOverlay()
        }
    }
}

/** A pink line sweeping down over the screenshot, with a soft trail. Static under reduce motion. */
@Composable
private fun ScanOverlay() {
    val reduceMotion = AppTheme.reduceMotion
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(NeoPopColors.Ink.copy(alpha = 0.35f)),
    ) {
        val travel = maxHeight
        val progress = if (reduceMotion) {
            0.5f
        } else {
            val transition = rememberInfiniteTransition(label = "scan")
            val value by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1_800, easing = LinearEasing), RepeatMode.Reverse),
                label = "scanProgress",
            )
            value
        }
        val trail = 48.dp
        Box(
            Modifier
                .fillMaxWidth()
                .height(trail)
                .offset(y = travel * progress - trail)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, NeoPopColors.BrandPink.copy(alpha = 0.35f))),
                ),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .offset(y = travel * progress)
                .background(NeoPopColors.BrandPink),
        )
    }
}

private val analyzingMessages = listOf("reading holdings…", "matching symbols…", "almost there…")

/** Cycling status text above a gradient progress bar that sweeps across. */
@Composable
private fun AnalyzingStatus() {
    val reduceMotion = AppTheme.reduceMotion
    var index by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_800)
            index = (index + 1) % analyzingMessages.size
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = AppTheme.colors.accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            AnimatedContent(
                targetState = analyzingMessages[index],
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn() togetherWith fadeOut()
                    } else {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    }
                },
                label = "analyzingMessage",
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            ) { message ->
                Text(message, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
            }
        }
        GradientProgressBar()
    }
}

@Composable
private fun GradientProgressBar() {
    val colors = AppTheme.colors
    val reduceMotion = AppTheme.reduceMotion
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(colors.surfaceElevated)
            .clipToBounds()
            .testTag("loading"),
    ) {
        val segment = maxWidth * 0.4f
        if (reduceMotion) {
            Box(Modifier.fillMaxSize().background(accentGradientHorizontal))
        } else {
            val transition = rememberInfiniteTransition(label = "progress")
            val position by transition.animateFloat(
                initialValue = -0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1_200, easing = LinearEasing)),
                label = "progressPosition",
            )
            Box(
                Modifier
                    .width(segment)
                    .fillMaxHeight()
                    .offset(x = maxWidth * position)
                    .background(accentGradientHorizontal),
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String, showRetry: Boolean, onRetry: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("import_error")
            .background(colors.lossContainer, NeoShapes.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = colors.onLossContainer, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(message, style = AppTheme.typography.body, color = colors.onLossContainer)
        }
        if (showRetry) {
            NeoPopButton("Retry", onClick = onRetry, variant = NeoPopVariant.Secondary, fillWidth = false)
        }
    }
}

// ---------- Review ----------

@Composable
private fun ReviewList(
    state: ImportUiState,
    onEvent: (ImportEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    LazyColumn(
        modifier = modifier.imePadding(),
        contentPadding = PaddingValues(horizontal = AppTheme.spacing.screen, vertical = AppTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI",
                                style = AppTheme.typography.label,
                                color = NeoPopColors.OnPop,
                                modifier = Modifier
                                    .background(NeoPopColors.Pop, NeoShapes.chip)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            SectionLabel("Extracted")
                        }
                        val count = state.items.size
                        Text(
                            text = "$count holding${if (count == 1) "" else "s"} found",
                            style = AppTheme.typography.headline,
                            color = colors.textPrimary,
                        )
                    }
                    if (state.imageUri != null) {
                        AsyncImage(
                            model = state.imageUri,
                            contentDescription = "Imported screenshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 56.dp, height = 80.dp)
                                .hardShadow(NeoPopColors.HeroShadow, offset = 4.dp)
                                .background(colors.surface),
                        )
                    }
                }
                Text(
                    "Check the numbers, fill any gaps and untick anything you don't want to save.",
                    style = AppTheme.typography.body,
                    color = colors.textSecondary,
                )
                if (state.errorMessage != null) {
                    MessageBanner(message = state.errorMessage, isError = true)
                }
                val allSelected = state.items.isNotEmpty() && state.items.all { it.selected }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeoCheckbox(
                        checked = allSelected,
                        onCheckedChange = { onEvent(ImportEvent.SelectAll(it)) },
                        contentDescription = "Select all",
                        enabled = !state.isBusy,
                    )
                    Text("SELECT ALL", style = AppTheme.typography.labelLarge, color = colors.textPrimary)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${state.selectedCount} of ${state.items.size}",
                        style = AppTheme.typography.body,
                        color = colors.textTertiary,
                    )
                }
            }
        }
        items(state.items, key = { it.key }) { item ->
            ReviewItemCard(item = item, enabled = !state.isBusy, onEvent = onEvent)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewItemCard(
    item: ReviewItem,
    enabled: Boolean,
    onEvent: (ImportEvent) -> Unit,
) {
    val colors = AppTheme.colors
    var expanded by rememberSaveable(item.key) { mutableStateOf(item.hasMissingNumbers) }
    LaunchedEffect(item.errors) {
        if (item.errors.isNotEmpty()) expanded = true
    }
    val arrowRotation = if (expanded) 180f else 0f
    val borderColor = when {
        item.errors.isNotEmpty() -> colors.loss
        item.selected -> colors.accent
        else -> colors.cardBorder
    }
    val borderWidth = if (item.errors.isNotEmpty() || item.selected) 1.5.dp else colors.cardBorderWidth

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_item_${item.key}")
            .background(colors.card, NeoShapes.card)
            .border(borderWidth, borderColor, NeoShapes.card),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NeoCheckbox(
                checked = item.selected,
                onCheckedChange = { onEvent(ImportEvent.ItemToggled(item.key)) },
                contentDescription = "Include ${item.draft.name.ifBlank { "holding" }}",
                enabled = enabled,
            )
            MonogramAvatar(label = item.draft.symbol.ifBlank { item.draft.name }, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.draft.name.ifBlank { "Unnamed holding" },
                    style = AppTheme.typography.title,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = summaryLine(item.draft),
                    style = AppTheme.typography.body,
                    color = if (item.hasMissingNumbers) colors.warning else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.hasMissingNumbers) {
                Icon(
                    Icons.Outlined.WarningAmber,
                    contentDescription = "Missing values",
                    tint = colors.warning,
                    modifier = Modifier.size(20.dp),
                )
            }
            NeoIconButton(onClick = { expanded = !expanded }) {
                Icon(
                    Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Edit values",
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(arrowRotation),
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ReviewField(item, HoldingField.NAME, "Name", item.draft.name, enabled, onEvent)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReviewField(item, HoldingField.SYMBOL, "Symbol", item.draft.symbol, enabled, onEvent, Modifier.weight(1f))
                    ReviewField(item, HoldingField.SECTOR, "Sector", item.draft.sector, enabled, onEvent, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReviewField(
                        item, HoldingField.QUANTITY, "Qty", item.draft.quantity, enabled, onEvent,
                        Modifier.weight(1f), numeric = true,
                    )
                    ReviewField(
                        item, HoldingField.AVG_BUY_PRICE, "Avg ₹", item.draft.avgBuyPrice, enabled, onEvent,
                        Modifier.weight(1f), numeric = true,
                    )
                    ReviewField(
                        item, HoldingField.CURRENT_PRICE, "LTP ₹", item.draft.currentPrice, enabled, onEvent,
                        Modifier.weight(1f), numeric = true,
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AssetType.entries.forEach { type ->
                        NeoChip(
                            text = type.displayName,
                            selected = item.draft.assetType == type,
                            onClick = { onEvent(ImportEvent.AssetTypeChanged(item.key, type)) },
                            enabled = enabled,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewField(
    item: ReviewItem,
    field: HoldingField,
    label: String,
    value: String,
    enabled: Boolean,
    onEvent: (ImportEvent) -> Unit,
    modifier: Modifier = Modifier,
    numeric: Boolean = false,
) {
    NeoTextField(
        value = value,
        onValueChange = { onEvent(ImportEvent.FieldChanged(item.key, field, it)) },
        label = label,
        error = item.errors[field]?.message(),
        enabled = enabled,
        compact = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text,
            imeAction = ImeAction.Next,
        ),
        fieldTag = "review_${item.key}_${field.name.lowercase()}",
        modifier = modifier.fillMaxWidth(),
    )
}

/** Sticky footer with the save button; the count rolls when the selection changes. */
@Composable
private fun SaveFooter(state: ImportUiState, onEvent: (ImportEvent) -> Unit) {
    val colors = AppTheme.colors
    val reduceMotion = AppTheme.reduceMotion
    Box(
        Modifier
            .fillMaxWidth()
            .background(colors.background)
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = AppTheme.spacing.screen, vertical = 12.dp),
    ) {
        NeoPopButton(
            onClick = { onEvent(ImportEvent.SaveSelected) },
            enabled = state.selectedCount > 0,
            loading = state.isBusy,
            shimmer = state.selectedCount > 0,
            modifier = Modifier.testTag("save_selected"),
        ) { contentColor ->
            Text("SAVE ", style = AppTheme.typography.labelLarge, color = contentColor)
            AnimatedContent(
                targetState = state.selectedCount,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn() togetherWith fadeOut()
                    } else if (targetState > initialState) {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    } else {
                        (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                    }
                },
                label = "saveCount",
            ) { count ->
                Text("$count", style = AppTheme.typography.labelLarge, color = contentColor)
            }
            Text(
                if (state.selectedCount == 1) " HOLDING" else " HOLDINGS",
                style = AppTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

private fun summaryLine(draft: HoldingDraft): String {
    val quantity = UpsertHoldingUseCase.parseNumber(draft.quantity)
    val price = UpsertHoldingUseCase.parseNumber(draft.currentPrice)
    val parts = buildList {
        add(draft.assetType.displayName)
        if (draft.symbol.isNotBlank()) add(draft.symbol)
        add(
            if (quantity != null && price != null) {
                "${CurrencyFormatter.formatQuantity(quantity)} × ${CurrencyFormatter.format(price)}"
            } else {
                "Missing values"
            },
        )
    }
    return parts.joinToString(" · ")
}

// ---------- Previews ----------

private val previewItems = PreviewData.extracted.mapIndexed { index, holding ->
    ReviewItem(
        key = index,
        selected = index != 1,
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

@ScreenPreviews
@Composable
private fun ImportIdlePreview() {
    PortfolioAnalyzerTheme {
        ImportScreenshotContent(ImportUiState(), {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun ImportAnalyzingPreview() {
    PortfolioAnalyzerTheme {
        ImportScreenshotContent(ImportUiState(imageUri = "content://preview", phase = ImportPhase.ANALYZING), {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun ImportErrorPreview() {
    PortfolioAnalyzerTheme {
        ImportScreenshotContent(
            ImportUiState(imageUri = "content://preview", errorMessage = AppError.Http(429).userMessage),
            {}, {}, {},
        )
    }
}

@ScreenPreviews
@Composable
private fun ImportMissingKeyPreview() {
    PortfolioAnalyzerTheme {
        ImportScreenshotContent(ImportUiState(isAiConfigured = false), {}, {}, {})
    }
}

@ScreenPreviews
@Composable
private fun ImportReviewPreview() {
    PortfolioAnalyzerTheme {
        ImportScreenshotContent(
            ImportUiState(imageUri = "content://preview", phase = ImportPhase.REVIEW, items = previewItems),
            {}, {}, {},
        )
    }
}
