package com.sorachat.app.data

import android.content.Context

class Preferences(context: Context) {
    private val prefs = context.getSharedPreferences(
        "sora_preferences",
        Context.MODE_PRIVATE
    )

    var language: String
        get() = prefs.getString("language", "Français") ?: "Français"
        set(value) {
            prefs.edit().putString("language", value).apply()
        }
}
