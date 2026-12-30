package com.sorachat.app.ui.markdown

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler

@Composable
fun rememberSoraLinkHandler(): (String) -> Unit {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    return { url ->
        try {
            val uri = Uri.parse(url)
            when (uri.scheme?.lowercase()) {
                "https", "http" -> {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, uri)
                    )
                }
                "mailto" -> uriHandler.openUri(url)
            }
        } catch (_: Exception) {
            // Ignore les liens invalides ou impossibles à ouvrir.
        }
    }
}
