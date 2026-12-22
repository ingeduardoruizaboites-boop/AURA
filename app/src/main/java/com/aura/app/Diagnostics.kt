package com.aura.app

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Diagnostics {

    private val lock = Any()
    private var logFile: File? = null
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    private val fileFmt = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US)

    fun init(context: Context) {
        synchronized(lock) {
            if (logFile != null) return
            try {
                val dir = context.applicationContext.getExternalFilesDir("diagnostics")
                if (dir == null) return
                if (!dir.exists()) dir.mkdirs()
                val name = "session-${fileFmt.format(Date())}.log"
                logFile = File(dir, name)
            } catch (t: Throwable) {
                logFile = null
            }
        }
    }

    fun log(event: String, vararg pairs: Pair<String, Any?>) {
        synchronized(lock) {
            val file = logFile ?: return
            try {
                val sb = StringBuilder()
                sb.append("[").append(timeFmt.format(Date())).append("] ")
                sb.append(event)
                if (pairs.isNotEmpty()) {
                    sb.append(" |")
                    for ((k, v) in pairs) {
                        sb.append(" ").append(k).append("=").append(v ?: "null")
                    }
                }
                sb.append("\n")
                file.appendText(sb.toString())
            } catch (t: Throwable) {
                // silencio: el log no debe romper la app
            }
        }
    }

    fun logSessionStart(context: Context) {
        log(
            "SESSION_START",
            "device" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "android" to Build.VERSION.RELEASE,
            "api" to Build.VERSION.SDK_INT,
            "app" to appVersion(context),
        )
    }

    private fun appVersion(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
        } catch (t: Throwable) {
            "unknown"
        }
    }
}
