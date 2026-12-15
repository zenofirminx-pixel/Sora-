package com.sorachat.app.network

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class AttachmentDto(val name:String,val mimeType:String,val type:String,val data:String)
data class ChatRequest(val conversationId:String?=null,val message:String,val history:List<HistoryItem>?=null,val language:String?=null,val attachment:AttachmentDto?=null)
data class HistoryItem(val role:String,val content:String)
data class ChatResponse(val conversationId:String,val reply:String)
data class ConversationDto(val id:String,val title:String?=null)
data class ConversationsResponse(val conversations:List<ConversationDto> = emptyList())
data class MessageDto(val id:String?=null,val role:String,val content:String)
data class MessagesResponse(val messages:List<MessageDto> = emptyList())
data class HealthResponse(val status:String,val service:String)

interface SoraApi {
 @GET("api/sora/health") suspend fun health():HealthResponse
 @POST("api/sora/chat") suspend fun chat(@Header("Authorization") auth:String,@Body body:ChatRequest):ChatResponse
 @GET("api/sora/conversations") suspend fun conversations(@Header("Authorization") auth:String):ConversationsResponse
 @GET("api/sora/conversations/{id}/messages") suspend fun messages(@Header("Authorization") auth:String,@Path("id") id:String):MessagesResponse
}
object ApiFactory { val api:SoraApi by lazy { Retrofit.Builder().baseUrl("https://sorachat-two.vercel.app/").client(OkHttpClient.Builder().build()).addConverterFactory(GsonConverterFactory.create()).build().create(SoraApi::class.java) } }
