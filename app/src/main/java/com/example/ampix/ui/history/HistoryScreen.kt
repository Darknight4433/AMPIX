package com.example.ampix.ui.history

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ampix.data.db.SpikeEvent
import com.example.ampix.ui.theme.*
import java.util.*

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val spikes by viewModel.spikeEvents.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "HISTORY LOG",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = TextPrimary
                )
            )
            
            if (spikes.isNotEmpty()) {
                IconButton(onClick = { viewModel.clearAll() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear All", tint = RedAlert)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (spikes.isEmpty()) {
            EmptyHistoryState()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(spikes) { spike ->
                    SpikeItem(spike)
                }
            }
        }
    }
}

@Composable
fun EmptyHistoryState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = TextTertiary.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "NO SPIKES RECORDED",
                style = MaterialTheme.typography.labelLarge,
                color = TextTertiary
            )
            Text(
                "Dangerous levels will appear here",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun SpikeItem(spike: SpikeEvent) {
    val color = when (spike.level) {
        "DANGER" -> RedAlert
        "WARNING" -> OrangeAlert
        else -> Amber
    }

    Surface(
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    DateFormat.format("MMM dd, HH:mm:ss", Date(spike.timestamp)).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${spike.peakMagnitude.toInt()} µT",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Badge(containerColor = color.copy(alpha = 0.2f)) {
                        Text(spike.level, color = color, fontSize = 10.sp)
                    }
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "DURATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    fontSize = 8.sp
                )
                Text(
                    "${spike.durationMs}ms",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
