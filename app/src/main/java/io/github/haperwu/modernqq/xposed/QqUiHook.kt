package io.github.haperwu.modernqq.xposed

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import java.util.Collections
import java.util.WeakHashMap

/**
 * QQ 侧 hook：在主框架 Activity 的生命周期节点上挂载自写 Compose 界面。
 *
 * - `Activity.onResume`：首帧进入主界面时挂载（QQ 在 `onCreate` 里完成 setContentView，
 *   `onResume` 时 decorView 已就绪）
 * - `Activity.onWindowFocusChanged(true)`：窗口获得焦点时补挂一次，防止 QQ 之后
 *   重建/替换界面导致覆盖层丢失
 *
 * 只处理 `SplashActivity`（QQ 的主框架页 / 登录页）。其它 Activity（聊天详情等）暂时保留
 * QQ 原样，后续步骤再逐步接管。
 *
 * 登录守卫：QQ 的 SplashActivity 同时承载登录页，未登录时 decorView 里还是登录视图，
 * 这时挂 Compose 会白屏（我们的数据源拿不到 uid/puin）。所以挂载前先看
 * `mqq.app.MobileQQ.sMobileQQ.peekAppRuntime()` 的 `getCurrentUid()`（或 `getCurrentUin()`），
 * 为空就保持 QQ 原生界面，并按 ≤1 次/秒 的频率重试；登录成功后下一次重试自然挂上。
 */
internal object QqUiHook {

    private const val TAG = "ModernQQ"

    /** QQ 的主框架 Activity（Manifest 里的 launcher activity）。 */
    const val MAIN_ACTIVITY = "com.tencent.mobileqq.activity.SplashActivity"

    /** 登录未完成时的重试间隔：至少 1000ms 一次，避免在登录页空转。 */
    private const val LOGIN_RETRY_INTERVAL_MS = 1000L

    /** 单轮重试上限（约 3 分钟）；宿主再触发生命周期回调时计数归零重新开始。 */
    private const val LOGIN_RETRY_MAX_ATTEMPTS = 180

    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /** 是否已排了一次延迟重试（防止 onResume + onWindowFocusChanged 同时排队）。 */
    @Volatile
    private var loginRetryScheduled = false

    /** 本轮已经重试过多少次。 */
    @Volatile
    private var loginRetryAttempts = 0

    /**
     * 框架 Activity.onResume / onWindowFocusChanged 与宿主自己声明的同名方法会同时命中
     * （宿主调用 super 时两条 hook 都会触发），用时间戳去重，避免同一次生命周期回调里
     * 重复执行前台刷新/补挂逻辑。
     */
    private val lastResumeEventAt = Collections.synchronizedMap(WeakHashMap<Activity, Long>())
    private val lastFocusEventAt = Collections.synchronizedMap(WeakHashMap<Activity, Long>())
    private const val DUPLICATE_EVENT_WINDOW_MS = 300L

    /** 宿主登录态检测结果；[detail] 写进诊断日志用于排查。 */
    private data class LoginState(val loggedIn: Boolean, val detail: String)

    /**
     * 宿主是否已登录（拿不到运行时一律当未登录）。
     *
     * 不同 QQ 版本里 runtime 的账号读取方法名/可见性不一样（`getCurrentUid`、`getCurrentUin`、
     * `getCurrentAccountUin`、`getAccount` 等，且可能定义在父类或非 public），
     * 以前只按 `getCurrentUid`/`getCurrentUin` 两个名字硬查，某些版本会误判成未登录，
     * 导致界面一直不挂载。这里按常见方法名逐个尝试并扫描父类/可见性，再兜底检查
     * runtime 上名字带 uin/uid/account 的无参 getter，任一返回有效账号即视为已登录。
     */
    private fun hostLoginState(activity: Activity?): LoginState = runCatching {
        // 统一走 QqBridge 的 runtime 探测（Activity / Application / MobileQQ 静态实例，
        // 含类层级方法/字段扫描与多 classloader），避免不同 QQ 版本上 sMobileQQ 为 null 误判。
        val runtime = QqBridge.resolveHostRuntime(activity)
        if (runtime == null) {
            return@runCatching LoginState(false, "runtime=null ${QqBridge.hostRuntimeFailure()}")
        }
        val source = QqBridge.hostRuntimeSource()

        fun valid(value: Any?): String? {
            val text = when (value) {
                null -> return null
                is String -> value
                is Number -> value.toLong().toString()
                else -> return null
            }.trim()
            return text.takeIf { it.isNotEmpty() && it != "0" && it != "-1" && it != "null" }
        }

        val found = LinkedHashMap<String, String>()
        val names = listOf(
            "getCurrentUid",
            "getCurrentUin",
            "getCurrentAccountUin",
            "getAccount",
            "getAccountUin",
            "getUin",
        )
        for (name in names) {
            valid(HostRuntimeProbe.invoke(runtime, name))?.let { found[name] = it }
        }
        if (found.isEmpty()) {
            // 兜底：扫描 runtime 类层级里零参、名字带 uin/uid/account 的方法（含非 public）。
            val scanned = mutableListOf<java.lang.reflect.Method>()
            var cls: Class<*>? = runtime.javaClass
            while (cls != null) {
                if (!cls.name.startsWith("android.") && !cls.name.startsWith("java.")) {
                    runCatching {
                        scanned.addAll(
                            cls.declaredMethods.filter { m ->
                                m.parameterCount == 0 &&
                                    (m.name.startsWith("get") || m.name.startsWith("peek")) &&
                                    (m.name.contains("uin", true) || m.name.contains("uid", true) ||
                                        m.name.contains("account", true))
                            },
                        )
                    }
                }
                cls = cls.superclass
            }
            for (m in scanned) {
                val value = runCatching {
                    m.isAccessible = true
                    m.invoke(runtime)
                }.getOrNull()
                val text = valid(value) ?: continue
                // 过滤开关类 boolean/0/1 结果与过短的数字
                if (text.length >= 5) {
                    found[m.name] = text
                    break
                }
            }
        }
        val detail = if (found.isEmpty()) {
            "runtime=${runtime.javaClass.name} via $source, methods=" +
                runCatching {
                    runtime.javaClass.methods
                        .filter { it.parameterCount == 0 && it.name.startsWith("get") &&
                            (it.name.contains("uin", true) || it.name.contains("uid", true) ||
                                it.name.contains("account", true)) }
                        .joinToString(",") { it.name }
                        .take(200)
                }.getOrDefault("?")
        } else {
            found.entries.joinToString(",") { (k, v) -> "$k=${v.take(16)}" }
        }
        LoginState(found.isNotEmpty(), detail)
    }.getOrDefault(LoginState(false, "exception"))

    fun install(module: ModernQQModule, classLoader: ClassLoader) {
        hookActivityResume(module)
        hookSearchPrefill(module)
        hookWindowFocus(module)
        hookLifecycle(module, "onPause") { activity -> UiHost.onActivityPause(activity) }
        hookLifecycle(module, "onStop") { activity ->
            UiHost.onActivityStop(activity)
            MsfWakeHook.onMainActivityStopped(activity)
        }
        hookLifecycle(module, "onDestroy") { activity ->
            UiHost.onActivityDestroyed(activity)
            MsfWakeHook.onMainActivityDestroyed(activity)
        }
        hookNewIntent(module)
        hookBackPressed(module, classLoader)
        hookKeyDown(module, classLoader)
        hookActivityResult(module, classLoader)
        hookExternalJump(module, classLoader)
        hookAnnouncementResponse(module, classLoader)
        hookGroupCardShareArk(module, classLoader)
        hookPadOrientationLock(module, classLoader)
        // 实测 QQ 9.3.95（Android 17）上只 hook 框架 Activity 的 onResume / onWindowFocusChanged
        // 抓不到回调（Compose 覆盖层永远不挂载，也没有登录重试日志）；QQ 的 AppActivity 声明了
        // onResume，SplashActivity 声明了 onWindowFocusChanged，直接在宿主类上补 hook 更可靠。
        hookHostLifecycle(module, classLoader, "mqq.app.AppActivity")
        hookHostLifecycle(module, classLoader, "com.tencent.mobileqq.activity.SplashActivity")
        installNotifyHooks(module, classLoader)
        Log.i(TAG, "QQ lifecycle hooks installed")
        ModernQQModule.hostClassLoader?.let { cl ->
            runCatching { DiagLog.record(null, "QQ lifecycle hooks installed (${cl.javaClass.simpleName})") }
        }
    }

    /** 通知接管相关 hook（重复调用无副作用）。 */
    fun installNotifyHooks(module: ModernQQModule, classLoader: ClassLoader) {
        MiPushHook.install(module, classLoader)
        StandbyNotifyHook.install(module, classLoader)
        NativeNotifyHook.install(module, classLoader)
        PushWarmupHook.install(module, classLoader)
        MsfWakeHook.install(module, classLoader)
        ReplyReceiver.install(module, classLoader)
        FlashPicHook.install(module, classLoader)
    }

    /**
     * 宿主 Activity 自己声明的生命周期方法（不依赖 super 调用）。
     *
     * onResume / onWindowFocusChanged 是 Compose UI 挂载入口：QQ 9.3.95 上框架
     * `Activity` 的这两个方法 hook 未触发，必须直接 hook 宿主
     * `mqq.app.AppActivity` / `SplashActivity` 声明的实现（宿主方法若调用 super，两条 hook
     * 都会命中，由 [onActivityEvent] 的 300ms 去重兜底）。
     */
    private fun hookHostLifecycle(module: ModernQQModule, classLoader: ClassLoader, className: String) {
        val clazz = runCatching { Class.forName(className, false, classLoader) }.getOrNull() ?: return
        val resume = clazz.declaredMethods.firstOrNull { it.name == "onResume" && it.parameterCount == 0 }
        val focus = clazz.declaredMethods.firstOrNull {
            it.name == "onWindowFocusChanged" && it.parameterCount == 1 &&
                it.parameterTypes[0] == Boolean::class.javaPrimitiveType
        }
        val stop = clazz.declaredMethods.firstOrNull { it.name == "onStop" && it.parameterCount == 0 }
        val destroy = clazz.declaredMethods.firstOrNull { it.name == "onDestroy" && it.parameterCount == 0 }
        val hooked = mutableListOf<String>()
        if (resume != null) {
            runCatching {
                module.hook(resume).intercept { chain ->
                    val result = chain.proceed()
                    (chain.thisObject as? Activity)?.let { activity ->
                        onActivityEvent(module, activity, hostEvent = true, event = "resume")
                        if (isNativeMapPage(activity)) {
                            scheduleLocationSnapshot(activity, QqBridge.pendingLocationSnap)
                        }
                        if (isNativeLocationPicker(activity)) {
                            schedulePickerSnapshot(activity)
                        }
                    }
                    result
                }
                hooked += "onResume"
            }.onFailure { Log.w(TAG, "hook $className.onResume failed: ${it.message}") }
        }
        if (focus != null) {
            runCatching {
                module.hook(focus).intercept { chain ->
                    val result = chain.proceed()
                    val hasFocus = chain.args.firstOrNull() as? Boolean == true
                    val activity = chain.thisObject as? Activity
                    if (hasFocus && activity != null) {
                        onActivityEvent(module, activity, hostEvent = true, event = "focus")
                        if (activity.javaClass.name == "com.tencent.mobileqq.activity.QQMapActivity") {
                            scheduleLocationSnapshot(activity, QqBridge.pendingLocationSnap)
                        }
                    }
                    result
                }
                hooked += "onWindowFocusChanged"
            }.onFailure { Log.w(TAG, "hook $className.onWindowFocusChanged failed: ${it.message}") }
        }
        if (stop != null) {
            runCatching {
                module.hook(stop).intercept { chain ->
                    val result = chain.proceed()
                    (chain.thisObject as? Activity)?.let { MsfWakeHook.onMainActivityStopped(it) }
                    result
                }
                hooked += "onStop"
            }.onFailure { Log.w(TAG, "hook $className.onStop failed: ${it.message}") }
        }
        if (destroy != null) {
            runCatching {
                module.hook(destroy).intercept { chain ->
                    val result = chain.proceed()
                    (chain.thisObject as? Activity)?.let { MsfWakeHook.onMainActivityDestroyed(it) }
                    result
                }
                hooked += "onDestroy"
            }.onFailure { Log.w(TAG, "hook $className.onDestroy failed: ${it.message}") }
        }
        Log.i(TAG, "hookHostLifecycle $className: ${if (hooked.isEmpty()) "none" else hooked.joinToString("/")}")
    }

    /**
     * 视频页接管屏幕方向期间，跳过 QQ 在 `SplashActivity.doOnConfigurationChanged` 里调用的
     * `com.tencent.mobileqq.pad.c.c(activity)`——该函数在手机形态下会把 requestedOrientation
     * 强制改回 PORTRAIT，导致视频全屏横屏一闪又被拉回竖屏、手机横屏视频页不跟随。
     * 其它时间原样放行，保持 QQ 原生竖屏行为。
     */
    private fun hookPadOrientationLock(module: ModernQQModule, classLoader: ClassLoader) {
        val clazz = runCatching {
            Class.forName("com.tencent.mobileqq.pad.c", false, classLoader)
        }.getOrNull()
        if (clazz == null) {
            Log.w(TAG, "hookPadOrientationLock: class not found")
            return
        }
        val method = runCatching {
            clazz.getDeclaredMethod("c", Activity::class.java)
        }.getOrNull()
        if (method == null) {
            Log.w(TAG, "hookPadOrientationLock: method c(Activity) not found")
            return
        }
        runCatching {
            module.hook(method).intercept { chain ->
                if (QqBridge.isVideoRotationOverrideActive()) {
                    Log.i(TAG, "hookPadOrientationLock: skipped pad.c.c during video fullscreen")
                    null
                } else {
                    chain.proceed()
                }
            }
            Log.i(TAG, "hookPadOrientationLock: hooked pad.c.c")
        }.onFailure { Log.w(TAG, "hookPadOrientationLock: hook failed ${it.message}") }
    }


    /** 群名片分享：服务端 0x9409 回包里的 templateData 才是带 authSig 的整段 ARK JSON。
     *  hook `troopmanager.api.impl.a#onResult(int, String, CreateGroupProfileShareRsp)`，
     *  读到 templateName == "ark_contact" 时把 templateData 交给 QqBridge 缓存。
     */
    private fun hookGroupCardShareArk(module: ModernQQModule, classLoader: ClassLoader) {
        val clazz = runCatching {
            classLoader.loadClass("com.tencent.mobileqq.troop.troopmanager.api.impl.a")
        }.getOrNull()
        if (clazz == null) {
            Log.w(TAG, "hookGroupCardShareArk: class not found")
            return
        }
        var hooked = 0
        clazz.declaredMethods.filter { it.name == "onResult" }.forEach { method ->
            runCatching {
                module.hook(method).intercept { chain ->
                    val result = chain.proceed()
                    runCatching {
                        val rsp = chain.args?.lastOrNull() ?: return@runCatching
                        val info = rsp.javaClass.getMethod("getInfo").invoke(rsp) ?: return@runCatching
                        val templateName = info.javaClass.getMethod("getTemplateName").invoke(info) as? String
                        val resourceId = info.javaClass.getMethod("getResourceId").invoke(info) as? String
                        val templateData = rsp.javaClass.getMethod("getTemplateData").invoke(rsp) as? String
                        if (templateName == "ark_contact" && !resourceId.isNullOrBlank() && !templateData.isNullOrBlank()) {
                            Log.i(TAG, "hookGroupCardShareArk: got signed ark resource=$resourceId len=${templateData.length}")
                            QqBridge.onNativeGroupCardArk(resourceId, templateData)
                        }
                    }.onFailure { Log.w(TAG, "hookGroupCardShareArk: parse failed ${it.message}") }
                    result
                }
                hooked++
            }.onFailure { Log.w(TAG, "hookGroupCardShareArk: hook ${method.name} failed ${it.message}") }
        }
        Log.i(TAG, "hookGroupCardShareArk: hooked $hooked onResult")
    }

    /** 拦截 QQ 群公告 SSO 响应（0x8f9_14 与 0x852_48），解析全部公告。 */
    private fun hookAnnouncementResponse(module: ModernQQModule, classLoader: ClassLoader) {
        val clazz = runCatching {
            Class.forName(
                "com.tencent.mobileqq.troop.announcement.api.impl.TroopAnnouncementHandler",
                false,
                classLoader,
            )
        }.getOrNull()
        if (clazz == null) {
            // 只告警，不影响其它 hook（QQ 换版本可能改包路径）。
            Log.w(TAG, "announcement handler class not found")
            return
        }
        val k1 = clazz.declaredMethods.firstOrNull { it.name == "K1" && it.parameterCount == 3 }
        val j1 = clazz.declaredMethods.firstOrNull { it.name == "J1" && it.parameterCount == 3 }
        Log.i(TAG, "announcement hooks: K1=${k1 != null} J1=${j1 != null}")
        if (k1 != null) {
            runCatching {
                module.hook(k1).intercept { chain ->
                    QqBridge.rememberAnnouncementTag(chain.args.getOrNull(0))
                    val result = chain.proceed()
                    Log.i(TAG, "K1 hit")
                    (chain.args.getOrNull(2) as? ByteArray)?.let { QqBridge.captureFeedsResponse(it) }
                    result
                }
            }.onFailure { Log.w(TAG, "hook K1 failed: ${it.message}") }
        }
        if (j1 != null) {
            runCatching {
                module.hook(j1).intercept { chain ->
                    QqBridge.rememberAnnouncementTag(chain.args.getOrNull(0))
                    Log.i(TAG, "J1 args=${chain.args.map { it?.javaClass?.simpleName }}")
                    val result = chain.proceed()
                    Log.i(TAG, "J1 hit")
                    (chain.args.getOrNull(2) as? ByteArray)?.let { QqBridge.capture48Response(it) }
                    result
                }
            }.onFailure { Log.w(TAG, "hook J1 failed: ${it.message}") }
        }
    }

    private fun hookLifecycle(module: ModernQQModule, name: String, callback: (Activity) -> Unit) {
        val method = Activity::class.java.getDeclaredMethod(name)
        module.hook(method).intercept { chain ->
            val result = chain.proceed()
            (chain.thisObject as? Activity)?.let(callback)
            result
        }
    }

    /**
     * 主界面里按返回键时先交给 Compose 的返回处理（NavigationBackHandler），处理不了才走 QQ 原逻辑。
     *
     * QQ 的 `AppActivity.onBackPressed()` 重写后**不会调用 super**，所以 hook `Activity.onBackPressed`
     * 抓不到；必须直接 hook `mqq.app.AppActivity.onBackPressed`。
     */
    private fun hookBackPressed(module: ModernQQModule, classLoader: ClassLoader) {
        // 不能只 hook mqq.app.AppActivity：SplashActivity / QBaseActivity 可能自己重写 onBackPressed
        // 且不调用 super，那样系统返回键会直接走到 QQ 原生返回逻辑（把整个任务 finish/退后台）。
        // 沿 SplashActivity 继承链找到第一处声明 onBackPressed 的类 hook；再兜底 AppActivity / Activity。
        val seen = HashSet<String>()
        var hooked = 0
        for (startName in listOf(MAIN_ACTIVITY, "mqq.app.AppActivity")) {
            var cls: Class<*>? = runCatching { classLoader.loadClass(startName) }.getOrNull()
            while (cls != null && cls != Any::class.java) {
                val target = runCatching { cls!!.getDeclaredMethod("onBackPressed") }.getOrNull()
                if (target != null) {
                    val key = "${cls!!.name}#onBackPressed"
                    if (seen.add(key)) {
                        val hookedOk = runCatching {
                            module.hook(target).intercept { chain ->
                                val activity = chain.thisObject as? Activity
                                if (activity != null && activity.javaClass.name == MAIN_ACTIVITY &&
                                    UiHost.consumeBack(activity)
                                ) {
                                    null
                                } else {
                                    chain.proceed()
                                }
                            }
                            true
                        }.getOrDefault(false)
                        if (hookedOk) {
                            hooked++
                            Log.i(TAG, "hook onBackPressed on ${cls!!.name}")
                        }
                    }
                    // 找到最上层重写就够（子类若调 super 也会经过这里）；同一条链不再重复 hook。
                    break
                }
                cls = cls.superclass
            }
        }
        if (hooked == 0) Log.w(TAG, "onBackPressed not found; back key passthrough")
    }

    /**
     * 通知点击：QQ 主 Activity 是 singleTask，onNewIntent 才是热启动入口。
     * 取出通知带的会话 id 交给 [io.github.haperwu.modernqq.data.source.NavigationRequests]。
     */
    private fun hookNewIntent(module: ModernQQModule) {
        val method = runCatching {
            Activity::class.java.getDeclaredMethod("onNewIntent", android.content.Intent::class.java)
        }.getOrNull() ?: return
        module.hook(method).intercept { chain ->
            val activity = chain.thisObject as? Activity
            val intent = chain.args.firstOrNull() as? android.content.Intent
            if (activity?.javaClass?.name == MAIN_ACTIVITY) {
                // 先于 QQ 处理读取：宿主 doOnNewIntent 会 setIntent/清理部分 extra。
                runCatching { QqBridge.handleNativeImageEditResultIntent(intent) }
                runCatching {
                    if (!io.github.haperwu.modernqq.data.source.NavigationRequests.requestFromIntent(intent)) {
                        handlePushIntent(intent)
                    }
                }
            }
            chain.proceed()
        }
    }

    /** 原生搜索页：onResume 之后把待填关键词写进搜索框（打开「找人/找群」时预填号码）。 */
    private fun hookSearchPrefill(module: ModernQQModule) {
        val method = runCatching { Activity::class.java.getDeclaredMethod("onResume") }.getOrNull() ?: return
        module.hook(method).intercept { chain ->
            val result = chain.proceed()
            val activity = chain.thisObject as? Activity
            if (activity != null &&
                activity.javaClass.name == "com.tencent.mobileqq.search.activity.UniteSearchActivity"
            ) {
                // 搜索页可能还会重建一次内容，连填几次直到稳定。
                listOf(300L, 900L, 1600L).forEachIndexed { index, delay ->
                    mainHandler.postDelayed({
                        runCatching { QqBridge.applyPendingSearchKeyword(activity) }
                        if (index == 2) QqBridge.clearPendingSearchKeyword()
                    }, delay)
                }
            }
            result
        }
    }

    private var locProbeDone = false




    private fun hookActivityResume(module: ModernQQModule) {
        val method = Activity::class.java.getDeclaredMethod("onResume")
        module.hook(method).intercept { chain ->
            val result = chain.proceed()
            if (!locProbeDone && (chain.thisObject as? Activity)?.javaClass?.name ==
                "com.tencent.mobileqq.activity.SplashActivity"
            ) {
                locProbeDone = true
            }
            (chain.thisObject as? Activity)?.let { activity ->
                onActivityEvent(module, activity, hostEvent = true, event = "resume")
                if (isNativeMapPage(activity)) {
                    scheduleLocationSnapshot(activity, QqBridge.pendingLocationSnap)
                }
                if (isNativeLocationPicker(activity)) {
                    schedulePickerSnapshot(activity)
                }
            }
            result
        }
    }

    /**
     * 位置卡片缩略图：宿主 QQMapActivity 渲染完成后，把这扇窗口截成一张图存到缓存目录，
     * 我们的「位置卡片」下次渲染时就会带上真实的地图画面（与原生卡片一致）。
     */
    /** 位置详情页（宿主地图页）：两种候选类名，缩略图截图对它们都生效。 */
    private fun isNativeMapPage(activity: Activity): Boolean {
        val name = activity.javaClass.name
        return name == "com.tencent.biz.PoiMapActivity" ||
            name == "com.tencent.mobileqq.activity.QQMapActivity"
    }


    /** :map 进程里的轻量安装：只做「位置卡片缩略图」截图，不挂任何 UI hook。 */
    fun installMapSnapshot(module: ModernQQModule) {
        val method = Activity::class.java.getDeclaredMethod(
            "onWindowFocusChanged",
            Boolean::class.javaPrimitiveType,
        )
        module.hook(method).intercept { chain ->
            val result = chain.proceed()
            val hasFocus = chain.args.firstOrNull() as? Boolean == true
            val activity = chain.thisObject as? Activity
            if (hasFocus && activity != null && isNativeMapPage(activity)) {
                val path = activity.intent?.getStringExtra("modernqq_loc_snap")
                if (!path.isNullOrBlank()) {
                    scheduleLocationSnapshot(activity, java.io.File(path))
                }
            }
            result
        }
        Log.i(TAG, "map process snapshot hook installed")
    }

    private fun scheduleLocationSnapshot(activity: Activity, pending: java.io.File?) {
        val target = pending
        if (target == null) {
            Log.i(TAG, "location snapshot skipped: no pending target")
            return
        }
        if (target.isFile && target.length() > 0L) return
        mainHandler.postDelayed({
            runCatching {
                if (activity.isFinishing || activity.isDestroyed) return@postDelayed
                val window = activity.window ?: return@postDelayed
                val width = window.decorView.width
                val height = window.decorView.height
                if (width <= 0 || height <= 0) return@postDelayed
                val bitmap = android.graphics.Bitmap.createBitmap(
                    width,
                    height,
                    android.graphics.Bitmap.Config.ARGB_8888,
                )
                android.view.PixelCopy.request(
                    window,
                    bitmap,
                    { result ->
                        if (result == android.view.PixelCopy.SUCCESS) {
                            Thread {
                                runCatching {
                                    // 截中间一条 2:1 的地图区域，去掉顶部标题栏与底部按钮。
                                    val cropHeight = (width / 2).coerceAtMost(height)
                                    val top = ((height - cropHeight) / 2).coerceAtLeast(0)
                                    val cropped = android.graphics.Bitmap.createBitmap(
                                        bitmap,
                                        0,
                                        top,
                                        width,
                                        cropHeight,
                                    )
                                    target.parentFile?.mkdirs()
                                    java.io.FileOutputStream(target).use { output ->
                                        cropped.compress(
                                            android.graphics.Bitmap.CompressFormat.PNG,
                                            90,
                                            output,
                                        )
                                    }
                                    Log.i(TAG, "location snapshot saved: ${target.name}")
                                }.onFailure {
                                    Log.w(TAG, "location snapshot write failed: ${it.message}")
                                }
                            }.start()
                        } else {
                            Log.w(TAG, "location snapshot PixelCopy result=$result")
                        }
                    },
                    android.os.Handler(android.os.Looper.getMainLooper()),
                )
            }.onFailure { Log.w(TAG, "location snapshot failed: ${it.message}") }
        }, 1_600L)
    }

    /** 选点页（a3）：`QPublicFragmentActivity` + `PoiMapPartFragment`。 */
    private fun isNativeLocationPicker(activity: Activity): Boolean {
        if (activity.javaClass.name != "com.tencent.mobileqq.activity.QPublicFragmentActivity") return false
        val cls = activity.intent?.getStringExtra("public_fragment_class").orEmpty()
        return cls == "com.tencent.biz.map.poi.PoiMapPartFragment"
    }

    /**
     * 选点页截图：地图区占窗口上半部分，截一条 2:1 出来先存成 `_picker_pending.png`，
     * 等 `onActivityResult` 拿到坐标后由 `QqBridge` 改名成正式缩略图 —— 这样发送出去的位置卡片
     * 第一帧就带底图，不必等用户手动点开地图。
     */
    private fun schedulePickerSnapshot(activity: Activity) {
        val target = QqBridge.pickerSnapshotTarget() ?: return
        mainHandler.postDelayed({
            runCatching {
                if (activity.isFinishing || activity.isDestroyed) return@postDelayed
                val window = activity.window ?: return@postDelayed
                val width = window.decorView.width
                val height = window.decorView.height
                if (width <= 0 || height <= 0) return@postDelayed
                val bitmap = android.graphics.Bitmap.createBitmap(
                    width,
                    height,
                    android.graphics.Bitmap.Config.ARGB_8888,
                )
                android.view.PixelCopy.request(
                    window,
                    bitmap,
                    { result ->
                        if (result == android.view.PixelCopy.SUCCESS) {
                            Thread {
                                runCatching {
                                    val cropHeight = (width / 2).coerceAtMost(height)
                                    val top = ((height / 8).coerceAtLeast(0))
                                        .coerceAtMost((height - cropHeight).coerceAtLeast(0))
                                    val cropped = android.graphics.Bitmap.createBitmap(
                                        bitmap,
                                        0,
                                        top,
                                        width,
                                        cropHeight,
                                    )
                                    target.parentFile?.mkdirs()
                                    java.io.FileOutputStream(target).use { output ->
                                        cropped.compress(
                                            android.graphics.Bitmap.CompressFormat.PNG,
                                            90,
                                            output,
                                        )
                                    }
                                    Log.i(TAG, "picker snapshot saved")
                                }.onFailure {
                                    Log.w(TAG, "picker snapshot write failed: ${it.message}")
                                }
                            }.start()
                        } else {
                            Log.w(TAG, "picker snapshot PixelCopy result=$result")
                        }
                    },
                    android.os.Handler(android.os.Looper.getMainLooper()),
                )
            }.onFailure { Log.w(TAG, "picker snapshot failed: ${it.message}") }
        }, 1_200L)
    }

    private fun hookWindowFocus(module: ModernQQModule) {
        val method = Activity::class.java.getDeclaredMethod(
            "onWindowFocusChanged",
            Boolean::class.javaPrimitiveType,
        )
        module.hook(method).intercept { chain ->
            val result = chain.proceed()
            val hasFocus = chain.args.firstOrNull() as? Boolean == true
            if (hasFocus) {
                (chain.thisObject as? Activity)?.let { activity ->
                    onActivityEvent(module, activity, hostEvent = true, event = "focus")
                    if (activity.javaClass.name == "com.tencent.mobileqq.activity.QQMapActivity") {
                        scheduleLocationSnapshot(activity, QqBridge.pendingLocationSnap)
                    }
                }
            }
            result
        }
    }

    /**
     * QQ 的 QBaseActivity 把 startActivityForResult 交给
     * `JefsClass.checkAndDoSync(activity, intent, TeleScreenRunnable)` 做「离开 QQ」安全确认，
     * 会弹确认框且让结果拿不到。我们自己发起的照片/拍照/文件选择：
     * 直接把 TeleScreenRunnable 跑掉（它内部调用 startActivityForResultOriginal，
     * requestCode 保留），跳过确认框。
     */
    private fun hookExternalJump(module: ModernQQModule, classLoader: ClassLoader) {
        val method = runCatching {
            Class.forName("com.tencent.mobileqq.haoliyou.JefsClass", false, classLoader)
                .methods
                .firstOrNull { it.name == "checkAndDoSync" && it.parameterCount == 3 }
        }.getOrNull()
        if (method == null) {
            Log.w(TAG, "JefsClass.checkAndDoSync not found, external jump confirm stays")
            return
        }
        runCatching {
            module.hook(method).intercept { chain ->
                if (UiHost.consumeExternalLaunchExpectation()) {
                    val todo = chain.args[2] as? Runnable
                    if (todo != null) {
                        runCatching { todo.run() }
                            .onFailure { Log.w(TAG, "direct launch failed: ${it.message}") }
                        return@intercept null
                    }
                }
                chain.proceed()
            }
        }.onFailure { Log.w(TAG, "hook JefsClass failed: ${it.message}") }
    }

    /**
     * 照片选择 / 拍照 / 文件选择需要 Activity 结果：QQ 的返回结果最终会走到
     * `mqq.app.AppActivity.doOnActivityResult`（SplashActivity 重写后也调 super），
     * 这里把结果转发给 [UiHost.dispatchActivityResult]。
     */
    private fun hookActivityResult(module: ModernQQModule, classLoader: ClassLoader) {
        val intentClass = android.content.Intent::class.java
        val appActivityResult = runCatching {
            Class.forName("mqq.app.AppActivity", false, classLoader)
                .getDeclaredMethod(
                    "doOnActivityResult",
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType,
                    intentClass,
                )
        }.getOrNull()
        appActivityResult?.let { method ->
            runCatching {
                module.hook(method).intercept { chain ->
                    val activity = chain.thisObject as? Activity
                    val args = chain.args
                    if (activity != null && args.size >= 3) {
                        UiHost.dispatchActivityResult(
                            activity,
                            (args[0] as? Number)?.toInt() ?: 0,
                            (args[1] as? Number)?.toInt() ?: 0,
                            args[2] as? android.content.Intent,
                        )
                    }
                    chain.proceed()
                }
            }
        }
        // 新增：位置选点页（QQMapActivity）返回结果 → 组装位置消息发出。
        runCatching {
            val baseMethod = Activity::class.java.getDeclaredMethod(
                "onActivityResult",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                intentClass,
            )
            module.hook(baseMethod).intercept { chain ->
                val args = chain.args
                if (args.size >= 3) {
                    QqBridge.handleLocationPickerResult(
                        (args[0] as? Number)?.toInt() ?: 0,
                        (args[1] as? Number)?.toInt() ?: 0,
                        args[2],
                    )
                }
                chain.proceed()
            }
        }

        // 兜底：Activity.onActivityResult（部分路径可能不经过 doOnActivityResult）
        runCatching {
            val baseMethod = Activity::class.java.getDeclaredMethod(
                "onActivityResult",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                intentClass,
            )
            module.hook(baseMethod).intercept { chain ->
                val activity = chain.thisObject as? Activity
                val args = chain.args
                if (activity != null && args.size >= 3) {
                    UiHost.dispatchActivityResult(
                        activity,
                        (args[0] as? Number)?.toInt() ?: 0,
                        (args[1] as? Number)?.toInt() ?: 0,
                        args[2] as? android.content.Intent,
                    )
                }
                chain.proceed()
            }
        }
    }

    /**
     * QQ 的返回键实际走 `SplashActivity.doOnKeyDown(KEYCODE_BACK)` → `MainFragment.doOnKeyDown`，
     * 根本不会到 `onBackPressed`。这里在 SplashActivity 这一层截住，先交给我们的 Compose 返回处理。
     */
    private fun hookKeyDown(module: ModernQQModule, classLoader: ClassLoader) {
        val method = runCatching {
            classLoader.loadClass(MAIN_ACTIVITY).getDeclaredMethod(
                "doOnKeyDown",
                Int::class.javaPrimitiveType,
                android.view.KeyEvent::class.java,
            )
        }.getOrNull()
        if (method == null) {
            Log.w(TAG, "SplashActivity.doOnKeyDown not found")
            return
        }
        module.hook(method).intercept { chain ->
            val keyCode = chain.getArg(0) as? Int ?: -1
            val activity = chain.thisObject as? Activity
            val consumed = keyCode == android.view.KeyEvent.KEYCODE_BACK && activity != null &&
                UiHost.consumeBack(activity)
            if (consumed) {
                true
            } else {
                chain.proceed()
            }
        }
    }

    /**
     * @param hostEvent true 表示来自宿主自己的生命周期回调（不是我们排的重试），
     *   此时把登录重试计数归零 —— 宿主再次 resume/focus 说明登录态可能变了。
     */
    private fun onActivityEvent(
        module: ModernQQModule,
        activity: Activity,
        hostEvent: Boolean = false,
        event: String = "retry",
    ) {
        if (activity.javaClass.name != MAIN_ACTIVITY) return
        if (activity.isFinishing) return
        // 尽早把真实宿主 Activity 交给 QqBridge（runtime 探测/建群等链路在 UI 挂载前也要用）。
        runCatching { QqBridge.rememberHostActivity(activity) }
        if (event == "resume" || event == "focus") {
            val now = SystemClock.uptimeMillis()
            val map = if (event == "resume") lastResumeEventAt else lastFocusEventAt
            val previous = map[activity]
            if (previous != null && now - previous < DUPLICATE_EVENT_WINDOW_MS) return
            map[activity] = now
        }
        if (hostEvent) {
            loginRetryAttempts = 0
            // QQ 图片编辑器可能把调用方 Activity 重新拉起并带 PhotoConst.SINGLE_PHOTO_PATH。
            runCatching { QqBridge.handleNativeImageEditResultIntent(activity.intent) }
            // 冷启动：从通知点进来时 launcher intent 带会话 id（热启动走 hookNewIntent）。
            // 只在宿主自己的生命周期回调里读：读一次就会 removeExtra，重试时不必再碰。
            runCatching {
                if (!io.github.haperwu.modernqq.data.source.NavigationRequests.requestFromIntent(activity.intent)) {
                    handlePushIntent(activity.intent)
                }
            }
        }
        // 用户主动切到 QQ 原生界面后不要再补挂（UiHost 内部也会挡，这里省一次反射）。
        if (UiHost.isNativeUiMode()) {
            if (hostEvent) DiagLog.record(activity, "event=$event skipped: nativeUiMode")
            return
        }
        val loginState = hostLoginState(activity)
        if (!loginState.loggedIn) {
            if (hostEvent) {
                DiagLog.record(activity, "event=$event skipped: host not logged in (${loginState.detail})")
            }
            scheduleLoginRetry(module, activity)
            return
        }
        loginRetryAttempts = 0
        UiHost.ensureHosted(module, activity)
        // 息屏/后台期间暂缓的刷新和通知在回到前台时补齐。
        runCatching { QqBridge.onAppForeground() }
        runCatching { QqBridge.repostActiveNotifications() }
        runCatching { QqBridge.cleanupNativeChatNotifications() }
        runCatching { MsfWakeHook.onAppForeground(activity) }
    }

    /**
     * MiPush 离线推送点击：Intent 只带 chatType + uin，后台解析成真实 chatId 后
     * 交给 [NavigationRequests] 打开聊天页。
     */
    private fun handlePushIntent(intent: android.content.Intent?) {
        intent ?: return
        val nr = io.github.haperwu.modernqq.data.source.NavigationRequests
        val chatType = intent.getIntExtra(nr.EXTRA_PUSH_CHAT_TYPE, 0)
        val peerUin = intent.getLongExtra(nr.EXTRA_PUSH_UIN, 0L)
        if (chatType <= 0 || peerUin <= 0L) return
        intent.removeExtra(nr.EXTRA_PUSH_CHAT_TYPE)
        intent.removeExtra(nr.EXTRA_PUSH_UIN)
        Log.i(TAG, "mipush: resolve chat type=$chatType uin=$peerUin")
        Thread({
            val deadline = android.os.SystemClock.uptimeMillis() + 10_000L
            var chatId = QqBridge.chatIdForPushPeer(chatType, peerUin, allowLoad = true)
            while (chatId == null && android.os.SystemClock.uptimeMillis() < deadline) {
                runCatching { Thread.sleep(500L) }
                chatId = QqBridge.chatIdForPushPeer(chatType, peerUin, allowLoad = false)
            }
            if (chatId != null) {
                Log.i(TAG, "mipush: resolved type=$chatType uin=$peerUin -> $chatId")
                nr.request(chatId)
            } else {
                Log.w(TAG, "mipush: resolve failed type=$chatType uin=$peerUin")
            }
        }, "modernqq-push-route").apply { isDaemon = true }.start()
    }

    /**
     * 未登录：把挂载推迟到下一次重试。
     *
     * 节流：同一时刻只排一个延迟任务，间隔固定 [LOGIN_RETRY_INTERVAL_MS]，
     * 单轮最多 [LOGIN_RETRY_MAX_ATTEMPTS] 次（宿主再触发 onResume 会重新开始计数）。
     */
    private fun scheduleLoginRetry(module: ModernQQModule, activity: Activity) {
        synchronized(this) {
            if (loginRetryScheduled) return
            if (loginRetryAttempts >= LOGIN_RETRY_MAX_ATTEMPTS) {
                if (loginRetryAttempts == LOGIN_RETRY_MAX_ATTEMPTS) {
                    loginRetryAttempts++
                    Log.w(TAG, "host still not logged in after $LOGIN_RETRY_MAX_ATTEMPTS retries; wait for next host event")
                    DiagLog.record(null, "login retry exhausted after $LOGIN_RETRY_MAX_ATTEMPTS attempts")
                }
                return
            }
            loginRetryScheduled = true
            loginRetryAttempts++
            if (loginRetryAttempts == 1) {
                Log.i(TAG, "host not logged in yet; keep native ui and retry every ${LOGIN_RETRY_INTERVAL_MS}ms")
            }
        }
        mainHandler.postDelayed(
            {
                synchronized(this) { loginRetryScheduled = false }
                if (activity.isFinishing) return@postDelayed
                runCatching { onActivityEvent(module, activity) }
                    .onFailure { Log.w(TAG, "login retry failed: ${it.message}") }
            },
            LOGIN_RETRY_INTERVAL_MS,
        )
    }
}
