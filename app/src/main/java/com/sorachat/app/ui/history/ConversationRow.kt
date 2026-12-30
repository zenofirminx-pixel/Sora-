package com.sorachat.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.model.Conversation
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R
import com.sorachat.app.ui.theme.IconBox

@Composable
fun ConversationRow(item: Conversation, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(IconBox, RoundedCornerShape(12.dp)), Alignment.Center) { Icon(Icons.Default.ChatBubbleOutline, null, tint = Cyan) }
        Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(item.title.ifBlank { stringResource(R.string.new_chat) }, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(stringResource(R.string.open_chat), color = Muted, fontSize = 10.sp) }
        Icon(Icons.Default.ArrowUpward, null, tint = Muted, modifier = Modifier.size(16.dp))
    }
}
