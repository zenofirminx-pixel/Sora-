package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.model.AttachmentPayload
import com.sorachat.app.model.SoraMessage
import com.sorachat.app.ui.theme.Background
import com.sorachat.app.model.GenerationStep

@Composable
fun ChatScreen(title: String, messages: List<SoraMessage>, draft: String, onDraft: (String) -> Unit, attachment: AttachmentPayload?, onClearAttachment: () -> Unit, busy: Boolean, step: GenerationStep, streaming: String, error: String, ephemeralEnabled: Boolean, onBack: () -> Unit, onAttach: () -> Unit, onBranch: () -> Unit, onShare: () -> Unit, onEphemeral: (Boolean) -> Unit, onSearch: (String) -> Unit, onDelete: () -> Unit, onSend: () -> Unit) {
    var searchDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Background)) {
        ChatTopBar(title, ephemeralEnabled, onBack, onBranch, onShare, onEphemeral,
            onSearch = { searchDialog = true }, onDelete = { deleteDialog = true })
        if (searchDialog) SearchDialog(onDismiss = { searchDialog = false }, onSearch = onSearch)
        if (deleteDialog) DeleteDialog(onDismiss = { deleteDialog = false }, onDelete = onDelete)
        MessageList(messages, busy, step, streaming, Modifier.weight(1f).fillMaxWidth())
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 15.dp))
        ChatInputBar(draft, onDraft, !busy && (draft.isNotBlank() || attachment != null), attachment, onClearAttachment, onAttach, onSend)
    }
}
