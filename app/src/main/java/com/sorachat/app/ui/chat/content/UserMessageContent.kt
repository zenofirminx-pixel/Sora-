package com.sorachat.app.ui.chat.content

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import com.sorachat.app.ui.theme.UserBubble
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sorachat.app.model.SoraMessage
import com.sorachat.app.ui.theme.Cyan
import com.sorachat.app.ui.theme.TextPrimary

private val attachmentMarker = Regex("""\n\[(?:Attachment|Pièce jointe) ?: (.+)\]$""")

@Composable
fun UserMessageContent(message: SoraMessage) {
    val file = message.attachment
    val marker = attachmentMarker.find(message.content)
    val name = file?.name ?: marker?.groupValues?.get(1)
    var text = if (marker != null) message.content.removeRange(marker.range) else message.content
    if (name != null && (text == "[$name]" || text == "Analyse le fichier joint." || text == "Analyze the attached file.")) text = ""

    val bitmap = remember(file) {
        if (file?.type != "image") null else runCatching {
            val bytes = Base64.decode(file.data, Base64.DEFAULT)
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            var sample = 1
            while (maxOf(options.outWidth, options.outHeight) / sample > 1024) sample *= 2
            options.inJustDecodeBounds = false
            options.inSampleSize = sample
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
        }.getOrNull()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = if (bitmap != null) Alignment.End else Alignment.Start) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = name,
                modifier = Modifier.widthIn(max = 260.dp).heightIn(max = 320.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Fit
            )
        } else if (name != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, null, tint = Cyan)
                Spacer(Modifier.width(8.dp))
                Text(name, color = TextPrimary, fontSize = 12.sp)
            }
        }
        if (text.isNotBlank()) Text(
            text, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp,
            modifier = if (bitmap != null) Modifier.clip(RoundedCornerShape(17.dp)).background(UserBubble).padding(13.dp) else Modifier
        )
    }
}
