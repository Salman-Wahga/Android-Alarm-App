package com.example.alarm

import android.content.Context

// In your preferences helper (e.g., ThemePreferences.kt)
class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean("dark_theme", enabled).apply()
    }

    fun isDarkTheme(): Boolean {
        return prefs.getBoolean("dark_theme", false) // false = light by default
    }
}