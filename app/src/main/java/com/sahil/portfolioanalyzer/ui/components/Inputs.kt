package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.NeoShapes
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews

/**
 * Sharp text input: uppercase label above, 1.5dp border that turns pink on focus, inline error
 * in the loss colour. [fieldTag] goes on the editable node, for UI tests.
 */
@Composable
fun NeoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    error: String? = null,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    fieldTag: String? = null,
) {
    val colors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> colors.loss
        focused -> colors.focus
        else -> colors.cardBorder
    }
    val labelColor = when {
        error != null -> colors.loss
        focused -> colors.accentSoft
        else -> colors.textSecondary
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label != null) SectionLabel(label, color = labelColor)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = AppTheme.typography.body.copy(color = if (enabled) colors.textPrimary else colors.textTertiary),
            cursorBrush = SolidColor(colors.focus),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fieldTag != null) Modifier.testTag(fieldTag) else Modifier)
                .semantics {
                    if (label != null) contentDescription = label
                    if (error != null) error(error)
                },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .background(colors.card, NeoShapes.input)
                        .border(1.5.dp, borderColor, NeoShapes.input)
                        .heightIn(min = if (compact) 40.dp else 48.dp)
                        .padding(horizontal = if (compact) 8.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        Icon(leadingIcon, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = AppTheme.typography.body, color = colors.textTertiary, maxLines = 1)
                        }
                        innerTextField()
                    }
                }
            },
        )
        if (error != null) {
            Text(error, style = AppTheme.typography.body.copy(fontSize = AppTheme.typography.label.fontSize * 1.1f), color = colors.loss)
        }
    }
}

/** Sharp filter / choice chip. Selected chips are filled violet with white text. */
@Composable
fun NeoChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AppTheme.colors
    val haptics = rememberHaptics()
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            style = AppTheme.typography.label,
            color = if (selected) NeoPopColors.White else colors.textSecondary,
            maxLines = 1,
            modifier = Modifier
                .then(
                    if (selected) {
                        Modifier.background(NeoPopColors.HeroViolet, NeoShapes.chip)
                    } else {
                        Modifier
                            .background(colors.card, NeoShapes.chip)
                            .border(colors.cardBorderWidth, colors.cardBorder, NeoShapes.chip)
                    },
                )
                .heightIn(min = 36.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

/** Square NeoPOP checkbox: checked is a pink face with a white tick and a bevel. */
@Composable
fun NeoCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AppTheme.colors
    val haptics = rememberHaptics()
    val uncheckedBorder = colors.textTertiary
    val uncheckedFace = colors.card
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = {
                    haptics.tick()
                    onCheckedChange(it)
                },
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(24.dp)
                .drawBehind {
                    val edge = 3.dp.toPx()
                    val face = size.width - edge
                    if (checked) {
                        drawRect(NeoPopColors.PinkEdgeRight, Offset(face, edge), Size(edge, face))
                        drawRect(NeoPopColors.PinkEdgeBottom, Offset(edge, face), Size(face, edge))
                        drawRect(NeoPopColors.BrandPink, Offset.Zero, Size(face, face))
                        val tick = Path().apply {
                            moveTo(face * 0.22f, face * 0.53f)
                            lineTo(face * 0.42f, face * 0.73f)
                            lineTo(face * 0.80f, face * 0.30f)
                        }
                        drawPath(tick, NeoPopColors.White, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Square))
                    } else {
                        val stroke = 1.5.dp.toPx()
                        drawRect(uncheckedFace, Offset.Zero, Size(face, face))
                        drawRect(
                            uncheckedBorder,
                            Offset(stroke / 2, stroke / 2),
                            Size(face - stroke, face - stroke),
                            style = Stroke(stroke),
                        )
                    }
                },
        )
    }
}

/**
 * NeoPOP segmented control: the selected segment is raised with violet bevel edges, the others
 * are flat. A haptic tick plays on change.
 */
@Composable
fun NeoSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val haptics = rememberHaptics()
    val thumb = if (colors.isDark) colors.surfaceElevated else colors.card
    val container = if (colors.isDark) colors.surface else colors.surfaceElevated
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(container, NeoShapes.card)
            .border(colors.cardBorderWidth, colors.cardBorder, NeoShapes.card)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = {
                            if (!selected) {
                                haptics.tick()
                                onSelected(index)
                            }
                        },
                    )
                    .drawBehind {
                        if (selected) {
                            val edge = 3.dp.toPx()
                            drawRect(NeoPopColors.VioletEdgeRight, Offset(size.width - edge, edge), Size(edge, size.height - edge))
                            drawRect(NeoPopColors.VioletEdgeBottom, Offset(edge, size.height - edge), Size(size.width - edge, edge))
                            drawRect(thumb, Offset.Zero, Size(size.width - edge, size.height - edge))
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.uppercase(),
                    style = AppTheme.typography.label,
                    color = if (selected) colors.textPrimary else colors.textTertiary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun InputsPreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                var text by remember { mutableStateOf("") }
                NeoTextField(text, { text = it }, placeholder = "search stocks, funds…", leadingIcon = Icons.Outlined.Search)
                NeoTextField("Infosys", {}, label = "Name")
                NeoTextField("abc", {}, label = "Quantity", error = "Enter a valid number")
                var sort by remember { mutableIntStateOf(0) }
                NeoSegmentedControl(listOf("Value", "Returns", "A–Z"), sort, { sort = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeoChip("All", selected = true, onClick = {})
                    NeoChip("Equity", selected = false, onClick = {})
                }
                Row {
                    var checked by remember { mutableStateOf(true) }
                    NeoCheckbox(checked, { checked = it }, "Select")
                    NeoCheckbox(false, {}, "Select")
                }
            }
        }
    }
}

