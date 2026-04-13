package com.example.ampix.data.model

data class MagneticReading(
    val x: Float,
    val y: Float,
    val z: Float,
    val magnitude: Float,
    val timestamp: Long = System.currentTimeMillis()
)
