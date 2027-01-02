package com.sorachat.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R
import com.sorachat.app.terminal.LocalOpenTerminal

@Composable
fun ChatTopBar(title: String, ephemeralEnabled: Boolean, onBack: () -> Unit, onBranch: () -> Unit, onShare: () -> Unit, onEphemeral: (Boolean) -> Unit, onSearch: () -> Unit, onDelete: () -> Unit) {
    val openTerminal = LocalOpenTerminal.current
    var menuExpanded by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = TextPrimary) }
        Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
        Box {
            IconButton(onClick = { menuExpanded = true }) { Icon(Icons.Default.MoreVert, stringResource(R.string.chat_options), tint = TextPrimary) }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, modifier = Modifier.background(Panel)) {
                DropdownMenuItem(text = { Text(stringResource(R.string.terminal), color = TextPrimary) }, onClick = { menuExpanded = false; openTerminal() })
                DropdownMenuItem(text = { Text(stringResource(R.string.branch), color = TextPrimary) }, onClick = { menuExpanded = false; onBranch() })
                DropdownMenuItem(text = { Text(stringResource(R.string.share), color = TextPrimary) }, leadingIcon = { Icon(Icons.Default.Share, null, tint = Cyan) }, onClick = { menuExpanded = false; onShare() })
                DropdownMenuItem(text = { Text(if (ephemeralEnabled) stringResource(R.string.ephemeral_off) else stringResource(R.string.ephemeral_on), color = TextPrimary) }, onClick = { onEphemeral(!ephemeralEnabled); menuExpanded = false })
                DropdownMenuItem(text = { Text(stringResource(R.string.search_chat), color = TextPrimary) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = Cyan) }, onClick = { menuExpanded = false; onSearch() })
                DropdownMenuItem(text = { Text(stringResource(R.string.delete_chat), color = Color(0xFFFF7777)) }, leadingIcon = { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFFF7777)) }, onClick = { menuExpanded = false; onDelete() })
            }
        }
    }
}
