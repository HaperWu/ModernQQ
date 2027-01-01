package io.github.haperwu.modernqq.xposed

import android.os.SystemClock
import android.util.Log
import io.github.haperwu.modernqq.hook.HookHost

/**
 * 「闪照以普通图片查看」开关对应的宿主 Hook。
 *
 * QQ 用 `MsgRecord.subMsgType` 的 8192 位标记闪照；开启开关后：
 * - `AIOMsgItem.getMsgRecord()` 返回的 MsgRecord 去掉 8192 位（QQ 原生界面/内部组件按普通图片下载显示）；
 * - `MsgRecord.getSubMsgType()` 返回值去掉 8192 位（兜底其它 Java 读取点）。
 *
 * ModernQQ 自己的消息映射路径（QqBridge.mapMsgRecord）同样会清位并按普通图片处理图片下载。
 * 所有 hook 失败都只会被 runCatching 吞掉，不影响宿主启动。
 */
internal object FlashPicHook {

    private const val TAG = "ModernQQ"
    private const val SUB_MSG_TYPE_FLASH_PIC = 8192
    private const val SETTING_CACHE_MS = 1_000L

    @Volatile
    private var installed = false

    @Volatile
    private var settingCheckedAt = 0L

    @Volatile
    private var settingEnabled = false

    /** 读开关（1 秒 TTL 缓存：避免在 getMsgRecord 的高频调用里反复读 prefs）。 */
    internal fun isEnabled(): Boolean {
        val now = SystemClock.uptimeMillis()
        if (now - settingCheckedAt < SETTING_CACHE_MS) return settingEnabled
        settingEnabled = runCatching { QqBridge.isFlashPicEnabled() }.getOrDefault(false)
        settingCheckedAt = now
        return settingEnabled
    }

    fun install(module: HookHost, classLoader: ClassLoader) {
        if (installed) return
        installed = true
        // 1) AIOMsgItem.getMsgRecord()：QQ 9.0.15+ 的读取入口（与 QA 的「以图片方式打开闪照」同款）。
        runCatching {
            val clazz = Class.forName("com.tencent.mobileqq.aio.msg.AIOMsgItem", false, classLoader)
            val method = clazz.declaredMethods.firstOrNull {
                it.name == "getMsgRecord" && it.parameterCount == 0
            } ?: return@runCatching
            module.hook(method).intercept { chain ->
                val result = chain.proceed()
                if (result != null && isEnabled()) {
                    runCatching { clearFlashFlag(result) }
                }
                result
            }
            Log.i(TAG, "flashPic: hooked AIOMsgItem.getMsgRecord")
        }.onFailure {
            Log.w(TAG, "flashPic: hook AIOMsgItem failed: ${it.javaClass.simpleName} ${it.message}")
        }
        // 2) MsgRecord.getSubMsgType()：兜底。
        runCatching {
            val clazz = Class.forName(
                "com.tencent.qqnt.kernel.nativeinterface.MsgRecord", false, classLoader,
            )
            val method = clazz.declaredMethods.firstOrNull {
                it.name == "getSubMsgType" && it.parameterCount == 0
            } ?: return@runCatching
            module.hook(method).intercept { chain ->
                val result = chain.proceed()
                val sub = (result as? Number)?.toInt() ?: return@intercept result
                if ((sub and SUB_MSG_TYPE_FLASH_PIC) != 0 && isEnabled()) {
                    sub and SUB_MSG_TYPE_FLASH_PIC.inv()
                } else {
                    result
                }
            }
            Log.i(TAG, "flashPic: hooked MsgRecord.getSubMsgType")
        }.onFailure {
            Log.w(TAG, "flashPic: hook MsgRecord failed: ${it.javaClass.simpleName} ${it.message}")
        }
    }

    /**
     * 清除 MsgRecord 的 `subMsgType` 8192 位（反射写字段；字段不在当前类时沿父类查找）。
     * @return true=确实清除了标志位
     */
    internal fun clearFlashFlag(record: Any): Boolean = runCatching {
        var cls: Class<*>? = record.javaClass
        while (cls != null) {
            val field = runCatching { cls!!.getDeclaredField("subMsgType") }.getOrNull()
            if (field != null) {
                field.isAccessible = true
                val current = (runCatching { field.get(record) }.getOrNull() as? Number)?.toInt()
                    ?: return@runCatching false
                if ((current and SUB_MSG_TYPE_FLASH_PIC) == 0) return@runCatching false
                val cleared = current and SUB_MSG_TYPE_FLASH_PIC.inv()
                runCatching {
                    if (field.type == Integer.TYPE) {
                        field.setInt(record, cleared)
                    } else {
                        field.set(record, cleared)
                    }
                }.onFailure {
                    Log.w(
                        TAG,
                        "flashPic: set subMsgType failed ${record.javaClass.name}: " +
                            "${it.javaClass.simpleName} ${it.message}",
                    )
                }
                return@runCatching true
            }
            cls = cls.superclass
        }
        false
    }.getOrDefault(false)
}
