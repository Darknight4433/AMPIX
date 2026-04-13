package com.example.ampix.domain

import androidx.compose.ui.graphics.Color

sealed class AlertLevel(
    val label: String,
    val color: Color,
    val description: String,
    val priority: Int
) {
    object Safe : AlertLevel(
        label = "SAFE",
        color = Color(0xFF00FF87),
        description = "Environment is stable. No significant magnetic activity detected.",
        priority = 0
    )

    object Caution : AlertLevel(
        label = "CAUTION",
        color = Color(0xFFFFD60A),
        description = "Minor anomaly detected. Possible battery or small electronic nearby.",
        priority = 1
    )

    object Warning : AlertLevel(
        label = "WARNING",
        color = Color(0xFFFF6B35),
        description = "Elevated magnetic field detected. Potential live wiring nearby.",
        priority = 2
    )

    object Danger : AlertLevel(
        label = "DANGER",
        color = Color(0xFFFF073A),
        description = "Extreme field detected! High risk of electrical leakage or hazard.",
        priority = 3
    )
}
