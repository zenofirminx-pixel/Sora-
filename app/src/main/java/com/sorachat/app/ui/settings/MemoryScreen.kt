package com.sorachat.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.R
import com.sorachat.app.data.MemoryStore
import com.sorachat.app.ui.components.SimplePage
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.TextPrimary

@Composable
fun MemoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(MemoryStore.read(context)) }
    var saved by remember { mutableStateOf(false) }

    SimplePage(stringResource(R.string.my_memory), onBack = onBack) {
        Text(stringResource(R.string.memory_local), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it.take(MemoryStore.MAX); saved = false },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Text("${notes.length} / ${MemoryStore.MAX}", color = TextPrimary, fontSize = 11.sp)
        TextButton(onClick = { MemoryStore.write(context, notes); saved = true }) {
            Text(stringResource(if (saved) R.string.memory_saved else R.string.memory_save), color = Cyan)
        }
    }
}
