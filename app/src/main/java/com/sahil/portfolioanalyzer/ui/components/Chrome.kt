package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import com.sahil.portfolioanalyzer.ui.theme.accentGradientHorizontal

/** One bottom-bar destination. */
data class NeoNavItem(val label: String, val icon: ImageVector)

/**
 * Solid strip with a 1dp top border. The selected tab has a 3dp violet → pink bar above its
 * icon and a label in the primary text colour; the others use the tertiary colour.
 */
@Composable
fun NeoBottomBar(
    items: List<NeoNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .drawBehind { drawRect(colors.border, size = Size(size.width, 1.dp.toPx())) }
            .navigationBarsPadding()
            .height(68.dp),
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val tint = if (selected) colors.textPrimary else colors.textTertiary
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 68.dp)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .drawBehind {
                        if (selected) {
                            val inset = 16.dp.toPx()
                            drawRect(
                                brush = accentGradientHorizontal,
                                topLeft = Offset(inset, 0f),
                                size = Size(size.width - inset * 2, 3.dp.toPx()),
                            )
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(item.icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(4.dp))
                Text(item.label.uppercase(), style = AppTheme.typography.label, color = tint, maxLines = 1)
            }
        }
    }
}

/** Snackbar host that renders [NeoSnackbar]s. */
@Composable
fun NeoSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data -> NeoSnackbar(data) }
}

/** Sharp inverted snackbar with a hard offset shadow and a pink action. */
@Composable
fun NeoSnackbar(data: SnackbarData, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val actionColor = if (colors.isDark) NeoPopColors.PinkEdgeRight else NeoPopColors.BrandPink
    Row(
        modifier = modifier
            .padding(horizontal = AppTheme.spacing.screen, vertical = 12.dp)
            .fillMaxWidth()
            .hardShadow(NeoPopColors.HeroViolet, offset = 4.dp)
            .background(colors.snackbar)
            .heightIn(min = 52.dp)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = data.visuals.message,
            style = AppTheme.typography.body,
            color = colors.onSnackbar,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
        )
        data.visuals.actionLabel?.let { action ->
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { data.performAction() }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(action.uppercase(), style = AppTheme.typography.labelLarge, color = actionColor)
            }
        }
        if (data.visuals.withDismissAction) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(role = Role.Button, onClickLabel = "Dismiss") { data.dismiss() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "Dismiss", tint = colors.onSnackbar, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Large serif screen title with an optional subtitle and trailing actions. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable () -> Unit = {},
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = AppTheme.typography.headline,
                color = AppTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            if (subtitle != null) {
                Text(subtitle, style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
            }
        }
        actions()
    }
}

/** Header of full-screen sheets: a close button, a centred uppercase title, a trailing slot. */
@Composable
fun SheetHeader(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeDescription: String = "Close",
    trailing: @Composable () -> Unit = { Spacer(Modifier.size(48.dp)) },
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NeoIconButton(onClick = onClose) {
            Icon(Icons.Outlined.Close, contentDescription = closeDescription, tint = AppTheme.colors.textPrimary, modifier = Modifier.size(20.dp))
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                text = title.uppercase(),
                style = AppTheme.typography.label,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        trailing()
    }
}

/** A text action in the label style, for headers ("START OVER", "SEE ALL →"). */
@Composable
fun TextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            style = AppTheme.typography.label,
            color = if (enabled) AppTheme.colors.accent else AppTheme.colors.textTertiary,
        )
    }
}

@ThemePreviews
@Composable
private fun ChromePreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(Modifier.padding(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                SheetHeader("Add holding", onClose = {}, modifier = Modifier.padding(horizontal = 20.dp))
                ScreenHeader("Holdings", subtitle = "10 of 10 assets · ₹12.48 L", modifier = Modifier.padding(horizontal = 20.dp))
                Row(Modifier.padding(horizontal = 20.dp)) { TextAction("See all →", onClick = {}) }
                NeoBottomBar(
                    items = listOf(
                        NeoNavItem("Dashboard", Icons.Outlined.Dashboard),
                        NeoNavItem("Holdings", Icons.Outlined.AccountBalanceWallet),
                        NeoNavItem("Insights", Icons.Outlined.AutoAwesome),
                    ),
                    selectedIndex = 0,
                    onSelect = {},
                )
                Spacer(Modifier.width(1.dp))
            }
        }
    }
}
