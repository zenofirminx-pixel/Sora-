package com.sorachat.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.sorachat.app.ui.components.Field
import com.sorachat.app.ui.components.SoraMark
import com.sorachat.app.ui.theme.Black
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.White
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AuthScreen(auth: FirebaseAuth, onDone: () -> Unit) {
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
        Text("Sora", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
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
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = White) else Text(if (register) "Créer mon compte OpenAll" else "Se connecter avec OpenAll", fontWeight = FontWeight.SemiBold)
        }
        TextButton(onClick = { register = !register; error = "" }) { Text(if (register) "J'ai déjà un compte OpenAll · Se connecter" else "Créer un compte OpenAll", color = Cyan) }
        Text("Connectez-vous avec votre compte OpenAll", color = Muted, fontSize = 11.sp)
        Text("Sora est un service OpenAll", color = Muted, fontSize = 10.sp)
    }
}
