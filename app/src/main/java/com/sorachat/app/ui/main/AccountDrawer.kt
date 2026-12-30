package com.sorachat.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.White

@Composable
fun AccountDrawer(user: FirebaseUser, onTab: (String) -> Unit, onMemory: () -> Unit, onSignOut: () -> Unit) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp)) {
            Text(user.displayName ?: "Mon compte", color = White, fontWeight = FontWeight.Bold)
            Text(user.email ?: "", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            DrawerItem("Mon assistant", Icons.Default.SmartToy) { onTab("Accueil") }
            DrawerItem("Historique", Icons.Default.History) { onTab("Historique") }
            DrawerItem("Ma mémoire", Icons.Default.Star) { onMemory() }
            DrawerItem("Paramètres", Icons.Default.Settings) { onTab("Paramètres") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { onSignOut() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Se déconnecter") }
        }
}

@Composable
fun DrawerItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = Cyan); Spacer(Modifier.width(14.dp)); Text(label, color = White, fontSize = 13.sp) }
}
