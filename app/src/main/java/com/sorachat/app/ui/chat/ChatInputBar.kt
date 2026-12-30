package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel2
import com.sorachat.app.ui.theme.White

@Composable
fun ChatInputBar(draft: String, onDraft: (String) -> Unit, canSend: Boolean, onAttach: () -> Unit, onSend: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(22.dp)).background(Panel2).padding(horizontal = 7.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onAttach) { Icon(Icons.Default.Add, null, tint = Muted) }
        BasicTextField(draft, onDraft, Modifier.weight(1f).padding(vertical = 11.dp), textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp), cursorBrush = SolidColor(Blue), maxLines = 5, decorationBox = { inner -> if (draft.isEmpty()) Text("Message à Sora…", color = Muted, fontSize = 13.sp); inner() })
        IconButton(onClick = onSend, enabled = canSend) { Icon(Icons.Default.Send, null, tint = if (canSend) Blue else Muted) }
    }
}
