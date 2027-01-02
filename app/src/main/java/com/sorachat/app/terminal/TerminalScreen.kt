package com.sorachat.app.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sorachat.app.R
import com.termux.view.TerminalView

@Composable
fun TerminalScreen(onBack: () -> Unit) {
    val textSize = with(LocalDensity.current) { 13.sp.roundToPx() }
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(stringResource(R.string.terminal), color = Color.White)
        }
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 4.dp),
            factory = { context ->
                TerminalView(context, null).apply {
                    isFocusable = true
                    isFocusableInTouchMode = true
                    setTerminalViewClient(ViewClient(this))
                    setTextSize(textSize) // avant attachSession
                    TerminalController.attach(this)
                    requestFocus()
                }
            },
            onRelease = { if (TerminalController.view === it) TerminalController.view = null }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("ESC" to "\u001b", "TAB" to "\t", "CTRL-C" to "\u0003", "↑" to "\u001b[A", "↓" to "\u001b[B").forEach { (label, key) ->
                TextButton(onClick = { TerminalController.write(key) }) { Text(label, color = Color.White, fontSize = 11.sp) }
            }
        }
    }
}
