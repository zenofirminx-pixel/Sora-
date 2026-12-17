package com.sorachat.app.data.api

import com.sorachat.app.*
import com.sorachat.app.BuildConfig
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import android.util.Base64

class SoraApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    private val base get() = BuildConfig.SORACHAT_API_BASE_URL.trimEnd('/')

    private suspend fun request(path: String, token: String, method: String = "GET", body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        require(!base.contains("YOUR-SORACHAT")) { "Configurez l’URL du serveur OpenAll dans app/build.gradle.kts." }
        val builder = Request.Builder().url("$base/api/sora$path").header("Authorization", "Bearer $token")
        if (body != null) builder.header("Content-Type", "application/json; charset=utf-8").method(method, body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        else builder.method(method, null)
        client.newCall(builder.build()).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
            if (!response.isSuccessful) throw Exception(json.optString("error").replace("SoraChat", "OpenAll").ifBlank { "Erreur du serveur OpenAll (${response.code})." })
            json
        }
    }

    suspend fun health(): Boolean = withContext(Dispatchers.IO) {
        require(!base.contains("YOUR-SORACHAT")) { "Configurez d’abord l’URL du serveur OpenAll." }
        client.newCall(Request.Builder().url("$base/api/sora/health").build()).execute().use { it.isSuccessful }
    }
    suspend fun conversations(token: String): List<Conversation> {
        val a = request("/conversations", token).optJSONArray("conversations") ?: JSONArray()
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { Conversation(it.optString("id"), it.optString("title", "Nouvelle conversation"), it.optString("updatedAt")) } }
    }
    suspend fun messages(token: String, id: String): List<SoraMessage> {
        val a = request("/conversations/$id/messages", token).optJSONArray("messages") ?: JSONArray()
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { row ->
            val file = row.optJSONObject("attachment")?.let { f ->
                AttachmentPayload(f.optString("name"), f.optString("mimeType"), f.optString("type"), f.optString("data"))
            }
            SoraMessage(row.optString("role"), row.optString("content"), file)
        } }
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
    suspend fun send(token: String, id: String?, text: String, history: List<SoraMessage>, attachment: AttachmentPayload?): Pair<String,String> {
        val body = JSONObject().put("message", text).put("language", "fr")
        if (!id.isNullOrBlank()) body.put("conversationId", id)
        val hist = JSONArray(); history.takeLast(20).forEach { message ->
            val item = JSONObject().put("role", message.role).put("content", message.content)
            message.attachment?.let { f -> item.put("attachment", JSONObject().put("name", f.name).put("mimeType", f.mimeType).put("type", f.type).put("data", f.data)) }
            hist.put(item)
        }
        body.put("history", hist)
        if (attachment != null) body.put("attachment", JSONObject().put("name", attachment.name).put("mimeType", attachment.mimeType).put("type", attachment.type).put("data", attachment.data))
        val result = request("/chat", token, "POST", body)
        return result.optString("conversationId") to result.optString("reply", "Je n'ai pas reçu de réponse.")
    }

    suspend fun getProfile(token: String): UserProfile {
        val result = request("/profile", token)
        val p = result.optJSONObject("profile") ?: result
        return UserProfile(p.optString("displayName"), p.optString("username"), p.optString("bio"), p.optString("photoUrl"))
    }

    suspend fun updateProfile(token: String, profile: UserProfile): UserProfile {
        val result = request("/profile", token, "PUT", JSONObject()
            .put("displayName", profile.displayName).put("username", profile.username)
            .put("bio", profile.bio).put("photoUrl", profile.photoUrl))
        val p = result.optJSONObject("profile") ?: result
        return UserProfile(p.optString("displayName", profile.displayName), p.optString("username", profile.username),
            p.optString("bio", profile.bio), p.optString("photoUrl", profile.photoUrl))
    }
}
