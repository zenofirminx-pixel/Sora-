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
import com.sorachat.app.data.MemoryStore
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.Panel
import com.sorachat.app.ui.theme.TextPrimary
import kotlinx.coroutines.launch

private val shellBlock = Regex("```(bash|sh|shell|python|py|memoire)[ \\t]*\\r?\\n([\\s\\S]*?)```")

/** Propose d'exécuter les blocs shell d'une réponse. Rien ne part sans confirmation. */
@Composable
fun CommandBlocks(content: String) {
    val blocks = remember(content) {
        shellBlock.findAll(content).map { it.groupValues[1] to it.groupValues[2].trim() }.filter { it.second.isNotEmpty() }.toList()
    }
    var number = 0
    blocks.forEach { (language, code) ->
        if (language == "memoire") MemoryAction(code)
        else CommandAction(++number, code, language.startsWith("py"))
    }
}

@Composable
private fun CommandAction(number: Int, command: String, python: Boolean) {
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
        TextButton(onClick = { send("$report\n```text\n$command\n---\n$result\n```") }) {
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
                        if (python) runPython(context.applicationContext, command).ifBlank { "OK" }
                        else runCommand(context.applicationContext, command).let { r ->
                            r.output + "\n[" + (r.exitCode?.let { "code $it" } ?: timeout) + "]"
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (e: Exception) { e.message ?: failed }
                    running = false
                }
            }) { Text(stringResource(R.string.command_execute), color = Cyan) }
        },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel), color = Muted) } }
    )
}

@Composable
private fun MemoryAction(note: String) {
    val context = LocalContext.current
    var saved by rememberSaveable(note) { mutableStateOf(false) }
    TextButton(enabled = !saved, onClick = { MemoryStore.add(context, note); saved = true }) {
        Text(stringResource(if (saved) R.string.memory_saved else R.string.memory_remember), color = Cyan, fontSize = 12.sp)
    }
}
