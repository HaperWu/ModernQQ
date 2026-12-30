package io.github.haperwu.modernqq.plugin

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import dalvik.system.DexClassLoader
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.zip.ZipException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 热更新插件宿主（壳）。
 *
 * 只做两件事：
 * 1. 把 QQ 进程加载模块的 ClassLoader 的 dex 列表最前面插入「插件 dex」，
 *    这样 `io.github.haperwu.modernqq.xposed.*` 会优先从插件加载，APK 内置的旧实现作为回退；
 * 2. 给设置页提供插件包的导入 / 清除 / 状态查询。
 *
 * 插件目录：`<QQ dataDir>/files/modernqq-plugin/`，内容为 `classes.dex` + `manifest.json`。
 *
 * 注意：本类不能被编进插件 dex（打包插件时只取 xposed 包），且不要引用 xposed 包内的类，
 * 否则会在注入前提前加载旧版业务类，覆盖失败。
 */
object PluginHost {

    private const val TAG = "ModernQQ"
    const val DIR_NAME = "modernqq-plugin"
    const val DEX_NAME = "classes.dex"
    const val MANIFEST_NAME = "manifest.json"
    private const val STATUS_NAME = "status.txt"

    /**
     * 当前 APK 内置实现版本。已导入插件版本低于它时直接忽略（否则装完新 APK 后，
     * QQ 私有目录里遗留的旧插件 dex 会继续覆盖新内置的桥接逻辑，导致修复不生效）。
     */
    const val BUILTIN_VERSION = "0.6.0"

    /** 简单语义化版本比较：按点分段比较数字，缺位补 0；用于判断插件是否比内置旧。 */
    fun compareVersion(a: String, b: String): Int {
        val pa = a.split('.', '-', '_').mapNotNull { it.toIntOrNull() }
        val pb = b.split('.', '-', '_').mapNotNull { it.toIntOrNull() }
        val n = maxOf(pa.size, pb.size)
        for (i in 0 until n) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    /** 已导入插件包的信息（来自 manifest.json）。 */
    data class Installed(val version: String, val sha256: String)

    /** 本次 QQ 进程实际加载成功的插件版本；null 表示运行在 APK 内置实现上。 */
    @Volatile
    var runtimeVersion: String? = null
        private set

    /** 本次进程插件加载失败的原因；null 表示未失败。 */
    @Volatile
    var runtimeError: String? = null
        private set

    /** 是否已经尝试过加载插件（每个进程只尝试一次）。 */
    @Volatile
    var installAttempted: Boolean = false
        private set

    fun dirOf(context: Context): File = File(context.filesDir, DIR_NAME)

    fun dirOfDataDir(dataDir: String): File = File(dataDir, "files/$DIR_NAME")

    /** 读取已导入的插件信息；不存在或 manifest 损坏返回 null。 */
    fun readInstalled(dir: File): Installed? = runCatching {
        val manifest = File(dir, MANIFEST_NAME)
        if (!manifest.isFile) return@runCatching null
        val json = JSONObject(manifest.readText())
        val version = json.optString("version").trim()
        val sha = json.optString("sha256").trim()
        if (version.isEmpty()) return@runCatching null
        Installed(version, sha)
    }.getOrNull()

    fun installed(context: Context): Installed? = readInstalled(dirOf(context))

    /** 上次进程（或本次）加载插件失败的原因；读 [STATUS_NAME]。 */
    fun lastStatus(context: Context): String? = runCatching {
        val file = File(dirOf(context), STATUS_NAME)
        if (file.isFile) file.readText().trim().takeIf { it.isNotEmpty() } else null
    }.getOrNull()

    /**
     * 尝试加载插件 dex 并注入到 [hostLoader]（模块自身的 ClassLoader）。
     * 必须在任何 `xposed` 包中的业务类被加载之前调用（[ModernQQModule.onPackageReady] 最前面）。
     *
     * @return 是否加载成功；失败时 [runtimeVersion] 为 null，[runtimeError] 有原因，调用方继续走内置实现。
     */
    fun install(dataDir: String, hostLoader: ClassLoader): Boolean {
        if (installAttempted) return runtimeVersion != null
        installAttempted = true
        val dir = dirOfDataDir(dataDir)
        val manifest = readInstalled(dir)
        if (manifest == null) {
            Log.i(TAG, "plugin: none installed")
            return false
        }
        if (compareVersion(manifest.version, BUILTIN_VERSION) < 0) {
            return fail(
                dir,
                "已忽略旧插件 ${manifest.version}（低于 APK 内置版本 $BUILTIN_VERSION），继续使用内置实现",
            )
        }
        val dex = File(dir, DEX_NAME)
        if (!dex.isFile || dex.length() <= 0L) {
            return fail(dir, "插件缺少 $DEX_NAME，请重新导入")
        }
        // Android 14+ 禁止动态加载「可写」的 dex（SecurityException: Writable dex file
        // ... is not allowed），所以加载前必须把 dex 标记为只读；旧版本导入的插件也能被这里修正。
        makeDexReadOnly(dex)
        if (dex.canWrite()) {
            return fail(dir, "插件 dex 仍为可写状态，无法在 Android 14+ 加载；请重新导入插件包")
        }
        val actualSha = runCatching { sha256File(dex) }.getOrNull()
        if (actualSha == null) {
            return fail(dir, "读取插件 dex 失败")
        }
        if (manifest.sha256.isNotEmpty() && !manifest.sha256.equals(actualSha, ignoreCase = true)) {
            return fail(
                dir,
                "插件校验失败：dex 与 manifest 的 sha256 不一致（可能文件损坏，请重新导入）",
            )
        }
        return try {
            prependDex(hostLoader, dex, File(dir, "oat"))
            runtimeVersion = manifest.version
            runtimeError = null
            val line = "plugin loaded: version=${manifest.version} sha=${actualSha.take(12)} " +
                "loader=${hostLoader.javaClass.name}"
            Log.i(TAG, "plugin: $line")
            diag(dir, line)
            writeStatus(dir, "loaded ${manifest.version}")
            true
        } catch (t: Throwable) {
            fail(
                dir,
                "插件注入失败：${t.javaClass.simpleName}: ${t.message}",
            )
        }
    }

    private fun fail(dir: File, message: String): Boolean {
        runtimeVersion = null
        runtimeError = message
        Log.w(TAG, "plugin: $message")
        diag(dir, message)
        writeStatus(dir, "failed: $message")
        return false
    }

    /**
     * 把插件 dex 的 Element 插到 base pathList 的 dexElements 最前面。
     * 不新建子 ClassLoader，所有类仍由同一个模块 ClassLoader 加载，避免同名类双份。
     */
    private fun prependDex(base: ClassLoader, dex: File, oatDir: File) {
        if (!oatDir.exists()) oatDir.mkdirs()
        val basePathList = findField(base.javaClass, "pathList").apply { isAccessible = true }.get(base)
            ?: error("模块 ClassLoader 没有 pathList (${base.javaClass.name})")
        val baseField = findField(basePathList.javaClass, "dexElements").apply { isAccessible = true }
        val baseElements = baseField.get(basePathList) as? Array<*> ?: error("dexElements 为空")
        // 先构造 DexClassLoader 拿 Element；optimizedDirectory 必须可写（QQ 内部 files）。
        val loader = DexClassLoader(dex.absolutePath, oatDir.absolutePath, null, base)
        val loaderPathList = findField(loader.javaClass, "pathList").apply { isAccessible = true }.get(loader)
            ?: error("插件 ClassLoader 没有 pathList")
        val pluginElements = findField(loaderPathList.javaClass, "dexElements")
            .apply { isAccessible = true }
            .get(loaderPathList) as? Array<*> ?: error("插件 dexElements 为空")
        if (pluginElements.isEmpty()) error("插件 dex 加载后没有有效元素")
        val component = baseElements.javaClass.componentType ?: error("无法识别 dexElements 类型")
        val merged = java.lang.reflect.Array.newInstance(component, pluginElements.size + baseElements.size)
        for (i in pluginElements.indices) {
            java.lang.reflect.Array.set(merged, i, pluginElements[i])
        }
        for (i in baseElements.indices) {
            java.lang.reflect.Array.set(merged, pluginElements.size + i, baseElements[i])
        }
        baseField.set(basePathList, merged)
    }

    private fun findField(cls: Class<*>, name: String): java.lang.reflect.Field {
        var c: Class<*>? = cls
        while (c != null) {
            try {
                return c.getDeclaredField(name)
            } catch (_: NoSuchFieldException) {
            }
            c = c.superclass
        }
        throw NoSuchFieldException("$name not found in ${cls.name}")
    }

    /**
     * 通过系统文件选择器返回的 Uri 导入插件包。
     * 先复制到应用私有缓存再校验，因此不需要宿主 QQ 拥有外部存储权限，也不受 Android 11+
     * 分区存储限制；读取结束立即删除临时文件。
     */
    fun importZipFromUri(context: Context, uri: Uri): Result<Installed> = runCatching {
        val cacheDir = File(context.cacheDir, "plugin-import")
        if (!cacheDir.exists() && !cacheDir.mkdirs()) error("无法创建临时目录")
        val tmp = File(cacheDir, "picked-${System.currentTimeMillis()}.zip")
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("系统没有返回所选文件的内容，请换一个文件管理器重试")
            input.use { src ->
                tmp.outputStream().use { dst -> src.copyTo(dst) }
            }
            require(tmp.length() > 0L) { "所选文件为空" }
            importZip(context, tmp).getOrThrow()
        } finally {
            runCatching { tmp.delete() }
        }
    }

    /** 把用户选中的插件 zip 导入到 QQ 私有目录。会校验 dex 的 sha256 与 zip 结构。 */
    fun importZip(context: Context, zipFile: File): Result<Installed> = runCatching {
        require(zipFile.exists()) { "文件不存在：${zipFile.absolutePath}" }
        require(zipFile.isFile) { "路径不是文件：${zipFile.absolutePath}" }
        require(zipFile.canRead()) {
            "无法读取该文件（QQ 可能没有存储权限，或系统限制访问此目录）：${zipFile.absolutePath}"
        }
        val opened = try {
            java.util.zip.ZipFile(zipFile)
        } catch (e: ZipException) {
            error("不是有效的 zip 压缩包（${e.message ?: "格式错误"}）")
        } catch (e: IOException) {
            error("无法打开插件包（${e.message ?: e.javaClass.simpleName}）")
        }
        opened.use { zip ->
            val dexEntry = zip.getEntry(DEX_NAME)
                ?: error("压缩包内缺少 $DEX_NAME，不是有效的插件包")
            val manifestEntry = zip.getEntry(MANIFEST_NAME)
                ?: error("压缩包内缺少 $MANIFEST_NAME，不是有效的插件包")
            val manifestText = zip.getInputStream(manifestEntry).use { it.readBytes() }
                .toString(Charsets.UTF_8)
            val json = runCatching { JSONObject(manifestText) }
                .getOrElse { error("$MANIFEST_NAME 格式错误") }
            val version = json.optString("version").trim()
            require(version.isNotEmpty()) { "$MANIFEST_NAME 缺少 version 字段" }
            val dexBytes = zip.getInputStream(dexEntry).use { it.readBytes() }
            require(dexBytes.size > 4096) { "$DEX_NAME 内容异常，插件包可能已损坏" }
            val actualSha = sha256(dexBytes)
            val expectSha = json.optString("sha256").trim()
            require(expectSha.isEmpty() || expectSha.equals(actualSha, ignoreCase = true)) {
                "插件包校验失败：dex 与 manifest 的 sha256 不一致（文件可能损坏）"
            }
            json.put("sha256", actualSha)
            val dir = dirOf(context)
            if (!dir.exists() && !dir.mkdirs()) error("无法创建插件目录")
            val tmpDex = File(dir, "$DEX_NAME.tmp")
            val tmpManifest = File(dir, "$MANIFEST_NAME.tmp")
            tmpDex.writeBytes(dexBytes)
            tmpManifest.writeText(json.toString())
            val dex = File(dir, DEX_NAME)
            val manifest = File(dir, MANIFEST_NAME)
            deleteFileForce(dex)
            deleteFileForce(manifest)
            check(tmpDex.renameTo(dex)) { "写入 $DEX_NAME 失败" }
            check(tmpManifest.renameTo(manifest)) { "写入 $MANIFEST_NAME 失败" }
            // Android 14+ 要求动态加载的 dex 为只读，导入后立即去掉写权限，
            // 避免重启后 DexClassLoader 抛 "Writable dex file ... is not allowed"。
            makeDexReadOnly(dex)
            // 旧的 oat 缓存必须清掉，否则会复用旧 dex 的优化结果。
            runCatching { File(dir, "oat").deleteRecursively() }
            runCatching { File(dir, "$DEX_NAME.tmp").delete() }
            Installed(version, actualSha)
        }
    }

    /** 把 dex 设为只读（0444）。Android 14+ 动态加载 dex 的硬性要求。 */
    private fun makeDexReadOnly(file: File) {
        if (!file.exists() || !file.canWrite()) return
        val ok = runCatching { file.setReadOnly() }.getOrDefault(false)
        if (!ok || file.canWrite()) {
            // File.setReadOnly 个别 ROM 上不可靠，直接 chmod 0444 兜底。
            runCatching { android.system.Os.chmod(file.absolutePath, "0444".toInt(8)) }
        }
    }

    /** 删除文件；只读文件先恢复写权限再删（所在目录可写，本身就能 unlink）。 */
    private fun deleteFileForce(file: File) {
        if (!file.exists()) return
        if (file.canWrite()) {
            file.delete()
            return
        }
        runCatching { file.setWritable(true) }
        if (!file.delete()) {
            runCatching { android.system.Os.chmod(file.absolutePath, "0600".toInt(8)) }
            file.delete()
        }
    }

    /** 清除已导入的插件（重启 QQ 后回到 APK 内置实现）。 */
    fun clear(context: Context): Boolean = runCatching {
        val dir = dirOf(context)
        deleteFileForce(File(dir, DEX_NAME))
        deleteFileForce(File(dir, MANIFEST_NAME))
        deleteFileForce(File(dir, STATUS_NAME))
        File(dir, "oat").deleteRecursively()
        true
    }.getOrDefault(false)

    private fun writeStatus(dir: File, text: String) {
        runCatching {
            if (!dir.exists()) dir.mkdirs()
            File(dir, STATUS_NAME).writeText(text)
        }
    }

    private fun sha256File(file: File): String = sha256(file.readBytes())

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            val v = b.toInt() and 0xff
            sb.append("0123456789abcdef"[v shr 4])
            sb.append("0123456789abcdef"[v and 0x0f])
        }
        return sb.toString()
    }

    /** 写一行诊断日志到与 DiagLog 相同的文件（不引用 xposed 包里的 DiagLog）。 */
    private fun diag(dir: File, message: String) {
        runCatching {
            val extBase = Environment.getExternalStorageDirectory() ?: return@runCatching
            val logDir = File(extBase, "Android/data/com.tencent.mobileqq/files")
            if (!logDir.exists()) logDir.mkdirs()
            val line = "${SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(Date())} $message"
            File(logDir, "modernqq-diag.log").appendText("$line\n")
        }
    }
}
