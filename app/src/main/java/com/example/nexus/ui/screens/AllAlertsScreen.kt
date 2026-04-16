package com.example.nexus.ui.screens
import com.example.nexus.ui.screens.AlertSeverity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexus.ui.theme.NavyBlue

@Composable
fun AllAlertsScreen(onBackClick: () -> Unit) {
    // Reusing the same data structure as AlertsScreen for demo
    val alerts = listOf(
        AlertData("Fall Detection", "Mike Johnson", "5 mins ago", AlertSeverity.HIGH),
        AlertData("Gas Exposure", "Sarah Williams", "15 mins ago", AlertSeverity.MEDIUM),
        AlertData("Heart Rate Warning", "James Smith", "30 mins ago", AlertSeverity.MEDIUM),
        AlertData("Fall Detection", "David Brown", "1 hour ago", AlertSeverity.LOW),
        AlertData("Geofence Breach", "Emily Davis", "2 hours ago", AlertSeverity.LOW),
        AlertData("SOS Signal", "Michael Wilson", "3 hours ago", AlertSeverity.HIGH),
        AlertData("Gas Exposure", "Robert Taylor", "5 hours ago", AlertSeverity.MEDIUM),
        AlertData("Inactive Monitor", "Jennifer Anderson", "1 day ago", AlertSeverity.LOW),
        AlertData("System Check", "Admin", "2 days ago", AlertSeverity.LOW),
        AlertData("Battery Low", "Sensor #42", "2 days ago", AlertSeverity.LOW)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NavyBlue)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All Alerts History",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
            }
        }

        items(alerts) { alert ->
            AlertItemSync(alert) // Reuse the composable from AlertsScreen
        }
    }
}

