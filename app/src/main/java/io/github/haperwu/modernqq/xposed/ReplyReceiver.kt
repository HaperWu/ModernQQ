package io.github.haperwu.modernqq.xposed

import io.github.haperwu.modernqq.hook.HookHost

import android.app.Application
import android.app.NotificationManager
import android.app.RemoteInput
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log

/**
 * MessagingStyle 通知的快捷回复。
 *
 * 通知里的 RemoteInput 通过 PendingIntent 发一条包内广播（sender 是 TIM UID），
 * 这里在 TIM 主进程动态注册 receiver 接收，然后走 [QqBridge.sendTextMessage] 发送。
 * 注册放在 `Application.onCreate` 之后，保证进程被通知点击/回复拉起时也能收到广播。
 */
internal object ReplyReceiver {

    internal const val ACTION_REPLY = "io.github.haperwu.modernqq.action.REPLY"
    internal const val ACTION_MARK_READ = "io.github.haperwu.modernqq.action.MARK_READ"
    internal const val INPUT_KEY = "m3tim_reply_input"
    internal const val EXTRA_CHAT_ID = "m3tim_reply_chat_id"
    internal const val EXTRA_REVISION = "m3tim_reply_revision"

    private const val TAG = "ModernQQ"

    @Volatile
    private var registered = false

    fun install(module: HookHost, classLoader: ClassLoader) {
        val method = runCatching {
            Class.forName("android.app.Application", false, classLoader)
                .getDeclaredMethod("onCreate")
        }.getOrNull() ?: return
        runCatching {
            module.hook(method).intercept { chain ->
                val result = chain.proceed()
                val app = chain.thisObject as? Application
                if (app != null) register(app)
                result
            }
        }.onFailure { Log.w(TAG, "reply: hook Application.onCreate failed: ${it.message}") }
    }

    private fun register(app: Application) {
        if (registered) return
        if (processName(app) != HostPaths.PACKAGE) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == ACTION_MARK_READ) {
                    val pendingResult = goAsync()
                    handleMarkRead(context, intent, pendingResult)
                } else {
                    handle(context, intent)
                }
            }
        }
        // 通知 action 的 Intent 带 data=modernqq://reply/<chatKey>/<hash>；
        // 动态 receiver 的 IntentFilter 必须声明同样的 scheme/authority 才能匹配到广播。
        val filter = IntentFilter(ACTION_REPLY).apply {
            addAction(ACTION_MARK_READ)
            addDataScheme("modernqq")
            addDataAuthority("reply", null)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                app.registerReceiver(receiver, filter)
            }
            registered = true
            Log.i(TAG, "reply: receiver registered")
        }.onFailure { Log.w(TAG, "reply: register failed: ${it.message}") }
    }

    private fun processName(app: Application): String? = runCatching {
        // Application.getProcessName() 的 Kotlin 解析在不同 SDK 下不一致，统一走反射。
        Class.forName("android.app.ActivityThread")
            .getMethod("currentProcessName")
            .invoke(null) as? String
    }.getOrNull()

    private fun handleMarkRead(
        context: Context,
        intent: Intent,
        pendingResult: BroadcastReceiver.PendingResult,
    ) {
        val chatId = intent.getStringExtra(EXTRA_CHAT_ID).orEmpty()
        val revision = intent.getStringExtra(EXTRA_REVISION).orEmpty()
        if (chatId.isBlank()) {
            pendingResult.finish()
            return
        }
        if (!QqBridge.replyRouteMatches(chatId, intent.data)) {
            Log.w(TAG, "notify: rejected mark-read route chat=$chatId data=${intent.data}")
            pendingResult.finish()
            return
        }
        Log.i(TAG, "notify: mark read received chat=$chatId")
        Thread({
            var ok = false
            try {
                QqBridge.install()
                ok = QqBridge.setChatUnread(chatId, false)
            } catch (t: Throwable) {
                Log.e(TAG, "notify: mark read failed chat=$chatId: ${t.javaClass.simpleName} ${t.message}", t)
            }
            try {
                if (ok) {
                    Log.i(TAG, "notify: mark read chat=$chatId ok=true, clearing notification")
                    QqBridge.clearModuleNotification(chatId, revision.ifBlank { null })
                } else {
                    // 断网/内核失败时保留原通知和「标为已读」按钮，允许用户稍后重试。
                    Log.i(TAG, "notify: mark read chat=$chatId failed, keeping notification")
                }
            } catch (t: Throwable) {
                Log.w(TAG, "notify: clear notification failed chat=$chatId: ${t.message}")
            } finally {
                runCatching { pendingResult.finish() }
            }
        }, "m3tim-mark-read").apply { isDaemon = true }.start()
    }

    private fun handle(context: Context, intent: Intent) {
        val results = RemoteInput.getResultsFromIntent(intent) ?: return
        val text = results.getCharSequence(INPUT_KEY)?.toString()?.trim().orEmpty()
        val chatId = intent.getStringExtra(EXTRA_CHAT_ID).orEmpty()
        val revision = intent.getStringExtra(EXTRA_REVISION).orEmpty()
        if (text.isBlank() || chatId.isBlank()) {
            Log.w(TAG, "reply: empty text/chatId")
            return
        }
        if (!QqBridge.replyRouteMatches(chatId, intent.data)) {
            Log.w(TAG, "reply: rejected mismatched route chat=$chatId data=${intent.data}")
            return
        }
        Log.i(TAG, "reply: received chat=$chatId len=${text.length}")
        Thread({
            var sent = false
            try {
                // 后台进程可能没有 UI 初始化过，先补 install + 会话 Contact。
                QqBridge.install()
                val ready = QqBridge.prepareReplyChat(chatId)
                val trimmed = text.trim()
                val decoded = QqBridge.decodeQuickChoice(trimmed)
                val clean = decoded?.first
                    ?: io.github.haperwu.modernqq.data.model.QqFaceEmoji.stripChoiceMarks(trimmed)
                // 只有「编码标记残留但解不开」时才按 Unicode 反查表情；
                // 用户自己写的纯 emoji 快捷回复必须原样发文本，不能被猜成 QQ 表情。
                val brokenMark = decoded == null && clean != trimmed
                Log.i(
                    TAG,
                    "reply: choice id=${decoded?.second ?: 0} brokenMark=$brokenMark " +
                        "clean=${clean.take(20)}",
                )
                // 单个 [表情] 选择项：直接发 FaceElement，不要当普通文本发出去。
                val singleFace = clean.length > 2 &&
                    clean.startsWith("[") &&
                    clean.endsWith("]") &&
                    !clean.substring(1, clean.length - 1).contains('[')
                val uniqueFace = if (brokenMark) {
                    QqBridge.uniqueFaceNameForUnicode(clean)
                } else {
                    null
                }
                val ok = ready && when {
                    decoded != null -> QqBridge.sendQuickFaceByServerId(chatId, decoded.second)
                    uniqueFace != null -> QqBridge.sendQuickFace(chatId, uniqueFace)
                    singleFace -> QqBridge.sendQuickFace(chatId, clean) ||
                        QqBridge.sendTextMessage(
                            chatId,
                            QqBridge.quickFaceFallbackText(clean),
                        )
                    else -> QqBridge.sendTextMessage(chatId, clean)
                }
                sent = ok
                Log.i(TAG, "reply: send chat=$chatId ok=$ok")
                if (ok) {
                    runCatching { QqBridge.onQuickReplySent(chatId, text, revision) }
                        .onFailure { Log.w(TAG, "reply: echo update failed: ${it.message}") }
                }
            } catch (t: Throwable) {
                Log.e(TAG, "reply: failed chat=$chatId: ${t.javaClass.simpleName} ${t.message}", t)
            } finally {
                // 发送失败/超时也要重建一次通知，否则系统内联回复会一直停在「发送中」。
                if (!sent) {
                    runCatching { QqBridge.refreshNotificationAfterReplyFailure(chatId) }
                        .onFailure { Log.w(TAG, "reply: repost failed: ${it.message}") }
                }
            }
        }, "m3tim-reply").apply { isDaemon = true }.start()
    }
}
