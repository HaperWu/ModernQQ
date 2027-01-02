package io.github.haperwu.modernqq.xposed

import io.github.haperwu.modernqq.hook.HookHost

import android.app.Application
import android.os.SystemClock
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 主进程被推送/JobScheduler 冷启动时，尽早注册内核消息监听。
 *
 * 正常情况下 [QqBridge.install] 和内核监听都在 SplashActivity 首帧挂载 UI 时才初始化；
 * 待机离线消息只会拉起主进程和应用进程内核，不会打开 Activity，于是模块监听缺席，
 * TIM 原生 NT 通知先发出来。这里在 Application.onCreate 后异步补一次安装/监听注册，
 * 让后续内核回调走 [QqBridge] 的模块通知路径。
 */
internal object PushWarmupHook {

    private const val TAG = "ModernQQ"
    private const val WARMUP_TIMEOUT_MS = 60_000L
    private const val INITIAL_DELAY_MS = 4_000L
    private const val NOT_READY_RETRY_DELAY_MS = 1_000L

    private val started = AtomicBoolean(false)

    fun install(module: HookHost, classLoader: ClassLoader) {
        val method = runCatching {
            Class.forName("android.app.Application", false, classLoader)
                .getDeclaredMethod("onCreate")
        }.getOrNull() ?: return
        runCatching {
            module.hook(method).intercept { chain ->
                val result = chain.proceed()
                val app = chain.thisObject as? Application
                if (app != null && currentProcessName() == HostPaths.PACKAGE) {
                    start()
                }
                result
            }
        }.onFailure { Log.w(TAG, "push: hook Application.onCreate failed: ${it.message}") }
    }

    private fun start() {
        if (!started.compareAndSet(false, true)) return
        Thread({
            // Application.onCreate 刚结束 QQ 内核/MSF 尚未初始化（ApplicationDelegate 仍为空）：
            // 先延迟 4s 再探测，且每次调用 warmUpPushListener 前用非阻塞 peekAppRuntime 做门控，
            // 绝不通过 getRuntime/waitAppRuntime 在后台线程提前触发宿主初始化（1.3.x QQ 9.2.55 闪退根因）。
            runCatching { Thread.sleep(INITIAL_DELAY_MS) }
            val deadline = SystemClock.uptimeMillis() + WARMUP_TIMEOUT_MS
            var lastLog = 0L
            while (SystemClock.uptimeMillis() < deadline) {
                val runtimeReady = runCatching { QqBridge.isHostRuntimeReadyForWarmup() }.getOrDefault(false)
                if (!runtimeReady) {
                    val waitNow = SystemClock.uptimeMillis()
                    if (lastLog == 0L || waitNow - lastLog >= 10_000L) {
                        lastLog = waitNow
                        Log.i(TAG, "push: host runtime not ready (peekAppRuntime=null), waiting before warmup")
                    }
                    runCatching { Thread.sleep(NOT_READY_RETRY_DELAY_MS) }
                    continue
                }
                val ready = runCatching { QqBridge.warmUpPushListener() }.getOrDefault(false)
                if (ready) {
                    Log.i(TAG, "push: background listener ready (no ui)")
                    // QQ 未在后台（无头启动）时，OPPO Push 裸通知可能先于内核消息到达；
                    // 预热完成后立即清一次，并延迟补两次清理到达窗口内的残余裸通知。
                    runCatching { QqBridge.cleanupNativeChatNotifications() }
                    runCatching { Thread.sleep(1_500L) }
                    runCatching { QqBridge.cleanupNativeChatNotifications() }
                    runCatching { Thread.sleep(6_000L) }
                    runCatching { QqBridge.cleanupNativeChatNotifications() }
                    return@Thread
                }
                val now = SystemClock.uptimeMillis()
                if (lastLog == 0L || now - lastLog >= 10_000L) {
                    lastLog = now
                    Log.i(TAG, "push: background listener warming up")
                }
                runCatching { Thread.sleep(1000L) }
            }
            Log.w(TAG, "push: background listener warmup timeout")
        }, "m3tim-push-warmup").apply { isDaemon = true }.start()
    }

    private fun currentProcessName(): String? =
        runCatching {
            Class.forName("android.app.ActivityThread")
                .getMethod("currentProcessName")
                .invoke(null) as? String
        }.getOrNull()
            ?: runCatching { Application.getProcessName() }.getOrNull()
}
