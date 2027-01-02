package com.sorachat.app.terminal

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import com.termux.terminal.TerminalSession
import com.termux.terminal.TerminalSessionClient
import com.termux.view.TerminalView
import com.termux.view.TerminalViewClient

/** Keeps one interactive shell session alive while the terminal screen is reopened. */
object TerminalController {
    private var session: TerminalSession? = null
    var view: TerminalView? = null
    private val main = Handler(Looper.getMainLooper())

    fun attach(terminal: TerminalView) {
        view = terminal
        val current = session?.takeIf { it.isRunning }
        if (current != null) {
            terminal.attachSession(current)
            return
        }
        // Bootstrap extraction can be large; never perform it on the UI thread.
        Thread {
            val context = terminal.context.applicationContext
            val ready = runCatching { TermuxRuntime.installFromAssets(context) }.getOrDefault(false)
            main.post {
                if (view !== terminal) return@post
                val created = create(context, ready || TermuxRuntime.isInstalled(context))
                session = created
                terminal.attachSession(created)
                terminal.onScreenUpdated()
            }
        }.apply { name = "Sora-Termux-bootstrap"; isDaemon = true; start() }
    }

    fun write(text: String) { session?.write(text) }

    private fun create(context: Context, termuxReady: Boolean): TerminalSession {
        val dir = if (termuxReady) TermuxRuntime.home(context) else workspace(context)
        val shell = if (termuxReady) FileCompat.bash(context) else "/system/bin/sh"
        val args = if (termuxReady) arrayOf("bash", "-l") else arrayOf("sh", "-i")
        val env = if (termuxReady) TermuxRuntime.environment(context) else System.getenv().toMutableMap().apply {
            put("HOME", dir.absolutePath)
            put("TMPDIR", context.cacheDir.absolutePath)
            put("TERM", "xterm-256color")
        }
        return TerminalSession(shell, dir.absolutePath, args, env.map { "${it.key}=${it.value}" }.toTypedArray(), 2000, SessionClient(context))
    }
}

private object FileCompat {
    fun bash(context: Context): String = java.io.File(TermuxRuntime.prefix(context), "bin/bash").absolutePath
}

private class SessionClient(private val context: Context) : TerminalSessionClient {
    private val clipboard get() = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    override fun onTextChanged(changedSession: TerminalSession) { TerminalController.view?.onScreenUpdated() }
    override fun onTitleChanged(changedSession: TerminalSession) {}
    override fun onSessionFinished(finishedSession: TerminalSession) { TerminalController.view?.onScreenUpdated() }
    override fun onCopyTextToClipboard(session: TerminalSession, text: String?) { clipboard.setPrimaryClip(ClipData.newPlainText("terminal", text)) }
    override fun onPasteTextFromClipboard(session: TerminalSession?) { clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.let { session?.write(it.toString()) } }
    override fun onBell(session: TerminalSession) {}
    override fun onColorsChanged(session: TerminalSession) {}
    override fun onTerminalCursorStateChange(state: Boolean) {}
    override fun getTerminalCursorStyle(): Int = 0
    override fun logError(tag: String?, message: String?) {}
    override fun logWarn(tag: String?, message: String?) {}
    override fun logInfo(tag: String?, message: String?) {}
    override fun logDebug(tag: String?, message: String?) {}
    override fun logVerbose(tag: String?, message: String?) {}
    override fun logStackTraceWithMessage(tag: String?, message: String?, e: Exception?) {}
    override fun logStackTrace(tag: String?, e: Exception?) {}
}

class ViewClient(private val terminal: TerminalView) : TerminalViewClient {
    override fun onScale(scale: Float): Float = 1.0f
    override fun onSingleTapUp(e: MotionEvent?) {
        terminal.requestFocus()
        val keyboard = terminal.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        keyboard.showSoftInput(terminal, InputMethodManager.SHOW_IMPLICIT)
    }
    override fun shouldBackButtonBeMappedToEscape(): Boolean = false
    override fun shouldEnforceCharBasedInput(): Boolean = true
    override fun shouldUseCtrlSpaceWorkaround(): Boolean = false
    override fun isTerminalViewSelected(): Boolean = true
    override fun copyModeChanged(copyMode: Boolean) {}
    override fun onKeyDown(keyCode: Int, e: KeyEvent?, session: TerminalSession?): Boolean = false
    override fun onKeyUp(keyCode: Int, e: KeyEvent?): Boolean = false
    override fun onLongPress(event: MotionEvent?): Boolean = false
    override fun readControlKey(): Boolean = false
    override fun readAltKey(): Boolean = false
    override fun readShiftKey(): Boolean = false
    override fun readFnKey(): Boolean = false
    override fun onCodePoint(codePoint: Int, ctrlDown: Boolean, session: TerminalSession?): Boolean = false
    override fun onEmulatorSet() {}
    override fun logError(tag: String?, message: String?) {}
    override fun logWarn(tag: String?, message: String?) {}
    override fun logInfo(tag: String?, message: String?) {}
    override fun logDebug(tag: String?, message: String?) {}
    override fun logVerbose(tag: String?, message: String?) {}
    override fun logStackTraceWithMessage(tag: String?, message: String?, e: Exception?) {}
    override fun logStackTrace(tag: String?, e: Exception?) {}
}
