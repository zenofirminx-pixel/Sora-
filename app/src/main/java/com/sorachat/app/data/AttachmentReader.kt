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
import com.sorachat.app.R

suspend fun readAttachment(context: Context, uri: Uri): AttachmentPayload = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    var name = context.getString(R.string.file)
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) name = c.getString(0) ?: name }
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val raw = resolver.openInputStream(uri)?.use { it.readBytes() } ?: throw Exception(context.getString(R.string.cannot_read_selected))
    if (mime.startsWith("image/")) {
        val bitmap = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: throw Exception(context.getString(R.string.cannot_read_image))
        var scaled = bitmap
        val maxSide = 1600
        if (bitmap.width > maxSide || bitmap.height > maxSide) {
            val ratio = minOf(maxSide.toFloat()/bitmap.width, maxSide.toFloat()/bitmap.height)
            scaled = Bitmap.createScaledBitmap(bitmap, (bitmap.width*ratio).toInt(), (bitmap.height*ratio).toInt(), true)
        }
        scaled = uprightOnWhite(scaled, raw)
        val out = ByteArrayOutputStream(); var quality = 88
        do { out.reset(); scaled.compress(Bitmap.CompressFormat.JPEG, quality, out); quality -= 8 } while (out.size() > 2_500_000 && quality >= 48)
        if (out.size() > 3*1024*1024) throw Exception(context.getString(R.string.image_too_big))
        val data = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        AttachmentPayload(name.substringBeforeLast('.') + ".jpg", "image/jpeg", "image", data)
    } else {
        val supported = setOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        if (mime !in supported) throw Exception(context.getString(R.string.bad_format))
        if (raw.size > 3*1024*1024) throw Exception(context.getString(R.string.file_too_big))
        if (mime == "application/pdf" && !raw.take(5).toByteArray().decodeToString().startsWith("%PDF-")) throw Exception(context.getString(R.string.bad_pdf))
        AttachmentPayload(name, mime, "document", Base64.encodeToString(raw, Base64.NO_WRAP))
    }
}

// Redresse la photo (orientation EXIF) et met un fond blanc sous la transparence.
private fun uprightOnWhite(source: android.graphics.Bitmap, raw: ByteArray): android.graphics.Bitmap {
    val orientation = runCatching {
        android.media.ExifInterface(java.io.ByteArrayInputStream(raw))
            .getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1)
    }.getOrDefault(1)
    val matrix = android.graphics.Matrix()
    when (orientation) {
        2 -> matrix.setScale(-1f, 1f)
        3 -> matrix.setRotate(180f)
        4 -> matrix.setScale(1f, -1f)
        5 -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
        6 -> matrix.setRotate(90f)
        7 -> { matrix.setRotate(270f); matrix.postScale(-1f, 1f) }
        8 -> matrix.setRotate(270f)
    }
    val turned = android.graphics.Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    if (!turned.hasAlpha()) return turned
    val result = android.graphics.Bitmap.createBitmap(turned.width, turned.height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(result)
    canvas.drawColor(android.graphics.Color.WHITE)
    canvas.drawBitmap(turned, 0f, 0f, null)
    return result
}
