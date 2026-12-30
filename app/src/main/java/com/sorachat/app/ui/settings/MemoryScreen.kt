package com.sorachat.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.components.SimplePage
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.White

@Composable
fun MemoryScreen(onBack: () -> Unit) {
    SimplePage("Ma mémoire", onBack = onBack) {
            Text("La mémoire personnelle synchronisée n'est pas encore exposée par le serveur OpenAll.", color = Muted, fontSize = 14.sp)
            Text("Les conversations restent enregistrées dans votre compte Firebase. Cette page ne stocke pas de données personnelles supplémentaires.", color = White, fontSize = 13.sp)
    }
}
