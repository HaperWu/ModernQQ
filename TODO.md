- [x] 发版 v1.4.0（versionCode 92，tag `92-1.4.0`）：包含 issue #5 修复（群成员列表同行显示 + 群聊天消息发送者昵称旁显示等级/头衔胶囊与铭牌图标 + 设置开关「群成员等级、头衔与铭牌显示在用户名旁」默认开启）（2027-01-02）
- [ ] 用户验收 v1.4.0 / 92 的 issue #5 效果（测试机 `7d047e79` 已装正式 v1.4.0 (92) APK 并 force-stop QQ）：① 群 `961114239` 聊天页看发送者昵称旁的 `[LV头衔胶囊]` 与铭牌；② 群信息 → 查看全部成员看同行排列；③ 设置列表下滑到「原版半屏图片选择」下方找到「群成员等级、头衔与铭牌显示在用户名旁」，关→开确认即时隐藏/恢复；④ 切换 Material / Miuix 双模式各看一遍。
- [ ] 用户验收 issue #5 最终效果与设置开关（测试机 `7d047e79` 已装干净包并 force-stop QQ）：从桌面打开 QQ → ① 群 `961114239` 聊天页确认发送者昵称旁显示 `[LV头衔胶囊]` 和铭牌图标；② 群信息 → 查看全部成员确认 `[LV头衔胶囊] 名称 [铭牌]` 同一行展示；③ 设置列表下滑找到「群成员等级、头衔与铭牌显示在用户名旁」（原生相册开关下方），手动关闭/开启确认两处即时隐藏/恢复显示；④ 切换 Material / Miuix 各看一遍。验收通过后再由用户决定是否发版 / commit / 关闭远端 #5。
- [x] 发版 v1.3.9（versionCode 91，tag `91-1.3.9`）：包含 issue #24 修复（底栏未读与首页/服务号徽标口径统一 + 服务号聚合页 Material/Miuix 行未读徽标），关闭 issue #24（2027-01-02）
- [x] 本地修复 GitHub issue #24（底栏红点计入服务号子会话但首页与服务号页无红点，2027-01-02）：`ServiceFolderGrouping.kt` 统一口径 + `enrichServiceFolder` 汇总服务号/机器人/QQ提醒未读到 `tim_60_0` + 底栏 `bottomBarUnreadCount` 与首页可见集合对齐 + `ServiceFolderScreen` Material/Miuix 行补未读徽标。`compileDebugKotlin` 与 `assembleRelease` BUILD SUCCESSFUL，版本保持 `1.3.8 / 90` 未 bump，未 commit / 未 push / 未关远端 #24。
- [ ] 验收 issue #24 修复（正式 v1.3.9 / 91 已发布并关闭 #24，已装机 `7d047e79` 并 force-stop QQ）：让 QQ邮箱提醒/普通服务号/机器人/QQ提醒 产生新消息 → ① 首页 `服务号` 行与底栏「消息」同时显示未读；② 进入服务号聚合页对应子会话行有各自未读徽标（Material/Miuix 都看）；③ 底栏数字 = 首页非免打扰徽标之和，点底栏红点索引可跳到 `服务号` 行。验收后如需发版走 v1.3.9 并关闭 #24。
- [x] 问题机 PLZ110（serial `3B162D00BF700000`，QQ 9.2.55 + Zygisk LSPosed）热修包冷启动验收通过（2027-01-02 18:55）：未重启手机，`am force-stop` 后用户桌面点开 QQ 连测 3 次（PID `32083` / `1948` / `6147`），全部正常加载 ModernQQ libxposed、push 监听注册成功、`loadRecentChats: 57 conversations`，FATAL / MsfCore / MsfService 崩溃均为 0。
- [x] 发版 v1.3.8（versionCode 90，tag `90-1.3.8`）：修复 QQ 9.2.55 Zygisk LSPosed 冷启动 `getRuntime` 提前触发 `MsfCore.<clinit>` NPE 导致进程崩溃（PLZ110 真机 3 次冷启动验收通过，2027-01-02）。
- [ ] 已知误伤（可选后续修复，本次未改）：`UiAppearanceRecovery` 在 PLZ110 上把 `PushWarmupHook` 的 `MsfCore` 秒崩误判为 iOS-like 悬浮底栏崩溃循环（`modernqq_recovery_report.txt` 两次 `consecutive risky appearance crashes (2)`），将 `floating_navigation_bar_style` 2→0、`enable_floating_bottom_bar_blur`→false。另外 `onRiskySettingEdited` arm 时不启 60s watchdog、`checkAndApplyEarly` 写 `moduleContext` 的 `settings` 而运行期读 `modernqq_host`/`HostSettingsPrefs`，存在本地与远端不一致窗口。
- [x] 发版 v1.3.7（versionCode 89，tag `89-1.3.7`）：包含 issue #22 修复（顶栏 Glass 渐进模糊带 + 未读红点跳转 `programmaticJumping` 持锁）（2027-01-02）
- [ ] 验收 issue #22 修复（v1.3.7 / 89，已装机 `7d047e79` 或安装 `ModernQQ-v1.3.7.apk`，待用户从桌面打开 QQ → 消息列表顶部点底栏「消息」红点索引确认滚动全程顶栏模糊不消失）：`HyperTopAppBar` Glass 带改 `progressiveBlur = true` + `ChatMiuix` 底栏索引 `programmaticJumping`（含结束后 150ms 保持）融入 `listScrolled`；`assembleRelease` BUILD SUCCESSFUL（已随 v1.3.7 发版并关闭远端 #22）。
- [x] 本地修复 issue #22（未读红点 `animateScrollToItem` 滚动期间顶栏模糊消失，2027-01-02）：`assembleRelease` 通过、真机对比基线顶栏被卡片遮盖已恢复持续模糊；临时测试钩子已全部移除。
- [x] 发版 v1.3.6（versionCode 88，tag `88-1.3.6`）：包含 PR #23 高斯模糊开关/半径/遮罩不透明度调节（2027-01-02）
- [x] 合并 PR #23：高斯模糊开关、模糊半径与背景遮罩不透明度调节（保留版本 1.3.5/87，assembleRelease 通过；#22 滚动中顶栏模糊消失仍未修复）（2027-01-02）
- [x] 发版 v1.3.5（versionCode 87，tag `87-1.3.5`）：包含 PR #21（头像预览/方形原图保存、长按菜单过滤、文件下载完成态、好友资料页 QQ 空间入口）（2027-01-02）
- [x] 合并 PR #21（头像预览/方形原图保存、长按菜单按类型过滤、文件下载完成态、好友资料页 QQ 空间入口）：本地试合并无冲突，`assembleRelease` BUILD SUCCESSFUL，已并入 `main` 并随 **v1.3.5** 发版。
- [x] 发版 v1.3.4（versionCode 86，tag `86-1.3.4`）：包含下述半屏相册上滑直发、多选编辑置灰、图片查看器编辑器「完成」+ 三选项三项改动（2027-01-02）

- [x] 图片查看器原生编辑器右下角改为「完成」，点击弹出「发送给好友 / 保存到手机 / 收藏」3 选项（`QqBridge.startNativeImageEdit` 对齐 `BrowserDependImpl` 参数，2027-01-02 已在 `7d047e79` 真机端到端验证通过，已随 v1.3.4 发版）

- [x] 半屏相册横条缩略图上滑直接发送图片（超过 70.dp 阈值松开发送、未达阈值回弹，2027-01-02 已装机验证，已随 v1.3.4 发版）

- [x] 半屏相册选中 2 张图时「编辑」置灰不可点（2027-01-02 已装机验证，已随 v1.3.4 发版）

- [x] 发版 v1.3.3（versionCode 85，tag `85-1.3.3`）：半屏内置相册面板、预览不自动勾选未选图、闪照真发送（2027-01-02）

- [x] 半屏相册「未选中进预览不自动勾选」与「闪照真发送」（2027-01-02 已装机自测通过：预览右上圆钮保持空心；`PicElement.setIsFlashPic(Boolean.TRUE)` 发出 `subMsgType=8194` 真闪照且气泡带「闪照」角标，详见 HANDOFF.md）
- [x] 发版 v1.1.5（versionCode 38）：提交 `2f044fa`、tag `38-1.1.5`、主仓与 Xposed-Modules-Repo 镜像仓 Release 均已完成并核对 sha256；测试机模块 App 与 Zygisk 模块文件均已更新到 v1.1.5，LSPosed 模式启动回归通过。
- [ ] 验收 #10「原版半屏图片选择」：聊天「相册」默认拉起 QQ 原版 `WinkHomeActivity` 选图页（贴底 78% 半屏窗口 + 背景蒙层、无「切换半屏」横幅），选图后进 ModernQQ 待发送预览条、选视频直接发送；设置里「原版半屏图片选择」开关默认开（关闭/拉起失败回退系统相册）。2027-01-02 已编译装机 `7d047e79`（LSPosed 模式）并 force-stop QQ，等用户点开验收。若上方背景不透明（主题 `windowIsTranslucent=false` 导致上面呈黑底），再考虑半透明主题 hook。未 commit。
- [ ] 验收已发版 v1.3.1（versionCode 83，tag `83-1.3.1`）上的联系人首页/「其他」/服务号图标改动（含 MD3「其他」格子 `MoreHoriz` 图标（原旧遗留机器人 `SmartToy` 图标；2027-01-02 01:03 装机，`assembleRelease` BUILD SUCCESSFUL in 1m 14s，`install -r` Success）。
- [ ] 验收「服务号」内对话不显示小喇叭图标（2027-01-02 00:43 装机）：`ServiceFolderScreen` QQ提醒与普通服务号行标题右侧均不再显示喇叭图标，仅机器人行保留标记。`assembleRelease` BUILD SUCCESSFUL in 1m 14s，`install -r` Success。
- [ ] 验收「其他」页与服务号页图标（2027-01-02 00:41 已装机未 commit，versionCode 82）：`OthersChatsScreen` 服务号图标 Material 与 Miuix 均用 `MiuixIcons.Promotions`（MD3 tint 固定 QQ 蓝 `#1677FF`），频道入口图标改 `avatarIcon="guild_entry"`（`ChatAvatar` 绘 `ic_guild_entry_avatar.png`，匹配 pd1.jpg），服务号内「我的关联QQ账号」改官方 `ic_subaccount_avatar.png`（匹配 gl.jpg，`FolderRow` 补传 `avatarIcon`）。`assembleRelease` BUILD SUCCESSFUL in 1m 14s，`install -r` Success。待用户桌面打开 QQ 验收。
- [ ] 复验「其他」页 Miuix 配色：已把 Miuix 分支的 `TonalCard` 改回 `groupedCardItems` + `CardItem`（Miuix `surfaceContainer` 底色），已装到 `7d047e79`，待用户从桌面打开 QQ 看 Miuix 下颜色是否正常。
- [ ] 验收入口迁移：①「服务号」页不再出现「公众号」；②「联系人 → 其他」平铺显示 `服务号` / `公众号` / `频道`，公众号点击进原生公众号页、频道点击进我加入的频道/原生频道主页；③联系人首页顶部快捷卡片不再显示「频道」（剩 4 个）。已装机 `7d047e79`，未 commit/push。
- [ ] 验收服务号页平铺改动：「联系人 → 其他 → 服务号」已无「通知」「服务号」分组标题，`QQ提醒` 在最前与普通服务号平铺（Material/Miuix 均已改，已装到 `7d047e79`，待用户从桌面打开 QQ 确认；未 commit/push）。

## 最近完成补充（2027-01-02）
- [x] Zygisk 支持 `updateJson`（Magisk / KernelSU OTA 更新检查）：`package_zygisk.py` 自动写入 `updateJson`、生成根目录 `update.json` 与 Release `changelog.md`/`update.json`；已回填 `92-1.4.0` 的 Zygisk zip asset 并验证线上 URL 可访问。

## GitHub issue 收口状态（2027-01-02）

- 已关闭：#13（总跟踪）、#16、#17、#18、#19（#13 的 17 项实测问题已全部收口）。
- 已随 v1.4.0 (versionCode 92) 关闭：#5（群成员等级/头衔/铭牌显示，已评论引用 v1.4.0 并关闭，issue 仓库 issue #5 CLOSED）。
- 仍 open 外部跟踪：#15（iOS-like 原生崩溃堆栈）、#6（聊天返回退出 QQ 待 v1.3.2 复测）、#10（原版半屏图片选择，标题已收束）。

## 当前交接快照（2027-01-01，Zygisk / LSPosed 双模式）

#- [ ] 用户确认半屏相册 P1–P4 对齐效果：点右上角圆圈勾选/取消（P1/P2），点缩略图中间进大图预览（P3），点「相册」进全屏 4 列网格 + `最近照片 ⌄` 目录切换（P4），视频可带角标混选。已在测试机自测通过（截图 `/tmp/self_p1.png`、`/tmp/self_p2.png`、`/tmp/self_p3_edge2.png`、`/tmp/self_p4_edge2.png`），开关「设置 → 原版半屏图片选择」控制启用。

## 正在进行
- Zygisk 模式阶段 1–3 已实现并完成真机验证：中立 Hook API/状态迁移、Zygisk+LSPlant payload 注入、companion 预读模块设置、双加载器 claim 防护、`UiHost` ViewTree owner 重挂修复、`tools/package_zygisk.py` 刷机包。
- 测试机 `7d047e79` 当前（自 2027-01-01 18:13 起）：**LSPosed 启用、Zygisk 模块 `modernqq_zygisk` 禁用（`disable` 标记保留不动）**，模块 App 通过 `pm install -r` 安装最新 release APK 即生效；QQ 9.2.55。
- 已验证 Zygisk-only、LSPosed-only、双加载器同 APK、远程 prefs（material）、模块设置缺失回退、独立 App；截图与命令记录见 HANDOFF 当前总览。

### 待办（按优先级）
- [ ] 用户最终确认「支持戳一戳」（已随 v1.2.4 `43-1.2.4` 发布）：官方 `PaiYiPaiHandler.C2`（OIDB `0xed3`）+ `busiId=1061` XML 灰条纯居中文字（`Haper👉戳了戳你` / `你👉戳了戳Haper`）。测试机 `7d047e79` 已装正式 v1.2.4（versionCode 43）并自测通过；注意开关「设置 → 支持戳一戳」默认关闭，需手动开启。
- [ ] v1.2.3 已发布（tag `42-1.2.3`，含图片查看器转发/编辑与「拍照后自动删除照片」开关）：等用户真机点按验收后，按反馈决定是否勾选 issue 或继续修复。
- [ ] **图片查看器「转发」与「编辑（QQ 原生图片编辑器）」已随 v1.2.3 发版并装机**（Material/Miuix 同步）：请从桌面打开 QQ 点开图片，测顶栏转发进选人页、编辑进 QQ 图片编辑器后返回聊天输入框预览并发送。另上一轮「拍照后自动删除照片」开关也一并在本批装机包内待验收。
- [ ] 用户验收新开关「设置 → 拍照后自动删除照片」（未提交）：默认开启（拍完复制进缓存后删相册原图），关闭后照片保留在系统相册；Material/Miuix 已同步，测试机已装机。验收后如要发版再决定 bump / commit。
- [ ] **公众号文件夹原生页与改名已装机待用户验收**（列表 `chatType=30` 名称已改为「公众号」，16:37 重新装机）（16:34 已 `pm install -r` + 替换 Zygisk payload + force-stop QQ）：直启 `com.tencent.mobileqq.activity.QPublicFragmentActivity`（17:24 更新装机，加 `public_fragment_class=ServiceAccountFolderListFragment`，失败回退 `ServiceAccountFolderActivityNew`）；公众号名称与图标（`#0088FE` 蓝圆底白方页双横线）已同步改并装机；请用户从桌面打开 QQ 验证图标与点击进原生公众号页。
- [ ] 验收小程序与订阅号修复（未提交，已装机）：腾讯会议恢复原小程序跳转；腾讯文档（1108338344）/微云（1107999468）小程序主线程 MiniSDK 直启 + m.q.qq.com 短链兜底；订阅号聚合项（chatType=30）点击进原生 `mqqapi://qsubscribe` 页、标已读不崩。
- [ ] 小程序 schema 签名校验失败修复（改 `MiniSDK.startMiniApp(appId)` 直启，已装机）：请用户从桌面开 QQ 后分别点腾讯文档、微云、腾讯会议验收；同时「订阅号」（`tim_30_0`，chatType=30 聚合文件夹）`mapRecentContact` 诊断日志已装机，等 `subscribeFolder info:` 日志后完成跳转修复（已随 v1.2.2 发布）。
- [ ] 效率组「腾讯文档/腾讯会议/微云」已改接小程序（腾讯文档 1108338344、微云 1107999468 原生数字 appid；腾讯会议用 `_miniapptype=2` 拉官方小程序 wx33fd6cdc62520063，失败回退 H5，未提交）：已装机并 force-stop QQ，等用户从桌面打开后逐项点击验收（重点看腾讯会议能否在 QQ 小程序运行时正常登录进入）。
- [x] 修复「更多服务」跳腾讯客服问题：`"more"` 原先硬编码 `https://kf.qq.com/`，现改为打开 QQ 原生「更多」服务聚合页 `LebaMoreFragment`（已装机待用户打开点按确认）。
- [x] 原生动 态入口（随 v1.2.2 发布，issue #8 已回帖改 `needs-verification`；用户本机验收）（空间动态/小游戏/QQ经典农场/小说与动漫）已搬到「服务」页顶部「动态」分组，游戏中心改原生路由（已随 v1.2.2 发布）：已装机、已在 issue #8 回帖并改 `needs-verification`；等用户从桌面打开 QQ → 我的 → 服务 点「QQ经典农场」等格子验收能否进入对应原生页。
- [ ] 群公告确认收到 bkn bug 已修（官方 bkn = `skey || p_skey.take(10)`，Cookie 用完整 `p_skey`，query+form 双带 bkn，已装机清日志）：请用户从桌面打开 QQ，在群 `1136847965` 对「群公告测试」点「确认收到」复测。
- [ ] 「我在群里的昵称」新功能已本地实现并装机（未提交；群信息页群公告上方新增条目，Material/Miuix 同步弹窗，走 `setGroupMemberCard` → 内核 `modifyMemberCardName`，支持留空清除名片）：等用户从桌面打开 QQ 到群信息页验收（查看当前群昵称、改名后名片/成员列表同步、留空恢复 QQ 昵称）。
- [ ] 群公告「确认收到」新功能已本地实现并装机（未提交；列表卡片 + 详情页 Material/Miuix 同步按钮，走 QQ 官方 `announce_setread` CGI）：等用户从桌面打开 QQ 到公告页验收，验收后再决定是否发下一版或 commit。
- [x] 发版 v1.2.1（versionCode 40）：提交 `1afc0ca`、tag `40-1.2.1`；主仓与 Xposed-Modules-Repo 镜像仓 Release 均已创建，APK/ZIP sha256 与远端 digest 一致；测试机模块 App 已安装 `versionName=1.2.1`（versionCode 40），Zygisk 模块文件已同步到正式 v1.2.1。
- [x] 群公告列表页增加下拉刷新（Material `PullToRefreshBox` + Miuix `PullToRefresh` Topology A，新 `refreshGroupNotices` 绕过 5 分钟缓存同步拉网络；已编译打包并热替换装机，详见 HANDOFF 顶部）。
- [ ] **用户点按验收群公告页下拉刷新**（QQ 已 force-stop，请从桌面点开 QQ → 群公告页下拉验证）。
- [x] 修复设管理员内核成功但成员角色不同步：弹层 `onDismiss` 取消本地 `rememberCoroutineScope` 导致 `onSuccess` 不执行，且 `invalidateChatInfoCache` 未刷 5 分钟 `groupMembersCache`；已修两套 UI 与桥缓存并装机（详见 HANDOFF 顶部）。
- [x] 徽标按 QQ 原生参考色调整（群主 #FFC62E / 管理员 #4FD6C8 白字，参考 /tmp/gr.jpg 与 /tmp/gm.jpg；成员列表文字用加深同色系），Material/Miuix 同步，已随管理员同步修复一并热替换装机。
- [x] **用户点按验收 `569146273`（群 `1136847965`）管理员徽标同步**（顺带看青色徽标效果）（QQ 已 force-stop，请从桌面点开 QQ 验收）。
- [x] 第三轮 Open issues 整理（2027-01-01 13:28）：14 个 open issue 标签/标题/交叉引用已收敛（详见 HANDOFF「第三轮 Open issues 整理」节）；对应 HANDOFF/TODO 文档改动保留在本地工作区，未 git commit。
- [x] v1.2.0（versionCode 39）已发版：`1198ce6` + tag `39-1.2.0`；主仓 APK/ZIP 与镜像仓 APK 均已发布且 digest 与本地一致；测试机已装正式 v1.2.0；#16–#19 加 `needs-verification` 并评论，#15 评论自救方案保留 `needs-info`，#13 汇总回链。
- [x] 同步测试机 Zygisk `module.prop` 到 `v1.2.2`（40→41），payload/so/APK 均与发布版哈希一致。
- [x] 本地完成 issue #16/#17/#18/#19 共 18 项代码修复（18 项明细与文件清单见 HANDOFF 顶部「未提交修复批次」），两套 UI 同步改，`compileDebugKotlin` / `assembleRelease` / `package_zygisk.py` 全过。
- [ ] **用户点按验收 #16–#19 修复**（测试机当前 Zygisk-only、本批 APK 已装并冒烟通过）：按 HANDOFF「下一步」三组清单验收；验收后再决定 bump 版本、commit/push、发 Release 及在 GitHub #16–#19 评论更新。
- [x] 本地完成 #15 iOS-like 崩溃自救/撤回通道并真机验证（详见 HANDOFF 顶部 #15 节）：手动 flag `cache/modernqq_safe_ui.flag`、崩溃循环计数自动回滚、首帧前早期检查、防 `commit()` 重入 StackOverflow、setter 即时 arm；`compileDebugKotlin` 与 `package_zygisk.py` 通过。
- [x] 修复图片通知 `image=-` 根因：`refreshPostedNotificationImage` 原只改 `largeIcon` 不回填 `notifyLines.imagePath`（且永久去重），改为 `mergeNotifyImagePath` 写回行并用 `refreshOnly=true` 重建 `MessagingStyle` 触发 `setMessageData`；已编译打包并 `ksud` 装机（12:10）。
- [ ] 观察一条真实图片消息的通知：logcat 确认出现 `notify: image path merged` 和 `notify: image uri ready`，下拉栏可见图片预览；用户验收点头像缩略图/大图。
- [x] 修复过夜日志发现的图片通知附件 URI 失败（`com.tencent.tim.fileprovider` 硬编码，50 次报错）：`QqBridge.notificationFileUri` 改走 QQ `FileProvider7Helper` + `HostPaths.FILE_PROVIDER_AUTHORITIES` + SystemUI 授权，已编译打包并 `ksud` 装机。
- [x] 图片通知内嵌大图修复完成真机验收（12:22 真实群图片消息：图片内嵌显示 + FileProvider7Helper URI ready + 回复/标为已读按钮齐全；为避免 ColorOS 同 id 更新降级按钮，refreshOnly 改用新 notifyId 并 cancel 旧 id）。
- [x] 修复 QQ 原生 `id=517`（CHANNEL_ID_SHOW_BADGE、无 category、群名带「(N条新消息)」后缀）与模块 `m3tim` 双通知：放宽角标 channel 判定并剥标题后缀，修好 `notifyChatInfo` 回退名 30s 误缓存；13:06 真机日志 `held native handled by module id=517` 验证通过。
- [x] 修复 QQ 不在后台只出 OPush 裸通知（无图片、无快捷回复）：根因是 ColorOS MCS 绕过 QQ 进程直发 `push_oplus_*`；方案为无头 `PushWarmupHook` 预热内核发模块 `m3tim` 通知 + `cancelNativeChatNotifications` 清理 OPush 裸通知（非模拟点击已验证无头启动不出 Activity、`ReplyReceiver` 已注册；真实 OPush 冷推送下的 `cancel opush chat` 待用户划掉后台后自然触发确认）。
- [ ] #15 后续：随本批验收决定是否 bump 发版；发版后移除 `needs-info` 或评论引导报告者用恢复 flag 临时自救，并继续向 reporter 要 native tombstone 以排查 AGSL `Lens` shader 根因。
- [x] 在真机触发 `:map` 地图 Activity，确认 `installMapSnapshot` 与 `:map` 进程日志（2027-01-01 01:00：`map process snapshot hook installed`、`location snapshot saved: maptest.png`，截图 1440x720）。
- [x] 完整卸载模块 App 后验证 Zygisk 启动（2027-01-01 01:01：`settings preload unavailable`，UI 正常无 FATAL；已重装 release APK）。
- [x] 按发布流程复核 `tools/package_zygisk.py` 产物与 `dexdump`（2027-01-01：`io.github.libxposed.api.*` 类 0 个，`libxposed.service.*` 32 个为独立 App 客户端 AIDL 类；payload 大小 9,241,308 B 单 `classes.dex`；已在模块目录热更新 payload 并 `adb install -r` 新 release APK 验证）。
- [x] Zygisk 模式聊天列表回归（2027-01-01 01:08）：9 会话、联系人 3 人、头像加载 8 个；群预览显示发送者昵称，截图 `/tmp/zygisk-regression.png`。
- [x] Zygisk 模式通知 hook 安装与转写日志（2027-01-01 01:08）：`:MSF` 的 mipush/NotificationManager 安装成功，日志有 `notify: post ... channel=m3tim_messages`，通道存在；真实后台推送仍待触发。
- [x] 查明 `image url download failed` 并修复（2027-01-01）：非 Zygisk 问题（LSPosed 日志同型），原因为裸 URL 缺 `rkey` 触发 HTTP 400 `invalid rkey`；已改为跳过无 rkey 裸链、通知图片走 `requestPicThumb` 内核下载并在完成时原地补 `largeIcon`，真机 Zygisk 前台/后台窗口 `image url download failed` 均为 0。
- [ ] 图片/大图通知补图真机验收：需用户向群里发一张新图（未缓存）后观察 `requested pic thumb` / `richmedia complete` / `notify: image refreshed`，以及聊天内图片与左右滑画廊正常显示。
- [P2] 若以后同时启用 LSPosed 与 Zygisk，要求两处使用同一构建 APK；考虑在 README/安装脚本中加版本提示。

## 当前交接快照（2026-12-31）

### 正在进行

- v1.1.4（versionCode 37）已发布（release `22a4922`，tag `37-1.1.4`；主仓与镜像 release 及 asset 已核对），并已安装到测试机 `7d047e79`、重注册 LSPosed 后重启；QQ 已 force-stop，待人工点按验收。APK 4,897,325 B，sha256 `e1434378…`。
- Open issues 已整理（20:19 首轮 + 21:40 #13 拆分）：首轮 10 个 issue 统一标题/标签/评论；21:40 将 #13 的已复现问题拆为 #16–#19 四个模块子 issue 并回链，#13 保留原始记录/待确认项/代码审计线索。全部保持 open，等待报告者复测 #1/#2/#7 或补充 #6/#9/#10/#15 等信息（当前最新版本 v1.1.4）；#5/#10/#15 暂缓拆分；21:55 确认频道入口属有意移除并修正版本文档（16920→16580）。
- v1.1.3（versionCode 36）已发布（release `fefa29e` + docs `afa1809`，tag `36-1.1.3`）；之前安装在工作树上的 36 版 P1 补丁包已被 v1.1.4（37）覆盖安装。
- 2026-12-31 19:07–19:10：v1.1.3 已在测试机 `7d047e79` 安装并完成冷启验证（versionCode 36、ModernQQ 会话列表 9 个会话、QQ FATAL 0）；详情见 HANDOFF 19:10 记录。

### 待办（按优先级）

- [P0] 等待真实消息触发：HMS/OPush 推送与模块通知不再重复、通知小图标为 QQ 图标、通知内群聊发送者显示昵称、三方 ARK 卡片跳转（安装与冷启已验证，真实推送/卡片尚无实机触发证据）。
- [P0] 补点按回归：主题设置「两次返回退出」开关（开启→首页返回一次 Toast，2 秒内再按退出；验收后恢复关闭）、群聊发送者昵称、图片左右滑 + 宫格画廊（前序 v1.1.2/35 已验证，36 版本轮未重复点按）。
- [P1] 验收 v1.1.4 双返回计时器修复（已安装到 `7d047e79` 并重启，versionCode 37，APK sha256 `e1434378…`；QQ 已 force-stop，请从桌面打开）：开启开关→首页第一次返回 Toast→切到联系人再回消息页（2 秒内）按返回应再次 Toast 而非退出；首页第一次返回 Toast 后按 Home 回桌面再回来（2 秒内）按返回应再次 Toast；正常连续两次返回仍退出；验收后开关恢复关闭。
- [x] Open issues 第三轮整理完成（2027-01-01 13:28，v1.2.0 发布后）：#2 补维护者复测指引；#5 收束为「群成员等级/头衔/铭牌显示」（Zygisk 与大部分群管已完成，去 needs-info）；#8 补 needs-info；#9 需求已补齐去掉 needs-info（双击头像戳一戳，未实现）；#18/#19 发更正说明对齐 #13 编号与实际代码；#13 发全量第三轮索引表。其余 #1/#6/#7/#10/#15 等报告者回复不刷评论，全部保持 open。
- [P1] QQ 9.3.95 其它桥接功能回归（聊天收发/群文件/群管理/通知跳转），设备 `3B164300U8A00000`。
- [P2] 群公告次级数据源：SSO 0x852_48 的 auth 反射（`I0(long)` 返回空）与本地 `TroopNotificationCache` 混淆字节仍待适配（H5 可用后优先级低）。

### 已知问题

- v1.1.4 已发布（`22a4922` / tag `37-1.1.4`，主仓与镜像 asset digest 与本地一致）；真机 `7d047e79` 已安装 versionCode 37、LSPosed 重注册并重启，QQ 尚未打开，点按验收待补。
- 双返回计时器 P1 修复随 v1.1.4 发布，已装机但尚未人工点按验收；验收步骤见上方 P1 待办。
- 冷启后收到 QQ游戏中心公共服务消息时，日志出现 QQ 自身 `BaseAIOUtils [checkUinValid]: uin invalid 0` info 堆栈（经 `QqBridge.ensureConversationUi`），通知仍成功、无崩溃；列为低优先级观察项。
- 无单元测试；验证方式是编译/构建 + 真机 logcat/截图。
- 安装脚本 LSPosed DB 拉取曾为空（需手动 su 拷贝 db/wal/shm 跑 `tools/lspd_enable.py`）；模块 APK 路径变了必须重注册。
- 本网络 github.com DNS 解析到不可达 IP；git push 需 `git -c http.curloptResolve=github.com:443:140.82.113.3 push origin main`。
- #1/#2/#7 中依赖真实推送/卡片消息的修复仅完成代码与构建，尚无实机日志证据；对应 issue 仍 open，已标 `needs-verification`，待 reporter 用 v1.1.3 或最新 v1.1.4 复测。
- #6/#5 在 QQ 9.2.55 复测未复现返回退出/返回敏感；#6 已标 `needs-info`；#5 里群管/等级铭牌功能未实现。
- 本文件下方为旧历史记录，「未提交」「随下次发版」等是当时状态，以本节为准。

### Open issues 整理（2026-12-31 20:19 首轮；21:40 二轮）

- 仓库 `HaperWu/ModernQQ` 首轮 10 个 open issue 已统一改标题、打标签、逐条评论；新增 `needs-verification`、`needs-info`、`tracking` 三个标签；首轮未关闭 issue。
- 状态：#1/#2/#7 = `bug`+`needs-verification`（等 v1.1.3 或最新 v1.1.4 报告者复测）；#5 = `enhancement`+`needs-info`（返回手势并入 #6，群管/等级头衔/Zygisk 留 #5）；#6 = `bug`+`needs-info`；#8 = `enhancement`（通知重复归 #1，只留农场入口）；#9/#10 = `enhancement`+`needs-info`；#13 = `bug`+`tracking`；#15 = `bug`+`needs-info`。
- 21:40 二轮：将 #13 的已复现问题拆成 4 个模块 `bug` issue（均 open）：#16 聊天与消息（w3/w4/w5/w9/w11）、#17 图片/文件/表情（w13/w7/H5/w1/w12）、#18 通知（H3/H10/H-03；w6 归 #1）、#19 联系人/搜索/群助手（w2/w8/w10）；#13 文末追加「维护者拆分索引（2026-12-31）」并评论回链，保留原始记录、频道入口、兼容性备注与代码审计线索。
- 仍暂缓：关闭 #2/#7；拆分 #5 为功能 issue、#10/#15 独立需求（等报告者回复或用户确认）。
- 记录：`HANDOFF.md` 20:19、21:40 与 21:55 节有拆分/核查和评论要点；#13 21:55 评论确认频道入口属有意移除，并修正版本号文档；各 issue 最新维护者评论为实际发布内容。

---

- [x] v1.1.4 发布（2026-12-31 22:45）：P1 双返回计时器修复 + 版本文档修正；release `22a4922` / tag `37-1.1.4` 已推送；主仓与镜像 release 均上传 `ModernQQ-v1.1.4.apk`（4,897,325 B，sha256 `e1434378…`）；测试机 `7d047e79` 已安装 versionCode 37、重注册 LSPosed、重启完成，QQ 未打开，人工点按验收待补（HANDOFF 22:45）。
- [x] P1 启动取证（2026-12-31 21:09）：`monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1` 打开 QQ；ModernQQ `onModuleLoaded`/`onPackageReady`/`loadRecentChats: 9 conversations`，FATAL 0，截图 `/tmp/modernqq-p1-open.png`（HANDOFF 20:25）
- [x] P1 双返回修复装机（2026-12-31 20:24–20:25）：`adb install -r` Success（versionCode 36 / 1.1.3），LSPosed 重注册（enabled=1、scope=com.tencent.mobileqq、clean db sha256 `c84915ea…`），`boot_completed=1`（HANDOFF 20:25）
- [x] Open issues 首轮整理（2026-12-31 20:19）：10 个 open issue 统一标题/标签/评论，新增 3 个标签；未关闭、未新建子 issue（HANDOFF 20:19）
- [x] Open issues 二轮拆分 #13（2026-12-31 21:40）：新建 #16–#19 四个模块 bug issue，更新 #13 body 索引并评论回链；w6 归 #1；未关闭、未改代码（HANDOFF 21:40）
- [x] Open issue #13 收尾核查（2026-12-31 21:55）：确认频道页入口属有意移除（`ChatViewModel.kt:58` 过滤伪会话，仅 debug 深链可达）；修正 `README.md`、`docs/QQ适配.md`、`docs/AGENTS-detail.md`、`ModernQQModule.kt` 注释中 QQ 9.3.75 versionCode 16920→16580；`compileDebugKotlin` BUILD SUCCESSFUL in 2s；#13 评论回链（HANDOFF 21:55，未提交）

- [x] 发布 v1.1.3（versionCode 36）：包含「两次返回退出」与 issue #1/#2/#7 修复；APK sha256 `4e509ffb…`；tag `36-1.1.3`；两仓库 release 已发（HANDOFF 18:20）
- [x] v1.1.3 真机装机与冷启验证：2026-12-31 19:07–19:10 `7d047e79` 安装 versionCode 36 / 1.1.3，LSPosed DB 重注册并重启，ModernQQ 会话列表 9 个会话、QQ FATAL 0（HANDOFF 19:10）
- [x] issue #1/#2/#7（已随 v1.2.2 发布）：推送 channel `CHANNEL_ID_THIRD_PUSH_MSG` 纳入原生通知压制/清理，通知小图标改用宿主包资源；`resolveSenderDisplayName` 修群聊发送者显示 QQ 号（聊天与通知预览）；`openArkCard` 普通 http(s) 卡片优先 ExternalLink；#1-2/#1-4/#1-5/#1-6/#7-1/#2-2/#7-2/#7-3 核对已在 v0.9.6+ 实现，真机复测群昵称、左右滑图、画廊按钮通过（HANDOFF 17:52）
- [ ] 待用户验收：HMS/OPush 推送与模块通知不再重复、通知小图标为 QQ 图标、通知内群聊发送者显示昵称、三方卡片跳转（已随 v1.1.3 发布，待真实消息触发）
- [x] 设置新增「两次返回退出」开关（主题设置页，Material + Miuix 双 UI）：消息首页返回第一次 Toast、2 秒内再按一次退出（`moveTaskToBack`）；构建与真机验证通过（HANDOFF 17:12，未提交）
- [x] issue #12：Miuix iOS-like 悬浮底栏「我的」点不到 —— 已修（复制层 isSample 不挂 longPressTab 指针输入），编译/构建/真机点击验证通过，随 v1.1.2 发布（HANDOFF 15:58 / 16:10）
## QQ 9.3.95 适配（PR #11 / feat/qq-9.3.95）

- [x] `QqUiHook.hookHostLifecycle` 补 hook 宿主声明的 `onResume` / `onWindowFocusChanged`（`mqq.app.AppActivity`、`SplashActivity`），加 300ms 去重与 `hookHostLifecycle` 日志（PR #11）
- [x] `docs/QQ适配.md` 记录 Android 17 / QQ 9.3.95 生命周期 hook 变化
- [x] 作者真机（3B164300U8A00000，Android 17，QQ 9.3.95）验证 UI 接管成功；已合入 main 并随 v1.1.1 发布；本机 7d047e79 验证 `hookHostLifecycle ...` 与 `hosted compose ui on ...` 日志、FATAL 0
- [ ] 待人工点按回归 QQ 9.3.95 其它桥接功能（聊天收发/群文件/群管理/通知跳转等）

- [x] 撤回消息「重新编辑」：撤回成功后在「撤回」灰条内显示「重新编辑」，点击回填原文并聚焦输入框（Material + Miuix）；已移进灰色框；按 chatId + 灰条消息 id 存映射（每群 50 条），多条撤回互不覆盖、退出重进仍显示；随 v1.1.0 发布（HANDOFF 21:40 / 21:52）
- [x] 频道列表去掉「[无消息]」：QqBridge guild 摘要兜底为空 + 两套 UI 摘要为空时不渲染摘要行；随 v1.1.0 发布（HANDOFF 20:40 / 21:52）
- [x] 通知选项「不推送 @全体成员」+ 例外群聊页：设置仓库/VM/两套 UI + 路由 `Route.NotificationAtAllExceptions`；QqBridge `shouldSuppressAtAllNotification`/`isAtAllRecord`/`isAtAllText`（kernel 通知、MiPush、:MSF 待机通知三路径均静默）；构建成功、装机验证开关/例外页/prefs 写入（HANDOFF 15:50，未提交）
- [ ] 待用户验收「不推送 @全体成员」与例外群聊（真实 @全体消息触发；已随 v1.0.6 发布）
- [x] 群聊免打扰开启后「收进群助手」子选项：QqBridge `isGroupInAssistant`/`setGroupInAssistant`（ASSISTANT↔RECEIVE）+ 两套 ChatInfo UI + fallback isMuted，装机验证通过并随 v1.0.5 发布（HANDOFF 12:25 / 13:45）
- [x] 群公告「看不全」已修并随 v1.0.4 发布：根因是缺 `qun.qq.com` 的 p_skey（ec=1）；`IPskeyManager.getPskey` 回调接口改为动态反射（`fk1.a`），实测 `get_t_list` 返回 11 条完整公告（HANDOFF 09:40 / 10:10）
- [ ] 群公告次级数据源：SSO 0x852_48 的 auth 反射（`I0(long)` 返回空）与本地 `TroopNotificationCache` 混淆字节仍待适配（H5 可用后优先级低）
## 群公告看不全修复（2026-12-26 08:20；未提交）

- [x] `mergeNoticeHistory` 只在非 memo/msg_ 远端公告时覆盖缓存；新增 `readStoredNoticeHistory`，memo/msg_ 只合并不覆盖
- [x] `ChatNoticeScreen` 刷新事件用更长 `info.notice` 替换 memo 条目
- [x] `ChatNoticeDetailScreen` 监听 `LiveEvents.dataUpdates` 重载；`loadGroupNotice` 用更长 memo 覆盖
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 44s；assembleRelease SUCCESSFUL（APK 4,876,301 B，versionCode=29/1.0.3）
- [x] 装机 `7d047e79`：install Success、LSPosed 重注册 + 重启、`versionCode=29/1.0.3`、冷启 QQ `FATAL_QQ=0`
- [ ] 待用户点按验收：群公告列表/详情完整显示；后台刷新后详情自动更新

## 隐藏桌面图标描述文案修正（2026-12-20 01:38；未提交）

### 搜索分区顺序（2026-12-20 10:40，待验收）

- [x] 两套 UI 搜索结果顺序改为 联系人 → 群聊 → 聊天记录（分区标题「消息」改「聊天记录」）
- [x] 编译 + 构建 + 装机 `7d047e79`（FATAL_QQ=0）
- [ ] 用户验群聊分区（搜索命中群名时排第二；随 v1.0.3 验收）


### 通知按钮消失修复（2026-12-20 10:10，待验收）

- [x] 定位 ColorOS `SmallWindowReplyController`：同 id 更新会清 actions
- [x] `allocateNotifyId` 改为每次发布新 id（不依赖 revision）
- [x] 构建 + 装机 `7d047e79`（versionCode=27/1.0.1，FATAL_QQ=0）
- [ ] 用户点按验证：回复后「回复」「标为已读」仍保留（随 v1.0.2 一起验收）


- [x] `strings.xml` `about_hide_desktop_icon_summary` → 「隐藏后仍可从 LSPosed 打开」（Material/Miuix 共用）
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 1s；assembleRelease BUILD SUCCESSFUL（APK 4,873,601 B，sha256 `943a766301080ab130838da337885e9015cd7157734dc8eefeb24729a2bf98bc`）
- [x] 装机验证 `7d047e79`：install Success、LSPosed 重注册 + 重启、versionCode=27/1.0.1、冷启 QQ FATAL_QQ=0
- [ ] 待用户验收：关于页该说明文字显示正确

## 去掉「首页显示频道」设置选项（2026-12-20 01:34；未提交）

- [x] 删除设置项及全部接线：`SettingsRepository`/`SettingsRepositoryImpl`（`KEY_SHOW_CHANNEL_ON_HOME`）/`SettingsUiState`（字段 + `onSetShowChannelOnHome`）/`SettingsViewModel`（映射 + `setShowChannelOnHome`）/`SettingsScreen`/`NotificationOptionsScreen`/`SettingsMaterial`/`SettingsMiuix`/`strings_settings` 两个字符串
- [x] `ChatViewModel.kt`：删除 `showChannelOnHome` 读取与 prefs 监听、`homeSettingsPrefs`、`onCleared`、`withChannelEntry`/`channelEntryChat`；`composeHomeChats` 固定过滤掉 `ChannelEntryChatId`（首页不再插入频道入口）
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 4s；assembleRelease BUILD SUCCESSFUL in 58s（APK 4,873,629 B，sha256 `665e24df5219a751907b0ac5927f989fa0f15bb896d5fac8d546bf6ef6fe101a`）
- [x] 装机验证 `7d047e79`：install Success、LSPosed 重注册 + 重启、versionCode=27/1.0.1、冷启 QQ `FATAL_QQ=0`、首页截图正常
- [ ] 待用户点按验收：设置页无「首页显示频道」；首页无频道伪会话；Material/Miuix 两套 UI

## 通知历史条数滑块 1-10（2026-12-20 01:32；未提交）

- [x] 范围 `1..10`：`NOTIFICATION_HISTORY_LIMITS = 1..10` + `NOTIFICATION_HISTORY_LIMIT_MIN/MAX`，repo getter/setter `in 1..10`，越界回落 5
- [x] `QqBridge.notificationHistoryLimit()` 接受 1..10，其他值回落 5
- [x] `NotificationOptionsScreen.kt`：Material `Slider(valueRange=1f..10f, steps=8)` + 当前值文本；Miuix `Slider` + `MiuixText`；拖动用本地 `draft`，`onValueChangeFinished` 才提交（避免拖动时反复重发通知）
- [x] `strings_settings.xml` 摘要改为「通知中保留的最近消息条数（1-10）」
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 20s；assembleRelease BUILD SUCCESSFUL in 1m 14s（APK 4,876,837 B，sha256 `bc9cba328eb2c09464473b51b375135601969d661cdcec84300bdbde7bd77161`）
- [x] 装机验证 `7d047e79`：install Success、LSPosed 重注册 + 重启、versionCode=27/1.0.1、冷启 QQ `FATAL_QQ=0`
- [ ] 待用户点按验收：滑块 1-10 可拖、松手保存、再次进入保留、通知历史条数按新值生效；Material/Miuix 两套 UI

## 通知「标为已读」按钮（2026-12-20 01:20；未提交）

- [x] `ReplyReceiver.kt`：`ACTION_MARK_READ` + filter `addAction` + `handleMarkRead`（校验路由 → `setChatUnread(chatId,false)` → `clearModuleNotification(chatId)`）
- [x] `QqBridge.kt`：`markReadAction`（「标为已读」）+ `clearModuleNotification`，接入 `maybePostMessageNotification` 与 `postMiPushNotification`
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 11s；assembleRelease BUILD SUCCESSFUL in 1m 4s（APK 4,881,497 B，sha256 `1b113fa39603cff1f7aa8c144ab846ad2ebd4d6f35dfb060c8a148cb31ab3e86`）
- [x] 装机验证 `7d047e79`：install Success、LSPosed 重注册 + 重启、versionCode=27/1.0.1、`reply: receiver registered`、`FATAL_QQ=0`
- [ ] 待用户点按验收：通知「标为已读」→ 未读清零并清除通知
- [ ] 未决：用户 00:46 报告「回复一次后回复按钮就没了」——32 MiB logcat 已就绪，待用户复现后抓日志定位

## 发版 v1.0.1（2026-12-20 00:45）

- [x] 版本号 1.0.1 / 27（app/build.gradle.kts、module.prop）
- [x] compileDebugKotlin BUILD SUCCESSFUL in 19s；assembleRelease BUILD SUCCESSFUL in 1m 14s（APK 4,880,861 B，sha256 `fd1323f8659ebca02b94ec54b61b6456714db3eb822ce807d377723c9aebe0de`）
- [x] release commit + tag `27-1.0.1` + 两仓库 GitHub release（`ModernQQ-v1.0.1.apk`）
- [x] 装机验证 `7d047e79`：install Success、LSPosed 重注册、重启后 `versionCode=27`/`1.0.1`、冷启 QQ `FATAL_QQ=0`；HANDOFF 00:50 装机记录 + docs commit push

## 通知设置子菜单改独立子页面（2026-12-20 00:40；未提交）

- [x] 新增 `Route.NotificationOptions` + `NotificationOptionsScreen.kt`（Material `ExpressiveScaffold`/`SegmentedColumn`/`FilterChip`/`SegmentedSwitchItem`；Miuix `Scaffold`/`groupedCardItems`/`TextButton`/`SwitchPreference`），`ModernQQRoot` 注册路由
- [x] `SettingsScreenActions` 新增 `onOpenNotificationOptions`；两套设置页删除弹窗（`NotificationOptionsDialog*`/`NotificationSwitchRow*`），通知方式选 ModernQQ 与常驻「通知选项」入口都 push 子页
- [x] 删除无引用的 `settings_notification_done`
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 23s；assembleRelease BUILD SUCCESSFUL in 1m 20s（APK 4,880,861 B，sha256 `c429903f1d86f601f185ba2c735ac9063a7a435761cab833cf87836cc99a236c`）
- [x] 装机验证 `7d047e79`：`versionCode=26`/`1.0.0`，LSPosed 重注册 + 重启，冷启 QQ 正常，`FATAL_QQ=0`
- [ ] 待用户点按验收：选「ModernQQ 通知」打开子页；子页 5 项设置生效；两套 UI；返回键回设置页

## 「ModernQQ 通知」子菜单设置选项（2026-12-20 00:30；未提交）

- [x] 5 项通知设置：`notification_history_limit`（3/5/7/10，默认 5）、`notification_quick_reply`(true)、`notification_bubbles`(true)、`notification_sender_avatars`(true)、`notification_clear_history`(false)；repo/impl/UiState/ViewModel/Screen/strings
- [x] 两套 UI 子菜单：Material `AlertDialog`+`FilterChip`+Switch；Miuix `GlassDialog`+`GlassDialogButton`+Switch；通知方式下拉选「ModernQQ 通知」时弹窗；ModernQQ 模式下常驻「通知选项」入口
- [x] QqBridge 门控：历史条数（restore/append/onQuickReplySent）、快捷回复动作（maybePost/postMiPush）、气泡（maybePost）、群聊发送者头像（buildMessagingStyle）、清历史（onQuickReplySent）；`onNotificationSettingsChanged()` 重建通知
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 22s；assembleRelease BUILD SUCCESSFUL in 1m 22s（APK 4,883,061 B，sha256 `82c3c6701a080002fac63405bf7e447ba7e85f8b0ac3875b068a5e1a3bd99dbb`）
- [x] 装机验证 `7d047e79`：`versionCode=26`/`1.0.0`，LSPosed 重注册 + 重启，冷启 QQ 正常，`FATAL_QQ=0`
- [ ] 待用户点按验收：选择「ModernQQ 通知」弹出子菜单；各项开关/条数生效；Material/Miuix 两套；切「QQ 原生通知」后入口隐藏

## 设置新增「通知方式」（2026-12-19 23:50；未提交）

- [x] 设置页新增 `notification_mode`（0=ModernQQ 通知/接管，默认；1=QQ 原生通知）：两套 UI（Material `SegmentedDropdownItem` + Miuix `MiuixDropdownPreference`）、SettingsRepository/UiState/ViewModel/Screen、strings
- [x] QqBridge 门控：`shouldSuppressNativeChatNotify`/`shouldHoldNativeChatNotify`、`repostActiveNotifications`/`cleanupNativeChatNotifications`/`onNativeChatNotification`/`enqueueMessageNotification`/`maybePostMessageNotification`/`postMiPushNotification`/`buildStandbyNotification` 按 `isNotificationTakeoverEnabled()` 分流；`readNotificationModeSetting()` 兼容 :MSF 无 AppEnvironment；`onNotificationModeChanged()` 切换时清理或重发
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 27s；assembleRelease BUILD SUCCESSFUL in 1m 24s（APK 4,861,733 B，sha256 `2e8db0be7ac33e6ed48b8d2bf0b1c24ed2691516a79d8072f1ff71c3e1b85be2`）
- [x] 装机验证 `7d047e79`：`versionCode=26`/`1.0.0`，LSPosed 重注册 + 重启，冷启 QQ 正常，`FATAL_QQ=0`
- [ ] 待用户点按验收：设置页显示「通知方式」；切到 QQ 原生通知后新消息走原生通知、模块通知消失；切回 ModernQQ 通知恢复接管

## 通知快捷回复发送失败/一直转圈修复（2026-12-19 23:31；未提交）

- [x] 修复 `ReplyReceiver` 动态 IntentFilter 缺 data scheme/authority 导致 `modernqq://reply/...` 广播无人接收（`addDataScheme("modernqq"); addDataAuthority("reply", null)`）；线程体 try/catch/finally 失败时 `QqBridge.refreshNotificationAfterReplyFailure` 重建通知结束 spinner
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 37s；assembleRelease BUILD SUCCESSFUL in 1m 25s（APK 4,859,417 B，sha256 `c22e7bf5490a575edf7019a28a476b6f9703ab8bf7aca5dc52c3732fcdd17133`）
- [x] 装机验证 `7d047e79`：`versionCode=26`/`1.0.0`，LSPosed 重注册 + 重启，日志 `reply: receiver registered`、`FATAL_QQ=0`
- [ ] 待用户点按验收：通知「回复/浮窗回复」能发出、spinner 结束；失败时结束 spinner 并可重试；无崩溃

## 通知快捷回复 emoji 候选条（2026-12-19 22:02；未提交）

- [x] 删除通知 RemoteInput 的快捷回复 emoji/choices（`QqBridge.replyAction` 移除 `quickReplyTexts()`/`quickReplyFaces()` choices 构造与 `setChoices`；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0）
- [x] 装机验证 `7d047e79`：`versionCode=26`、重注册 LSPosed、重启冷启 QQ、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`
- [ ] 待用户点按验收：群聊通知的「浮窗回复 / 回复」按钮上方不再出现 emoji 候选条；点「回复」仍可输入文字发送
- [ ] 单聊通知栏回复按钮问题：QQ 单聊通知 record（id=1882839504）已含 `actions=[回复]`、MessagingStyle 3 条、`isGroupConversation=false`、`shortcut=m3tim_chat_1882839504 found valid? true`；用户反馈展开后仍无回复按钮（airtimeExpandedMs=53839），待定位 ColorOS 会话通知模板原因

## 聊天页回到底部按钮交互（2026-12-19 21:50；未提交）

- [x] 滑动时隐藏「回到底部」按钮，停止滑动 1 秒后再出现（`ChatAutoFollow.kt` 新增 `scrollInProgress`/`scrollIdle`；M3E/Miuix 共用；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0）
- [x] 装机验证 `7d047e79`：`versionCode=26`、LSPosed 重注册、重启冷启 QQ、`loadRecentChats`/`notify: post` 正常、`FATAL_QQ=0`
- [ ] 待用户点按验收：聊天页向上滑动中按钮隐藏；停止滑动约 1 秒后按钮出现（仍距底超过两气泡时）；滑回底部后按钮不出现

## shadereply QQ 通知进化增量迁移（2026-12-19 21:10；未提交，待装机验收）

> 参考：`Xinhuaaa/shadereply` @ `b5f9796c08ed4a01d80a0fbbbca465f3f8ab59fa` `QQNotifications.kt`。只迁 QQ 通知进化；不改 SystemUI/手势/动画/模糊；已有能力不重复实现。

- [x] a 群聊发送者头像：`QqBridge.loadSenderFaceIcon`（`MobileQQ.sMobileQQ.peekAppRuntime()` → `QQAppInterface.getFaceBitmap(uin,true)`），接入 `buildMessagingStyle` 群聊/私聊 Person icon 兜底
- [x] b 回复回显去重：`appendNotifyLine` 用 `restoreNotifyLines` + `normalizeNotifyLine`/`notifySameBubble`/`mergeNotifyLines`；`maybePostMessageNotification` 的 `isNotifyEcho` 120s 守卫 + `notify: skip echo`
- [x] c 历史恢复：`restoreNotifyLines` 从 activeNotifications 的 CONVERSATION extra + EXTRA_MESSAGES 恢复最多 5 条；通知 extras 写 CONVERSATION/REVISION
- [x] d Shortcut 原地更新：平台 `ShortcutManager`，`getAliasIntent` + QQ extras + `BaseAIOUtils.g`，stale 时 `updateShortcuts`/`pushDynamicShortcut`，保留 shortcut 设置
- [x] e click intent 处理：shortcut intent 走 `BaseAIOUtils.g(Intent, IntArray(0))` 后设 MAINACTIVITY action
- [x] f revision 路由防错回复：reply Intent data `modernqq://reply/...` + `EXTRA_REVISION`；`notifyCurrentRevisions`；`ReplyReceiver` 校验 `replyRouteMatches` 并透传 revision；`onQuickReplySent` 陈旧 revision 跳过
- [x] 构建：compileDebugKotlin BUILD SUCCESSFUL in 11s；assembleRelease BUILD SUCCESSFUL in 1m 15s（APK 4,859,509 B，sha256 `9b5327ee2453a4257f6ddf5faa4577fb4d890a67d79ea2caa289757dafa1c325`）
- [x] 装机验证 `7d047e79`（2026-12-19 21:12-21:17）：安装 + LSPosed 重注册 + 重启冷启 QQ；`notify: post` 正常、无 `sender face icon failed` / `shortcut intent prepare failed`；dumpsys 确认 conversation/revision extras、EXTRA_MESSAGES 5 条带 sender_person+extras、shortcut `m3tim_chat_-482623420` 含新 intents/persons/icon_version=3；screencap `/tmp/sr4.png` 显示 5 条群消息各带发送者头像 + 快捷回复按钮；`FATAL_QQ=0`
- [ ] 待用户点按验收：群消息通知显示发送者 QQ 头像；快捷回复后不出现「我回一条 + QQ 回显一条」双气泡；进程重启后通知仍有历史；Shortcut 不反复重建；点通知/Shortcut 进入正确会话；旧 revision 回复不会覆盖新通知

## Material3TIM v0.3.0 → ModernQQ 迁移（2026-12-19 20:20 项目结束；已随 v0.9.8–v1.0.0 发版提交）

> 状态：项目已结束（2026-12-19 20:20）。P0 随 **v0.9.8**（versionCode 24）、P1 随 **v0.9.9**（versionCode 25）、P2（多账号切换、频道页、超级表情/小黄脸点击动画、QqBridge 渐进拆分设计文档）及本地修复（群聊头像、撤销联系人页频道改动）随 **v1.0.0**（versionCode 26，tag `26-1.0.0`）发版提交；未再继续后续验收与迭代。未迁/未启动项：拖动呼出键盘开关（依赖输入区重构 `ImeInsetDragController`）、QqBridge 渐进拆分实现（仅设计文档）；频道页联系人「特殊」分区已按用户要求撤销。以下清单作为历史记录保留。
- [x] 修复：QQ>联系人>群聊 群聊行不显示头像（`GroupChatsMaterial/Miuix` 的 `ChatAvatar` 补 `avatarPath = rememberContactAvatarPath(chat.id, chat.avatarPath)`；compileDebugKotlin + assembleRelease 通过，已装机 7d047e79，FATAL 0，未提交）
- [ ] 待用户点按验收：QQ → 联系人 → 群聊 群聊行显示群头像；Material/Miuix 两套；无头像群仍显示群图标占位
- [x] P2-2 频道页完整迁移（`7a03720`/`fc2de04` + `openInTimBrowser`；新增 `ChannelEntryAvatar`、`ChannelWebContent`、`ChannelsScreen/Material/Miuix`，首页频道伪会话 + 置顶、设置「首页显示频道」、`QqBridge.openInTimBrowser`、`clearChannelWebAuthState`（联系人页改动已按用户要求撤销）；compileDebugKotlin + assembleRelease 通过，已装机 7d047e79，FATAL 0，未提交）
- [ ] P2-2 待用户点按验收：打开「首页显示频道」→ 消息页顶部频道卡片 → 点击进内嵌 WebView 频道页带登录态；长按仅置顶；频道页右上 QQ 内置浏览器按钮；无登录态提示与重试；返回键回退 H5 历史（联系人页改动已按用户要求撤销，恢复原样）
- [x] 撤销联系人页频道改动：还原 `ContactsMaterial/Miuix/Pager.kt` 到 HEAD、删除 `contacts_special`；compile + assembleRelease 通过，未提交
- [x] P2-3 超级表情点击播放动画（`b3e71d0`）：`ChatPart/ChatMessage.faceServerId`；`EmojiSource.loadSystemFaceAnimDrawable` + `QqBridge.systemFaceAnimDrawable`（`QQSysFaceUtil.getFaceGifDrawable`）；`SuperEmojiAnimation` 改为静态 PNG 默认 + 点击 `LottieAnimatable` 播放一次；新增 `SystemFaceAnimation`（APNG/GIF 播放一次，1500ms 超时回退静态）；两套 `ChatDetail*` 表情气泡整块可点；compileDebugKotlin + assembleRelease 通过（APK 4,855,321 B，sha256 `959eada347a0837d23fa6fe1fa227285467183fb6580f0530bbf085385018975`），已装机 7d047e79，FATAL 0，未提交
- [ ] P2-3 待用户点按验收：聊天里点超级表情气泡播放一次 Lottie 动画、播完回静态、再点可重播；点小黄脸播放一次 APNG/GIF、无动画资源保持静态；文字+表情混排气泡整块可点；Material/Miuix 两套
- [x] P2-4 TimBridge 渐进拆分设计文档（`392e71f` docs）：新增 `docs/QqBridge渐进拆分.md`（背景/目标/硬约束/当前区块锚点/阶段 0-3 计划/风险应对/最小下一步）；只写文档，未动代码
- [ ] P2-4 未启动（项目已结束）：QqBridge 渐进拆分实现，设计见 `docs/QqBridge渐进拆分.md`；阶段 1 预想抽取 `OidbReflect`/`ReflectUtils`/`BridgeLog`/`FaceParseUtils`
- [x] QQ 宿主内「关于/设置」精简：`About*` 增加 `showStandaloneEntries`（示例页面/界面风格/隐藏桌面图标仅独立 App 显示）；`Settings*` 删除「关于」条目与 `onOpenAbout`；assembleRelease 通过并装机 7d047e79（FATAL 0，未提交）
- [ ] 待用户点按验收：QQ → 我的 → 关于 不再显示 示例页面/界面风格/隐藏桌面图标；QQ → 我的 → 设置 不再显示 关于；独立 App 主界面保持三项

> 评估表/执行顺序见 `docs/Material3TIM-v0.3.0迁移.md`。策略：不改包名/版本号，不整目录覆盖，两套 UI 同步，逐项构建。

- [x] P0-1 置顶 badge 清理（`1d0830c`，compileDebugKotlin 通过）
- [x] P0-2 免打扰未读徽标对比度（`d6cc757`，compileDebugKotlin 通过）
- [x] P0-3 降低左滑引用触发距离（`888457c`，compileDebugKotlin 通过）
- [ ] P0 待用户点按验收以上 3 项
- [x] P0-4 媒体乐观消息回显保留本地预览（`fc64ac3`，compileDebugKotlin + assembleRelease 通过）
- [x] P0-5 头像缺失短时缓存+有限重试（`79f6780`，compileDebugKotlin + assembleRelease 通过；群头像下载触发未迁）
- [x] P0-6 release 调试日志 `BuildConfig.DEBUG` 门控（`da774ac`；含 LocalImageCache mtime 键、群头像下载触发；compileDebugKotlin + assembleRelease 通过）
- [ ] P0-6 未迁：频道 `openInTimBrowser` / 多账号 / 切号清缓存（ModernQQ 无对应功能，待后续）
- [ ] P0 待用户点按验收 P0-4 媒体乐观回显
- [x] P0-7 聊天页返回滚动错位/回到底部失效（`3a2a678` + `92a48a1`，新增 `ChatScrollStateStore.kt`，两套 UI 同步；compileDebugKotlin + assembleRelease 通过；未装机）
- [x] P0-7 补齐（12-19 12:4x，未提交）：新增 `ChatAutoFollow.kt` + `ChatScrollAnimator.kt`；两套 UI 接 `rememberChatAutoFollow`，回底按钮用 `animateToBottomWithSpring`，FAB 增加 `newMessageCount` 徽标；`ChatScrollStateStore.kt` 移除旧辅助函数；Miuix 顶栏头像几何测量（同 `3a2a678`）已迁；compileDebugKotlin 通过
- [ ] P0-7 待用户点按验收：新消息跟随、上滑后新消息角标、回底动画不瞬移、Miuix 顶栏头像不压返回键/标题过长省略（已装机 7d047e79，compileDebugKotlin + assembleRelease 通过，FATAL 0）
- [x] P0 依赖项：频道 Cookie/身份隔离（随频道页 v1.0.0 完成）；- [ ] 拖动呼出键盘开关未迁（依赖输入区重构 `ImeInsetDragController`，项目结束时未启动）
- [x] P1-1 多选消息逐条转发 / 合并转发（`01e9bd0` + `QqBridge.multiForwardMessages`；`Route.Forward.merged`；两套 UI 顶栏转发菜单；`strings_chat.xml` 两条；compileDebugKotlin + assembleRelease 通过；已装机 7d047e79，FATAL 0）
- [ ] P1-1 待用户点按验收：多选转发菜单两项、合并转发对端收到聊天记录卡片、逐条转发同旧版、两套 UI 正常
- [x] P1-2 AOSP 风格导航转场（`5a25a3d`）：`CrossActivityTransition.kt` 新增、`navTransitionStyle` 设置持久化、两套 UI 下拉、`NavDisplay` 按设置切换 `NavTransitions.MiuixDefault` / `CrossActivityTransition`；compileDebugKotlin + assembleRelease 通过；已装机 7d047e79，FATAL 0
- [ ] P1-2 待用户点按验收：设置里「导航转场」两项可切换并立即生效；AOSP 转场 push/pop 滑动与预测性返回卡片、bounce、回弹；MiuiX 默认恢复正常
- [x] 修复：点击 QQ 原生通知不跳转（`NavigationRequests.readChatId` 解析 QQ 通知 `key_peerId`/`key_chat_type` → `tim_<chatType>_<peerId>`；`hookNewIntent` 先于宿主处理读取；编译/构建通过，已装机 7d047e79，FATAL 0，未提交）
- [ ] 待用户点按验收：QQ 后台通知点击 / 冷启动通知点击进入对应会话页；logcat `ModernQQ: nav: request chat=`
- [x] P1-3 `8b13a8e` 子项：多图消息按 elementId 维度缓存（`downloadedImageThumbsByElement`/`downloadedImageOrigByElement`、`downloadedOriginFor`、`resolvePicPart(..., allowMsgIdFallback)`；compileDebugKotlin + assembleRelease 通过；已装机 7d047e79，FATAL 0）
- [ ] P1-3 待用户点按验收：多张图消息各张显示自己的图/原图不串图，单图不变
- [x] P1-4 `8b13a8e` 子项：会话列表按 id 去重 + 群助手置顶本地持久化（`assistantPinnedLocal`、`setChatPinned` 按 chatType 分流 `setContactListTop`/`setContactLocalTop`；compileDebugKotlin + assembleRelease 通过；已装机 7d047e79，FATAL 0）
- [ ] P1-4 待用户点按验收：会话列表无重复、群助手置顶/取消置顶刷新后仍生效、其他会话置顶正常
- [x] P1-3 `8b13a8e` 子项：多图消息按 elementId 缓存（compile + assembleRelease 通过，已装机，FATAL 0）
- [x] P1-4 `8b13a8e` 子项：会话列表按 id 去重 + 群助手置顶本地持久化（compile + assembleRelease 通过，已装机，FATAL 0）
- [x] P1-5 `8b13a8e` 子项：群主/管理员身份徽标（`toGroupRoleMap`/`groupRoleOf`/`loadGroupMemberRoles`，两套 UI 同步；compile + assembleRelease 通过，已装机，FATAL 0）
- [ ] P1 待用户点按验收：多图不串图、会话去重/群助手置顶、群主/管理员徽标
- [x] P1-6 `8b13a8e` 子项：图文复合消息 + 待发图片预览条（`PendingImage`、`ChatComposerState.pendingImages`、`ChatPendingImageStrip.kt`、`sendImagesWithText`、两套输入栏发送/加号逻辑、`ChatDetailScreen` 选图入队；与 VHAqq 选图确认层/QQ 图片编辑器流程合并；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0）
- [ ] P1-6 待用户点按验收：相册/拍照选图 → 确认（可编辑）→ 预览条 → 空输入发图 / 带文字图文复合 / 移除图片 / 乐观气泡与回显不重复 / 独立 App 不崩 / 两套 UI
- [x] P1-7 `d27e32f` 子项：机器人 Markdown 渲染（新增 `ui/component/markdown/MarkdownText.kt`、`ChatMessage.markdown`、`ElementInfo.markdown`、`describeElements`/`describeElementsWithParts` 的 MARKDOWN 提取与协议头剥离、`resolvePicPart` sourcePath `pathUsable`、`requestPicThumb` 图片内核下载、`ChatComposerState.setInlineCommand/pendingImeWake`、`ChatDetailScreen` `onInlineCmd` + `LocalMarkdownInlineCmd`、两套 `TextBubble*` 渲染 Markdown + 输入栏 pendingImeWake 聚焦；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0）
- [ ] P1-7 待用户点按验收：机器人 Markdown 气泡（标题/列表/引用/代码块/链接/图片）、代码块复制、图片点击预览、内联命令点击填入并拉起键盘、enter 命令直接发送
- [x] P1-7 余项（`d27e32f`）：互通卡片跳转修复（`ExternalLink.openInQq` + `open(..., forceExternal)`；两套 ARK 卡片 `com.tencent.miniapp.lua` 优先交给完整版 QQ，失败/不可用退回外部浏览器；`openArkCard` 增加 `forceExternal` 参数；compile + assembleRelease 通过，已装机 7d047e79，FATAL 0）
- [ ] P1-7 待用户点按验收：点击微信互通小程序卡片（lua）交给 QQ 打开；普通 ARK 卡片与群公告行为不变
- [x] P1-8 内联键盘 `e8acd3b`..`61b8a9e`（type 17 `robotButtons`/`clickInlineKeyboardButton`/识别标记 `isRobot`、首页/顶栏/昵称旁机器人图标）——`RobotButtonItem`、`ChatMessage.isRobot/robotButtons`、`ChatItem.isRobot`、`MessageSource.clickRobotButton`、`QqBridge` 解析 `ELEMENT_TYPE_INLINE_KEYBOARD=17` + `clickRobotButton` + `isRobotUin`、两套 UI `RobotInlineKeyboard*` + 三处 `SmartToy` 图标、`robot_badge`/`robot_button_failed`；compile + assembleRelease 通过，已装机 7d047e79；未提交
- [ ] P1-8 待用户点按验收：机器人内联键盘按钮排（多按钮等分/单按钮整行）、点击成功/失败 Toast、首页/顶栏/昵称旁机器人图标、两套 UI、独立 App 不崩
- [x] P1-9 频道 Cookie（`8b13a8e`）：`QqBridge.channelWebCookie` + 当前 uin 校验/切号重取 + `QqMessageSource` override；compileDebugKotlin 通过
- [x] P1-10 消息发送状态 / 离线同步（`7efb8ec` + `32d8f66`）：`ChatSendState`/`ChatMessage.sendState`、`requestMessageSync`/`loadNewerMessages`/`resendMessage`/`onHostUiAttached`/`resetSessionState`、失败重试标记与对话框、新消息缺口加载；两套 UI 同步；compileDebugKotlin + assembleRelease 通过，已装机 7d047e79，FATAL 0
- [x] P1-11 通知接管（`7560401`/`b3444af`/`229124e`/`af39608` 等）：QqBridge 通知块 + 快捷回复/常用语/表情、`MiPushHook`/`MsfWakeHook`/`NativeNotifyHook`/`PushWarmupHook`/`ReplyReceiver`/`StandbyNotifyHook`、`QqFaceEmoji`、`NavigationRequests` push extras、QqUiHook/ModernQQModule 接线；compileDebugKotlin + assembleRelease 通过，已装机 7d047e79，FATAL 0
- [ ] P1-9/10/11 待用户点按验收：断网发送失败标记与重试、离线消息同步与缺口加载、模块通知样式/快捷回复/表情/常用语/点击跳转、原生通知去重、MiPush 离线推送跳转、:MSF 待机通知
- [x] P2-1 多账号切换完整链路（`83e1854`..`c6201d9` + `6a9c864`）：`AccountEntry`、`AccountSource`（`listAccounts`/`switchAccount`/`resetAfterAccountSwitch`/`loadCurrentProfile`）、`QqBridge` 多账号桥接 + `QqAccountSource`、`UiHost` 注册、`BottomBarLongPress.kt` + 四处底栏长按透传、`GlassMenuEntry.contentColor`、`MainActivity` 账号菜单（Miuix Glass primary 高亮 / M3E ExpressiveMenu 不上色）、切号清 `LiveChats`/`LiveContacts`/`ChatMessagePreviewCache`/`LocalImageCache` + 轮询 profile + 宿主 recreate；`strings_settings.xml` 两条；compileDebugKotlin + assembleRelease 通过（APK 4,834,653 B，sha256 `d639e98949c554f0950974f3ab4afc5a6f87808224762a5c3668efa08366a61f`）；已装机 7d047e79，FATAL 0，未提交
- [ ] P2-1 待用户点按验收：长按底栏「我的」弹账号菜单（M3E / Miuix 标准、Original/Glass/iOS-like 悬浮底栏）；当前账号 Miuix 高亮 primary、M3E 不上色；点其他账号切号并刷新会话/资料/回主界面；相同账号不切；独立 App 提示「多账号切换仅在 QQ 中可用」；日志 `accounts: list size=…` / `accounts: switch requested`
- [x] P2-2 频道页（`7a03720`/`fc2de04` 等，含 `clearChannelWebAuthState` 频道 WebView 鉴权清理；已随 v1.0.0 提交）
- [x] P2-3 超级表情点击播放动画（`b3e71d0`，已实现，见上）
- [x] P2-4 TimBridge 渐进拆分设计文档（`392e71f`，新增 `docs/QqBridge渐进拆分.md`）

## 语音（进行中）
- [ ] 验收闪照（未 commit，已装机到 `7d047e79`）：1) 设置里「闪照以普通图片查看」开关已移除，「查看系统消息原文」开关仍在（在「防撤回」下方）；2) 闪照无需开关即按普通图片打开/查看，且聊天页闪照预览缩略图右下角有黑底白字「闪照」小角标。
- [ ] 验收「查看系统消息原文」设置（未 commit，已装机到 `7d047e79`）：桌面打开 QQ → 我的 → 设置 →「闪照以普通图片查看」下方找到「查看系统消息原文」（默认关）；开启后回聊天页点击任意系统灰条（如撤回/戳一戳提示）应弹出 XML/JSON 原文弹层；关闭后仅未识别灰条保留入口。
- [ ] 真机验收：下拉打开通知栏看一眼再关闭后，模块 `m3tim_messages` 通知仍在（不被 QQ 焦点恢复时的 TPUSH 清理误删）；且「标为已读」、新消息 `previousId` 替换仍能正常消掉旧通知。已在 `NativeNotifyHook.kt` 加 `tpushCleanScope`（`ThirdPushProcessorImpl.d/e` 线程局部作用域）保留 `m3tim_messages`，已随 v1.2.5（versionCode 44）发布并安装到测试机 `7d047e79`（LSPosed）；注意此前 22:20 旧进程未被首次 force-stop 终止导致测试未覆盖新代码，现已确认终止，等用户桌面点开 QQ 验收。

- 已修：QQ 9.2.55 的两个入口变更 —— 播放方法 `A(String,int)` → `z(String,int)`（fallback `v`/`u`，封装在 `QqBridge.invokePlay`）；设备 helper 初始化 `L()` 不存在导致 `audioplayer.e` 为 null → 新增 `ensureVoiceDevice()`（实测 `H()` 生效）。
- 已验：播放 / 暂停 / 继续 / 拖动 seek 全部 ok（`voicePlay ok=true via=z`、`voicePause positionMs=520`、`voiceResume ok=true`、`voiceSeek positionMs=1361`），FATAL 0。
- 已验（04:08）：短语音 2" amr、长语音 12" mp3 播放；暂停（11219ms）、续播（11219ms）、seek（11460ms）；录制→发送（录音笔 12s → 会话出现 12" 语音条，落 `.mp3`）。
- 验收（04:10）：11 项通过（短/长播放、暂停、续播、seek、切条、播完复位、听筒扬声器切换、连点去重、离开页面释放、录制发送），3 项未覆盖（`.silk` 样本、接收分支、独立 App）。
- 已验（08:16）：`.silk`（真样本，`codecsilk` + `via=z` 成功）与**接收分支**（对方 1" amr，`voice map` 映射 + 播放成功）。
- 新发现缺口：本账号在**另一台设备**发出的语音，我们界面渲染成文本气泡「[语音] 1"」，不是语音条。
- 未验：（对方发来的语音：群里那两条不在解析范围，`ptt/` 无文件，无样本可点；代码路径 `requestPttDownload` 存在但未实证）、听筒/扬声器切换的实际听感、`VOICE_PROBE` 探针未删。

## 「+1」同步（进行中）

- 已完成：`data/repository/PlusOneSync.kt` 的同步骨架（幂等键 MD5(chatId|msgId|action)、`PlusOneOutbox` 队列、`resolveConflict` 时间戳优先且 Unmark 兜底胜出、`PushOutcome` 四态 + Unavailable/Failed 保留队列）；`PlusOneMarks.unmark`；`ChatDetailScreen` 接入 `record` + ON_RESUME `flush`。
- 未接：真实 `PlusOneTransport`（QQ 未开放写服务端的 +1/表情回应接口，`sendPlusOne` 只是本地重发/转发）；接上后只需实现 `push/pull` 并赋值给 `PlusOneSync.transport`。
- 未验证：`Unmark` 撤销路径、`pullAndMerge` 冲突合并（需要真实 transport 才能跑）。
- UI 缺口：没有「取消 +1」入口，撤销路径目前只有代码没有入口。

- [x] 宽屏「侧边栏风格」（Sidebar Style：Original / Glass）—— 设置页新增行 + `NavigationRailGlass`，宽屏真机验证通过（`wm density 150`）。
- [ ] 红包：单聊（`recv_type=1`）分支与「红包是否真的发到当前会话」未验证；本机只能在群里看到「拼手气+个数」形态（2026-12-06 16:05）
- [ ] 分享屏幕：`ScreenShareCtrl.n(long, AVActivity)` 未在对端接通的真实通话里验证过；本机只能拨号、无人接听（2026-12-06 15:52）
- [x] 位置消息改成原生 Ark 格式（2026-12-11 23:30）：`sendLocationMessage` 现在构造 `app=com.tencent.map` / `view=LocationShare` 的 Ark（结构照抄原生样本），不再用 `ShareLocationElement`；解析侧识别同一结构渲染成「📍 地点 / 地址」并保留坐标供点击开图。真机发到群 `1136847965` 已成功
      - 外观（2026-12-11 23:59）：卡片改成白底「地点名 + 地址 + 地图缩略图」，缩略图来自宿主 `QQMapActivity` 在 `:map` 进程里的 `PixelCopy` 截图缓存；未做：原生端这条 Ark 外观未截图确认
- [ ] 名片卡片在本 App 内的样式还可以更接近 QQ（当前是通用的蓝色 Ark 卡片），点击卡片未处理跳转（2026-12-06 15:05）
- [ ] 转账：面板入口已加，但 QQ 9.2.55 的 `IToPayManager.sendTopay/topay` 调用成功无 UI，当前落到原生钱包首页；若要直达聊天转账页需继续找参数或换接口（2026-12-06 14:05）
- [x] **原生界面模式下按返回直接回桌面**（2026-12-06 01:53 复测通过，**当前构建不复现**）
      - 现象：进原生 QQ → 打开一个会话 → 按返回 → 整任务退到后台（看到桌面），而不是回到原生消息列表。
      - 已确认：原生聊天页不是独立 Activity（`dumpsys activity activities` 里 `SplashActivity tNNN sz=1`，只有这一个 Activity），是 `SplashActivity` 内的 Fragment 页面。
      - 已确认：我们自己的 Compose 界面里「聊天页返回 → 回到列表」是正常的（logcat `platformBackInvoked handled=true`），问题只在 `UiHost.isNativeUiMode()`。
      - 试过但无效：① `platformBackInvoked` 里改调 `activity.onBackPressed()`（会走到 `SplashActivity.doOnBackPressed` → `finish()`，整任务关闭）；② 合成 `dispatchKeyEvent(ACTION_DOWN/UP, KEYCODE_BACK)`；③ 切原生时 `unregisterPredictiveBack`；④ 切原生时把 decorView 的 `ViewTreeOnBackPressedDispatcherOwner` 换回 Activity。
      - **stock 对照已完成**：把本模块在 LSPosed 里 `enabled=0`，同样「原生列表 → 会话 → 返回」停在 `SplashActivity`（正常回列表）→ 确认**是本模块注入导致的回归**，不是 QQ 自身行为。
      - **已定位的硬事实**（临时日志 `backDiag`）：返回时只出现一条 `backDiag: doOnKeyDown passthrough native=true result=true finishing=false`，`AppActivity.onBackPressed` 一次都没走到；随后 `dumpsys activity activities` 里 **QQ 任务/Activity 全没了**（`SplashActivity` 被真正 finish，不是退后台）。
      - **已排除的假设**：① owner 拆分（生命周期类留 decor、返回/导航事件类只挂我们 ComposeView）——仍回桌面；② 切原生时把 ComposeView 从 decor `removeView` 彻底摘掉——仍回桌面；③ 只挂 decor 的 lifecycle owner 会导致宿主首帧崩（`ViewTreeLifecycleOwner not found from DecorView`，QQ 自己的 `o0.onAttachedToWindow` 要用），所以 decor 上那三个 owner 不能摘。
      - 当前状态：`UiHost.kt` 已回退到实验前版本（`git checkout HEAD --`），只保留 `HostOwners.platformBackInvoked` 里「native 模式不 moveTaskToBack」的守卫与 `QqUiHook` 的 `backDiag` 诊断日志（都是临时/待清理）。
      - 复测（2026-12-06 01:53）：干净冷启动后「我的 → 进入原生 QQ 页面 → 进会话 → BACK」，好友/群/冷启动共 5 次，`topResumedActivity` 都停在 `SplashActivity`，截图落在原生消息列表，**不再退到桌面**；我们的 Compose 界面返回也正常。
      - 期间加过 `Activity.finish()` 诊断 hook：返回时**根本没触发 finish()**；去掉 hook 复测行为不变 → 不是 hook 掩盖。
      - `backDiag` 临时日志已删；保留 `HostOwners.platformBackInvoked()` 的 native 守卫。
      - 若再复现：hook `MainFragment` / `SplashActivity.doOnBackPressed` 打点，并与 stock（`enabled=0`）对比。

# TODO
## VHAqq → ModernQQ 迁移（2026-12-19 10:48 项目结束；代码保留在工作区，未提交）

> 状态：P0（推送去重/返回键/卡片修复/会话摘要/查看器取消）、P1（查看器左右滑/九宫格/历史分页/区域解码/图片编辑器/相机临时文件）、P2（按住说话/录音浮层；转文字入口已按用户要求删除）及本地补丁（图片双击放大动画、视频缩放+全屏横屏）已随 **v0.9.7（versionCode 23）** 发版提交。以下验收项未再推进，迁移到此收尾。

- [x] P0-1 推送去重：删模块自建通知，交 QQ 原生推送（2026-12-19，编译通过）
- [x] P0-2 返回键/手势：去重、预测性返回默认开启、根级 NavigationBackHandler、hook 继承链（2026-12-19，编译通过）
- [x] P0-3 消息卡片：入群 JSON 灰条、邮箱卡片兜底 mail.qq.com、ARK 跨层字段、openArkCard 接入两套 UI（2026-12-19，编译通过）
- [x] P0-4 会话列表 [无消息] 兜底：后台 `getAioFirstViewLatestMsgs` 摘要缓存 + 刷新（2026-12-19，编译通过）
- [x] P0-5 查看器退出停止后台流量：会话取消/断连/映射抑制/分块可取消（2026-12-19，编译通过；本仓库为单图查看器，历史扫描取消接入 P1）
- [ ] P0 真机点按验收：① 新消息不再弹模块通知；② 聊天页/空列表预测性返回动画与退出不连跳；③ 入群灰条显示「加入了群聊」、QQ 邮箱提醒卡片可点、第三方 ARK/小程序卡片可点；④ 只有灰条的会话显示摘要而不是 [无消息]；⑤ 打开大图后退出，`logcat` 出现 `imageOriginal: cancelled` / 不再有 HTTP 下载日志
- [ ] P1 真机点按验收（补）：图片查看器双击放大/还原应有 220ms 缓动动画，放大态双击平滑回 1x（2026-12-19 09:00 已打补丁、装机未提交）
- [ ] P1 真机点按验收（补）：视频查看器双指/双击放大、放大后单指平移、双击还原，全屏按钮切横屏+隐藏系统栏、退出全屏恢复竖屏（2026-12-19 09:08 已打补丁、装机未提交；SurfaceView 渲染器模式下缩放不生效属已知限制）
- [ ] 视频全屏横屏修复验收（2026-12-19 10:30，已装机未提交）：按全屏进入横屏且保持不弹回竖屏；手机转横屏视频页跟随横屏、转回竖屏自动退出；退出全屏回竖屏；离页后回到 QQ 原生竖屏行为。logcat 关键字 `hookPadOrientationLock: hooked pad.c.c` / `skipped pad.c.c during video fullscreen` / `videoRotationOverride: active=`
- [x] P1 图片/视频查看器（2026-12-19，代码已迁移、编译通过、装机未提交）：左右滑 + 九宫格 + 历史分页(`loadAllChatImages`) + 视频进混合查看器/全屏 + 超长图区域解码 + 相册选图确认/QQ 图片编辑器 + 相机临时文件清理
- [ ] P1 真机点按验收：① 图片查看器左右滑切上一张/下一张、顶栏九宫格列表可定位；② 上拉滑到历史图片/视频；③ 视频气泡进入混合查看器并点播放进全屏；④ 超长/超宽图放大不糊；⑤ 相册多选后出现「发送图片」确认层，点「编辑」进 QQ 图片编辑器，返回后替换；⑥ 拍照/录像后系统相册无临时文件残留
- [x] P2 语音（2026-12-19，代码已迁移、编译通过、装机未提交）：应用内 MediaRecorder 录制转码发送、QQ 风格输入栏切换（voiceMode）、录音浮层（波形+取消/转文字胶囊+松开条+动画）、震动反馈、滑到转文字调 `translatePtt2Text`，成功转文字后撤回原语音、离页取消录音
- [ ] P2 真机点按验收：① 输入栏左侧麦克风 ↔ 键盘切换，中间显示「按住 说话」；② 按住 ≥1s 松手发出语音；③ 按住左滑到「取消」震动、松手取消不发送；④ 按住向右上/中间松手均为发送（2026-12-19 10:00 已按用户要求删除「转文字」选项，仅保留取消与发送）；⑤ 录音中离开页面不残留录音
- [x] 迁移完成后：提交 + 更新 HANDOFF/TODO/DECISIONS（P0 随 v0.9.5 提交，tag `21-0.9.5`）

- [x] 图片 / 视频详情页补齐 Miuix 版本（2026-12-12 16:40）：都按「Screen 持状态 + Material/Miuix 只渲染」拆成三文件；图片页两套 UI 外观一致，视频页 Miuix 用 `MiuixIcons` + Miuix `Slider` + 文字「全屏/退出全屏」（图标集没有 Fullscreen）。真机两套均验证通过
      - 顺带修掉两个真 bug：① 视频页黑底失效（`VideoView` 的 `SurfaceView` 打洞透出下层）→ `holder.setFormat(PixelFormat.OPAQUE)` + `setBackgroundColor(BLACK)`；② 视频播不出来（`setVideoPath` 把无 scheme 的绝对路径当 content URI → `No content provider`）→ 本地文件改走 `setVideoURI(Uri.fromFile(file))`
      - 剩余：Miuix 图标集（156 个）没有 `Fullscreen`/`FullscreenExit`，全屏切换暂时只能用文字按钮；等图标集补齐再换成图标
- [ ] 视频页「保存视频」在两套 UI 下的相册落盘未逐一验证（本轮只验证了播放与全屏切换）
- [x] 「我的文件」行右侧 ⋮ 真菜单（2026-12-12 15:05）：四项「打开 / 转发 / 查看来源聊天 / 复制文件名」，Material 用 `OffsetAnchoredExpressiveMenu`、Miuix 用 `GlassMenuState`+`GlassMenuHost`；`Forward`/`Locate` 仅在条目带 `chatId`+`msgId` 时出现（60 天前老条目没有来源信息）；两套 UI 真机均验证通过
- [x] 用户资料页：备注合并成一个可点框（2026-12-06 12:47）
- [x] 用户资料页「分组」写入：改用内核真实 categoryId（`setBuddyCategory`）已实测生效；「特别关心」(9999) 是虚拟组，写不进，已在选择器里隐藏（2026-12-06 13:16）

- [x] 号码/QQ 号操作面板：Miuix 下改玻璃对话框；「找人/群」跳原生搜索页并预填（2026-12-06 12:22）

- [x] 分组页点击展开、点成员进资料页、成员显示真实头像（2026-12-06 11:40）

- [x] 发布 0.4.0（2026-12-06 11:26）：versionCode 8，APK sha256 `41be6668…1ffef`，tag `8-0.4.0`，两仓库 release 已上传

- [x] 标签改成 QQ 原生分组（2026-12-06 11:22）：数据走 `BuddyService.getBuddyListFromCache` 的 `BuddyListCategory`，分组页只读，Miuix 下弹层改 `GlassDialog`

- [x] 服务页点任意服务都弹 Toast（2026-12-06 11:02）：`ServicesMaterial/Miuix` 的 `showComingSoon` 包装先弹 toast 再打开，已删除；兜底文案改 `services_open_failed`

- [x] 用户资料页「标签」可编辑（2026-12-06 10:57）：`TagEditorDialog` 勾选/新建，与标签页共用 `ContactTags` 本地存储
  - 已知小瑕疵：对话框是 Material `AlertDialog`，Miuix 风格下外观不统一

- [x] 「频道」显示宿主真实头像（2026-12-06 10:48）：`IGPSService.getGuildAvatarUrl` + 本地缓存，列表与「我的频道」页均生效
- [x] 「我的关联QQ账号」头像：按 `ISubAccountApi.getAllSubAccountInfo()` 首个子账号 uin 取头像；本机 0 条绑定 → 仍是图标

- [x] 「新的朋友」补完（2026-12-06 10:27）：添加好友 → 原生 `AddContactsActivity`；申请行点击 → `Route.ContactDetail(uid/uin)`
  - 列表数据本来就是宿主真实数据（`getBuddyReq` + `OidbSvc.0xd69`），本机 0 条待处理申请 → 显示空态
  - 待验证：接受/拒绝（`approveFriendRequest`）需要真实待处理申请

- [x] 联系人「频道」= 我加入的频道（2026-12-06 10:22）：`QqBridge.loadJoinedGuilds()`（GPS `getGuildList()`）+ `Route.MyGuilds` 列表页（Material/Miuix），点行进原生频道页
- [ ] 可选：频道行头像还是本地 `guild` 图标（`GProGuildInfo` 只给 `getAvatarSeq():long`，要显示真实头像得再调 `getGuildAvatarUrl`）

- [x] 标签功能（2026-12-06 10:05）：QQ 9.2.55 原生无标签、内核无读接口 → 做成本地标签
  - `data/repository/ContactTags.kt`（prefs `modernqq_contact_tags`，`id \t name \t ids`）+ `TagsScreen` 状态宿主
  - 新建 / 点卡片选成员（真实联系人）/ 长按重命名·删除；Material + Miuix 两套 UI 同步
  - 真机验证通过，重启后标签保留，FATAL 0

- [x] 联系人页「公众号」改成「频道」并接宿主原生（2026-12-06 02:09）
  - `contacts_guild` + `ContactQuickEntry(hostPage = true)`；`HostPageSource.openNativeGuildHome()` + `QqBridge.openNativeGuildHome()`。
  - 用 `IGuildMainFrameApi.gotoGuildTab(Context, 1, Bundle())` 切到频道 tab（0 消息/1 频道/2 联系人/3 动态）；失败回落频道会话页。
  - 关键：先 `switchToNativeUi()` 再切 tab，否则切换被我们自己的 Compose 覆盖层挡住。
  - 真机 Material / Miuix 均进入原生频道 tab；`Route.OfficialAccounts` 已无入口（代码保留）。

- [x] 我的 → 服务：12 个格子接到宿主原生页面（2026-12-06 01:45）
  - `HostPageSource.openNativeService(icon)` + `QqBridge.openNativeService`：钱包走原生钱包页，其余走 `QQBrowserActivity` + url（vip/game/mail/chong/maoyan/qunar/pay/docs/meeting/weiyun/kf）。
  - `ServicesScreen.onOpenService` 派发；`ServicesMaterial/Miuix` 的格子 `onClick` 改成 `(ServiceEntry) -> Unit`。
  - 真机 12 项逐条验证；`life.qq.com`、`ti.qq.com`、`mqq.qq.com` 不可用已替换。
  - 未 commit（等下次发版一起）。

- [x] 发布 0.3.0（2026-12-06 01:34）
  - `versionCode 7` / `0.3.0`；APK 4,318,229 B，sha256 `9c72ed5bf5e0cbe577951da0f7306a5969d0088894eafc9c97323e4797d78604`；提交 `b3ed2d7` + tag `7-0.3.0`，两仓库 release 均有资产。

- [x] 联系人页右上角图标 → 宿主原生「找人 / 找群」（2026-12-06 01:32）
  - `ContactsPager.onAddContact` → `HostPageSource.openNativeAddContact()`（`AddContactsActivity`），失败回退 `Route.AddFriend`。
  - 真机打开原生找人/找群页，`launched via=SplashActivity`。

- [x] 「腾讯QQ频道」「我的关联QQ账号」恢复图标（2026-12-06 01:22）
  - `ChatAvatar` 新增 `avatarIcon`（`"guild"`→`Icons.Filled.Forum`、`"associated"`→`Icons.Filled.Link`），`ChatItem.avatarIcon` + `mapRecentContact` 赋值 + 两套列表行透传。
  - 真机 Material / Miuix 两套均显示图标，FATAL 0。

- [x] 频道显示真实频道名 + 「频道」「我的关联QQ账号」点击进宿主原页面（2026-12-06 00:42）
  - 频道名：`guild.util.bf.f()` → `IGPSService.getGuildInfo(String)` → `IGProGuildInfo.getGuildName()`（内核没有频道资料），失败回退 `getGuildService().getGuildInfoFromCache`。
  - 点击：`ChatPager.onOpenChat` 分流，`tim_16_*` → `gotoConversationGuild(Context, JumpGuildParam(guildId, ""))`；`tim_131_9992` → `AssociatedAccountActivity`。
  - 踩坑：`gotoGuild(Context, BaseGuildShareParam)` 不可用（`BaseGuildShareParam` 无无参构造）。
  - 真机：频道页 / 关联账号页均正常打开，FATAL 0。

- [x] 聊天信息页名字过长自动滚动（2026-12-06 00:26）
  - `ChatInfoMaterial.kt` / `ChatInfoMiuix.kt` 的名字 `Text`：`overflow=Clip` + `softWrap=false` + `Modifier.basicMarquee()`（溢出才滚）。
  - 真机：长名群（1136847965）聊天信息页连拍 3 帧，Material 与 Miuix 名字都在左右移动。

- [x] 发布 0.2.1（2026-12-06 00:18）
  - `versionCode 6` / `versionName 0.2.1`；APK 4,315,181 B，sha256 `c5d28e8e1d28da7ea3203aa97e464f5ee8d59a138973d753a186c351e90df671`。
  - 提交 `3ce5247` + tag `6-0.2.1`；两仓库 release 均已上传 `ModernQQ-v0.2.1.apk`（下载复算一致）。

- [x] 「QQ频道」「我的关联QQ账号」不再显示「QQ用户(0)」（2026-12-06 00:07）
  - 根因：`mapRecentContact` 标题兜底 `QQ用户($peerUin)`，而 chatType=16（频道）/ 131（关联账号）的 peerUin 恒为 0。
  - 修法：`associatedAccountUid = 9992L` → 「我的关联QQ账号」；`chatType == 16` → `guildNameOf()` 取频道名、取不到回退「频道」；兜底改 `peerUin > 0 ? QQ用户(n) : 会话`。
  - 真机：频道行显示「频道」、「我的关联QQ账号」正常；临时 `recentDebug` 日志已删。
  - 遗留：频道行还没显示真实频道名（`guildNameOf` 同步取 `getGuildInfoFromCache` 目前拿不到，等内核缓存后再说）。

- [x] 「加号 → 创建群聊」不再报「群创建失败」（2026-12-05 23:57）
  - 修 `createGroupByBean` 回调：`com.tencent.qqnt.troop.b` 只有 `onResult(int,String,String,boolean)`，之前拦错了方法名所以永远超时。
  - 内核两条路仍不可用：带成员 → `1006`；去掉成员 → `code=2 服务器忙`（原生页同样参数 `errCode:0`，推测缺 `refreshCreateInfo` 的服务端配置）。
  - 定案：+ 菜单改走宿主原生建群页 `QRoute.api(ITroopCreatePage).launchCreatePage(Activity)`（`QqBridge.openNativeCreateGroup()` + `HostPageSource.openNativeCreateGroup()`）。
  - 真机：原生建群页正常拉起，选 2 人创建成功（群号 1136847965，测试群）。

- [x] 本机改过的他人头像在「消息」「联系人」列表生效（2026-12-05 23:32）
  - `ContactAvatar` 加 `uidKeyOf` / `pick`（`tim_(数字|friend|group)_` → uid），save 同时写原 id 与 uid 两个键，老数据在 `ensureLoaded` 里补 uid 键。
  - 新增 `ui/component/ContactAvatarPath.kt` 的 `rememberContactAvatarPath(id, fallback)`，会话行 ×2 + 联系人行 ×2 接入。
  - **踩坑**：保存文件名固定时换图不刷新（Compose 按路径缓存图片）；改成带时间戳的文件名并删旧图。
  - 真机验证：Haper 改洋红 → 消息列表 + 联系人列表同时变，重启保持。

- [x] 修「长按改他人头像」的 Toast 文案（2026-12-05 23:12）
  - 原来误用预览下载的 `chat_avatar_saved`「头像已保存到相册」；新增 `chat_contact_avatar_saved` / `_failed`，两套 UI 改指向；真机验证通过。

- [x] 消息里的号码识别 + 四项操作（2026-12-05 22:57）
  - 桥接不用改：号码直接从消息文本里正则识别。
  - `ui/screen/chat/LinkText.kt`：新增 `LinkSpanKind { URL, MENTION, QQ, PHONE }`；`linkifyContent` 加 `numberColor` / `onNumber`；`PhoneRegex = (?<!\d)(?:\+?86[-\s]?)?(?:1[3-9]\d{9}|0\d{2,3}[-\s]?\d{7,8})(?!\d)`、`QqNumberRegex = (?<!\d)[1-9]\d{4,11}(?!\d)`，先电话后 QQ，跳过与 URL/@ 重叠的片段；数字带下划线提示可点。
  - 新增 `ui/screen/chat/NumberActionSheet.kt`：Dialog 面板，四项 = 复制 / 呼叫（`ACTION_DIAL tel:`，仅电话）/ 添加到手机通讯录（`ACTION_INSERT` + `ContactsContract.Intents.Insert.PHONE`，仅电话）/ 找人/群（`Route.GlobalSearch(number)`）。
  - `Route.GlobalSearch` 从 `data object` 改成 `data class GlobalSearch(val keyword: String = "")`；`ModernQQRoot` 传 `key.keyword`；`GlobalSearchScreen(initialKeyword: String = "")`。
  - 两套气泡都接入（`TextBubbleMaterial` / `TextBubbleMiuix`），`userId` 判定沿用 `message.atList`。**注意**：纯文字消息走的是 `TextBubble*`；带真实图片的走 `MultiPartBubble*`（那里的 `linkifyContent` 还没传 mention/number 参数，属已知缺口）。
  - 真机（Material）：`tel13800138000qq123456789` 里 `13800138000` 与 `123456789` 均着色（采样像素 `#BBDEFB`）；点号码弹出面板，标题为号码本身，四项齐全；点「找人/群」跳到全局搜索并预填号码、命中该消息。
  - strings 新增 `chat_number_copied / copy / call / add_contact / find / action_failed / add_contact_failed`。


- [x] 消息里 `@某人` 标蓝 + 点击跳资料页（2026-12-05 22:47）
  - 模型 `ChatAt` / `ChatMessage.atList`；桥接 `collectAtList` 从 TextElement 取 `atType` + `atNtUid`。
  - `linkifyContent` 支持 mention（先按 `atList` 原文精确匹配带空格的昵称，正则兜底）。
  - 新增 `openMentionProfile`：有 uid 直接跳 `Route.ContactDetail`，无 uid 再查群成员。
  - 踩坑：只按昵称匹配会失败（`@花开富贵`），必须用元素里的 uid；ADB 点击要落在蓝色文字上。
  - 遗留：Miuix 侧代码与 Material 完全同源（同一个 `linkifyContent` + `openMentionProfile`），本轮真机只在 Material 上复核过。

## 正在进行

（无。上一轮「换头像真上传」已结案，见下。）

## 结论：换头像真上传走不通（2026-12-05）
- 老 QIPC `CommonModule/set_avatar` 恒回 `code: -10000, desc: file not exist`（10 种路径写法全灭）。
- NT 内核 `IKernelProfileService.setHeader` 拿不到：`getProfileService()` 返回的 `ProfileService` 是混淆包装类，
  按签名唯一命中的 `x0` 实际是改昵称（曾把昵称写成文件路径，已改回 `Haper`）。
- QQ 自己的裁剪界面能起但产物同样过不了上传。
- 已落地：头像**仅本机生效**（编辑资料页「头像」卡片 → 系统图片选择器 → `SelfAvatar`，各页 `collectAsState` 跟图）；上传入口 `QqBridge.setSelfAvatar` 保留为恒 false 占位 + 说明。
- 详细证据与下一步建议见 `HANDOFF.md`「换头像『真上传』整条路走不通」。

## 已完成：编辑资料跳宿主原生页（2026-12-05 21:15）
- ✅ 「我的」页「编辑资料」按钮 → 直接打开 `com.tencent.mobileqq.activity.FriendProfileMoreInfoActivity`（零 extras）。
- ✅ 拿不到宿主 Activity 时退回 `appContext + FLAG_ACTIVITY_NEW_TASK`；独立 App 形态仍走自研的 `EditProfileMaterial/Miuix`。
- 备注：原生页里点「头像」进 `AIAvatarProfileThemeActivity`，**那才是真正能改服务器头像的入口**；自研上传（`setHeader`/QIPC）已确认走不通，见上。

## 已完成：钱包跳宿主原生页（2026-12-05 21:25）
- ✅ 「我的」页「钱包」→ `QPublicFragmentActivity` + `public_fragment_class=com.tencent.mobileqq.qwallet.home.QWalletHomeFragment`，直接打开完整 QQ钱包页。
- ⚠️ 直接起 `com.tencent.biz.TenpayActivity` 会立刻自杀（`QWalletToolFragmentActivity.doOnCreate` 缺 fragment 参数后 `finish()`），别再试。
- 数据源：`HostPageSource.openNativeWallet()`（原 `ProfileEditSource` 已重命名合并）。

## 已完成：「我的文件」不再闪示例数据（2026-12-05 21:29）
- ✅ `FilesMaterial.kt` / `FilesMiuix.kt` 初始值按 `AppDataSources.myFilesSource != null` 分流：宿主形态从第一帧就是真数据（`storage` 初始 `null` + `loading` 标记，空态只在 `!loading && files.isEmpty()` 时显示）。
- 真机 Material / Miuix 均抓帧确认无假数据闪现。

## 已完成：群成员宫格可直接进用户资料（2026-12-05 21:40）
- ✅ 聊天信息页群成员宫格：点任意成员头像/名字 → 该成员的用户资料页（`Route.ContactDetail(contactId="", chatId, uid, uin)`）。
- 修法：`MemberItemMaterial/Miuix` 自己加 `clickable` 消费点击（原来会冒泡到整卡的「查看全部成员」）；`ChatInfoScreen` 新增 `onOpenMemberProfile` 透传两套 UI。
- 真机 Material / Miuix 均验证通过，「查看全部 N 位成员」行为不变。

## 已完成：「我的」页长按头像换本地头像（2026-12-05 21:50）
- ✅ `ProfileHeaderMaterial` / `ProfileHeaderMiuix`：头像套 `Box` + `combinedClickable(onLongClick = 打开系统选图)` → `SelfAvatar.save` → 本机立即生效 + Toast。
- ⚠️ 踩坑：`Box` 上加 `.clip(CircleShape)` 会把头像外的**在线绿点**裁掉，已去掉 clip。
- 真机验证：长按 → `PhotoPickerActivity` → 选图 → 头像更换且绿点完整。

## 已完成：通话记录按时间正确插入（2026-12-05 22:00）
- ✅ 根因：通话消息 `getMsgSeq()` = 0 → `sortTime` 退化成雪花 `msgId`，被排到列表末尾。
- ✅ 修法：`QqBridge` 里 4 处展示排序改 `compareBy({ it.timeMillis }, { it.sortTime })`；分页游标改用真实 `message.seq`。
- 真机 HaHa 单聊顺序已与原生一致（16:17 → 17:12 → 18:55 → 19:18）。临时 `DEBUG_ORDER` 日志已删。

## 已完成：0.2.0 发版（2026-12-05 22:03）
- ✅ versionCode 5 / versionName 0.2.0；module.prop 同步。
- 内容：移除我的收藏、我的文件接真数据且不闪示例、编辑资料/钱包跳原生页、群成员宫格进资料页、长按我的头像换本地头像、通话记录排序修复。

## 已完成：聊天信息页头像预览 + 长按下载（2026-12-05 22:23）
- ✅ 单聊聊天信息页点头像 → 全屏预览（`ChatInfoAvatarPreview` 共享组件，两套 UI 都接）。
- ✅ 预览内长按头像 → 保存到 `Pictures/ModernQQ`（API 29+ 走 MediaStore），Toast 提示。
- 群聊有管理权限时仍走「更换群头像」，行为不变。
- 坑：QQ 头像缓存名常是 `xxx.0`，扩展名要白名单兜底成 `jpg`，否则存成 `.0.jpg`。

## 已完成：长按他人头像 → 本机改他人头像（2026-12-05 22:34）
- ✅ 新增 `data/repository/ContactAvatar.kt`（chatId → 本地图片，SharedPreferences 行格式 + StateFlow）。
- ✅ 聊天信息页长按头像选图 → 本页 + 聊天页顶栏都换图；重启后仍在。
- 群聊不受影响（仍走「更换群头像」）。
- 待办：会话列表行还没用这层覆盖（仍显示宿主原头像）。

## 待办

（按优先级）

0. **设备覆盖安装新 APK**（最高优先，当前设备装的是坏包）
   - 设备 `3B157N001GB00000` 上仍是 sha256 `24061eab…`，`module.prop` 为 `0.1.0`/`1`
   - 命令：`./tools/install_and_enable.sh`（或 `adb -s 3B157N001GB00000 install -r app/build/outputs/apk/release/app-release.apk`）
   - 装完在 LSPosed 管理器里确认显示 `0.1.1 (2)`，再重启 QQ 验证模块仍加载

1. ~~**补最后 1 个单聊头像**~~ ✅ 无需修（2026-12-05 14:15 结案）
   - 原判断 `c2cAvatars=4/5` 是会话数统计口径差异；实机日志已变 `avatars=6, c2cAvatars=5/6`（7 条会话，含 1 个群）
   - 唯一占位「QQ用户(0)」经用户确认为本机确实没有该会话头像（我的关联QQ账号），不是桥接问题
   - 结论：头像链路 `chatAvatarPath():2577` / `uinForUid():2514` 无需改动

2. ~~**`module.prop` 版本号对齐**~~ ✅ 已完成
   - `app/src/main/resources/META-INF/xposed/module.prop` 已改为 `version=0.1.1` / `versionCode=2`，与 `app/build.gradle.kts:84-85` 一致
   - ⚠️ 但 `module.prop` 只影响**新打的包**；旧 release 资产里打包的仍是 0.1.0，见上方「正在进行」第 3 项

3. **Xposed 仓库 Description（只能用户在网页填）**
   - https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/settings
   - 填 `ModernQQ`；不填不会出现在 modules.lsposed.org 与 LSPosed 管理器列表
   - 填完最多 3 个工作日收录；超时在 https://github.com/Xposed-Modules-Repo/submission/issues/2983 追问

4. **群管理能力补齐**
   - 卡点：`com.tencent.qqnt.troop.h` 是接口，唯一方法 `b(III)V` 与期望的回调形状不符
   - 目标能力：踢人 / 设管理员 / 禁言 / 退群 / 解散 / 改群名 / 改群昵称 / 群简介 / 发公告
   - 入手点：`QqBridge` 群管理段 + `QqCompat.findClassOrNull()` 换探测目标

5. **去掉剩余混淆名依赖**
   - `QqBridge.kt:2948`（`name=="m" && parameterCount==2`）
   - `QqBridge.kt:3494`（`name=="o" && parameterCount==5`）
   - 做法：参照 `QqCompat.recentContacts()` 改成「接口 + 签名特征 + 分层回退」

6. **二级页接真实数据**（当前示例数据）
   - 我的收藏 / 我的文件 / 钱包 / 服务 / 标签 / 公众号
   - **表情包**：`emoji: stickerPacks count=0 raw=0 withCover=0 first=[]`、`emoji: favorites loaded count=0 withPath=0 raw=0`
     - 已用原生 QQ 同机对照（2026-12-05 14:13）：原生表情面板的「最近使用 / 超级表情」有内容，但表情包 tab 封面格同样为空、收藏页同样无内容
     - 结论：**本机未安装表情包、未收藏表情**，桥接 `loadStickerPacks():1480`（`IEmoticonManagerService.syncGetTabEmoticonPackages(0)`）返回 0 与宿主一致
     - 下一步：若要验证桥接真能拉到表情包，需先在宿主里装一个表情包再复测；不需要装的话此项可关

7. **通知栏消息接入**（`IKernelMsgListener` 的推送侧已有，缺通知展示与点击跳转）

8. **README 补截图**
   - `docs/screenshots/` 被 `.gitignore` 排除（防真实聊天数据）
   - 若要用示例数据截图，需新建独立目录（如 `docs/screenshots-demo/`）并放开忽略规则

## 已知问题

| 问题 | 影响 | 状态 |
|---|---|---|
| ~~1 个单聊会话无头像~~ | 无 | 已结案：对方本身无头像（2026-12-05） |
| ~~`module.prop` 版本滞后~~ | LSPosed 显示旧版本 | 已修（0.1.1/2） |
| 群管理部分降级 | 部分管理动作不可用 | 已知限制 |
| `QqBridge.kt:2948/3494` 按混淆名找方法 | 换 QQ 版本会断 | 待改（TODO 5） |
| `9.2.55` 上 `getRecentContactListSync*` 返回 `errCode=1 "msg service is nullptr"` | 无（已走回调通道） | 已绕过 |
| 设备 `adb logcat -d -s <TAG>:*` 不可靠 | 排查不便 | 用 `grep -a` |
| `am start` 可能被 OPPO AppQuickStart 预热绕过注入 | 注入失败 | 让用户从桌面点开 |
| 换签名后不能覆盖安装 | 装机失败 | 先 `adb uninstall` |
| 设备 QQ 是 **9.2.55 (12840)**，README 基线写的是 9.3.75 | 文档与实机不一致 | 待确认是否统一 |

## 暂不做

- **协议层改造**（不走 SSO / OIDB 自己造包，只调用 QQ 已有能力）
- **已读回执**
- **自动化点按/输入测试**（项目约定：功能由用户点，logcat + 截图取证）
- **宽屏 `Sidebar Style`**、**Miuix 固定头页面玻璃顶栏穿内容**（上游遗留）
- **真实 MarketFace 贴纸发送的剩余边缘场景**、**APNG / 魔法表情发送**
- **TIM 原生输入法状态下的宿主兼容问题**（QQ 侧未复现，先不动）
- 每日小修不 bump 版本号（只有用户明确要求发版时才升 `versionName` / `versionCode`）

## 设计边界（不是待办）

- 实时模糊（`textureBlur`）与悬浮底栏（`FloatingNavigationBar`）是 **Miuix 专属**，M3E 侧只渲染纯色 `ShortNavigationBar`，不追等价（`DECISIONS.md` 决策 9）。「显示底栏」开关同理只服务 Miuix。不要在「两套 UI 同步」的名义下给 M3E 加仿制品，也不要反过来删 Miuix 的能力。

## 进行中

- [ ] 验收 PR #14 合并后真机回归（已合入 `main` 本地提交，已发布 `v1.3.0`（tag `82-1.3.0`，versionCode 82 / versionName 1.3.0），仅编译与 Zygisk 打包验证，尚未发 Release）：1) 链接卡片/QQ空间动态（豆腐块/TofuRecord/ARK）点击跳转与预览；2) 外部表情包/自定义表情面板与收藏表情加载；3) 闪照开关（FlashPicHook）、防撤回开关；4) 热更新插件导入/加载（`PluginHost`）；5) 服务号聚合页 `tim_60_0` 与 QQ 提醒 `tim_132_` 入口；6) 原 main 的戳一戳灰条、公众号文件夹跳转、通知不被 TPUSH 清理回归。

- 举报入口（`openNativeReport`）已接宿主「违规场景」页并通过真机验证；**单聊**目前复用群举报工具方法，选项文案仍写成「该群聊…」。要改成单人版需要自己实现 `kotlin.jvm.functions.Function1` 回调，绕开 `TroopJuBaoUtils` 里写死的 `Bundle{chattype=1}` 并手工构造 `com.tencent.mobileqq.dt.api.b`（混淆字段），或改用 `NTJuBaoUtil.b(...)` 的其它场景号。
- 验证该功能时**不要点「下一步」**，避免产生真实举报提交。

## 举报入口（单聊）

- 单聊分支当前**直接返回 false**（不调任何举报 API），因为唯一试过的单聊场景号 `22001` 会直接提交举报（见 `HANDOFF.md` 17:57 事故记录）。
- 若要补上：只能找「会弹违规场景选择页」的单聊场景号，或改成打开对方资料页由用户自己点举报；任何新尝试都必须是可撤销的，且不许真提交。

## 「我的文件」刷新

- 已接宿主事件刷新：`LiveFiles.version`（宿主推送打脏）+ `ON_RESUME`，800ms 去抖、2s 最小间隔、仅 RESUMED 时扫描。
- 待验证：真的在别的会话发一个新文件、停在「我的文件」页等推送到来时列表能自动多出这一条（本轮只验证了触发链路日志，没有造新文件）。

## 「新的朋友」

- 已做：`FriendRequest.listKey`（方向+人）统一去重键、桥接与 UI 共用；`dedupeFriendRequests` 页面兜底；
  两套 UI 的列表 key 改 `listKey`；接受/拒绝改逐行乐观更新 + 成功重拉 + 失败回滚 + Toast。
- 待验证：需要一条真实好友申请才能跑通去重/乐观更新/失败回滚三条分支（本机申请数为 0，且不造真人申请）。

## 设置跨进程同步

- 已做：宿主改设置 → 显式组件广播 → 模块 `SettingsSyncReceiver` 写自己的 `settings.xml`；
  启动时全量补发；QQ 重启后设置保持（真机验证）。
- 限制：模块 App 处于 stopped（如刚重装）时广播会被系统/OEM 自启动管理拦掉，需点开模块 App 一次。
- 已废弃通道（别重复踩）：`getRemotePreferences().edit()`（只读）、provider + `ContentResolver.call`（Unknown authority）、`startService`（后台服务被禁）。

## 「+1」标记

- 已做：按会话持久化（`data/repository/PlusOneMarks.kt`，prefs `modernqq_plus_one`，每会话上限 200 条），
  离开/重进聊天页、进程重启后标记仍在；非文本复读失败时给「无法转发到当前会话」的明确提示。
- 未做：服务器侧表情回应同步（别人的 +1 看不到）；标记不随「清空聊天记录」自动清理（需要时调 `PlusOneMarks.clear`）。

## 系统消息（灰条）

- 已做：补 `emojiReply/block/wallet/aioOp` 四类灰条；XML 灰条属性与标签体两种取文案方式；
  每条灰条都带 `systemRaw` 快照，点胶囊可看原文（两套 UI）。
- 未做：`aioOpGrayTipElement.operateType` 各取值的文案（语义无公开定义）；
  `systemUnknown` 兜底分支无真实数据验证。

## 名片卡片

- 已做：名片 Ark（`jumpUrl` 含 `show_pslcard`）单独渲染成头像+姓名+副标题卡片（两套 UI），
  点击用 uin 打开自家「用户资料」页；失败 Toast「打不开这个名片的资料页」。
- 未做：别人发来的名片未实测；`uidByUin` 失败时资料页只能显示加载失败（没有宿主原生资料页兜底）。

## 视频页

- 已更正：内置播放**是正常的**（此前「黑屏」是误判，视频本身是 QQ 界面录屏）。`PixelFormat.OPAQUE` 保留（填掉 SurfaceView 的洞）。
- 保留功能：「用其他应用打开」按钮（`openLocalFile`），失败提示「没有本地文件，无法用其他应用打开」。

- 已做：全屏切换改用自绘图标（`ui/screen/chat/VideoIcons.kt`，Material/Miuix 共用），Miuix 不再用文字按钮。
- 未做：Miuix 若日后提供官方 `Fullscreen` 图标，可替换自绘版本。

## 聊天页顶栏

- 已修：长标题时「头像+名字」整组外扩压住返回键（Miuix `sideReservePx=56dp` 内区居中；Material padding 48→56dp）。
- 约定：顶栏 overlay 一律在「扣除两侧按钮后的可用区」内居中，不要按整栏居中。

## 视频播放（未解决）

- 现象：视频页只有声音、画面全黑。已排除 `PixelFormat.OPAQUE`、`TextureView`、独立 Dialog 窗口三种改法，
  `enterVideoPreview` 传 null 锚点不弹页、传 decorView 抛 `InvocationTargetException`。
- 现状：播放页顶栏加了「用系统播放器打开」逃生口；`MEDIA_INFO_VIDEO_RENDERING_START` 会关掉转圈。
- 真正要解决需要让视频离开「叠在 QQ 窗口上的 ComposeView」：见 `HANDOFF.md` 20:33 的方案 A/B/C。

## 视频播放（部分缓解）

- 已可用：播放页顶栏「用系统播放器打开」→ `openLocalFile` → 系统播放器（真机验证通过；
  点击前要等控件出现约 0.9s）。
- 仍未解决：应用内播放页只有声音、画面全黑（`TextureView` 有帧但不显示；
  `enterVideoPreview` 实为 `enterToGallery(…, vp2.c, …)`，参数凑不齐）。
- 下一步：模块自带 `PlayerActivity` + QQ FileProvider URI 授权播放；或凑齐 `enterToGallery` 参数。

## 视频画面（排查中）

- 已定位/修掉：`SurfaceView` 父级 `clip(RoundedCornerShape)` → 画面整块变黑；已移除 clip。
- 已备样本：群 `tim_2_1136847965` 里的洋红测试视频「MODERNQQ-TEST」（6s），
  用来客观判断"有没有画面"（黑 vs 洋红），不要再拿聊天录屏当样本。
- 待确认：用户肉眼是否已见画面。

## 视频画面（已定案）

- 结论：`SurfaceView`（VideoView）在这套覆盖层里出不了画面；`TextureView + MediaPlayer` 可以，已设为默认。
- 五种实现的对比表见 `HANDOFF.md` `### 21:52`；开关 `adb shell settings put global modernqq_video_renderer <videoview|videoview_z|surface_on_top|texture|bitmap>`。
- 待办：`bitmap` 兜底实现目前 10fps，若以后要当真兜底需换 `MediaCodec`。

## 名片

- 已做：发送改成原生结构 `com.tencent.contact.lua` / `view=contact`（字段与原生逐项对齐，含空字段），原生 QQ 能正确解析出「昵称 + 推荐好友」。
- 未做：**头像仍是占位图** —— 原生名片头像用的是 `thirdqq.qlogo.cn/g?b=oidb&k=<不透明串>&kti=<token>&s=140`，
  `k/kti` 只有 QQ 自己能签发；试过 `q1.qlogo.cn`（https/http）与完全不带 `avatar` 字段三种写法，QQ 都不取。
  若要彻底解决，需要先从宿主拿到该用户真实的 faceUrl（待调研：内核 `Buddy`/`Card` 是否暴露该字段）。

## 编辑资料（生日 / 地区）

- 已做：独立 App 下用本地选择器 + prefs 持久化（`data/repository/EditProfileExtras.kt`，键 `birthday`/`region`）。
  宿主里「编辑资料」进的是 QQ 原生页，改的是账号真数据，本地字段只是兜底页在用。
- 未做/待查：`ProfileMaterial`/`ProfileMiuix` 里那个 `LaunchedEffect(Unit) { refreshSelfProfile() }` 没打出日志，
  需要确认页面是否走了别的渲染分支；确认后再算「保存后刷新资料页」完成。

## 编辑资料写回

- 已做：`SelfProfileSource` + `QqBridge.setSelfNick`（内核）/ `updateProfileDetail`（IProfileProtocolService），
  两套 UI 的「完成」改成只提交改动字段、失败保留草稿并提示失败字段。
- 卡点：宿主里「编辑资料」进的是 QQ 原生页，我们的编辑页在宿主不可达 —— 入口方案待定（改默认入口 / 加次级入口）。
- 待核实：`setProfileDetail` 的 `signature` / `sex` 键名与取值（调用点里只确认过 `birthday`/`age`/`key_constellation`）。

## 举报入口

- 群聊：宿主「违规场景」选择页（scene 22000），只选场景、不提交 —— 已真机验证。
- 单聊：**不调用举报接口**（scene 22001 会直接提交，属事故级风险），改为打开我们自己的「用户资料」页并提示去 QQ 内举报。
- 未做：宿主原生资料页（`FriendProfileCardActivity` 需要 `AllInOne` 参数，直接起会被自行 finish）；`IProfileCardApi` 其余方法签名待取。

## +1 复读的已知限制

- 语音消息的 +1 已改为「用本地文件重发一条真语音」，但**没有端到端验证过**：adb 打不出 300ms 内的双击，长按菜单在本机会锚到列表上方、点不准，气泡左侧的 +1 圆钮点击也未触发。下次请人工点一次确认。
- 「[语音] 1"」这类文本气泡 = `forwardMessages` 对 PTT 的降级产物，不要再当成解析 bug。

## 名片

- 群名片已能发（原生 QQ 显示为「群名片」卡片）。`meta.contact.avatar` 与 `tagIcon` 必须是 `p.qlogo.cn/gh/<gid>/<gid>_1/100`，缺 `_1` 或被置空就会退化成个人名片。
- 选择器（`CardSharePicker.kt`）的「选择好友」分支还没真机点过；群分支、最近聊天分支已验。
- 名片头像仍是 QQ 占位图（个人名片），因为 `thirdqq.qlogo.cn` 的 `k/kti` 无法伪造。

## 独立 App 形态

- 启动路由 = `Route.About`（`ModernQQRoot.kt` 里按 `AppDataSources.chatSource == null` 判断）。关于页在独立 App 下不显示返回箭头。
- 关于页新增「示例页面」「界面风格」两项；界面风格弹层直接调 `SettingsViewModel.setUiMode(uiModeFromIndex(i))`。

## 群名片（未解决）

- 自造 JSON 缺服务端签发的 `authSig`（以及 `legacyUrl` 的 `k/authKey`），所以本地能画卡、对方收不到。`qm.qq.com` 的 QR 接口未登录返回 `ret=100001`，没法自行换取。
- 下一步只有两条：① 继续逆 `QRDisplayTroopShareCard` / `ITroopShareApi` 拿到签名流程（方法名全混淆，成本高）；② 改调 QQ 原生的名片选择页让它自己发（类名尚未定位）。

## 群名片（authSig）

- 已改为「服务端签名优先」：`sendGroupCard` → `requestNativeGroupCardArk()` → `sendCardArk(nativeJson)`；签名有两个来源（hook `troopmanager.api.impl.a#onResult`、以及解析历史里已有的签名名片自动缓存）。
- 待用户用**另一台设备**确认对方收到的确实是群名片卡片（本机渲染已正常，`sent native-signed ark` 日志已出现）。
- 若签名过期/取不到，当前会退回自造 JSON（对方可能收不到），并在 UI 上保留「打开 QQ 群资料卡由宿主分享」的兜底。

## 个人名片（推荐联系人）

- 已改为「复用真机原始 JSON」：`nativeContactCardArk[uin]` 缓存 + `sendContactCard` 模板优先，取不到才自建（`12:16` 已用 716B 模板发给 HaHa）。
- 已确认对端可用（12:16）。模板来源 = 历史里收到过的同名/同 uin 名片；没有历史模板时退回自建 JSON（可能对方收不到）。
- [ ] 待用户点按验收隐藏桌面图标：独立 App 关于页开关 → 桌面图标消失/恢复；QQ 内「我的→关于」同名开关可反转；两套 UI 同步
