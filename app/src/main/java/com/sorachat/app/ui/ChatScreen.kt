package com.sorachat.app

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
fun ChatScreen(title: String, messages: List<SoraMessage>, draft: String, onDraft: (String) -> Unit, attachment: AttachmentPayload?, onClearAttachment: () -> Unit, busy: Boolean, error: String, ephemeralEnabled: Boolean, onBack: () -> Unit, onAttach: () -> Unit, onBranch: () -> Unit, onShare: () -> Unit, onEphemeral: (Boolean) -> Unit, onSearch: (String) -> Unit, onDelete: () -> Unit, onSend: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    var searchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var deleteDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Black)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text(title, color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            Box {
                IconButton(onClick = { menuExpanded = true }) { Icon(Icons.Default.MoreVert, "Options de conversation", tint = White) }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, modifier = Modifier.background(Panel)) {
                    DropdownMenuItem(text = { Text("Créer une branche du chat", color = White) }, onClick = { menuExpanded = false; onBranch() })
                    DropdownMenuItem(text = { Text("Partager", color = White) }, leadingIcon = { Icon(Icons.Default.Share, null, tint = Cyan) }, onClick = { menuExpanded = false; onShare() })
                    DropdownMenuItem(text = { Text(if (ephemeralEnabled) "Désactiver les messages éphémères" else "Activer les messages éphémères", color = White) }, onClick = { onEphemeral(!ephemeralEnabled); menuExpanded = false })
                    DropdownMenuItem(text = { Text("Rechercher dans le chat", color = White) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = Cyan) }, onClick = { menuExpanded = false; searchDialog = true })
                    DropdownMenuItem(text = { Text("Supprimer le chat", color = Color(0xFFFF7777)) }, leadingIcon = { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFFF7777)) }, onClick = { menuExpanded = false; deleteDialog = true })
                }
            }
        }
        if (searchDialog) AlertDialog(onDismissRequest = { searchDialog = false }, containerColor = Panel,
            title = { Text("Rechercher dans le chat", color = White) },
            text = { OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, singleLine = true, label = { Text("Rechercher", color = Muted) }) },
            confirmButton = { TextButton(onClick = { if (searchQuery.isNotBlank()) { onSearch(searchQuery.trim()); searchDialog = false } }) { Text("Rechercher", color = Cyan) } },
            dismissButton = { TextButton(onClick = { searchDialog = false }) { Text("Annuler", color = Muted) } })
        if (deleteDialog) AlertDialog(onDismissRequest = { deleteDialog = false }, containerColor = Panel,
            title = { Text("Supprimer cette conversation ?", color = White) },
            text = { Text("Cette action sera exécutée sur votre compte OpenAll.", color = Muted) },
            confirmButton = { TextButton(onClick = { deleteDialog = false; onDelete() }) { Text("Supprimer", color = Color(0xFFFF7777)) } },
            dismissButton = { TextButton(onClick = { deleteDialog = false }) { Text("Annuler", color = Muted) } })
        if (messages.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { SoraMark(60); Spacer(Modifier.height(16.dp)); Text("Comment puis-je vous aider ?", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold); Text("Posez une question ou joignez un fichier.", color = Muted, fontSize = 12.sp) } }
        else LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp), reverseLayout = false, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            items(messages) { m ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
                    Column(Modifier.widthIn(max = 310.dp).clip(RoundedCornerShape(17.dp)).background(if (m.role == "user") Color(0xFF102A49) else Panel).padding(13.dp)) {
                        if (m.role == "assistant") Row(verticalAlignment = Alignment.CenterVertically) { SoraMark(18); Spacer(Modifier.width(8.dp)); Text("Sora", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)) }
                        MarkdownMessage(m.content)
                        m.attachment?.let { file ->
                            if (file.type == "image") coil.compose.AsyncImage(
                                model = "data:${file.mimeType};base64,${file.data}",
                                contentDescription = file.name,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(10.dp))
                            ) else Text("📎 ${file.name}", color = Cyan, fontSize = 11.sp)
                        }
                    }
                }
            }
            if (busy) item { ThinkingIndicator() }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 15.dp))
        if (attachment != null) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp).clip(RoundedCornerShape(10.dp)).background(Panel2).padding(9.dp), verticalAlignment = Alignment.CenterVertically) { if (attachment.type == "image") coil.compose.AsyncImage(
            model = "data:${attachment.mimeType};base64,${attachment.data}", contentDescription = attachment.name,
            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(7.dp)))
        else Icon(Icons.Default.Description, null, tint = Cyan)
        Text(attachment.name, color = White, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1); IconButton(onClick = onClearAttachment) { Icon(Icons.Default.DeleteOutline, null, tint = Muted) } }
        Row(Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(22.dp)).background(Panel2).padding(horizontal = 7.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onAttach) { Icon(Icons.Default.Add, null, tint = Muted) }
            BasicTextField(draft, onDraft, Modifier.weight(1f).padding(vertical = 11.dp), textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp), cursorBrush = SolidColor(Blue), maxLines = 5, decorationBox = { inner -> if (draft.isEmpty()) Text("Message à Sora…", color = Muted, fontSize = 13.sp); inner() })
            IconButton(onClick = onSend, enabled = !busy && (draft.isNotBlank() || attachment != null)) { Icon(Icons.Default.Send, null, tint = if (!busy && (draft.isNotBlank() || attachment != null)) Blue else Muted) }
        }
    }
}
