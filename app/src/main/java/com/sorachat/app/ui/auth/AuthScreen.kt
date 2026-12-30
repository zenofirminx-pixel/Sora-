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
import com.sorachat.app.ui.theme.Background
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.TextPrimary
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R

@Composable
fun AuthScreen(auth: FirebaseAuth, onDone: () -> Unit) {
    var register by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val authFailed = stringResource(R.string.auth_failed)
    Column(Modifier.fillMaxSize().background(Background).padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        SoraMark(94)
        Spacer(Modifier.height(18.dp))
        Text("Sora", color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.tagline), color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(34.dp))
        if (register) Field(name, { name = it }, stringResource(R.string.display_name))
        Spacer(Modifier.height(10.dp))
        Field(email, { email = it }, stringResource(R.string.email), KeyboardType.Email)
        Spacer(Modifier.height(10.dp))
        Field(password, { password = it }, stringResource(R.string.password), password = true)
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
                } catch (e: Exception) { error = e.message ?: authFailed }
                busy = false
            }
        }, enabled = !busy && email.isNotBlank() && password.length >= 6, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White) else Text(if (register) stringResource(R.string.create_my_account) else stringResource(R.string.sign_in), fontWeight = FontWeight.SemiBold)
        }
        TextButton(onClick = { register = !register; error = "" }) { Text(if (register) stringResource(R.string.have_account) else stringResource(R.string.create_account), color = Cyan) }
        Text(stringResource(R.string.sign_in_hint), color = Muted, fontSize = 11.sp)
        Text(stringResource(R.string.service_of), color = Muted, fontSize = 10.sp)
    }
}
