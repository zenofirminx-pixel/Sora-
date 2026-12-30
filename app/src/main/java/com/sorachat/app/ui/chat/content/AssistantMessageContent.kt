package com.sorachat.app.ui.chat.content

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sorachat.app.ui.markdown.MarkdownMessage

private data class MessagePart(
    val content: String,
    val isMath: Boolean
)

private val displayMathPattern = Regex(
    """(?s)(\$\$.*?\$\$|\\\[.*?\\\])"""
)

private fun splitMathContent(content: String): List<MessagePart> {
    val parts = mutableListOf<MessagePart>()
    var position = 0

    displayMathPattern.findAll(content).forEach { match ->
        if (match.range.first > position) {
            parts.add(
                MessagePart(
                    content.substring(position, match.range.first),
                    false
                )
            )
        }

        parts.add(MessagePart(match.value, true))
        position = match.range.last + 1
    }

    if (position < content.length) {
        parts.add(MessagePart(content.substring(position), false))
    }

    if (parts.isEmpty()) {
        parts.add(MessagePart(content, false))
    }

    return parts
}

@Composable
fun AssistantMessageContent(
    content: String,
    modifier: Modifier = Modifier
) {
    val parts = splitMathContent(content)

    Column(modifier = modifier.fillMaxWidth()) {
        parts.forEach { part ->
            if (part.isMath) {
                MathWebView(content = part.content)
            } else if (part.content.isNotBlank()) {
                MarkdownMessage(content = part.content)
            }
        }
    }
}
