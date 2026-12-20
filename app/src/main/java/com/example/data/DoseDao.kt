package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseDao {
    @Query("SELECT * FROM dose_records ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DoseRecord>>

    @Query("SELECT * FROM dose_records WHERE dateKey = :dateKey LIMIT 1")
    fun observeByDate(dateKey: String): Flow<DoseRecord?>

    @Query("SELECT * FROM dose_records WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDate(dateKey: String): DoseRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: DoseRecord)

    @Query("DELETE FROM dose_records WHERE dateKey = :dateKey")
    suspend fun deleteByDate(dateKey: String)

    @Query("DELETE FROM dose_records")
    suspend fun deleteAll()
}
