package com.example.nexus.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class AccentTheme(
    val name: String,
    val primary: Color,
    val secondary: Color,   // lighter variant
    val tertiary: Color      // darker/complementary variant
)

object ThemeManager {

    val accentOptions = listOf(
        AccentTheme("Indigo", Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFF7C3AED)),
        AccentTheme("Violet", Color(0xFF7C3AED), Color(0xFFA78BFA), Color(0xFF6D28D9)),
        AccentTheme("Blue", Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFF1D4ED8)),
        AccentTheme("Teal", Color(0xFF0D9488), Color(0xFF5EEAD4), Color(0xFF0F766E)),
        AccentTheme("Emerald", Color(0xFF059669), Color(0xFF6EE7B7), Color(0xFF047857)),
        AccentTheme("Rose", Color(0xFFE11D48), Color(0xFFFDA4AF), Color(0xFFBE123C)),
        AccentTheme("Orange", Color(0xFFEA580C), Color(0xFFFB923C), Color(0xFFC2410C)),
        AccentTheme("Amber", Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFB45309)),
        AccentTheme("Cyan", Color(0xFF0891B2), Color(0xFF67E8F9), Color(0xFF0E7490)),
        AccentTheme("Pink", Color(0xFFDB2777), Color(0xFFF9A8D4), Color(0xFFBE185D)),
        AccentTheme("Lime", Color(0xFF65A30D), Color(0xFFBEF264), Color(0xFF4D7C0F)),
        AccentTheme("Slate", Color(0xFF475569), Color(0xFF94A3B8), Color(0xFF334155))
    )

    // Observable state — changing this triggers recomposition across the app
    var currentAccent by mutableStateOf(accentOptions[3])  // Teal default
        private set

    val accentPrimary: Color get() = currentAccent.primary
    val accentLight: Color get() = currentAccent.secondary
    val accentDark: Color get() = currentAccent.tertiary

    fun setAccent(name: String) {
        val theme = accentOptions.find { it.name == name }
        if (theme != null) {
            currentAccent = theme
        }
    }

    fun setAccent(theme: AccentTheme) {
        currentAccent = theme
    }
}
