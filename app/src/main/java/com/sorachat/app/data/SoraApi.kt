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
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.Response
import com.sorachat.app.model.GenerationStep
import com.sorachat.app.R

class SoraApi(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    private val base get() = BuildConfig.SORACHAT_API_BASE_URL.trimEnd('/')

    private suspend fun request(path: String, token: String, method: String = "GET", body: JSONObject? = null, onStep: ((GenerationStep) -> Unit)? = null): JSONObject = withContext(Dispatchers.IO) {
        require(!base.contains("YOUR-SORACHAT")) { context.getString(R.string.configure_url) }
        val builder = Request.Builder().url("$base/api/sora$path").header("Authorization", "Bearer $token")
        if (body != null) builder.header("Content-Type", "application/json; charset=utf-8").method(method, body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        else builder.method(method, null)
        val http = if (onStep == null) client else client.newBuilder().eventListener(object : EventListener() {
            override fun requestBodyEnd(call: Call, byteCount: Long) = onStep(GenerationStep.THINKING)
            override fun responseHeadersEnd(call: Call, response: Response) = onStep(GenerationStep.RECEIVING)
        }).build()
        http.newCall(builder.build()).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
            if (!response.isSuccessful) throw Exception(json.optString("error").replace("SoraChat", "OpenAll").ifBlank { context.getString(R.string.server_error, response.code) })
            json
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
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { SoraMessage(it.optString("role"), it.optString("content")) } }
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
    suspend fun send(token: String, id: String?, text: String, history: List<SoraMessage>, attachment: AttachmentPayload?, onStep: (GenerationStep) -> Unit): Pair<String,String> {
        val body = JSONObject().put("message", text).put("language", context.getString(R.string.language_code))
        if (!id.isNullOrBlank()) body.put("conversationId", id)
        val hist = JSONArray(); history.takeLast(20).forEach { hist.put(JSONObject().put("role", it.role).put("content", it.content)) }
        body.put("history", hist)
        if (attachment != null) body.put("attachment", JSONObject().put("name", attachment.name).put("mimeType", attachment.mimeType).put("type", attachment.type).put("data", attachment.data))
        val result = request("/chat", token, "POST", body, onStep)
        return result.optString("conversationId") to result.optString("reply", context.getString(R.string.no_reply))
    }
}
