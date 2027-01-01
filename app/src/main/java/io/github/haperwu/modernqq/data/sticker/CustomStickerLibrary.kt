package io.github.haperwu.modernqq.data.sticker

import android.os.Environment
import android.util.Log
import io.github.haperwu.modernqq.AppEnvironment
import io.github.haperwu.modernqq.data.model.CustomEmoji
import io.github.haperwu.modernqq.data.model.StickerPack
import java.io.File
import java.util.Locale

/**
 * 自定义表情包库（ModernQQ 自有格式，不依赖 QA / TGStickersExported）：
 *
 * ```
 * /storage/emulated/0/Android/data/com.tencent.mobileqq/files/ModernQQ/表情包/
 * ├── 熊猫头/            ← 一个子文件夹 = 一个表情包，文件夹名即表情包名
 * │   ├── 01.png
 * │   └── 02.gif
 * └── 猫猫/
 *     ├── cover.png      ← 可选封面，否则用包内第一张图
 *     └── 1.webp
 * ```
 *
 * 根目录位于 QQ 自己的应用专属目录（`Android/data/com.tencent.mobileqq/files`）下：
 * Android 11+ 的 scoped storage 不允许在公共存储根目录新建任意文件夹，但 QQ 进程读写
 * 自己的这个目录不需要任何存储权限（旧 QA 的本地表情包也在同一父目录下）。
 *
 * - 支持 png / jpg / jpeg / gif / webp（按文件头识别，坏文件自动忽略）；
 * - 包内图片按文件名自然排序（2 在 10 前面）；
 * - 包 id 为 `custom:<文件夹名>`，与 QQ 原生数字 epId 不会冲突；
 * - 该层只做文件扫描与路径安全校验，发送交给上层。
 */
internal class CustomStickerLibrary(
    private val enabled: () -> Boolean,
    private val diag: (String) -> Unit = {},
) {

    companion object {
        const val PREFIX = "custom:"
        const val ROOT_RELATIVE_DIR =
            "Android/data/com.tencent.mobileqq/files/ModernQQ/表情包"
        const val DISPLAY_NAME = "自定义表情包"

        private const val QQ_PACKAGE = "com.tencent.mobileqq"

        private const val TAG = "ModernQQ"
        private const val README_FILE = "使用说明.txt"
        private const val README_TEXT =
            "把表情包文件夹放到这个目录下即可：\n" +
                "1. 每个子文件夹是一个表情包，文件夹名就是表情包名称；\n" +
                "2. 文件夹内放 png / jpg / jpeg / gif / webp 图片；\n" +
                "3. 想指定封面，可在包内放一张 cover.png（或 cover.jpg / cover.gif）；\n" +
                "4. 新增或修改后重新打开表情面板即可看到；\n" +
                "5. 点击表情会以图片表情的形式发送。"
    }

    @Volatile
    private var lastScanSummary: String? = null

    /**
     * 自定义表情包根目录：QQ 的应用专属外部目录
     * `.../Android/data/com.tencent.mobileqq/files/ModernQQ/表情包`。
     *
     * 宿主（QQ）进程里优先用 QQ 的 `getExternalFilesDir`，以适配多用户/应用双开；
     * 独立 App 进程拿不到 QQ 的 context，退回按外部存储根目录拼固定路径（此时无法创建，
     * 目录会在 QQ 进程里首次使用表情面板时自动创建）。
     */
    fun rootDir(): File {
        val qqFilesDir = runCatching {
            val ctx = AppEnvironment.context
            if (ctx.packageName == QQ_PACKAGE) ctx.getExternalFilesDir(null) else null
        }.getOrNull()
        val base = qqFilesDir ?: File(
            Environment.getExternalStorageDirectory(),
            "Android/data/$QQ_PACKAGE/files",
        )
        return File(base, "ModernQQ/表情包")
    }

    fun rootPath(): String = rootDir().absolutePath

    fun isCustomPackId(packId: String): Boolean =
        packId.startsWith(PREFIX) && packId.length > PREFIX.length

    // ---------------------------------------------------------------------
    // 扫描表情包
    // ---------------------------------------------------------------------

    fun packs(): List<StickerPack> {
        if (!enabled()) return emptyList()
        val root = rootDir()
        val result = ArrayList<StickerPack>()
        if (root.isDirectory) {
            val dirs = root.listFiles().orEmpty()
                .filter { it.isDirectory && !it.name.startsWith(".") }
                .sortedBy { it.name.lowercase(Locale.ROOT) }
            for (dir in dirs) {
                val files = imageFiles(dir)
                if (files.isEmpty()) continue
                val cover = coverFile(files)
                result += StickerPack(
                    id = PREFIX + dir.name,
                    name = dir.name,
                    previewEmoji = "",
                    coverUrl = "",
                    coverPath = cover.absolutePath,
                    downloaded = true,
                )
            }
        }
        recordScan(root, result)
        return result
    }

    private fun recordScan(root: File, packs: List<StickerPack>) {
        val subDirs = root.listFiles()?.count { it.isDirectory } ?: 0
        val summary = "stickerScan: custom root=${root.absolutePath} exists=${root.isDirectory} " +
            "subDirs=$subDirs packs=${packs.size} [${packs.joinToString(", ") { it.name }}]"
        Log.i(TAG, summary)
        if (summary != lastScanSummary) {
            lastScanSummary = summary
            diag(summary)
        }
    }

    // ---------------------------------------------------------------------
    // 读取包内表情 / 定位发送文件
    // ---------------------------------------------------------------------

    fun loadEmojis(packId: String): List<CustomEmoji>? {
        val dir = resolveDir(packId) ?: return null
        val files = imageFiles(dir)
        Log.i(
            TAG,
            "stickerPack: custom emojis pack=$packId dir=${dir.absolutePath} count=${files.size}",
        )
        return files.map { file ->
            CustomEmoji(
                id = file.name,
                imagePath = file.absolutePath,
                desc = file.nameWithoutExtension,
                isMarkFace = true,
            )
        }
    }

    /** 仅允许解析到包目录内的白名单图片文件（防目录穿越 / 非图片）。 */
    fun resolveSendFile(packId: String, eId: String): File? {
        if (!isSafeSegment(eId)) return null
        val dir = resolveDir(packId) ?: return null
        val dirCanonical = runCatching { dir.canonicalFile }.getOrNull() ?: return null
        val file = runCatching { File(dirCanonical, eId).canonicalFile }.getOrNull() ?: return null
        if (file.parentFile?.absolutePath != dirCanonical.absolutePath) return null
        if (!file.isFile || file.length() <= 0L) return null
        if (StickerFiles.kindOf(file) == null) return null
        return file
    }

    private fun resolveDir(packId: String): File? {
        if (!isCustomPackId(packId)) return null
        val folder = packId.removePrefix(PREFIX)
        if (!isSafeSegment(folder)) return null
        val rootCanonical = runCatching { rootDir().canonicalFile }.getOrNull() ?: return null
        val dir = runCatching { File(rootCanonical, folder).canonicalFile }.getOrNull() ?: return null
        if (dir.parentFile?.absolutePath != rootCanonical.absolutePath) return null
        return dir.takeIf { it.isDirectory }
    }

    private fun isSafeSegment(name: String): Boolean =
        name.isNotBlank() && name != "." && name != ".." &&
            !name.contains('/') && !name.contains('\\')

    // ---------------------------------------------------------------------
    // 文件列表与排序
    // ---------------------------------------------------------------------

    private fun imageFiles(dir: File): List<File> =
        dir.listFiles().orEmpty()
            .filter { it.isFile && it.length() > 0L && !it.name.startsWith(".") }
            .filter { StickerFiles.kindOf(it) != null }
            .sortedWith { a, b -> naturalCompare(a.name, b.name) }

    /** 封面：优先 `cover.*`，否则包内第一张图。 */
    private fun coverFile(files: List<File>): File =
        files.firstOrNull { it.nameWithoutExtension.equals("cover", ignoreCase = true) }
            ?: files.first()

    /** 文件名自然排序：数字段按数值比较（2.png 在 10.png 前面）。 */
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
                val numeric = when {
                    na.length != nb.length -> na.length - nb.length
                    else -> na.compareTo(nb)
                }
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

    // ---------------------------------------------------------------------
    // 预建目录（设置页）
    // ---------------------------------------------------------------------

    /**
     * 创建根目录、`.nomedia` 与使用说明文件。
     *
     * @return 已就绪的目录路径（创建失败返回空列表）。
     */
    fun ensureDirectories(): List<String> {
        val root = rootDir()
        val ok = runCatching { root.exists() || root.mkdirs() }.getOrDefault(false) &&
            root.isDirectory
        if (!ok) {
            Log.w(TAG, "customSticker: create root failed path=${root.absolutePath}")
            return emptyList()
        }
        runCatching {
            val noMedia = File(root, ".nomedia")
            if (!noMedia.exists()) noMedia.createNewFile()
            val readme = File(root, README_FILE)
            if (!readme.exists()) readme.writeText(README_TEXT)
        }.onFailure { Log.w(TAG, "customSticker: seed root files failed ${it.message}") }
        return listOf(root.absolutePath)
    }
}
