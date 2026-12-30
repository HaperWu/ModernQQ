package io.github.haperwu.modernqq.data.sticker

import android.util.Log
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** 可直接展示的静态表情图片类型（按文件头识别，不信任扩展名）。 */
internal enum class StickerImageKind(val ext: String) {
    PNG("png"),
    JPG("jpg"),
    GIF("gif"),
    WEBP("webp"),
}

/**
 * 表情图片的通用文件工具：
 * - 按文件头判断真实图片类型（QA 本地表情包文件名常为无扩展名 MD5，TG 导出可能截断）；
 * - HTTP 下载并校验结果确实是图片。
 */
internal object StickerFiles {

    private const val TAG = "ModernQQ"
    private val PNG_MAGIC = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
    )

    fun kindOf(file: File): StickerImageKind? {
        if (!file.isFile || file.length() < 12L) return null
        return runCatching {
            file.inputStream().use { input ->
                val head = ByteArray(12)
                if (input.read(head) < 12) return@use null
                when {
                    head.copyOfRange(0, 8).contentEquals(PNG_MAGIC) -> StickerImageKind.PNG
                    head[0] == 0xFF.toByte() && head[1] == 0xD8.toByte() &&
                        head[2] == 0xFF.toByte() -> StickerImageKind.JPG
                    head.ascii(0, 6) == "GIF87a" || head.ascii(0, 6) == "GIF89a" ->
                        StickerImageKind.GIF
                    head.ascii(0, 4) == "RIFF" && head.ascii(8, 4) == "WEBP" ->
                        StickerImageKind.WEBP
                    else -> null
                }
            }
        }.getOrNull()
    }

    fun isImageContent(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        val file = File(path)
        if (!file.isFile || file.length() <= 0L) return false
        return kindOf(file) != null
    }

    /**
     * HTTP 下载图片到 [target]（先写 `.tmp` 再原子改名），成功且内容为图片返回 true。
     * 日志格式沿用 `stickerPack: http <label> ...` 方便对照诊断文件。
     */
    fun fetchImage(
        url: String,
        target: File,
        label: String,
        connectTimeoutMs: Int = 2_500,
        readTimeoutMs: Int = 4_000,
    ): Boolean = runCatching {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = connectTimeoutMs
        connection.readTimeout = readTimeoutMs
        connection.instanceFollowRedirects = true
        connection.setRequestProperty(
            "User-Agent",
            "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Version/4.0 Chrome/126.0 Mobile Safari/537.36",
        )
        val status = connection.responseCode
        if (status !in 200..299) {
            Log.i(TAG, "stickerPack: http $label url=$url status=$status bytes=0")
            connection.disconnect()
            return@runCatching false
        }
        val tmp = File(target.parentFile, target.name + ".tmp")
        var bytes = 0L
        connection.inputStream.use { input ->
            tmp.outputStream().use { output -> bytes = input.copyTo(output) }
        }
        connection.disconnect()
        Log.i(TAG, "stickerPack: http $label url=$url status=$status bytes=$bytes")
        if (bytes > 0L && tmp.isFile) {
            if (target.exists()) target.delete()
            tmp.renameTo(target)
        } else {
            tmp.delete()
        }
        isImageContent(target.absolutePath)
    }.getOrElse { t ->
        Log.w(
            TAG,
            "stickerPack: http $label failed url=$url: " +
                "${t.javaClass.simpleName} ${t.message}",
        )
        false
    }

    private fun ByteArray.ascii(offset: Int, length: Int): String =
        String(this, offset, length, Charsets.US_ASCII)
}
