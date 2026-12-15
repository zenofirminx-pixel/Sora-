package com.sorachat.app.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val SoraBlue=Color(0xFF087BFF); val SoraBg=Color(0xFF000000); val SoraCard=Color(0xFF0D1015); val SoraMuted=Color(0xFF8C929D)
private val scheme=darkColorScheme(primary=SoraBlue,background=SoraBg,surface=SoraCard,onBackground=Color.White,onSurface=Color.White,secondary=SoraMuted)
@Composable fun SoraTheme(content:@Composable ()->Unit){ MaterialTheme(colorScheme=scheme,content=content) }
