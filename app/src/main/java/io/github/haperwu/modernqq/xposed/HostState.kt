package io.github.haperwu.modernqq.xposed

import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import io.github.haperwu.modernqq.hook.HookHost
import java.io.File

/**
 * 宿主注入形态的共享状态。这里只保存中立的 [HookHost] / ClassLoader / ApplicationInfo，
 * 不引用 ModernQQModule（libxposed）或任何 native 实现，LSPosed 与 Zygisk 都复用同一份。
 */
internal object HostState {

    @Volatile
    private var hostRef: HookHost? = null

    @Volatile
    var hostClassLoader: ClassLoader? = null
        private set

    @Volatile
    private var moduleAppInfo: ApplicationInfo? = null

    /** 安装/替换当前宿主实现；新宿主安装后由调用方负责后续初始化。 */
    fun installHost(host: HookHost, classLoader: ClassLoader? = null, appInfo: ApplicationInfo? = null) {
        hostRef = host
        if (classLoader != null) hostClassLoader = classLoader
        if (appInfo != null) moduleAppInfo = appInfo
    }

    fun host(): HookHost? = hostRef

    fun remoteSettings(name: String = "settings"): SharedPreferences? =
        hostRef?.let { runCatching { it.getRemotePreferences(name) }.getOrNull() }

    fun moduleApplicationInfo(): ApplicationInfo? =
        moduleAppInfo ?: hostRef?.let { runCatching { it.moduleApplicationInfo() }.getOrNull() }

    /** 当前进程名：优先 /proc/self/cmdline（框架/注入形态都可用）。 */
    fun currentProcessName(): String? = runCatching {
        File("/proc/self/cmdline").readText().substringBefore('\u0000').trim().takeIf { it.isNotEmpty() }
    }.getOrNull()
}
