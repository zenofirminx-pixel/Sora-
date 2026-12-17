package com.sorachat.app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import android.util.Base64


@Composable
fun MarkdownMessage(markdown: String) {
    val chunks = remember(markdown) {
        val regex = Regex("""(?s)```([a-zA-Z0-9_+-]*)\n(.*?)```""")
        val out = mutableListOf<Pair<Boolean, String>>()
        var cursor = 0
        regex.findAll(markdown).forEach { match ->
            if (match.range.first > cursor) out += false to markdown.substring(cursor, match.range.first)
            out += true to match.groupValues[2]
            cursor = match.range.last + 1
        }
        if (cursor < markdown.length) out += false to markdown.substring(cursor)
        out
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chunks.forEach { (code, value) ->
            if (code) CodeBlock(value.trimEnd()) else {
                val math = Regex("""(?s)\\\[(.+?)\\\]|\\\((.+?)\\\)""").findAll(value)
                if (math.any()) {
                    var rest = value
                    math.forEach { match ->
                        val formula = match.groupValues.drop(1).firstOrNull { it.isNotBlank() }.orEmpty()
                        Text(formula, color = Cyan, fontSize = 13.sp, modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)).background(Panel2).padding(10.dp))
                        rest = rest.replace(match.value, "")
                    }
                    if (rest.isNotBlank()) MarkdownText(rest)
                } else MarkdownText(value)
            }
        }
    }
}

@Composable
private fun MarkdownText(value: String) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val annotated = remember(value) {
        val b = androidx.compose.ui.text.AnnotatedString.Builder()
        val token = Regex("""\\*\\*.+?\\*\\*|\\*[^*]+\\*|`[^`]+`|\\[[^]]+]\\(https?://[^ )]+\\)""")
        var pos = 0
        token.findAll(value).forEach { m ->
            b.append(value.substring(pos, m.range.first))
            val raw = m.value
            when {
                raw.startsWith("**") -> {
                    val st = b.length; b.append(raw.removePrefix("**").removeSuffix("**"))
                    b.addStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold), st, b.length)
                }
                raw.startsWith("*") -> {
                    val st = b.length; b.append(raw.removePrefix("*").removeSuffix("*"))
                    b.addStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), st, b.length)
                }
                raw.startsWith("`") -> {
                    val st = b.length; b.append(raw.trim('`'))
                    b.addStyle(androidx.compose.ui.text.SpanStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = Cyan,
                        background = Panel2), st, b.length)
                }
                else -> {
                    val label = raw.substringAfter("[").substringBefore("]")
                    val url = raw.substringAfter("](").removeSuffix(")")
                    val st = b.length; b.append(label)
                    b.addStringAnnotation("URL", url, st, b.length)
                    b.addStyle(androidx.compose.ui.text.SpanStyle(color = Cyan, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline), st, b.length)
                }
            }
            pos = m.range.last + 1
        }
        if (pos < value.length) b.append(value.substring(pos))
        b.toAnnotatedString()
    }
    androidx.compose.foundation.text.ClickableText(text = annotated,
        style = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp, lineHeight = 19.sp),
        onClick = { offset -> annotated.getStringAnnotations("URL", offset, offset).firstOrNull()?.let {
            runCatching { uriHandler.openUri(it.item) }
        } })
}

@Composable
private fun CodeBlock(code: String) {
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF080D14)).padding(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("CODE", color = Cyan, fontSize = 10.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { clipboard.setText(androidx.compose.ui.text.AnnotatedString(code)) }) {
                Icon(Icons.Default.ContentCopy, null, tint = Cyan, modifier = Modifier.size(14.dp))
                Text("Copier", color = Cyan, fontSize = 11.sp)
            }
        }
        Text(syntaxHighlightedCode(code), fontSize = 12.sp, lineHeight = 17.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
    }
}

@Composable
fun ThinkingIndicator() {
    val infinite = androidx.compose.animation.core.rememberInfiniteTransition(label = "sora-thinking")
    val scale by infinite.animateFloat(initialValue = .78f, targetValue = 1.12f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.keyframes {
                durationMillis = 1500
                .78f at 0
                1.12f at 450
                1f at 850
                .78f at 1500
            }), label = "scale")
    val rotation by infinite.animateFloat(0f, 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1500)), label = "rotation")
    val alpha by infinite.animateFloat(.35f, 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(850), repeatMode = androidx.compose.animation.core.RepeatMode.Reverse), label = "pulse")
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = rotation }) { SoraMark(25) }
        Spacer(Modifier.width(8.dp))
        Text("Sora is thinking…", color = Muted.copy(alpha = alpha), fontSize = 12.sp)
    }
}

private fun syntaxHighlightedCode(code: String): androidx.compose.ui.text.AnnotatedString {
    val builder = androidx.compose.ui.text.AnnotatedString.Builder()
    val token = Regex("""("[^"]*"|\x27[^\x27]*\x27|//[^\n]*|#.*|\b(fun|val|var|class|return|if|else|when|for|while|import|const|let|function|def|public|private|true|false|null)\b|\b\d+(?:\.\d+)?\b)""")
    var cursor = 0
    token.findAll(code).forEach { match ->
        builder.append(code.substring(cursor, match.range.first))
        val start = builder.length
        builder.append(match.value)
        val color = when {
            match.value.startsWith("//") || match.value.startsWith("#") -> Color(0xFF78909C)
            match.value.startsWith("\"") || match.value.startsWith("'") -> Color(0xFFA5D6A7)
            match.value.firstOrNull()?.isDigit() == true -> Color(0xFFFFCC80)
            else -> Color(0xFF80CBC4)
        }
        builder.addStyle(androidx.compose.ui.text.SpanStyle(color = color), start, builder.length)
        cursor = match.range.last + 1
    }
    if (cursor < code.length) builder.append(code.substring(cursor))
    return builder.toAnnotatedString()
}
