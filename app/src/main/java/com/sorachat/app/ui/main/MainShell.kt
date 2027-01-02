package com.sorachat.app.ui.main

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import com.sorachat.app.terminal.LocalOpenTerminal
import com.sorachat.app.terminal.LocalSendToSora
import com.sorachat.app.terminal.TerminalScreen
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.sorachat.app.data.SoraApi
import com.sorachat.app.ui.chat.ChatScreen
import com.sorachat.app.ui.components.BottomBar
import com.sorachat.app.ui.components.SoraMark
import com.sorachat.app.ui.history.HistoryScreen
import com.sorachat.app.ui.home.HomeScreen
import com.sorachat.app.ui.settings.MemoryScreen
import com.sorachat.app.ui.settings.SettingsScreen
import com.sorachat.app.ui.theme.Background
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.TextPrimary
import kotlinx.coroutines.launch
import com.sorachat.app.ui.theme.isDarkTheme
import com.sorachat.app.ui.theme.setDarkTheme

@Composable
fun MainShell(user: FirebaseUser, auth: FirebaseAuth, api: SoraApi) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val state = remember(user.uid) { SoraState(user, api, scope, context.applicationContext) }
    LaunchedEffect(user.uid) { state.refresh() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) state.attach(context, uri)
    }

    BackHandler(enabled = state.subPage.isNotEmpty() || state.conversationId != null || state.drawer || state.tab != "home") {
        when {
            state.subPage.isNotEmpty() -> state.subPage = ""
            state.conversationId != null -> state.back()
            state.drawer -> state.drawer = false
            else -> state.tab = "home"
        }
    }

    if (state.subPage == "terminal") {
        TerminalScreen(onBack = { state.subPage = "" })
        return
    }

    if (state.conversationId != null) {
        CompositionLocalProvider(
            LocalOpenTerminal provides { state.subPage = "terminal" },
            LocalSendToSora provides { text: String -> state.send(text) }
        ) {
        ChatScreen(state.chatTitle, state.messages, state.draft, { state.draft = it }, state.attachment, { state.attachment = null }, state.busy, state.step, state.streaming, state.error,
            ephemeralEnabled = state.ephemeralEnabled,
            onBack = { state.back() },
            onAttach = { picker.launch(arrayOf("image/*", "application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) },
            onBranch = { state.branch() },
            onShare = { state.share(context) },
            onEphemeral = { state.setEphemeral(it) },
            onSearch = { state.search(it) },
            onDelete = { state.delete() },
            onSend = { state.send() })
        }
        return
    }

    if (state.subPage == "memory") {
        MemoryScreen(onBack = { state.subPage = "" })
        return
    }

    Column(Modifier.fillMaxSize().background(Background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { state.drawer = !state.drawer }) { Icon(Icons.Default.Menu, null, tint = TextPrimary) }
            SoraMark(26); Spacer(Modifier.width(9.dp)); Text("Sora", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.weight(1f)); Text("✦", color = Cyan, fontSize = 21.sp)
        }
        if (state.drawer) {
            AccountDrawer(
                user,
                onTab = { state.drawer = false; state.tab = it },
                onMemory = { state.drawer = false; state.subPage = "memory" },
                onSignOut = { auth.signOut(); state.drawer = false }
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (state.tab) {
                "home" -> HomeScreen(user, state.conversations, state.loading, onNew = { state.newChat() }, onOpen = { state.open(it) }, onHistory = { state.tab = "history" }, onError = { state.error = it })
                "history" -> HistoryScreen(state.conversations, state.loading, onRefresh = { state.refresh() }, onOpen = { state.open(it) }, onNew = { state.newChat() })
                else -> SettingsScreen(user, isDarkTheme, { setDarkTheme(context, it) }, onMemory = { state.subPage = "memory" }, onSignOut = { auth.signOut() })
            }
            if (state.error.isNotBlank()) Text(state.error, color = Color(0xFFFF7777), fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 18.dp, vertical = 5.dp))
        }
        BottomBar(state.tab) { state.drawer = false; state.tab = it }
    }
}
