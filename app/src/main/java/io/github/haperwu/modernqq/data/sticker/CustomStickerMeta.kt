package io.github.haperwu.modernqq.data.sticker

import android.util.Log
import io.github.haperwu.modernqq.AppEnvironment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * 自定义表情包的使用统计与置顶记录。
 *
 * 存放于 QQ 进程私有目录 `filesDir/ModernQQ/sticker_meta.json`，只在宿主进程读写：
 * 不放进用户可见的表情包目录，避免被文件管理器/同步工具误删；也不走设置同步，
 * 避免每发一次表情就跨进程广播一次。
 *
 * JSON 结构：
 * ```
 * {
 *   "usage":  { "custom:熊猫头": { "01.png": 7 } },
 *   "pinned": { "custom:熊猫头": ["02.gif"] }
 * }
 * ```
 */
internal object CustomStickerMeta {

    private const val TAG = "ModernQQ"
    private const val DIR_NAME = "ModernQQ"
    private const val FILE_NAME = "sticker_meta.json"

    private val lock = Any()
    private var loaded = false
    private val usage = HashMap<String, HashMap<String, Int>>()
    private val pinned = HashMap<String, LinkedHashSet<String>>()

    private fun metaFile(): File? = runCatching {
        val ctx = AppEnvironment.context
        val dir = File(ctx.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        File(dir, FILE_NAME)
    }.getOrNull()

    private fun loadLocked() {
        if (loaded) return
        loaded = true
        runCatching {
            val file = metaFile()
            if (file == null || !file.isFile || file.length() <= 0L) return
            val root = JSONObject(file.readText())
            root.optJSONObject("usage")?.let { rootUsage ->
                for (packId in rootUsage.keys()) {
                    val packObj = rootUsage.optJSONObject(packId) ?: continue
                    val map = usage.getOrPut(packId) { HashMap() }
                    for (eId in packObj.keys()) {
                        val count = packObj.optInt(eId, 0)
                        if (count > 0) map[eId] = count
                    }
                }
            }
            root.optJSONObject("pinned")?.let { rootPinned ->
                for (packId in rootPinned.keys()) {
                    val array = rootPinned.optJSONArray(packId) ?: continue
                    val set = pinned.getOrPut(packId) { LinkedHashSet() }
                    for (i in 0 until array.length()) {
                        val eId = array.optString(i)
                        if (eId.isNotEmpty()) set.add(eId)
                    }
                }
            }
        }.onFailure { Log.w(TAG, "stickerMeta: read failed ${it.message}") }
    }

    private fun saveLocked() {
        runCatching {
            val file = metaFile() ?: return
            val root = JSONObject()
            val usageObj = JSONObject()
            usage.forEach { (packId, map) ->
                val packObj = JSONObject()
                map.forEach { (eId, count) -> if (count > 0) packObj.put(eId, count) }
                if (packObj.length() > 0) usageObj.put(packId, packObj)
            }
            val pinnedObj = JSONObject()
            pinned.forEach { (packId, set) ->
                if (set.isNotEmpty()) {
                    val array = JSONArray()
                    set.forEach { array.put(it) }
                    pinnedObj.put(packId, array)
                }
            }
            root.put("usage", usageObj)
            root.put("pinned", pinnedObj)
            file.writeText(root.toString())
        }.onFailure { Log.w(TAG, "stickerMeta: save failed ${it.message}") }
    }

    fun useCount(packId: String, eId: String): Int = synchronized(lock) {
        loadLocked()
        usage[packId]?.get(eId) ?: 0
    }

    fun recordUse(packId: String, eId: String) = synchronized(lock) {
        loadLocked()
        val map = usage.getOrPut(packId) { HashMap() }
        map[eId] = (map[eId] ?: 0) + 1
        saveLocked()
    }

    fun pinnedIds(packId: String): Set<String> = synchronized(lock) {
        loadLocked()
        pinned[packId]?.toSet() ?: emptySet()
    }

    /** 切换置顶状态，返回切换后的状态（true=已置顶）。 */
    fun togglePinned(packId: String, eId: String): Boolean = synchronized(lock) {
        loadLocked()
        val set = pinned.getOrPut(packId) { LinkedHashSet() }
        val nowPinned = if (set.contains(eId)) {
            set.remove(eId)
            false
        } else {
            set.add(eId)
            true
        }
        if (set.isEmpty()) pinned.remove(packId)
        saveLocked()
        nowPinned
    }
}
