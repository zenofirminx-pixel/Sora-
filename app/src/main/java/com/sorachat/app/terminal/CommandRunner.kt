package com.sorachat.app.terminal

import android.content.Context
import java.io.File
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class CommandResult(val exitCode: Int?, val output: String)

private const val MAX_OUTPUT = 8_000

fun workspace(context: Context): File = File(TermuxRuntime.home(context), "workspace").apply { mkdirs() }

/** Runs inside Sora's Termux Bash when installed; otherwise uses Android's shell as a safe fallback. */
suspend fun runCommand(context: Context, command: String, timeoutMs: Long = 30_000): CommandResult =
    withContext(Dispatchers.IO) {
        val dir = workspace(context)
        val shell = TermuxRuntime.shell(context)
        val args = if (shell.name == "bash") arrayOf(shell.absolutePath, "-lc", command)
                   else arrayOf(shell.absolutePath, "-c", command)
        val builder = ProcessBuilder(*args).directory(dir).redirectErrorStream(true)
        builder.environment().putAll(TermuxRuntime.environment(context))
        val process = builder.start()
        process.outputStream.close()
        val output = StringBuffer()
        val reader = thread(isDaemon = true) {
            runCatching {
                val buffer = CharArray(1024)
                val input = process.inputStream.reader()
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    synchronized(output) {
                        output.append(buffer, 0, n)
                        if (output.length > MAX_OUTPUT) output.delete(0, output.length - MAX_OUTPUT)
                    }
                }
            }
        }
        var code: Int? = null
        try {
            val end = System.currentTimeMillis() + timeoutMs
            while (code == null && System.currentTimeMillis() < end) {
                code = runCatching { process.exitValue() }.getOrNull()
                if (code == null) delay(50)
            }
            reader.join(1_000)
        } finally {
            if (code == null) process.destroy()
        }
        CommandResult(code, output.toString())
    }
