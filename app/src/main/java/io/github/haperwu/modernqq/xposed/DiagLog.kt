package io.github.haperwu.modernqq.xposed

import android.app.Activity
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * 轻量诊断日志：把模块挂载/失效相关的关键事件同时写到文件，方便用户直接取文件反馈。
 *
 * 落盘位置（QQ 的外部文件目录，通常为
 * `/storage/emulated/0/Android/data/com.tencent.mobileqq/files/modernqq-diag.log`），
 * 超过 128KB 自动轮转一份 `.old`，避免无限增长。所有写操作在后台单线程执行，失败全部吞掉。
 */
internal object DiagLog {

    private const val FILE_NAME = "modernqq-diag.log"
    private const val MAX_BYTES = 512L * 1024L

    private val timeFormat = ThreadLocal.withInitial {
        SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)
    }

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "modernqq-diag").apply { isDaemon = true }
    }

    @Volatile
    private var logDir: File? = null

    /** 记录一条诊断事件；[activity] 用来定位可写目录。 */
    fun record(activity: Activity?, event: String) {
        val line = "${timeFormat.get()!!.format(Date())} ${event.take(8000)}"
        Log.i("ModernQQ", "diag: $event")
        val dir = logDir ?: runCatching { activity?.getExternalFilesDir(null) }.getOrNull()
            ?: runCatching { activity?.filesDir }.getOrNull()
        if (dir != null && logDir == null) logDir = dir
        if (dir == null) return
        runCatching {
            executor.execute {
                runCatching {
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, FILE_NAME)
                    if (file.length() > MAX_BYTES) {
                        val old = File(dir, "$FILE_NAME.old")
                        if (old.exists()) old.delete()
                        file.renameTo(old)
                    }
                    file.appendText(line + "\n")
                }
            }
        }
    }

    /** 记录异常（含堆栈前几行，避免过长）。 */
    fun recordError(activity: Activity?, event: String, error: Throwable) {
        val detail = buildString {
            append(event)
            append(": ")
            append(error.javaClass.name)
            append(": ")
            append(error.message)
            append('\n')
            append(error.stackTrace.take(12).joinToString("\n") { "  at $it" })
        }
        record(activity, detail)
    }
}
