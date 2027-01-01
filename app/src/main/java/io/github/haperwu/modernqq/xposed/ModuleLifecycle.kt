package io.github.haperwu.modernqq.xposed

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import io.github.haperwu.modernqq.hook.HookHost

/** 与具体注入框架无关的进程启动信息。 */
internal data class PackageReadyInfo(
    val packageName: String,
    val processName: String?,
    val classLoader: ClassLoader,
    val applicationInfo: ApplicationInfo,
    val isFirstPackage: Boolean,
)

/**
 * 共享模块生命周期：由 LSPosed 适配器或 Zygisk native 入口在拿到宿主 ClassLoader 后调用。
 * 这里只使用中立的 HookHost / PackageReadyInfo，绝不引用 libxposed 类型。
 */
internal object ModuleLifecycle {

    private const val TAG = "ModernQQ"
    private const val HOST_VERSION_RETRY_MAX = 6
    private const val HOST_VERSION_RETRY_DELAY_MS = 1200L

    @Volatile
    private var hostVersionLogged = false

    private const val BACKEND_PROPERTY = "modernqq.loader.backend"

    /**
     * First loader to enter a process owns the module for that process. System properties
     * are shared by every class loader in the process, unlike the module's static fields:
     * LSPosed and Zygisk may otherwise each load their own copy of our classes.
     */
    private fun claimBackend(backendName: String): Boolean {
        val properties = System.getProperties()
        synchronized(properties) {
            val active = properties.getProperty(BACKEND_PROPERTY)
            if (active.isNullOrEmpty()) {
                properties.setProperty(BACKEND_PROPERTY, backendName)
                Log.i(TAG, "loader backend claimed: $backendName")
                return true
            }
            if (active == backendName) return true
            Log.i(TAG, "loader duplicate skipped: $backendName active=$active")
            return false
        }
    }

    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /** @return false when another loader already owns this process. */
    fun onModuleLoaded(host: HookHost, processName: String, isSystemServer: Boolean): Boolean {
        if (!claimBackend(host.backendName)) return false
        HostState.installHost(host)
        Log.i(TAG, "onModuleLoaded process=$processName systemServer=$isSystemServer backend=${host.backendName}")
        return true
    }

    fun onPackageReady(host: HookHost, info: PackageReadyInfo) {
        Log.i(TAG, "onPackageReady entry pkg=${info.packageName} first=${info.isFirstPackage}")
        if (info.packageName != HostPaths.PACKAGE) return
        if (!claimBackend(host.backendName)) return

        val processName = info.processName?.takeIf { it.isNotEmpty() } ?: HostState.currentProcessName()
        HostState.installHost(host, info.classLoader)

        // 热更新插件：必须在主动引用业务类（QqUiHook / QqBridge 等）之前把插件 dex 插到模块 ClassLoader 最前。
        // 插件不存在或注入失败时自动回退到 APK 内置实现，不影响正常启动。
        runCatching {
            val moduleLoader = ModuleLifecycle::class.java.classLoader
            if (moduleLoader != null) {
                io.github.haperwu.modernqq.plugin.PluginHost.install(
                    dataDir = info.applicationInfo.dataDir,
                    hostLoader = moduleLoader,
                )
            }
        }.onFailure { Log.w(TAG, "plugin install exception: ${'$'}{it.message}") }

        // :map 进程单独处理：位置消息里的地图缩略图要在 QQMapActivity 所在进程截图。
        if (!processName.isNullOrEmpty() && processName == "${HostPaths.PACKAGE}:map") {
            runCatching { QqUiHook.installMapSnapshot(host) }
                .onFailure { Log.w(TAG, "install map snapshot hook failed: ${it.message}") }
            return
        }
        if (!processName.isNullOrEmpty() && processName != HostPaths.PACKAGE) {
            // 非主进程（:MSF 等）仍需安装通知接管相关 hook（待机离线通知由 :MSF 发布）。
            runCatching { QqUiHook.installNotifyHooks(host, info.classLoader) }
                .onFailure { Log.w(TAG, "install notify hooks failed: ${it.message}") }
            Log.i(TAG, "skip non-main process $processName")
            return
        }

        Log.i(TAG, "onPackageReady ${info.packageName} first=${info.isFirstPackage}")
        runCatching { logHostVersion(info.packageName) }
            .onFailure { Log.w(TAG, "log host version failed: ${it.message}") }
        runCatching { probeFileDirWritable() }
            .onFailure { Log.w(TAG, "probe file dir failed: ${it.message}") }
        try {
            // 宿主 manifest 里默认不参与预测性返回；是否开启跟随模块设置里的
            // 「预测性返回手势」开关（enable_predictive_back，默认开启，保留开关可兼容老系统）。
            // onPackageReady 阶段设置才来得及影响后续窗口创建。
            val enabled = readHostBoolSetting(info.applicationInfo.dataDir, "enable_predictive_back", true, host)
            io.github.haperwu.modernqq.ModernQQApplication.setEnableOnBackInvokedCallback(info.applicationInfo, enabled)
            Log.i(TAG, "enableOnBackInvokedCallback=$enabled for ${info.packageName}")
        } catch (t: Throwable) {
            Log.w(TAG, "enableOnBackInvokedCallback failed", t)
        }
        try {
            QqUiHook.install(host, info.classLoader)
        } catch (t: Throwable) {
            Log.e(TAG, "install hooks failed", t)
        }
    }

    private fun readHostBoolSetting(
        dataDir: String?,
        key: String,
        defaultValue: Boolean,
        host: HookHost,
    ): Boolean {
        if (!dataDir.isNullOrEmpty()) {
            val fromFile = runCatching {
                val file = java.io.File(dataDir, "shared_prefs/${HostPaths.HOST_PREFS}.xml")
                if (!file.exists()) return@runCatching null
                val regex = Regex("""<boolean name="${Regex.escape(key)}" value="(true|false)"\s*/>""")
                regex.find(file.readText())?.groupValues?.get(1)?.toBoolean()
            }.getOrNull()
            if (fromFile != null) return fromFile
        }
        val local = runCatching {
            val app = Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null) as? Context
            app?.getSharedPreferences(HostPaths.HOST_PREFS, Context.MODE_PRIVATE)
        }.getOrNull()
        if (local != null && local.contains(key)) return local.getBoolean(key, defaultValue)
        return runCatching { host.getRemotePreferences("settings")?.getBoolean(key, defaultValue) }
            .getOrNull() ?: defaultValue
    }

    private fun logHostVersion(packageName: String, attempt: Int = 0) {
        if (hostVersionLogged) return
        val app = runCatching {
            Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null) as? Context
        }.getOrNull()
        val pm = app?.packageManager
        if (pm == null) {
            if (attempt < HOST_VERSION_RETRY_MAX) {
                mainHandler.postDelayed(
                    { runCatching { logHostVersion(packageName, attempt + 1) } },
                    HOST_VERSION_RETRY_DELAY_MS,
                )
            } else if (!hostVersionLogged) {
                hostVersionLogged = true
                Log.i(TAG, "host $packageName (version unknown: no context yet)")
            }
            return
        }
        val info = runCatching { pm.getPackageInfo(packageName, 0) }.getOrNull()
        if (info == null) {
            if (attempt < HOST_VERSION_RETRY_MAX) {
                mainHandler.postDelayed(
                    { runCatching { logHostVersion(packageName, attempt + 1) } },
                    HOST_VERSION_RETRY_DELAY_MS,
                )
            }
            return
        }
        val versionName = info.versionName ?: "?"
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        hostVersionLogged = true
        Log.i(TAG, "host $packageName $versionName ($versionCode)")
    }

    private fun probeFileDirWritable() {
        val base = android.os.Environment.getExternalStorageDirectory()
        val dir = java.io.File(base, "Android/data/${HostPaths.PACKAGE}/Tencent/QQfile_recv")
        val created = dir.exists() || runCatching { dir.mkdirs() }.getOrDefault(false)
        val writable = created && dir.canWrite()
        Log.i(TAG, "fileDirProbe: ${dir.absolutePath} exists=${dir.exists()} writable=$writable")
        if (!writable) {
            val uidGid = runCatching {
                val st = android.system.Os.stat("/data/data/${HostPaths.PACKAGE}")
                "chown -R ${st.st_uid}:${st.st_gid}"
            }.getOrElse { "chown -R <QQ的uid>:<gid>" }
            Log.w(
                TAG,
                "fileDirProbe: 目录不可写 → QQ 下载文件会失败(CreateDir Fail error:-5)。" +
                    "多为其他模块占用 Tencent/ 子目录属主，需 root 执行：$uidGid " +
                    base.absolutePath + "/Android/data/" + HostPaths.PACKAGE + "/Tencent",
            )
        }
    }
}
