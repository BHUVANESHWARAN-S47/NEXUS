package com.example.nexus.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexus.data.SessionManager
import com.example.nexus.ui.theme.ThemeManager
import com.example.nexus.ui.theme.TextPrimary
import com.example.nexus.ui.theme.TextSecondary
import com.example.nexus.ui.theme.TextTertiary
import com.example.nexus.ui.theme.ErrorRed
import kotlinx.coroutines.launch
import java.util.Calendar

// ═══════════════════════════════════════════════════════════════
// SCREEN ENUMERATION
// ═══════════════════════════════════════════════════════════════

enum class AppScreen(val label: String, val icon: ImageVector, val route: String) {
    Home("Home", Icons.Filled.Home, "home"),
    Gas("Gas", Icons.Filled.Warning, "gas"),
    Fall("Fall", Icons.Filled.DirectionsRun, "fall"),
    Emergency("Emergency", Icons.Filled.Report, "emergency"),
    Workers("Workers", Icons.Filled.People, "workers"),
    AllAlerts("All Alerts", Icons.Filled.Notifications, "all_alerts"),
    Profile("Profile", Icons.Filled.Person, "profile"),
    Settings("Settings", Icons.Filled.Settings, "settings"),
    About("About", Icons.Filled.Info, "about"),
    ChangePassword("Change Password", Icons.Filled.Lock, "change_password"),
    NotificationSettings("Notifications", Icons.Filled.Notifications, "notification_settings"),
    SecuritySettings("Security", Icons.Filled.Security, "security_settings"),
    Feedback("Feedback", Icons.Filled.Feedback, "feedback"),
    Language("Language", Icons.Filled.Language, "language"),
    AccentColor("Accent Color", Icons.Filled.ColorLens, "accent_color")
}

private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

// ═══════════════════════════════════════════════════════════════
// APP HEADER
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppHeader(onMenuClick: () -> Unit, onBackClick: (() -> Unit)? = null) {
    val user = SessionManager.currentUser
    val displayName = user?.name ?: "User"
    val isSupervisor = SessionManager.isSupervisor

    TopAppBar(
        title = {
            if (!isSupervisor) {
                // If the user is a worker, just show the app name
                Text(
                    text = "Nexus",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            } else {
                // For supervisors, keep the user profile summary
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val initials = displayName.split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(ThemeManager.accentPrimary, ThemeManager.accentDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = getGreeting(),
                            fontSize = 12.sp,
                            color = TextTertiary,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 14.sp
                        )
                        Text(
                            text = displayName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
            } else {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Menu",
                        tint = TextPrimary
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = { /* TODO: Notifications */ }) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    tint = TextPrimary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = TextPrimary,
            actionIconContentColor = TextPrimary
        )
    )
}

// ═══════════════════════════════════════════════════════════════
// BOTTOM NAV BAR
// ═══════════════════════════════════════════════════════════════

@Composable
fun BottomNavBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit
) {
    val bottomNavItems = if (SessionManager.isSupervisor) {
        listOf(AppScreen.Home, AppScreen.Gas, AppScreen.Fall, AppScreen.Emergency, AppScreen.Workers)
    } else {
        listOf(AppScreen.Home, AppScreen.Gas, AppScreen.Fall, AppScreen.Emergency)
    }

    Column {
        HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 0.5.dp)
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            bottomNavItems.forEach { screen ->
                val isActive = currentScreen == screen

                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.label,
                            tint = if (isActive) ThemeManager.accentPrimary else TextTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = screen.label,
                            fontSize = 12.sp,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isActive) ThemeManager.accentPrimary else TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = isActive,
                    onClick = { onNavigate(screen) },
                    interactionSource = remember { MutableInteractionSource() },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ThemeManager.accentPrimary,
                        indicatorColor = if (isActive) ThemeManager.accentPrimary.copy(alpha = 0.15f) else Color.Transparent,
                        unselectedIconColor = TextTertiary,
                        selectedTextColor = ThemeManager.accentPrimary,
                        unselectedTextColor = TextTertiary
                    )
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// APP SIDEBAR
// ═══════════════════════════════════════════════════════════════

@Composable
fun AppSidebar(
    drawerState: DrawerState,
    onNavigate: (AppScreen) -> Unit,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val user = SessionManager.currentUser
    val userName = user?.name ?: "Guest"
    val userTitle = user?.jobTitle ?: ""
    val initials = userName.split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        drawerContentColor = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(300.dp)
        ) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(ThemeManager.accentPrimary, ThemeManager.accentDark)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        if (SessionManager.isSupervisor) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "SUPERVISOR",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = userName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = userTitle,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // General Section
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                SidebarSectionHeader("General")
                SidebarItem(
                    icon = Icons.Filled.Person,
                    label = "Profile",
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(AppScreen.Profile)
                    }
                )
                SidebarItem(
                    icon = Icons.Filled.Notifications,
                    label = "Notifications",
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(AppScreen.NotificationSettings)
                    }
                )
                SidebarItem(
                    icon = Icons.Filled.Security,
                    label = "Security & Privacy",
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(AppScreen.SecuritySettings)
                    }
                )
                SidebarItem(
                    icon = Icons.Filled.Info,
                    label = "About",
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(AppScreen.About)
                    }
                )
            }

            // Supervisor Section
            if (SessionManager.isSupervisor) {
                HorizontalDivider(
                    color = Color(0xFFF0F0F0),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SidebarSectionHeader("Supervisor")
                    SidebarItem(
                        icon = Icons.Filled.Settings,
                        label = "Settings",
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigate(AppScreen.Settings)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Nexus v1.0.0",
                fontSize = 11.sp,
                color = TextTertiary,
                modifier = Modifier.padding(start = 24.dp, bottom = 4.dp)
            )

            HorizontalDivider(color = Color(0xFFF0F0F0))

            // Logout
            Box(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ErrorRed.copy(alpha = 0.08f))
                        .clickable { onLogout() }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Logout",
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextTertiary,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
fun SidebarItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}
