package io.github.haperwu.modernqq.data.linkcard

import android.os.Build
import android.text.Html
import io.github.haperwu.modernqq.xposed.DiagLog
import io.github.haperwu.modernqq.xposed.QqBridge
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/** 链接转卡片的发送结果。 */
sealed class LinkCardSendResult {
    data class Success(val templateName: String, val title: String) : LinkCardSendResult()
    data class Failure(val reason: String) : LinkCardSendResult()
}

/**
 * 链接 → QQ 小程序卡片 的解析与发送。
 *
 * 流程：展开短链 → 识别模板（内置 B 站走公开接口补标题/封面/UP 主/播放数据，
 * 其他站点走模板字段 + 网页 og 信息）→ 调 [QqBridge.sendMiniAppCard] 由 QQ 客户端内部
 * 的小程序分享签名接口生成带 token 的 Ark 并发出。
 *
 * 阻塞方法，只能在 IO 线程调用。
 */
object LinkCardEngine {

    private const val UA =
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/120.0.0.0 Mobile Safari/537.36"

    private const val MAX_HTML_BYTES = 300_000
    private const val MAX_JSON_BYTES = 200_000

    fun resolveAndSend(chatId: String, candidate: LinkCardCandidate): LinkCardSendResult {
        if (!QqBridge.isHost) return LinkCardSendResult.Failure("not_host")
        if (chatId.isBlank()) return LinkCardSendResult.Failure("no_chat")
        val template = candidate.template
        var stage = "start"
        try {
            val rawUrl = candidate.rawUrl.trim()
            if (!rawUrl.startsWith("http://", true) && !rawUrl.startsWith("https://", true)) {
                return LinkCardSendResult.Failure("bad_url")
            }
            stage = "redirect"
            val finalUrl = resolveFinalUrl(rawUrl)

            val bilibili = template.id == LinkCardTemplates.BILIBILI_ID ||
                isBilibiliHost(finalUrl) || isBilibiliHost(rawUrl)
            if (bilibili) {
                stage = "bilibili"
                val id = extractBilibiliId(finalUrl) ?: extractBilibiliId(rawUrl)
                    ?: return LinkCardSendResult.Failure("bilibili_unrecognized")
                val bvid = if (id.startsWith("BV", ignoreCase = true)) id else null
                val pagePath = if (bvid != null) {
                    "/pages/video/video?bvid=$bvid"
                } else {
                    "/pages/video/video?aid=$id"
                }
                val meta = fetchBilibiliMeta(id)
                var title = meta?.title.orEmpty()
                var desc = meta?.desc.orEmpty()
                var pic = meta?.pic.orEmpty()
                if (title.isBlank() || pic.isBlank()) {
                    val og = parseOg(httpGetText(finalUrl, MAX_HTML_BYTES).orEmpty())
                    if (title.isBlank()) title = og.title
                    if (desc.isBlank()) desc = og.desc
                    if (pic.isBlank()) pic = og.image
                }
                if (title.isBlank()) title = template.name.ifBlank { "哔哩哔哩" }
                return send(
                    chatId = chatId,
                    template = template,
                    title = title,
                    desc = desc,
                    picUrl = normalizeHttps(pic),
                    iconUrl = template.iconUrl,
                    jumpUrl = pagePath,
                    webUrl = finalUrl,
                )
            }

            stage = "template"
            val regex = runCatching { Regex(template.urlRegex) }.getOrNull()
                ?: return LinkCardSendResult.Failure("bad_regex")
            val match = regex.find(finalUrl) ?: regex.find(rawUrl)
                ?: return LinkCardSendResult.Failure("no_match")
            val pagePath = expandTemplate(template.pagePath, match, finalUrl)
            if (pagePath.isBlank()) return LinkCardSendResult.Failure("empty_page_path")

            stage = "og"
            val og = parseOg(httpGetText(finalUrl, MAX_HTML_BYTES).orEmpty())
            val title = expandWithFallback(template.title, match, finalUrl)
                .ifBlank { og.title }
                .ifBlank { template.name }
            val desc = expandWithFallback(template.desc, match, finalUrl).ifBlank { og.desc }
            val pic = expandWithFallback(template.picUrl, match, finalUrl).ifBlank { og.image }
            val icon = expandWithFallback(template.iconUrl, match, finalUrl)
            val web = expandWithFallback(template.webUrl, match, finalUrl).ifBlank { finalUrl }
            return send(
                chatId = chatId,
                template = template,
                title = title,
                desc = desc,
                picUrl = normalizeHttps(pic),
                iconUrl = icon,
                jumpUrl = pagePath,
                webUrl = web,
            )
        } catch (t: Throwable) {
            DiagLog.record(
                null,
                "linkCard: error stage=$stage ${t.javaClass.simpleName} ${t.message}",
            )
            return LinkCardSendResult.Failure("error")
        }
    }

    private fun send(
        chatId: String,
        template: LinkCardTemplate,
        title: String,
        desc: String,
        picUrl: String,
        iconUrl: String,
        jumpUrl: String,
        webUrl: String,
    ): LinkCardSendResult {
        val ok = runCatching {
            QqBridge.sendMiniAppCard(
                chatId = chatId,
                appId = template.appId,
                title = title,
                desc = desc,
                picUrl = picUrl,
                iconUrl = iconUrl,
                jumpUrl = jumpUrl,
                webUrl = webUrl,
            )
        }.getOrElse { t ->
            DiagLog.record(
                null,
                "linkCard: send exception ${t.javaClass.simpleName} ${t.message}",
            )
            false
        }
        DiagLog.record(
            null,
            "linkCard: send tpl=${template.id} appId=${template.appId} path=$jumpUrl " +
                "title=${title.take(40)} desc=${desc.take(40)} pic=${picUrl.take(80)} ok=$ok",
        )
        return if (ok) {
            LinkCardSendResult.Success(template.name, title)
        } else {
            LinkCardSendResult.Failure("send_failed")
        }
    }

    // ------------------------------------------------------------------
    // 字段/页面路径展开
    // ------------------------------------------------------------------

    private fun expandTemplate(template: String, match: MatchResult, finalUrl: String): String {
        if (template.isBlank()) return ""
        return Regex("\\{(\\w+)\\}").replace(template) { m ->
            val key = m.groupValues[1]
            when {
                key == "url" -> finalUrl
                key == "0" -> match.value
                key.toIntOrNull() != null -> {
                    val index = key.toIntOrNull() ?: 0
                    match.groupValues.getOrNull(index) ?: ""
                }
                else -> runCatching { match.groups[key]?.value }.getOrNull() ?: ""
            }
        }.trim()
    }

    private fun expandWithFallback(template: String, match: MatchResult?, finalUrl: String): String {
        if (template.isBlank()) return ""
        if (match == null) {
            return template.replace("{url}", finalUrl).trim()
        }
        return expandTemplate(template, match, finalUrl)
    }

    // ------------------------------------------------------------------
    // B 站
    // ------------------------------------------------------------------

    private fun isBilibiliHost(url: String): Boolean =
        runCatching { url.contains("bilibili.com", ignoreCase = true) }.getOrDefault(false)

    private fun extractBilibiliId(url: String): String? {
        Regex("(?i)BV[0-9A-Za-z]{10}").find(url)?.let { return it.value }
        Regex("(?i)/video/av(\\d+)").find(url)?.let { return it.groupValues[1] }
        Regex("(?i)[?&]aid=(\\d+)").find(url)?.let { return it.groupValues[1] }
        return null
    }

    private class BiliMeta(val title: String, val desc: String, val pic: String)

    private fun fetchBilibiliMeta(id: String): BiliMeta? {
        val isBv = id.startsWith("BV", ignoreCase = true)
        val url = if (isBv) {
            "https://api.bilibili.com/x/web-interface/view?bvid=$id"
        } else {
            "https://api.bilibili.com/x/web-interface/view?aid=$id"
        }
        val body = httpGetText(url, MAX_JSON_BYTES) ?: return null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val code = json.optInt("code", -1)
        if (code != 0) {
            DiagLog.record(null, "linkCard: bili api code=$code msg=${json.optString("message").take(60)}")
            return null
        }
        val data = json.optJSONObject("data") ?: return null
        val title = data.optString("title").trim()
        val pic = normalizeHttps(data.optString("pic").trim())
        val owner = data.optJSONObject("owner")?.optString("name")?.trim().orEmpty()
        val stat = data.optJSONObject("stat")
        val parts = buildList {
            if (owner.isNotBlank()) add(owner)
            if (stat != null) {
                stat.optLong("view", 0L).takeIf { it > 0L }?.let { add("${formatCount(it)}播放") }
                stat.optLong("like", 0L).takeIf { it > 0L }?.let { add("${formatCount(it)}点赞") }
                stat.optLong("danmaku", 0L).takeIf { it > 0L }?.let { add("${formatCount(it)}弹幕") }
            }
        }
        return BiliMeta(title, parts.joinToString(" · "), pic)
    }

    private fun formatCount(value: Long): String = when {
        value >= 100_000_000L -> formatOneDecimal(value / 100_000_000.0) + "亿"
        value >= 10_000L -> formatOneDecimal(value / 10_000.0) + "万"
        else -> value.toString()
    }

    private fun formatOneDecimal(value: Double): String {
        val formatted = String.format(Locale.US, "%.1f", value)
        return if (formatted.endsWith(".0")) formatted.dropLast(2) else formatted
    }

    // ------------------------------------------------------------------
    // 网页抓取与 og 解析
    // ------------------------------------------------------------------

    private class OgInfo(val title: String, val desc: String, val image: String)

    private fun parseOg(html: String): OgInfo {
        if (html.isBlank()) return OgInfo("", "", "")
        val title = metaContent(html, "og:title", "twitter:title").ifBlank {
                Regex(
                    "<title[^>]*>(.*?)</title>",
                    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
                ).find(html)?.groupValues?.getOrNull(1)?.let { decodeHtml(it) }.orEmpty()
        }.trim()
        val desc = metaContent(html, "og:description", "description", "twitter:description").trim()
        val image = normalizeHttps(metaContent(html, "og:image", "twitter:image").trim())
        return OgInfo(title, desc.take(200), image)
    }

    private fun metaContent(html: String, vararg names: String): String {
        val tags = Regex("<meta\\b[^>]*>", RegexOption.IGNORE_CASE).findAll(html)
        for (tagMatch in tags) {
            val tag = tagMatch.value
            val hit = names.any { name ->
                tag.contains("property=\"$name\"", true) ||
                    tag.contains("name=\"$name\"", true) ||
                    tag.contains("property='$name'", true) ||
                    tag.contains("name='$name'", true) ||
                    tag.contains("property=$name", true) ||
                    tag.contains("name=$name", true)
            }
            if (!hit) continue
            val content = Regex("content\\s*=\\s*\"([^\"]*)\"", RegexOption.IGNORE_CASE)
                .find(tag)?.groupValues?.getOrNull(1)
                ?: Regex("content\\s*=\\s*'([^']*)'", RegexOption.IGNORE_CASE)
                    .find(tag)?.groupValues?.getOrNull(1)
                ?: continue
            val decoded = decodeHtml(content).trim()
            if (decoded.isNotBlank()) return decoded
        }
        return ""
    }

    private fun decodeHtml(text: String): String = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString()
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(text).toString()
        }
    }.getOrDefault(text)

    private fun normalizeHttps(url: String): String = when {
        url.isBlank() -> ""
        url.startsWith("//") -> "https:$url"
        url.startsWith("http://", ignoreCase = true) -> "https://" + url.substring(7)
        else -> url
    }

    /** 跟随重定向拿到最终 URL（短链展开）。失败回退原链接。 */
    private fun resolveFinalUrl(url: String): String {
        return runCatching {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = true
            conn.requestMethod = "GET"
            conn.connectTimeout = 8_000
            conn.readTimeout = 8_000
            conn.useCaches = false
            conn.setRequestProperty("User-Agent", UA)
            conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9")
            runCatching { conn.responseCode }
            val final = conn.url.toString()
            runCatching { conn.disconnect() }
            final.ifBlank { url }
        }.getOrDefault(url)
    }

    private fun httpGetText(url: String, maxBytes: Int): String? {
        if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) return null
        return runCatching {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = true
            conn.connectTimeout = 8_000
            conn.readTimeout = 8_000
            conn.setRequestProperty("User-Agent", UA)
            conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9")
            conn.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8_192)
                var total = 0
                while (total < maxBytes) {
                    val count = input.read(buffer, 0, minOf(buffer.size, maxBytes - total))
                    if (count <= 0) break
                    out.write(buffer, 0, count)
                    total += count
                }
                out.toString("UTF-8")
            }
        }.getOrNull()
    }
}
