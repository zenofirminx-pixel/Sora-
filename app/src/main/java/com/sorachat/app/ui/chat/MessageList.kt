package com.sorachat.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.model.SoraMessage
import com.sorachat.app.ui.components.SoraMark
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.White

@Composable
fun MessageList(messages: List<SoraMessage>, busy: Boolean, modifier: Modifier = Modifier) {
    val messageListState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length, busy) {
        val lastIndex = messages.size + if (busy) 1 else 0
        if (lastIndex > 0) {
            messageListState.animateScrollToItem(lastIndex - 1)
        }
    }

    if (messages.isEmpty()) Box(modifier, Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { SoraMark(60); Spacer(Modifier.height(16.dp)); Text("Comment puis-je vous aider ?", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold); Text("Posez une question ou joignez un fichier.", color = Muted, fontSize = 12.sp) } }
    else LazyColumn(state = messageListState, modifier = modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        itemsIndexed(
            items = messages,
            key = { index, message -> "$index-${message.role}" }
        ) { _, m -> MessageBubble(m) }
        if (busy) item { ThinkingIndicator() }
    }
}
