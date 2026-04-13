package com.example.ampix.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.ampix.data.SettingsRepository
import com.example.ampix.domain.AlertLevel

class AlertManager(private val context: Context, private val settings: SettingsRepository) {
    private val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private val toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 85)
    private var lastAlertTime = 0L
    private val alertCooldownMs = 3000L

    fun triggerAlert(level: AlertLevel) {
        if (level == AlertLevel.Safe) return
        
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastAlertTime < alertCooldownMs) return
        
        if (settings.vibrationEnabled) {
            vibrate(level)
        }
        
        if (settings.soundEnabled) {
            playSound(level)
        }
        
        lastAlertTime = currentTime
    }

    private fun vibrate(level: AlertLevel) {
        val effect = when (level) {
            AlertLevel.Caution -> VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
            AlertLevel.Warning -> VibrationEffect.createWaveform(longArrayOf(0, 100, 50, 100), -1)
            AlertLevel.Danger -> VibrationEffect.createWaveform(longArrayOf(0, 500, 100, 500), -1)
            else -> null
        }
        effect?.let { vibrator.vibrate(it) }
    }

    private fun playSound(level: AlertLevel) {
        val tone = when (level) {
            AlertLevel.Caution -> ToneGenerator.TONE_PROP_BEEP
            AlertLevel.Warning -> ToneGenerator.TONE_CDMA_PIP
            AlertLevel.Danger -> ToneGenerator.TONE_CDMA_HIGH_L
            else -> -1
        }
        if (tone != -1) {
            toneGenerator.startTone(tone, 300)
        }
    }
}
