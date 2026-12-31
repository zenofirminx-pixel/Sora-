package com.sorachat.app.ui.markdown

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.compose.elements.MarkdownHighlightedCode
import com.sorachat.app.R
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel2
import dev.snipme.highlights.Highlights
import kotlinx.coroutines.delay

// Bloc de code avec le nom du langage et un bouton de copie.
@Composable
fun CodeBlock(code: String, language: String?, highlights: Highlights.Builder) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(code) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }
    val name = language?.trim()?.substringBefore(' ').orEmpty()

    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(10.dp)).background(Panel2)) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(name.ifEmpty { stringResource(R.string.code_label) }, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { clipboard.setText(AnnotatedString(code)); copied = true }) {
                Icon(if (copied) Icons.Default.Check else Icons.Default.ContentCopy, null, tint = Cyan, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(if (copied) R.string.code_copied else R.string.copy_code), color = Cyan, fontSize = 11.sp)
            }
        }
        MarkdownHighlightedCode(code, name.ifEmpty { null }, highlights)
    }
}
