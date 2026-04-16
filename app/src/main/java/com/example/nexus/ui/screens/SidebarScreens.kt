package com.example.nexus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexus.data.AuthManager
import com.example.nexus.data.SessionManager
import com.example.nexus.data.model.UserRole
import com.example.nexus.ui.components.AppScreen
import kotlinx.coroutines.launch
import com.example.nexus.ui.theme.ErrorRed
import com.example.nexus.ui.theme.SuccessGreen
import com.example.nexus.ui.theme.TextPrimary
import com.example.nexus.ui.theme.TextSecondary
import com.example.nexus.ui.theme.TextTertiary
import com.example.nexus.ui.theme.ThemeManager

// ═══════════════════════════════════════════════════════════════
// PROFILE SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun ProfileScreen() {
    val user = SessionManager.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        val initials = (user?.name ?: "U").split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(ThemeManager.accentLight, ThemeManager.accentPrimary)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = user?.name ?: "Unknown",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = user?.email ?: "",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        val roleName = when (user?.role) {
            UserRole.SUPERVISOR -> "Supervisor"
            UserRole.WORKER -> "Worker"
            else -> "Unknown"
        }
        val badgeColor = if (user?.role == UserRole.SUPERVISOR) ThemeManager.accentPrimary else SuccessGreen

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(badgeColor.copy(alpha = 0.15f))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = roleName,
                color = badgeColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        ProfileInfoCard(icon = Icons.Filled.Work, label = "Job Title", value = user?.jobTitle ?: "N/A")
        ProfileInfoCard(icon = Icons.Filled.Badge, label = "Employee ID", value = user?.id ?: "N/A")
        ProfileInfoCard(icon = Icons.Filled.Person, label = "Department", value = user?.department ?: "N/A")
        ProfileInfoCard(
            icon = Icons.Filled.CheckCircle,
            label = "Status",
            value = if (user?.isActive == true) "Active" else "Inactive",
            valueColor = if (user?.isActive == true) SuccessGreen else ErrorRed
        )
        ProfileInfoCard(icon = Icons.Filled.CalendarToday, label = "Joined", value = "Jan 2024")

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileInfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ThemeManager.accentPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = label, fontSize = 12.sp, color = TextSecondary)
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = valueColor
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// SETTINGS SCREEN — Aratai style, clean grouped cards
// ═══════════════════════════════════════════════════════════════

@Composable
fun SettingsScreen(onNavigate: (AppScreen) -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Manage your app preferences",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // ── APPEARANCE ──
        SettingsSectionHeader("Appearance")
        SettingsCard {
            SettingsNavRow(
                icon = Icons.Filled.ColorLens,
                iconBg = ThemeManager.accentPrimary,
                title = "Accent Color",
                value = ThemeManager.currentAccent.name,
                onClick = { onNavigate(AppScreen.AccentColor) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── LANGUAGE ──
        SettingsSectionHeader("Language & Region")
        SettingsCard {
            SettingsNavRow(
                icon = Icons.Filled.Language,
                iconBg = Color(0xFF0EA5E9),
                title = "Language",
                value = "English",
                onClick = { onNavigate(AppScreen.Language) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── FEEDBACK ──
        SettingsSectionHeader("Feedback")
        SettingsCard {
            SettingsNavRow(
                icon = Icons.Filled.Feedback,
                iconBg = Color(0xFF8B5CF6),
                title = "Send Feedback",
                value = "",
                onClick = { onNavigate(AppScreen.Feedback) }
            )
            CardDivider()
            SettingsNavRow(
                icon = Icons.Filled.Email,
                iconBg = Color(0xFF14B8A6),
                title = "Report a Bug",
                value = ""
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── ABOUT ──
        SettingsSectionHeader("About")
        SettingsCard {
            SettingsInfoRow(
                icon = Icons.Filled.Info,
                iconBg = Color(0xFF6366F1),
                title = "App Version",
                value = "1.0.0"
            )
            CardDivider()
            SettingsInfoRow(
                icon = Icons.Filled.PhoneAndroid,
                iconBg = Color(0xFF64748B),
                title = "Build",
                value = "2026.02.20"
            )
            CardDivider()
            SettingsNavRow(
                icon = Icons.Filled.Shield,
                iconBg = Color(0xFF0D9488),
                title = "Terms of Service",
                value = ""
            )
            CardDivider()
            SettingsNavRow(
                icon = Icons.Filled.Security,
                iconBg = Color(0xFFEA580C),
                title = "Privacy Policy",
                value = ""
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// NOTIFICATION SETTINGS SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun NotificationSettingsScreen() {
    var pushEnabled by remember { mutableStateOf(true) }
    var alertSound by remember { mutableStateOf(true) }
    var vibration by remember { mutableStateOf(true) }
    var criticalOnly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Notifications",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Configure how you receive alerts",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SettingsSectionHeader("Alerts")
        SettingsCard {
            SettingsToggleRow(
                icon = Icons.Filled.Notifications,
                iconBg = Color(0xFF6366F1),
                title = "Push Notifications",
                subtitle = "Receive safety alerts and updates",
                checked = pushEnabled,
                onCheckedChange = { pushEnabled = it }
            )
            CardDivider()
            SettingsToggleRow(
                icon = Icons.Filled.NotificationsActive,
                iconBg = Color(0xFFEA580C),
                title = "Critical Alerts Only",
                subtitle = "Only show high-priority alerts",
                checked = criticalOnly,
                onCheckedChange = { criticalOnly = it }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSectionHeader("Sound & Haptics")
        SettingsCard {
            SettingsToggleRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                iconBg = Color(0xFF0EA5E9),
                title = "Alert Sound",
                subtitle = "Play sound for incoming alerts",
                checked = alertSound,
                onCheckedChange = { alertSound = it }
            )
            CardDivider()
            SettingsToggleRow(
                icon = Icons.Filled.Vibration,
                iconBg = Color(0xFF8B5CF6),
                title = "Vibration",
                subtitle = "Vibrate on new alerts",
                checked = vibration,
                onCheckedChange = { vibration = it }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// SECURITY SETTINGS SCREEN — includes Change Password
// ═══════════════════════════════════════════════════════════════

@Composable
fun SecuritySettingsScreen() {
    val scope = rememberCoroutineScope()
    var biometricEnabled by remember { mutableStateOf(false) }
    var autoLockEnabled by remember { mutableStateOf(true) }

    // Change password state
    var showChangePassword by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Security & Privacy",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Protect your account and data",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SettingsSectionHeader("Authentication")
        SettingsCard {
            SettingsToggleRow(
                icon = Icons.Filled.Security,
                iconBg = Color(0xFF6366F1),
                title = "Biometric Lock",
                subtitle = "Use fingerprint to unlock",
                checked = biometricEnabled,
                onCheckedChange = { biometricEnabled = it }
            )
            CardDivider()
            SettingsToggleRow(
                icon = Icons.Filled.Lock,
                iconBg = Color(0xFFEA580C),
                title = "Auto-Lock",
                subtitle = "Lock after 5 min of inactivity",
                checked = autoLockEnabled,
                onCheckedChange = { autoLockEnabled = it }
            )
            CardDivider()
            SettingsInfoRow(
                icon = Icons.Filled.Shield,
                iconBg = Color(0xFF10B981),
                title = "Session",
                value = "Active"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── CHANGE PASSWORD ──
        SettingsSectionHeader("Password")
        SettingsCard {
            // Tap to expand change password
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showChangePassword = !showChangePassword }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF8B5CF6).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Change Password",
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Change Password",
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = if (showChangePassword) "Tap to collapse" else "Update your password",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (showChangePassword) {
                CardDivider()
                Column(modifier = Modifier.padding(16.dp)) {
                    if (message != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isError) ErrorRed.copy(alpha = 0.1f)
                                    else SuccessGreen.copy(alpha = 0.1f)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = message ?: "",
                                color = if (isError) ErrorRed else SuccessGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    PasswordField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it; message = null },
                        placeholder = "Current Password",
                        visible = currentVisible,
                        onToggleVisibility = { currentVisible = !currentVisible }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PasswordField(
                        value = newPassword,
                        onValueChange = { newPassword = it; message = null },
                        placeholder = "New Password",
                        visible = newVisible,
                        onToggleVisibility = { newVisible = !newVisible }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PasswordField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; message = null },
                        placeholder = "Confirm New Password",
                        visible = confirmVisible,
                        onToggleVisibility = { confirmVisible = !confirmVisible }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            when {
                                currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank() -> {
                                    message = "All fields are required"
                                    isError = true
                                }
                                newPassword.length < 6 -> {
                                    message = "Password must be at least 6 characters"
                                    isError = true
                                }
                                newPassword != confirmPassword -> {
                                    message = "Passwords do not match"
                                    isError = true
                                }
                                else -> {
                                    scope.launch {
                                        val result = AuthManager.changePassword(newPassword)
                                        result.onSuccess {
                                            message = "Password updated successfully!"
                                            isError = false
                                            currentPassword = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                        }.onFailure { e ->
                                            message = e.message ?: "Failed to update password"
                                            isError = true
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeManager.accentPrimary)
                    ) {
                        Text(
                            text = "Update Password",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// ABOUT SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(ThemeManager.accentPrimary, ThemeManager.accentDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "N",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "NEXUS",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            letterSpacing = 3.sp
        )
        Text(
            text = "Version 1.0.0",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Text(
                text = "Nexus is a Worker Safety Monitoring system designed to keep teams safe in hazardous work environments. It provides real-time detection, instant alerts, and comprehensive team management tools.",
                fontSize = 15.sp,
                color = TextSecondary,
                lineHeight = 24.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Key Features",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                FeatureItem("Real-time environmental monitoring")
                FeatureItem("Instant safety alert notifications")
                FeatureItem("Team member tracking and status")
                FeatureItem("Role-based access control")
                FeatureItem("Customizable theme settings")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Developed By",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(text = "Nexus Safety Solutions", fontSize = 15.sp, color = TextSecondary)
                Text(text = "support@nexus-safety.com", fontSize = 14.sp, color = ThemeManager.accentPrimary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "\u00A9 2024 Nexus Safety Solutions.\nAll rights reserved.",
            fontSize = 12.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FeatureItem(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = SuccessGreen,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, fontSize = 14.sp, color = TextSecondary)
    }
}

// ═══════════════════════════════════════════════════════════════
// CHANGE PASSWORD SCREEN (standalone — kept for backward compat)
// ═══════════════════════════════════════════════════════════════

@Composable
fun ChangePasswordScreen() {
    val scope = rememberCoroutineScope()
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Change Password",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Update your account password securely",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                if (message != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isError) ErrorRed.copy(alpha = 0.1f)
                                else SuccessGreen.copy(alpha = 0.1f)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = message ?: "",
                            color = if (isError) ErrorRed else SuccessGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                PasswordField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it; message = null },
                    placeholder = "Current Password",
                    visible = currentVisible,
                    onToggleVisibility = { currentVisible = !currentVisible }
                )
                Spacer(modifier = Modifier.height(14.dp))
                PasswordField(
                    value = newPassword,
                    onValueChange = { newPassword = it; message = null },
                    placeholder = "New Password",
                    visible = newVisible,
                    onToggleVisibility = { newVisible = !newVisible }
                )
                Spacer(modifier = Modifier.height(14.dp))
                PasswordField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; message = null },
                    placeholder = "Confirm New Password",
                    visible = confirmVisible,
                    onToggleVisibility = { confirmVisible = !confirmVisible }
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        when {
                            currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank() -> {
                                message = "All fields are required"
                                isError = true
                            }
                            newPassword.length < 6 -> {
                                message = "New password must be at least 6 characters"
                                isError = true
                            }
                            newPassword != confirmPassword -> {
                                message = "Passwords do not match"
                                isError = true
                            }
                            else -> {
                                scope.launch {
                                    val result = AuthManager.changePassword(newPassword)
                                    result.onSuccess {
                                        message = "Password updated successfully!"
                                        isError = false
                                        currentPassword = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                    }.onFailure { e ->
                                        message = e.message ?: "Failed to update password"
                                        isError = true
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeManager.accentPrimary)
                ) {
                    Text(
                        text = "Update Password",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// FEEDBACK SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun FeedbackScreen() {
    var feedbackText by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Send Feedback",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Help us improve Nexus",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (submitted) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Thank You!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your feedback has been submitted.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "What's on your mind?",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        placeholder = { Text("Share your thoughts, suggestions, or issues...", fontSize = 14.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF9FAFB),
                            unfocusedContainerColor = Color(0xFFF9FAFB),
                            focusedBorderColor = ThemeManager.accentPrimary,
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { submitted = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeManager.accentPrimary),
                        enabled = feedbackText.isNotBlank()
                    ) {
                        Text(
                            text = "Submit Feedback",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// LANGUAGE SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun LanguageScreen() {
    var selectedLanguage by remember { mutableStateOf("English") }
    val languages = listOf("English", "Tamil", "Hindi", "Telugu", "Kannada", "Malayalam")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Language",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Choose your preferred language",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        SettingsCard {
            languages.forEachIndexed { index, language ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedLanguage = language }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language,
                        fontWeight = if (selectedLanguage == language) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 15.sp,
                        color = if (selectedLanguage == language) ThemeManager.accentPrimary else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedLanguage == language) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Selected",
                            tint = ThemeManager.accentPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (index < languages.lastIndex) {
                    CardDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// ACCENT COLOR SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun AccentColorScreen() {
    val accentOptions = ThemeManager.accentOptions
    val currentAccent = ThemeManager.currentAccent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Accent Color",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Personalize your app theme",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Preview Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(currentAccent.primary, currentAccent.tertiary)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "NEXUS",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                )
                Text(
                    text = currentAccent.name,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        SettingsCard {
            accentOptions.forEachIndexed { index, theme ->
                val isSelected = currentAccent.name == theme.name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { ThemeManager.setAccent(theme) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(theme.primary)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = theme.name,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 15.sp,
                        color = if (isSelected) theme.primary else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Selected",
                            tint = theme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (index < accentOptions.lastIndex) {
                    CardDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ═══════════════════════════════════════════════════════════════
// SHARED SETTINGS COMPONENTS — Aratai style
// ═══════════════════════════════════════════════════════════════

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TextTertiary,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(vertical = 4.dp)
    ) {
        Column {
            content()
        }
    }
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        color = Color(0xFFF0F0F0),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconBg,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ThemeManager.accentPrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.LightGray
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    value: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconBg,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (value.isNotEmpty()) {
            Text(
                text = value,
                fontSize = 13.sp,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconBg,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (visible) "Hide" else "Show",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFF9FAFB),
            unfocusedContainerColor = Color(0xFFF9FAFB),
            focusedBorderColor = ThemeManager.accentPrimary,
            unfocusedBorderColor = Color(0xFFE5E7EB)
        ),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true
    )
}
