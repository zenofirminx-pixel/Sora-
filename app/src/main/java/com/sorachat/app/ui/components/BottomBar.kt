package com.sorachat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted

@Composable
fun BottomBar(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF070A0E)).padding(top = 9.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf("Accueil" to Icons.Default.Home, "Historique" to Icons.Default.History, "Paramètres" to Icons.Default.Settings).forEach { (label, icon) ->
            Column(Modifier.weight(1f).clickable { onSelect(label) }, horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = if (selected == label) Cyan else Muted); Text(label, color = if (selected == label) Cyan else Muted, fontSize = 10.sp) }
        }
    }
}
