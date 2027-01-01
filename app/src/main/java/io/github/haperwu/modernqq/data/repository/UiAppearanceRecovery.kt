package io.github.haperwu.modernqq.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * iOS-like / 高风险外观设置的崩溃自救与手动恢复通道（#15）。
 *
 * 背景：宿主模式下设置经 `HostSettingsPrefs` 同时写模块远端偏好与 QQ 本地 `modernqq_host`，
 * 读取时本地优先；只清模块 App 数据无法回滚。用户只能清空整个 QQ 数据（代价过大）。
 *
 * 这里提供两条不依赖清数据的通道（均写进同一个 `prefs` —— 宿主下即本地 `modernqq_host`，
 * 因此本地覆盖立即生效且优先于远端设置）：
 *
 * 1. **手动恢复文件**：在缓存目录放一个空文件
 *    `<cacheDir>/modernqq_safe_ui.flag`（宿主模式下即
 *    `/data/user/0/com.tencent.mobileqq/cache/modernqq_safe_ui.flag`）。
 *    下一次读取外观设置时，强制回滚为安全值（Original 底栏 + Native 页面手势），
 *    写入恢复报告 `<cacheDir>/modernqq_recovery_report.txt` 后删除标记文件。
 *    即使进程后续崩溃也已同步 `.commit()` 落盘。
 *
 * 2. **自动崩溃循环回滚**：开启高风险外观（`floating_navigation_bar_style == 2` iOS-like
 *    悬浮底栏）时，先同步写入「未确认存活」标记；
 *    存活满 15 秒后清除。若连续两次在 15 秒存活确认前退出（包括 native 层 SIGSEGV / 直接闪退），
 *    第三次启动自动回滚为安全值，避免无限崩溃只能卸载/清数据。
 */
internal object UiAppearanceRecovery {

    private const val TAG = "ModernQQ"
    private const val GUARD_PREFS = "modernqq_ui_guard"

    /** 用户手动触发回滚的标记文件名（放在当前应用/QQ 的 cacheDir 下）。 */
    const val SAFE_MODE_FLAG_NAME = "modernqq_safe_ui.flag"
    const val REPORT_FILE_NAME = "modernqq_recovery_report.txt"

    /** 安全外观：0=Original 底栏（无液体玻璃 shader），0=Native 页面手势。 */
    private const val SAFE_BAR_STYLE = 0
    private const val SAFE_PAGER_MODE = 0

    private const val KEY_FLOATING_STYLE = "floating_navigation_bar_style"
    private const val KEY_PAGER_MODE = "pager_interception_mode"
    private const val KEY_FLOATING_BLUR = "enable_floating_bottom_bar_blur"

    private const val STAY_ALIVE_CONFIRM_MS = 60_000L
    private const val PREV_SESSION_MAX_AGE_MS = 120_000L
    private const val MAX_CONSECUTIVE_FAILURES = 2

    @Volatile
    private var fallbackLatched = false

    @Volatile
    private var processChecked = false

    @Volatile
    private var watchdogScheduled = false

    /**
     * 在读取高风险外观项之前调用。
     *
     * @return true 表示当前进程已处于安全回滚状态，调用方应返回安全默认值。
     */
    fun shouldUseSafeAppearance(context: Context, prefs: SharedPreferences): Boolean {
        synchronized(this) {
            if (fallbackLatched) return true

            // 1. 手动恢复标记文件优先，即便之前没有启用高风险项也执行一次回滚。
            val flagFile = runCatching { File(context.cacheDir, SAFE_MODE_FLAG_NAME) }.getOrNull()
            if (flagFile != null && flagFile.isFile) {
                return activateSafeMode(
                    context = context,
                    prefs = prefs,
                    reason = "manual recovery file ${flagFile.absolutePath}",
                    deleteFlag = flagFile,
                )
            }

            // 2. 进程内只评估一次崩溃循环；正常存活 60 秒后解除标记。
            if (processChecked) return false
            processChecked = true

            val barStyle = prefs.getInt(KEY_FLOATING_STYLE, 1)
            // pager_interception_mode=2 在 miuix PagerInterceptionMode 里并不存在（仅 Native0/CrossAxis1），不据此 arm。
            val isRisky = barStyle == 2
            val guard = runCatching {
                context.getSharedPreferences(GUARD_PREFS, Context.MODE_PRIVATE)
            }.getOrNull() ?: return false

            val now = System.currentTimeMillis()
            val prevActive = guard.getBoolean("risky_active", false)
            val prevStart = guard.getLong("risky_start_ms", 0L)
            val prevFails = guard.getInt("fail_count", 0)
            val freshFailure = prevActive && (now - prevStart) in 0..PREV_SESSION_MAX_AGE_MS
            val failures = if (freshFailure) prevFails + 1 else 0

            if (isRisky && failures >= MAX_CONSECUTIVE_FAILURES) {
                guard.edit().clear().commit()
                return activateSafeMode(
                    context = context,
                    prefs = prefs,
                    reason = "consecutive risky appearance crashes ($failures)",
                    deleteFlag = null,
                )
            }

            if (isRisky) {
                guard.edit()
                    .putBoolean("risky_active", true)
                    .putLong("risky_start_ms", now)
                    .putInt("fail_count", failures)
                    .commit()
                Log.i(TAG, "ui guard: risky appearance active (style=$barStyle fail=$failures)")
                scheduleWatchdog(guard)
            } else if (prevActive) {
                // 用户已经手动关掉了高风险项，视为已恢复。
                guard.edit().clear().commit()
            }
            return false
        }
    }

    /**
     * 用户在当前进程内直接修改高风险外观项时同步 arm/disarm guard。
     *
     * 没有这一步的话：进程启动时 `processChecked` 已置 true 且当时为非高风险值，用户随后开启
     * iOS-like 并立刻崩溃时，guard 里的 `risky_active` 仍是 false，第一次崩溃不会被计为失败，
     * 导致多崩一次才能自动回滚。
     */
    fun onRiskySettingEdited(context: Context, prefs: SharedPreferences) {
        synchronized(this) {
            if (fallbackLatched) return
            val guard = runCatching {
                context.getSharedPreferences(GUARD_PREFS, Context.MODE_PRIVATE)
            }.getOrNull() ?: return
            val barStyle = prefs.getInt(KEY_FLOATING_STYLE, 1)
            val isRisky = barStyle == 2
            if (isRisky) {
                if (!guard.getBoolean("risky_active", false)) {
                    guard.edit()
                        .putBoolean("risky_active", true)
                        .putLong("risky_start_ms", System.currentTimeMillis())
                        .putInt("fail_count", 0)
                        .commit()
                    Log.i(TAG, "ui guard: armed on risky setting edit (style=$barStyle)")
                }
            } else if (guard.getBoolean("risky_active", false)) {
                guard.edit().clear().commit()
            }
        }
    }

    /** 在 ComposeView 挂载前尽早执行一次恢复检查，保证首帧组合/draw 前已回退到安全值。 */
    fun checkAndApplyEarly(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            shouldUseSafeAppearance(context, prefs)
        }.onFailure { Log.w(TAG, "ui guard: early check failed: ${it.message}") }
    }

    private fun scheduleWatchdog(guard: SharedPreferences) {
        if (watchdogScheduled) return
        watchdogScheduled = true
        Handler(Looper.getMainLooper()).postDelayed({
            runCatching {
                guard.edit().clear().commit()
                Log.i(TAG, "ui guard: appearance survived ${STAY_ALIVE_CONFIRM_MS / 1000}s, marked healthy")
            }
        }, STAY_ALIVE_CONFIRM_MS)
    }

    private fun activateSafeMode(
        context: Context,
        prefs: SharedPreferences,
        reason: String,
        deleteFlag: File?,
    ): Boolean {
        val oldStyle = runCatching { prefs.getInt(KEY_FLOATING_STYLE, -1) }.getOrDefault(-1)
        val oldPager = runCatching { prefs.getInt(KEY_PAGER_MODE, -1) }.getOrDefault(-1)
        // 先置 latch 并删标记再 commit：commit 会同步回调 listener 重读 getter，防重入无限递归 StackOverflow。
        fallbackLatched = true
        if (deleteFlag != null) runCatching { deleteFlag.delete() }
        // 必须同步 commit：宿主模式下写进 QQ 本地 modernqq_host，优先于模块远端设置；
        // 即使随后立即 native 崩溃，下一次进程启动读到的也已是安全值。
        prefs.edit()
            .putInt(KEY_FLOATING_STYLE, SAFE_BAR_STYLE)
            .putInt(KEY_PAGER_MODE, SAFE_PAGER_MODE)
            .putBoolean(KEY_FLOATING_BLUR, false)
            .commit()

        val cachePath = runCatching { context.cacheDir.absolutePath }.getOrDefault("unknown")
        runCatching {
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            File(context.cacheDir, REPORT_FILE_NAME).appendText(
                "[$stamp] reason=$reason\n" +
                    "  cacheDir=$cachePath\n" +
                    "  before: $KEY_FLOATING_STYLE=$oldStyle, $KEY_PAGER_MODE=$oldPager\n" +
                    "  after: $KEY_FLOATING_STYLE=$SAFE_BAR_STYLE, $KEY_PAGER_MODE=$SAFE_PAGER_MODE, $KEY_FLOATING_BLUR=false\n\n"
            )
        }.onFailure { Log.w(TAG, "ui guard: write recovery report failed: ${it.message}") }

        Log.w(TAG, "ui appearance recovery applied: $reason (bar $oldStyle->0, pager $oldPager->0)")
        return true
    }
}
