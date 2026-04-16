package com.example.nexus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexus.ui.theme.TextPrimary
import com.example.nexus.ui.theme.TextSecondary
import com.example.nexus.ui.theme.ErrorRed
import com.example.nexus.ui.theme.SuccessGreen
import com.example.nexus.data.model.SensorData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun EmergencyScreen() {
    var sensorData by remember { mutableStateOf(SensorData()) }

    // Fetch data from Firebase Realtime Database
    LaunchedEffect(Unit) {
        val database = FirebaseDatabase.getInstance("https://nexus-4bc52-default-rtdb.firebaseio.com/")
        val ref = database.getReference("sensors/3FMGdLN8RNcSLIzc7ISdUUxFTDJ2/latest")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data = snapshot.getValue(SensorData::class.java)
                if (data != null) {
                    sensorData = data
                }
            }
            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }

    val isGasDanger = sensorData.coPpm > 100 || sensorData.h2sPpm > 10
    val isFallDanger = sensorData.fallCountToday > 0
    val isEmergency = isGasDanger || isFallDanger

    val bgColor = if (isEmergency) Color(0xFFFFF0F0) else Color(0xFFF7F9FC)
    val mainColor = if (isEmergency) ErrorRed else SuccessGreen

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(60.dp))
                .background(mainColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(mainColor),
                contentAlignment = Alignment.Center
            ) {
                Text(if (isEmergency) "🚨" else "✅", fontSize = 40.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            if (isEmergency) "EMERGENCY ALERT" else "ALL CLEAR",
            style = MaterialTheme.typography.displaySmall,
            color = mainColor,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                val statusText = when {
                    isGasDanger && isFallDanger -> "Gas & Fall Detected!"
                    isGasDanger -> "Toxic Gas Detected!"
                    isFallDanger -> "Worker Fall Detected!"
                    else -> "No threats detected."
                }
                Text("⚠️ Status: $statusText", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                DetailRow("CO PPM", "${sensorData.coPpm} ppm", isAlert = isGasDanger)
                DetailRow("H2S PPM", "${sensorData.h2sPpm} ppm", isAlert = isGasDanger)
                DetailRow("Falls", "${sensorData.fallCountToday}", isAlert = isFallDanger)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        if (isEmergency) {
            Button(
                onClick = { /* Call supervisor */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Call Supervisor 📞", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { /* Send alert */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Send Rescue Alert 📩", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
             OutlinedButton(
                onClick = { /* Reset */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Text("System Monitor Active 📡", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, isAlert: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 14.sp)
        Text(
            value,
            color = if (isAlert) ErrorRed else TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}