package com.example.satellitetracker.model

data class SatellitePosition(
    val satelliteName: String,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val timestamp: String
)