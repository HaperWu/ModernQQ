package io.github.haperwu.modernqq.data.linkcard

import android.content.Context
import io.github.haperwu.modernqq.AppEnvironment
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * 链 接 → 小程序卡片 的通用模板。
 *
 * 输入框里出现 [urlRegex] 能匹配的链接时，聊天输入栏上方会弹出可点击横条；
 * 点击后按模板生成小程序卡片并发送：
 * - [appId]：目标小程序 appid；
 * - [pagePath]：小程序页面路径模板，支持 `{1}`/`{name}` 正则分组、`{0}` 整段匹配、`{url}` 最终链接；
 * - [title]/[desc]/[picUrl]/[iconUrl]/[webUrl]：可选的字段模板（留空时自动抓取网页 og 信息 / 用最终链接）。
 */
data class LinkCardTemplate(
    val id: String,
    val name: String,
    val urlRegex: String,
    val appId: String,
    val pagePath: String,
    val title: String = "",
    val desc: String = "",
    val picUrl: String = "",
    val iconUrl: String = "",
    val webUrl: String = "",
    val enabled: Boolean = true,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("urlRegex", urlRegex)
        put("appId", appId)
        put("pagePath", pagePath)
        put("title", title)
        put("desc", desc)
        put("picUrl", picUrl)
        put("iconUrl", iconUrl)
        put("webUrl", webUrl)
        put("enabled", enabled)
    }

    companion object {
        fun fromJson(obj: JSONObject): LinkCardTemplate? {
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            val urlRegex = obj.optString("urlRegex").trim()
            val appId = obj.optString("appId").trim()
            val pagePath = obj.optString("pagePath").trim()
            if (id.isBlank() || name.isBlank() || urlRegex.isBlank() || appId.isBlank() || pagePath.isBlank()) {
                return null
            }
            return LinkCardTemplate(
                id = id,
                name = name,
                urlRegex = urlRegex,
                appId = appId,
                pagePath = pagePath,
                title = obj.optString("title"),
                desc = obj.optString("desc"),
                picUrl = obj.optString("picUrl"),
                iconUrl = obj.optString("iconUrl"),
                webUrl = obj.optString("webUrl"),
                enabled = obj.optBoolean("enabled", true),
            )
        }
    }
}

/** 输入框中识别到的候选链接（模板 + 原始链接文本）。 */
data class LinkCardCandidate(
    val template: LinkCardTemplate,
    /** 文本中匹配到的链接原文（可能不含 scheme），用于从输入框里移除。 */
    val matchedText: String,
    /** 补齐 scheme 后的可请求链接。 */
    val rawUrl: String,
)

/**
 * 链接转卡片模板存储。
 *
 * 存在模块统一的 `settings` 偏好里（JSON 字符串），宿主进程通过 HostSettingsPrefs 与模块 App 同步；
 * 首次启动没有该 key 时返回内置模板（默认含哔哩哔哩）。用户删光模板后保存 `[]`，不会被默认值覆盖。
 */
object LinkCardTemplates {

    const val PREFS_NAME = "settings"
    const val KEY_TEMPLATES = "link_card_templates"

    const val BILIBILI_ID = "bilibili"
    const val BILIBILI_APP_ID = "1109937557"

    private fun prefs() =
        AppEnvironment.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 内置哔哩哔哩模板：b23.tv 短链 / bilibili.com/video/BV… / av… 视频链接。 */
    fun bilibiliTemplate(): LinkCardTemplate = LinkCardTemplate(
        id = BILIBILI_ID,
        name = "哔哩哔哩",
        urlRegex = BILIBILI_URL_REGEX,
        appId = BILIBILI_APP_ID,
        pagePath = "/pages/video/video?bvid={bvid}",
        iconUrl = "https://www.bilibili.com/favicon.ico",
        enabled = true,
    )

    /** 同时供输入框识别与引擎在最终 URL 上取分组。 */
    const val BILIBILI_URL_REGEX =
        "(?i)(?:https?://)?(?:b23\\.tv/[0-9A-Za-z]+|(?:www\\.|m\\.)?bilibili\\.com/video/(?:BV[0-9A-Za-z]{10}|av\\d+)[A-Za-z0-9?=&%_\\-+#./:~]*)"

    fun defaults(): List<LinkCardTemplate> = listOf(bilibiliTemplate())

    fun load(): List<LinkCardTemplate> = runCatching {
        val raw = prefs().getString(KEY_TEMPLATES, null)
        if (raw == null) {
            defaults()
        } else {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { obj ->
                        LinkCardTemplate.fromJson(obj)?.let { add(it) }
                    }
                }
            }
        }
    }.getOrDefault(defaults())

    fun save(templates: List<LinkCardTemplate>) {
        runCatching {
            val array = JSONArray()
            templates.forEach { array.put(it.toJson()) }
            prefs().edit().putString(KEY_TEMPLATES, array.toString()).apply()
        }
    }

    fun upsert(template: LinkCardTemplate) {
        val current = load().toMutableList()
        val index = current.indexOfFirst { it.id == template.id }
        if (index >= 0) current[index] = template else current.add(template)
        save(current)
    }

    fun delete(id: String) {
        save(load().filterNot { it.id == id })
    }

    fun newTemplate(): LinkCardTemplate = LinkCardTemplate(
        id = "tpl_" + UUID.randomUUID().toString().replace("-", "").take(12),
        name = "",
        urlRegex = "",
        appId = "",
        pagePath = "",
    )

    /**
     * 在输入文本里找第一个命中启用模板的链接。纯本地正则匹配，不发网络请求。
     * 模板正则在输入文本里匹配时忽略大小写；链接末尾的标点会裁掉。
     */
    fun detect(text: String, templates: List<LinkCardTemplate> = load()): LinkCardCandidate? {
        if (text.length < 6 || templates.isEmpty()) return null
        for (template in templates) {
            if (!template.enabled) continue
            val match = runCatching { Regex(template.urlRegex).find(text) }.getOrNull() ?: continue
            val raw = match.value.trim()
            if (raw.isBlank()) continue
            val url = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) {
                raw
            } else {
                "https://$raw"
            }
            return LinkCardCandidate(template, match.value.trim(), url)
        }
        return null
    }
}
