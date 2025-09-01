package com.example.satellitetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TleDao {
    @Query("SELECT * FROM tle_data ORDER BY timestamp DESC")
    fun getAllTles(): Flow<List<TleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTle(tle: TleEntity)

    @Delete
    suspend fun deleteTle(tle: TleEntity)

    @Query("DELETE FROM tle_data")
    suspend fun deleteAllTles()
}