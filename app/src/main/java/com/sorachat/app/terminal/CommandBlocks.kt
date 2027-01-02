package com.sorachat.app.terminal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.R
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import kotlinx.coroutines.launch

private val shellBlock = Regex("```(?:bash|sh|shell)[ \\t]*\\r?\\n([\\s\\S]*?)```")

/** Propose d'exécuter les blocs shell d'une réponse. Rien ne part sans confirmation. */
@Composable
fun CommandBlocks(content: String) {
    val commands = remember(content) {
        shellBlock.findAll(content).map { it.groupValues[1].trim() }.filter { it.isNotEmpty() }.toList()
    }
    commands.forEachIndexed { index, command -> CommandAction(index + 1, command) }
}

@Composable
private fun CommandAction(number: Int, command: String) {
    val context = LocalContext.current
    val send = LocalSendToSora.current
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var result by rememberSaveable(command) { mutableStateOf("") }
    val timeout = stringResource(R.string.command_timeout)
    val failed = stringResource(R.string.error)
    val report = stringResource(R.string.command_report)

    TextButton(enabled = !running, onClick = { confirm = true }) {
        Text(stringResource(if (running) R.string.command_running else R.string.command_run, number), color = Cyan, fontSize = 12.sp)
    }
    if (result.isNotEmpty()) Column {
        SelectionContainer {
            Text(result, color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                modifier = Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()))
        }
        TextButton(onClick = { send("$report\n```\n$ $command\n$result\n```") }) {
            Text(stringResource(R.string.command_send), color = Cyan, fontSize = 12.sp)
        }
    }

    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        containerColor = Panel,
        title = { Text(stringResource(R.string.command_confirm), color = TextPrimary) },
        text = {
            Column(Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.command_warning), color = Muted)
                Text(command, color = TextPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                confirm = false; running = true
                scope.launch {
                    result = try {
                        val r = runCommand(context.applicationContext, command)
                        r.output + "\n[" + (r.exitCode?.let { "code $it" } ?: timeout) + "]"
                    } catch (e: java.io.IOException) { e.message ?: failed }
                    running = false
                }
            }) { Text(stringResource(R.string.command_execute), color = Cyan) }
        },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel), color = Muted) } }
    )
}
