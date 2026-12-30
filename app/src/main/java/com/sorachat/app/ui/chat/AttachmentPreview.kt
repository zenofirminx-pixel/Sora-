package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.model.AttachmentPayload
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel2
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R

@Composable
fun AttachmentPreview(attachment: AttachmentPayload, onClearAttachment: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(10.dp)).background(Panel2).padding(9.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Description, null, tint = Cyan); Text(attachment.name, color = TextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1); IconButton(onClick = onClearAttachment) { Icon(Icons.Default.DeleteOutline, stringResource(R.string.remove_file), tint = Muted) } }
}
