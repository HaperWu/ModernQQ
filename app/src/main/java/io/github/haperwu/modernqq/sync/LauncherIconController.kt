package io.github.haperwu.modernqq.sync

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import io.github.haperwu.modernqq.BuildConfig

/**
 * 「隐藏桌面图标」开关的实现：桌面入口使用独立 activity-alias
 * （[io.github.haperwu.modernqq.ui.LauncherAlias]），通过启停它来显示/隐藏图标。
 *
 * - 独立 App 进程里可以直接调用 [apply] / [setLauncherVisible]；
 * - 宿主（QQ 进程）里改设置时走 `SettingsSyncReceiver` 广播，由模块 App 进程落盘后调用 [apply]；
 * - 进程启动时 [apply] 一次，把图标状态与持久化开关对齐（防止被系统/清理工具改乱）。
 */
object LauncherIconController {

    private const val TAG = "ModernQQ"
    private const val SETTINGS_PREFS = "settings"
    const val KEY_HIDE_DESKTOP_ICON = "hide_desktop_icon"
    private const val ALIAS_CLASS = "io.github.haperwu.modernqq.ui.LauncherAlias"

    /** 按设置里保存的开关同步桌面图标。任何异常都吞掉并打日志，不影响调用方。 */
    fun apply(context: Context) {
        val hide = runCatching {
            context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_HIDE_DESKTOP_ICON, false)
        }.getOrElse { false }
        setLauncherVisible(context, !hide)
    }

    fun setLauncherVisible(context: Context, visible: Boolean) {
        runCatching {
            val pm = context.packageManager
            val component = ComponentName(BuildConfig.APPLICATION_ID, ALIAS_CLASS)
            val state = if (visible) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            Log.i(TAG, "launcherIcon: visible=$visible")
        }.onFailure { t ->
            Log.w(TAG, "launcherIcon: failed ${t.javaClass.simpleName} ${t.message}")
        }
    }
}
