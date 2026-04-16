package com.example.nexus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nexus.data.AuthManager
import com.example.nexus.data.SessionManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.SupervisorAccount
import com.example.nexus.data.model.UserRole
import com.google.firebase.auth.FirebaseUser
import com.example.nexus.ui.theme.ErrorRed
import com.example.nexus.ui.theme.GrayLight
import com.example.nexus.ui.theme.GrayMedium
import com.example.nexus.ui.theme.NexusGreen
import com.example.nexus.ui.theme.SurfaceWhite
import com.example.nexus.ui.theme.TextPrimary
import com.example.nexus.ui.theme.TextSecondary
import com.example.nexus.ui.theme.TextTertiary
import com.example.nexus.ui.theme.ThemeManager
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var agreedToTerms by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showRoleDialog by remember { mutableStateOf(false) }
    var pendingFirebaseUser by remember { mutableStateOf<FirebaseUser?>(null) }
    val scope = rememberCoroutineScope()

    val accentColor = ThemeManager.accentPrimary

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // ── Top Section with animated header (fixed at top) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor,
                            accentColor.copy(alpha = 0.9f)
                        )
                    )
                )
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(bottom = 16.dp)
            ) {
                // Shield icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Nexus Logo Text
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("N")
                        }
                        withStyle(style = SpanStyle(color = NexusGreen, fontWeight = FontWeight.ExtraBold)) {
                            append("e")
                        }
                        withStyle(style = SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("xus")
                        }
                    },
                    fontSize = 48.sp,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "Lifeline for Workers",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }
        }

        // ── Form Section (scrollable) ──
        Column(
            modifier = Modifier
                .weight(1f)
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SurfaceWhite)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
                .imePadding()
                .navigationBarsPadding()
        ) {
          // Animated inner content — animation offset on content, not the scroll container
          Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {

            // Error message
            AnimatedVisibility(visible = errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = ErrorRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ErrorRed.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
            if (errorMessage != null) Spacer(modifier = Modifier.height(12.dp))

            // Email Address Label
            Text(
                text = "Email Address",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = TextPrimary
            )

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                placeholder = { Text("Enter your email address", color = TextTertiary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = GrayLight
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Label
            Text(
                text = "Password",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = TextPrimary
            )

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = null },
                placeholder = { Text("Enter your password", color = TextTertiary) },
                trailingIcon = {
                    val image = if (passwordVisible)
                        Icons.Filled.Visibility
                    else
                        Icons.Filled.VisibilityOff

                    val description = if (passwordVisible) "Hide password" else "Show password"

                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description, tint = GrayMedium)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = GrayLight
                ),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true
            )

            // Forgot Password
            Text(
                text = "Forgot password",
                color = accentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 8.dp)
                    .clickable { /* TODO */ }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Terms Checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = { agreedToTerms = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = accentColor,
                        uncheckedColor = GrayMedium
                    )
                )
                Text(
                    text = buildAnnotatedString {
                        append("I read and agreed to ")
                        withStyle(style = SpanStyle(color = accentColor, fontWeight = FontWeight.SemiBold)) {
                            append("User Agreement")
                        }
                        append(" and\n")
                        withStyle(style = SpanStyle(color = accentColor, fontWeight = FontWeight.SemiBold)) {
                            append("privacy policy")
                        }
                    },
                    fontSize = 12.sp,
                    color = GrayMedium,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sign In Button
            Button(
                onClick = {
                    errorMessage = null
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Please enter email and password"
                    } else {
                        isLoading = true
                        scope.launch {
                            val result = AuthManager.signIn(email.trim(), password.trim())
                            isLoading = false
                            result.onSuccess { user ->
                                SessionManager.setUser(user)
                                navController.navigate("main") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }.onFailure { e ->
                                errorMessage = e.message ?: "Invalid email or password"
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 1.dp
                ),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Sign in",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Or Divider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = GrayLight)
                Text(
                    text = "or",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = GrayMedium,
                    fontSize = 14.sp
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = GrayLight)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Google Sign In Button
            OutlinedButton(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    scope.launch {
                        AuthManager.signInWithGoogle(context)
                            .onSuccess { result ->
                                if (result.existingUser != null) {
                                    SessionManager.setUser(result.existingUser)
                                    navController.navigate("main") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    pendingFirebaseUser = result.firebaseUser
                                    showRoleDialog = true
                                    isLoading = false
                                }
                            }.onFailure { e ->
                                errorMessage = e.message ?: "Google Sign-In failed"
                                isLoading = false
                            }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, GrayLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceWhite
                ),
                enabled = !isLoading
            ) {
                Text(
                    text = "Sign in with Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Footer section (animated) ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Footer
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Don't have an account? ",
                        color = GrayMedium,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Sign Up",
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            navController.navigate("signup")
                        }
                    )
                }
            }
          } // end animated inner content
        }
    }

    // ── Role selection dialog for new Google sign-in users ──
    if (showRoleDialog && pendingFirebaseUser != null) {
        AlertDialog(
            onDismissRequest = {
                showRoleDialog = false
                pendingFirebaseUser = null
            },
            title = {
                Text(
                    text = "Select Your Role",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Are you a Worker or Supervisor?",
                        fontSize = 14.sp,
                        color = GrayMedium
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Worker button
                        Button(
                            onClick = {
                                showRoleDialog = false
                                isLoading = true
                                scope.launch {
                                    val result = AuthManager.createGoogleUserProfile(
                                        pendingFirebaseUser!!, UserRole.WORKER
                                    )
                                    isLoading = false
                                    result.onSuccess { user ->
                                        SessionManager.setUser(user)
                                        navController.navigate("main") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }.onFailure { e ->
                                        errorMessage = e.message ?: "Failed to create profile"
                                    }
                                    pendingFirebaseUser = null
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Icon(Icons.Filled.Engineering, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Worker", fontWeight = FontWeight.Bold)
                        }
                        // Supervisor button
                        Button(
                            onClick = {
                                showRoleDialog = false
                                isLoading = true
                                scope.launch {
                                    val result = AuthManager.createGoogleUserProfile(
                                        pendingFirebaseUser!!, UserRole.SUPERVISOR
                                    )
                                    isLoading = false
                                    result.onSuccess { user ->
                                        SessionManager.setUser(user)
                                        navController.navigate("main") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }.onFailure { e ->
                                        errorMessage = e.message ?: "Failed to create profile"
                                    }
                                    pendingFirebaseUser = null
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Icon(Icons.Filled.SupervisorAccount, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Supervisor", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    showRoleDialog = false
                    pendingFirebaseUser = null
                    AuthManager.signOut()
                }) {
                    Text("Cancel", color = GrayMedium)
                }
            }
        )
    }
}
