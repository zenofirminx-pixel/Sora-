package com.sorachat.app.repository

import android.util.Base64
import com.sorachat.app.auth.AuthRepository
import com.sorachat.app.network.*

class SoraRepository(private val auth:AuthRepository,private val api:SoraApi=ApiFactory.api) {
 private suspend fun bearer()="Bearer ${auth.token()}"
 suspend fun send(text:String,id:String?,language:String,attachment:Triple<String,String,ByteArray>?):ChatResponse {
  val file=attachment?.let { (name,mime,bytes)-> AttachmentDto(name,mime,if(mime=="image/jpeg")"image" else "document",Base64.encodeToString(bytes,Base64.NO_WRAP)) }
  return api.chat(bearer(),ChatRequest(id,text,language=language,attachment=file))
 }
 suspend fun conversations()=api.conversations(bearer()).conversations
 suspend fun messages(id:String)=api.messages(bearer(),id).messages
 suspend fun health()=api.health()
}
