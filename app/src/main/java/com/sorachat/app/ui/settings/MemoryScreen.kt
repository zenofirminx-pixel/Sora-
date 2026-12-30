package com.sorachat.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.sp
import com.sorachat.app.ui.components.SimplePage
import com.sorachat.app.ui.theme.Muted
import com.sorachat.app.ui.theme.TextPrimary
import androidx.compose.ui.res.stringResource
import com.sorachat.app.R

@Composable
fun MemoryScreen(onBack: () -> Unit) {
    SimplePage(stringResource(R.string.my_memory), onBack = onBack) {
            Text(stringResource(R.string.memory_info), color = Muted, fontSize = 14.sp)
            Text(stringResource(R.string.memory_info2), color = TextPrimary, fontSize = 13.sp)
    }
}
