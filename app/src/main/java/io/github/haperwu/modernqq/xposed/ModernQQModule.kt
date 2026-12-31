package io.github.haperwu.modernqq.xposed

import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface

/**
 * LSPosed 模块入口（libxposed API 102）。
 *
 * 只负责把 libxposed 生命周期转成中立的 [PackageReadyInfo] 并交给 [ModuleLifecycle]；
 * 具体 hook、进程过滤与 UI 挂载逻辑共享给 Zygisk 模式，避免两套入口分叉。
 * 本类是 Zygisk 模式唯一不应被加载的入口（它继承 XposedModule）。
 */
class ModernQQModule : XposedModule() {

    companion object {
        const val TAG = "ModernQQ"
    }

    private val hookHost by lazy { XposedHookHost(this) }

    @Volatile
    private var moduleProcessName: String? = null

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        moduleProcessName = param.processName
        ModuleLifecycle.onModuleLoaded(hookHost, param.processName, param.isSystemServer)
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        ModuleLifecycle.onPackageReady(
            hookHost,
            PackageReadyInfo(
                packageName = param.packageName,
                processName = moduleProcessName ?: HostState.currentProcessName(),
                classLoader = param.classLoader,
                applicationInfo = param.applicationInfo,
                isFirstPackage = param.isFirstPackage,
            ),
        )
    }
}
