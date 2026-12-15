package com.sorachat.app.auth

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.sorachat.app.BuildConfig
import kotlinx.coroutines.tasks.await

class AuthRepository(context:Context) {
 private val auth:FirebaseAuth? = runCatching {
  val options=FirebaseOptions.Builder().setApiKey(BuildConfig.FIREBASE_API_KEY).setApplicationId(BuildConfig.FIREBASE_APP_ID).setProjectId(BuildConfig.FIREBASE_PROJECT_ID).build()
  val app=FirebaseApp.getApps(context).firstOrNull() ?: FirebaseApp.initializeApp(context,options,"sora")
  FirebaseAuth.getInstance(app!!)
 }.getOrNull()
 val configured:Boolean get()=auth!=null && BuildConfig.FIREBASE_API_KEY.isNotBlank()
 val currentUser get()=auth?.currentUser
 suspend fun signIn(email:String,password:String){ requireConfigured(); auth!!.signInWithEmailAndPassword(email,password).await() }
 suspend fun signUp(email:String,password:String){ requireConfigured(); auth!!.createUserWithEmailAndPassword(email,password).await() }
 suspend fun token():String { requireConfigured(); return auth!!.currentUser?.getIdToken(false)?.await()?.token ?: error("Session Firebase absente") }
 fun signOut(){auth?.signOut()}
 private fun requireConfigured(){check(configured){"Firebase Sora n'est pas configuré. Ajoutez les identifiants Android du projet Firebase indépendant dans app/build.gradle.kts."}}
}
