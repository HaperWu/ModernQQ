# QQ 适配说明

本文说明 ModernQQ 为什么能从宿主 TIM 换到宿主 QQ、两者到底差在哪、以及适配策略与后续升级注意点。

**一句话**：QQ 与 TIM 是同一套 NT 内核的两个产品外壳，`mqq.app.MobileQQ` / kernel / QRoute 链路基本共用，
所以「换包名 + 换启动 Activity + 换 provider authority + 重新扫混淆名」就能复用绝大部分桥接代码；
**差异集中在产品层（版本号、权限、组件名、落盘目录）**，这些必须由候选列表 + 分层回退来兜。

- 宿主包名：`com.tencent.mobileqq`
- 实测基线：**QQ 9.3.75（versionCode 16920）**；已验证兼容 **QQ 9.3.95（versionCode 17218，Android 17）**
- 模块作用域：`app/src/main/resources/META-INF/xposed/scope.list` = `com.tencent.mobileqq`
- 日志 TAG：`ModernQQ`（启动时会打 `ModernQQ host com.tencent.mobileqq 9.3.75 (16920)`）

---

## 1. 与 TIM 的差异对照

| 维度 | TIM（上游宿主） | QQ（当前宿主） | 影响 |
|---|---|---|---|
| 包名 | `com.tencent.tim` | `com.tencent.mobileqq` | 一处常量：`HostPaths.PACKAGE`；路径、prefs、intent 类名全部派生 |
| 启动 / 主框架 Activity | `com.tencent.mobileqq.activity.SplashActivity` | `com.tencent.mobileqq.activity.SplashActivity` | **同名，可直接复用** `QqUiHook.MAIN_ACTIVITY` |
| 应用上下文 / 运行时 | `mqq.app.MobileQQ`、`peekAppRuntime()` | 同 | 登录守卫、dataLine、db 路径代码无需改 |
| Kernel / NT 服务 | `IKernelMsgService`、`IKernelGroupService` … | 同接口、同语义 | 桥接主体可复用；**产品级禁用码 `-10122` 的命中面不同** |
| QRoute / 仓库 API | `TroopOperationRepo`、`IEmojiManagerService`… | 同 | 优先通道不变 |
| FileProvider | `com.tencent.tim.fileprovider` / `.external.fileprovider` | `com.tencent.mobileqq.fileprovider` / `.external.fileprovider` | 只能来自 `HostPaths.FILE_PROVIDER_AUTHORITIES`，不要硬编码 |
| 磁盘目录 | `Android/data/com.tencent.tim/Tencent/Tim/...` | `Android/data/com.tencent.mobileqq/Tencent/QQ_Images/...`（历史上也出现过 `Tencent/QQ/...`） | 走**候选列表**，命中即用，全不命中只是少张图 |
| 进程集合 | 相对简单 | 多进程：`:qzone`、`:msf`、`:qzone_plugin`、`:openSdk` 等 | 只在主进程装 hook，否则子进程可能被类初始化顺序带崩 |
| 版本节奏 | 4.1.x 起 | 9.3.x 起（16920 为基线） | 混淆名/字段名差异更大，必须接口优先 |
| 产品权限 | TIM 版 prodID | QQ 正式版 prodID | 同一 kernel 命令在两边的可用性不同，失败返回 `-10122` |

---

## 2. 适配策略

### 2.1 Activity 接管（`xposed/QqUiHook.kt`）

只处理 `SplashActivity`（QQ 的主框架页 / 登录页），其它 Activity 暂时保留 QQ 原样。

- `onResume`：首帧进入主界面时挂载（QQ 在 `onCreate` 里 `setContentView`，`onResume` 时 decorView 已就绪）；
- `onWindowFocusChanged(true)`：补挂一次，防止 QQ 之后重建/替换界面把覆盖层冲掉；
- **QQ 9.3.95 / Android 17 起**：只 hook 框架 `Activity.onResume` / `Activity.onWindowFocusChanged` 抓不到回调（UI 不接管、也无登录重试日志）。除框架 hook 外，还在宿主声明的 `mqq.app.AppActivity.onResume`、`mqq.app.AppActivity.onWindowFocusChanged`、`SplashActivity.onWindowFocusChanged` 上补 hook，并做 300ms 事件去重；日志会输出 `hookHostLifecycle <class>: onResume/onWindowFocusChanged/...`。
- 返回键：QQ 走 `SplashActivity.doOnKeyDown(KEYCODE_BACK)` → `MainFragment.doOnKeyDown`，**不到 `onBackPressed`**，
  所以必须在 `SplashActivity` 这一层截住，先交给 Compose 的返回分发；
- `doOnActivityResult` / `newIntent` / 外部跳转（`JumpActivity`）同样在这一层接。

### 2.2 登录前不挂载 UI 的守卫

QQ 的 `SplashActivity` **同时承载登录页**，未登录时 decorView 里还是登录视图；
这时候挂 Compose 会白屏（数据源拿不到 uid/puin，所有 `Qq*Source` 都返回空）。

守卫实现（`QqUiHook.isHostLoggedIn()`）：

```
mqq.app.MobileQQ.sMobileQQ
  → peekAppRuntime()
  → getCurrentUid() / getCurrentUin()
```

两者任一非空才算已登录；拿不到运行时一律当**未登录**（保持 QQ 原生界面）。
未登录时按 **≤1 次/秒** 重试，单轮上限 180 次（约 3 分钟）；宿主再次 resume/focus 时计数归零重来，
登录成功后下一次重试自然挂上。

> 不要为了「让它早点挂上」把重试调密：登录页上高频反射 `peekAppRuntime` 只会拖慢 QQ 自己的登录流程。

### 2.3 主进程过滤

`ModernQQModule.onModuleLoaded` 记录 `param.processName`（libxposed 102 的 `PackageReadyParam` **没有** processName），
`onPackageReady` 里比对：

```kotlin
if (!processName.isNullOrEmpty() && processName != TARGET_PACKAGE) {
    Log.i(TAG, "skip non-main process $processName")
    return
}
```

processName 为空时按主进程处理（保持旧行为）。多进程宿主里这条过滤是必需的——子进程没有 Activity，
装一遍 hook 既无意义，又可能因为类初始化顺序差异直接把进程带崩。

### 2.4 混淆名：接口优先 + 签名扫描 + 分层回退（`xposed/QqCompat.kt`）

QQ 的混淆名**随版本变化**（JADX 合成的字段名运行时并不存在，例如 `c.a.f118264c` 就踩过坑）。
`QqCompat` 统一收口「找类/找方法」，调用方只写语义，不写混淆名：

1. **接口优先**：能用 QRoute 接口（`IFavroamingManagerService`、`IEmojiManagerService`…）就不碰实现类；
2. **签名扫描**：必须拿实现类时，按「参数类型 + 返回类型 + 方法名关键字」在候选类里扫，而不是按混淆名写死；
3. **分层回退**：扫不到就退到下一层通道（kernel → OIDB/SSO → 本地实现），每层失败都 `try/catch` + 日志，返回 null/false。

配套原则（沿用上游）：所有桥方法**失败返回 false/null、打日志、不抛到 UI**；独立 App 形态（source 全 null）必须能跑空态。

### 2.5 FileProvider 与文件外发

QQ 9.3.75 manifest 实测存在：

- `com.tencent.mobileqq.fileprovider`
- `com.tencent.mobileqq.external.fileprovider`

`HostPaths.FILE_PROVIDER_AUTHORITIES` 是唯一来源。取 URI 的顺序：

1. `com.tencent.mobileqq.utils.kapalaiadapter.FileProvider7Helper.getUriForFile(Context, File)`（QQ 自己的封装，最稳）；
2. 反射 `androidx.core.content.FileProvider.getUriForFile(...)`，逐个 authority 试。

拿到 `content://` 后 `ACTION_VIEW` + `setDataAndType(mime)` + `FLAG_GRANT_READ_URI_PERMISSION` + `FLAG_ACTIVITY_NEW_TASK`。

> 换宿主时最容易漏的就是这里：authority 写死成 `com.tencent.tim.*` 会让「打开文件」静默失败（只有日志，没有异常）。

### 2.6 落盘目录用候选列表（`HostPaths`）

| 用途 | 候选（按序试） |
|---|---|
| 头像缓存 | `Tencent/QQ_Images/head/_hd` → `Tencent/QQ/head/_hd` → `Tencent/Tim/head/_hd` → `/data/data/<pkg>/files/head/_hd` |
| 短视频缓存 | `Tencent/QQ_Images/shortvideo` → `Tencent/QQ/shortvideo` → `Tencent/Tim/shortvideo` |

前两个是 QQ 的布局，第三个是 TIM 时代留下的历史布局（同目录结构，命中也不冲突）。
**全都不命中只允许表现为「少一张图/一段视频」**，不能抛异常、不能阻塞首屏。

### 2.7 桥接通道优先级（与宿主无关，但 QQ 下更容易撞墙）

1. QQ 自己的 QRoute / 仓库 API（与 QQ 原生功能同款，最可靠）；
2. Kernel / NT 原生接口（部分命令返回 `-10122 Product does not have permission`）；
3. 旧版 OIDB / servlet / SSO proto（如 `0x89a_0`、`FavEmoRoamingHandler`、`ProfileService.Pb.ReqSystemMsgAction.Friend`）；
4. 最后才自实现（HTTP 下载、本地 DB 操作）。

QQ 正式版对部分 kernel 命令的产品权限比 TIM 更紧，遇到 `-10122` 时**不要硬刚**，直接降级到下一层通道。

---

## 3. 已知差异导致的降级

| 场景 | 表现 | 处理 |
|---|---|---|
| kernel 命令被产品禁用（`-10122`） | 该能力失败 | 走 QRoute / 旧 OIDB；仍失败则 UI 显示失败提示或置灰 |
| 二级页（我的收藏 / 我的文件 / 钱包 / 服务 / 标签 / 公众号 / 表情包）尚无 QQ 侧数据源 | 示例数据 | 保持空态/示例态，不崩溃 |
| 通话页 | 仍用 QQ 原生 UI | 由「进入原生 QQ 页面」入口承接 |
| 合并转发记录内视频 | 内核 `getVideoPlayUrlV2` 在 inner/root 上下文返回 `code=4` | 占位卡片 + 「视频暂无法播放」，不要反复 Hook QQ 内部下载器 |
| 输入法 / 窗口焦点 | QQ 与 TIM 的窗口层级不同，个别场景 IME 需重绑 | 统一走 `ChatImeController`，不要在页面里散落 `show()/restartInput()` |
| 混淆类缺失 | 某个反射点 `ClassNotFoundException` | `QqCompat` 分层回退；日志保留类名关键字，便于下一版补 |

---

## 4. 版本升级检查清单（换 QQ 版本时按顺序过一遍）

1. **启动 Activity 是否还是 `com.tencent.mobileqq.activity.SplashActivity`**（Manifest 里 launcher activity）；
2. **FileProvider authority** 是否仍为 `com.tencent.mobileqq.fileprovider` / `.external.fileprovider`；
3. **登录守卫**是否仍能取到 `mqq.app.MobileQQ.sMobileQQ.peekAppRuntime()` 的 uid/uin；
4. **进程名**是否有新增子进程（`ps -A | grep com.tencent.mobileqq`），主进程名是否仍是包名本身；
5. **kernel 服务接口**是否有方法增删（`IKernelMsgService` 等），`-10122` 的命中面是否扩大；
6. **QRoute 接口实现类**是否改名（用 `QqCompat` 的签名扫描跑一遍，看哪些回退被触发）；
7. **落盘目录**是否新增（补 `HostPaths` 候选列表，别改已有顺序）；
8. 真机回归：登录 → 首页会话 → 聊天收发 → 群文件 → 群管理 → 通知跳转，
   日志 `ModernQQ` 里不应出现未捕获异常或成片 `not found`。

> 升级后**先把新版本号打进日志**（`ModernQQ host <pkg> <versionName> (<versionCode>)`），
> 排障时第一眼看的就是这一行——文档里写的「9.3.75 实测」只对得上那一版。

---

## 5. 排障入口

```bash
# 宿主版本与挂载结果
adb logcat -d | grep -aE 'ModernQQ (host|QQ lifecycle hooks installed|mount|skip non-main process)'

# 桥接失败（类/方法找不到、产品权限）
adb logcat -d | grep -aE 'ModernQQ .*(not found|-10122|failed|no host context)'
```

常见现象与首选怀疑点：

- **白屏 / 只有原生界面**：登录守卫没过（未登录或 `peekAppRuntime` 返回 null），看 `mount` 与重试日志；
- **挂上又被覆盖**：QQ 重建了 decorView，看 `onWindowFocusChanged` 补挂是否执行；
- **打开文件无反应**：FileProvider authority 或 `FileProvider7Helper` 签名变了；
- **某个功能整体失效、日志里成片 `-10122`**：产品权限收紧，降到 QRoute/旧 OIDB；
- **子进程崩溃**：主进程过滤失效（processName 取不到时按主进程处理，需重新确认判定来源）。

---

## 6. LSPosed 侧：模块为什么"装了却完全不加载"

这一段是 ModernQQ 首次上机踩出来的坑，换设备/换 LSPosed 版本时照单排查。

### 6.1 必须依赖 `libxposed:service`（否则静默不加载）

LSPosed 2.x 靠**清单里的 Service Provider** 识别"新 API 模块"：

```xml
<provider android:name="io.github.libxposed.service.XposedProvider"
          android:exported="true"
          android:authorities="<applicationId>.XposedService" />
```

这个 provider 由 `io.github.libxposed:service` 的 AAR 清单合并进来。只写
`compileOnly("io.github.libxposed:api")` 的模块（本项目的旧状态、以及多数"参考实现"）
**能编译、能装、db 里也有行、`lspctl status` 也把它算作 installed+enabled，
但框架在解析阶段就把它丢掉**：宿主进程里连 `onModuleLoaded` 都不会回调，
LSPosed 日志里一行都不提，logcat 也没有任何报错。当前 `app/build.gradle.kts`：

```kotlin
compileOnly("io.github.libxposed:api:102.0.0")        // 编译期 API
compileOnly("io.github.libxposed:annotation:1.0.0")
implementation("io.github.libxposed:service:102.0.0") // 运行期 provider（必须 implementation）
```

验证方式：`aapt2 dump xmltree --file AndroidManifest.xml app-release.apk | grep XposedProvider`。

### 6.2 无 LSPosed 管理器时如何启用

设备上只有 zygisk 模块、没有 manager APK 时，直接改
`/data/adb/lspd/config/modules_config.db`（`tools/lspd_enable.py` 已封装）：

- `modules(module_pkg_name, apk_path)`：**APK 路径每次重装都会变**（`/data/app/~~<hash>/<pkg>-<hash>/base.apk`），
  重装后必须更新，否则框架按旧路径打开失败；
- `modules_state(module_pkg_name, user_id, enabled, scope_request_blocked)`：`enabled=1`；
- `scope(module_pkg_name, app_pkg_name, user_id)`：`app_pkg_name='com.tencent.mobileqq'`。

改写要点：先 `wal_checkpoint(TRUNCATE)` 再单文件推回，并删掉 `-wal`/`-shm`，否则旧 WAL 覆盖。
`modules` 行一般由 LSPosed 的 PMS hook 在安装时**自动**写入，人工只需补 state/scope。
另外 `/data/adb/modules/zygisk_lsposed/manager.apk` 就是官方管理器，可直接 `adb install` 用 UI 核对。

### 6.3 用 `am start` 启动宿主可能绕过注入

ColorOS/OPPO 的 AppQuickStart 会**预热**（`TRANSACTION_IOPGP_PRELOAD`）冷启动进程，
预热出来的进程不经过 Zygisk 注入，于是模块日志一行都没有——看起来像"模块坏了"。
验证时让**用户从桌面正常点开 QQ**，或用 boot 后的自然启动；`am force-stop` +
`am start` 只适合测"宿主是否崩溃"，不适合判断注入是否生效。

### 6.4 模块加载成功的日志长相

```
I ModernQQ: onModuleLoaded process=com.tencent.mobileqq systemServer=false
I ModernQQ: host com.tencent.mobileqq 9.2.55 (12840)
```

挂载成功判定不看日志，看窗口层级：

```bash
adb shell uiautomator dump /sdcard/ui.xml && adb shell cat /sdcard/ui.xml | head -c 400
# 期望：package="com.tencent.mobileqq" 的 FrameLayout 下挂着一个
#       class="androidx.compose.ui.platform.ComposeView"（drawing-order 在宿主 content 之上）
```

宿主 `content` 不清空、只在其上层叠 ComposeView 是刻意的：清空会让 QQ 自己的
Fragment/ViewModel 在 `onResume` 里 NPE。
