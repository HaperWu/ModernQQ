package io.github.haperwu.modernqq.xposed

import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import io.github.haperwu.modernqq.hook.Chain
import io.github.haperwu.modernqq.hook.HookBuilder
import io.github.haperwu.modernqq.hook.HookHandle
import io.github.haperwu.modernqq.hook.HookHost
import io.github.haperwu.modernqq.hook.Hooker
import io.github.libxposed.api.XposedInterface
import java.lang.reflect.Executable

/**
 * LSPosed 模式的中立 HookHost 适配器。
 *
 * 这是唯一直接调用 libxposed HookBuilder 的地方；业务 hook 只依赖 hook/ 下的中立接口。
 * Zygisk 模式不会加载本类，因此不会连带解析 libxposed 类。
 */
internal class XposedHookHost(private val module: ModernQQModule) : HookHost {

    override val backendName: String = "libxposed"

    override fun hook(executable: Executable): HookBuilder =
        XposedHookBuilder(module.hook(executable))

    override fun getRemotePreferences(name: String): SharedPreferences? =
        runCatching { module.getRemotePreferences(name) }.getOrNull()

    override fun moduleApplicationInfo(): ApplicationInfo? =
        runCatching { module.moduleApplicationInfo }.getOrNull()
}

private class XposedHookBuilder(
    private val delegate: XposedInterface.HookBuilder,
) : HookBuilder {

    override fun setPriority(priority: Int): HookBuilder {
        delegate.setPriority(priority)
        return this
    }

    override fun intercept(hooker: Hooker): HookHandle {
        val handle = delegate.intercept { chain -> hooker.intercept(XposedChain(chain)) }
        return XposedHookHandle(handle)
    }
}

private class XposedChain(
    private val delegate: XposedInterface.Chain,
) : Chain {
    override val executable: Executable get() = delegate.executable
    override val thisObject: Any? get() = delegate.thisObject
    override val args: List<Any?> get() = delegate.args

    override fun getArg(index: Int): Any? = delegate.getArg(index)

    override fun proceed(): Any? = delegate.proceed()

    @Suppress("UNCHECKED_CAST")
    override fun proceed(args: Array<Any?>): Any? = delegate.proceed(args as Array<Any>)
}

private class XposedHookHandle(
    private val delegate: XposedInterface.HookHandle,
) : HookHandle {
    override val executable: Executable get() = delegate.executable
    override fun unhook() = delegate.unhook()
}
