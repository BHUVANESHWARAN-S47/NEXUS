package com.example.nexus.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nexus.ui.theme.NexusGreen
import com.example.nexus.ui.theme.SuccessGreen
import com.example.nexus.ui.theme.ThemeManager
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WelcomeScreen(navController: NavController) {

    val accentColor = ThemeManager.accentPrimary

    // ── Entrance animations (Duolingo-style staggered fade + slide) ──
    val mascotScale = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleSlide = remember { Animatable(30f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleSlide = remember { Animatable(20f) }
    val bottomAlpha = remember { Animatable(0f) }
    val bottomSlide = remember { Animatable(40f) }

    LaunchedEffect(Unit) {
        // Mascot bounces in first
        mascotScale.animateTo(1.1f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        mascotScale.animateTo(1f, animationSpec = tween(200))
        // Then title slides up
        delay(100)
        titleAlpha.animateTo(1f, animationSpec = tween(400))
        titleSlide.animateTo(0f, animationSpec = tween(400, easing = FastOutSlowInEasing))
        // Subtitle
        subtitleAlpha.animateTo(1f, animationSpec = tween(350))
        subtitleSlide.animateTo(0f, animationSpec = tween(350, easing = FastOutSlowInEasing))
        // Bottom content
        delay(50)
        bottomAlpha.animateTo(1f, animationSpec = tween(400))
        bottomSlide.animateTo(0f, animationSpec = tween(400, easing = FastOutSlowInEasing))
    }

    // ── Continuous animations ──
    val infiniteTransition = rememberInfiniteTransition(label = "welcome")

    // Mascot gentle bounce
    val mascotBounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    // Pulsing glow rings
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    // Floating particles rotation
    val particleAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF0FDFA),  // Teal-tinted cream top
                        Color.White,
                        Color(0xFFE0F2F1),  // Light teal bottom
                        accentColor.copy(alpha = 0.08f)
                    )
                )
            )
    ) {
        // ── Content ──
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // ── Animated Mascot Area ──
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(220.dp)
                    .scale(mascotScale.value)
                    .offset(y = mascotBounce.dp)
            ) {
                // Floating particles orbiting
                Canvas(modifier = Modifier.size(220.dp)) {
                    val centerX = size.width / 2
                    val centerY = size.height / 2
                    val radius = size.width / 2 - 10f

                    // Small orbiting dots
                    for (i in 0..5) {
                        val angle = Math.toRadians((particleAngle + i * 60).toDouble())
                        val px = centerX + radius * cos(angle).toFloat()
                        val py = centerY + radius * sin(angle).toFloat()
                        val dotSize = if (i % 2 == 0) 5f else 3.5f
                        val dotColor = if (i % 3 == 0) accentColor else if (i % 3 == 1) NexusGreen else Color(0xFF4F46E5)
                        drawCircle(
                            color = dotColor.copy(alpha = 0.6f),
                            radius = dotSize,
                            center = Offset(px, py)
                        )
                    }
                }

                // Pulsing outer ring
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = accentColor,
                            style = Stroke(width = 3f),
                            radius = size.minDimension / 2
                        )
                    }
                }

                // Second pulse ring (offset timing via smaller size)
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .scale(pulseScale * 0.9f)
                        .alpha(pulseAlpha * 0.6f)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = NexusGreen,
                            style = Stroke(width = 2f),
                            radius = size.minDimension / 2
                        )
                    }
                }

                // Main mascot circle — Shield icon (safety mascot)
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accentColor,
                                    accentColor.copy(alpha = 0.85f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Safety Shield",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                }

                // Small accent badge (like Duolingo's streak badge)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-10).dp, y = (-10).dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NexusGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── App Title (animated slide-in) ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .offset(y = titleSlide.value.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color(0xFF37474F), fontWeight = FontWeight.Bold)) {
                            append("Lifeline for ")
                        }
                        withStyle(style = SpanStyle(color = NexusGreen, fontWeight = FontWeight.Bold)) {
                            append("Workers")
                        }
                    },
                    fontSize = 28.sp,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "NEXUS",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    letterSpacing = 6.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Subtitle tagline (animated) ──
            Text(
                text = "Protecting your team, every moment.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF78909C),
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .alpha(subtitleAlpha.value)
                    .offset(y = subtitleSlide.value.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // ── Bottom Section (animated slide-up) ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(bottomAlpha.value)
                    .offset(y = bottomSlide.value.dp)
            ) {
                // Get Started Button
                Button(
                    onClick = {
                        navController.navigate("login") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))


                // "Don't have an account? Sign Up"
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Don't have an account? ",
                        color = Color(0xFF9E9E9E),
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

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun SocialIconCircle(text: String, color: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
