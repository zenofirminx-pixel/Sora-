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
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R

@Composable
fun SettingsScreen(user: FirebaseUser, dark: Boolean, onDark: (Boolean) -> Unit, onMemory: () -> Unit, onSignOut: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp)); Text(stringResource(R.string.settings), color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(22.dp))
        Text(stringResource(R.string.account), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(45.dp).background(Panel2, CircleShape), Alignment.Center) { Text((user.displayName ?: user.email ?: "S").take(1).uppercase(), color = TextPrimary, fontSize = 18.sp) }; Spacer(Modifier.width(13.dp)); Column { Text(user.displayName ?: stringResource(R.string.my_account), color = TextPrimary, fontWeight = FontWeight.SemiBold); Text(user.email ?: "", color = Muted, fontSize = 11.sp) } }
        Spacer(Modifier.height(12.dp)); Text(stringResource(R.string.appearance), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow(stringResource(R.string.dark_theme), stringResource(R.string.dark_theme_detail)) { Switch(checked = dark, onCheckedChange = onDark) }
        Spacer(Modifier.height(14.dp)); Text(stringResource(R.string.data), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow(
            stringResource(R.string.my_memory),
            stringResource(R.string.memory_unavailable),
            onClick = onMemory
        )
        Spacer(Modifier.height(20.dp)); Text(stringResource(R.string.about), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        SettingRow(stringResource(R.string.version), com.sorachat.app.BuildConfig.VERSION_NAME) {}
        Spacer(Modifier.height(22.dp)); OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.sign_out)) }
    }
}
