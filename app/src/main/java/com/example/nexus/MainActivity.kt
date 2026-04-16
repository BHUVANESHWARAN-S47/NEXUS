package com.example.nexus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nexus.data.AuthManager
import com.example.nexus.data.SessionManager
import com.example.nexus.ui.screens.LoginScreen
import com.example.nexus.ui.screens.SignupScreen
import com.example.nexus.ui.screens.MainScreen
import com.example.nexus.ui.screens.WelcomeScreen
import com.example.nexus.ui.theme.NexusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NexusTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NexusApp()
                }
            }
        }
    }
}

@Composable
fun NexusApp() {
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (AuthManager.isLoggedIn) {
            val user = AuthManager.currentFirebaseUser
            if (user != null) {
                val profile = AuthManager.fetchUserProfile(user.uid)
                if (profile != null) {
                    SessionManager.setUser(profile)
                    startDestination = "main"
                } else {
                    AuthManager.signOut()
                    startDestination = "welcome"
                }
            } else {
                startDestination = "welcome"
            }
        } else {
            startDestination = "welcome"
        }
    }

    if (startDestination == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = startDestination!!) {
        composable("welcome") {
            WelcomeScreen(navController = navController)
        }
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("signup") {
            SignupScreen(navController = navController)
        }
        composable("main") {
            MainScreen(navController = navController)
        }
    }
}