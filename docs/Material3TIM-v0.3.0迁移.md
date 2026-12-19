# Material3TIM v0.3.0 → ModernQQ 迁移评估（2026-12-19）

- 上游基线：`ab6d869`（v0.2.0）；目标：`404215d`（v0.3.0），本地参考目录 `Material3TIM/`（只读，已 fetch 到 `origin/main=404215d`，工作区仍留 `ab6d869`）。
- 差异规模：`git diff --stat ab6d869..404215d` → 125 files changed, 14,081 insertions(+), 1,725 deletions(-)；58 个 commit。
- 原则：不整目录覆盖、不改包名/版本号/module.prop；按 ModernQQ 的命名/数据源/路由手工落点；两套 UI 同步。

## 项目状态（2026-12-19 20:20 结束）

项目已结束。P0 批次随 **v0.9.8**（versionCode 24）、P1 批次随 **v0.9.9**（versionCode 25）、P2 批次（多账号切换、频道页、超级表情/小黄脸点击动画、QqBridge 渐进拆分设计文档）及本地修复（群聊头像、撤销联系人页频道改动）随 **v1.0.0**（versionCode 26，commit `4f7fcf9`，tag `26-1.0.0`）提交发布。未迁移/未启动项：拖动呼出键盘开关（依赖输入区重构 `ImeInsetDragController`）、QqBridge 渐进拆分实现（仅 `docs/QqBridge渐进拆分.md` 设计文档，未动代码）、频道页联系人「特殊」分区（已按用户要求撤销）。未再继续此项目的验收与迭代，下表作为历史记录保留。

## 迁移评估表

| 特性 | 上游提交/文件 | ModernQQ 当前对应实现 | 迁移价值 | 风险 | 影响文件 | 验收方式 | 优先级 |
|---|---|---|---|---|---|---|---|
| 置顶 badge 清理 | `1d0830c` `ChatMaterial.kt`/`ChatMiuix.kt`/`strings.xml` | `ChatMaterial.kt:573`、`ChatMiuix.kt:647` 仍渲染 `StatusTag(chat_pinned)`，`strings.xml:39` 有 `chat_pinned` | 中（视觉统一，去掉置顶文案标签） | 低 | `ChatMaterial.kt`、`ChatMiuix.kt`、`res/values/strings.xml` | 会话列表置顶会话不再有「置顶」标签，仍留在置顶分组 | P0（已完成） |
| 免打扰未读徽标对比度 | `d6cc757` `ChatMaterial.kt`/`ChatMiuix.kt` | 两套均用 `surfaceVariant`/`onSurfaceVariant`(Summary) | 中（可读性） | 低 | `ChatMaterial.kt`、`ChatMiuix.kt` | 免打扰会话未读徽标颜色与正常未读区分且可读 | P0（已完成） |
| 降低左滑引用触发距离 | `888457c` `SwipeToReplyRow.kt` | `MinSwipeThreshold=112.dp`、`SwipeThresholdWidthRatio=0.35f` | 中（易用性） | 低 | `SwipeToReplyRow.kt` | 会话内短距离左滑可引用，纵向滚动/右滑返回不误触 | P0（已完成） |
| 聊天页返回后滚动错位 / 回到底部失效 | `3a2a678` `ChatScrollStateStore.kt` + `ChatDetail*`；`92a48a1` `ChatDetailMaterial.kt` | `ChatDetailMaterial.kt:273` 局部 `rememberLazyListState`，自建 `savedAnchor*`/`olderRestoreTarget` 恢复与二次校正；底部按钮 `bottomFabVisible` 由 `canScrollForward`+1s 延迟控制；无 `ChatScrollStateStore` | 高（返回位置闪烁/回底失效） | 高（两套 ChatDetail 滚动逻辑已与上游分叉） | `ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`（+新文件） | 会话滚到中段→进图片/记录页→返回位置保持；回底按钮能回到最底部 | P0（已完成 3a2a678 + 92a48a1 + ChatAutoFollow/ChatScrollAnimator + 顶栏头像几何，12-19 12:4x） |
| 媒体乐观消息回显保留本地预览（已完成 fc64ac3） | `fc64ac3` `ChatDetailScreen.kt` | `ChatDetailScreen.kt` 有 `local_media_`/`local_video_`/`local_emoji_` 乐观气泡与 `mergeHistoryMessages(:2111)`，无 `withLocalMediaFallback` | 高（图片/视频闪没/变灰） | 中 | `ChatDetailScreen.kt` | 发图/视频后回显瞬间仍显示本地预览，无灰底/双气泡 | P0 |
| 频道 Cookie host-only / 进频道清旧身份 / 切号取当前 uin | `01cce72`、`039ae69` `ChannelWebContent.kt`/`TimBridge.kt`；`da774ac` 部分 | 已完成 12-19 17:00：`QqBridge.channelWebCookie(url)` + 当前 uin 校验/切号重取 + `QqMessageSource` override（频道页本身仍属 P2） | 高（但依赖频道页存在） | 中高（依赖 P2 频道页） | `QqBridge.kt`、`AppDataSources.kt` | 打开频道显示登录态；跨账号不串 Cookie | P1（桥接已完成，频道页 P2 暂缓） |
| 头像缺失短时缓存 + 有限重试、切号清缓存 | `79f6780` `ChatAvatar.kt`/`LocalBitmap.kt`/`TimBridge.kt` | `QqBridge.kt:164/2572` `legacyHeadPathCache` 永久缓存空串；`LocalBitmap.kt` 无 `retryWhileMissing`（待核对） | 高（头像不到） | 中 | `QqBridge.kt`、`LocalBitmap.kt`、`ChatAvatar.kt` | 清除头像缓存后头像能自行出现；切号后不复用旧头像 | P0 |
| release 调试日志受 BuildConfig.DEBUG 控制 | `da774ac` `TimBridge.kt` 等 | `QqBridge.kt` 约 1227 处 `Log.*`，无 `BuildConfig.DEBUG` 门控 | 中（性能/日志噪声） | 低-中（量大需分批） | `QqBridge.kt`、`QqUiHook.kt`、`QqCompat.kt` 等 | release 构建聊天滚动时 logcat 无逐条消息诊断日志 | P0 |
| 拖动呼出键盘开关 | `6447c85`（11 文件，依赖输入区重构 `ImeInsetDragController`） | ModernQQ 无 `ImeInsetDragController`/`imeDragGestures`，设置项无 `enableImeDrag` | 中 | 高（依赖 PR#3 输入区重构） | 设置、ChatDetail* | 设置开/关后拖动列表/输入栏的键盘行为 | P0（依赖输入区重构，暂缓） |
| 通知接管（MessagingStyle/快捷回复/常用语/表情） | `7560401`、`b3444af`、`229124e`、`3572a97`、`c1b9b88` 等；`MiPushHook.kt`/`ReplyReceiver.kt`/`NativeNotifyHook.kt`/`MsfWakeHook.kt` | 已完成 12-19 17:00：QqBridge 通知块 + 快捷回复/常用语/表情、6 个 xposed hook、QqFaceEmoji、QqUiHook/ModernQQModule 接线；已装机 7d047e79 | 高 | 高 | 新增多文件、`QqUiHook.kt`、`AppDataSources.kt`、`ModernQQModule.kt`、`QqBridge.kt` | 通知样式、快捷回复、离线推送 | P1（已完成） |
| 消息发送状态与离线消息同步 | `7efb8ec`、`32d8f66` | 已完成 12-19 17:00：`ChatSendState`/`sendState`、`requestMessageSync`/`loadNewerMessages`/`resendMessage`/`onHostUiAttached`、失败重试 UI、新消息缺口；已装机 7d047e79 | 高 | 高 | `QqBridge.kt`、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`、`Message.kt`、`AppDataSources.kt` | 断网发送→恢复后自动补发/状态更新 | P1（已完成） |
| AOSP 风格导航转场 | `5a25a3d`（+新文件 `CrossActivityTransition.kt`、`SettingsRepository*`、`ColorPaletteScreen*`、`ModernQQRoot.kt`、`strings.xml`） | 已完成 12-19 13:30：`NavDisplay` 按 `navTransitionStyle` 切 MiuixDefault/CrossActivityTransition，两套设置页下拉，偏好持久化 | 中 | 中 | 主题设置、`ModernQQRoot.kt`、`ui/navigation3/CrossActivityTransition.kt` | 设置切换后页面转场变化（待用户点按验收） | P1（已完成） |
| 机器人 Markdown 渲染、内联键盘、操作按钮 | `d27e32f`、`e8acd3b`..`44c4811`、`61b8a9e` | Markdown 渲染已迁（`d27e32f` 主体）；内联键盘已迁（12-19 15:07，`e8acd3b..61b8a9e` 全量合并：`RobotButtonItem`、`ELEMENT_TYPE_INLINE_KEYBOARD=17`、`clickRobotButton`、`isRobotUin`、两套 UI `RobotInlineKeyboard*` + 三处 SmartToy 图标；已装机待用户点按验收） | 中 | 中 | `ChatDetail*`、模型、新增组件 | 机器人消息渲染与按钮点击 | P1（已完成） |
| 图文复合消息、多图展示、发送者身份徽标 | `8b13a8e` | `Message.kt:165` 有 `parts: List<ChatPart>`，无多图/身份徽标渲染 | 中 | 中 | `Message.kt`、`ChatDetail*` | 图文混排/多图/群身份徽标 | P1 |
| 多选消息逐条转发/合并转发 | `01e9bd0` | 已完成 12-19 12:5x：`QqBridge.multiForwardMessages` + `ForwardScreen(merged)` + `Route.Forward.merged` + 两套 UI 顶栏转发菜单 + 两条 strings；compileDebugKotlin/assembleRelease 通过、已装机 | 中 | 中 | `ForwardScreen.kt`、`QqBridge.kt`、`AppDataSources.kt`、`Routes.kt`、`ModernQQRoot.kt`、`ChatDetailScreen.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt`、`strings_chat.xml` | 多选逐条转发、合并转发卡片（待用户点按验收） | 已完成（待验收） |
| 多账号切换完整链路 | `83e1854`..`c6201d9` + `6a9c864` | 已完成 12-19 17:30：`AccountEntry`/`AccountSource`、`QqBridge.listAccounts/switchAccount/resetAfterAccountSwitch` + `QqAccountSource`、`BottomBarLongPress` + 四处底栏长按、`GlassMenuEntry.contentColor`、`MainActivity` 账号菜单与切号刷新；已装机 7d047e79，FATAL 0，待用户点按验收（`clearChannelWebAuthState` 随频道页迁移） | 高 | 高 | `Account.kt`、`AppDataSources.kt`、`QqBridge.kt`、`UiHost.kt`、`MainActivity.kt`、`BottomBar*.kt`、`LauncherFloatingBottomBar.kt`、`GlassMenuHost.kt`、`strings_settings.xml` | 长按底栏「我的」切换账号 | P2（已完成，待验收） |
| 频道页完整迁移 | `7a03720`、`fc2de04` 等 | 已完成 12-19 18:20：`ChannelEntryAvatar`/`ChannelWebContent`/`ChannelsScreen|Material|Miuix`、首页频道伪会话 + 置顶、设置「首页显示频道」、`QqBridge.openInTimBrowser`（联系人页特殊分区改动已按用户要求撤销）、`clearChannelWebAuthState`；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0，待用户点按验收 | 高 | 高 | 多个新文件/路由/桥接 | 首页频道入口 + 频道页 + 登录态 | P2（已完成，待验收） |
| 超级表情点击播放动画 | `b3e71d0` | 已完成 12-19 19:50：`faceServerId`、`systemFaceAnimDrawable`、`SuperEmojiAnimation` 点击播放一次、新增 `SystemFaceAnimation`、两套 `ChatDetail*` 气泡整块可点；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0，待验收 | 低-中 | 中 | `Message.kt`、`AppDataSources.kt`、`QqBridge.kt`、`SuperEmojiAnimation.kt`、`SystemFaceAnimation.kt`、`ChatDetailMaterial.kt`、`ChatDetailMiuix.kt` | 点超级表情/小黄脸播放一次动画 | P2（已完成，待验收） |
| TimBridge 渐进拆分设计 | `392e71f` docs | 已完成 12-19 19:50：新增 `docs/QqBridge渐进拆分.md`（QqBridge 29,332 行 / 846 函数；三阶段计划、区块锚点、约束与验证门槛；未动代码） | 中（设计） | 低（只写文档） | `docs/QqBridge渐进拆分.md` | 输出设计文档 | P2（已完成） |

## 已完成批次（2026-12-19 12:4x）：3a2a678/92a48a1 未迁部分

- 新增 `ui/screen/chat/ChatAutoFollow.kt`（从上游 `32d8f66` 的 `origin/main` 版本按 ModernQQ 包名导入）：`ChatAutoFollowState`、`estimateBubbleHeightPx`、`isNearBottom`、`wasNearBottomBefore`、`rememberChatAutoFollow(chatId, listState, messages, isChatPageTop, followSpec)`；规则：自己消息始终跟随、他人消息仅在插入前距底 ≤ 2 气泡高度时跟随、聊天页不在顶层不滚动、跟随动画期间抑制回底按钮、`newMessagesBelowCount` 角标、拖动即取消跟随动画。
- 新增 `ui/screen/chat/ChatScrollAnimator.kt`：`LazyListState.animateToBottomWithSpring(spec, fallbackLastIndex)`（≤1 条用弹簧单段 + 小误差瞬时补齐；远距离分帧受限平滑缓动，不 `scrollToItem` 瞬移）。
- `ChatScrollStateStore.kt`：删除旧 `isNearChatBottom`/`estimateBubbleHeightPx`/`rememberNearChatBottom`，只保留 holder/store。
- `ChatDetailMaterial.kt`：`backToBottomSpring = MaterialTheme.motionScheme.fastSpatialSpec<Float>()`，`autoFollow = rememberChatAutoFollow(...)`；删除 `canScrollForward`/`scrollInProgress`/`bottomFabVisible`/`scrollAnchor` 与旧的新消息 effect（`atBottomNow` 分支）；`ChatFloatingActionsMaterial` 增加 `newMessageCount` + `Badge` 角标（99+ 截断）；`onBackToBottom` 改用 `listState.animateToBottomWithSpring(backToBottomSpring, groupedMessages.lastIndex)`。
- `ChatDetailMiuix.kt`：同 Material 接线，`followSpec = folmeSpring<Float>(damping = 1f, response = 0.35f)`；`ChatFloatingActionsMiuix` 增加 `newMessageCount` + 18dp 圆形徽标；新增 `import kotlin.math.roundToInt`。
- Miuix 顶栏头像几何（同 `3a2a678`）：`HyperTopAppBar` 外包 `Box` 记录 `topBarTopRoot/topBarLeftRoot`；返回按钮与 actions 外包 `Box` 记录 `backButtonTopRoot/Left/Right/HeightPx`、`actionsLeftRoot`；`ChatTopBarTitleWithAvatarMiuix` 新签名接收这些量，`modifier = Modifier.fillMaxSize()`，按真实返回按钮垂直中心对齐、头像左边界 ≥ 返回按钮右 + 6dp、标题右边界 ≤ actions 左 − 8dp、标题优先居中、超长 ellipsis；新增 `import androidx.compose.ui.layout.positionInRoot`。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL；`assembleRelease` → BUILD SUCCESSFUL in 1m 4s（APK 4,716,321 B，sha256 `9365b74474c6f97b40837607301a856f71056cea5bbc6f16f1698628bb97fced`）；版本号未改（仍 0.9.8/24）；未 commit/push；已装机 `7d047e79`（pm install Success、LSPosed 重注册、reboot、冷启 QQ 列表正常，FATAL 0）。

## 默认执行顺序

1. P0 低风险 3 项（已完成本批）：置顶 badge 清理 → 免打扰未读徽标对比度 → 左滑引用触发距离。
2. P0：媒体乐观消息回显保留本地预览 → 头像缺失短时缓存 + 有限重试 → release 调试日志 BuildConfig.DEBUG 门控。
3. P0 高风险管理项（逐项评估后）：聊天页返回滚动（与上游 ChatScrollStateStore 对齐）、拖动呼出键盘开关（依赖输入区能力）。
4. P1：图文复合/多图/身份徽标 → 多选合并转发 → AOSP 转场 → 机器人 Markdown/内联键盘 → 消息发送状态/离线同步 → 通知接管。
5. P2：多账号切换 → 频道页 → 超级表情动画 → TimBridge 拆分设计文档。
6. 依赖项：频道 Cookie/身份隔离随频道页一起迁移。
7. 每项：单独改动、单独 `compileDebugKotlin`、必要时 `assembleRelease`，更新 HANDOFF/TODO；装机后由用户桌面点开 QQ 验收。

## 已完成批次（2026-12-19 11:2x）

- 置顶 badge 清理（`1d0830c`）：`ChatMaterial.kt` 删除 `StatusTag(chat_pinned)` 块与 `StatusTag` import；`ChatMiuix.kt` 同删；`strings.xml` 删 `chat_pinned`；compileDebugKotlin SUCCESSFUL。
- 免打扰未读徽标对比度（`d6cc757`）：`ChatMaterial.kt`/`ChatMiuix.kt` muted unread 改 `secondaryContainer`/`onSecondaryContainer`；compileDebugKotlin SUCCESSFUL。
- 左滑引用触发距离（`888457c`）：`SwipeToReplyRow.kt` `MinSwipeThreshold 112dp→64dp`、`SwipeThresholdWidthRatio 0.35→0.22`，注释同步；compileDebugKotlin SUCCESSFUL。
- 批次汇总：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 4s；APK 4,711,501 B，sha256 `2b0531555fc0f2339dcc8c09c5bd5a8a8d1a3a89145051a23fa0630275672c13`；未 bump version（仍 0.9.7/23）；未 commit/push、未装机。
