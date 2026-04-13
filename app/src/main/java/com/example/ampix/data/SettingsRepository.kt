package com.example.ampix.data

import android.content.Context
import android.content.SharedPreferences

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ampix_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_BASELINE = "baseline_field"
        private const val KEY_DANGER_THRESHOLD = "danger_threshold"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        
        const val DEFAULT_DANGER_THRESHOLD = 200f
    }

    var baselineField: Float
        get() = prefs.getFloat(KEY_BASELINE, 0f)
        set(value) = prefs.edit().putFloat(KEY_BASELINE, value).apply()

    var dangerThreshold: Float
        get() = prefs.getFloat(KEY_DANGER_THRESHOLD, DEFAULT_DANGER_THRESHOLD)
        set(value) = prefs.edit().putFloat(KEY_DANGER_THRESHOLD, value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, value).apply()
}
