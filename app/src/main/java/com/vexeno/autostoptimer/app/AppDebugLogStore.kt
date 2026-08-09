package com.vexeno.autostoptimer.app

import android.content.Context
import com.vexeno.autostoptimer.BuildConfig
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppDebugLogStore(context: Context) {
    private val logFile = File(context.applicationContext.filesDir, LOG_FILE_NAME)
    private val formatter = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.getDefault())

    @Synchronized
    fun append(message: String) {
        if (!BuildConfig.DEBUG) return
        logFile.appendText("${formatNow()} $message\n")
    }

    @Synchronized
    fun appendThrowable(prefix: String, throwable: Throwable) {
        if (!BuildConfig.DEBUG) return
        val writer = StringWriter()
        throwable.printStackTrace(PrintWriter(writer))
        logFile.appendText("${formatNow()} $prefix\n${writer}\n")
    }

    @Synchronized
    fun readRecent(limit: Int = 80): List<String> {
        if (!logFile.exists()) {
            return emptyList()
        }
        return logFile.readLines().takeLast(limit)
    }

    private fun formatNow(): String = formatter.format(Date())

    companion object {
        private const val LOG_FILE_NAME = "app_debug.log"
    }
}
