package com.sorachat.app

import com.sorachat.app.data.api.SoraApi
import com.sorachat.app.data.readAttachment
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

@Composable
@Composable
fun MainShell(user: FirebaseUser, auth: FirebaseAuth, api: SoraApi) {
    var tab by remember { mutableStateOf("Accueil") }
    var conversationId by remember { mutableStateOf<String?>(null) }
    var chatTitle by remember { mutableStateOf("Nouvelle conversation") }
    var messages by remember { mutableStateOf(listOf<SoraMessage>()) }
    var conversations by remember { mutableStateOf(listOf<Conversation>()) }
    var busy by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("") }
    var attachment by remember { mutableStateOf<AttachmentPayload?>(null) }
    var drawer by remember { mutableStateOf(false) }
    var subPage by remember { mutableStateOf("") }
    var darkMode by remember { mutableStateOf(true) }
    var ephemeralEnabled by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val token = suspend { user.getIdToken(false).await().token ?: throw Exception("Session Firebase invalide.") }

    fun refresh() { scope.launch { loading = true; try { conversations = api.conversations(token()) } catch (e: Exception) { error = e.message ?: "Erreur" }; loading = false } }
    LaunchedEffect(user.uid) { refresh() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try { attachment = readAttachment(context, uri); error = "" }
            catch (e: Exception) { error = e.message ?: "Impossible de lire ce fichier." }
        }
    }

    if (conversationId != null) {
        ChatScreen(chatTitle, messages, draft, { draft = it }, attachment, { attachment = null }, busy, error,
            ephemeralEnabled = ephemeralEnabled,
            onBack = { conversationId = null; messages = emptyList(); error = ""; refresh() },
            onAttach = { picker.launch(arrayOf("image/*", "application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) },
            onBranch = {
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
            },
            onShare = {
                val current = conversationId
                if (!current.isNullOrBlank()) scope.launch {
                    try {
                        val result = api.shareConversation(token(), current)
                        val url = result.optString("shareUrl").ifBlank { result.optString("url").ifBlank { result.optJSONObject("share")?.optString("url").orEmpty() } }
                        if (url.isBlank()) error = "Le serveur OpenAll n'a pas retourné de lien de partage."
                        else { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url), "Partager la conversation")) }
                    } catch (e: Exception) { error = e.message ?: "Impossible de partager cette conversation." }
                }
            },
            onEphemeral = { enabled ->
                val current = conversationId
                if (!current.isNullOrBlank()) scope.launch {
                    try { api.setEphemeral(token(), current, enabled); ephemeralEnabled = enabled }
                    catch (e: Exception) { error = e.message ?: "Impossible de modifier les messages éphémères." }
                }
            },
            onSearch = { query ->
                val current = conversationId
                if (!current.isNullOrBlank()) scope.launch {
                    try {
                        val result = api.searchConversation(token(), current, query)
                        val rows = result.optJSONArray("messages") ?: result.optJSONArray("results")
                        val summary = if (rows != null) (0 until rows.length()).joinToString("\n\n") { i -> rows.optJSONObject(i)?.optString("content").orEmpty().ifBlank { rows.optJSONObject(i)?.toString().orEmpty() } }.ifBlank { "Aucun résultat." } else result.toString(2)
                        error = "Résultats de recherche :\n$summary"
                    } catch (e: Exception) { error = e.message ?: "Recherche impossible." }
                }
            },
            onDelete = {
                val current = conversationId
                if (!current.isNullOrBlank()) scope.launch {
                    try { api.deleteConversation(token(), current); conversationId = null; messages = emptyList(); ephemeralEnabled = false; error = "Conversation supprimée."; refresh() }
                    catch (e: Exception) { error = e.message ?: "Impossible de supprimer la conversation." }
                }
            },
            onSend = {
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
            })
        return
    }

    if (subPage == "profile") {
        ProfileScreen(user, api, onBack = { subPage = "" }, onError = { error = it })
        return
    }
    if (subPage == "memory") {
        SimplePage("Ma mémoire", onBack = { subPage = "" }) {
            Text("La mémoire personnelle synchronisée n'est pas encore exposée par le serveur OpenAll.", color = Muted, fontSize = 14.sp)
            Text("Les conversations restent enregistrées dans votre compte Firebase. Cette page ne stocke pas de données personnelles supplémentaires.", color = White, fontSize = 13.sp)
        }
        return
    }

    Column(Modifier.fillMaxSize().background(Black)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { drawer = !drawer }) { Icon(Icons.Default.Menu, null, tint = White) }
            SoraMark(26); Spacer(Modifier.width(9.dp)); Text("Sora", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.weight(1f)); Text("✦", color = Cyan, fontSize = 21.sp)
        }
        if (drawer) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp)) {
                Text(user.displayName ?: "Mon compte", color = White, fontWeight = FontWeight.Bold)
                Text(user.email ?: "", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                DrawerItem("Mon assistant", Icons.Default.SmartToy) { drawer = false; tab = "Accueil" }
                DrawerItem("Historique", Icons.Default.History) { drawer = false; tab = "Historique" }
                DrawerItem("Mon profil", Icons.Default.Person) { drawer = false; subPage = "profile" }
                DrawerItem("Ma mémoire", Icons.Default.Star) { drawer = false; subPage = "memory" }
                DrawerItem("Paramètres", Icons.Default.Settings) { drawer = false; tab = "Paramètres" }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { auth.signOut(); drawer = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Se déconnecter") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                "Accueil" -> HomeScreen(user, conversations, loading, onNew = { conversationId = ""; chatTitle = "Nouvelle conversation"; messages = emptyList() }, onOpen = { c -> scope.launch { try { messages = api.messages(token(), c.id); conversationId = c.id; chatTitle = c.title } catch (e: Exception) { error = e.message ?: "Erreur" } } }, onHistory = { tab = "Historique" }, onError = { error = it })
                "Historique" -> HistoryScreen(conversations, loading, onRefresh = { refresh() }, onOpen = { c -> scope.launch { try { messages = api.messages(token(), c.id); conversationId = c.id; chatTitle = c.title } catch (e: Exception) { error = e.message ?: "Erreur" } } }, onNew = { conversationId = ""; chatTitle = "Nouvelle conversation"; messages = emptyList() })
                "Paramètres" -> SettingsScreen(user, darkMode, { darkMode = it }, onMemory = { subPage = "memory" }, onSignOut = { auth.signOut() })
                else -> SettingsScreen(user, darkMode, { darkMode = it }, onMemory = { subPage = "memory" }, onSignOut = { auth.signOut() })
            }
            if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 18.dp, vertical = 5.dp))
        }
        BottomBar(tab) { drawer = false; tab = it }
    }
}

