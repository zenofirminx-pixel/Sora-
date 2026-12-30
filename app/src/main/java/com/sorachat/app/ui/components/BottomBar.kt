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
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R
import com.sorachat.app.ui.theme.BarColor

@Composable
fun BottomBar(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(BarColor).padding(top = 9.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf(Triple("home", R.string.home, Icons.Default.Home), Triple("history", R.string.history, Icons.Default.History), Triple("settings", R.string.settings, Icons.Default.Settings)).forEach { (id, labelRes, icon) ->
            Column(Modifier.weight(1f).clickable { onSelect(id) }, horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = if (selected == id) Cyan else Muted); Text(stringResource(labelRes), color = if (selected == id) Cyan else Muted, fontSize = 10.sp) }
        }
    }
}
