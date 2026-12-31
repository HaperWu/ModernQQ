package io.github.haperwu.modernqq.hook

import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import java.lang.reflect.Executable

/**
 * 中立 Hook API：不依赖 libxposed，也不依赖 LSPlant。
 *
 * LSPosed 模式由 XposedHookHost 转发到 libxposed；Zygisk 模式由 ZygiskHookHost 转发到
 * native/LSPlant。xposed/ 下的业务 hook 只依赖本包中的类型，保证 Zygisk 加载模块时不会
 * 把 libxposed 的 API 类拉进类加载链路。
 */
interface HookHost {
    /** 为宿主中的一个方法/构造函数创建 hook builder。 */
    fun hook(executable: Executable): HookBuilder

    /**
     * 读取模块 App 的远端偏好。Zygisk/模块 App 未安装时返回 null，调用方必须回退默认值。
     */
    fun getRemotePreferences(name: String): SharedPreferences?

    /** 当前加载的模块 APK 的 ApplicationInfo，用于加载模块资源。 */
    fun moduleApplicationInfo(): ApplicationInfo?

    /** 当前 hook 后端名称（诊断日志用）。 */
    val backendName: String
}

interface HookBuilder {
    /**
     * 多个 hook 命中同一方法时的执行顺序。数值越大越先执行；默认 0。
     * 后端自行负责排序与链式调用。
     */
    fun setPriority(priority: Int): HookBuilder

    /** 注册拦截回调，返回句柄用于卸载。 */
    fun intercept(hooker: Hooker): HookHandle
}

/** 拦截回调。返回 non-proceed 值即跳过原方法/替换返回值。 */
fun interface Hooker {
    fun intercept(chain: Chain): Any?
}

/** 一次方法调用链。语义与 libxposed Hooker.Chain 对齐。 */
interface Chain {
    val executable: Executable
    val thisObject: Any?
    val args: List<Any?>

    fun getArg(index: Int): Any?

    /** 调用链中下一个 hook 或原方法，沿用当前参数。 */
    fun proceed(): Any?

    /** 替换参数后调用下一个 hook 或原方法。 */
    fun proceed(args: Array<Any?>): Any?
}

/** hook 注册句柄。 */
interface HookHandle {
    val executable: Executable

    /** 卸载本回调；重复调用应安全。 */
    fun unhook()
}
