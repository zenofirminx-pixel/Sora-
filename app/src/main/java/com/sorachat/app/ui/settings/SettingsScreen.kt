package com.sorachat.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel2
import com.sorachat.app.ui.theme.White

@Composable
fun SettingsScreen(user: FirebaseUser, dark: Boolean, onDark: (Boolean) -> Unit, onMemory: () -> Unit, onSignOut: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp)); Text("Paramètres", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(22.dp))
        Text("Compte", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(45.dp).background(Panel2, CircleShape), Alignment.Center) { Text((user.displayName ?: user.email ?: "S").take(1).uppercase(), color = White, fontSize = 18.sp) }; Spacer(Modifier.width(13.dp)); Column { Text(user.displayName ?: "Mon compte", color = White, fontWeight = FontWeight.SemiBold); Text(user.email ?: "", color = Muted, fontSize = 11.sp) } }
        Spacer(Modifier.height(12.dp)); Text("Apparence", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow("Thème sombre", "Toujours actif pour cette version") { Switch(checked = dark, onCheckedChange = onDark) }
        Spacer(Modifier.height(14.dp)); Text("Données", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow(
            "Ma mémoire",
            "Fonctionnalité non disponible sur le serveur actuel",
            onClick = onMemory
        )
        Spacer(Modifier.height(20.dp)); Text("À propos", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow("Version", "1.0.0") {}
        Spacer(Modifier.height(22.dp)); OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Se déconnecter") }
    }
}
