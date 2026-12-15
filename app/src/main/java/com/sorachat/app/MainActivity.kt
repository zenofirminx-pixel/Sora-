package com.sorachat.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import com.sorachat.app.auth.AuthRepository
import com.sorachat.app.components.MarkdownText
import com.sorachat.app.data.Preferences
import com.sorachat.app.network.MessageDto
import com.sorachat.app.repository.SoraRepository
import com.sorachat.app.ui.*
import kotlinx.coroutines.launch

class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); setContent { SoraTheme { SoraApp() } } } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun SoraApp(){
 val context= LocalContext.current
 val auth= remember { AuthRepository(context) }
 val repo= remember { SoraRepository(auth) }
 val prefs= remember { Preferences(context) }
 val scope= rememberCoroutineScope()
 var signedIn by remember { mutableStateOf(auth.currentUser!=null) }
 var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }
 var register by remember { mutableStateOf(false) }; var busy by remember { mutableStateOf(false) }
 var error by remember { mutableStateOf("") }; var draft by remember { mutableStateOf("") }
 var conversationId by remember { mutableStateOf<String?>(null) }
 var messages by remember { mutableStateOf(listOf<MessageDto>()) }
 var language by remember { mutableStateOf(prefs.language) }
 var attachment by remember { mutableStateOf<Triple<String,String,ByteArray>?>(null) }
 var history by remember { mutableStateOf(emptyList<com.sorachat.app.network.ConversationDto>()) }
 val picker= rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){ uri:Uri? ->
  if(uri!=null) runCatching {
   val name= uri.lastPathSegment?.substringAfterLast('/') ?: "attachment"
   val mime=context.contentResolver.getType(uri) ?: "application/octet-stream"
   val allowed=setOf("image/jpeg","application/pdf","text/plain","application/vnd.openxmlformats-officedocument.wordprocessingml.document")
   require(mime in allowed){"Formats acceptés : JPEG, PDF, TXT et DOCX."}
   val bytes=context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
   require(bytes.size<=3*1024*1024){"La pièce jointe dépasse 3 Mo."}
   attachment=Triple(name,mime,bytes)
  }.onFailure { error=it.message ?: "Fichier invalide" }
 }
 fun refresh(){ scope.launch { runCatching { history=repo.conversations() }.onFailure { error=it.message ?: "Erreur historique" } } }
 if(!signedIn){
  Column(Modifier.fillMaxSize().background(SoraBg).padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
   androidx.compose.foundation.Image(painter=androidx.compose.ui.res.painterResource(R.drawable.sora_logo),contentDescription="Logo Sora",modifier=Modifier.size(116.dp))
   Spacer(Modifier.height(18.dp)); Text("Sora",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onBackground)
   Text(if(register)"Créer votre compte" else "Votre assistant IA",color=SoraMuted)
   Spacer(Modifier.height(28.dp)); OutlinedTextField(email,{email=it},label={Text("Adresse e-mail")},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedTextField(password,{password=it},label={Text("Mot de passe")},singleLine=true,modifier=Modifier.fillMaxWidth())
   if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error)
   Button(onClick={busy=true;error="";scope.launch { runCatching { if(register) auth.signUp(email.trim(),password) else auth.signIn(email.trim(),password); signedIn=true; refresh() }.onFailure{error=it.message?:"Authentification impossible"};busy=false }},enabled=!busy&&email.isNotBlank()&&password.length>=6,modifier=Modifier.fillMaxWidth().padding(top=16.dp)){Text(if(busy)"Patientez…" else if(register)"Créer un compte" else "Se connecter")}
   TextButton(onClick={register=!register}){Text(if(register)"J'ai déjà un compte" else "Créer un compte")}
   if(!auth.configured) Text("Configuration requise : ajoutez les identifiants du projet Firebase indépendant Sora dans app/build.gradle.kts.",color=SoraMuted)
  }
 } else {
  LaunchedEffect(Unit){refresh()}
  Scaffold(containerColor=SoraBg,topBar={TopAppBar(title={Text("Sora",fontWeight=FontWeight.Bold)},actions={
   var expanded by remember { mutableStateOf(false) }
   TextButton(onClick={expanded=true}){Text(language)}
   DropdownMenu(expanded,{expanded=false}) { listOf("Français","English","Español","Português","العربية","中文","Deutsch","Kiswahili","日本語","Русский").forEach { DropdownMenuItem(text={Text(it)},onClick={language=it;prefs.language=it;expanded=false}) } }
   IconButton(onClick={auth.signOut();signedIn=false;messages=emptyList();conversationId=null}){Icon(painterResource(R.drawable.ic_sora_logout),"Déconnexion")}
  })},bottomBar={
   Column(Modifier.background(SoraCard).padding(10.dp)){
    attachment?.let { file ->
     Row(verticalAlignment=Alignment.CenterVertically) {
      Icon(painterResource(R.drawable.ic_sora_attach),contentDescription=null,modifier=Modifier.size(16.dp),tint=SoraBlue)
      Spacer(Modifier.width(6.dp))
      Text("${file.first}  ·  ${(file.third.size/1024)} Ko",color=SoraMuted)
     }
    }
    Row(verticalAlignment=Alignment.CenterVertically){
     IconButton(onClick={picker.launch(arrayOf("image/jpeg","application/pdf","text/plain","application/vnd.openxmlformats-officedocument.wordprocessingml.document"))}){Icon(painterResource(R.drawable.ic_sora_attach),"Joindre")}
     OutlinedTextField(draft,{draft=it},modifier=Modifier.weight(1f),placeholder={Text("Écrivez à Sora…")},maxLines=5)
     IconButton(enabled=draft.isNotBlank()&&!busy,onClick={
      val prompt=draft.trim(); draft=""; busy=true; error=""
      messages=messages+MessageDto(role="user",content=prompt)
      scope.launch { runCatching { val result=repo.send(prompt,conversationId,language,attachment); conversationId=result.conversationId; messages=messages+MessageDto(role="assistant",content=result.reply);attachment=null;refresh() }.onFailure { error=it.message?:"Erreur réseau" };busy=false }
     }){Icon(painterResource(R.drawable.ic_sora_send),"Envoyer")}
    }
   }
  }){ padding ->
   Row(Modifier.fillMaxSize().padding(padding)){
    Column(Modifier.width(116.dp).fillMaxHeight().background(SoraCard).padding(8.dp)){
     Button(onClick={conversationId=null;messages=emptyList();attachment=null},modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(4.dp)){Icon(painterResource(R.drawable.ic_sora_add),null);Text("Nouveau",maxLines=1)}
     Text("Historique",color=SoraMuted,style=MaterialTheme.typography.labelMedium,modifier=Modifier.padding(vertical=8.dp))
     LazyColumn { items(history){ c -> TextButton(onClick={conversationId=c.id;scope.launch { runCatching { messages=repo.messages(c.id) }.onFailure{error=it.message?:"Erreur"} }},modifier=Modifier.fillMaxWidth()){Text(c.title?:"Conversation",maxLines=2)} } }
    }
    Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal=12.dp)){
     if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(8.dp))
     if(messages.isEmpty()&&!busy) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("Comment puis-je vous aider ?",style=MaterialTheme.typography.headlineSmall);Text("Posez une question ou joignez un document.",color=SoraMuted)}}
     LazyColumn(Modifier.weight(1f).fillMaxWidth(),contentPadding=PaddingValues(vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
      items(messages){ msg -> Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=if(msg.role=="user") SoraBlue.copy(alpha=.18f) else SoraCard),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(if(msg.role=="user")"Vous" else "Sora",color=SoraMuted,style=MaterialTheme.typography.labelSmall);Spacer(Modifier.height(6.dp));MarkdownText(msg.content)}} }
      if(busy) item { Text("Sora est en train de réfléchir…",color=SoraMuted) }
     }
    }
   }
  }
 }
}
