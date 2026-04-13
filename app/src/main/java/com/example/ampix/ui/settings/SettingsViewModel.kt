package com.example.ampix.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampix.data.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val settings: SettingsRepository) : ViewModel() {

    private val _isCalibrating = MutableStateFlow(false)
    val isCalibrating: StateFlow<Boolean> = _isCalibrating.asStateFlow()

    val soundEnabled = MutableStateFlow(settings.soundEnabled)
    val vibrationEnabled = MutableStateFlow(settings.vibrationEnabled)
    val dangerThreshold = MutableStateFlow(settings.dangerThreshold)

    fun calibrate(currentMagnitude: Float) {
        viewModelScope.launch {
            _isCalibrating.value = true
            settings.baselineField = currentMagnitude
            // Environmental Stabilization Lock
            delay(2000) 
            _isCalibrating.value = false
        }
    }

    fun toggleSound(enabled: Boolean) {
        settings.soundEnabled = enabled
        soundEnabled.value = enabled
    }

    fun toggleVibration(enabled: Boolean) {
        settings.vibrationEnabled = enabled
        vibrationEnabled.value = enabled
    }

    fun updateThreshold(value: Float) {
        settings.dangerThreshold = value
        dangerThreshold.value = value
    }
}
