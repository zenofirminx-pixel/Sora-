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
import com.sorachat.app.model.GenerationStep
import com.sorachat.app.R

class SoraState(
    private val user: FirebaseUser,
    val api: SoraApi,
    private val scope: CoroutineScope,
    private val context: Context
) {
    var tab by mutableStateOf("home")
    var conversationId by mutableStateOf<String?>(null)
    var chatTitle by mutableStateOf(context.getString(R.string.new_chat))
    var messages by mutableStateOf(listOf<SoraMessage>())
    var conversations by mutableStateOf(listOf<Conversation>())
    var busy by mutableStateOf(false)
    var step by mutableStateOf(GenerationStep.SENDING)
    var streaming by mutableStateOf("")
    var loading by mutableStateOf(false)
    var error by mutableStateOf("")
    var draft by mutableStateOf("")
    var attachment by mutableStateOf<AttachmentPayload?>(null)
    var drawer by mutableStateOf(false)
    var subPage by mutableStateOf("")
    var ephemeralEnabled by mutableStateOf(false)

    // Change à chaque changement de conversation : une réponse en retard est alors ignorée.
    private var epoch = 0
    private fun leaveConversation() {
        epoch++; busy = false; streaming = ""; error = ""
        draft = ""; attachment = null; ephemeralEnabled = false
    }

    private suspend fun token(): String =
        user.getIdToken(false).await().token ?: throw Exception(context.getString(R.string.bad_session))

    fun refresh() {
        scope.launch { loading = true; try { conversations = api.conversations(token()) } catch (e: Exception) { error = e.message ?: context.getString(R.string.error) }; loading = false }
    }

    fun newChat() {
        leaveConversation(); conversationId = ""; chatTitle = context.getString(R.string.new_chat); messages = emptyList()
    }

    fun open(c: Conversation) {
        scope.launch {
            try { val loaded = api.messages(token(), c.id); leaveConversation(); messages = loaded; loadImages(); conversationId = c.id; chatTitle = c.title.ifBlank { context.getString(R.string.new_chat) } }
            catch (e: Exception) { error = e.message ?: context.getString(R.string.error) }
        }
    }

    // Les images arrivent après le texte, une par une.
    private fun loadImages() {
        val paths = messages.mapNotNull { it.imagePath }
        scope.launch {
            for (path in paths) runCatching { api.image(token(), path) }.onSuccess { image ->
                messages = messages.map { if (it.imagePath == path) it.copy(attachment = image) else it }
            }
        }
    }

    fun back() {
        leaveConversation(); conversationId = null; messages = emptyList(); refresh()
    }

    fun attach(context: Context, uri: Uri) {
        scope.launch {
            try { attachment = readAttachment(context, uri); error = "" }
            catch (e: Exception) { error = e.message ?: context.getString(R.string.cannot_read) }
        }
    }

    fun branch() {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try {
                val result = api.createBranch(token(), current)
                val branch = result.optJSONObject("conversation")
                val branchId = result.optString("conversationId").ifBlank { result.optString("id").ifBlank { branch?.optString("id").orEmpty() } }
                if (branchId.isBlank()) error = context.getString(R.string.branch_no_id)
                else { leaveConversation(); conversationId = branchId; messages = api.messages(token(), branchId); loadImages(); chatTitle = result.optString("title", context.getString(R.string.branch_of, chatTitle)); refresh() }
            } catch (e: Exception) { error = e.message ?: context.getString(R.string.branch_failed) }
        }
    }

    fun share(activity: Context) {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try {
                val result = api.shareConversation(token(), current)
                val url = result.optString("shareUrl").ifBlank { result.optString("url").ifBlank { result.optJSONObject("share")?.optString("url").orEmpty() } }
                if (url.isBlank()) error = context.getString(R.string.no_share_link)
                else { activity.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url), context.getString(R.string.share_title))) }
            } catch (e: Exception) { error = e.message ?: context.getString(R.string.share_failed) }
        }
    }

    fun setEphemeral(enabled: Boolean) {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try { api.setEphemeral(token(), current, enabled); ephemeralEnabled = enabled }
            catch (e: Exception) { error = e.message ?: context.getString(R.string.ephemeral_failed) }
        }
    }

    fun search(query: String) {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try {
                val result = api.searchConversation(token(), current, query)
                val rows = result.optJSONArray("messages") ?: result.optJSONArray("results")
                val summary = if (rows != null) (0 until rows.length()).joinToString("\n\n") { i -> rows.optJSONObject(i)?.optString("content").orEmpty().ifBlank { rows.optJSONObject(i)?.toString().orEmpty() } }.ifBlank { context.getString(R.string.no_result) } else result.toString(2)
                error = context.getString(R.string.search_results, summary)
            } catch (e: Exception) { error = e.message ?: context.getString(R.string.search_failed) }
        }
    }

    fun delete() {
        val current = conversationId
        if (!current.isNullOrBlank()) scope.launch {
            try { api.deleteConversation(token(), current); leaveConversation(); conversationId = null; messages = emptyList(); ephemeralEnabled = false; error = context.getString(R.string.deleted); refresh() }
            catch (e: Exception) { error = e.message ?: context.getString(R.string.delete_failed) }
        }
    }

    /** [fromTerminal] envoie un résultat de commande sans toucher au brouillon. */
    fun send(fromTerminal: String? = null) {
        val text = (fromTerminal ?: draft).trim()
        val file = if (fromTerminal == null) attachment else null
        if ((text.isEmpty() && file == null) || busy) return
        val previous = messages
        val mine = epoch
        val target = conversationId
        messages = previous + SoraMessage("user", if (text.isBlank()) "[${file?.name}]" else text, file)
        if (fromTerminal == null) { draft = ""; attachment = null }
        busy = true; step = GenerationStep.SENDING; streaming = ""; error = ""
        scope.launch {
            try {
                val (id, reply) = api.send(token(), target, text.ifBlank { context.getString(R.string.analyze_attachment) }, previous, file,
                    { if (mine == epoch) step = it }, { if (mine == epoch) streaming = it })
                if (mine == epoch) { conversationId = id; messages = messages + SoraMessage("assistant", reply) }
            } catch (e: Exception) {
                if (mine == epoch) {
                    error = e.message ?: context.getString(R.string.send_failed)
                    messages = previous
                    if (fromTerminal == null) { draft = text; attachment = file }
                }
            }
            if (mine == epoch) { busy = false; streaming = "" }
        }
    }
}
