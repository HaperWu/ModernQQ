package io.github.haperwu.modernqq.zygisk

import android.app.Application
import android.util.Log
import io.github.haperwu.modernqq.xposed.HostPaths
import io.github.haperwu.modernqq.xposed.HostState
import io.github.haperwu.modernqq.xposed.ModuleLifecycle
import io.github.haperwu.modernqq.xposed.PackageReadyInfo

/**
 * Zygisk payload entry. Loaded only from the in-memory payload DEX; must not reference
 * any libxposed API class.
 */
object ZygiskEntry {
    private const val TAG = "ModernQQ"

    @JvmStatic
    fun init(payloadApkPath: String) {
        val host = ZygiskHookHost(payloadApkPath)
        val processName = HostState.currentProcessName().orEmpty()
        if (!ModuleLifecycle.onModuleLoaded(host, processName, false)) {
            Log.i(TAG, "ZygiskEntry skipped: another loader already active in $processName")
            return
        }
        if (!host.initialize()) {
            Log.e(TAG, "ZygiskEntry init failed: LSPlant unavailable")
            return
        }
        try {
            val instrumentation = Class.forName("android.app.Instrumentation")
            val method = instrumentation.getDeclaredMethod(
                "callApplicationOnCreate",
                Application::class.java,
            )
            host.hook(method)
                .setPriority(Int.MAX_VALUE)
                .intercept { chain ->
                    val app = chain.getArg(0) as? Application
                    if (app != null) {
                        val info = app.applicationInfo
                        ModuleLifecycle.onPackageReady(
                            host,
                            PackageReadyInfo(
                                packageName = info.packageName ?: HostPaths.PACKAGE,
                                processName = HostState.currentProcessName(),
                                classLoader = app.classLoader,
                                applicationInfo = info,
                                isFirstPackage = true,
                            ),
                        )
                    }
                    chain.proceed()
                }
            Log.i(TAG, "ZygiskEntry ready via LSPlant")
        } catch (t: Throwable) {
            Log.e(TAG, "ZygiskEntry early hook failed", t)
        }
    }
}
