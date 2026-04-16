package com.example.nexus.ui.theme

import androidx.compose.ui.graphics.Color

// ── Gray-Based Clean Theme ──

// Backgrounds
val BackgroundLight = Color(0xFFF5F5F5)       // Neutral light gray
val SurfaceWhite = Color(0xFFFFFFFF)
val GrayBackground = Color(0xFFEEEEEE)
val GraySurface = Color(0xFFFAFAFA)

// Accent Colors (kept blue for contrast on gray)
val PrimaryBlue = Color(0xFF4F46E5)           // Indigo 600 — accent
val PrimaryPurple = Color(0xFF7C3AED)         // Violet 600 — accent
val PrimaryLight = Color(0xFF818CF8)          // Indigo 400

// Gray Primary Variant (used in gray-only mode)
val GrayDark = Color(0xFF424242)              // Gray 800
val GrayMedium = Color(0xFF757575)            // Gray 600
val GrayLight = Color(0xFFBDBDBD)             // Gray 400

// Text Colors
val TextPrimary = Color(0xFF212121)           // Gray 900
val TextSecondary = Color(0xFF616161)         // Gray 700
val TextTertiary = Color(0xFF9E9E9E)          // Gray 500

// Status Colors
val SuccessGreen = Color(0xFF10B981)          // Emerald 500
val WarningOrange = Color(0xFFF59E0B)         // Amber 500
val ErrorRed = Color(0xFFEF4444)              // Red 500

// Gauge Colors
val GaugeTrack = Color(0xFFE8E8E8)            // Light gray track for gauge rings
val TealAccent = Color(0xFF0D9488)            // Teal 600 — Fall Detection
val IndigoAccent = Color(0xFF4F46E5)          // Indigo 600 — Gas Monitoring
val RoseAccent = Color(0xFFE11D48)            // Rose 600 — Critical
val BlueAccent = Color(0xFF2563EB)            // Blue 600 — Workers

// Legacy mappings
val NavyBlue = TextPrimary
val LightBlue = BackgroundLight
val GrayText = TextSecondary

// Orange Theme (Inspired by Food App Design)
val OrangePrimary = Color(0xFFE65100)         // Deep Orange
val OrangeAccent = Color(0xFFFF6D00)          // Orange Accent
val OrangeLight = Color(0xFFFF9E40)           // Light Orange
val OrangeBg = Color(0xFFFFF3E0)             // Very light orange bg
val PeachBg = Color(0xFFFBE9E7)             // Peach background
val NexusGreen = Color(0xFF4CAF50)           // Green for "Nexus" accent

// Material 3 Color Slots
val Blue80 = PrimaryLight
val BlueGrey80 = TextTertiary
val LightBlue80 = BackgroundLight

val Blue40 = PrimaryBlue
val BlueGrey40 = TextSecondary
val LightBlue40 = PrimaryBlue