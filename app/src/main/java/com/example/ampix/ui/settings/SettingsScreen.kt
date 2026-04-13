package com.example.ampix.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ampix.ui.theme.*

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, currentMagnitude: Float) {
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()
    val dangerThreshold by viewModel.dangerThreshold.collectAsState()
    val isCalibrating by viewModel.isCalibrating.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "SETTINGS",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Calibration Section
        SettingsSection("CALIBRATION") {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Baseline correction ensures accuracy by filtering out background noise from your current environment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.calibrate(currentMagnitude) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        enabled = !isCalibrating
                    ) {
                        Text(if (isCalibrating) "CALIBRATING..." else "SET CURRENT AS BASELINE")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Thresholds Section
        SettingsSection("DETECTION LIMITS") {
            Surface(color = DarkSurface, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("DANGER THRESHOLD", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                        Text("${dangerThreshold.toInt()} µT", color = RedAlert, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = dangerThreshold,
                        onValueChange = { viewModel.updateThreshold(it) },
                        valueRange = 50f..1000f,
                        colors = SliderDefaults.colors(
                            thumbColor = RedAlert,
                            activeTrackColor = RedAlert,
                            inactiveTrackColor = DarkBackground
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Alerts Section
        SettingsSection("ALERTS") {
            Surface(color = DarkSurface, shape = RoundedCornerShape(16.dp)) {
                Column {
                    ToggleRow(
                        title = "Sound Alerts",
                        enabled = soundEnabled,
                        onToggle = { viewModel.toggleSound(it) }
                    )
                    Divider(color = DarkBackground, thickness = 1.dp)
                    ToggleRow(
                        title = "Haptic Feedback",
                        enabled = vibrationEnabled,
                        onToggle = { viewModel.toggleVibration(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        
        // About
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AMPIX v1.0.0", color = TextTertiary, fontSize = 12.sp)
                Text("Professional Grade Magnetic Analyzer", color = TextTertiary.copy(alpha = 0.5f), fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 2.sp,
                color = ElectricBlue,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
fun ToggleRow(title: String, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontWeight = FontWeight.Medium)
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ElectricBlue,
                checkedTrackColor = ElectricBlue.copy(alpha = 0.5f)
            )
        )
    }
}
