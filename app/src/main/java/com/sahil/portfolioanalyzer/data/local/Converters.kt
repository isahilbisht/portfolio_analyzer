package com.sahil.portfolioanalyzer.data.local

import androidx.room.TypeConverter
import com.sahil.portfolioanalyzer.domain.model.AssetType
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

class Converters {

    @TypeConverter
    fun fromAssetType(type: AssetType): String = type.name

    @TypeConverter
    fun toAssetType(raw: String): AssetType = AssetType.fromRaw(raw)

    @TypeConverter
    fun fromStringList(values: List<String>): String = json.encodeToString(stringList, values)

    @TypeConverter
    fun toStringList(raw: String): List<String> = try {
        json.decodeFromString(stringList, raw)
    } catch (_: SerializationException) {
        emptyList()
    } catch (_: IllegalArgumentException) {
        emptyList()
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
        val stringList = ListSerializer(String.serializer())
    }
}
