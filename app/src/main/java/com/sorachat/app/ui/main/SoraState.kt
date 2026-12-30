package com.sorachat.app.ui.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseUser
import com.sorachat.app.data.SoraApi
import com.sorachat.app.data.readAttachment
import com.sorachat.app.model.AttachmentPayload
import com.sorachat.app.model.Conversation
import com.sorachat.app.model.SoraMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SoraState(
    private val user: FirebaseUser,
    val api: SoraApi,
    private val scope: CoroutineScope
) {
    var tab by mutableStateOf("Accueil")
    var conversationId by mutableStateOf<String?>(null)
    var chatTitle by mutableStateOf("Nouvelle conversation")
    var messages by mutableStateOf(listOf<SoraMessage>())
    var conversations by mutableStateOf(listOf<Conversation>())
    var busy by mutableStateOf(false)
    var loading by mutableStateOf(false)
    var error by mutableStateOf("")
    var draft by mutableStateOf("")
    var attachment by mutableStateOf<AttachmentPayload?>(null)
    var drawer by mutableStateOf(false)
    var subPage by mutableStateOf("")
    var darkMode by mutableStateOf(true)
    var ephemeralEnabled by mutableStateOf(false)

    private suspend fun token(): String =
        user.getIdToken(false).await().token ?: throw Exception("Session Firebase invalide.")

    fun refresh() {
        scope.launch { loading = true; try { conversations = api.conversations(token()) } catch (e: Exception) { error = e.message ?: "Erreur" }; loading = false }
    }

    fun newChat() {
        conversationId = ""; chatTitle = "Nouvelle conversation"; messages = emptyList()
    }

    fun open(c: Conversation) {
        scope.launch {
            try { messages = api.messages(token(), c.id); conversationId = c.id; chatTitle = c.title }
            catch (e: Exception) { error = e.message ?: "Erreur" }
        }
    }

    fun back() {
        conversationId = null; messages = emptyList(); error = ""; refresh()
    }

    fun attach(context: Context, uri: Uri) {
        scope.launch {
            try { attachment = readAttachment(context, uri); error = "" }
            catch (e: Exception) { error = e.message ?: "Impossible de lire ce fichier." }
        }
    }

    fun branch() {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try {
                val result = api.createBranch(token(), current)
                val branch = result.optJSONObject("conversation")
                val branchId = result.optString("conversationId").ifBlank { result.optString("id").ifBlank { branch?.optString("id").orEmpty() } }
                if (branchId.isBlank()) error = "Branche créée, mais le serveur n'a pas retourné son identifiant."
                else { conversationId = branchId; messages = api.messages(token(), branchId); chatTitle = result.optString("title", "Branche de $chatTitle"); refresh() }
            } catch (e: Exception) { error = e.message ?: "Impossible de créer la branche." }
        }
    }

    fun share(context: Context) {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try {
                val result = api.shareConversation(token(), current)
                val url = result.optString("shareUrl").ifBlank { result.optString("url").ifBlank { result.optJSONObject("share")?.optString("url").orEmpty() } }
                if (url.isBlank()) error = "Le serveur OpenAll n'a pas retourné de lien de partage."
                else { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url), "Partager la conversation")) }
            } catch (e: Exception) { error = e.message ?: "Impossible de partager cette conversation." }
        }
    }

    fun setEphemeral(enabled: Boolean) {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try { api.setEphemeral(token(), current, enabled); ephemeralEnabled = enabled }
            catch (e: Exception) { error = e.message ?: "Impossible de modifier les messages éphémères." }
        }
    }

    fun search(query: String) {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try {
                val result = api.searchConversation(token(), current, query)
                val rows = result.optJSONArray("messages") ?: result.optJSONArray("results")
                val summary = if (rows != null) (0 until rows.length()).joinToString("\n\n") { i -> rows.optJSONObject(i)?.optString("content").orEmpty().ifBlank { rows.optJSONObject(i)?.toString().orEmpty() } }.ifBlank { "Aucun résultat." } else result.toString(2)
                error = "Résultats de recherche :\n$summary"
            } catch (e: Exception) { error = e.message ?: "Recherche impossible." }
        }
    }

    fun delete() {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try { api.deleteConversation(token(), current); conversationId = null; messages = emptyList(); ephemeralEnabled = false; error = "Conversation supprimée."; refresh() }
            catch (e: Exception) { error = e.message ?: "Impossible de supprimer la conversation." }
        }
    }

    fun send() {
        val text = draft.trim(); if ((text.isNotEmpty() || attachment != null) && !busy) {
            val file = attachment; val previous = messages
            messages = previous + SoraMessage("user", if (text.isBlank()) "[${file?.name}]" else text, file)
            draft = ""; attachment = null; busy = true; error = ""
            scope.launch {
                try {
                    val (id, reply) = api.send(token(), conversationId, text.ifBlank { "Analyse le fichier joint." }, previous, file)
                    conversationId = id
                    messages = messages + SoraMessage("assistant", reply)
                } catch (e: Exception) { error = e.message ?: "Envoi impossible."; messages = messages.dropLast(1); draft = text; attachment = file }
                busy = false
            }
        }
    }
}
