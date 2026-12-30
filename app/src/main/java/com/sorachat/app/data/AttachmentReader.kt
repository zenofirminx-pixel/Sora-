package com.sorachat.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.sorachat.app.model.AttachmentPayload
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun readAttachment(context: Context, uri: Uri): AttachmentPayload = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    var name = "fichier"
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) name = c.getString(0) ?: name }
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val raw = resolver.openInputStream(uri)?.use { it.readBytes() } ?: throw Exception("Impossible de lire le fichier sélectionné.")
    if (mime.startsWith("image/")) {
        val bitmap = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: throw Exception("Impossible de lire l'image.")
        var scaled = bitmap
        val maxSide = 1600
        if (bitmap.width > maxSide || bitmap.height > maxSide) {
            val ratio = minOf(maxSide.toFloat()/bitmap.width, maxSide.toFloat()/bitmap.height)
            scaled = Bitmap.createScaledBitmap(bitmap, (bitmap.width*ratio).toInt(), (bitmap.height*ratio).toInt(), true)
        }
        val out = ByteArrayOutputStream(); var quality = 88
        do { out.reset(); scaled.compress(Bitmap.CompressFormat.JPEG, quality, out); quality -= 8 } while (out.size() > 2_500_000 && quality >= 48)
        if (out.size() > 3*1024*1024) throw Exception("Image trop volumineuse. Choisissez une image plus légère.")
        val data = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        AttachmentPayload(name.substringBeforeLast('.') + ".jpg", "image/jpeg", "image", data)
    } else {
        val supported = setOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        if (mime !in supported) throw Exception("Format non pris en charge. Utilisez JPEG, PDF, TXT ou DOCX.")
        if (raw.size > 3*1024*1024) throw Exception("Le fichier dépasse la limite de 3 Mio.")
        if (mime == "application/pdf" && !raw.take(5).toByteArray().decodeToString().startsWith("%PDF-")) throw Exception("Fichier PDF invalide.")
        AttachmentPayload(name, mime, "document", Base64.encodeToString(raw, Base64.NO_WRAP))
    }
}
