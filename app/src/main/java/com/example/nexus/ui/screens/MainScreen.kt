package com.example.nexus.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.nexus.data.SessionManager
import com.example.nexus.ui.components.AppHeader
import com.example.nexus.ui.components.AppScreen
import com.example.nexus.ui.components.AppSidebar
import com.example.nexus.ui.components.BottomNavBar
import kotlinx.coroutines.launch

// Main bottom nav tabs — these are "root" screens (no back arrow)
private val mainTabs = setOf(
    AppScreen.Home, AppScreen.Gas, AppScreen.Fall, AppScreen.Emergency, AppScreen.Workers
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavController) {
    var currentScreen by remember { mutableStateOf(AppScreen.Home) }
    val backStack = remember { mutableStateListOf<AppScreen>() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Whether current screen is a sub-page (should show back arrow)
    val isSubPage = currentScreen !in mainTabs

    // Navigate to a screen, pushing current onto back stack
    fun navigateTo(screen: AppScreen) {
        if (screen != currentScreen) {
            backStack.add(currentScreen)
            currentScreen = screen
        }
    }

    // Go back to previous screen
    fun goBack() {
        if (backStack.isNotEmpty()) {
            currentScreen = backStack.removeLast()
        }
    }

    // Handle Android back button
    BackHandler(enabled = isSubPage) {
        goBack()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppSidebar(
                drawerState = drawerState,
                onNavigate = { screen ->
                    val target = if (!SessionManager.isSupervisor &&
                        screen == AppScreen.Settings
                    ) {
                        AppScreen.Home
                    } else {
                        screen
                    }
                    navigateTo(target)
                    scope.launch { drawerState.close() }
                },
                onLogout = {
                    scope.launch {
                        drawerState.close()
                        SessionManager.logout()
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                AppHeader(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onBackClick = if (isSubPage) {{ goBack() }} else null
                )
            },
            bottomBar = {
                BottomNavBar(
                    currentScreen = currentScreen,
                    onNavigate = { screen ->
                        // Switching bottom tabs clears the back stack
                        backStack.clear()
                        currentScreen = screen
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                Crossfade(targetState = currentScreen, label = "screenTransition") { screen ->
                    when (screen) {
                        AppScreen.Home -> HomeScreen(onViewAllClick = { navigateTo(AppScreen.AllAlerts) })
                        AppScreen.Gas -> GasScreen()
                        AppScreen.Fall -> FallScreen()
                        AppScreen.Emergency -> EmergencyScreen()
                        AppScreen.Workers -> WorkersScreen()
                        AppScreen.AllAlerts -> AllAlertsScreen(onBackClick = { goBack() })
                        AppScreen.Profile -> ProfileScreen()
                        AppScreen.Settings -> SettingsScreen(onNavigate = { navigateTo(it) })
                        AppScreen.About -> AboutScreen()
                        AppScreen.ChangePassword -> ChangePasswordScreen()
                        AppScreen.NotificationSettings -> NotificationSettingsScreen()
                        AppScreen.SecuritySettings -> SecuritySettingsScreen()
                        AppScreen.Feedback -> FeedbackScreen()
                        AppScreen.Language -> LanguageScreen()
                        AppScreen.AccentColor -> AccentColorScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Text(text = "$title Screen - Coming Soon")
    }
}
