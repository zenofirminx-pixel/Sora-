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
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R

@Composable
fun AccountDrawer(user: FirebaseUser, onTab: (String) -> Unit, onMemory: () -> Unit, onSignOut: () -> Unit) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp)) {
            Text(user.displayName ?: stringResource(R.string.my_account), color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(user.email ?: "", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            DrawerItem(stringResource(R.string.my_assistant), Icons.Default.SmartToy) { onTab("home") }
            DrawerItem(stringResource(R.string.history), Icons.Default.History) { onTab("history") }
            DrawerItem(stringResource(R.string.my_memory), Icons.Default.Star) { onMemory() }
            DrawerItem(stringResource(R.string.settings), Icons.Default.Settings) { onTab("settings") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { onSignOut() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.sign_out)) }
        }
}

@Composable
fun DrawerItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = Cyan); Spacer(Modifier.width(14.dp)); Text(label, color = TextPrimary, fontSize = 13.sp) }
}
