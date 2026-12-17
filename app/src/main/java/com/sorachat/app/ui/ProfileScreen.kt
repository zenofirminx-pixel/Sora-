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
fun ProfileScreen(user: FirebaseUser, api: SoraApi, onBack: () -> Unit, onError: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var displayName by remember { mutableStateOf(user.displayName.orEmpty()) }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf(user.photoUrl?.toString().orEmpty()) }
    var busy by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            try {
                val payload = readAttachment(context, uri)
                if (payload.type != "image") throw Exception("Sélectionnez une image.")
                photoUrl = "data:${payload.mimeType};base64,${payload.data}"
            } catch (e: Exception) { onError(e.message ?: "Image invalide.") }
        }
    }
    LaunchedEffect(user.uid) {
        try {
            val token = user.getIdToken(false).await().token ?: error("Session Firebase invalide.")
            val p = api.getProfile(token)
            displayName = p.displayName.ifBlank { displayName }; username = p.username; bio = p.bio
            photoUrl = p.photoUrl.ifBlank { photoUrl }
        } catch (e: Exception) { onError(e.message ?: "Impossible de charger le profil depuis le serveur.") }
        loaded = true
    }
    Column(Modifier.fillMaxSize().background(Black).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("Mon profil", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (photoUrl.isNotBlank()) {
                    coil.compose.AsyncImage(model = photoUrl, contentDescription = "Photo de profil",
                        modifier = Modifier.size(88.dp).clip(CircleShape))
                } else SoraMark(78)
                TextButton(onClick = { photoPicker.launch("image/*") }) { Text("Choisir une photo", color = Cyan) }
            }
        }
        Field(displayName, { displayName = it }, "Nom d'affichage")
        Spacer(Modifier.height(12.dp))
        Field(username, { username = it }, "Nom d'utilisateur")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Biographie") },
            modifier = Modifier.fillMaxWidth(), minLines = 3, colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan,
                unfocusedBorderColor = Muted, focusedLabelColor = Cyan, unfocusedLabelColor = Muted))
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            scope.launch {
                busy = true
                try {
                    val token = user.getIdToken(true).await().token ?: error("Session Firebase invalide.")
                    api.updateProfile(token, UserProfile(displayName.trim(), username.trim(), bio.trim(), photoUrl))
                    user.updateProfile(com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()).await()
                    onError("Profil enregistré.")
                } catch (e: Exception) { onError(e.message ?: "Enregistrement du profil impossible.") }
                busy = false
            }
        }, enabled = loaded && !busy && displayName.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = White) else Text("Enregistrer le profil")
        }
    }
}
