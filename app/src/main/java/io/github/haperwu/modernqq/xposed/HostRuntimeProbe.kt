package io.github.haperwu.modernqq.xposed

import android.app.Activity
import android.app.Application
import android.content.Context
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.IdentityHashMap

/**
 * 宿主 AppRuntime 探测：不同 QQ 版本里 runtime 的持有位置/方法名/可见性不一样。
 *
 * QQ 9.2.55 及更早版本可以用 `mqq.app.MobileQQ.sMobileQQ.peekAppRuntime()` 拿到；
 * 新版本/特定 classloader 下 `sMobileQQ` 可能为 null，或者 Application 类、方法名已经变化
 * （`getRuntime`、`getAppRuntime`、非 public 方法、字段持有等）。这里按以下顺序探测：
 *
 * 1. Activity 自身（`BaseActivity.getAppRuntime()` / 持有 runtime 的字段）；
 * 2. Activity.application（按常见方法名 + 全类层级扫描返回类型/字段）；
 * 3. `mqq.app.MobileQQ` 的静态实例（`sMobileQQ` / `getMobileQQ()` / `getContext()` 等，
 *    同时尝试 Activity、Application、模块 hostClassLoader 三个 classloader）；
 * 4. 上述对象的 applicationContext / application。
 */
internal object HostRuntimeProbe {

    /** 找到 runtime 的结果与来源（写诊断日志用）。 */
    data class ProbeResult(
        val runtime: Any?,
        val source: String,
        val failureDetail: String,
    )

    // 注意：绝不包含 "getRuntime"——BaseApplicationImpl.getRuntime() 会阻塞调用
    // MobileQQ.waitAppRuntime() → doInit → MainService.<init> → MsfService/MsfCore.<clinit>，
    // 在宿主未初始化完时从后台线程触发会导致 MsfCore 静态初始化失败（ApplicationDelegate 为空 NPE），
    // JVM 随后把该类永久标记为初始化失败，QQ 自己的线程再加载 MsfService 直接 NoClassDefFoundError 闪退。
    private val KNOWN_GETTERS = listOf(
        "peekAppRuntime",
        "getAppRuntime",
        "getAppRuntimeInstance",
        "getCurrentRuntime",
        "getQQAppInterface",
        "appRuntime",
    )

    private val MOBILE_QQ_FIELD_NAMES = listOf(
        "sMobileQQ",
        "mMobileQQ",
        "sInstance",
        "INSTANCE",
        "mobileQQ",
    )

    private val MOBILE_QQ_METHOD_NAMES = listOf(
        "getMobileQQ",
        "getInstance",
        "getMobileQQInstance",
        "peekMobileQQ",
        "getContext",
        "getApplication",
        "getApp",
    )

    private const val MAX_DETAIL_CHARS = 900

    // ---------------------------------------------------------------------
    // 对外入口
    // ---------------------------------------------------------------------

    /** 按 classloader 去重收集可用来加载 `mqq.app.MobileQQ` 的 ClassLoader。 */
    fun classLoaders(vararg owners: Any?): List<Pair<String, ClassLoader>> {
        val out = mutableListOf<Pair<String, ClassLoader>>()
        fun add(tag: String, loader: ClassLoader?) {
            if (loader == null) return
            if (out.none { it.second === loader }) out.add(tag to loader)
        }
        owners.forEachIndexed { index, owner ->
            if (owner == null) return@forEachIndexed
            add("owner$index", runCatching { owner.javaClass.classLoader }.getOrNull())
            if (owner is Activity) {
                val app = runCatching { owner.application }.getOrNull()
                add("owner$index.app", runCatching { app?.javaClass?.classLoader }.getOrNull())
            }
        }
        add("host", HostState.hostClassLoader)
        return out
    }

    /** 在给定宿主候选对象里找 AppRuntime。 */
    fun probe(
        activity: Activity?,
        application: Application?,
        extras: List<Pair<String, Any?>>,
        loaders: List<Pair<String, ClassLoader>>,
        nonBlockingOnly: Boolean = false,
    ): ProbeResult {
        val tried = IdentityHashMap<Any, Boolean>()
        val owners = mutableListOf<Pair<String, Any>>()

        fun addOwner(label: String, value: Any?) {
            if (value == null) return
            if (tried.put(value, true) != null) return
            owners.add(label to value)
        }

        addOwner("activity", activity)
        addOwner("application", application)
        for ((label, value) in extras) addOwner(label, value)
        // Activity / Context 的 application 也可能是 runtime 持有者
        addOwner("activity.application", runCatching { activity?.application }.getOrNull())
        addOwner("application.applicationContext", runCatching { application?.applicationContext }.getOrNull())
        if (activity != null) {
            addOwner(
                "activity.applicationContext",
                runCatching { activity.applicationContext }.getOrNull(),
            )
        }

        // 先试已经拿到的宿主对象（activity / application 命中率最高）
        for ((label, owner) in owners) {
            find(owner, nonBlockingOnly = nonBlockingOnly)?.let { lookup ->
                return ProbeResult(lookup.value, "$label -> ${lookup.how}", "")
            }
        }

        // 再试 mqq.app.MobileQQ 的静态实例；这一步同时会覆盖 sMobileQQ 在不同 classloader 下
        // 有不同副本 / 字段名变化 / 静态 getter 改名的情况。
        val mobileQQCandidates = mobileQQCandidates(loaders, nonBlockingOnly = nonBlockingOnly)
        for ((label, candidate) in mobileQQCandidates) {
            if (looksLikeRuntime(candidate)) {
                return ProbeResult(candidate, label, "")
            }
            find(candidate, nonBlockingOnly = nonBlockingOnly)?.let { lookup ->
                return ProbeResult(lookup.value, "$label -> ${lookup.how}", "")
            }
            // Application / Context 候选再补一层
            val app = runCatching {
                when (candidate) {
                    is Application -> candidate
                    is Context -> candidate.applicationContext as? Application
                    else -> null
                }
            }.getOrNull()
            if (app != null && app !== candidate) {
                find(app, nonBlockingOnly = nonBlockingOnly)?.let { lookup ->
                    return ProbeResult(lookup.value, "$label.application -> ${lookup.how}", "")
                }
            }
        }

        val detail = failureDetail(activity, application, owners, loaders, mobileQQCandidates)
        return ProbeResult(null, "not found", detail)
    }

    /** 只找 Application（用于 hostApplication 兜底）。 */
    fun findApplication(loaders: List<Pair<String, ClassLoader>>): Application? {
        for ((_, candidate) in mobileQQCandidates(loaders)) {
            if (candidate is Application) return candidate
            if (candidate is Context) {
                val app = runCatching { candidate.applicationContext as? Application }.getOrNull()
                if (app != null) return app
            }
        }
        return null
    }

    // ---------------------------------------------------------------------
    // 单对象探测
    // ---------------------------------------------------------------------

    data class Lookup(val value: Any, val how: String)

    /** 判断对象是不是 QQ 的 AppRuntime（按类继承链或字段/方法特征）。 */
    fun looksLikeRuntime(value: Any?): Boolean {
        if (value == null) return false
        val cls = value.javaClass
        if (cls.name == "java.lang.Runtime") return false
        if (isRuntimeType(cls)) return true
        if (hasMethodNamed(cls, "getRuntimeService")) return true
        if (hasMethodNamed(cls, "getCurrentUin") && hasMethodNamed(cls, "getCurrentUid")) return true
        if (hasMethodNamed(cls, "getCurrentNickname") && hasMethodNamed(cls, "getCurrentUin")) return true
        return false
    }

    /** 在某个对象（含父类）上找 runtime 并返回来源描述。 */
    fun find(owner: Any?, nonBlockingOnly: Boolean = false): Lookup? {
        if (owner == null) return null
        if (looksLikeRuntime(owner)) return Lookup(owner, "self(${owner.javaClass.name})")

        // nonBlockingOnly 场景（非 Activity / 后台预热）：只准调用确认非阻塞的 peekAppRuntime。
        if (nonBlockingOnly) {
            val method = findMethod(owner.javaClass, "peekAppRuntime", 0)
            if (method != null) {
                val value = invokeMethod(owner, method, emptyArray())
                if (value != null && looksLikeRuntime(value)) {
                    return Lookup(value, "${method.declaringClass.name}.peekAppRuntime()")
                }
            }
        } else {
            // 1) 常见零参方法名（Application 上只允许 peekAppRuntime，避免 getAppRuntime 内部转调 getRuntime）
            for (name in KNOWN_GETTERS) {
                if (owner is Application && name != "peekAppRuntime") continue
                val method = findMethod(owner.javaClass, name, 0) ?: continue
                val value = invokeMethod(owner, method, emptyArray()) ?: continue
                if (looksLikeRuntime(value)) {
                    return Lookup(value, "${method.declaringClass.name}.$name()")
                }
            }
        }

        // 2) 扫描类层级里的 get*/peek* 零参方法：名字带 runtime/appinterface，或返回类型是 runtime。
        // nonBlockingOnly 或 Application 持有者上跳过方法扫描：Application.getAppRuntime()/getRuntime()
        // 都可能内部调用 waitAppRuntime/doInit；Application 仅依赖上面的 peekAppRuntime 和下面的字段读取。
        if (!nonBlockingOnly && owner !is Application) for (cls in hierarchy(owner.javaClass)) {
            if (!isAppClass(cls.name)) continue
            val methods = runCatching { cls.declaredMethods }.getOrDefault(emptyArray())
            for (method in methods) {
                if (method.parameterCount != 0) continue
                if (Modifier.isStatic(method.modifiers)) continue
                val name = method.name
                if (!(name.startsWith("get") || name.startsWith("peek"))) continue
                if (name == "getRuntime" || name.contains("wait", true)) continue
                val nameHit = name.contains("runtime", true) || name.contains("appinterface", true)
                val typeHit = isRuntimeType(method.returnType)
                if (!nameHit && !typeHit) continue
                val value = invokeMethod(owner, method, emptyArray()) ?: continue
                if (looksLikeRuntime(value)) {
                    return Lookup(value, "${cls.name}.$name()")
                }
            }
        }

        // 3) 扫描类层级里的字段：字段名带 runtime，或字段类型是 runtime
        for (cls in hierarchy(owner.javaClass)) {
            if (!isAppClass(cls.name)) continue
            val fields = runCatching { cls.declaredFields }.getOrDefault(emptyArray())
            for (field in fields) {
                val nameHit = field.name.contains("runtime", true) ||
                    field.name.contains("appinterface", true)
                val typeHit = isRuntimeType(field.type)
                if (!nameHit && !typeHit) continue
                if (field.name == "sMobileQQ") continue
                val value = readField(field, if (Modifier.isStatic(field.modifiers)) null else owner)
                    ?: continue
                if (looksLikeRuntime(value)) {
                    return Lookup(value, "${cls.name}.${field.name}")
                }
            }
        }
        return null
    }

    /**
     * 调用任意无参/带参方法：沿类层级找 declared 方法（不限 public），也兼容常见方法签名。
     * 用于 runtime 上的 `getCurrentUin` / `getCurrentNickname` / `getRuntimeService(Class,String)`。
     */
    fun invoke(owner: Any?, name: String, vararg args: Any?): Any? {
        owner ?: return null
        for (cls in hierarchy(owner.javaClass)) {
            if (!isAppClass(cls.name)) continue
            val methods = runCatching { cls.declaredMethods }.getOrDefault(emptyArray())
            for (method in methods) {
                if (method.name != name || method.parameterCount != args.size) continue
                if (!acceptsArgs(method, args)) continue
                val value = invokeMethod(owner, method, args)
                if (value != null) return value
            }
        }
        return null
    }

    // ---------------------------------------------------------------------
    // mqq.app.MobileQQ 静态实例
    // ---------------------------------------------------------------------

    private fun mobileQQCandidates(
        loaders: List<Pair<String, ClassLoader>>,
        nonBlockingOnly: Boolean = false,
    ): List<Pair<String, Any>> {
        val out = mutableListOf<Pair<String, Any>>()
        val seen = IdentityHashMap<Any, Boolean>()

        fun add(label: String, value: Any?) {
            if (value == null) return
            if (seen.put(value, true) != null) return
            out.add(label to value)
        }

        for ((tag, loader) in loaders) {
            val cls = runCatching { Class.forName("mqq.app.MobileQQ", false, loader) }.getOrNull()
                ?: continue
            val prefix = "mqq[$tag]"

            // 已知名字的静态字段
            for (name in MOBILE_QQ_FIELD_NAMES) {
                add("$prefix.$name", readFieldByName(cls, null, name))
            }
            // 其它静态字段：类型像 MobileQQ / Application / Context / AppRuntime
            val fields = runCatching { cls.declaredFields }.getOrDefault(emptyArray())
            for (field in fields) {
                if (!Modifier.isStatic(field.modifiers)) continue
                if (field.type.isPrimitive) continue
                val typeName = field.type.name
                val interesting = typeName.contains("MobileQQ") ||
                    typeName.contains("AppRuntime") ||
                    typeName == "android.app.Application" ||
                    typeName == "android.content.Context" ||
                    typeName == "android.content.ContextWrapper"
                if (!interesting) continue
                add("$prefix.${field.name}", readField(field, null))
            }

            // 静态零参方法：getMobileQQ() / getInstance() / getContext() / getApplication()
            // nonBlockingOnly 下不调用任何静态方法（避免 get* 返回 AppRuntime 的方法阻塞等待初始化），只读静态字段。
            if (nonBlockingOnly) continue
            val methods = runCatching { cls.declaredMethods }.getOrDefault(emptyArray())
            for (method in methods) {
                if (!Modifier.isStatic(method.modifiers) || method.parameterCount != 0) continue
                val name = method.name
                if (name == "getRuntime" || name.contains("wait", true) || name.contains("create", true)) continue
                val returnName = method.returnType.name
                val interesting = name in MOBILE_QQ_METHOD_NAMES ||
                    (name.startsWith("get") && (
                        returnName.contains("MobileQQ") ||
                            returnName.contains("AppRuntime") ||
                            returnName == "android.app.Application" ||
                            returnName == "android.content.Context"
                        ))
                if (!interesting) continue
                add("$prefix.$name()", invokeMethod(null, method, emptyArray()))
            }
        }
        return out
    }

    // ---------------------------------------------------------------------
    // 诊断信息
    // ---------------------------------------------------------------------

    private fun failureDetail(
        activity: Activity?,
        application: Application?,
        owners: List<Pair<String, Any>>,
        loaders: List<Pair<String, ClassLoader>>,
        mobileQQCandidates: List<Pair<String, Any>>,
    ): String = buildString {
        append("activity=").append(activity?.javaClass?.name ?: "null")
        append(" app=").append(application?.javaClass?.name ?: "null")
        if (activity != null) {
            append(" actRtMethods=").append(relevantMethodNames(activity.javaClass))
            append(" actRtFields=").append(relevantFieldNames(activity.javaClass))
        }
        if (application != null) {
            append(" appRtMethods=").append(relevantMethodNames(application.javaClass))
            append(" appRtFields=").append(relevantFieldNames(application.javaClass))
        }
        append(" hostCl=").append(HostState.hostClassLoader?.javaClass?.simpleName ?: "null")
        for ((tag, loader) in loaders) {
            val cls = runCatching { Class.forName("mqq.app.MobileQQ", false, loader) }.getOrNull()
            if (cls == null) {
                append(" mqq[$tag]=missing")
                continue
            }
            val sMobileQQ = readFieldByName(cls, null, "sMobileQQ")
            append(" mqq[$tag]=${cls.name}")
            append(" sMobileQQ=").append(if (sMobileQQ == null) "null" else "ok(${sMobileQQ.javaClass.name})")
            append(" clsLoader=${loader.javaClass.simpleName}")
            val staticNames = runCatching {
                cls.declaredFields
                    .filter { Modifier.isStatic(it.modifiers) && !it.type.isPrimitive }
                    .joinToString(",") { "${it.name}:${it.type.simpleName}" }
                    .take(160)
            }.getOrDefault("?")
            append(" staticFields=[$staticNames]")
        }
        if (mobileQQCandidates.isNotEmpty()) {
            append(" mqqInstances=").append(
                mobileQQCandidates.joinToString(",") { "${it.first}:${it.second.javaClass.simpleName}" }
                    .take(200),
            )
        }
        if (owners.isNotEmpty()) {
            append(" owners=").append(owners.joinToString(",") { "${it.first}:${it.second.javaClass.simpleName}" }.take(160))
        }
    }.take(MAX_DETAIL_CHARS)

    private fun relevantMethodNames(cls: Class<*>): String = buildString {
        var c: Class<*>? = cls
        val names = mutableListOf<String>()
        var guard = 0
        while (c != null && guard++ < 8) {
            if (isAppClass(c.name)) {
                val methods = runCatching { c.declaredMethods }.getOrDefault(emptyArray())
                for (m in methods) {
                    if (m.parameterCount != 0) continue
                    val n = m.name
                    if (!(n.startsWith("get") || n.startsWith("peek"))) continue
                    if (n.contains("runtime", true) || isRuntimeType(m.returnType)) {
                        names.add(n)
                    }
                }
            }
            c = c.superclass
        }
        append(names.distinct().take(14).joinToString(",").take(200))
    }

    private fun relevantFieldNames(cls: Class<*>): String = buildString {
        var c: Class<*>? = cls
        val names = mutableListOf<String>()
        var guard = 0
        while (c != null && guard++ < 8) {
            if (isAppClass(c.name)) {
                val fields = runCatching { c.declaredFields }.getOrDefault(emptyArray())
                for (f in fields) {
                    if (f.name.contains("runtime", true) || isRuntimeType(f.type)) {
                        names.add("${f.name}:${f.type.simpleName}")
                    }
                }
            }
            c = c.superclass
        }
        append(names.distinct().take(14).joinToString(",").take(200))
    }

    // ---------------------------------------------------------------------
    // 反射基础工具
    // ---------------------------------------------------------------------

    private fun hierarchy(cls: Class<*>): Sequence<Class<*>> =
        generateSequence(cls) { it.superclass }

    private fun isAppClass(name: String): Boolean =
        !(name.startsWith("android.") || name.startsWith("androidx.") ||
            name.startsWith("java.") || name.startsWith("javax.") ||
            name.startsWith("kotlin.") || name.startsWith("kotlinx.") ||
            name.startsWith("dalvik."))

    private fun isRuntimeType(type: Class<*>?): Boolean {
        if (type == null || type.isPrimitive) return false
        for (cls in hierarchy(type)) {
            val name = cls.name
            if (name == "java.lang.Runtime") continue
            if (name == "mqq.app.AppRuntime" || name.contains("AppRuntime")) return true
            if (name == "com.tencent.mobileqq.app.QQAppInterface") return true
            if (name.endsWith(".QQAppInterface")) return true
            for (itf in cls.interfaces) {
                if (itf.name == "mqq.app.AppRuntime" || itf.name.contains("AppRuntime")) return true
            }
        }
        return false
    }

    private fun hasMethodNamed(cls: Class<*>, name: String): Boolean {
        for (c in hierarchy(cls)) {
            if (runCatching { c.declaredMethods.any { it.name == name && it.parameterCount == 0 } }.getOrDefault(false)) {
                return true
            }
        }
        return false
    }

    private fun findMethod(cls: Class<*>, name: String, paramCount: Int): Method? {
        for (c in hierarchy(cls)) {
            if (!isAppClass(c.name)) continue
            val methods = runCatching { c.declaredMethods }.getOrDefault(emptyArray())
            methods.firstOrNull { it.name == name && it.parameterCount == paramCount }?.let { return it }
        }
        return null
    }

    private fun acceptsArgs(method: Method, args: Array<out Any?>): Boolean {
        val types = method.parameterTypes
        if (types.size != args.size) return false
        for (i in args.indices) {
            val arg = args[i] ?: continue
            val type = types[i]
            if (type.isInstance(arg)) continue
            if (boxed(type).isInstance(arg)) continue
            return false
        }
        return true
    }

    private fun boxed(type: Class<*>): Class<*> = when (type) {
        java.lang.Boolean.TYPE -> java.lang.Boolean::class.java
        java.lang.Byte.TYPE -> java.lang.Byte::class.java
        java.lang.Short.TYPE -> java.lang.Short::class.java
        java.lang.Integer.TYPE -> java.lang.Integer::class.java
        java.lang.Long.TYPE -> java.lang.Long::class.java
        java.lang.Float.TYPE -> java.lang.Float::class.java
        java.lang.Double.TYPE -> java.lang.Double::class.java
        java.lang.Character.TYPE -> java.lang.Character::class.java
        else -> type
    }

    private fun invokeMethod(owner: Any?, method: Method, args: Array<out Any?>): Any? =
        runCatching {
            method.isAccessible = true
            method.invoke(owner, *args)
        }.getOrNull()

    private fun readField(field: Field, owner: Any?): Any? = runCatching {
        field.isAccessible = true
        field.get(owner)
    }.getOrNull()

    private fun readFieldByName(cls: Class<*>, owner: Any?, name: String): Any? {
        for (c in hierarchy(cls)) {
            val field = runCatching { c.declaredFields.firstOrNull { it.name == name } }.getOrNull()
            if (field != null) return readField(field, owner)
        }
        return null
    }
}
