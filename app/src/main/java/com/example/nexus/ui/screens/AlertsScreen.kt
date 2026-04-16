package com.example.nexus.ui.screens
import com.example.nexus.ui.screens.AlertSeverity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexus.ui.theme.NavyBlue

@Composable
fun AlertsScreen() {
    val alerts = listOf(
        AlertData("Fall Detection", "Mike Johnson", "5 mins ago", AlertSeverity.HIGH),
        AlertData("Gas Exposure", "Sarah Williams", "15 mins ago", AlertSeverity.MEDIUM),
        AlertData("Heart Rate Warning", "James Smith", "30 mins ago", AlertSeverity.MEDIUM),
        AlertData("Fall Detection", "David Brown", "1 hour ago", AlertSeverity.LOW),
        AlertData("Geofence Breach", "Emily Davis", "2 hours ago", AlertSeverity.LOW),
        AlertData("SOS Signal", "Michael Wilson", "3 hours ago", AlertSeverity.HIGH),
        AlertData("Gas Exposure", "Robert Taylor", "5 hours ago", AlertSeverity.MEDIUM),
        AlertData("Inactive Monitor", "Jennifer Anderson", "1 day ago", AlertSeverity.LOW)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Safety Alerts",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NavyBlue,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(alerts) { alert ->
            AlertItemSync(alert)
        }
    }
}

data class AlertData(
    val type: String,
    val worker: String,
    val time: String,
    val severity: AlertSeverity
)

@Composable
fun AlertItemSync(alert: AlertData) {
    val severityColor = when (alert.severity) {
        AlertSeverity.HIGH -> Color(0xFFD32F2F) // Red 700
        AlertSeverity.MEDIUM -> Color(0xFFFBC02D) // Yellow 700
        AlertSeverity.LOW -> Color(0xFF388E3C) // Green 700
    }

    // Using white background with shadow/border for "solid" look
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (alert.severity == AlertSeverity.HIGH) Icons.Filled.Warning else Icons.Filled.Info,
                        contentDescription = "Alert Icon",
                        tint = severityColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = alert.type,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = alert.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                 Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(severityColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Worker: ${alert.worker}",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

