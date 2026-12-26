package io.github.haperwu.modernqq.ui.screen.chat

import android.content.Context
import org.json.JSONObject

/**
 * 撤回后「重新编辑」的落盘存储：按 chatId 保存「撤回灰条消息 id → 被撤回的原文本」映射。
 *
 * 每条被撤回的消息各自保留自己的重新编辑文本：新消息撤回不会覆盖旧消息的重新编辑入口；
 * 退出聊天再进入、甚至杀进程重启后仍可恢复。
 */
internal object RecallReeditStore {
    private const val PREFS = "modernqq_recall_reedit"
    private const val MAX_ENTRIES_PER_CHAT = 50

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context, chatId: String): Map<String, String> = runCatching {
        val raw = prefs(context).getString(chatId, null) ?: return@runCatching emptyMap()
        val obj = JSONObject(raw)
        buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val text = obj.optString(key, "")
                if (key.isNotBlank() && text.isNotBlank()) put(key, text)
            }
        }
    }.getOrElse { emptyMap() }

    fun save(context: Context, chatId: String, tipMessageId: String, text: String) {
        if (tipMessageId.isBlank() || text.isBlank()) return
        runCatching {
            val merged = LinkedHashMap(load(context, chatId))
            merged.remove(tipMessageId)
            merged[tipMessageId] = text
            while (merged.size > MAX_ENTRIES_PER_CHAT) {
                merged.remove(merged.keys.first())
            }
            val obj = JSONObject()
            merged.forEach { (k, v) -> obj.put(k, v) }
            prefs(context).edit().putString(chatId, obj.toString()).apply()
        }
    }
}
