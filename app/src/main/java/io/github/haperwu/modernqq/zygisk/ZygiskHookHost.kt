package io.github.haperwu.modernqq.zygisk

import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.util.Log
import io.github.haperwu.modernqq.hook.Chain
import io.github.haperwu.modernqq.hook.HookBuilder
import io.github.haperwu.modernqq.hook.HookHandle
import io.github.haperwu.modernqq.hook.HookHost
import io.github.haperwu.modernqq.hook.Hooker
import java.io.File
import java.lang.reflect.Constructor
import java.lang.reflect.Executable
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.concurrent.atomic.AtomicInteger

/**
 * Zygisk 后端的中立 [HookHost]。
 *
 * LSPlant 对同一个 ART 目标方法只能安装一个 callback；这里维护一份可动态增删的回调
 * 列表，按 priority 降序（同优先级按注册顺序）在 Kotlin 层链式执行。LSPlant 返回的
 * backup 只保存一份，链尾通过反射调用它。
 */
internal class ZygiskHookHost(private val payloadApkPath: String) : HookHost {

    override val backendName: String = "zygisk-lsplant"

    private val lock = Any()
    private val records = HashMap<Executable, HookRecord>()
    private val order = AtomicInteger()

    fun initialize(): Boolean {
        val lib = File(File(payloadApkPath).parentFile, "liblsplant.so")
        if (!lib.isFile) {
            Log.e(TAG, "liblsplant.so missing: ${lib.absolutePath}")
            return false
        }
        val ok = runCatching { ZygiskNative.initLsPlant("libart.so", lib.absolutePath) }
            .onFailure { Log.e(TAG, "initLsPlant threw", it) }
            .getOrDefault(false)
        Log.i(TAG, "initLsPlant=$ok lib=${lib.absolutePath}")
        return ok
    }

    override fun hook(executable: Executable): HookBuilder = ZygiskHookBuilder(this, executable)

    private val remoteLock = Any()
    private val remoteCache = HashMap<String, SharedPreferences?>()

    /**
     * In Zygisk mode the module app owns `settings.xml`. Read a fixed-path snapshot through
     * the root companion; if the module app is not installed (or has no prefs yet), return
     * null so HostSettingsPrefs keeps using its local copy and defaults.
     */
    override fun getRemotePreferences(name: String): SharedPreferences? {
        if (name != "settings") return null
        synchronized(remoteLock) {
            if (remoteCache.containsKey(name)) return remoteCache[name]
            val prefs = loadRemotePreferences(name)
            remoteCache[name] = prefs
            return prefs
        }
    }

    private fun loadRemotePreferences(name: String): SharedPreferences? {
        val userId = android.os.Process.myUid() / 100000
        val xml = runCatching { ZygiskNative.readModuleSettingsXml(userId) }.getOrElse { t ->
            Log.w(TAG, "remote prefs read failed name=$name", t)
            null
        }
        if (xml == null || xml.isEmpty()) {
            Log.i(TAG, "remote prefs unavailable name=$name user=$userId")
            return null
        }
        val values = runCatching { ModuleSettingsXmlParser.parse(xml) }.getOrElse { t ->
            Log.w(TAG, "remote prefs parse failed name=$name", t)
            return null
        }
        Log.i(TAG, "remote prefs loaded name=$name keys=${values.size} bytes=${xml.size}")
        return ZygiskRemotePreferences(values)
    }

    override fun moduleApplicationInfo(): ApplicationInfo? = runCatching {
        ApplicationInfo().apply {
            sourceDir = payloadApkPath
            publicSourceDir = payloadApkPath
            dataDir = File(payloadApkPath).parent
            nativeLibraryDir = File(payloadApkPath).parent
        }
    }.getOrNull()

    internal fun register(executable: Executable, priority: Int, hooker: Hooker): HookHandle {
        synchronized(lock) {
            val record = records.getOrPut(executable) { HookRecord(executable) }
            val entry = HookEntry(priority, order.incrementAndGet(), hooker)
            record.entries = (record.entries + entry).sortedWith(
                compareByDescending<HookEntry> { it.priority }.thenBy { it.order },
            )
            if (!record.hooked) {
                val callbackMethod = record.callbackMethod
                val backup = ZygiskNative.hookExecutable(executable, record.callback, callbackMethod)
                if (backup == null) {
                    record.entries = record.entries.filterNot { it === entry }
                    if (record.entries.isEmpty()) records.remove(executable)
                    throw IllegalStateException("LSPlant hook failed: $executable")
                }
                record.backup = backup
                record.hooked = true
                Log.i(TAG, "hooked $executable via LSPlant")
            }
            return ZygiskHookHandle(this, record, entry)
        }
    }

    internal fun unregister(record: HookRecord, entry: HookEntry) {
        synchronized(lock) {
            if (record.entries.none { it === entry }) return
            record.entries = record.entries.filterNot { it === entry }
            if (record.entries.isEmpty()) {
                val executable = record.executable
                if (record.hooked) {
                    val ok = runCatching { ZygiskNative.unhookExecutable(executable) }.getOrDefault(false)
                    Log.i(TAG, "unhook $executable = $ok")
                }
                record.hooked = false
                record.backup = null
                records.remove(executable)
            }
        }
    }

    companion object {
        private const val TAG = "ModernQQ"
    }
}

internal class HookEntry(val priority: Int, val order: Int, val hooker: Hooker)

internal class HookRecord(val executable: Executable) {
    @Volatile
    var entries: List<HookEntry> = emptyList()

    @Volatile
    var backup: Executable? = null

    @Volatile
    var hooked: Boolean = false

    val callback: LsplantCallback = LsplantCallback(this)
    val callbackMethod: Method = LsplantCallback::class.java.getDeclaredMethod("callback", Array<Any?>::class.java)
}

/** LSPlant 要求回调方法签名严格为 public Object callback(Object[] args)。 */
internal class LsplantCallback(private val record: HookRecord) {
    @Suppress("unused")
    fun callback(args: Array<Any?>): Any? {
        val snapshot = record.entries
        if (snapshot.isEmpty()) {
            return LsplantChain(record, snapshot, args, 0, parameterArgs(record, args)).proceed()
        }
        return LsplantChain(record, snapshot, args, 0, parameterArgs(record, args)).proceed()
    }

    private fun parameterArgs(record: HookRecord, args: Array<Any?>): Array<Any?> {
        if (Modifier.isStatic(record.executable.modifiers)) return args
        return if (args.isEmpty()) emptyArray() else args.copyOfRange(1, args.size)
    }
}

private class LsplantChain(
    private val record: HookRecord,
    private val snapshot: List<HookEntry>,
    private val fullArgs: Array<Any?>,
    private val index: Int,
    private val parameterArgs: Array<Any?>,
) : Chain {
    override val executable: Executable get() = record.executable
    override val thisObject: Any? get() =
        if (Modifier.isStatic(record.executable.modifiers)) null else fullArgs.getOrNull(0)

    override val args: List<Any?> get() = parameterArgs.toList()

    override fun getArg(index: Int): Any? = parameterArgs.getOrNull(index)

    override fun proceed(): Any? = proceed(parameterArgs)

    override fun proceed(args: Array<Any?>): Any? {
        if (index >= snapshot.size) return invokeOriginal(record, thisObject, args)
        val entry = snapshot[index]
        val next = LsplantChain(record, snapshot, fullArgs, index + 1, args)
        return entry.hooker.intercept(next)
    }

    private fun invokeOriginal(record: HookRecord, thisObject: Any?, args: Array<Any?>): Any? {
        val backup = record.backup ?: error("backup missing for ${record.executable}")
        try {
            return when (backup) {
                is Method -> backup.invoke(thisObject, *args)
                is Constructor<*> -> backup.newInstance(*args)
                else -> error("unsupported backup ${backup.javaClass}")
            }
        } catch (e: InvocationTargetException) {
            throw e.targetException ?: e
        }
    }
}

private class ZygiskHookBuilder(
    private val host: ZygiskHookHost,
    private val executable: Executable,
) : HookBuilder {
    private var priority: Int = 0

    override fun setPriority(priority: Int): HookBuilder {
        this.priority = priority
        return this
    }

    override fun intercept(hooker: Hooker): HookHandle = host.register(executable, priority, hooker)
}

private class ZygiskHookHandle(
    private val host: ZygiskHookHost,
    private val record: HookRecord,
    private val entry: HookEntry,
) : HookHandle {
    override val executable: Executable get() = record.executable

    override fun unhook() = host.unregister(record, entry)
}
