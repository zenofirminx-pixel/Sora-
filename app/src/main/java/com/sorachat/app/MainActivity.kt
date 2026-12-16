package com.sorachat.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

private val Black = Color(0xFF030405)
private val Panel = Color(0xFF0D1118)
private val Panel2 = Color(0xFF121923)
private val Blue = Color(0xFF087BFF)
private val Cyan = Color(0xFF12A8FF)
private val White = Color(0xFFF7F9FC)
private val Muted = Color(0xFF929BA8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoraApp() }
    }
}

data class SoraMessage(val role: String, val content: String)
data class Conversation(val id: String, val title: String, val updatedAt: String = "")
data class AttachmentPayload(val name: String, val mimeType: String, val type: String, val data: String)

private class SoraApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    private val base get() = BuildConfig.SORACHAT_API_BASE_URL.trimEnd('/')

    private suspend fun request(path: String, token: String, method: String = "GET", body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        require(!base.contains("YOUR-SORACHAT")) { "Configurez SORACHAT_API_BASE_URL dans app/build.gradle.kts." }
        val builder = Request.Builder().url("$base/api/sora$path").header("Authorization", "Bearer $token")
        if (body != null) builder.header("Content-Type", "application/json; charset=utf-8").method(method, body.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        else builder.method(method, null)
        client.newCall(builder.build()).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
            if (!response.isSuccessful) throw Exception(json.optString("error").ifBlank { "Erreur serveur (${response.code})." })
            json
        }
    }

    suspend fun health(): Boolean = withContext(Dispatchers.IO) {
        require(!base.contains("YOUR-SORACHAT")) { "Configurez d'abord l'URL du serveur SoraChat." }
        client.newCall(Request.Builder().url("$base/api/sora/health").build()).execute().use { it.isSuccessful }
    }
    suspend fun conversations(token: String): List<Conversation> {
        val a = request("/conversations", token).optJSONArray("conversations") ?: JSONArray()
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { Conversation(it.optString("id"), it.optString("title", "Nouvelle conversation"), it.optString("updatedAt")) } }
    }
    suspend fun messages(token: String, id: String): List<SoraMessage> {
        val a = request("/conversations/$id/messages", token).optJSONArray("messages") ?: JSONArray()
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { SoraMessage(it.optString("role"), it.optString("content")) } }
    }
    suspend fun send(token: String, id: String?, text: String, history: List<SoraMessage>, attachment: AttachmentPayload?): Pair<String,String> {
        val body = JSONObject().put("message", text).put("language", "fr")
        if (!id.isNullOrBlank()) body.put("conversationId", id)
        val hist = JSONArray(); history.takeLast(20).forEach { hist.put(JSONObject().put("role", it.role).put("content", it.content)) }
        body.put("history", hist)
        if (attachment != null) body.put("attachment", JSONObject().put("name", attachment.name).put("mimeType", attachment.mimeType).put("type", attachment.type).put("data", attachment.data))
        val result = request("/chat", token, "POST", body)
        return result.optString("conversationId") to result.optString("reply", "Je n'ai pas reçu de réponse.")
    }
}

@Composable
private fun SoraApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    val api = remember { SoraApi() }
    var user by remember { mutableStateOf(auth.currentUser) }
    var ready by remember { mutableStateOf(false) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser; ready = true }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, background = Black, surface = Panel, onSurface = White)) {
        if (!ready) Box(Modifier.fillMaxSize().background(Black), Alignment.Center) { CircularProgressIndicator(color = Blue) }
        else if (user == null) AuthScreen(auth) { user = auth.currentUser }
        else MainShell(user!!, auth, api)
    }
}

@Composable
private fun AuthScreen(auth: FirebaseAuth, onDone: () -> Unit) {
    var register by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(Black).padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        SoraMark(94)
        Spacer(Modifier.height(18.dp))
        Text("Sora Chat", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Votre assistant IA intelligent", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(34.dp))
        if (register) Field(name, { name = it }, "Nom affiché")
        Spacer(Modifier.height(10.dp))
        Field(email, { email = it }, "Adresse e-mail", KeyboardType.Email)
        Spacer(Modifier.height(10.dp))
        Field(password, { password = it }, "Mot de passe", password = true)
        if (error.isNotBlank()) { Spacer(Modifier.height(10.dp)); Text(error, color = Color(0xFFFF7777), fontSize = 12.sp) }
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            error = ""
            scope.launch {
                busy = true
                try {
                    if (register) {
                        val created = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                        if (created != null && name.isNotBlank()) created.updateProfile(com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()).await()
                    } else auth.signInWithEmailAndPassword(email.trim(), password).await()
                    onDone()
                } catch (e: Exception) { error = e.message ?: "Authentification impossible." }
                busy = false
            }
        }, enabled = !busy && email.isNotBlank() && password.length >= 6, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = White) else Text(if (register) "Créer mon compte" else "Se connecter", fontWeight = FontWeight.SemiBold)
        }
        TextButton(onClick = { register = !register; error = "" }) { Text(if (register) "J'ai déjà un compte · Se connecter" else "Créer un compte", color = Cyan) }
        Text("Connexion sécurisée avec Firebase", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun Field(value: String, onValue: (String) -> Unit, hint: String, keyboard: KeyboardType = KeyboardType.Text, password: Boolean = false) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).border(1.dp, Color(0xFF242D39), RoundedCornerShape(14.dp)).padding(horizontal = 15.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(value, onValue, modifier = Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 14.sp), cursorBrush = SolidColor(Blue), keyboardOptions = KeyboardOptions(keyboardType = keyboard), visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None, decorationBox = { inner -> if (value.isEmpty()) Text(hint, color = Muted, fontSize = 14.sp); inner() })
    }
}

@Composable
private fun SoraMark(size: Int) {
    // Marque officielle en quatre pétales, recréée en vecteurs Compose pour rester nette.
    Box(Modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.offset(y = (-size*0.22f).dp).size((size*0.34f).dp).background(White, CircleShape))
        Box(Modifier.offset(x = (-size*0.22f).dp).size((size*0.34f).dp).background(White, CircleShape))
        Box(Modifier.offset(x = (size*0.22f).dp).size((size*0.34f).dp).background(White, CircleShape))
        Box(Modifier.offset(y = (size*0.22f).dp).size((size*0.34f).dp).background(White, CircleShape))
    }
}

@Composable
private fun MainShell(user: FirebaseUser, auth: FirebaseAuth, api: SoraApi) {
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
            onBack = { conversationId = null; messages = emptyList(); error = ""; refresh() },
            onAttach = { picker.launch(arrayOf("image/*", "application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) },
            onSend = {
                val text = draft.trim(); if ((text.isNotEmpty() || attachment != null) && !busy) {
                    val file = attachment; val previous = messages
                    messages = previous + SoraMessage("user", if (text.isBlank()) "[${file?.name}]" else text)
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

    if (subPage == "memory") {
        SimplePage("Ma mémoire", onBack = { subPage = "" }) {
            Text("La mémoire personnelle synchronisée n'est pas encore exposée par le serveur SoraChat.", color = Muted, fontSize = 14.sp)
            Text("Les conversations restent enregistrées dans votre compte Firebase. Cette page ne stocke pas de données personnelles supplémentaires.", color = White, fontSize = 13.sp)
        }
        return
    }

    Column(Modifier.fillMaxSize().background(Black)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { drawer = !drawer }) { Icon(Icons.Default.Menu, null, tint = White) }
            SoraMark(26); Spacer(Modifier.width(9.dp)); Text("Sora Chat", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.weight(1f)); Text("✦", color = Cyan, fontSize = 21.sp)
        }
        if (drawer) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp)) {
                Text(user.displayName ?: "Mon compte", color = White, fontWeight = FontWeight.Bold)
                Text(user.email ?: "", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                DrawerItem("Mon assistant", Icons.Default.SmartToy) { drawer = false; tab = "Accueil" }
                DrawerItem("Historique", Icons.Default.History) { drawer = false; tab = "Historique" }
                DrawerItem("Ma mémoire", Icons.Default.Star) { drawer = false; subPage = "memory" }
                DrawerItem("Paramètres", Icons.Default.Settings) { drawer = false; tab = "Paramètres" }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { auth.signOut(); drawer = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Se déconnecter") }
            }
        }
        when (tab) {
            "Accueil" -> HomeScreen(user, conversations, loading, onNew = { conversationId = ""; chatTitle = "Nouvelle conversation"; messages = emptyList() }, onOpen = { c -> scope.launch { try { messages = api.messages(token(), c.id); conversationId = c.id; chatTitle = c.title } catch (e: Exception) { error = e.message ?: "Erreur" } } }, onHistory = { tab = "Historique" }, onError = { error = it })
            "Historique" -> HistoryScreen(conversations, loading, onRefresh = { refresh() }, onOpen = { c -> scope.launch { try { messages = api.messages(token(), c.id); conversationId = c.id; chatTitle = c.title } catch (e: Exception) { error = e.message ?: "Erreur" } } }, onNew = { conversationId = ""; chatTitle = "Nouvelle conversation"; messages = emptyList() })
            else -> SettingsScreen(user, darkMode, { darkMode = it }, onMemory = { subPage = "memory" }, onSignOut = { auth.signOut() })
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp))
        Spacer(Modifier.weight(1f, fill = false))
        BottomBar(tab) { tab = it }
    }
}

@Composable
private fun DrawerItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = Cyan); Spacer(Modifier.width(14.dp)); Text(label, color = White, fontSize = 13.sp) }
}

@Composable
private fun HomeScreen(user: FirebaseUser, items: List<Conversation>, loading: Boolean, onNew: () -> Unit, onOpen: (Conversation) -> Unit, onHistory: () -> Unit, onError: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(22.dp))
        Text("Que souhaitez-vous\nfaire ?", color = White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Color(0xFF263343), RoundedCornerShape(18.dp)).clickable { onNew() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Écrire à Sora...", color = Muted, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Box(Modifier.size(38.dp).background(Blue, CircleShape), Alignment.Center) { Icon(Icons.Default.Send, null, tint = White) }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionTile("Poser une\nquestion", Icons.Default.ChatBubbleOutline, Modifier.weight(1f), onNew)
            ActionTile("Analyser un\nfichier", Icons.Default.AttachFile, Modifier.weight(1f), onNew)
            ActionTile("Comprendre\nune image", Icons.Default.Image, Modifier.weight(1f), onNew)
        }
        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Conversations récentes", color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); TextButton(onClick = onHistory) { Text("Tout voir", color = Cyan) } }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Blue)
        items.take(4).forEach { ConversationRow(it, onClick = { onOpen(it) }) }
        if (items.isEmpty() && !loading) Text("Vos conversations apparaîtront ici.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF253142), RoundedCornerShape(15.dp)).clickable(onClick = onClick).padding(vertical = 17.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(25.dp)); Spacer(Modifier.height(10.dp)); Text(title, color = White, fontSize = 11.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun HistoryScreen(items: List<Conversation>, loading: Boolean, onRefresh: () -> Unit, onOpen: (Conversation) -> Unit, onNew: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Historique", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); IconButton(onClick = onNew) { Icon(Icons.Default.Add, null, tint = Cyan) } }
        Spacer(Modifier.height(12.dp))
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Blue)
        if (items.isEmpty()) Text("Aucune conversation pour le moment.", color = Muted, fontSize = 13.sp)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(items, key = { it.id }) { ConversationRow(it) { onOpen(it) } } }
    }
}

@Composable
private fun ConversationRow(item: Conversation, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(Color(0xFF10243B), RoundedCornerShape(12.dp)), Alignment.Center) { Icon(Icons.Default.ChatBubbleOutline, null, tint = Cyan) }
        Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(item.title.ifBlank { "Nouvelle conversation" }, color = White, fontWeight = FontWeight.Medium, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis); Text("Ouvrir la conversation", color = Muted, fontSize = 10.sp) }
        Icon(Icons.Default.ArrowUpward, null, tint = Muted, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun ChatScreen(title: String, messages: List<SoraMessage>, draft: String, onDraft: (String) -> Unit, attachment: AttachmentPayload?, onClearAttachment: () -> Unit, busy: Boolean, error: String, onBack: () -> Unit, onAttach: () -> Unit, onSend: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Black)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }; Text(title, color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1); Text("⋮", color = White, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 10.dp)) }
        if (messages.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { SoraMark(60); Spacer(Modifier.height(16.dp)); Text("Comment puis-je vous aider ?", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold); Text("Posez une question ou joignez un fichier.", color = Muted, fontSize = 12.sp) } }
        else LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp), reverseLayout = false, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            items(messages) { m ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
                    Column(Modifier.widthIn(max = 310.dp).clip(RoundedCornerShape(17.dp)).background(if (m.role == "user") Color(0xFF102A49) else Panel).padding(13.dp)) {
                        if (m.role == "assistant") Row(verticalAlignment = Alignment.CenterVertically) { SoraMark(18); Spacer(Modifier.width(8.dp)); Text("Sora", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)) }
                        Text(m.content, color = White, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
            if (busy) item { Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(17.dp), color = Cyan, strokeWidth = 2.dp); Spacer(Modifier.width(10.dp)); Text("Sora réfléchit…", color = Muted, fontSize = 12.sp) } }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 15.dp))
        if (attachment != null) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp).clip(RoundedCornerShape(10.dp)).background(Panel2).padding(9.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Description, null, tint = Cyan); Text(attachment.name, color = White, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1); IconButton(onClick = onClearAttachment) { Icon(Icons.Default.DeleteOutline, null, tint = Muted) } }
        Row(Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(22.dp)).background(Panel2).padding(horizontal = 7.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onAttach) { Icon(Icons.Default.Add, null, tint = Muted) }
            BasicTextField(draft, onDraft, Modifier.weight(1f).padding(vertical = 11.dp), textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp), cursorBrush = SolidColor(Blue), maxLines = 5, decorationBox = { inner -> if (draft.isEmpty()) Text("Message à Sora…", color = Muted, fontSize = 13.sp); inner() })
            IconButton(onClick = onSend, enabled = !busy && (draft.isNotBlank() || attachment != null)) { Icon(Icons.Default.Send, null, tint = if (!busy && (draft.isNotBlank() || attachment != null)) Blue else Muted) }
        }
    }
}

@Composable
private fun SettingsScreen(user: FirebaseUser, dark: Boolean, onDark: (Boolean) -> Unit, onMemory: () -> Unit, onSignOut: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp)); Text("Paramètres", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(22.dp))
        Text("Compte", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(45.dp).background(Panel2, CircleShape), Alignment.Center) { Text((user.displayName ?: user.email ?: "S").take(1).uppercase(), color = White, fontSize = 18.sp) }; Spacer(Modifier.width(13.dp)); Column { Text(user.displayName ?: "Mon compte", color = White, fontWeight = FontWeight.SemiBold); Text(user.email ?: "", color = Muted, fontSize = 11.sp) } }
        Spacer(Modifier.height(12.dp)); Text("Apparence", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow("Thème sombre", "Toujours actif pour cette version") { Switch(checked = dark, onCheckedChange = onDark) }
        Spacer(Modifier.height(14.dp)); Text("Données", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow("Ma mémoire", "Fonctionnalité non disponible sur le serveur actuel", onMemory)
        Spacer(Modifier.height(20.dp)); Text("À propos", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow("Version", "1.0.0") {}
        Spacer(Modifier.height(22.dp)); OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Se déconnecter") }
    }
}

@Composable
private fun SettingRow(title: String, detail: String, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp).clip(RoundedCornerShape(13.dp)).background(Panel).padding(13.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium); Text(detail, color = Muted, fontSize = 10.sp) }; trailing() }
}

@Composable
private fun SimplePage(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Black).padding(20.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }; Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }; Spacer(Modifier.height(20.dp)); content() }
}

@Composable
private fun BottomBar(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF070A0E)).padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf("Accueil" to Icons.Default.Home, "Historique" to Icons.Default.History, "Paramètres" to Icons.Default.Settings).forEach { (label, icon) ->
            Column(Modifier.weight(1f).clickable { onSelect(label) }, horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = if (selected == label) Cyan else Muted); Text(label, color = if (selected == label) Cyan else Muted, fontSize = 10.sp) }
        }
    }
}

private suspend fun readAttachment(context: Context, uri: Uri): AttachmentPayload = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    var name = "fichier"
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) name = c.getString(0) ?: name }
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val raw = resolver.openInputStream(uri)?.use { it.readBytes() } ?: throw Exception("Impossible de lire le fichier sélectionné.")
    if (mime.startsWith("image/")) {
        val bitmap = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: throw Exception("Impossible de lire l'image.")
        var scaled = bitmap
        val maxSide = 1600
        if (bitmap.width > maxSide || bitmap.height > maxSide) {
            val ratio = minOf(maxSide.toFloat()/bitmap.width, maxSide.toFloat()/bitmap.height)
            scaled = Bitmap.createScaledBitmap(bitmap, (bitmap.width*ratio).toInt(), (bitmap.height*ratio).toInt(), true)
        }
        val out = ByteArrayOutputStream(); var quality = 88
        do { out.reset(); scaled.compress(Bitmap.CompressFormat.JPEG, quality, out); quality -= 8 } while (out.size() > 2_500_000 && quality >= 48)
        if (out.size() > 3*1024*1024) throw Exception("Image trop volumineuse. Choisissez une image plus légère.")
        val data = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        AttachmentPayload(name.substringBeforeLast('.') + ".jpg", "image/jpeg", "image", data)
    } else {
        val supported = setOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        if (mime !in supported) throw Exception("Format non pris en charge. Utilisez JPEG, PDF, TXT ou DOCX.")
        if (raw.size > 3*1024*1024) throw Exception("Le fichier dépasse la limite de 3 Mio.")
        if (mime == "application/pdf" && !raw.take(5).toByteArray().decodeToString().startsWith("%PDF-")) throw Exception("Fichier PDF invalide.")
        AttachmentPayload(name, mime, "document", Base64.encodeToString(raw, Base64.NO_WRAP))
    }
}
