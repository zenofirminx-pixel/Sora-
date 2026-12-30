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
import com.sorachat.app.ui.theme.White

@Composable
fun SearchDialog(onDismiss: () -> Unit, onSearch: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = { onDismiss() }, containerColor = Panel,
        title = { Text("Rechercher dans le chat", color = White) },
        text = { OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, singleLine = true, label = { Text("Rechercher", color = Muted) }) },
        confirmButton = { TextButton(onClick = { if (searchQuery.isNotBlank()) { onSearch(searchQuery.trim()); onDismiss() } }) { Text("Rechercher", color = Cyan) } },
        dismissButton = { TextButton(onClick = { onDismiss() }) { Text("Annuler", color = Muted) } })
}

@Composable
fun DeleteDialog(onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(onDismissRequest = { onDismiss() }, containerColor = Panel,
        title = { Text("Supprimer cette conversation ?", color = White) },
        text = { Text("Cette action sera exécutée sur votre compte OpenAll.", color = Muted) },
        confirmButton = { TextButton(onClick = { onDismiss(); onDelete() }) { Text("Supprimer", color = Color(0xFFFF7777)) } },
        dismissButton = { TextButton(onClick = { onDismiss() }) { Text("Annuler", color = Muted) } })
}
