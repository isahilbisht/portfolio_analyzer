package com.sahil.portfolioanalyzer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.model.RiskFlag
import com.sahil.portfolioanalyzer.ui.preview.PreviewData
import com.sahil.portfolioanalyzer.ui.theme.AppTheme
import com.sahil.portfolioanalyzer.ui.theme.AvatarPalette
import com.sahil.portfolioanalyzer.ui.theme.NeoPopColors
import com.sahil.portfolioanalyzer.ui.theme.NeoShapes
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import com.sahil.portfolioanalyzer.ui.theme.ThemePreviews
import com.sahil.portfolioanalyzer.util.CurrencyFormatter
import kotlin.math.abs

/**
 * Circle with the first two letters of [label]. The colour is picked from the chart palette by
 * a hash of the label, so a symbol always gets the same colour.
 */
@Composable
fun MonogramAvatar(
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val color = AvatarPalette[abs(label.uppercase().hashCode()) % AvatarPalette.size]
    val textColor = if (color.luminance() > 0.4f) NeoPopColors.Ink else NeoPopColors.White
    val letters = label.filter { it.isLetterOrDigit() }.take(2).uppercase().ifEmpty { "•" }
    Box(
        modifier = modifier
            .size(size)
            .background(color, NeoShapes.avatar)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(letters, style = AppTheme.typography.title.copy(fontSize = AppTheme.typography.title.fontSize * (size.value / 40f)), color = textColor)
    }
}

/** "shares" for stocks, "units" for everything else. */
fun AssetType.unitLabel(): String = when (this) {
    AssetType.EQUITY -> "shares"
    AssetType.CRYPTO -> "coins"
    else -> "units"
}

/** Price without paise when it is a whole number: ₹2,410 or ₹58.40. */
fun formatPrice(price: Double): String =
    CurrencyFormatter.format(price, fractionDigits = if (price % 1.0 == 0.0) 0 else 2)

/** "24 shares · avg ₹2,410". */
fun Holding.quantityLine(): String =
    "${CurrencyFormatter.formatQuantity(quantity)} ${assetType.unitLabel()} · avg ${formatPrice(avgBuyPrice)}"

/**
 * A 72dp holding row: monogram, name, quantity line, serif value and a P&L badge. The avatar
 * and name are shared elements, so they fly into the edit screen.
 */
@Composable
fun HoldingRow(
    holding: Holding,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = Color.Transparent,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .then(if (onClick != null) Modifier.clickable(onClickLabel = "Edit ${holding.displayLabel}", onClick = onClick) else Modifier)
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MonogramAvatar(
            label = holding.displayLabel,
            modifier = Modifier.sharedElementOrSelf(SharedKeys.avatar(holding.id)),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = holding.name,
                style = AppTheme.typography.title,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.sharedElementOrSelf(SharedKeys.name(holding.id)),
            )
            Text(
                text = holding.quantityLine(),
                style = AppTheme.typography.body,
                color = colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = CurrencyFormatter.format(holding.currentValue, fractionDigits = 0),
                style = AppTheme.typography.numberSmall,
                color = colors.textPrimary,
                maxLines = 1,
            )
            ChangeBadge(holding.pnlPercent)
        }
    }
}

/** The short category shown above a risk flag. */
fun RiskFlag.category(): String = when (this) {
    is RiskFlag.HoldingConcentration -> "Concentration"
    is RiskFlag.SectorConcentration -> "Sector tilt"
    is RiskFlag.HighCryptoExposure -> "Crypto"
    is RiskFlag.TooFewHoldings -> "Diversification"
    RiskFlag.NoDebtAllocation -> "Asset mix"
}

/** Sharp card with a warning (or loss, for high severity) stripe on its left edge. */
@Composable
fun RiskFlagCard(flag: RiskFlag, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val accent = if (flag.severity == RiskFlag.Severity.HIGH) colors.loss else colors.warning
    BentoCard(
        modifier = modifier
            .widthIn(min = 176.dp, max = 220.dp)
            .heightIn(min = 112.dp),
        label = flag.category(),
        labelColor = accent,
        stripe = accent,
        contentPadding = 12.dp,
    ) {
        Text(
            text = flag.title,
            style = AppTheme.typography.body,
            color = colors.textPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@ThemePreviews
@Composable
private fun HoldingRowPreview() {
    PortfolioAnalyzerTheme {
        AppBackground {
            Column(Modifier.padding(vertical = 20.dp)) {
                PreviewData.holdings.take(3).forEach { HoldingRow(it, onClick = {}) }
                LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(PreviewData.summary.riskFlags) { RiskFlagCard(it, Modifier.width(200.dp)) }
                }
            }
        }
    }
}
