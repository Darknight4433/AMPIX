package com.example.ampix.domain

import com.example.ampix.data.SettingsRepository
import kotlin.math.abs

class DetectionEngine(private val settings: SettingsRepository) {

    fun classify(magnitude: Float, currentLevel: AlertLevel): AlertLevel {
        val adjustedMagnitude = abs(magnitude - settings.baselineField)
        val dangerThreshold = settings.dangerThreshold
        
        // Hysteresis margin (5% of danger threshold)
        val margin = dangerThreshold * 0.05f
        
        val targetLevel = when {
            adjustedMagnitude >= dangerThreshold -> AlertLevel.Danger
            adjustedMagnitude >= dangerThreshold * 0.5f -> AlertLevel.Warning
            adjustedMagnitude >= dangerThreshold * 0.25f -> AlertLevel.Caution
            else -> AlertLevel.Safe
        }
        
        // Only downgrade level if it's significantly below the current threshold
        return if (targetLevel.priority < currentLevel.priority) {
            val downgradeThreshold = when (currentLevel) {
                AlertLevel.Danger -> dangerThreshold - margin
                AlertLevel.Warning -> dangerThreshold * 0.5f - margin
                AlertLevel.Caution -> dangerThreshold * 0.25f - margin
                else -> 0f
            }
            if (adjustedMagnitude > downgradeThreshold) currentLevel else targetLevel
        } else {
            targetLevel
        }
    }
    
    // Thresholds:
    // Safe: Delta < 25% of danger threshold (approx < 50 uT if danger=200)
    // Caution: 25% - 50%
    // Warning: 50% - 100%
    // Danger: > 100%
}
