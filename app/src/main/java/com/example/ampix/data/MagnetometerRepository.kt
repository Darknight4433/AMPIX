package com.example.ampix.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.ampix.data.model.MagneticReading
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.sqrt

class MagnetometerRepository(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    fun getSensorFlow(): Flow<MagneticReading> = callbackFlow {
        // Smoothing state isolated to this flow instance
        val alpha = 0.15f
        var smoothedX = 0f
        var smoothedY = 0f
        var smoothedZ = 0f
        var isInitialized = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null || event.sensor.type != Sensor.TYPE_MAGNETIC_FIELD) return

                val rawX = event.values[0]
                val rawY = event.values[1]
                val rawZ = event.values[2]

                if (!isInitialized) {
                    smoothedX = rawX
                    smoothedY = rawY
                    smoothedZ = rawZ
                    isInitialized = true
                } else {
                    smoothedX = smoothedX + alpha * (rawX - smoothedX)
                    smoothedY = smoothedY + alpha * (rawY - smoothedY)
                    smoothedZ = smoothedZ + alpha * (rawZ - smoothedZ)
                }

                val magnitude = sqrt(smoothedX * smoothedX + smoothedY * smoothedY + smoothedZ * smoothedZ)
                
                trySend(MagneticReading(smoothedX, smoothedY, smoothedZ, magnitude))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        magnetometer?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
