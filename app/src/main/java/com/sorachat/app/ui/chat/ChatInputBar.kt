package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.R
import com.sorachat.app.model.AttachmentPayload
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Border
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.Panel2
import com.sorachat.app.ui.theme.TextPrimary

@Composable
fun ChatInputBar(
    draft: String,
    onDraft: (String) -> Unit,
    canSend: Boolean,
    attachment: AttachmentPayload?,
    onClearAttachment: () -> Unit,
    onAttach: () -> Unit,
    onSend: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .clip(shape)
            .background(Panel)
            .border(1.dp, Border, shape)
            .padding(12.dp)
    ) {
        if (attachment != null) AttachmentPreview(attachment, onClearAttachment)
        BasicTextField(
            value = draft,
            onValueChange = onDraft,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
            textStyle = TextStyle(color = TextPrimary, fontSize = 15.sp),
            cursorBrush = SolidColor(Blue),
            maxLines = 6,
            decorationBox = { inner ->
                Box {
                    if (draft.isEmpty()) Text(stringResource(R.string.reply_hint), color = Muted, fontSize = 15.sp)
                    inner()
                }
            }
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).border(1.dp, Border, CircleShape).clickable(onClick = onAttach),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, stringResource(R.string.attach), tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(if (canSend) Blue else Panel2).clickable(enabled = canSend, onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowUpward, stringResource(R.string.send), tint = if (canSend) Color.White else Muted, modifier = Modifier.size(20.dp))
            }
        }
    }
}
