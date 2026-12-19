# VHAqq → ModernQQ 迁移

来源：<https://github.com/VAHua/VHAqq>（基于 HaperWu/ModernQQ v0.9.4 的下游 fork，分叉点 `b7b7422`）
目标：本仓库（HEAD `014cc25`，基线 20-0.9.4）
方向：单向下游 → 上游；不迁移品牌化、不迁移示例页删除、不迁移版本号。

## 版本 → 提交 → 改动文件

| VHAqq tag | commit | 内容 | 改动文件 | 落点 |
|---|---|---|---|---|
| 21-0.9.5 | 943308c | 社区 issue 批次（248 files，含包名重命名） | `QqBridge.kt`、`QqUiHook.kt`、`HostOwners.kt`、`UiHost.kt`、`ModernQQRoot.kt`、`ModernQQModule.kt`、`SettingsRepositoryImpl.kt`、`SettingsUiState.kt`、`ExternalLink.kt`、`ChatDetailScreen/Material/Miuix.kt`、`ChatImageScreen.kt`、`AppDataSources.kt`、`VoiceRecordOverlay.kt`、`ChatComposerState.kt`、`SongInfo` 等 | 同名文件（包名保持 `io.github.haperwu.modernqq`）；不迁 `.github`/品牌/图标/示例页删除 |
| 22-0.9.6 | 6ea8fc2 | JSON 灰条 + 邮箱卡片 + ARK 跨层字段 | `QqBridge.kt`（`jsonGrayTipText`、`xmlGrayText`、`describeArkElement`） | P0-3 |
| 23-0.9.7 | 3ade7d5 | 图标重绘 | `res/drawable/*`、`colors.xml` | 不迁移 |
| 24-0.9.8 | 0a864a2 | 历史图片/视频九宫格数据层 | `ChatImageScreen.kt`(+215)、`QqBridge.kt`(+143)、`ChatDetailScreen.kt`(+27) | P1 |
| 25-0.9.9 | a471559 | 语音输入栏 `voiceMode` + [无消息] 摘要兜底 | `ChatComposerState.kt`、`ChatDetailMaterial/Miuix.kt`、`QqBridge.kt`(+111) | P0-4 + P2 |
| 26-0.9.10 | 441c790 | 录音浮层/震动/转文字/视频进混合查看器 | `VoiceRecordOverlay.kt`(+379)、`ChatDetailScreen.kt`(+98)、`ChatDetailMaterial.kt`(+79)、`ChatDetailMiuix.kt`(+40)、`QqBridge.kt`(+272)、`AppDataSources.kt`(+7)、`Routes.kt`(+6)、`ModernQQRoot.kt`(+4)、`AndroidManifest.xml`(VIBRATE) | P1（视频进查看器）+ P2 |
| 27-0.9.11 | c48d811 | 图片查看器退出后停止后台流量 | `QqBridge.kt`(+291)、`ChatImageScreen.kt`(+68)、`AppDataSources.kt`(+24)、`VoiceRecordOverlay.kt`(+513，噪声) | P0-5（+P2） |

## 关键函数 / 宿主 API / UI 双实现

- 推送去重：删 `QqBridge` 整块自建通知（`NOTIFY_CHANNEL_ID`/`enqueueMessageNotification`/`maybePostMessageNotification`），`handleKernelMsgPush` 的 NEW 分支改注释；无新依赖。单点，无双 UI。
- 返回键：`HostOwners`（150ms 去重、`legacyDispatchBack` 进度 0f）、`ModernQQRoot` 根级 `NavigationBackHandler`（navigation3 `rememberNavigationEventState`）、`UiHost.registerPredictiveBack`（API34 `OnBackAnimationCallback` / API33 `OnBackInvokedCallback`）、`QqUiHook.hookBackPressed`（沿继承链找第一处 `onBackPressed`）、默认值三处（module / repository / SettingsUiState）。单点。
- 消息卡片：`QqBridge.jsonGrayTipText`（`JsonGrayTipElement.getJsonStr`）、`xmlGrayText` 去标签、`describeArkElement`（candidates 跨层 + `template.public`→`https://mail.qq.com/`）、`ExternalLink.open(): Boolean`、`ChatDetailScreen.openArkCard`（`MessageSource.openArkUrl` / `HostPageSource.openArkJumpUrl` / `ExternalLink`）、`ChatDetailMaterial.kt` 与 `ChatDetailMiuix.kt` 各一处（双 UI）。
- [无消息] 兜底：`QqBridge.mapRecentContact` + `getAioFirstViewLatestMsgs`（内核 `IKernelMsgService`）+ `scheduleLiveChatsRefresh`；缓存在 `QqBridge` 内，无新接口。
- 查看器取消：`MessageSource` 新增 4 个默认方法（`beginImageViewerSession` / `endImageViewerSession` / `loadChatImageOriginalCancellable` / `cancelChatImageViewerRequest`），`QqMessageSource` 转发 `QqBridge`；`QqBridge.loadMessages/loadOlderMessages` 新增 `triggerDownloads` / `shouldCancel` 参数（默认值保持旧行为），`withoutMappingSideEffects` 抑制 `requestPttDownload`/`requestVideoThumb`/`requestImageUrlDownload`/`requestAvatarDownload`/`arkPreviewPath`/`redPacketStateText`/表情包 HTTP；`ChatImageScreen` `DisposableEffect` 会话 + requestId 取消。单图查看器，双 UI 无关。

## 冲突风险

1. 包名重命名（0.9.5 全量）——一律不合并，只取逻辑补丁；`git cherry-pick` 不可用，全部手工对齐。
2. 0.9.5 之前我们已有实现差异（如 `openArkUrl` 已存在、`ChatImageScreen` 为单图版、`UiHost`/`HostOwners` 有 native guard）——补丁需按当前文件核对。
3. `NavDisplay` / `NavigationBackHandler` 依赖 navigation3 版本：本仓库 compose 导航为本地 `Navigator` + `rememberNavigationEventState`，已通过编译。
4. 0.9.8/0.9.10 的 `loadAllChatImages` 与视频混排是 P1 大改动，与单图 `ChatImageScreen` 结构不同，需要重构而非补丁。
5. `VoiceRecordOverlay.kt` 0.9.10→0.9.11 有 513 行改动（大部分是浮层重构），迁移 P2 时以 HEAD 版本为准。
6. `ExternalLink.open` 返回 Boolean 后，非 http(s) scheme 原来会尝试 ACTION_VIEW 现在返回 false（与 VHAqq 一致）；`LinkText`/`About`/`ScanQr` 忽略返回值不受影响。

## 分组计划

- P0：P0-1 推送去重 / P0-2 返回键 / P0-3 消息卡片 / P0-4 [无消息] 兜底 / P0-5 查看器退出停止流量 —— **已完成（未提交）**
- P1：左右滑切图、九宫格「聊天图片/视频」、历史分页收集、视频页进全屏、超长图区域解码、相册确认 + QQ 图片编辑器、相机临时文件清理
- P2：按住说话（voiceMode）、MediaRecorder 录音转码发送、QQ 风格录音浮层、震动、滑到「转文字」
