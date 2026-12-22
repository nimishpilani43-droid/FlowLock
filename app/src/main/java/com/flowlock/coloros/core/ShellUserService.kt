package com.flowlock.coloros.core

import android.os.Process
import androidx.annotation.Keep
import com.flowlock.coloros.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Runs inside Shizuku's privileged shell process (UID 2000) via the official
 * Shizuku API 13 UserService mechanism (no private API reflection required).
 */
@Keep
class ShellUserService : IShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun getUid(): Int = Process.myUid()

    override fun exec(command: String): String {
        val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
        return try {
            val out = StringBuilder()
            val err = StringBuilder()

            val stdoutThread = Thread {
                BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                    reader.forEachLine { line ->
                        if (out.isNotEmpty()) out.append('\n')
                        out.append(line)
                    }
                }
            }
            val stderrThread = Thread {
                BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
                    reader.forEachLine { line ->
                        if (err.isNotEmpty()) err.append('\n')
                        err.append(line)
                    }
                }
            }
            stdoutThread.start()
            stderrThread.start()

            val finished = process.waitFor(8, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return "ERR:TIMEOUT"
            }
            stdoutThread.join(1000)
            stderrThread.join(1000)

            val code = process.exitValue()
            if (code == 0) {
                out.toString().trim()
            } else {
                val msg = err.toString().trim().ifEmpty { out.toString().trim() }
                "ERR:$code:$msg"
            }
        } catch (t: Throwable) {
            "ERR:-1:${t.message ?: t.javaClass.simpleName}"
        } finally {
            runCatching { process.destroy() }
        }
    }
}
