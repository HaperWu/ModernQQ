package io.github.haperwu.modernqq.xposed

import android.content.Context
import android.util.Log
import io.github.haperwu.modernqq.AppEnvironment
import io.github.haperwu.modernqq.data.model.CustomEmoji
import io.github.haperwu.modernqq.data.model.StickerPack
import io.github.haperwu.modernqq.data.repository.KEY_ENABLE_EXTERNAL_STICKERS
import io.github.haperwu.modernqq.data.sticker.CustomStickerLibrary
import io.github.haperwu.modernqq.data.sticker.CustomStickerMeta
import io.github.haperwu.modernqq.data.sticker.LegacyImportResult
import io.github.haperwu.modernqq.data.sticker.LegacyStickerImporter
import io.github.haperwu.modernqq.data.sticker.StickerDisplayPrefs
import io.github.haperwu.modernqq.data.sticker.StickerFiles
import java.io.File

/**
 * 表情包领域模块：
 *
 * - **自定义表情包**：目录 `Android/data/com.tencent.mobileqq/files/ModernQQ/表情包/`
 *   下每个子文件夹为一个表情包，
 *   由 [CustomStickerLibrary] 扫描/读取/校验；发送走 QQ 图片表情（picSubType=1）。
 * - **QQ 贴纸消息渲染辅助**：收到 QQ 原生 MarketFace 表情消息时，仍需要复用 QQ 已下载的
 *   包内表情本地路径 [findLocalEmojiPath] 与 CDN 明文兜底 [downloadEmojiByHttp]
 *   （供 QqBridge.resolveMarketFaceImage 使用）。
 */
internal object StickerPacks {

    private const val TAG = "ModernQQ"

    private val custom = CustomStickerLibrary(
        enabled = { isCustomStickersEnabled() },
        diag = { DiagLog.record(null, it) },
    )

    private fun isCustomStickersEnabled(): Boolean = runCatching {
        AppEnvironment.context
            .getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLE_EXTERNAL_STICKERS, true)
    }.getOrDefault(true)

    // ---------------------------------------------------------------------
    // 自定义表情包对外接口
    // ---------------------------------------------------------------------

    /** 自定义表情包列表（会顺带确保根目录存在）。 */
    fun loadPacks(): List<StickerPack> {
        if (!QqBridge.isHost) return emptyList()
        runCatching { custom.ensureDirectories() }
            .onFailure { Log.w(TAG, "customSticker: ensure dirs failed ${it.message}") }
        return custom.packs()
    }

    fun loadPackEmojis(packId: String): List<CustomEmoji>? {
        if (!QqBridge.isHost || !custom.isCustomPackId(packId)) return null
        val base = custom.loadEmojis(packId) ?: return null
        val display = StickerDisplayPrefs.load()
        val pinnedIds = if (display.pinEmojis) CustomStickerMeta.pinnedIds(packId) else emptySet()
        val decorated = base.map { emoji ->
            emoji.copy(
                pinned = display.pinEmojis && emoji.id in pinnedIds,
                useCount = if (display.sortByUsage) {
                    CustomStickerMeta.useCount(packId, emoji.id)
                } else {
                    0
                },
            )
        }
        // sortedWith 是稳定排序：置顶在前，其次按使用次数（开启时）降序，其余保持文件名自然顺序。
        return decorated.sortedWith(
            compareByDescending<CustomEmoji> { it.pinned }
                .thenByDescending { if (display.sortByUsage) it.useCount else 0 },
        )
    }

    fun send(chatId: String, packId: String, eId: String): Boolean {
        if (!QqBridge.isHost || chatId.isBlank() || packId.isBlank() || eId.isBlank()) return false
        if (!custom.isCustomPackId(packId)) return false
        val file = custom.resolveSendFile(packId, eId)
        if (file == null) {
            Log.w(TAG, "customSticker: send file missing pack=$packId eId=$eId")
            DiagLog.record(null, "customSticker: send file missing chat=$chatId pack=$packId eId=$eId")
            return false
        }
        val ok = QqBridge.sendCustomEmojiMessage(chatId, file.absolutePath)
        Log.i(TAG, "customSticker: send chat=$chatId pack=$packId file=${file.name} ok=$ok")
        if (ok) {
            runCatching { CustomStickerMeta.recordUse(packId, eId) }
        } else {
            DiagLog.record(
                null,
                "customSticker: send failed chat=$chatId pack=$packId eId=$eId file=${file.name}",
            )
        }
        return ok
    }

    /** 包内表情的本地文件路径（聊天页发送前做本地回显用）；非法包/文件返回 null。 */
    fun localFilePath(packId: String, eId: String): String? {
        if (!custom.isCustomPackId(packId)) return null
        return custom.resolveSendFile(packId, eId)?.absolutePath
    }

    /** 切换包内表情的置顶状态；非法包/文件返回 null。 */
    fun togglePinned(packId: String, eId: String): Boolean? {
        if (!QqBridge.isHost || !custom.isCustomPackId(packId)) return null
        if (custom.resolveSendFile(packId, eId) == null) return null
        val state = runCatching { CustomStickerMeta.togglePinned(packId, eId) }.getOrNull()
        Log.i(TAG, "customSticker: pin pack=$packId eId=$eId pinned=$state")
        return state
    }

    /** 设置页 / 空状态展示用：自定义表情包根目录路径。 */
    fun rootPath(): String = custom.rootPath()

    /**
     * 把旧版 QA 本地表情包 / Telegram Stickers 导出目录复制到自定义表情包目录（不删除源文件）。
     * 只能在宿主（QQ）进程调用；独立 App 进程返回 NOT_HOST。
     */
    fun importLegacyPacks(): LegacyImportResult {
        if (!QqBridge.isHost) {
            return LegacyImportResult(LegacyImportResult.Status.NOT_HOST)
        }
        val result = runCatching {
            LegacyStickerImporter.run(custom.rootDir()) { line -> DiagLog.record(null, line) }
        }.getOrElse { t ->
            Log.w(TAG, "stickerImport: error ${t.javaClass.simpleName} ${t.message}")
            DiagLog.record(null, "stickerImport: error ${t.javaClass.simpleName} ${t.message}")
            LegacyImportResult(LegacyImportResult.Status.WRITE_FAILED)
        }
        DiagLog.record(
            null,
            "stickerImport: result status=${result.status} sources=${result.sourcesFound} " +
                "packs=${result.packs} files=${result.files} skipped=${result.skipped}",
        )
        return result
    }

    /**
     * 设置页预建自定义表情包根目录，返回已就绪路径。
     *
     * 根目录在 QQ 的专属目录下：只有宿主（QQ）进程能直接创建；独立 App 进程里调用会
     * 返回空列表，实际目录会在 QQ 中首次使用表情面板时自动创建。
     */
    fun ensureDirs(): List<String> = custom.ensureDirectories()

    // ---------------------------------------------------------------------
    // QQ 原生贴纸消息（MarketFace）渲染辅助
    // ---------------------------------------------------------------------

    @Volatile
    private var baseLogged = false

    @Volatile
    private var candidateLogCount = 0

    /** QQ 表情包本地目录基址（AppConstants.SDCARD_EMOTICON_SAVE，VFS 私有路径）。 */
    private fun emoticonSaveBaseDir(): String? = runCatching {
        val cl = QqBridge.hostClassLoader() ?: return@runCatching null
        Class.forName("com.tencent.mobileqq.app.AppConstants", false, cl)
            .getField("SDCARD_EMOTICON_SAVE").get(null) as? String
    }.getOrNull()?.takeIf { it.isNotBlank() }?.also { base ->
        if (!baseLogged) {
            baseLogged = true
            Log.i(TAG, "stickerPack: base=$base exists=${File(base).isDirectory}")
        }
    }

    private fun stickerCacheDir(): File? {
        val context = runCatching { AppEnvironment.context }.getOrNull() ?: return null
        return File(context.cacheDir, "sticker_pack").apply { mkdirs() }
    }

    /**
     * 查找 QQ 已下载的包内表情本地图片（MarketFaceConstants 约定）：
     * `<SDCARD_EMOTICON_SAVE><epId>/` 下优先明文预览 `<eId>_thu.png`/`<eId>_aio.png`，
     * 其次 `<eId>.png/.gif/.webp`；`<eId>`/`<eId>_apng` 可能是加密数据/zip，仅内容确为图片才用。
     */
    internal fun findLocalEmojiPath(packId: String, eId: String): String? {
        if (packId.isBlank() || eId.isBlank()) return null
        val base = emoticonSaveBaseDir() ?: return null
        val dir = File(base, packId)
        if (!dir.isDirectory) {
            if (candidateLogCount < 8) {
                candidateLogCount++
                Log.i(TAG, "stickerPack: candidates pack=$packId dir=$dir exists=false")
            }
            return null
        }
        val names = listOf(
            "${eId}_thu.png",
            "${eId}_aio.png",
            "$eId.png",
            "$eId.gif",
            "$eId.webp",
            "${eId}_apng",
            eId,
        )
        for (name in names) {
            val file = File(dir, name)
            if (file.isFile && file.length() > 0L && StickerFiles.isImageContent(file.absolutePath)) {
                Log.i(
                    TAG,
                    "stickerPack: local hit pack=$packId eId=$eId name=$name size=${file.length()}",
                )
                return file.absolutePath
            }
        }
        val fallback = dir.listFiles().orEmpty()
            .filter { it.isFile && it.name.startsWith(eId) && it.length() > 0L }
            .firstOrNull { StickerFiles.isImageContent(it.absolutePath) }
            ?.absolutePath
        if (fallback != null) {
            Log.i(TAG, "stickerPack: local hit(prefix) pack=$packId eId=$eId path=$fallback")
            return fallback
        }
        if (candidateLogCount < 8) {
            candidateLogCount++
            val existing = names.map { File(dir, it) }
                .filter { it.isFile }
                .map { "${it.name}:${it.length()}:${StickerFiles.isImageContent(it.absolutePath)}" }
            Log.i(
                TAG,
                "stickerPack: candidates pack=$packId eId=$eId dir=${dir.absolutePath} " +
                    "files=${existing.take(6)}",
            )
        }
        return null
    }

    /** HTTP 兜底下载包内表情（QQ CDN 规则）；成功返回本地路径。 */
    internal fun downloadEmojiByHttp(packId: String, eId: String, width: Int, height: Int): String? {
        val dir = stickerCacheDir() ?: return null
        val sub = eId.take(2)
        val candidates = ArrayList<Triple<String, String, String>>() // url, suffix, ext
        candidates += Triple(
            "https://i.gtimg.cn/club/item/parcel/item/$sub/$eId/126x126.png",
            "preview",
            "png",
        )
        if (width > 0 && height > 0) {
            candidates += Triple(
                "https://i.gtimg.cn/club/item/parcel/item/$sub/$eId/${width}x${height}.png",
                "aio",
                "png",
            )
        }
        candidates += Triple(
            "https://i.gtimg.cn/qqshow/admindata/comdata/vipSmallEmoji_item_$packId/$eId.gif",
            "smallgif",
            "gif",
        )
        candidates += Triple(
            "https://i.gtimg.cn/qqshow/admindata/comdata/vipSmallEmoji_item_$packId/$eId.png",
            "smallpng",
            "png",
        )
        for ((url, suffix, ext) in candidates) {
            val target = File(dir, "${packId}_${eId}_$suffix.$ext")
            if (StickerFiles.isImageContent(target.absolutePath)) return target.absolutePath
            if (StickerFiles.fetchImage(url, target, "emoji")) {
                Log.i(TAG, "stickerPack: emoji image ok pack=$packId eId=$eId path=${target.absolutePath}")
                return target.absolutePath
            }
        }
        return null
    }
}
