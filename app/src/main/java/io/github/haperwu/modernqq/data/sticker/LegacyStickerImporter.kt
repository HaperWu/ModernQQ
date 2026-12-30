package io.github.haperwu.modernqq.data.sticker

import android.util.Log
import io.github.haperwu.modernqq.AppEnvironment
import org.json.JSONObject
import java.io.File
import java.util.Locale

/** 旧版 QA 生态表情包一次性导入的结果。 */
internal data class LegacyImportResult(
    val status: Status,
    val sourcesFound: Int = 0,
    val packs: Int = 0,
    val files: Int = 0,
    val skipped: Int = 0,
) {
    enum class Status {
        DONE,
        NO_SOURCE,
        NOT_HOST,
        WRITE_FAILED,
    }
}

/**
 * 把旧版 QA 生态的表情包复制到自定义表情包目录（不删除源文件）：
 *
 * 1. QAuxiliary「本地表情包」：`<QQ 外部文件目录>/.tool/本地表情包/`
 *    - 有 `set.json` 时按其中的 `paths[].Name / storePath / coverName` 解析每个包；
 *    - 没有 `set.json`（或其中没有有效包）时，把每个子文件夹当作一个包；
 *    - 根目录直接放着的图片会归到「本地表情包」。
 * 2. QAuxiliary Telegram Stickers 导出目录：`<QQ 外部媒体目录>/TGStickersExported/v1/`
 *    - 每个子文件夹一个包，`__cover__.*` 复制为 `cover.*`，同名 high/low 只取一张。
 *
 * 目标文件按真实内容补全扩展名（QA 本地表情包常是无扩展名 MD5 文件），已存在且大小相同的
 * 文件会被跳过，因此可以重复点击导入而不产生重复副本。
 */
internal object LegacyStickerImporter {

    private const val TAG = "ModernQQ"
    private const val QQ_PACKAGE = "com.tencent.mobileqq"
    private const val QA_LOCAL_DIR = ".tool/本地表情包"
    private const val TG_EXPORT_DIR = "TGStickersExported/v1"
    private const val MAX_NAME_LENGTH = 60

    private val KNOWN_IMAGE_EXTS = listOf(".png", ".jpg", ".jpeg", ".gif", ".webp")

    private data class SourcePack(
        val name: String,
        val dir: File,
        val coverName: String = "",
        val tg: Boolean = false,
    )

    fun run(targetRoot: File, diag: (String) -> Unit = {}): LegacyImportResult {
        val ctx = runCatching { AppEnvironment.context }.getOrNull()
            ?: return LegacyImportResult(LegacyImportResult.Status.NOT_HOST)
        // 独立 App 进程没有 QQ 目录的访问权（Android 11+ scoped storage），只能宿主内导入。
        if (runCatching { ctx.packageName }.getOrNull() != QQ_PACKAGE) {
            return LegacyImportResult(LegacyImportResult.Status.NOT_HOST)
        }

        val sources = ArrayList<SourcePack>()
        val filesDir = runCatching { ctx.getExternalFilesDir(null) }.getOrNull() ?: File(
            "/storage/emulated/0/Android/data/$QQ_PACKAGE/files",
        )
        val qaRoot = File(filesDir, QA_LOCAL_DIR)
        if (qaRoot.isDirectory) collectQaPacks(qaRoot, sources)

        val mediaDirs = runCatching { ctx.getExternalMediaDirs() }.getOrNull().orEmpty()
            .filterNotNull()
            .map { File(it, TG_EXPORT_DIR) } +
            listOf(File("/storage/emulated/0/Android/media/$QQ_PACKAGE/$TG_EXPORT_DIR"))
        for (tgRoot in mediaDirs.distinctBy { it.absolutePath }) {
            if (tgRoot.isDirectory) collectTgPacks(tgRoot, sources)
        }

        val unique = sources
            .filter { hasImageFiles(it.dir) }
            .distinctBy { pack ->
                runCatching { pack.dir.canonicalPath }.getOrDefault(pack.dir.absolutePath)
            }
        diag(
            "stickerImport: scan qaRoot=${qaRoot.absolutePath} exists=${qaRoot.isDirectory} " +
                "tgDirs=${mediaDirs.joinToString(",") { "${it.absolutePath}:${it.isDirectory}" }} " +
                "enabled=${unique.isNotEmpty()} sources=${unique.joinToString(",") { "${it.name}@${it.dir.absolutePath}" }}",
        )
        if (unique.isEmpty()) {
            return LegacyImportResult(LegacyImportResult.Status.NO_SOURCE)
        }

        val rootReady = runCatching { targetRoot.exists() || targetRoot.mkdirs() }
            .getOrDefault(false) && targetRoot.isDirectory
        if (!rootReady) {
            Log.w(TAG, "stickerImport: target root not writable path=${targetRoot.absolutePath}")
            return LegacyImportResult(
                status = LegacyImportResult.Status.WRITE_FAILED,
                sourcesFound = unique.size,
            )
        }

        var packs = 0
        var files = 0
        var skipped = 0
        var failed = 0
        for (source in unique) {
            val targetDir = File(targetRoot, sanitizePackName(source.name))
            val packResult = copyPack(source, targetDir)
            files += packResult.copied
            skipped += packResult.skipped
            failed += packResult.failed
            if (packResult.copied > 0) packs++
        }
        Log.i(
            TAG,
            "stickerImport: done sources=${unique.size} packs=$packs files=$files " +
                "skipped=$skipped failed=$failed",
        )
        val status = if (files == 0 && skipped == 0 && failed > 0) {
            LegacyImportResult.Status.WRITE_FAILED
        } else {
            LegacyImportResult.Status.DONE
        }
        return LegacyImportResult(
            status = status,
            sourcesFound = unique.size,
            packs = packs,
            files = files,
            skipped = skipped,
        )
    }

    // ---------------------------------------------------------------------
    // 收集旧包
    // ---------------------------------------------------------------------

    private fun collectQaPacks(root: File, out: MutableList<SourcePack>) {
        val setJson = File(root, "set.json")
        var parsed = 0
        if (setJson.isFile && setJson.length() > 0L) {
            runCatching {
                val text = setJson.readText().trim().removePrefix("\uFEFF")
                val paths = JSONObject(text).optJSONArray("paths")
                for (i in 0 until (paths?.length() ?: 0)) {
                    val obj = paths?.optJSONObject(i) ?: continue
                    val store = obj.optString("storePath").trim()
                    if (!isSafeSegment(store)) continue
                    val dir = File(root, store)
                    if (!dir.isDirectory) continue
                    val name = obj.optString("Name").trim().ifBlank {
                        if (store == "local") "本地表情包" else store
                    }
                    val cover = obj.optString("coverName").trim()
                    out.add(SourcePack(name = name, dir = dir, coverName = cover))
                    parsed++
                }
            }.onFailure {
                Log.w(TAG, "stickerImport: set.json parse failed ${it.message}")
            }
        }
        if (parsed == 0) {
            root.listFiles().orEmpty()
                .filter { it.isDirectory && !it.name.startsWith(".") }
                .sortedBy { it.name.lowercase(Locale.ROOT) }
                .forEach { dir ->
                    val name = if (dir.name == "local") "本地表情包" else dir.name
                    out.add(SourcePack(name = name, dir = dir))
                }
        }
        // 根目录直接放的图片（没有走 set.json 子目录时）归到「本地表情包」。
        if (directImageFiles(root).isNotEmpty()) {
            out.add(SourcePack(name = "本地表情包", dir = root))
        }
    }

    private fun collectTgPacks(root: File, out: MutableList<SourcePack>) {
        root.listFiles().orEmpty()
            .filter { it.isDirectory && !it.name.startsWith(".") }
            .sortedBy { it.name.lowercase(Locale.ROOT) }
            .forEach { dir ->
                out.add(SourcePack(name = dir.name, dir = dir, tg = true))
            }
    }

    private fun hasImageFiles(dir: File): Boolean =
        dir.listFiles().orEmpty().any { it.isFile && it.length() > 0L && StickerFiles.kindOf(it) != null }

    private fun directImageFiles(dir: File): List<File> =
        dir.listFiles().orEmpty()
            .filter { it.isFile && it.length() > 0L && StickerFiles.kindOf(it) != null }

    // ---------------------------------------------------------------------
    // 复制单个包
    // ---------------------------------------------------------------------

    private data class CopyStats(val copied: Int = 0, val skipped: Int = 0, val failed: Int = 0)

    private fun copyPack(source: SourcePack, targetDir: File): CopyStats {
        val files = sourceFiles(source)
        if (files.isEmpty()) return CopyStats()
        var copied = 0
        var skipped = 0
        var failed = 0
        for (file in files) {
            val kind = StickerFiles.kindOf(file) ?: continue
            val isCover = isCoverFile(source, file)
            val baseName = if (isCover) "cover" else stemWithRealExt(file.name, kind.ext)
            val target = resolveTargetFile(targetDir, baseName, file)
            if (target == null) {
                skipped++
                continue
            }
            if (copyFile(file, target)) copied++ else failed++
        }
        return CopyStats(copied = copied, skipped = skipped, failed = failed)
    }

    private fun sourceFiles(source: SourcePack): List<File> {
        val all = directImageFiles(source.dir)
        if (!source.tg) return all.sortedWith { a, b -> naturalCompare(a.name, b.name) }
        // TG 导出：跳过 __cover__ 之外，同 id 的 high/low 只保留一张（与旧版展示规则一致）。
        val highBases = all.filter { it.name.endsWith("_high${extOf(it.name)}", ignoreCase = true) }
            .map { baseIdOf(it.name) }
            .toSet()
        return all.filter { file ->
            if (!file.name.endsWith("_low${extOf(file.name)}", ignoreCase = true)) return@filter true
            baseIdOf(file.name) !in highBases
        }.sortedWith { a, b -> naturalCompare(a.name, b.name) }
    }

    private fun isCoverFile(source: SourcePack, file: File): Boolean {
        if (source.tg && file.name.startsWith("__cover__.")) return true
        return source.coverName.isNotEmpty() && file.name == source.coverName
    }

    /**
     * 目标文件：已存在且大小一致 → 视为已导入返回 null；同名但大小不同 → 追加 -1/-2 避免覆盖。
     */
    private fun resolveTargetFile(targetDir: File, baseName: String, source: File): File? {
        val ready = runCatching { targetDir.exists() || targetDir.mkdirs() }
            .getOrDefault(false) && targetDir.isDirectory
        if (!ready) return File(targetDir, baseName) // 让后续 copyFile 记为失败
        val first = File(targetDir, baseName)
        if (!first.exists()) return first
        if (first.isFile && first.length() == source.length()) return null
        val dot = baseName.lastIndexOf('.')
        val stem = if (dot > 0) baseName.substring(0, dot) else baseName
        val ext = if (dot > 0) baseName.substring(dot) else ""
        for (i in 1..999) {
            val candidate = File(targetDir, "$stem-$i$ext")
            if (!candidate.exists()) return candidate
            if (candidate.isFile && candidate.length() == source.length()) return null
        }
        return null
    }

    private fun copyFile(source: File, target: File): Boolean = runCatching {
        val dir = target.parentFile ?: return false
        if (!dir.exists() && !dir.mkdirs()) return false
        val tmp = File(dir, target.name + ".tmp")
        source.inputStream().use { input ->
            tmp.outputStream().use { output -> input.copyTo(output) }
        }
        if (tmp.length() <= 0L) {
            runCatching { tmp.delete() }
            return false
        }
        if (target.exists()) runCatching { target.delete() }
        val moved = runCatching { tmp.renameTo(target) }.getOrDefault(false)
        if (!moved) {
            // 少数文件系统 rename 拒绝覆盖或跨目录失败：退回复制后删临时文件。
            val fallback = runCatching {
                source.inputStream().use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
                target.length() > 0L
            }.getOrDefault(false)
            runCatching { tmp.delete() }
            fallback
        } else {
            target.isFile && target.length() > 0L
        }
    }.getOrElse { t ->
        Log.w(TAG, "stickerImport: copy failed ${source.name} -> ${target.absolutePath}: ${t.message}")
        false
    }

    // ---------------------------------------------------------------------
    // 命名处理
    // ---------------------------------------------------------------------

    private fun sanitizePackName(raw: String): String {
        val cleaned = raw.trim()
            .map { ch -> if (ch.code < 0x20 || ch in "/\\:*?\"<>|") '_' else ch }
            .joinToString("")
            .trim()
            .trim('.')
            .take(MAX_NAME_LENGTH)
        return cleaned.ifBlank { "表情包" }
    }

    private fun isSafeSegment(name: String): Boolean =
        name.isNotBlank() && name != "." && name != ".." &&
            !name.contains('/') && !name.contains('\\')

    private fun extOf(name: String): String =
        KNOWN_IMAGE_EXTS.firstOrNull { name.lowercase(Locale.ROOT).endsWith(it) }.orEmpty()

    private fun baseIdOf(name: String): String {
        val lower = name.lowercase(Locale.ROOT)
        val ext = extOf(name)
        val withoutExt = if (ext.isNotEmpty()) lower.dropLast(ext.length) else lower
        return withoutExt.removeSuffix("_high").removeSuffix("_low")
    }

    /** 按真实内容补全/纠正扩展名（无扩展名的 MD5 文件 → `md5.png`）。 */
    private fun stemWithRealExt(name: String, realExt: String): String {
        val lower = name.lowercase(Locale.ROOT)
        val existing = KNOWN_IMAGE_EXTS.firstOrNull { lower.endsWith(it) }
        val stem = if (existing != null) name.dropLast(existing.length) else name
        return "$stem.$realExt"
    }

    private fun naturalCompare(a: String, b: String): Int {
        val sa = a.lowercase(Locale.ROOT)
        val sb = b.lowercase(Locale.ROOT)
        var ia = 0
        var ib = 0
        while (ia < sa.length && ib < sb.length) {
            val ca = sa[ia]
            val cb = sb[ib]
            if (ca.isDigit() && cb.isDigit()) {
                var ea = ia
                while (ea < sa.length && sa[ea].isDigit()) ea++
                var eb = ib
                while (eb < sb.length && sb[eb].isDigit()) eb++
                val na = sa.substring(ia, ea).trimStart('0')
                val nb = sb.substring(ib, eb).trimStart('0')
                val numeric = if (na.length != nb.length) na.length - nb.length else na.compareTo(nb)
                if (numeric != 0) return numeric
                ia = ea
                ib = eb
            } else {
                if (ca != cb) return ca.compareTo(cb)
                ia++
                ib++
            }
        }
        return (sa.length - ia) - (sb.length - ib)
    }
}
