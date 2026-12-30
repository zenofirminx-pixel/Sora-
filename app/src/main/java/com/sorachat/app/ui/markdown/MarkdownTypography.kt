package com.sorachat.app.ui.markdown

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.m3.markdownTypography

@Composable
fun soraMarkdownTypography() = markdownTypography(
    h1 = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Bold
    ),
    h2 = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.Bold
    ),
    h3 = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold
    ),
    paragraph = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    quote = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 13.sp,
        lineHeight = 20.sp
    ),
    code = MaterialTheme.typography.bodySmall.copy(
        fontSize = 12.sp,
        lineHeight = 18.sp
    )
)
