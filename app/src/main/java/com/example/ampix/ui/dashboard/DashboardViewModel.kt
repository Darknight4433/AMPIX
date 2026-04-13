package com.example.ampix.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampix.data.MagnetometerRepository
import com.example.ampix.data.SettingsRepository
import com.example.ampix.data.db.AppDatabase
import com.example.ampix.data.db.SpikeEvent
import com.example.ampix.data.model.MagneticReading
import com.example.ampix.domain.AlertLevel
import com.example.ampix.domain.DetectionEngine
import com.example.ampix.util.AlertManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: MagnetometerRepository,
    private val settings: SettingsRepository,
    private val database: AppDatabase,
    private val alertManager: AlertManager
) : ViewModel() {

    private val detectionEngine = DetectionEngine(settings)
    
    private val _reading = MutableStateFlow(MagneticReading(0f, 0f, 0f, 0f))
    val reading: StateFlow<MagneticReading> = _reading.asStateFlow()

    private val _alertLevel = MutableStateFlow<AlertLevel>(AlertLevel.Safe)
    val alertLevel: StateFlow<AlertLevel> = _alertLevel.asStateFlow()

    private val _graphHistory = MutableStateFlow<List<Float>>(emptyList())
    val graphHistory: StateFlow<List<Float>> = _graphHistory.asStateFlow()

    // Tracking for spike persistence
    private var spikeStartTime = 0L
    private var peakMagnitude = 0f
    private var peakLevel: AlertLevel = AlertLevel.Safe
    private var isCurrentlyInSpike = false

    init {
        viewModelScope.launch {
            repository.getSensorFlow().collect { newReading ->
                _reading.value = newReading
                
                val currentLevel = _alertLevel.value
                val newLevel = detectionEngine.classify(newReading.magnitude, currentLevel)
                
                if (newLevel != currentLevel) {
                    _alertLevel.value = newLevel
                    alertManager.triggerAlert(newLevel)
                }
                
                updateGraph(newReading.magnitude)
                handleSpikeRecording(newReading, newLevel)
            }
        }
    }

    fun calibrate() {
        settings.baselineField = _reading.value.magnitude
    }

    private fun updateGraph(magnitude: Float) {
        val currentList = _graphHistory.value
        val newList = if (currentList.size >= 120) {
            currentList.drop(1) + magnitude
        } else {
            currentList + magnitude
        }
        _graphHistory.value = newList
    }

    private fun handleSpikeRecording(reading: MagneticReading, level: AlertLevel) {
        if (level.priority >= AlertLevel.Warning.priority) {
            if (!isCurrentlyInSpike) {
                isCurrentlyInSpike = true
                spikeStartTime = System.currentTimeMillis()
                peakMagnitude = reading.magnitude
                peakLevel = level
            } else {
                if (reading.magnitude > peakMagnitude) {
                    peakMagnitude = reading.magnitude
                    peakLevel = level
                }
            }
        } else {
            if (isCurrentlyInSpike) {
                // Spike ended
                val duration = System.currentTimeMillis() - spikeStartTime
                if (duration > 500) { // Only log spikes longer than 0.5s
                    saveSpike(spikeStartTime, peakMagnitude, peakLevel, duration)
                }
                isCurrentlyInSpike = false
                peakMagnitude = 0f
                peakLevel = AlertLevel.Safe
            }
        }
    }

    private fun saveSpike(time: Long, peak: Float, level: AlertLevel, duration: Long) {
        viewModelScope.launch {
            database.spikeEventDao().insertSpike(
                SpikeEvent(
                    timestamp = time,
                    peakMagnitude = peak,
                    level = level.label,
                    durationMs = duration
                )
            )
        }
    }
}
