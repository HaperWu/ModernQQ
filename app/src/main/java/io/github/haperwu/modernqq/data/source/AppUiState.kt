package io.github.haperwu.modernqq.data.source

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * UI 进程内的轻量运行时状态（宿主模式）：
 * - 供通知/后台提醒判断 App 是否在前台、当前打开的是哪个会话（后台桥接读取）；
 * - 前台/会话状态由 Compose 层（ModernQQRoot / ChatDetailScreen）写入。
 */
object AppUiState {

    /** App 是否有处于 RESUMED 的 Activity。 */
    @Volatile
    var isForeground: Boolean = false

    /** 当前正在查看的会话 id（不在聊天页为 null）。 */
    @Volatile
    var currentChatId: String? = null
}

/**
 * 通知点击后的页面跳转请求。
 *
 * 通知的 PendingIntent 给 QQ 主 Activity 带上 [EXTRA_CHAT_ID] extra；QqUiHook 在
 * Activity.onResume/onNewIntent 时取出并转成一次 [requests]，ModernQQRoot 收集后 push 聊天页。
 */
object NavigationRequests {

    /** 通知 → 打开会话的 Intent extra key（与 QqBridge 里创建 PendingIntent 时保持一致）。 */
    const val EXTRA_CHAT_ID: String = "m3tim_chat_id"

    /** QQ 原生通知点击 Intent 携带的会话 extra（QQ 9.2.55 BaseUinTypeProcessor.j）。 */
    const val EXTRA_QQ_PEER_ID: String = "key_peerId"
    const val EXTRA_QQ_CHAT_TYPE: String = "key_chat_type"

    /**
     * MiPush 离线推送点击 → 会话的真实 chatId 通常拿不到（只有 uin），
     * 这里先带上 chatType/uin，等 UI 挂载后由 QqUiHook 解析。
     */
    const val EXTRA_PUSH_CHAT_TYPE: String = "m3tim_push_chat_type"
    const val EXTRA_PUSH_UIN: String = "m3tim_push_uin"

    private val _requests = MutableStateFlow<String?>(null)
    val requests: StateFlow<String?> = _requests.asStateFlow()

    /** 记录一次「请打开该会话」的请求（覆盖旧请求）。 */
    fun request(chatId: String?) {
        val id = chatId?.takeIf { it.isNotBlank() } ?: return
        _requests.value = id
    }

    /** 最近处理过的 Intent 与时间：Activity.onResume / onWindowFocusChanged 会反复读到同一个 Intent。 */
    private var lastHandledIntent: Intent? = null
    private var lastHandledChatId: String? = null
    private var lastHandledAtMs: Long = 0L

    /** 从 Intent 里读会话 id：优先本模块自己 PendingIntent 的 m3tim_chat_id，其次 QQ 原生通知 extra。 */
    fun readChatId(intent: Intent?): String? {
        if (intent == null) return null
        intent.getStringExtra(EXTRA_CHAT_ID)?.takeIf { it.isNotBlank() }?.let { return it }
        val peerId = intent.getStringExtra(EXTRA_QQ_PEER_ID)?.takeIf { it.isNotBlank() } ?: return null
        val chatType = intent.getIntExtra(EXTRA_QQ_CHAT_TYPE, -1)
        if (chatType <= 0) return null
        return "tim_${chatType}_$peerId"
    }

    /** 从 Intent 里读 extra 并发起跳转；返回是否读到了会话 id。 */
    fun requestFromIntent(intent: Intent?): Boolean {
        val id = readChatId(intent) ?: return false
        val now = android.os.SystemClock.elapsedRealtime()
        if (intent === lastHandledIntent && id == lastHandledChatId) return false
        if (id == lastHandledChatId && now - lastHandledAtMs < 1500L) return false
        lastHandledIntent = intent
        lastHandledChatId = id
        lastHandledAtMs = now
        intent?.removeExtra(EXTRA_CHAT_ID)
        android.util.Log.i("ModernQQ", "nav: request chat=$id")
        request(id)
        return true
    }

    /** UI 层处理完一次跳转后调用（清空，避免重复 push）。 */
    fun consume(chatId: String) {
        if (_requests.value == chatId) _requests.value = null
    }
}
