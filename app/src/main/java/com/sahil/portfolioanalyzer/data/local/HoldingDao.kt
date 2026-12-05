package com.sahil.portfolioanalyzer.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HoldingDao {

    @Query("SELECT * FROM holdings ORDER BY updated_at DESC, id DESC")
    fun observeAll(): Flow<List<HoldingEntity>>

    @Query("SELECT * FROM holdings WHERE id = :id")
    fun observeById(id: Long): Flow<HoldingEntity?>

    @Query("SELECT * FROM holdings WHERE id = :id")
    suspend fun getById(id: Long): HoldingEntity?

    /** Returns the new row id, or -1 when an existing row was updated. */
    @Upsert
    suspend fun upsert(holding: HoldingEntity): Long

    @Upsert
    suspend fun upsertAll(holdings: List<HoldingEntity>)

    @Query("DELETE FROM holdings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM holdings")
    suspend fun count(): Int
}
