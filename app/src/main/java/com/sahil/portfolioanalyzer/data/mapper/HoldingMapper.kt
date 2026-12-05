package com.sahil.portfolioanalyzer.data.mapper

import com.sahil.portfolioanalyzer.data.local.HoldingEntity
import com.sahil.portfolioanalyzer.data.remote.dto.ExtractedHoldingDto
import com.sahil.portfolioanalyzer.domain.model.AssetType
import com.sahil.portfolioanalyzer.domain.model.ExtractedHolding
import com.sahil.portfolioanalyzer.domain.model.Holding

fun HoldingEntity.toDomain(): Holding = Holding(
    id = id,
    name = name,
    symbol = symbol,
    assetType = assetType,
    quantity = quantity,
    avgBuyPrice = avgBuyPrice,
    currentPrice = currentPrice,
    sector = sector,
    updatedAt = updatedAt,
)

fun Holding.toEntity(): HoldingEntity = HoldingEntity(
    id = id,
    name = name,
    symbol = symbol,
    assetType = assetType,
    quantity = quantity,
    avgBuyPrice = avgBuyPrice,
    currentPrice = currentPrice,
    sector = sector,
    updatedAt = updatedAt,
)

/** Returns null for rows without a usable name. */
fun ExtractedHoldingDto.toDomainOrNull(): ExtractedHolding? {
    val cleanName = name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return ExtractedHolding(
        name = cleanName,
        symbol = symbol?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) },
        assetType = AssetType.fromRaw(assetType),
        quantity = quantity?.takeIf { it.isFinite() },
        avgBuyPrice = avgBuyPrice?.takeIf { it.isFinite() },
        currentPrice = currentPrice?.takeIf { it.isFinite() },
        sector = sector?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) },
    )
}
