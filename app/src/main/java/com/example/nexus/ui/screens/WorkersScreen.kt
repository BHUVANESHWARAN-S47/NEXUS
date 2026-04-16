package com.example.nexus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexus.data.SessionManager
import com.example.nexus.data.model.User
import com.example.nexus.data.model.UserRole
import com.example.nexus.ui.theme.ErrorRed
import com.example.nexus.ui.theme.ThemeManager
import com.example.nexus.ui.theme.SuccessGreen
import com.example.nexus.ui.theme.TextPrimary
import com.example.nexus.ui.theme.TextSecondary
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun WorkersScreen() {
    val isSupervisor = SessionManager.isSupervisor
    var workers by remember { mutableStateOf<List<User>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(isSupervisor) {
        if (isSupervisor) {
            try {
                val db = FirebaseFirestore.getInstance()
                // Listen to users collection for WORKER roles in real-time
                db.collection("users")
                    .whereEqualTo("role", UserRole.WORKER.name)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            isLoading = false
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val fetchedWorkers = snapshot.documents.mapNotNull { doc ->
                                val map = doc.data ?: return@mapNotNull null
                                User.fromMap(map)
                            }
                            workers = fetchedWorkers
                            isLoading = false
                        } else {
                            isLoading = false
                        }
                    }
            } catch (e: Exception) {
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    if (!isSupervisor) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF7F9FC)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔒", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Access Restricted", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Only supervisors can view the registered team roster.", color = TextSecondary)
            }
        }
        return
    }

    val activeCount = workers.count { it.isActive }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Registered Workers",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            if (isLoading) {
                Text(text = "Loading workers from Firebase...", fontSize = 14.sp, color = TextSecondary)
            } else {
                Text(
                    text = "$activeCount active • ${workers.size} total registered",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        if (!isLoading) {
            items(workers) { worker ->
                WorkerCard(worker)
            }
        }
    }
}

@Composable
fun WorkerCard(worker: User) {
    val nameToDisplay = worker.name.ifBlank { "Unknown User" }
    
    val initials = nameToDisplay.split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gradient avatar with initials
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(ThemeManager.accentPrimary, ThemeManager.accentDark)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials.ifBlank { "?" },
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nameToDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val jobTitleDisplay = worker.jobTitle.ifBlank { "Worker" }
                val emailDisplay = worker.email.ifBlank { "No Email" }
                Text(
                    text = "$jobTitleDisplay • $emailDisplay",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = worker.id.ifBlank { "ID: Unassigned" },
                    fontSize = 12.sp,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }

            // Status badge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (worker.isActive) SuccessGreen else ErrorRed.copy(alpha = 0.5f))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (worker.isActive) "Active" else "Offline",
                    color = if (worker.isActive) SuccessGreen else ErrorRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
