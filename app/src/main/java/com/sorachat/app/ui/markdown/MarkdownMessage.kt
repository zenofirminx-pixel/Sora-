package com.sorachat.app.ui.markdown

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.coil2.Coil2ImageTransformerImpl
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownHighlightedCodeBlock
import com.mikepenz.markdown.compose.elements.MarkdownHighlightedCodeFence
import dev.snipme.highlights.Highlights
import dev.snipme.highlights.model.SyntaxThemes
import com.sorachat.app.ui.theme.TextPrimary
import com.sorachat.app.ui.theme.Blue
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.Panel2
import com.sorachat.app.ui.theme.isDarkTheme

@Composable
fun MarkdownMessage(
    content: String,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    val dark = isDarkTheme
    val highlightsBuilder = remember(dark) {
        Highlights.Builder().theme(
            SyntaxThemes.atom(darkMode = dark)
        )
    }

    Markdown(
        content = content,
        imageTransformer = Coil2ImageTransformerImpl,
        modifier = modifier.fillMaxWidth(),
        colors = markdownColor(
            text = TextPrimary,
            linkText = Blue,
            codeText = Cyan,
            codeBackground = Panel2
        ),
        typography = soraMarkdownTypography(),
        components = markdownComponents(
            codeBlock = {
                MarkdownHighlightedCodeBlock(
                    content = it.content,
                    node = it.node,
                    highlights = highlightsBuilder
                )
            },
            codeFence = {
                MarkdownHighlightedCodeFence(
                    content = it.content,
                    node = it.node,
                    highlights = highlightsBuilder
                )
            }
        )
    )
}
