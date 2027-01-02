## 17. Glass 顶栏开启渐进模糊带，消息页底栏索引持锁顶栏滚动态（issue #22，2027-01-02）

- **背景**：issue #22 反馈消息页从顶部点底栏未读红点（`ChatListJumpRequests.requestJump` → `lazyListState.animateScrollToItem`）时顶栏模糊消失、停稳后才出现。PR #23 携带的尝试提交 `e215f9e` 只传了 `isContentScrolled = canScrollBackward || isScrollInProgress`，作者注明仍未解决。
- **选择**：
  1. `HyperTopAppBar` 非高斯模糊分支的 `GlassTopAppBar` 显式传 `progressiveBlur = true`，用 miuix `progressiveTextureBlur` 渐进模糊带替代默认 `progressiveBlur = false` 的 90% 白 `bandBrush`（后者没有模糊且文字会透出）；「高斯模糊」开关开启的分支保持原逻辑提前返回不变。
  2. `ChatMiuix` 的 `LaunchedEffect(jumpRequests)` 在 `animateScrollToItem(targetIndex)` 期间及结束后 150ms 内把 `programmaticJumping` 置真（`try/finally` 保证取消时复位），`listScrolled` 改为 `programmaticJumping || canScrollBackward || isScrollInProgress`。
- **原因**：`animateScrollToItem` 有启动延迟（真机约 35ms）且内部含 snap+短动画，短跳总时长可短至 230ms，叠加 miuix `maskProgress` 100ms 淡入后在动画前半段遮罩接近透明，停稳后才拉满；仅靠 `isScrollInProgress` 在启动与停稳边界存在 false 窗口。显式 `progressiveBlur = true` 保证遮罩是真实模糊而不是透出卡片的半透明色带。
- **影响文件**：`app/src/main/java/io/github/haperwu/modernqq/ui/component/miuix/hyper/HyperTopAppBar.kt`、`app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatMiuix.kt`。
- **代价/边界**：所有使用 `HyperTopAppBar` 且顶栏风格为 Glass（非 Gaussian）的页面模糊带由白色渐变改为渐进模糊；Material UI 顶栏无此模糊带无需同步改；其他页面的短程程序化滚动未逐个加 `programmaticJumping` 锁，后续若发现同类问题可按同样模式收敛。

## 16. Zygisk / LSPosed 双模式（2027-01-01）

- **背景**：需要同一个 APK 既作为 LSPosed 模块，又作为 KernelSU/Magisk Zygisk 模块加载 QQ；不能把 libxposed API 打包进 APK 来规避依赖，也不能改 `XposedModule.hook()` 的 final 签名。
- **选择**：抽出中立 `hook/HookApi.kt`（`HookHost/HookBuilder/HookHandle/ChainTarget/Proceed` 等）；`XposedHookHost` 只是适配器；30 个调用点全部迁移。`ModuleLifecycle` 接收中立 `PackageReadyInfo`；`HostState` 保存宿主 ClassLoader/状态，QqBridge 等不再引用 `ModernQQModule`。LSPosed 入口只转发生命周期。
- **Zygisk 实现**：`app/src/main/cpp/zygisk.cpp` 使用 Zygisk API v4、LSPlant + Dobby；`preAppSpecialize` 过滤包名和子进程，`postAppSpecialize` 加载 payload APK/DEX 并 hook `Instrumentation.callApplicationOnCreate`；每个目标方法只装一次 LSPlant hook，由 `ZygiskHookHost` 的注册表维护多回调优先级链和 backup。R8 keep 入口/JNI 回调。
- **设置与防护**：Zygisk 不能读模块 App 私有目录；companion 只固定读取 `/data/user/<userId>/io.github.haperwu.modernqq/shared_prefs/settings.xml`，并在 `preAppSpecialize` 预读缓存（API v4 的 companion 仅在该阶段可连接）。`ModuleLifecycle` 通过进程级 `System.getProperties()` 的 `modernqq.loader.backend` 做 backend claim，防止 LSPosed/Zygisk 双重注入。`UiHost.attachToDecor` 每次重挂前补挂 ViewTree owner，避免 decor/Activity 替换后 ComposeView 找不到 LifecycleOwner。
- **影响文件**：`app/src/main/java/io/github/haperwu/modernqq/hook/`、`xposed/{ModuleLifecycle,HostState,XposedHookHost,ModernQQModule,UiHost}.kt` 及所有 hook 文件、`zygisk/`、`app/src/main/cpp/`、`app/proguard-rules.pro`、`tools/package_zygisk.py`、`tools/gen_host_paths_header.py`、`app/build.gradle.kts`、`app/src/main/resources/META-INF/xposed/module.prop`。
- **约束/风险**：双加载器必须使用同一构建 APK（不同 APK 的资源 ID 可能不同，造成 ViewTree owner 失配）；`:map` 截图 hook 与完整卸载模块 App 已在 v1.1.4（37）真机验收通过。不要把 `io.github.libxposed:api` 改为 implementation，继续 compileOnly；service 依赖不可省。

## 15. v1.1.3 交接决策（2026-12-31）

- **「两次返回退出」做成可选开关（默认关）**
  - 背景：用户要求消息首页返回第一次提示、再按一次才退出。
  - 选择：新设置项 `enableDoubleBackExit`（prefs key `enable_double_back_exit`，默认 false，加入 `UI_SETTINGS_KEYS`），主题设置页 Material + Miuix 双 UI 提供开关；`ui/MainActivity.kt` 的 `MainScreenBackHandler` 仅在 `Route.Main && backStackSize()==1 && selectedPage==0` 且开关开启时生效：第一次返回记时间并 Toast「再按一次返回退出」，`DOUBLE_BACK_EXIT_WINDOW_MS = 2000L` 内再返回才 `activity.moveTaskToBack(true)`；非首页页面返回仍先 `animateToPage(0)`。
  - 原因：不改变默认返回手感；退出走 `moveTaskToBack` 而非 kill，保持 QQ 后台存活。
  - 影响文件：`ui/MainActivity.kt`、`ui/ModernQQRoot.kt`、`ui/viewmodel/MainActivityUiState.kt`、`ui/viewmodel/MainActivityViewModel.kt`、`ui/viewmodel/SettingsViewModel.kt`、`ui/screen/settings/SettingsUiState.kt`、`ui/screen/colorpalette/ColorPaletteUiState.kt`、`ui/screen/colorpalette/ColorPaletteScreen.kt`、`ui/screen/colorpalette/ColorPaletteScreenMaterial.kt`、`ui/screen/colorpalette/ColorPaletteScreenMiuix.kt`、`data/repository/SettingsRepository.kt`、`data/repository/SettingsRepositoryImpl.kt`、`app/src/main/res/values/strings.xml`。

- **issue #1/#2/#7 的处理策略：只改代码确认存在的缺口，已实现项保留不动**
  - 背景：用户指定处理 #1（系统推送通知）、#2（聊天页）、#7（图片展示）。
  - 选择：① `NativeNotifyHook.SUPPRESS_CHANNELS` 与 `QqBridge.NATIVE_CHAT_CHANNELS` 加入 `CHANNEL_ID_THIRD_PUSH_MSG`（厂商推送 HMS/OPush 的「新消息通知」channel）；② `QqBridge.timNotificationIconRes()` 改用 `notifyContext()` 的宿主包名查图标候选（`qui_notify`/`notification_icon`/`qq_notification_icon`/`icon_recent_lbs_hello_notify_small`/`notification_icon_small`，drawable/mipmap），兜底 `applicationInfo.icon` 再 `stat_notify_chat`；③ 新增 `QqBridge.resolveSenderDisplayName(record, chatId, senderUid, senderUin, isGroup)`，跳过与 QQ 号相同的占位值、群聊查 `groupMembersCache[groupCode]?.list`、单聊回落 peerName，接入 `mapMsgRecord` 与 `notifyPreview(record, chatId)`；④ `ChatDetailScreen.openArkCard` 将 http(s) 链接一律先交 `ExternalLink.open`（Custom Tabs / QQ 浏览器），失败再交宿主 `openArkUrl`，非 http 的 QQ scheme 才走宿主 `openArkUrl`/`openArkJumpUrl`；⑤ #1-2/#1-4/#1-5/#1-6/#7-1/#2-2/#7-2/#7-3 核对已在 v0.9.6+（`01a203b`）实现，未改代码。
  - 原因：QQ JumpActivity 对普通网页链接常启动后自行销毁；厂商推送 channel 不在压制/清理集合导致重复与 TIM 图标；群成员 record 里 sender 名是 QQ 号占位。
  - 影响文件：`xposed/NativeNotifyHook.kt`、`xposed/QqBridge.kt`、`ui/screen/chat/ChatDetailScreen.kt`。

- **发布门禁与「设备离线」处理**
  - 背景：v1.1.3 发布时 `adb devices` 无设备（`7d047e79` 离线）。
  - 选择：构建、commit/tag、push、两仓库 release、文档照常完成，但在 HANDOFF/TODO/汇报中明确写「未做 v1.1.3 装机验证」，不把未做写成已做；装机验证作为下一步唯一最小任务。
  - 原因：发布物与仓库状态可追溯；真机结论必须来自实际日志/截图。
  - 影响文件：`HANDOFF.md`、`TODO.md`。

- **GitHub 推送网络 workaround**
  - 背景：本机 `github.com` DNS 返回不可达 IP `57.155.223.240`，直接 `git push` 两次超时/SSL EOF；`api.github.com` 与 `gh release` 正常。
  - 选择：`git -c http.curloptResolve=github.com:443:140.82.113.3 push origin main`（tag 同参数），再用同参数 `ls-remote` 核对远端指向；不改 hosts、不写 git config。
  - 原因：Git 2.56.1 支持 `http.curloptResolve`；按次覆盖，避免污染全局配置与 DNS。
  - 影响文件：无（命令级 workaround，写入 HANDOFF）。

- **发布流程（延续既有约定，本轮再次确认）**
  - 顺序：bump `app/build.gradle.kts` 与 `app/src/main/resources/META-INF/xposed/module.prop` → `./gradlew :app:assembleRelease --console=plain` → commit `release: vX (versionCode N)` + tag `N-vX` → push → 两仓库 `gh release` 上传 `ModernQQ-vX.apk` → 真机 install/verify（离线则注明待补）→ docs commit（`docs: vX 发布记录`）→ push。
  - 影响文件：`app/build.gradle.kts`、`app/src/main/resources/META-INF/xposed/module.prop`、`HANDOFF.md`、`TODO.md`。

## 14. Material3TIM v0.3.0 → ModernQQ 迁移策略（2026-12-19）

- 背景：上游 `linx3141/Material3TIM` v0.2.0（`ab6d869`）→ v0.3.0（`404215d`）共 58 个 commit、125 个文件、+14,081/-1,725；ModernQQ 已独立演化到 0.9.7，架构与命名均以 ModernQQ 为准。
- 选择：继续按「不 cherry-pick、不整目录覆盖」手工落逻辑；上游 `TimBridge`/`Material3TIM`/`TIM` 命名映射到 `QqBridge`/`ModernQQ`/`QQ`；保留版本号/签名/module.prop/包名；参考目录 `Material3TIM/` 只 fetch 不 checkout。
- 原因：上游 v0.3.0 的核心大改（通知接管/多账号/频道页/输入区重构）与 ModernQQ 现有实现（VHAqq 迁移后的语音输入、已删除的自建通知等）耦合度高，整文件覆盖会破坏现有功能。
- 执行顺序：P0 低风险视觉/常量 → P0 中等风险（乐观消息/头像/日志）→ P0 高风险（滚动恢复/输入区）→ P1 → P2；每批单独构建并更新 HANDOFF/TODO。
- 影响文件：见 `docs/Material3TIM-v0.3.0迁移.md`；本批涉及 `ChatMaterial.kt`、`ChatMiuix.kt`、`SwipeToReplyRow.kt`、`strings.xml`。

## 13. 删除语音「转文字」选项（2026-12-19）

- 背景：用户要求删掉按住说话浮层里的「转文字」入口（m25887）。
- 选择：只保留 UI 侧取消与发送两区（`VoiceHoldZone { Send, Cancel }`）；移除 `onTranscribeVoiceRecord` 接线、浮层转文字胶囊及相关文案；保留 `QqBridge.stopVoiceRecordAsText` / `MessageSource.stopVoiceRecordAsText` 作为不接线的内核能力（以后需要可再接）。
- 影响文件：`VoiceRecordOverlay.kt`、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`、`res/values/strings.xml`。

## 12. VHAqq P2 语音方案（2026-12-19）

- 背景：VHAqq 0.9.5–0.9.11 把语音从「系统录音机」改为应用内 MediaRecorder，并补 QQ 风格按住说话与转文字。
- 选择：照搬 VHAqq 的「UI 状态在 ChatDetailScreen + 录音/发送/转文字在 QqBridge」两层结构；`MessageSource` 只加 4 个方法（startVoiceRecord/stopVoiceRecord/stopVoiceRecordAsText/cancelVoiceRecord）保持独立 App 默认可控；录音浮层抽到 `ChatDetailScreen` 同级 `VoiceRecordOverlay`，Material/Miuix 只渲染输入栏与转交手势；`ChatComposerState.voiceMode` 放共享状态，保证切换 UI 模式不丢。
- 原因：与 P0/P1 一致，两套 UI 行为一致、桥接失败不抛 UI；转文字走 QQ 内核 `translatePtt2Text`（不自行接 ASR），失败保留原语音。
- 影响文件：`xposed/QqBridge.kt`、`data/source/AppDataSources.kt`、`ui/screen/chat/{ChatComposerState,ChatDetailScreen,ChatDetailMaterial,ChatDetailMiuix,VoiceRecordOverlay}.kt`、`res/values/strings.xml`、`AndroidManifest.xml`。

# 关键决策记录

## 决策 1：在仓库根做干净 fork，上游 `Material3TIM/` 只读保留
- 背景：需求是「参考 Material3Tim 做 QQ 版」，上游是 TIM（`com.tencent.tim`）的完整实现，231 个源文件 / 77,846 行 Kotlin，`TimBridge.kt` 就有 22,601 行。
- 选择：`rsync -a --exclude build --exclude .gradle --exclude .git --exclude local.properties Material3TIM/ ./` 把工程提升到仓库根，改名后形成独立仓库；`Material3TIM/` 原样保留在 `.gitignore` 里当只读参考。
- 原因：改名的改动面极大（`material3tim` 1,618 处、`M3Tim` 38、`TimBridge` 120、`Tim*Source` 14 个类），如果就地改上游参考，以后既无法 diff 也无法回退，还会污染上游分析基线。
- 影响文件：仓库根全部（`tools/rename_to_modernqq.py` 是这次改名脚本，留档备查）

## 决策 2：Xposed 依赖必须包含 `implementation("io.github.libxposed:service:102.0.0")`
- 背景：模块装到设备、`modules_config.db` 三张表都写对了、`lspctl status` 也认作 installed+enabled，但 QQ 进程里**一行日志都没有**，`onModuleLoaded` 从不回调。
- 选择：
  ```kotlin
  compileOnly("io.github.libxposed:api:102.0.0")
  compileOnly("io.github.libxposed:annotation:1.0.0")
  implementation("io.github.libxposed:service:102.0.0")   // 带出 XposedProvider
  ```
- 原因：LSPosed 2.x 用清单里的 `<provider android:name="io.github.libxposed.service.XposedProvider" authorities="<applicationId>.XposedService">` 识别「新 API 模块」。该 provider 由 `service` artifact 的 AAR 清单合并进来。上游 Material3TIM 只 `compileOnly(api)`，所以直接照抄必挂（而且框架是**静默丢弃**，没有任何报错，极难排查）。对照模块 HMA（`com.tsng.hidemyapplist`）和用户的 `qqmoremd` 都有这个 provider。
- 验证：`aapt2 dump xmltree --file AndroidManifest.xml app/build/outputs/apk/release/app-release.apk | grep XposedProvider` → `exported=true`、`authorities="io.github.haperwu.modernqq.XposedService"`
- 影响文件：`app/build.gradle.kts:112-116`

## 决策 3：头像先走 `getWrapperSession().getAvatarService()`，再补 URL CDN 兜底
- 背景：两个独立故障叠加。①`IKernelService.getAvatarService()` 在 QQ 上返回混淆接口 `com.tencent.qqnt.kernel.api.h`（只有 `getAvatarPath` / `getGroupAvatarPath` 两个方法），实现类 `com.tencent.qqnt.kernel.api.impl.c` **没有** `getService()`，所以上游 `avatarService.getService()` 永远抛异常 → `nativeAvatarService = null` → 连下载都触发不了。②即使拿到原生服务，QQ 的 `getAvatarPath*` **只返回已落盘缓存**、从不下载；而 QQ 原生界面被我们接管后不再渲染头像，缓存必然为空。
- 选择：
  1. `QqCompat.nativeAvatarService(kernelService, classLoader)`（`QqCompat.kt:479`）三档回退：`kernel.getWrapperSession()` → `session.getAvatarService()` → 旧 `getService()` → 按返回类型在 kernel 上泛扫 getter。
  2. `QqBridge.avatarCdnPath()`（`QqBridge.kt:2307`）作为最后一档：用 `q1.qlogo.cn`（单聊，按 uin）/ `p.qlogo.cn`（群）直接拉图，落到 `cacheDir/modernqq_avatar/<md5(url)>.png`，完成后触发 `scheduleLiveChatsRefresh()`，本次调用返回 null（先显示字母占位）。
- 原因：内核通道依赖 QQ 内部状态（服务初始化时序、产品权限、混淆名），版本间差异大且失败时**静默返回空串**；CDN 地址是 QQ 自己的公开头像服务，匿名可取，与版本无关。两条腿都留着，内核命中就用内核（省流量、支持头像更换后的本地缓存），不命中就 CDN 兜底。
- 验证：`grep -a "avatarCdn: ok" logcat` 见 `u:1060 / u:2747277822 / u:1770946116 / u:2445076301 / u:2909288299 / g:961114239` 六条成功后，`loadRecentChats: avatars=5, c2cAvatars=4/5, groupAvatars=1/1`
- 影响文件：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqCompat.kt:479`、`QqBridge.kt:2307-2365`（CDN 段）、`QqBridge.kt:2370/2562/2577/2602/2610`（各条取头像链路）、`QqBridge.kt:11384`（`ensureGroupAvatar` 的 `forceDownloadGroupAvatar` 改用 `nativeAvatarService`）

## 决策 4：`QqCompat` 分层回退，不再按混淆名猜方法
- 背景：`getRecentContactService()` 返回的 wrapper 上，上游按 `name=="a" && parameterCount==0 && 返回 List` 取最近会话。QQ 9.3.75 上这个方法确实存在（`a()Ljava/util/List;`），但方法体读的是 `RecentContactService.o`（int → `RecentContactListChangedInfo` 的 map）再取 `getChangedList()` —— **返回的是「变化列表」，冷启动为 null**。按名字猜在 QQ 上必然踩空。
- 选择：`QqCompat.recentContacts()` 三级：
  - **L1 公共内核接口**：`IKernelRecentContactService.getRecentContactListSync()` → `getRecentContactListSyncLimit(200)` → `getRecentContactInfos(cb)`（Proxy + `CountDownLatch`，600ms 预算，`onResult(int, String, ArrayList)` code==0 取第 3 参）
  - **L2 wrapper 泛扫**：返回可赋给 `List`、参数数 0..2 且只含 int/long/boolean/String 的方法，用 `0 / 0L / "" / false` 实参试调，取首个非空
  - **L3** 返回 null 并节流打日志（调用方 120ms 轮询，必须节流）
- 原因：内核公共接口名在 NT 架构下多年未变，是唯一稳定契约；混淆名单字母名每次发版都可能变。分层保证「接口优先、泛扫兜底、失败不崩」。
- 验证：QQ 9.2.55 上 L1 的同步两个方法返回 `errCode=1 "msg service is nullptr"`，自动落到 `getRecentContactInfos(callback)` 并拿到 6 条会话，`recentContacts hit channel=L1:...getRecentContactInfos(...) count=6`
- 影响文件：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqCompat.kt:105`（`recentContacts`）、`QqBridge.kt:3332`（`loadRecentChats`）、`QqBridge.kt:2214`（`ensureServices` 尾部 `maybeLogCapabilities`）

## 决策 5：所有宿主路径 / FileProvider 常量收口到 `HostPaths`
- 背景：上游把 TIM 的路径写死在桥接里（`com.tencent.tim` 7 处、头像目录、fileprovider authorities、短视频目录）。QQ 的目录结构和 authorities 不同（`com.tencent.mobileqq.fileprovider` / `com.tencent.mobileqq.external.fileprovider`），散落修改极易漏。
- 选择：新建 `xposed/HostPaths.kt`（56 行，`internal object`）作为唯一出口：`PACKAGE`、`FILE_PROVIDER`、`FILE_PROVIDER_EXTERNAL`、`FILE_PROVIDER_AUTHORITIES`、`externalDataDir()`、`headCacheDirs()`、`shortVideoDirs()`、`HOST_PREFS`。
- 原因：换 QQ 版本或发现新目录时只改一个文件；`grep -rn "com\.tencent\.tim" xposed/` 现在只剩 `HostPaths.kt:9` 的一句注释，可以当作「无 TIM 残留」的自动化检查点。
- 影响文件：`xposed/HostPaths.kt`、`QqBridge.kt:418-466`（`findHostShortVideoFile`）、`QqBridge.kt:2450-2470`（`legacyHashHeadPath`）、`QqBridge.kt:5253-5315`（`openLocalFile`）、`ModuleResources.kt:171`

## 决策 6：装机只做「安装 + 注册 + 重启」，功能验收交给用户
- 背景：设备 root（KernelSU）+ LSPosed 2.2.2，但**没有 LSPosed 管理器 APK**，只能直接改 `/data/adb/lspd/config/modules_config.db`。同时 QQ 的界面行为（滚动、输入法、弹层）用脚本点按验证意义不大，还会引入假阳性。
- 选择：
  - 装机脚本 `tools/install_and_enable.sh` 六步完成安装/注册/重启，幂等
  - 快速迭代时手动改 `modules.apk_path`（重装后路径必变）后 `am force-stop com.tencent.mobileqq`
  - ~~**不模拟点击/输入**，功能由用户点~~（**已于 2027-01-02 废止**，现允许 `input tap/swipe` 等模拟交互做功能测试，见文末「放开模拟点击」决策）；取证用 `logcat`（TAG `ModernQQ`）+ `uiautomator dump` + `screencap`
- 原因：db 直接改是唯一可行通路（无管理器 APK）；脚本点按与真实手指输入在 IME/滚动上行为不同，验证价值低且可能误判。
- 影响文件：`tools/install_and_enable.sh`、`tools/lspd_enable.py`

## 决策 7：release 用项目自有签名，缺省回退 debug 签名
- 背景：上游 release 走 debug 兜底（`CN=Android Debug`），分发出去既不可信、换机器也无法覆盖升级。
- 选择：`/home/haper/.keys/modernqq-release.jks`（RSA 4096 / 10000 天 / alias `modernqq` / DN `CN=HaperWu, OU=ModernQQ, O=ModernQQ, L=Beijing, ST=Beijing, C=CN`），口令放 `~/.gradle/gradle.properties` 的 `MQ_KEYSTORE` / `MQ_KEYSTORE_PASS` / `MQ_KEY_ALIAS` / `MQ_KEY_PASS`；`hasProperty("MQ_KEYSTORE")` 为假时回退 `signingConfigs.debug`，保证新克隆也能构建。
- 原因：keystore 与口令不进仓库（`.gitignore` 排除 `*.jks`），CI/新机器不配置也能出包；正式发版时必须用真证书。
- 代价：换签名后设备必须 `adb uninstall` 再装（`INSTALL_FAILED_UPDATE_INCOMPATIBLE`）；**keystore 与口令一旦丢失，所有人都得卸载重装**。
- 影响文件：`app/build.gradle.kts:20-33`、`app/build.gradle.kts:47-52`、`~/.gradle/gradle.properties`

## 决策 8：release tag 采用 `<versionCode>-<versionName>` 格式
- 背景：Xposed-Modules-Repo 对 release tag 有硬性规范（例 `427-1.0.0`），否则模块页不识别版本。
- 选择：`2-0.1.1`。先建的 `v0.1.0` tag 用 `PATCH /releases/<id>` 改名，再用 `DELETE /git/refs/tags/v0.1.0` 删旧 ref（`git push :refs/tags/...` 在本机到 github 的网络下会超时，别用）。
- 原因：一个仓库（`HaperWu/ModernQQ`）同时服务「源码读者」和「Xposed 生态」，tag 格式必须迁就后者；版本发布只保留当前版本（0.1.0 的 release 已删，避免有人下到有头像 bug 的包）。
- 影响文件：两个仓库的 Release；`app/build.gradle.kts:84-85`

## 决策 9：实时模糊 / 悬浮底栏只做 Miuix 一侧，M3E 不追等价
- 背景：Miuix 的底栏体系带 `Backdrop` + `textureBlur`（真·实时采样模糊）与悬浮胶囊摆位；Material3 Expressive 没有等价的官方模糊 API，自绘 `RenderEffect` 只能模糊自身内容、拿不到底下的页面层，硬做出来视觉是"假玻璃"，且要额外挂一层离屏绘制，代价与收益不成正比。
- 选择：模糊与悬浮底栏明确标为 **Miuix 专属**。`BottomBar`（`ui/component/bottombar/BottomBar.kt:111`）在 `UiMode.Material` 分支只渲染纯色 `ShortNavigationBar`，不接收 `blurBackdrop`；四个相关开关（`settings_floating_bottom_bar`、`settings_floating_bottom_bar_blur`、`settings_floating_navigation_bar_style`、`settings_floating_navigation_bar_position`）只在 `ColorPaletteScreenMiuix.kt` 出现。
- 原因：用户 2026-12-12 明确「实时模糊、悬浮底栏是 Miuix 专属，M3E 未完全等价」。把这条写死，避免以后有人为了"两套 UI 必须同步"去给 M3E 造一个视觉不一致的仿制品；也避免反过来把 Miuix 的模糊删掉。
- 做法约束：新增页面/交互仍然两套都要有（`*Material.kt` + `*Miuix.kt`），但**视觉能力不对等的地方以各自平台能给的最佳效果为准**，不强行拉平。同类既有先例：`LocalShowNavigationBar`（「显示底栏」）也只服务 Miuix，M3E 恒显示底栏。
- 影响文件：`ui/component/bottombar/BottomBar.kt`、`BottomBarMaterial.kt`、`BottomBarMiuix.kt`、`ui/screen/colorpalette/ColorPaletteScreenMiuix.kt`、`ui/MainActivity.kt`、`docs/AGENTS-detail.md`（第 5 节 UI 规范例外条目）

## 决策 10：宿主 → 模块 App 的设置同步用「显式组件广播」，不用 provider / service / remote prefs

**背景**：宿主（QQ 进程）里改的设置需要落到模块 App 自己的偏好文件，跨进程、跨重启都保持。宿主进程没有写模块数据目录的权限，必须走 IPC。

**选择**：`Context.sendBroadcast(Intent().setClassName(MODULE_PACKAGE, "…SettingsSyncReceiver").addFlags(FLAG_INCLUDE_STOPPED_PACKAGES))`，由模块自己的 manifest receiver 写自己的 `shared_prefs/settings.xml`；另在 QQ 每次启动时把 `local.all` 全量补发一次。

**原因**（三条更"正统"的通道都在真机上被证伪）：
1. `getRemotePreferences().edit()` → `UnsupportedOperationException: Read only implementation`（libxposed 只给宿主只读视图）；
2. 自建 ContentProvider + `ContentResolver.call` → `IllegalArgumentException: Unknown authority`，而同一 authority 在 `resolveContentProvider` 能解析、`exported=true`（不是包可见性问题）；
3. 显式组件 `startService` → `BackgroundServiceStartNotAllowedException`（被禁的是模块 App 自己）。

**影响文件**：`sync/SettingsSyncReceiver.kt`（新）、`xposed/HostSettingsPrefs.kt`、`xposed/HostPaths.kt`、`AndroidManifest.xml`。

**代价 / 边界**：广播无回执（用启动时全量补发收敛）；模块 App 处于 stopped 时会被系统/OEM 自启动管理拦掉（点开一次即解除）。若将来要可靠握手，可换成「模块进程常驻 + AIDL」，但那会把模块 App 变成常驻成本。

## 11. VHAqq 迁移策略（2026-12-19）

- 背景：VHAqq 是 HaperWu/ModernQQ 0.9.4 的下游 fork（0.9.5–0.9.11，tag 21..27），含推送去重/返回键/卡片/查看器/语音等修复；需回流上游 ModernQQ。
- 选择：**不 cherry-pick、不合并包名重命名**；按版本差异手工把逻辑补丁落到本仓库同名文件，保持 `io.github.haperwu.modernqq` 包名与现有导航/UI 结构；按 P0→P1→P2 分组逐批落地；品牌/图标/示例页删除/版本号不迁移。
- 原因：0.9.5 一次重命名 248 个文件，cherry-pick 冲突不可控；本仓库在 0.9.4 之后已有自带改动（openArkUrl、UiHost native guard 等），必须按实际文件核对。
- 影响文件：见 `docs/VHAqq迁移.md`；P0 涉及 `QqBridge.kt`、`QqUiHook.kt`、`HostOwners.kt`、`UiHost.kt`、`ModernQQRoot.kt`、`ModernQQModule.kt`、`SettingsRepositoryImpl.kt`、`SettingsUiState.kt`、`ExternalLink.kt`、`ChatDetailScreen/Material/Miuix.kt`、`ChatImageScreen.kt`、`AppDataSources.kt`。
- 附加决策：查看器停止流量用「会话取消标记 + requestId + 在途 HttpURLConnection 断连 + ThreadLocal 映射抑制」，旧调用默认行为不变（`triggerDownloads=true`、`shouldCancel=null`）。

## 12. VHAqq P1 图片/视频查看器迁移（2026-12-19）

- 背景：VHAqq 0.9.8/0.9.10/0.9.11 把单图查看器升级为图片/视频混合查看器（滑动、九宫格、历史分页、区域解码、QQ 图片编辑器、相机临时文件清理）。
- 选择：整文件采用包名归一化后的 `ChatImageScreen.kt`/`ChatImageMaterial.kt`/`ChatImageMiuix.kt`；`ChatDetailScreen.kt` 仅按 P1 差异手工落点（不引 P2 语音）；`QqBridge` 新增 `loadAllChatImages` 与 QQ 图片编辑器桥（`IAELaunchEditPic.startEditPic`，requestCode `0x4D34`）；`LiveEvents` 新增 `ImageEditResult` 通道；`Route.ChatImage` 扩展 `isVideo/videoPath/videoWidth/videoHeight`；视频气泡改走混合查看器。
- 原因：VHAqq 的查看器文件在该基线上是自洽整体，拆开改风险高；语音（P2）耦合在 `ChatDetailScreen`/`QqBridge` 同一批 diff 中，必须手工剥离。
- 影响文件：`ChatImageScreen.kt`、`ChatImageMaterial.kt`、`ChatImageMiuix.kt`、`ChatPickedImagesDialog.kt`（新）、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`、`Routes.kt`、`ModernQQRoot.kt`、`AppDataSources.kt`、`LiveEvents.kt`、`QqBridge.kt`、`QqUiHook.kt`、`UiHost.kt`、`strings.xml`。

## 13. Material3TIM v0.3.0 P1 通知接管（2026-12-19）

- 背景：VHAqq 迁移 P0-1 曾把「模块自建通知」删掉、统一交 QQ 原生推送；本次按上游 v0.3.0 迁通知接管（MessagingStyle、快捷回复、常用语、表情、MiPush 离线推送、待机 :MSF 通知）。
- 选择：恢复模块自建通知（channel `m3tim_messages`），并通过 `NativeNotifyHook`/`shouldSuppressNativeChatNotify`/`shouldHoldNativeChatNotify` 与 `cleanupNativeChatNotifications` 抑制/清理 QQ 原生聊天通知，避免重复提醒；非主进程（:MSF）在 `ModernQQModule.onPackageReady` 也安装通知 hook 以发布待机通知；原生 UI 模式下（`UiHost.isNativeUiMode()`）不接管。
- 原因：用户明确要求一次性迁完 8b13a8e channelWebCookie → 消息发送状态/离线同步 → 通知接管；上游实现已包含与原生通知去重、前台抑制、快捷回复与离线推送的完整链路。
- 影响文件：`xposed/QqBridge.kt`（通知块与 helper、`enqueueMessageNotification` 触发）、`xposed/QqUiHook.kt`（`installNotifyHooks`/`hookHostLifecycle`/`handlePushIntent`/前台回调）、`xposed/ModernQQModule.kt`（非主进程装 hook）、新增 `xposed/{MiPushHook,MsfWakeHook,NativeNotifyHook,PushWarmupHook,ReplyReceiver,StandbyNotifyHook}.kt`、`data/model/QqFaceEmoji.kt`、`data/source/AppUiState.kt`（push extras）。

## 17. 聊天图片 HTTP 兜底与通知原地补大图（2027-01-01）

- 背景：Zygisk 与 LSPosed 模式日志都出现 `image url download failed ... FileNotFoundException`。排查确认 QQ NT 图片 URL（`multimedia.nt.qq.com.cn/download?...`）不带 `rkey` 时裸 HTTP GET 返回 4xx（`invalid rkey`），代码注释早已写明「必须走内核」但通知补图与 `resolvePicPart` 仍裸下；且失败未清理 `urlImageDownloadStarted`（负缓存）和回调列表，直接写目标文件可能留下残缺文件。通知补图回调原先重跑 `maybePostMessageNotification` 会重复 `appendNotifyLine` 并虚增聚合未读数。
- 选择：`requestImageUrlDownload` 对无 `rkey` 的 `multimedia.nt.qq.com.cn` 直接跳过，下载先写 `.part` 再 rename，失败清理去重 key 与回调；通知无本地图片时改调 `requestPicThumb`（一次内核请求覆盖缩略图 2 + 原图 1，自带 `pic:` 去重），仅在带 `rkey` 签名 URL 时才走 HTTP；内核下载完成（downType=1/2）和带 rkey 下载完成回调只调 `refreshPostedNotificationImage`，用 `Notification.Builder.recoverBuilder` 给同一活动通知补 `largeIcon`（`setOnlyAlertOnce(true)`），并用 `notifyImageRefreshedIds` 防重复。
- 原因：图片下载本就该走 `IKernelMsgService.getRichMediaElement`（NTKernel 负责 rkey/鉴权）；原地补 `largeIcon` 不触碰 `notifyLines`/聚合未读数/会话列表，避免重发通知导致的重复消息行与未读虚增。
- 影响文件：`xposed/QqBridge.kt`（`requestImageUrlDownload`、`handleRichMediaDownloadComplete`、`scheduleNotificationImageRefresh`、新增 `refreshPostedNotificationImage`/`refreshPendingNotifyImagesForElement`）。真机 Zygisk 下验证前台与后台窗口 `image url download failed` 均为 0，原生通知被抑制并由模块通知接管；带图片消息触发的 `refreshPostedNotificationImage` 实际大图回填留待用户后续发图验收。

## 决策 10：通知原生通知压制与刷新机制（v1.2.0，2027-01-01）

- **背景**：
  1. QQ NT 推送的原生通知（`CHANNEL_ID_SHOW_BADGE`）`category` 为空、标题带 `「(N条新消息)」` 后缀，按 `CATEGORY_MESSAGE` + 精确群名匹配全部漏判，造成模块与原生双通知。
  2. ColorOS SystemUI 对同一 `notifyId` 原地更新（`onEntryUpdated`）会把通知按钮降级为只剩「浮窗回复」。
  3. QQ 不在后台时 ColorOS MCS 绕过 QQ 进程直发 `push_oplus_*` 裸通知，服务端载荷无图片 URL 且无内联回复。
  4. 图片通知到达时内核图片尚未下载完（晚约 120ms 落盘），首次 `imagePath` 为空。
- **选择**：
  1. 图片路径就绪后由 `mergeNotifyImagePath` 回填 `notifyLines` 并触发 `refreshOnly` 重发：`refreshOnly` 使用**新 `notifyId`** 分配后立即 `cancel` 旧 id，配 `setOnlyAlertOnce(true)` 避免响铃震动；`setData` 图片 URI 走 QQ `FileProvider7Helper` 与 `HostPaths.FILE_PROVIDER_AUTHORITIES` 并显式授权 SystemUI。
  2. `CHANNEL_ID_SHOW_BADGE` / `CHANNEL_ID_HIDE_BADGE` 非摘要非推广非通话的通知直接纳入压制/清理，匹配标题前剥除 `(\d+条新消息)` 后缀；`notifyChatInfo` 不缓存回退名「新消息」。
  3. QQ 不在后台：保留无界面 `AuthenticationService` / 推送进程拉起下的 `PushWarmupHook` 内核监听预热，预热就绪发模块 `m3tim` 通知并清理 `push_oplus_*` 裸通知（`isNotificationTakeoverEnabled` 关闭时不清理）。
- **原因**：既不破坏原生通知的声音/权限与回退语义，又兼容 ColorOS 通知栏的 UI 行为；无图片 URL 的外部推送只能靠拉取 QQ 内核消息补齐图片与回复入口。
- **影响文件**：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`、`NativeNotifyHook.kt`、`PushWarmupHook.kt`、`ReplyReceiver.kt`。

## 决策 11：戳一戳发送复刻 QQ 原版 `AIOElementType$b` → `b.g` → `f.d` 全量字段转换链（**已废弃，由决策 12 取代**，2027-01-01）
- **背景**：手工 `new FaceElement` 仅设置 `faceType/faceText/pokeType/pokeStrength/oldVersionStr` 并直接调 `z.sendMsg(0L, ...)`，真机发出的仍是普通表情气泡，而非原版居中灰字戳一戳（`msgType==2` 且 `faceType==5` 的 `PokeMsgItem`）。
- **选择**：`sendPokeToUser` 严格按 `PokeSendHelperImpl` + `AIOSendMsgVMDelegate` 链执行：构造 `AIOElementType$b()` 设 `E(1)`/`B(oldVersionStr)`/`A(5)`/`D(strength)`，经 `b.a.g(item)` 与 `f.a.d(1, list)` 转换为填满非空默认字段（`msgType=0`、`packId=""` 等）的 `MsgElement`，用 `z.t0(chatType)` 预分配 `msgId` 后调 `z.sendMsg`。全部反射失败兜底返回 `false` + 打日志。
- **原因**：内核/服务端构造 `msgType=2` 戳一戳协议字段依赖完整 `FaceElement` 的非空默认值和已分配 msgId；单字段缺失或 null 会导致协议降级为普通 `ELEMENT_TYPE_FACE` 表情。
- **影响文件**：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`（`sendPokeToUser`）。

## 决策 12：戳一戳改走官方拍一拍/双击头像通道 `PaiYiPaiHandler.C2`（OIDB `0xed3`），按 `busiId=1061` XML 灰条渲染（2027-01-01）

- **背景**：用户对照 `/sdcard/c1.jpg`（`Haper👉戳了戳你`）与 `/sdcard/c2.jpg`（`你👉戳了戳Haper`）指出「原版戳一戳不会发表情」。实测决策 11 的 `AIOElementType$b`/`faceType=5` 链发出的是 `msgType==2` 消息，内核由 `AIOPokeContentComponent` 渲染成带动画的表情气泡；而原版双击头像/拍一拍灰条来自**服务端下发的 XML 灰条**（`busiId=1061`、`busiType=12`、`mt=5 sub=12`），本地 Java 不构造该 XML。
- **选择**：
  1. 发送走 `PaiYiPaiHandler`：`appInterface.getBusinessHandler(BusinessHandlerFactory.PAI_YI_PAI_HANDLER)` → `C2(chatType, 0, targetUin.toString(), peerCode)`（`nudgeType=0` 默认手指；C2C `peerCode=peerUin`，群聊 `peerCode=groupCode`），对应官方 OIDB `OidbSvc.0xed3`。失败返回 `false` 并打日志，不抛到 UI。
  2. 渲染在 `grayTipText` 最前（早于 `decodeGrayTipWithTim`）调 `gtipXmlGrayText`：解析 `<gtip>` 内 `<qq>`/`<img>`/`<nor>`，`<img>` 映射为 `👉`，`<qq>` 仅在 `uin == myUid` 时显示「你」（`tp="0"` 只是普通用户类型标记，不代表自己），其余按 `groupMembersCache` / C2C `chatMeta` / `nm` 解析昵称。`isNudgeGrayTip` 命中的消息设 `systemPlain=true`，Material/Miuix 两套 `SystemMessage*` 同步以无胶囊底色纯居中文字展示。
- **原因**：`OidbSvc.0xed3` 是 QQ 官方双击头像/拍一拍协议入口，服务端广播 `busiId=1061` XML 灰条，在原生 QQ 与本模块表现完全一致，且不再产生 `faceType=5` 表情气泡。
- **影响文件**：`xposed/QqBridge.kt`（`sendPokeToUser`、`grayTipText`、`gtipXmlGrayText`、`isNudgeGrayTip`、`describeElementsWithParts`/`describeElements` 传递 `chatId`）、`data/model/Message.kt`（`ChatMessage.systemPlain`）、`ui/screen/chat/ChatDetailMaterial.kt` 与 `ui/screen/chat/ChatDetailMiuix.kt`（`SystemMessageMaterial`/`SystemMessageMiuix` 增加 `plain` 参数）。

## 决策 13：防 QQ 焦点恢复误删模块通知用 `ThirdPushProcessorImpl` 线程局部作用域保留 `m3tim_messages`，不改全局 `cancel(int)` 语义（2027-01-01）

- **背景**：用户下拉打开通知栏再关闭，焦点回到 QQ 底层 Activity 触发 `QQAppInterface.removeNotification()` → `ThirdPushProcessorImpl.d(Context, e)` 清理 `id !in [378,477]` 的通知（或云控 `cancelAll`），模块 `m3tim_messages` 通知被 reason=8 清掉且不补发。`QQNotificationManager.cancel(String,int)` 忽略 tag 调框架 `cancel(int)`，`cancelUseTag` 调 `cancel(String,int)`，底层查无 tag。
- **选择**：在 `NativeNotifyHook` 中 hook `ThirdPushProcessorImpl` 的 `d(2参)`/`e(1参)`，用 `ThreadLocal<Int>`（`tpushCleanScope`）标记同线程清理窗口；窗口内拦截 `NotificationManager.cancel(int)` 与 `cancel(String,int)` 及 `cancelAll` 时额外保留 `channelId == "m3tim_messages"` 的通知，其余放行。`QqBridge.NOTIFY_CHANNEL_ID` 改为 `internal const` 供复用。
- **原因**：
  1. 作用域精确限定在 QQ TPUSH 清理线程的调用栈内，不依赖 tag 也不依赖脆弱字段；模块自身「标为已读」/`ReplyReceiver`/`previousId` 替换等取消发生在其它线程，天然不进入窗口，无需在 8 处取消点手动包 bypass（也彻底消除漏包或异常忘恢复导致通知残留的风险）。
  2. `d` 在 QQ 9.2.55 DEX 里同步直调 `e`（无 Handler 跨线程投递，已由字节码确认），`ThreadLocal` 深度计数 + `try/finally` 恢复安全无泄漏；云控 `cancelAll` 分支也在同一 `d` 调用窗口内被覆盖。
  3. 基于 `Notification.channelId` 判断而非通知对象内容字段，不干扰 `[378,477]` 与 QQ 原生通知清理，气泡保留逻辑在非 TPUSH 场景保持原样；所有 hook 异常均放行 `chain.proceed()` 并打 `ModernQQ` 日志。
- **影响文件**：`xposed/NativeNotifyHook.kt`、`xposed/QqBridge.kt`（仅 `NOTIFY_CHANNEL_ID` 可见性改 `internal`）。

## 决策 13：合并 PR #14 时保持 `ModuleLifecycle` 中立 HookHost 入口并把插件热加载收敛进生命周期（2027-01-01）

- **背景**：PR #14（`taoxike`）分叉自无 Zygisk/`ModuleLifecycle` 的旧 `main`（`afa1809`），部分 hook/工具代码直接调用 `ModernQQModule.hostClassLoader` 或把参数声明为 `ModernQQModule`（libxposed 子类），`PluginHost` 注入放在 `ModernQQModule.onPackageReady`。
- **选择**：所有非适配器业务类统一用 `HostState.hostClassLoader` 与 `io.github.haperwu.modernqq.hook.HookHost`；`PluginHost.install(dataDir, moduleLoader)` 放在 `ModuleLifecycle.onPackageReady` 业务类引用前，供 LSPosed 与 Zygisk 共享；合并后版本号取 PR 最终的 `82 / 1.3.36`（GitHub 合并接口时纳入 PR 追加提交 `e3cb268`） 并同步 `module.prop`。
- **原因**：Zygisk 模式下 `ModernQQModule` 继承 `XposedModule` 类不可加载，混用会让模块进程内崩溃；`module.prop` 与 `build.gradle.kts` 版本必须一致避免 LSPosed 元数据漂移。
- **影响文件**：`xposed/ModuleLifecycle.kt`、`xposed/ModernQQModule.kt`、`xposed/FlashPicHook.kt`、`xposed/HostRuntimeProbe.kt`、`xposed/QqUiHook.kt`、`app/build.gradle.kts`、`app/src/main/resources/META-INF/xposed/module.prop`。

## 决策 13：#10 原版半屏图片选择用 `WinkHomeActivity` 原版选图页 + 半屏窗口参数，不挂 AIO panel 1003（2027-01-02）

- **背景**：issue #10 要求「增加原版半屏图片选择」。ModernQQ 原「相册」按钮走系统 `PickMultipleVisualMedia`。QQ 9.2.55 原生「半屏相册」有两种形态：AIO 内底部面板 1003（`PhotoPanelVB`，横向最近图片条）与 `WinkHomeActivity`（`QAlbumPickerFragment` 九宫格原版相册）。
- **选择**：
  1. 拉起 `WinkHomeActivity`（官方 `Config$a` + `PickerInitBean$a` + `qbasealbum.a.d(context, config, bean, PickerCustomizationBase, PreviewCustomizationBase)` 构建 Intent），并加 `modernqq_half_album=true`、`show_album_mode_tips=false`（不显示「切换半屏」横幅，避免点了以后往不存在的 AIO 发 `OpenHalfAlbumEvent` 导致页面直接 finish 丢选择）。
  2. `QqBridge.applyNativeHalfAlbumWindow` 在 `QqUiHook.hookActivityResume`（`onResume` 后 + 250ms 重试）把窗口设为贴底 `Gravity.BOTTOM`、宽 `MATCH_PARENT`、高 `0.78 * screenHeight`、`FLAG_DIM_BEHIND`（`dimAmount=0.45`）、透明背景。不改全局 MMKV `key_album_current_mode`，不污染用户原生相册全/半屏偏好。
  3. 结果在 `UiHost.dispatchActivityResult` 由 `QqBridge.handleNativeAlbumPickerResult`（requestCode `48215`）优先消费：`ALBUM_RESULT` → `AlbumResult.d()` → `LocalMediaInfo`（`getPath()`/`getMMimeType()`/`getMediaWidth()`/`getMediaHeight()`），只消费一次并去重 3 秒内的二次回调。图片进 `composer.addPendingImages` 预览条，视频走 `copyAndSendPickedVideo`。
  4. 设置项「原版半屏图片选择」（`enable_native_album_picker`，`SettingsRepository`/`Impl`/`UiState`/`ViewModel`/`SettingsScreen`/`SettingsMaterial`/`SettingsMiuix` 两套同步），默认 `true`；关闭或拉起失败（返回 false + 打日志）回退原 `photoPickerLauncher`。
- **原因**：AIO panel 1003 只在原生 AIO 容器里且选中路径不经 `onActivityResult` 返回，ModernQQ 替换式 Compose 聊天页拿不到它的回调；`WinkHomeActivity` 官方 `startActivityForResult` 契约稳定且零全局状态污染。
- **影响文件**：`xposed/QqBridge.kt`、`xposed/UiHost.kt`、`xposed/QqUiHook.kt`、`ui/screen/chat/ChatDetailScreen.kt`（共享屏幕逻辑，Material/Miuix 共用）、`data/repository/SettingsRepository.kt` 与 `SettingsRepositoryImpl.kt`、`ui/screen/settings/SettingsUiState.kt`/`SettingsViewModel.kt`/`SettingsScreen.kt`/`SettingsMaterial.kt`/`SettingsMiuix.kt`、`res/values/strings.xml`。

## 决策 14：内置 `h1.jpg` 同款半屏相册面板取代 `WinkHomeActivity` 半屏窗口（2027-01-02）

- **背景**：用户参考 `/sdcard/h1.jpg`（原生聊天内底部浅色半屏相册条：横向 4 列竖向缩略图 + 底部「相册 / 编辑 / 原图 / 发送」）要求按该样式对齐。此前的 `WinkHomeActivity` 贴底窗口（决策 13）外观是黑底九宫格 + 黑字 Tab、标签「全 部 视频 照片」深色叠深色不可读，点发送还会直发结果回调时序不稳；且测试机 Override density=640（4px/dp），`uiautomator` 部分旧树节点 bounds 与实际 Compose 坐标不符，测试时按截图实际像素坐标操作。
- **选择**：
  1. 新增 `ChatPanel.HalfAlbum` 与 `ui/screen/chat/ChatHalfAlbumPanel.kt`，在聊天页底部按 `h1.jpg` 布局自绘：高度 `308.dp`、顶圆角 14.dp、浅 `#F6F6F6` 底（暗色 `#202124`）；横向 `LazyRow` 显示 MediaStore 图片（`loadThumbnail(Size(360,360))` + LruCache，避免解码失败空白），右上角多选序号圆钮；底栏「相册」（面板内切相册文件夹列表，列表内 BackHandler 先返回照片条）、「编辑」（走 `startImageEdit(autoSendWhenUnhandled=false)`）、「原图」单选、「发送(N)」。
  2. `MessageSource.sendImagesWithText` / `QqBridge.sendImagesWithText` 增默认参数 `original: Boolean = false`，透传给 `createPicElement(path, original, 0)`（`false` 保持原有默认发送行为）。
  3. 点发送直接复用 `ChatDetailScreen` 现有 `onSend("")`（`stageHalfAlbumPhoto` 先拷入 cache → `composer.addPendingImages` → `pendingSendOriginal = original` → `onSend("")`），获得乐观气泡、消息重载与 `LiveChats.refresh()`。`设置 → 原版半屏图片选择` 开关（默认开）关闭时回退系统 `PickVisualMedia`。
  4. 删除 `WinkHomeActivity` 半屏窗口方案相关代码（`QqBridge` 4 方法、QqUiHook 窗口调整、UiHost 的 `handleNativeAlbumPickerResult` 分发）。
- **影响文件**：`ui/screen/chat/ChatHalfAlbumPanel.kt`（新）、`ChatComposerState.kt`、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`、`xposed/QqBridge.kt`、`xposed/QqUiHook.kt`、`xposed/UiHost.kt`、`data/source/AppDataSources.kt`、`data/repository/SettingsRepository*.kt`、`SettingsViewModel.kt`、`SettingsMaterial.kt`、`SettingsMiuix.kt`、`SettingsUiState.kt`、`strings.xml`。

## 决策 15：半屏相册交互与视觉对齐原生参考 P1–P4（Strip / GridPicker / Preview 三态切换，2027-01-02）

- **背景**：用户给出 `/sdcard/P1.jpg`（选 1 张）、`P2.jpg`（选 2 张）、`P3.jpg`（点缩略图中间打开大图预览）、`P4.jpg`（点「相册」打开全屏 4 列网格）。原生交互是：**点右上角圆圈勾选，点缩略图中间进大图预览**，而非点整格都切勾选。
- **选择**：
  - `ChatHalfAlbumPanel.kt` 内部状态机 `HalfSubScreen { Strip, GridPicker, Preview }`，底层 `Strip` 常驻不销毁以保留勾选和滚动状态；`GridPicker` 和 `Preview` 使用全屏 `Dialog`（`DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)`）覆盖整屏，状态栏区域同样铺深色背景。注意：`PopupProperties` 没有 `decorFitsSystemWindows` 参数（曾编译报错，改用 `Dialog` 通过）。
  - `Strip` 缩略图宽按 `photo.width/photo.height` 自适应（clamp 0.44..2.4）+ `ContentScale.Fit` 完整显示；选中态为 20% 黑蒙层 + 右上角白圈蓝底序号圆钮，不加蓝边框。右上角 46.dp 圆形热区负责勾选/取消，其余区域调 `openPreview(item, fromGrid=false)`（未选中时自动加入选中）。
  - `Preview` 用 `HorizontalPager` 左右滑全相册照片，右上圆圈显示当前图勾选序号并可取消；底部显示已选缩略图条（当前图蓝框高亮、点击跳转），底栏 `编辑 ○闪照 ○原图 发送(N)`（闪照暂无发送接口，勾选后发送给出 Toast 不静默降级；原图与闪照互斥）。
  - `GridPicker`（P4）深色全屏 4 列方形网格 `ContentScale.Crop`，含图片+视频（视频左下 `▶ mm:ss` 时长标），顶栏左侧 `✕` 返回 Strip，中间 `最近照片 ⌄` 点开 `DropdownMenu` 按 `BUCKET_ID` 过滤目录，底部 `预览 ○原图 发送(N)`。返回栈层级：`Preview(onDismiss→previewBackTarget)` → `GridPicker` 或 `Strip`；`GridPicker(onDismiss→Strip)` → `Strip`；再按一次系统返回才由外层收起半屏面板。
  - 发送统一走 `ChatDetailScreen.kt` 的 `onHalfAlbumSendPhotos`：图片批量拷入缓存（`stageHalfAlbumPhoto`）→ `composer.addPendingImages` + `pendingSendOriginal` → `onSend("")` 合并发送；视频单独走 `copyAndSendPickedVideo(Uri.parse(contentUri), index, mime)`。
- **影响文件**：`ui/screen/chat/ChatHalfAlbumPanel.kt`、`ui/screen/chat/ChatDetailScreen.kt`。

## 决策 16：发送闪照走 `PicElement.isFlashPic = true` 复用 `sendImagesWithText`（2027-01-02）

- **背景**：半屏相册底栏「闪照」此前仅有开关占位 Toast；闪照本质不是特殊 MsgType，而是 `PicElement` 的布尔字段 `isFlashPic` 触发服务端下发 `subMsgType` 的 `8192` 位。
- **选择**：`sendImagesWithText(..., isFlashPic: Boolean = false)` 在现有 3 参 `createPicElement` 后用 `setIsFlashPic(java.lang.Boolean.TRUE)`（参数为装箱 `Boolean`）打标后照常 `sendMsg`；UI 在闪照模式下单独发纯图片消息，不带草稿文字、不混入普通待发送预览队列。读取侧仍由 `FlashPicHook` 清 `subMsgType` 8192 位使模块内可直接看图。
- **原因**：与官方 `MsgUtil` 的 `PicElement.isFlashPic = Boolean.valueOf(isFlashPic)` 实现一致；复用成熟的缓存 staging 与发送链路，零新增内核接口。真机验证落地消息 `subMsgType=8194`（8192+2）且原生/模块均识别为闪照。
- **影响文件**：`AppDataSources.kt`、`QqBridge.kt`、`ChatHalfAlbumPanel.kt`、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`。

## 决策 17：群成员等级 / 头衔 / 铭牌读取自 `getAllMemberListV2` 的 `MemberInfo` 本地字段（issue #5，2027-01-02）

- **背景**：用户要求群成员列表显示等级、头衔与铭牌（GitHub issue #5）。此前探针验证发现 `getMemberExtInfo` 在大 uin 列表（如 1597 人群全量）调用下会同步阻塞挂起线程超时；而 `getAllMemberListV2`（返回 `infos: Map<Long, MemberInfo>`）在 1597 人规模实测 ~3s 返回，且单进程缓存后零额外网络请求。
- **选择**：
  1. 在唯一成员构造点 `QqBridge.queryGroupMembersBlocking` 直接从 `MemberInfo` 读取 `getMemberRealLevel`（0..100，`memberLevel`）、`getMemberSpecialTitle`（经 `GroupHonorParser.cleanSpecialTitle` 清洗控制符/私用区/Latin 扩展乱码且保留 emoji 代理对）和 `getGroupHonor: ByteArray`（`GroupHonorParser.parseBadgeIds` 按 protobuf tag 8 非打包 varint / tag 10 packed varint 解析，忽略 tag 16 level 字段，映射到 `GroupHonorParser.DEFAULT_BADGES` 静态表并按 QQ 展示优先级排序取前 3）。
  2. 铭牌定义取自 QQ `troop/honor/config/b` 默认配置表（10 项：龙王 id=1、善财福禄寿 id=14、群聊之火 id=2、群聊炽焰 id=3、快乐源泉 id=6、学术新星 id=7、顶尖学霸 id=8、至尊学神 id=9、一笔当先 id=10、壕礼皇冠 id=13）。图标 URL 由 `QqBridge.honorBadgeIconPath` 在单线程 daemon executor 上后台下载到宿主 `cacheDir/modernqq_honor/badge_<id>.png`（`.tmp` 写完原子 rename），立即返回目标路径给 UI，UI 用 `rememberLocalImage(..., retryWhileMissing = true)` 解码并显示。
  3. 模型 `ChatMember` 新增带默认值的 `memberLevel: Int = 0`、`specialTitle: String = ""`、`honorBadges: List<ChatMemberHonorBadge> = emptyList()`，保持其他构造点与示例数据兼容；Miuix 与 Material 双套成员页同步新增等级/头衔/铭牌行，双端一致展示。不实现 `getMemberExtInfo` 扩展资料网络接口，避免阻塞与启动稳定性风险。
- **原因**：原生内核接口大批量同步阻塞会导致成员列表超时和进程挂起线程；`getAllMemberListV2` 本地已带这三个字段，代价低、覆盖全量成员。实测 1598 人群：withLevel=906、withTitle=12（清洗后干净头衔，含 emoji `💩务大臣`）、withBadge=10。
- **图标加载与刷新**：`honorBadgeIconPath` 先校验缓存文件 `>100B` 且 `BitmapFactory.inJustDecodeBounds` 宽高有效（防把 CDN HTML 错误页当图标缓存）；下载到 `.tmp` 校验图片解码有效后再原子 `renameTo` 到目标文件，成功后回调 `LocalImageCache.notifyFileUpdated(path)` 清除该文件的内存缓存前缀并 bump `refreshVersion`，配合 `rememberLocalImage(..., retryWhileMissing = true)` 让首次打开时尚未下载完的行在图片落盘后自动补图。铭牌图标显示尺寸为 `16.dp`（`ContentScale.Fit`），多枚铭牌并排，解码失败时降级显示铭牌名称小胶囊。
- **影响文件**：`app/src/main/java/io/github/haperwu/modernqq/xposed/GroupHonorParser.kt`（新）、`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`、`app/src/main/java/io/github/haperwu/modernqq/data/model/Message.kt`、`app/src/main/java/io/github/haperwu/modernqq/ui/component/LocalBitmap.kt`、`app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatMembersMiuix.kt`、`app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatMembersMaterial.kt`。

## 决策 18：群成员元数据「显示在用户名旁」用非阻塞缓存映射、共享双端组件与 prefs 监听开关（2027-01-02）

- **背景**：issue #5 第一版把等级/头衔/铭牌放在成员行名称下方，用户要求对齐原版 QQ 放到「用户名旁」，同时覆盖聊天页消息发送者昵称旁，并加设置开关。若直接复用 `ChatDetailScreen` 已有的 `loadGroupMemberRoles` 或 `loadGroupMembers` 取 `ChatMember`，在群成员缓存未命中时会触发 `ensureGroupMembersForManage` / `queryGroupMembersBlocking` 同步内核查询（最坏阻塞数秒）。
- **选择**：
  1. 在 `ChatSource` 新增默认空实现的 `loadGroupMembersCached(chatId)`，桥接 `QqBridge.loadGroupMembersCached` 只走非阻塞 `groupMembersFast`（只读缓存，过期/缺失由后台 executor 刷新并广播 `DataUpdate.Kind.MEMBERS`）。`ChatDetailScreen` 在开关开启且为群聊时订阅 `LiveEvents.dataUpdates` 的 MEMBERS 事件重建 `uid / uin / "name:显示名"` 三级 key 映射，绝不阻塞主线程或进入会话路径。
  2. 共享组件文件 `ui/screen/chat/GroupMemberMetaInline.kt` 同时提供 Material 与 Miuix 两套胶囊与铭牌图标组合（尺寸、配色逻辑、最大宽度、省略规则一致），供聊天页和群成员页共同调用，避免双端手抄后样式漂移。
  3. 设置开关 `show_group_member_meta`（默认 true）通过 `rememberShowGroupMemberMeta()` 直接注册宿主全局 `settings` prefs（`HostSettingsPrefs`）的 `OnSharedPreferenceChangeListener` 读取。`HostSettingsPrefs` 写入时同步 `notifyChanged`，返回上一级立即触发重组，无需等 Activity `ON_RESUME`，也不依赖路由 `UiState` 全量刷新。
  4. 胶囊配色：有 `specialTitle` 时用 6 色 QQ 预设色系按 `specialTitle.hashCode()` 稳定取色（同一头衔颜色恒定，因内核 `MemberInfo`/`MemberExtInfo` 均不提供头衔颜色字符串字段）；无专属头衔时用灰色底 `Color(0xFFA3A5AC)` + 默认等级称号映射（1..10 青铜、11..20 白银、21..30 黄金、31..40 铂金、41..50 钻石、>50 王者）。
- **原因**：既不改变聊天页已有的 `memberRoles` 角色徽标语义（避免触发额外同步成员查询），又能让群等级/专属头衔/铭牌在成员列表和聊天页一致、即时地跟随开关切换；稳定配色比随机色更可预期。
- **影响文件**：`AppDataSources.kt`、`QqBridge.kt`、`SettingsRepository.kt`、`SettingsRepositoryImpl.kt`、`SettingsUiState.kt`、`SettingsViewModel.kt`、`SettingsScreen.kt`、`SettingsMaterial.kt`、`SettingsMiuix.kt`、`res/values/strings.xml`、`GroupMemberMetaInline.kt`（新）、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`、`ChatMembersScreen.kt`、`ChatMembersMaterial.kt`、`ChatMembersMiuix.kt`。

## 决策：放开模拟点击/输入测试、常用命令与装机脚本不写死设备序列号（2027-01-02，取代决策 6 中「不模拟点击/输入」约定）

- **背景**：原先 `AGENTS.md` 规则 10、`docs/AGENTS-detail.md` 第 3/4/7 节、`DECISIONS.md` 决策 6 及 `HANDOFF.md` 测试小节均禁止模拟点击/输入，导致 AI 需要反复让用户手动点按验收（尤其在二级页深处或需滚动到的开关处完全无法自测）；同时 `AGENTS.md` 常用命令与 `tools/install_and_enable.sh` 写死 `3B157N001GB00000`（旧机序列号，现有多台设备交替连接，存在误装到错误手机的隐患），`AGENTS.md` 关键文件描述也残留早期版本号/行数。
- **选择**：
  1. 允许 AI 在功能测试中使用 `input tap/swipe/text/keyevent`、uiautomator 手势或受控测试钩子完成点击、滑动、表单输入与页面导航，并用 `logcat` / `uiautomator dump` / `screencap` 取证；测试结束清理临时钩子。保留 `docs/QQ适配.md` 中「部分机型 `am start` 冷启动可能因预加载绕过注入」的提示作为排障注意事项而非禁止模拟启动的规定。
  2. 文档常用命令统一使用环境变量 `SERIAL`（或 `ANDROID_SERIAL`），运行前先 `adb devices` 确认目标机。`tools/install_and_enable.sh` 去掉硬编码默认序列号 `3B157N001GB00000`，目标设备解析顺序为：第 1 个参数 > `ANDROID_SERIAL` > `adb devices` 中恰好 1 台在线 `device` 状态设备；多台在线或 0 台时明确报错并提示指定序列号（不盲猜设备）。
  3. 顺带清理 `AGENTS.md` 中过时的版本号、行号与 `module.prop` 滞后说明，改为指向源码为准；补充中立 Hook API、`ModuleLifecycle` 与 Zygisk 入口文件说明。
- **原因**：消除不同文档之间互相矛盾的规则导致 AI 误拒测试的问题；避免多设备环境下写死序列号引发误装/误操作手机；减少随代码演进而失效的硬编码行数/版本描述。
- **影响文件**：`AGENTS.md`、`docs/AGENTS-detail.md`、`tools/install_and_enable.sh`、`DECISIONS.md`、`HANDOFF.md`、`TODO.md`。

## 决策 19：Zygisk 模块 OTA 更新元数据（updateJson）

- **背景**：Magisk 与 KernelSU 均通过 Zygisk `module.prop` 中的 `updateJson` 字段做模块内在线更新检查（读取 `version` / `versionCode` / `zipUrl` / `changelog`，按 `versionCode` 大小提示更新）。此前 Zygisk zip 的 `module.prop` 没有 `updateJson`，管理器内无法提示升级。
- **选择**：
  1. `module.prop` 中 `updateJson` 固定指向主分支 raw 地址 `https://raw.githubusercontent.com/HaperWu/ModernQQ/main/update.json`（按用户指定使用 raw.githubusercontent.com；管理器 OkHttp 自带 `CacheControl.noCache()`）。
  2. 根目录 `update.json` 纳入 git 跟踪，由 `tools/package_zygisk.py` 每次打包自动生成/覆盖：`version` 带 `v` 前缀（与 Zygisk `module.prop` 一致）、`versionCode` 为整数、`zipUrl` 指向对应 Release tag（`<versionCode>-<versionName>`）下的 `ModernQQ-v<versionName>-zygisk.zip`、`changelog` 指向同一 Release 下的 `changelog.md` asset。
  3. `module.prop` 强制 LF 换行（`newline="\n"`）。
- **原因**：固定 `main/update.json` 避免每次发版改动模块内 URL，raw 地址静态文件无 API 限流；`versionCode` 递增驱动提示更新；不改动 tag 指向即可给已发版 Zygisk zip 替换带 `updateJson` 的版本，同时 APK 产物与 sha256 完全不变，不影响镜像仓库 `sync-module-repo.yml`（它只读 tag 的 module.prop `id/version/versionCode` 并拉取 `-release.apk`）。
- **影响文件**：`tools/package_zygisk.py`、`update.json`（新增）、各 Release 的 `update.json` 与 `changelog.md` asset、Zygisk zip 内 `module.prop`。
