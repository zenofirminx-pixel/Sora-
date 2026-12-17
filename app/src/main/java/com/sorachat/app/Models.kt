package com.sorachat.app

data class SoraMessage(val role: String, val content: String, val attachment: AttachmentPayload? = null)
data class Conversation(val id: String, val title: String, val updatedAt: String = "")
data class AttachmentPayload(val name: String, val mimeType: String, val type: String, val data: String)
data class UserProfile(val displayName: String = "", val username: String = "", val bio: String = "", val photoUrl: String = "")
