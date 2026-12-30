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
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R
import com.sorachat.app.model.GenerationStep

@Composable
fun MessageList(messages: List<SoraMessage>, busy: Boolean, step: GenerationStep, streaming: String, modifier: Modifier = Modifier) {
    val messageListState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length, busy, step, streaming.length) {
        if (messages.isNotEmpty()) {
            // Le dernier élément est un repère vide placé tout en bas.
            messageListState.scrollToItem(messages.size + if (busy) 1 else 0)
        }
    }

    if (messages.isEmpty()) Box(modifier, Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { SoraMark(60); Spacer(Modifier.height(16.dp)); Text(stringResource(R.string.how_can_i_help), color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.SemiBold); Text(stringResource(R.string.ask_or_attach), color = Muted, fontSize = 12.sp) } }
    else LazyColumn(state = messageListState, modifier = modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        itemsIndexed(
            items = messages,
            key = { index, message -> "$index-${message.role}" }
        ) { _, m -> MessageBubble(m) }
        if (busy) item {
            if (streaming.isEmpty()) GenerationSteps(step, messages.lastOrNull()?.attachment != null)
            else StreamingBubble(streaming)
        }
        item { Spacer(Modifier.height(1.dp)) }
    }
}
