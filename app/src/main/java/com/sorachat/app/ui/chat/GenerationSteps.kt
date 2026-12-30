package com.sorachat.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.R
import com.sorachat.app.model.GenerationStep
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.TextPrimary

@Composable
fun GenerationSteps(current: GenerationStep, hasFile: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        GenerationStep.values().filter { it <= current && (hasFile || it != GenerationStep.READING_FILE) }.forEach { step ->
            val label = when (step) {
                GenerationStep.SENDING -> if (hasFile) R.string.step_sending_file else R.string.step_sending
                GenerationStep.READING_FILE -> R.string.step_reading_file
                GenerationStep.HISTORY -> R.string.step_history
                GenerationStep.THINKING -> R.string.step_thinking
                GenerationStep.RECEIVING -> R.string.step_receiving
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (step == current) CircularProgressIndicator(Modifier.size(15.dp), color = Cyan, strokeWidth = 2.dp)
                else Icon(Icons.Default.Check, null, tint = Cyan, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(10.dp))
                Text(stringResource(label), color = if (step == current) TextPrimary else Muted, fontSize = 12.sp)
            }
        }
    }
}
