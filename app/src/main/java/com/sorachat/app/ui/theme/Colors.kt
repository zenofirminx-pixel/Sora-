package com.sorachat.app.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

private const val PREFS = "sora_settings"
private const val KEY_DARK = "dark_theme"

/** Compose redraws every screen that reads a color when this changes. */
var isDarkTheme by mutableStateOf(true)
    private set

fun loadTheme(context: Context) {
    isDarkTheme = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DARK, true)
}

fun setDarkTheme(context: Context, dark: Boolean) {
    isDarkTheme = dark
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_DARK, dark).apply()
}

private fun pick(dark: Long, light: Long) = Color(if (isDarkTheme) dark else light)

val Background: Color get() = pick(0xFF030405, 0xFFF7F8FA)
val Panel: Color get() = pick(0xFF0D1118, 0xFFFFFFFF)
val Panel2: Color get() = pick(0xFF121923, 0xFFE9EDF3)
val Border: Color get() = pick(0xFF253142, 0xFFD5DBE3)
val BarColor: Color get() = pick(0xFF070A0E, 0xFFFFFFFF)
val UserBubble: Color get() = pick(0xFF102A49, 0xFFDCEBFF)
val IconBox: Color get() = pick(0xFF10243B, 0xFFDCEBFF)
val TextPrimary: Color get() = pick(0xFFF7F9FC, 0xFF14181F)
val Muted: Color get() = pick(0xFF929BA8, 0xFF5C6673)
val Blue = Color(0xFF087BFF)
val Cyan: Color get() = pick(0xFF12A8FF, 0xFF0567D1)
