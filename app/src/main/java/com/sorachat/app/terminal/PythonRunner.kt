package com.sorachat.app.terminal

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun runPython(context: Context, code: String): String = withContext(Dispatchers.IO) {
    synchronized(Python::class.java) {
        if (!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext))
    }
    Python.getInstance().getModule("sora_runner")
        .callAttr("run", code, workspace(context).absolutePath).toString()
}
