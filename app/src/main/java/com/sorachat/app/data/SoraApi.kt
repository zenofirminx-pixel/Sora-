package com.sorachat.app.data

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.sorachat.app.BuildConfig
import com.sorachat.app.model.AttachmentPayload
import com.sorachat.app.model.Conversation
import com.sorachat.app.model.SoraMessage
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import android.content.Context
import okhttp3.Response
import com.sorachat.app.model.GenerationStep
import com.sorachat.app.R

class SoraApi(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    private val base get() = BuildConfig.SORACHAT_API_BASE_URL.trimEnd('/')

    private fun requestBuilder(path: String, token: String, method: String, body: JSONObject?): Request.Builder {
        require(!base.contains("YOUR-SORACHAT")) { context.getString(R.string.configure_url) }
        val builder = Request.Builder().url("$base/api/sora$path").header("Authorization", "Bearer $token")
        if (body != null) builder.header("Content-Type", "application/json; charset=utf-8").method(method, body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        else builder.method(method, null)
        return builder
    }

    private fun parse(response: Response): JSONObject {
        val raw = response.body?.string().orEmpty()
        val json = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
        if (!response.isSuccessful) throw Exception(json.optString("error").replace("SoraChat", "OpenAll").ifBlank { context.getString(R.string.server_error, response.code) })
        return json
    }

    private suspend fun request(path: String, token: String, method: String = "GET", body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        client.newCall(requestBuilder(path, token, method, body).build()).execute().use { parse(it) }
    }

    // Lit les événements du serveur (SSE) : étapes, morceaux de texte, puis fin ou erreur.
    private suspend fun streamChat(token: String, body: JSONObject, onStep: (GenerationStep) -> Unit, onText: (String) -> Unit): JSONObject = withContext(Dispatchers.IO) {
        val request = requestBuilder("/chat", token, "POST", body)
            .header("Accept", "text/event-stream")
            .header("X-Sora-Steps", "1")
            .build()
        client.newCall(request).execute().use { response ->
            val source = response.body?.source()
            val isStream = response.header("Content-Type").orEmpty().startsWith("text/event-stream")
            if (!response.isSuccessful || !isStream || source == null) return@use parse(response)

            val text = StringBuilder()
            while (true) {
                val line = source.readUtf8Line() ?: break
                if (!line.startsWith("data: ")) continue
                val event = JSONObject(line.substring(6))
                if (event.has("error")) throw Exception(event.optString("error"))
                if (event.optBoolean("done")) return@use event
                when (event.optString("status")) {
                    "reading_file" -> onStep(GenerationStep.READING_FILE)
                    "history" -> onStep(GenerationStep.HISTORY)
                    "thinking" -> onStep(GenerationStep.THINKING)
                }
                if (event.has("delta")) {
                    onStep(GenerationStep.RECEIVING)
                    text.append(event.getString("delta"))
                    onText(text.toString())
                }
            }
            // La connexion s'est fermée avant l'événement de fin.
            throw Exception(context.getString(R.string.send_failed))
        }
    }

    suspend fun health(): Boolean = withContext(Dispatchers.IO) {
        require(!base.contains("YOUR-SORACHAT")) { context.getString(R.string.configure_url_first) }
        client.newCall(Request.Builder().url("$base/api/sora/health").build()).execute().use { it.isSuccessful }
    }
    suspend fun conversations(token: String): List<Conversation> {
        val a = request("/conversations", token).optJSONArray("conversations") ?: JSONArray()
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { Conversation(it.optString("id"), it.optString("title"), it.optString("updatedAt")) } }
    }
    suspend fun messages(token: String, id: String): List<SoraMessage> {
        val a = request("/conversations/$id/messages", token).optJSONArray("messages") ?: JSONArray()
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { SoraMessage(
            it.optString("role"), it.optString("content"),
            imagePath = it.optString("imageId").takeIf { image -> image.isNotBlank() }?.let { image -> "/conversations/$id/images/$image" }
        ) } }
    }
    suspend fun image(token: String, path: String): AttachmentPayload {
        val json = request(path, token)
        return AttachmentPayload("image.jpg", json.getString("mimeType"), "image", json.getString("data"))
    }
    suspend fun createBranch(token: String, id: String): JSONObject =
        request("/conversations/$id/branches", token, "POST", JSONObject())

    suspend fun shareConversation(token: String, id: String): JSONObject =
        request("/conversations/$id/share", token, "POST", JSONObject())

    suspend fun setEphemeral(token: String, id: String, enabled: Boolean): JSONObject =
        request("/conversations/$id/ephemeral", token, "POST", JSONObject().put("enabled", enabled))

    suspend fun searchConversation(token: String, id: String, query: String): JSONObject =
        request("/conversations/$id/search?q=" + java.net.URLEncoder.encode(query, "UTF-8"), token)

    suspend fun deleteConversation(token: String, id: String) {
        request("/conversations/$id", token, "DELETE")
    }
    suspend fun send(token: String, id: String?, text: String, history: List<SoraMessage>, attachment: AttachmentPayload?, onStep: (GenerationStep) -> Unit, onText: (String) -> Unit): Pair<String,String> {
        val body = JSONObject().put("message", text).put("language", context.getString(R.string.language_code))
        if (!id.isNullOrBlank()) body.put("conversationId", id)
        val hist = JSONArray()
        val notes = MemoryStore.read(context)
        if (notes.isNotBlank()) hist.put(JSONObject().put("role", "user").put("content", context.getString(R.string.memory_context, notes)))
        history.takeLast(20).forEach { hist.put(JSONObject().put("role", it.role).put("content", it.content)) }
        body.put("history", hist)
        if (attachment != null) body.put("attachment", JSONObject().put("name", attachment.name).put("mimeType", attachment.mimeType).put("type", attachment.type).put("data", attachment.data))
        val result = streamChat(token, body, onStep, onText)
        return result.optString("conversationId") to result.optString("reply", context.getString(R.string.no_reply))
    }
}
