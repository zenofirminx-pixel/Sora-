package com.sorachat.app.terminal

import androidx.compose.runtime.staticCompositionLocalOf

val LocalOpenTerminal = staticCompositionLocalOf<() -> Unit> { {} }
val LocalSendToSora = staticCompositionLocalOf<(String) -> Unit> { {} }
