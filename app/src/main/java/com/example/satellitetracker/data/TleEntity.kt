package com.example.satellitetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tle_data")
data class TleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val satelliteName: String,
    val line1: String,
    val line2: String,
    val timestamp: Long = System.currentTimeMillis()
)