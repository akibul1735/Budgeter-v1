package com.example.util

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CrashLogEntry(
    val id: String,
    val timestampMs: Long,
    val type: String,
    val threadName: String,
    val exceptionClass: String,
    val message: String,
    val stackTrace: String,
    val activeScreen: String,
    val appVersionName: String,
    val appVersionCode: Int,
    val androidVersion: String,
    val deviceModel: String
)

object CrashLogger {
    private const val TAG = "BudgeterCrashLogger"
    private const val LOG_FILE_NAME = "budgeter_crash_logs.json"
    private const val MAX_LOGS = 25

    private val lock = Any()

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var activeScreen: String = "STARTUP"

    @Volatile
    private var installed: Boolean = false

    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    private val _logCount = MutableStateFlow(0)
    val logCount: StateFlow<Int> = _logCount.asStateFlow()

    fun install(context: Context) {
        synchronized(lock) {
            appContext = context.applicationContext
            _logCount.value = readEntriesLocked(context.applicationContext).size
            if (installed) return

            val currentDefault = Thread.getDefaultUncaughtExceptionHandler()
            if (currentDefault !is BudgeterExceptionHandler) {
                previousHandler = currentDefault
                Thread.setDefaultUncaughtExceptionHandler(BudgeterExceptionHandler())
            }
            installed = true
        }
    }

    fun setActiveScreen(screenName: String) {
        if (screenName.isNotBlank()) {
            activeScreen = screenName
        }
    }

    fun getActiveScreen(): String = activeScreen

    fun recordFatal(thread: Thread, throwable: Throwable, context: Context? = appContext) {
        val ctx = context ?: appContext ?: return
        recordEntry(
            context = ctx,
            type = "FATAL",
            threadName = thread.name,
            throwable = throwable,
            customMessage = null
        )
    }

    fun recordNonFatal(
        tag: String,
        message: String,
        throwable: Throwable? = null,
        context: Context? = appContext
    ) {
        val ctx = context ?: appContext ?: return
        recordEntry(
            context = ctx,
            type = "NON_FATAL",
            threadName = "${Thread.currentThread().name} [$tag]",
            throwable = throwable,
            customMessage = message
        )
    }

    fun getLogs(context: Context? = appContext): List<CrashLogEntry> {
        val ctx = context ?: appContext ?: return emptyList()
        synchronized(lock) {
            val entries = readEntriesLocked(ctx)
            _logCount.value = entries.size
            return entries
        }
    }

    fun deleteLog(id: String, context: Context? = appContext) {
        val ctx = context ?: appContext ?: return
        synchronized(lock) {
            val updated = readEntriesLocked(ctx).filterNot { it.id == id }
            writeEntriesLocked(ctx, updated)
            _logCount.value = updated.size
        }
    }

    fun clearLogs(context: Context? = appContext) {
        val ctx = context ?: appContext ?: return
        synchronized(lock) {
            try {
                getLogFile(ctx).delete()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete crash log file: ${e.message}")
            }
            _logCount.value = 0
        }
    }

    fun formatTimestamp(timestampMs: Long): String {
        return try {
            SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.US).format(Date(timestampMs))
        } catch (_: Exception) {
            timestampMs.toString()
        }
    }

    fun formatEntryReport(entry: CrashLogEntry): String {
        return buildString {
            appendLine("=== Budgeter Crash Report [${entry.type}] ===")
            appendLine("Time: ${formatTimestamp(entry.timestampMs)}")
            appendLine("Active Tab/Screen: ${entry.activeScreen}")
            appendLine("App Version: ${entry.appVersionName} (code ${entry.appVersionCode})")
            appendLine("Device: ${entry.deviceModel} | Android ${entry.androidVersion}")
            appendLine("Thread: ${entry.threadName}")
            appendLine("Exception: ${entry.exceptionClass}")
            if (entry.message.isNotBlank()) {
                appendLine("Message: ${entry.message}")
            }
            appendLine("--- Stack Trace ---")
            appendLine(entry.stackTrace.trimEnd())
        }
    }

    fun formatFullReport(entries: List<CrashLogEntry>): String {
        if (entries.isEmpty()) return "No crash logs recorded."
        return entries.joinToString("\n\n") { formatEntryReport(it) }
    }

    internal fun resetForTesting(context: Context? = null) {
        synchronized(lock) {
            context?.let {
                try {
                    getLogFile(it).delete()
                } catch (_: Exception) {
                }
            }
            activeScreen = "STARTUP"
            _logCount.value = 0
        }
    }

    private fun recordEntry(
        context: Context,
        type: String,
        threadName: String,
        throwable: Throwable?,
        customMessage: String?
    ) {
        synchronized(lock) {
            try {
                val rootCause = generateSequence(throwable) { it.cause }.lastOrNull() ?: throwable
                val exceptionClass = rootCause?.javaClass?.name
                    ?: throwable?.javaClass?.name
                    ?: "ReportedError"
                val message = listOfNotNull(
                    customMessage?.takeIf { it.isNotBlank() },
                    throwable?.localizedMessage?.takeIf { it.isNotBlank() },
                    rootCause?.localizedMessage?.takeIf { it.isNotBlank() && it != throwable?.localizedMessage }
                ).joinToString(" | ")

                val stackTrace = if (throwable != null) {
                    val sw = StringWriter()
                    PrintWriter(sw).use { pw -> throwable.printStackTrace(pw) }
                    sw.toString()
                } else {
                    customMessage ?: "No stack trace available"
                }

                val entry = CrashLogEntry(
                    id = UUID.randomUUID().toString(),
                    timestampMs = System.currentTimeMillis(),
                    type = type,
                    threadName = threadName,
                    exceptionClass = exceptionClass,
                    message = message,
                    stackTrace = stackTrace.take(24_000),
                    activeScreen = activeScreen,
                    appVersionName = BuildConfig.VERSION_NAME,
                    appVersionCode = BuildConfig.VERSION_CODE,
                    androidVersion = "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
                    deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
                )

                val existing = readEntriesLocked(context)
                val updated = (listOf(entry) + existing).take(MAX_LOGS)
                writeEntriesLocked(context, updated)
                _logCount.value = updated.size
            } catch (e: Exception) {
                Log.e(TAG, "Failed writing crash log: ${e.message}")
            }
        }
    }

    private fun getLogFile(context: Context): File = File(context.filesDir, LOG_FILE_NAME)

    private fun readEntriesLocked(context: Context): List<CrashLogEntry> {
        val file = getLogFile(context)
        if (!file.exists()) return emptyList()
        return try {
            val raw = file.readText()
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        CrashLogEntry(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            timestampMs = obj.optLong("timestampMs", 0L),
                            type = obj.optString("type", "FATAL"),
                            threadName = obj.optString("threadName", "main"),
                            exceptionClass = obj.optString("exceptionClass", "UnknownException"),
                            message = obj.optString("message", ""),
                            stackTrace = obj.optString("stackTrace", ""),
                            activeScreen = obj.optString("activeScreen", "UNKNOWN"),
                            appVersionName = obj.optString("appVersionName", ""),
                            appVersionCode = obj.optInt("appVersionCode", 0),
                            androidVersion = obj.optString("androidVersion", ""),
                            deviceModel = obj.optString("deviceModel", "")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Corrupt crash log file ignored: ${e.message}")
            emptyList()
        }
    }

    private fun writeEntriesLocked(context: Context, entries: List<CrashLogEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("timestampMs", entry.timestampMs)
                    put("type", entry.type)
                    put("threadName", entry.threadName)
                    put("exceptionClass", entry.exceptionClass)
                    put("message", entry.message)
                    put("stackTrace", entry.stackTrace)
                    put("activeScreen", entry.activeScreen)
                    put("appVersionName", entry.appVersionName)
                    put("appVersionCode", entry.appVersionCode)
                    put("androidVersion", entry.androidVersion)
                    put("deviceModel", entry.deviceModel)
                }
            )
        }
        val targetFile = getLogFile(context)
        targetFile.parentFile?.mkdirs()
        targetFile.writeText(arr.toString())
    }

    private class BudgeterExceptionHandler : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, throwable: Throwable) {
            try {
                recordFatal(thread, throwable)
            } catch (_: Throwable) {
            } finally {
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }
}
