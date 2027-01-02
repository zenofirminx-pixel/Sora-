package com.sorachat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth
import com.sorachat.app.data.SoraApi
import com.sorachat.app.ui.auth.AuthScreen
import com.sorachat.app.ui.main.MainShell
import com.sorachat.app.ui.theme.Background
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.sorachat.app.ui.theme.isDarkTheme

@Composable
fun SoraApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    val context = LocalContext.current
    val api = remember { SoraApi(context.applicationContext) }
    SystemBars()
    var user by remember { mutableStateOf(auth.currentUser) }
    var ready by remember { mutableStateOf(false) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser; ready = true }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    val colors = if (isDarkTheme) darkColorScheme(primary = Blue, onPrimary = Color.White, background = Background, onBackground = TextPrimary, surface = Panel, onSurface = TextPrimary)
    else lightColorScheme(primary = Blue, onPrimary = Color.White, background = Background, onBackground = TextPrimary, surface = Panel, onSurface = TextPrimary)
    MaterialTheme(colorScheme = colors) {
      // Android 15+ dessine sous les barres et le clavier : on réserve la place.
      Box(Modifier.fillMaxSize().background(Background).safeDrawingPadding()) {
        if (!ready) Box(Modifier.fillMaxSize().background(Background), Alignment.Center) { CircularProgressIndicator(color = Blue) }
        else if (user == null) AuthScreen(auth) { user = auth.currentUser }
        else MainShell(user!!, auth, api)
      }
    }
}
