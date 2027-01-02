package com.sorachat.app.terminal

import android.content.Context
import java.io.File
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class CommandResult(val exitCode: Int?, val output: String)

private const val MAX_OUTPUT = 8_000

fun workspace(context: Context): File = File(context.filesDir, "workspace").apply { mkdirs() }

/** Lance une commande avec le shell Android. exitCode est null si le délai est dépassé. */
suspend fun runCommand(context: Context, command: String, timeoutMs: Long = 30_000): CommandResult =
    withContext(Dispatchers.IO) {
        val dir = workspace(context)
        val builder = ProcessBuilder("/system/bin/sh", "-c", command).directory(dir).redirectErrorStream(true)
        builder.environment()["HOME"] = dir.absolutePath
        builder.environment()["TMPDIR"] = context.cacheDir.absolutePath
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
                    output.append(buffer, 0, n)
                    if (output.length > MAX_OUTPUT) output.delete(0, output.length - MAX_OUTPUT)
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
