package io.github.haperwu.modernqq.ui.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import io.github.haperwu.modernqq.data.repository.SettingsRepositoryImpl
import io.github.haperwu.modernqq.xposed.UiHost
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * 卡片消息「用指定包名的 App 打开」。
 *
 * 对应 QAuxiliary 的「小程序/分享卡片跳转APP」：
 * - 从 ARK 卡片 JSON 里收集候选 http(s) 链接（jumpUrl / qqdocurl / 正文中的 URL）；
 * - 按设置里的包名顺序优先尝试 `Intent(ACTION_VIEW, uri).setPackage(pkg)`；
 * - 浏览器短链（b23.tv / xhslink.com 等）在后台跟随重定向还原成目标链接后再试一次；
 * - 全部失败时回调 [onFallback]，让调用方按原来的浏览器 / QQ 方式打开，行为不退化。
 */
internal object CardAppJump {

    private const val TAG = "ModernQQ"
    private val mainHandler = Handler(Looper.getMainLooper())
    private val SHORT_LINK_HOSTS = setOf(
        "b23.tv", "xhslink.com", "t.cn", "m.tb.cn", "url.cn", "w.url.cn",
    )
    private val IMAGE_HOST_SUFFIXES = listOf(
        "qpic.cn", "gtimg.cn", "hdslb.com", "xhscdn.com", "byteimg.com", "qlogo.cn",
    )
    private val IMAGE_EXT_RE = Regex(
        """\.(png|jpe?g|gif|webp|bmp|ico|svg)(\?.*)?$""",
        RegexOption.IGNORE_CASE,
    )

    /** 解析包名列表：逗号/分号/空白/换行分隔，去重保序。 */
    fun parsePackages(raw: String): List<String> =
        raw.split(',', ';', '\n', '\r', ' ', '\t')
            .map { it.trim() }
            .filter { it.isNotEmpty() && isValidPackage(it) }
            .distinct()

    private fun isValidPackage(pkg: String): Boolean =
        pkg.contains('.') && pkg.all { it.isLetterOrDigit() || it == '_' || it == '.' }

    /**
     * 尝试用配置的 App 打开卡片链接。
     * @return true = 已处理（成功拉起，或已发起短链解析并会在失败时回调 onFallback）；
     *         false = 未启用 / 无可用配置，调用方直接走原逻辑。
     */
    fun tryOpenConfigured(context: Context, urls: List<String>, onFallback: () -> Unit): Boolean {
        val repo = SettingsRepositoryImpl()
        if (!repo.enableCardAppJump) return false
        val packages = parsePackages(repo.cardJumpPackages)
        if (packages.isEmpty()) return false
        val candidates = urls.mapNotNull { normalizeUrl(it) }.distinct()
        if (candidates.isEmpty()) return false
        if (tryOpenAll(context, candidates, packages)) {
            Log.i(TAG, "cardJump: opened directly url=${candidates.first().take(120)}")
            return true
        }
        val shortUrls = candidates.filter { isShortUrl(it) }
        if (shortUrls.isEmpty()) return false
        Log.i(TAG, "cardJump: try resolve short links n=${shortUrls.size}")
        Thread({
            val resolved = ArrayList<String>()
            for (u in shortUrls) {
                val target = resolveRedirect(u, 3)
                if (target != null && target != u) resolved.add(target)
            }
            mainHandler.post {
                if (resolved.isNotEmpty() && tryOpenAll(context, resolved + candidates, packages)) {
                    Log.i(TAG, "cardJump: opened resolved url=${resolved.first().take(120)}")
                } else {
                    Log.i(TAG, "cardJump: no configured app handled, fallback")
                    runCatching { onFallback() }
                }
            }
        }, "ModernQQ-CardJump").start()
        // 已接管（异步）：避免调用方立刻回退导致同时打开浏览器和 App。
        return true
    }

    private fun normalizeUrl(raw: String): String? {
        var u = raw.trim()
        if (u.isEmpty()) return null
        u = u.replace("\\/", "/")
        if (u.startsWith("//")) u = "https:$u"
        if (u.contains("://")) {
            val lower = u.lowercase(Locale.ROOT)
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
        } else {
            if (!u.contains('.') || u.contains(' ')) return null
            u = "https://$u"
        }
        u = u.trimEnd('"', '\'', ',', ';', ')', ']', '}', ' ', '\n', '\r', '\\', '、', '。')
        if (u.length < 8) return null
        val host = runCatching { Uri.parse(u).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
        if (host.isEmpty()) return null
        if (IMAGE_EXT_RE.containsMatchIn(u)) return null
        if (IMAGE_HOST_SUFFIXES.any { host == it || host.endsWith(".$it") }) return null
        return u
    }

    private fun isShortUrl(url: String): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase(Locale.ROOT) }.getOrNull()
            ?: return false
        return host in SHORT_LINK_HOSTS
    }

    private fun tryOpenAll(context: Context, urls: List<String>, packages: List<String>): Boolean {
        val pm = context.packageManager
        for (pkg in packages) {
            val installed = runCatching {
                pm.getApplicationInfo(pkg, 0).enabled
            }.getOrDefault(false)
            if (!installed) continue
            for (url in urls) {
                val uri = runCatching { Uri.parse(url) }.getOrNull() ?: continue
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(pkg)
                }
                val matches = runCatching {
                    pm.queryIntentActivities(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
                }.getOrDefault(emptyList())
                if (matches.isEmpty()) continue
                val launched = runCatching {
                    UiHost.expectExternalLaunch()
                    if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    true
                }.getOrElse { t ->
                    Log.w(
                        TAG,
                        "cardJump: launch failed pkg=$pkg url=${url.take(120)} " +
                            "${t.javaClass.simpleName} ${t.message}",
                    )
                    false
                }
                if (launched) {
                    Log.i(TAG, "cardJump: pkg=$pkg url=${url.take(120)}")
                    return true
                }
            }
        }
        return false
    }

    private fun resolveRedirect(shortUrl: String, maxHops: Int): String? {
        var current = shortUrl
        repeat(maxHops) {
            val next = runCatching {
                val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 3000
                    readTimeout = 3000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                }
                try {
                    val code = conn.responseCode
                    if (code in 300..399) {
                        conn.getHeaderField("Location")
                    } else {
                        null
                    }
                } finally {
                    runCatching { conn.disconnect() }
                }
            }.getOrNull()
            if (next.isNullOrBlank()) return current
            current = next.removePrefix("//").let { if (it == next) it else "https://$it" }
            current = current.replace("\\/", "/")
            if (!current.startsWith("http://", true) && !current.startsWith("https://", true)) {
                current = "https://$current"
            }
            if (!isShortUrl(current)) return current
        }
        return current
    }
}
