package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary

// Texte brut pendant la réception ; la mise en forme s'applique à la fin.
@Composable
fun StreamingBubble(text: String) {
    Box(Modifier.widthIn(max = 310.dp).clip(RoundedCornerShape(17.dp)).background(Panel).padding(13.dp)) {
        Text(text, color = TextPrimary, fontSize = 14.sp)
    }
}
