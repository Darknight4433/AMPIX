package com.example.ampix.ui.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ampix.domain.AlertLevel
import com.example.ampix.ui.theme.*

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val reading by viewModel.reading.collectAsState()
    val alertLevel by viewModel.alertLevel.collectAsState()
    val history by viewModel.graphHistory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBar()
        
        Spacer(modifier = Modifier.height(32.dp))
        
        MagnitudeDisplay(reading.magnitude, alertLevel)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        AlertBadge(alertLevel)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Box(modifier = Modifier.weight(1f)) {
            WaveformGraph(history, alertLevel.color)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        AxisBreakdown(reading.x, reading.y, reading.z)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { viewModel.calibrate() },
            colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "CALIBRATE BASELINE",
                style = MaterialTheme.typography.labelLarge.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricBlue
                )
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "AMPIX",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = ElectricBlue
            )
        )
        
        // Pulsing dot
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseAlpha"
        )
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(NeonGreen.copy(alpha = alpha))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "LIVE SENSING",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}

@Composable
fun MagnitudeDisplay(magnitude: Float, level: AlertLevel) {
    val animatedColor by animateColorAsState(
        targetValue = level.color,
        animationSpec = tween(500),
        label = "color"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "%.1f".format(magnitude),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 84.sp,
                    fontWeight = FontWeight.Light,
                    color = animatedColor
                )
            )
            Text(
                text = "µT",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = animatedColor.copy(alpha = 0.6f)
                ),
                modifier = Modifier.padding(bottom = 16.dp, start = 8.dp)
            )
        }
        Text(
            text = "TOTAL MAGNETIC FIELD",
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextTertiary,
                letterSpacing = 2.sp
            )
        )
    }
}

@Composable
fun AlertBadge(level: AlertLevel) {
    Surface(
        color = level.color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.border(1.dp, level.color.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(level.color)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = level.label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = level.color
                )
            )
        }
    }
}

@Composable
fun WaveformGraph(history: List<Float>, alertColor: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (history.isEmpty()) return@Canvas

        val width = size.width
        val height = size.height
        val maxVal = (history.maxOrNull() ?: 1f).coerceAtLeast(100f)
        val stepX = width / 120f

        val path = Path()
        history.forEachIndexed { index, value ->
            val x = index * stepX
            val y = height - (value / maxVal * height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = alertColor,
            style = Stroke(width = 2.dp.toPx())
        )
        
        // Gradient fill
        val fillPath = Path().apply {
            addPath(path)
            lineTo(history.size * stepX, height)
            lineTo(0f, height)
            close()
        }
        
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(alertColor.copy(alpha = 0.3f), Color.Transparent)
            )
        )
    }
}

@Composable
fun AxisBreakdown(x: Float, y: Float, z: Float) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AxisCard("X-AXIS", x, Modifier.weight(1f))
        AxisCard("Y-AXIS", y, Modifier.weight(1f))
        AxisCard("Z-AXIS", z, Modifier.weight(1f))
    }
}

@Composable
fun AxisCard(label: String, value: Float, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = DarkSurface,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "%.1f".format(value),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
