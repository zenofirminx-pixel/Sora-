package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.model.SoraMessage
import com.sorachat.app.ui.chat.content.AssistantMessageContent
import com.sorachat.app.ui.chat.content.UserMessageContent
import com.sorachat.app.ui.components.SoraMark
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Panel
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R
import com.sorachat.app.terminal.CommandBlocks
import com.sorachat.app.ui.theme.UserBubble

@Composable
fun MessageBubble(m: SoraMessage) {
    val clipboard = LocalClipboardManager.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
        val isImage = m.role == "user" && m.attachment?.type == "image"
        Column(Modifier.widthIn(max = 310.dp).clip(RoundedCornerShape(17.dp)).background(if (isImage) Color.Transparent else if (m.role == "user") UserBubble else Panel).padding(if (isImage) 0.dp else 13.dp)) {
            if (m.role == "assistant") Row(verticalAlignment = Alignment.CenterVertically) { SoraMark(18); Spacer(Modifier.width(8.dp)); Text("Sora", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)) }
            if (m.role == "assistant") {
                AssistantMessageContent(content = m.content)
                CommandBlocks(m.content)
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(m.content))
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, null, tint = Cyan)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.copy_reply), color = Cyan, fontSize = 11.sp)
                }
            } else {
                UserMessageContent(m)
            }
        }
    }
}
