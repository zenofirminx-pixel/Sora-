package com.sorachat.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R

@Composable
fun SearchDialog(onDismiss: () -> Unit, onSearch: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = { onDismiss() }, containerColor = Panel,
        title = { Text(stringResource(R.string.search_chat), color = TextPrimary) },
        text = { OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, singleLine = true, label = { Text(stringResource(R.string.search), color = Muted) }) },
        confirmButton = { TextButton(onClick = { if (searchQuery.isNotBlank()) { onSearch(searchQuery.trim()); onDismiss() } }) { Text(stringResource(R.string.search), color = Cyan) } },
        dismissButton = { TextButton(onClick = { onDismiss() }) { Text(stringResource(R.string.cancel), color = Muted) } })
}

@Composable
fun DeleteDialog(onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(onDismissRequest = { onDismiss() }, containerColor = Panel,
        title = { Text(stringResource(R.string.delete_question), color = TextPrimary) },
        text = { Text(stringResource(R.string.delete_detail), color = Muted) },
        confirmButton = { TextButton(onClick = { onDismiss(); onDelete() }) { Text(stringResource(R.string.delete), color = Color(0xFFFF7777)) } },
        dismissButton = { TextButton(onClick = { onDismiss() }) { Text(stringResource(R.string.cancel), color = Muted) } })
}
