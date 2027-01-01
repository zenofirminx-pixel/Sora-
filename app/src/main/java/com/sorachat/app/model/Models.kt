package com.sorachat.app.model

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

data class SoraMessage(val role: String, val content: String, val attachment: AttachmentPayload? = null, val imagePath: String? = null)
data class Conversation(val id: String, val title: String, val updatedAt: String = "")
data class AttachmentPayload(val name: String, val mimeType: String, val type: String, val data: String)
