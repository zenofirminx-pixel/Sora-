package com.sorachat.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.coil2.Coil2ImageTransformerImpl
import com.mikepenz.markdown.m3.markdownColors
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownHighlightedCodeBlock
import com.mikepenz.markdown.compose.elements.MarkdownHighlightedCodeFence
import com.mikepenz.markdown.highlights.Highlights
import com.mikepenz.markdown.highlights.SyntaxThemes

@Composable
fun MarkdownMessage(
    content: String,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    val highlightsBuilder = remember {
        Highlights.Builder().theme(
            SyntaxThemes.atom(darkMode = true)
        )
    }

    Markdown(
        content = content,
        imageTransformer = Coil2ImageTransformerImpl,
        modifier = modifier.fillMaxWidth(),
        colors = markdownColors(
            text = Color(0xFFF7F9FC),
            linkText = Color(0xFF087BFF),
            codeText = Color(0xFF12A8FF),
            codeBackground = Color(0xFF121923)
        ),
        typography = soraMarkdownTypography(),
        components = markdownComponents(
            codeBlock = {
                MarkdownHighlightedCodeBlock(
                    content = it.content,
                    node = it.node,
                    highlightsBuilder = highlightsBuilder,
                    showHeader = true
                )
            },
            codeFence = {
                MarkdownHighlightedCodeFence(
                    content = it.content,
                    node = it.node,
                    highlightsBuilder = highlightsBuilder,
                    showHeader = true
                )
            }
        )
    )
}
