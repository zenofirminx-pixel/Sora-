package com.sorachat.app.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

/** Notes gardées sur le téléphone, séparées par compte. */
object MemoryStore {
    const val MAX = 2_000

    private fun prefs(context: Context) = context.getSharedPreferences(
        "sora_memory_" + (FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous"), Context.MODE_PRIVATE
    )

    fun read(context: Context): String = prefs(context).getString("notes", "").orEmpty()
    fun write(context: Context, notes: String) = prefs(context).edit().putString("notes", notes.take(MAX)).apply()
    fun add(context: Context, note: String) = write(context, listOf(read(context), note.trim()).filter { it.isNotBlank() }.joinToString("\n"))
}
