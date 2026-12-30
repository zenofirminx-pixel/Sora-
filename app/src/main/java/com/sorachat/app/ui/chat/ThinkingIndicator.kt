package com.sorachat.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted

@Composable
fun ThinkingIndicator() {
    Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(17.dp), color = Cyan, strokeWidth = 2.dp); Spacer(Modifier.width(10.dp)); Text("Sora réfléchit…", color = Muted, fontSize = 12.sp) }
}
