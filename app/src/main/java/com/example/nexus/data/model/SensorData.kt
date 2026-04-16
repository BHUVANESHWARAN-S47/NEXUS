package com.example.nexus.data.model

data class SensorData(
    val coPpm: Int = 0,
    val h2sPpm: Int = 0,
    val fallRiskPercent: Float = 0f,
    val fallCountToday: Int = 0,
    val timestamp: Long = 0
)
