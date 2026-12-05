package com.sahil.portfolioanalyzer.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sahil.portfolioanalyzer.domain.model.AssetType

@Entity(tableName = "holdings")
data class HoldingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val symbol: String?,
    @ColumnInfo(name = "asset_type") val assetType: AssetType,
    val quantity: Double,
    @ColumnInfo(name = "avg_buy_price") val avgBuyPrice: Double,
    @ColumnInfo(name = "current_price") val currentPrice: Double,
    val sector: String?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
