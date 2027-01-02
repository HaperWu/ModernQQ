## 发版 v1.4.0（versionCode 92，tag `92-1.4.0`，2027-01-02）

- 用户指令：`v1.4.0`。本版包含 **issue #5 修复与迭代**（群成员列表同行显示 + 群聊天消息发送者昵称旁显示等级/头衔胶囊与铭牌图标，对齐原版 QQ 布局；新增设置开关「群成员等级、头衔与铭牌显示在用户名旁」默认开启；`GroupHonorParser` 解析 `MemberInfo.getGroupHonor` 与本地等级/专属头衔字段，铭牌图标后台下载缓存与自动补图，详见上方 issue #5 记录与 `DECISIONS.md` 决策 17/18）。
- 版本号：`app/build.gradle.kts` 与 LSPosed `module.prop` 均为 `versionCode=92` / `versionName=1.4.0`。
- 构建命令：`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk python3 tools/package_zygisk.py` → 构建成功（`assembleRelease` + native 打包）。
- 校验：`aapt2 dump badging` 为 `versionCode='92' versionName='1.4.0'`；APK 内 `module.prop` 为 `version=1.4.0 versionCode=92`；Zygisk zip 内 `module.prop` 为 `version=v1.4.0 versionCode=92`；Zygisk `payload/modernqq.apk` 与独立 APK 字节完全一致（`payload == apk: True`）。
- 产物 sha256（位于 `build/release-staging/`）：
  - `ModernQQ-v1.4.0.apk`（6,081,968 B）：`27d7831a9cc01e5ab643c1755497a54ddcb88546cdad378edf6724b72e28a5a2`
  - `ModernQQ-v1.4.0-zygisk.zip`（11,599,095 B）：`a974e3d82cf232b8e67bea3a9cce8dce08974f0f7a0ebb275de34d97508cf4d2`
- 远端发布与同步结果（2027-01-02 23:14）：
  - release commit：`eac2e25`（`release: v1.4.0 (versionCode 92)`），`main` 与轻量 tag `92-1.4.0` 均已通过 `git push` 推到远端（本地与远端 SHA 一致）。
  - Release：https://github.com/HaperWu/ModernQQ/releases/tag/92-1.4.0 （非 draft / 非 prerelease）。采用 `gh release create --draft` → 上传两个资产并核对 GitHub `digest` 与本地 sha256 完全一致 → `gh release edit --draft=false` 发布。
  - issue #5 已评论引用 v1.4.0 并关闭（`#5 CLOSED`）。
  - `sync-module-repo.yml` 自动触发（run id `53315896877`）执行 `completed success`；模块仓库 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 已生成非 draft release `92-1.4.0`（`ModernQQ v1.4.0`，资产 `ModernQQ-v1.4.0.apk` digest `27d7831a…` 与本地一致）。
  - 测试机（`SERIAL=7d047e79`）已安装正式 `1.4.0 / 92` APK（`install -r` Success，`dumpsys package` 确认 `versionName=1.4.0`、`versionCode=92`）并 `am force-stop com.tencent.mobileqq`，待用户桌面打开 QQ 验收 issue #5。


## 最新状态（2027-01-02）：Zygisk 支持 updateJson 在线更新检查（非发版改动，版本仍为 1.4.0 / 92）

- **改动**：`tools/package_zygisk.py` 在 Zygisk `module.prop` 增加 `updateJson=https://raw.githubusercontent.com/HaperWu/ModernQQ/main/update.json`（强制 LF），并在每次打包时自动生成：
  - 仓库根目录 `update.json`（已纳入 git 跟踪，main 分支推送后 raw URL 即刻生效）
  - `app/build/outputs/zygisk/update.json` 与 `changelog.md`（作为 Release asset 一并上传，`update.json.zipUrl` / `changelog` 指向对应 tag 的 Release asset）。
  - 支持 `--notes-file <md>` 指定 changelog 正文。
- **已同步更新已发布的 `92-1.4.0` Release**：
  - `ModernQQ-v1.4.0-zygisk.zip` 已用 `--clobber` 替换为带 `updateJson` 的新包（11,599,144 B，sha256 `359063276631aa5e1045a6319a492fde253c62b0d28df8fcce7c008734a5b529`），并新增上传 `update.json`、`changelog.md` 两个 asset。
  - **`ModernQQ-v1.4.0.apk` 未改动**（仍为 6,081,968 B，sha256 `27d7831a9cc01e5ab643c1755497a54ddcb88546cdad378edf6724b72e28a5a2`），tag `92-1.4.0` 未移动，镜像仓库无需重新同步。
- **更新链路说明**：已安装旧版 Zygisk 的用户升级到“本次及以后带 updateJson 的包”后，后续新版本发布时在 Magisk / KernelSU 模块页即可收到更新提示（按 `versionCode` 比较）；当前 v1.4.0 与 root `update.json` 的 `versionCode=92` 一致，不会自报更新。

## 工作规则与文档更新：放开模拟点击/测试、命令去序列号硬编码（2027-01-02，仅改文档与装机脚本默认序列号解析）

- **用户要求**：更新 `AGENTS.md`：允许模拟点击/输入做功能测试；常用命令不写死序列号；顺带清理过时内容。
- **同步修改避免规则冲突**：
  - `AGENTS.md`：规则 10 改为**允许**用 `input tap/swipe/text/keyevent` 等模拟交互做功能测试并截图/logcat 取证（注明部分 ColorOS/OPPO 机型 `am start` 可能命中预加载绕过注入，排障未注入时可从桌面点开复验，但已不再是禁令）；新增规则 11（常用命令不写死序列号，统一用 `SERIAL` / `ANDROID_SERIAL` 变量）；原规则 11–15 顺延为 12–16；常用命令示例全部改为 `adb -s "$SERIAL"`；清理 `versionCode 2 / 0.1.1`、`QqBridge 22,722 行`、`module.prop 版本滞后`、「DECISIONS 8 条」等陈旧描述，补充 `ModuleLifecycle` / `HookApi` / `ZygiskEntry` 关键文件。
  - `docs/AGENTS-detail.md`：第 3 节安装策略、第 4 节真机验证、第 5 节性能测量滑动、第 7 节用户授权范围全部改为允许模拟点击/输入/手势，不再写「不模拟点击/手势」。
  - `DECISIONS.md`：决策 6 中「不模拟点击/输入」标注已于 2027-01-02 废止并指向文末新决策；文末新增「放开模拟点击/输入测试、常用命令与装机脚本不写死设备序列号」决策。
  - `tools/install_and_enable.sh`：去掉写死默认序列号 `3B157N001GB00000`，`resolve_serial` 按 `$1` → `$ANDROID_SERIAL` → 唯一在线设备顺序解析，无法确定唯一设备时报错退出（不盲装）。
  - `HANDOFF.md` 底部「安装 / 快速迭代 / 运行取证 / 测试」命令块同步改为 `$SERIAL` 变量与允许模拟交互（历史记录段落保留原样仅作历史存档）。
- **验证结果**：
  - `bash -n tools/install_and_enable.sh` 语法检查 → OK；用 mock `adb` 只测 `resolve_serial` 的 5 个分支（参数优先、`ANDROID_SERIAL` 次之、唯一在线自动选、多台在线拒绝、0 台在线拒绝）全部通过，未实际执行安装、未碰真机。
  - `JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ./gradlew :app:compileDebugKotlin --console=plain` → **BUILD SUCCESSFUL in 8s**（8 actionable tasks: 8 up-to-date，仅改文档与 shell 脚本未触发 Kotlin 重编）。
  - `AGENTS.md` 与 `docs/AGENTS-detail.md` 中 `grep "3B157|不模拟|不允许模拟"` → 0 命中（历史记录段落与 `DECISIONS.md` 原文保留废止标记除外）。未改业务代码、未 commit / push。

## 调整 issue #5：等级 / 头衔 / 铭牌移到用户名旁（原版 QQ 样式）+ 新增设置开关（2027-01-02，未 commit / 未 push / 未发版）

- **用户反馈与目标**：此前成员行把等级/头衔/铭牌放在名称下方第二行，用户要求改为「显示在用户名旁」，参考 `/sdcard/tx1.jpg`、`/sdcard/tx2.jpg`（原版 QQ 布局：`[LV等级 头衔胶囊] 用户名 [铭牌图标]`，有专属头衔为彩色白字胶囊，无专属头衔为灰底 `LVxx 青铜/白银/黄金…` 默认等级称号），且聊天消息里发送者昵称旁也要同步显示，并提供设置开关「群成员等级、头衔与铭牌显示在用户名旁」。
- **设置开关**：`SettingsRepository` / `SettingsRepositoryImpl` 新增 `showGroupMemberMeta`（key `show_group_member_meta`，默认 `true`，未加入 `UI_SETTINGS_KEYS`）；`SettingsUiState` / `SettingsScreenActions` / `SettingsViewModel.setShowGroupMemberMeta` / `SettingsScreen` 已接线；`SettingsMaterial`（`SegmentedSwitchItem`，位于原生相册开关之后、`notificationMode` 之前）与 `SettingsMiuix`（`CardItem("showGroupMemberMeta") { SwitchPreference(...) }`）同步新增。字符串 `settings_group_member_meta` / `settings_group_member_meta_summary` 位于 `app/src/main/res/values/strings.xml`。
- **非阻塞成员映射与缓存刷新**：
  - `ChatSource`（`AppDataSources.kt`）新增默认返回 null 的 `loadGroupMembersCached(chatId): List<ChatMember>?`；`QqBridge.loadGroupMembersCached` 只走非阻塞 `groupMembersFast(groupCode)`（读缓存，缺失/过期时后台 `getAllMemberListV2` 刷新并广播 `DataUpdate.Kind.MEMBERS`），`QqChatSource` override。聊天页不调用会阻塞最长 8s 的 `loadGroupMembers`，也不调用 `loadGroupMemberRoles`（其内部 `ensureGroupMembersForManage` 缓存空时会同步阻塞查内核）。
  - `ChatDetailScreen` 通过 `rememberShowGroupMemberMeta()` 监听开关，开启且 `chat.isGroup` 时在 IO 线程读取缓存构建 `Map<uid/uin/name:显示名, ChatMember>`（`toGroupMemberMetaMap()`，`groupMemberMetaOf` 按 `senderUid` → `senderUin` → `name:` 查找），并订阅 `LiveEvents.dataUpdates`（`MEMBERS` 事件）自动刷新；关闭开关或非群聊时清空映射。
- **双 UI 共享元数据组件**：新增 `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/GroupMemberMetaInline.kt`：
  - `rememberShowGroupMemberMeta()` 监听宿主全局 `settings` prefs（`HostSettingsPrefs` 同步 `notifyChanged`）→ 设置页 pop 回聊天/成员页立即生效，不依赖 Activity `ON_RESUME`。
  - 胶囊文案：有专属头衔为 `"LV<memberLevel> <specialTitle>"`（彩色底），无专属头衔为 `"LV<level> <groupLevelDefaultTitle(level)>"`（灰底 `Color(0xFFA3A5AC)`，默认称号区间 1..10 青铜 / 11..20 白银 / 21..30 黄金 / 31..40 铂金 / 41..50 钻石 / >50 王者）。专属头衔颜色用 6 色 QQ 预设色系按头衔字符串稳定 hash 取色（内核 `MemberInfo` 无头衔颜色字段，已核实 `getMemberExtInfo` 的 `MemberExtInfo` 也没有头衔颜色 String 字段）。
  - 排版尺寸与 `SenderRoleBadge` 对齐：胶囊圆角 4.dp、白字 9.sp/11.sp、padding h4/v1、最大宽 110.dp（防超长头衔挤爆昵称）；铭牌最多 3 枚，`ContentScale.Fit`，聊天昵称旁 14.dp、成员列表 16.dp，未下载完显示最多 32.dp 宽的小字兜底并由 `rememberLocalImage(..., retryWhileMissing = true)` 自动补图。
  - 群成员页（`ChatMembersMaterial` / `ChatMembersMiuix`）：移除了原先名称下方的 `ChatMemberMetaRowMaterial` / `ChatMemberMetaRowMiuix`，改为同一行 `Row` 内 `LV胶囊 → member.name（weight(1f, fill=false) 省略号）→ 铭牌`；下方 `QQ:xxx · 管理员` 副标题保持不变。Miuix 的 `ChatMemberCardMiuix` 与 Material 的 `MemberListMaterial` / `ChatMemberRowMaterial` 均已透传 `showGroupMemberMeta`。
  - 聊天消息发送者行（`ChatDetailMaterial` / `ChatDetailMiuix` 的 `MessageRow*`）：顺序为 `[群主/管理徽标]` → `[LV头衔胶囊]` → `发送者昵称` → `[铭牌图标]` → 机器人标，仅 `senderMemberMeta != null` 时显示胶囊/铭牌。
- **真机验证（serial `7d047e79`，QQ 群 `961114239` = PenOSCrack 交流群）**：
  - 使用临时系统属性钩子（`debug.mq.ui_mode` / `debug.mq.meta_route` 在 `ModernQQRoot` 内轮询路由，未做任何模拟点击）分别截图核验，钩子验证后已从源码完整移除（`git diff ModernQQRoot.kt` 为空，与 HEAD 一致）：
    - Material 聊天页 `/tmp/meta_mat_chat.png`（uiautomator 文本含 `LV67 猫娘教师`、`LV45 钻石`），专属头衔青绿胶囊 + 用户名 + 3 枚彩色铭牌（破心、奖杯、火苗）并排，灰色 `LV45 钻石` 胶囊正常。
    - Miuix 聊天页 `/tmp/meta_miuix_chat.png`（uiautomator 文本含 `LV44 钻石`、`LV67 猫娘教师`、`LV45 钻石`），排版与 Material 一致。
    - Material 群成员页 `/tmp/meta_mat_members.png`（uiautomator 文本含 `LV100 奠基人`、`LV88 💩务大臣` 等 7 枚胶囊），行内 `胶囊 + 名称 + 省略` 排列正常，下方 QQ 号/角色副标题保留。成员页个别成员无铭牌或无头衔按模型字段如实渲染。
  - 设置开关位置代码已确认在「界面风格 / 主题设置 / … / 原版半屏图片选择」卡片之后，位于设置列表首屏之下（`uiautomator` 首屏文本含 `聊天页顶栏头像`、`自定义表情包`、`链接转卡片` 等）；规则 10 禁止模拟点击滚动，真机首屏未滚动截图该项，开关逻辑与绑定已编译通过，待用户下滑设置列表手点验收开关 ON→OFF 即时隐藏。
- **构建与装机**：临时钩子移除后执行 `JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk ./gradlew :app:assembleRelease :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 1m 22s`（此前开发阶段 `./gradlew :app:compileReleaseKotlin --console=plain` 通过）。干净 release APK 已 `adb -s 7d047e79 install -r` 装机并 `am force-stop` QQ、`setprop debug.mq.meta_route off` 复位。未 bump 版本号、未 commit、未 push、未关闭远端 #5。

## 本地修复 GitHub issue #5：群成员列表显示等级 / 头衔 / 铭牌（2027-01-02，未 commit / 未 push / 未发版）

- **状态**：本地已实现并装机验证通过（Miuix 与 Material 双 UI 均已真机截图确认）；版本号未 bump（仍为当前 `app/build.gradle.kts` 版本），远端 #5 未关闭。临时测试钩子（`debug.mq.members_route` 属性轮询、`TempMemberQuery` 过滤、`TempUiModeOverride` 主题覆盖、`memberMeta` 诊断日志）已全部清理并从源码移除。
- **数据来源与解析**：在唯一成员构造点 `QqBridge.queryGroupMembersBlocking` 从 `getAllMemberListV2` 返回的 `MemberInfo` 直接读取 `getMemberRealLevel`、`getMemberSpecialTitle`、`getGroupHonor: ByteArray`，不走大批量同步 `getMemberExtInfo`（实测会阻塞超时）。`GroupHonorParser`（新文件）解析 `getGroupHonor` protobuf field 1（varint `0x08` / packed `0x0A`），映射 10 项静态铭牌表并按优先级排序取前 3；`cleanSpecialTitle` 清洗私用区/控制符且保留中文与 emoji。
- **模型与图标缓存**：`ChatMember` 增 `memberLevel`、`specialTitle`、`honorBadges: List<ChatMemberHonorBadge>`（均有默认值）。`honorBadgeIconPath` 后台单线程下载铭牌 `small.png` 到宿主 `cacheDir/modernqq_honor/badge_<id>.png`（下载前后校验文件大小与 Bitmap 尺寸防错误页，`.tmp` 原子 rename），完成后调 `LocalImageCache.notifyFileUpdated` 触发 `rememberLocalImage(..., retryWhileMissing = true)` 自动补图。
- **双 UI**：`ChatMembersMiuix`（`ChatMemberMetaRowMiuix`）与 `ChatMembersMaterial`（`ChatMemberMetaRowMaterial`）同步在成员行名称下方显示 `LVxx` 胶囊、灰色 `specialTitle` 头衔胶囊与最多 3 枚 `16.dp` 铭牌图标；三项均空不显示该行。（**注**：此「名称下方第二行」布局已按后续用户反馈替换为上方新记录的「用户名旁同一行」布局，旧 `ChatMemberMetaRow*` 已删除。）
- **真机验证（`7d047e79`，QQ 群 `961114239` 共 1598 人）**：过滤出带铭牌的 10 名成员（`共 10 人`）截图验证，两套 UI 均正常显示 `LV39`/`LV67`/`LV23`/`LV73` 胶囊、`猫娘教师` 头衔胶囊、群聊之火/炽焰火苗图标，以及同时携带两枚铭牌（青色龙王 + 火苗）的并排渲染。验证截图保存于 `/tmp/step_a_members.png`（Miuix）与 `/tmp/real_material_badges.png`（Material）。
- **构建与装机**：`./gradlew :app:compileDebugKotlin :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 37s`；清理临时钩子后单独重跑 `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL`。干净 release APK（`app/build/outputs/apk/release/app-release.apk`）已 `adb -s 7d047e79 install -r` 安装成功，并已 `am force-stop com.tencent.mobileqq`、复位 `debug.mq.members_route=off`。用户从桌面点开 QQ → 群聊 → 群信息 → 查看全部成员 即可验收 issue #5。

## 发版 v1.3.9（versionCode 91，tag `91-1.3.9`，2027-01-02）

- 用户指令：`v1.3.9`。本版包含 **issue #24 修复**（底栏「消息」未读与服务号聚合页/首页可见徽标口径统一、`ServiceFolder` 二级页 Material/Miuix 行补未读徽标，详见下方 issue #24 记录）。
- 版本号：`app/build.gradle.kts` 与 LSPosed `module.prop` 均为 `versionCode=91` / `versionName=1.3.9`。
- 构建命令：`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk python3 tools/package_zygisk.py` → 构建成功。
- 校验：`aapt2 dump badging` 为 `versionCode='91' versionName='1.3.9'`；APK 内 `module.prop` 为 `version=1.3.9 versionCode=91`；Zygisk zip 内 `module.prop` 为 `version=v1.3.9 versionCode=91`；Zygisk `payload/modernqq.apk` 与独立 APK 字节完全一致。
- 产物 sha256（位于 `build/release-staging/`）：
  - `ModernQQ-v1.3.9.apk`（6,069,368 B）：`20e306c005135f338bba6251af6afbc91cb3356a3c5dfafb70dcb86c81ffc0af`
  - `ModernQQ-v1.3.9-zygisk.zip`（11,576,246 B）：`ce4a7019f4ce85700a9bfdf430a16860607816732c4a463493c8b0bc8487bd35`
- 远端发布结果：已推送远端（沿用 `gh api` Git Data REST，远端 tree / commit SHA 与本地完全一致）：
  - release commit：`bb3e356cc4235f23153e7bb8efedb3b02126d9ea`（`release: v1.3.9 (versionCode 91)`），`main` 与轻量 tag `91-1.3.9` 均已指向该 commit。
  - Release：https://github.com/HaperWu/ModernQQ/releases/tag/91-1.3.9 （`v1.3.9 (versionCode 91)`，非 draft / 非 prerelease）。采用 **draft → 上传两个资产 → PATCH draft=false** 顺序，避免 v1.3.8 遇到过的资产未上传就触发同步的问题；两个资产 GitHub 侧 sha256 digest 与本地完全一致。
  - issue #24 已评论引用 v1.3.9 并关闭。
  - `sync-module-repo.yml` 自动触发（run id `53290225923`）执行 `conclusion=success`；模块仓库 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 已生成非 draft release `91-1.3.9`（`ModernQQ v1.3.9`，含 `ModernQQ-v1.3.9.apk`）。
- 测试机 `7d047e79` 已安装正式 `1.3.9 / 91` APK 并 `am force-stop com.tencent.mobileqq`，待用户桌面打开 QQ 验收 #24。

## 修复 GitHub issue #24：底栏红点计入服务号子会话但首页与服务号页无红点（2027-01-02 本地修复，已随 v1.3.9 / 91 发布并关闭远端 #24）



- 问题：`taoxike` 提的 issue #24（`[Bug] 底栏「消息」红点计入了被收进服务号的会话（机器人/QQ邮箱提醒等），但首页列表与服务号页都不显示未读红点`，环境 QQ 9.3.x + Miuix/Material）。排查报告里的 5 条代码分析在当前源码全部核实属实：
  - `ChatViewModel.composeHomeChats()` 过滤 `isNotification` / `isRobot` / `isServiceAccount && !isServiceFolder`；
  - `ServiceFolderScreen` 的 `FolderRow` 没有 `unreadCount` 字段，Material/Miuix 行都不画徽标；
  - `QqBridge.enrichServiceFolder()` 只把 `notifChats.maxOf`（QQ提醒）未读用 `maxOf` 合并进 `tim_60_0`，漏了普通服务号与机器人；
  - `MainActivity` 底栏 `chatUnreadCount` 直接对 `LiveChats.liveFlow` **全量原始会话**（含已写进 `tim_60_0` 的子会话）`sumOf`，造成底栏有红点、首页无红点行，且存在 QQ提醒 被 `tim_132_*` 与 `tim_60_0` 双算；
  - 附带影响：底栏未读索引只在首页可见 `uiState.chats` 找未读，未读全在服务号时点击红点不跳转。
- 修复方案与口径不变量：**底栏「消息」未读 = 首页可见列表（`homeVisibleChats`）上所有非免打扰未读徽标之和**；服务号目录内子会话未读汇总由 `tim_60_0` 行承载（首页画徽标，进入二级页每行也画各自徽标）。
  1. 新增纯函数文件 `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ServiceFolderGrouping.kt`（共享一处口径，供首页 ViewModel、底栏、`QqBridge`、服务号页四处复用）：
     - `homeVisibleChats(chats)`（与首页过滤完全一致）、`bottomBarUnreadCount(chats)`（对 `homeVisibleChats` 求非免打扰未读和）；
     - `serviceFolderAccountChats` / `serviceFolderRobotChats` / `serviceFolderNotifChats`（与服务号聚合页行集合完全一致的过滤 + 按 id 去重）；
     - `serviceFolderReminderUnread`（非免打扰 `maxOf`）、`serviceFolderChildUnreadTotal`（提醒 + 普通服务号非免打扰和 + 机器人非免打扰和）；
     - `isPublicAccountEntryChat`（与 `OthersChatsScreen.isPublicAccountChatItem` 同口径；公众号 `chatType=30` 归在「联系人 → 其他」，首页和服务号页都不显示，故也不计入底栏「消息」计数）。
  2. `ChatViewModel.composeHomeChats()` 改为直接调 `homeVisibleChats(chats)`（行为不变，只统一来源）。
  3. `QqBridge.enrichServiceFolder()`：`tim_60_0` 未读改为 `maxOf(chat.unreadCount, serviceFolderChildUnreadTotal(chats))`，摘要逻辑不变。
  4. `MainActivity.kt` 底栏 `chatUnreadCount` 在 `hasLiveDataSource` 分支改为 `bottomBarUnreadCount(liveChatsState.value.orEmpty())`（示例数据分支不变）。
  5. `ServiceFolderScreen.kt`（Material 与 Miuix 同步改）：`FolderRow` 增加 `unreadCount`、`isMuted`；QQ提醒 行传 `reminderUnread`，服务号与机器人行传 `chat.unreadCount` / `chat.isMuted`；`FolderRowMaterial` 与 `folderRowCardMiuix` 右侧改为与首页一致的「时间 + 未读徽标（含免打扰 secondaryContainer 配色与静音图标）」列，再跟右箭头。
  6. `OthersChatsScreen.isPublicAccountChatItem` 改为委托 `isPublicAccountEntryChat`（纯去重，判定行为完全不变）。
- 验证结果：
  - `JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 15s`。
  - `JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 26s`。
  - `aapt2 dump badging` 与包内 `META-INF/xposed/module.prop` 均为 `versionCode=90` / `1.3.8`（未 bump，二者一致）。
  - 未导入任何临时测试钩子；逻辑不变量用 Python 等价模型验证通过（场景：首页普通会话 0 未读，QQ提醒 4、邮箱服务号 2、机器人 3、公众号 5、免打扰机器人 9 → 底栏 = `tim_60_0` = 服务号页非免打扰行徽标之和 = 9，重复 enrich 幂等仍为 9，纯普通会话 3+4 底栏 = 7）。
  - 已 `adb -s 7d047e79 install -r` 安装 `Success` 并 `am force-stop com.tencent.mobileqq`（遵守不模拟点击规则，未启动 QQ）。
- 待用户点按验收：
  1. 让 QQ邮箱提醒 / 普通服务号 / 私聊机器人 / QQ提醒 任一来新消息（首页普通会话保持无未读）。
  2. 首页 `服务号`（`tim_60_0`）行出现未读数字徽标，底栏「消息」同时有红点/数字。
  3. 点进 `服务号` 聚合页（或底栏红点索引跳转到该行后点进），QQ提醒、对应服务号、机器人对应行分别显示各自未读徽标。
  4. Material 与 Miuix 两套 UI 均检查上述徽标显示。
- APK 路径：`/home/haper/Documents/deepseek-harness/ModernQQ/app/build/outputs/apk/release/app-release.apk`（正式发版 `1.3.9 / 91`）。

## 发版 v1.3.8（versionCode 90，tag `90-1.3.8`，2027-01-02 19:03）

- 用户指令：`v1.3.8`。本版为 **QQ 9.2.55 Zygisk LSPosed 冷启动 `MsfCore`/`MsfService` 秒崩热修**（已在问题机 PLZ110 `3B162D00BF700000` 未重启条件下连测 3 次桌面冷启动通过，零 FATAL；详见下方热修记录），修复内容即 `PushWarmupHook` 4s 初延迟 + `peekAppRuntime` 非阻塞门控、`QqBridge.peekHostRuntimeNonBlocking` 快路径与无 Activity 未就绪直接返回 null、`HostRuntimeProbe` 移除 `getRuntime` 并增加 `nonBlockingOnly`。
- 版本号：`app/build.gradle.kts` 与 LSPosed `module.prop` 为 `versionCode=90` / `1.3.8`；Zygisk `module.prop` 自动生成为 `version=v1.3.8` / `versionCode=90`。
- 构建命令：`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk python3 tools/package_zygisk.py` → 成功。
- 校验：`aapt2 dump badging` 确认 `versionCode='90' versionName='1.3.8'`；Zygisk zip 内 `payload/modernqq.apk` 与独立 `app-release.apk` 字节完全一致；两包内打包的 libxposed `ClassDef` 数均为 `32`，与 v1.3.7 正式包基线（32）一致（未打入额外重复依赖）。
- 本地构建产物 sha256（与远端 Release 资产对齐）：
  - `ModernQQ-v1.3.8.apk`（6,066,948 B）：`275f33981d027d371f426ba2d496e5ff1cae558f8c5f83a7167a8e09da276691`（staging 路径 `build/release-staging/ModernQQ-v1.3.8.apk`）
  - `ModernQQ-v1.3.8-zygisk.zip`（11,570,809 B）：`2031b58042608073aedd35f39bd2c124f44bc86c06f8cc4175d36d0a7c491453`（原始路径 `app/build/outputs/zygisk/ModernQQ-v1.3.8-zygisk.zip`）
### 远端发布与同步结果（v1.3.8）
- `main` 与轻量 tag `90-1.3.8` 已推送：release commit `a9ee75fcb6f1c243f5abab93d582be5bd7e6cd37`（`release: v1.3.8 (versionCode 90)`，沿用 `gh api` Git Data REST 推送，远端 tree/commit SHA 与本地完全一致）。
- Release：https://github.com/HaperWu/ModernQQ/releases/tag/90-1.3.8 （`v1.3.8 (versionCode 90)`，非 draft / 非 prerelease），两个资产已上传且 GitHub 侧 sha256 digest 与本地完全一致。
- 模块仓库同步：`sync-module-repo.yml` 首次触发（run `53288429910`）因 API 先建非 draft Release、后传 APK 资产，在资产上传前瞬间读取时报 `release 里没有 apk 资产` 退出；资产上传后调用 `rerun-failed-jobs` 重跑 → `completed success`。目标仓库 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 已确认生成非 draft release `90-1.3.8`（`ModernQQ v1.3.8`，含 `ModernQQ-v1.3.8.apk` 6,066,948 B）。
- 后续发版注意：为避免再次触发上述「先建 release 资产为空」的时序问题，以后可用 **draft release → 上传全部资产 → PATCH `draft=false` 正式发布**（或建 release 前直接 workflow_dispatch 同步）。

## 热修复：QQ 9.2.55 Zygisk LSPosed 冷启动 MsfCore/MsfService 闪退（2027-01-02 18:38 构建；18:55 已在 PLZ110 真机 3 次冷启动验收通过；已随 v1.3.8 / 90 发版）

### 真机验收结果（PLZ110 serial `3B162D00BF700000`，用户临时连接仅此一次）
- `adb -s 3B162D00BF700000 install -r .../app-release.apk` → `Success`（包内版本 1.3.7(89)，覆盖原 v1.3.7）。
- 全程**未重启手机**、未模拟点击输入，仅 `am force-stop` 后由用户在桌面图标点开 QQ：
  - 第 1 次：PID `32083`（18:51:54 启动），`backend=libxposed`、`overlay attached` (`v=1.3.7(89)`)、`push: kernel msg listener registered on MsgService`、`loadRecentChats: 57 conversations`，15s+ 存活，FATAL=0。
  - 第 2 次：PID `1948`（18:53:46 启动），ModernQQ overlay、`loadRecentChats: 57 conversations` 正常，FATAL=0。
  - 第 3 次：PID `6147`（18:54:50 启动），`loadRecentChats: 57 conversations` 正常，15s+ 存活，FATAL=0。
- 证据日志已存主机 `/tmp/plz110_coldstart_evidence.log`；后台 logcat 流进程已 kill 清理。

### 关联发现：用户反馈「悬浮底栏风格被改成 Original，原本是 iOS-like」的原因（已取证确认）
- 读取 PLZ110 `/data/user/0/com.tencent.mobileqq/cache/modernqq_recovery_report.txt` 证实是 `UiAppearanceRecovery`（`UiAppearanceRecovery.kt`）自动回滚触发，而非本次 `getRuntime` 热修改动：
  ```
  [2027-01-02 18:51:48] reason=consecutive risky appearance crashes (2)
    before: floating_navigation_bar_style=2, pager_interception_mode=0
    after:  floating_navigation_bar_style=0, pager_interception_mode=0, enable_floating_bottom_bar_blur=false
  [2027-01-02 18:53:49] reason=consecutive risky appearance crashes (2) (同上)
  ```
- 机制：1.3.6 的 `MsfCore` 启动崩溃发生在启动后 ~1 秒内（远在 60s `STAY_ALIVE_CONFIRM_MS` 存活确认之前），导致 `modernqq_ui_guard` 里 `risky_active=true`、`fail_count` 连续累加；自救逻辑无法区分「iOS-like 液体玻璃渲染崩」与「后台预热反射 `getRuntime` 崩」，在启动 2 次未撑满存活窗口后把 `floating_navigation_bar_style` 从 `2`（iOS-like）回滚为 `0`（Original）并关掉底栏模糊。
- **已恢复（2027-01-02 18:58，经用户确认选项）**：`am force-stop` QQ 后备份 `modernqq_host.xml`（`su` 下 `/data/local/tmp/modernqq_host.xml.bak_before_ios_restore`），将 `floating_navigation_bar_style` 改回 `2`，清空 `modernqq_ui_guard.xml` 为 `<map />`，保留 `u0_a427` 权限与 SELinux context。QQ 当前处于 force-stop 状态，用户从桌面点开即可回到 iOS-like 底栏。

---

## 热修构建与静态自检详情（2027-01-02 18:38）

### 背景与根因（用户崩溃证据 + git 对比 `44-1.2.5` 与 `88-1.3.6`）
- 环境：手机 `PLZ110`（Android 17 / ColorOS），QQ `9.2.55`（versionCode 12840）+ ModernQQ `1.3.6`（versionCode 88），通过 Zygisk LSPosed（`zygisk_lsposed`）注入；用户反馈从 v1.2.5 升级到 v1.3.6 后开始一打开即闪退，1.2.5 正常。
- 致命异常链：`FATAL EXCEPTION: NtStartup_pool_2` → `java.lang.NoClassDefFoundError: com.tencent.mobileqq.msf.service.MsfService` ← `ExceptionInInitializerError`（`MsfService.<clinit>`）← `NullPointerException: Attempt to invoke virtual method 'java.io.File com.tencent.mobileqq.app.qfix.ApplicationDelegate.getFilesDir()' on a null object reference`（`MsfCore.<clinit>`）。
- 根因：v1.3.x `8619b0a` 新增 `HostRuntimeProbe`，`KNOWN_GETTERS` 含 `"getRuntime"` 且 `find()` 步骤 2 还会扫描所有名字含 `runtime` 的非静态零参 `get*`/`peek*` 方法；`PushWarmupHook` 在 `Application.onCreate` 返回后零延迟起后台线程循环调 `warmUpPushListener()` → `ensureServices()` → `initKernel()` → `currentHostRuntime()` → `resolveHostRuntime(null)` → `HostRuntimeProbe.probe/find`，提前在后台线程调了 `BaseApplicationImpl.getRuntime()` → `MobileQQ.waitAppRuntime` → `doInit` → `MainService.<init>` → `MsfService.<clinit>` → `MsfCore.<clinit>`（此时 `ApplicationDelegate` 为 null 抛 NPE）。`<clinit>` 失败使 JVM 将整个进程内 `MsfCore`/`MsfService` 永久标记为初始化失败，模块线程 `runCatching` 接住第一次 NPE 后，QQ 自身 `NtStartup_pool_2` 线程加载 `MsfService` 即收到 `NoClassDefFoundError` 崩掉进程。

### 最小改动（3 个代码文件，未 commit / 未 bump 版本号）
1. `app/src/main/java/io/github/haperwu/modernqq/xposed/HostRuntimeProbe.kt`：
   - `KNOWN_GETTERS` 移除 `"getRuntime"`。
   - `probe` 与 `find` 新增 `nonBlockingOnly: Boolean = false` 参数（默认 `false` 保持现有签名兼容）：`nonBlockingOnly = true` 时只允许调 `peekAppRuntime()` 和纯字段读取，跳过所有其它 getter 扫描与 `mobileQQCandidates` 里的静态方法调用（`if (nonBlockingOnly) continue`）。
   - `nonBlockingOnly = false` 路径同样彻底拦截 `getRuntime`（步骤 2 方法扫描加 `name == "getRuntime"` 过滤），且 `owner is Application` 时步骤 1/2 只允许 `peekAppRuntime()`（避免 Application 上 `getAppRuntime()` 内部转调 `getRuntime`）。
2. `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：
   - 新增 `internal fun peekHostRuntimeNonBlocking()`（`QqBridge.kt:1050`）：完全恢复 v1.2.5 快路径（按 `HostState.hostClassLoader` / `runtimeClassLoaderCache` 用 `Class.forName("mqq.app.MobileQQ", false, cl)` 读静态字段 `sMobileQQ`，兜底 `getMobileQQ()`，再反射调 `peekAppRuntime()`；不调用 `hostClassLoader()` 以免递归，不触发 `doInit`）。
   - 新增 `internal fun isHostRuntimeReadyForWarmup()`（`:1077`）即 `peekHostRuntimeNonBlocking() != null`。
   - `resolveHostRuntime(activity)`（`:1086`）第一步走 `peekHostRuntimeNonBlocking()`，非 null 直接返回；为 null 时若 `primary`（`activity ?: hostActivity() ?: lastResumedActivity.get()`）为 null，则本轮直接返回 `null` 等下次重试，绝不落入 `HostRuntimeProbe.probe`；仅当存在前台 Activity 时才走 `HostRuntimeProbe.probe(..., nonBlockingOnly = false)` 兜底（已排除 `getRuntime` 与 Application 非 peek getter）。`currentHostRuntime()`（`:1118`）统一走 `resolveHostRuntime()`。
   - `warmUpPushListener()`（`:31053`）最前面加 `if (!isHostRuntimeReadyForWarmup()) return false`，`peekAppRuntime()` 为 null 时本轮直接返回 false，不再进入 `install()`/`ensureServices()`/`initKernel()`。
3. `app/src/main/java/io/github/haperwu/modernqq/xposed/PushWarmupHook.kt`：
   - 后台 `m3tim-push-warmup` 线程首次循环前先 `Thread.sleep(INITIAL_DELAY_MS)`（4 秒，`22` 行常量，`50` 行执行）。
   - 之后每轮先 `runCatching { QqBridge.isHostRuntimeReadyForWarmup() }.getOrDefault(false)`（`:54`），未就绪时打节流日志（10s 一次）并 `sleep(1000)` 后 `continue`，**不调 `warmUpPushListener()`**；保留原 `WARMUP_TIMEOUT_MS = 60_000L`、1s 轮询间隔与 `runCatching` 兜底。
   - Hook 注册链路（`Application.onCreate` hook、`HookHost` 抽象）未动，LSPosed 与 Zygisk LSPosed 两套注入方式行为一致；预热代码只在宿主进程内执行，独立 App 形态不触发 `PushWarmupHook`。

### 构建与静态自检结果（2027-01-02 18:38）
- 命令：`export JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk && ./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 35s`；`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 28s`。
- 产物 APK 绝对路径：`/home/haper/Documents/deepseek-harness/ModernQQ/app/build/outputs/apk/release/app-release.apk`（2027-01-02 18:38:07 生成，6,066,944 字节，sha256 = `855f412a8e295b5b8b4db13918f3ce77df415bfd793ec3cd81fa770a75194f2b`）。
- `aapt2 dump badging`：`versionCode='89' versionName='1.3.7'`；包内 `META-INF/xposed/module.prop` 为 `version=1.3.7` / `versionCode=89`，与 `app/build.gradle.kts` 一致（**未 bump**）。
- **未触碰用户出问题的手机 `PLZ110`**，也未向本地测试机 `7d047e79` 刷此未验收热修包（`7d047e79` 仍装已发版的 v1.3.7 正式包）。

### 待用户在问题机 PLZ110 手测步骤（验收入口）
1. 在 PLZ110 上安装上面的新 APK（`adb install -r` 或本地安装器覆盖安装）。
2. 在 LSPosed 管理器中确认 ModernQQ 对 QQ（`com.tencent.mobileqq`）的作用域已勾选。
3. 若走的是 Zygisk LSPosed（`zygisk_lsposed`）注入，执行 `adb shell am force-stop com.tencent.mobileqq` 并建议直接**重启手机**，确保旧进程完全退出、新模块代码被 Zygisk 重新加载。
4. 用户**从桌面图标点开 QQ**，连续冷启动测试 **3 次**，确认不再出现 `MsfService` / `MsfCore` / `ApplicationDelegate.getFilesDir()` 崩溃。
5. 反馈日志：`adb logcat -d -s ModernQQ:V` 以及 `adb logcat -d -b crash`（正常应看到 `push: host runtime not ready ... waiting`（若启动早期 runtime 未就绪）随后 `QqBridge kernel ready` / `push: warm up ok` 之类日志，且 crash buffer 无 `MsfService`/`NoClassDefFoundError`）。

---

## 发版 v1.3.7（versionCode 89，tag `89-1.3.7`，2027-01-02 18:14）

- 用户指令：`v1.3.7`（m11707）。本版主内容为 **issue #22 修复**（`HyperTopAppBar` Glass 带 `progressiveBlur = true` + `ChatMiuix` 底栏未读索引 `programmaticJumping` 持锁与 150ms 过渡保持，详见下方「修复 #22」记录与 `DECISIONS.md` 决策 17），并发布 #23 合入后的 Glass 顶栏渐进模糊带改进。
- 版本号：`app/build.gradle.kts` 为 `versionCode = 89` / `versionName = "1.3.7"`；LSPosed `module.prop` 为 `version=1.3.7` / `versionCode=89`；Zygisk zip 内 `module.prop` 由脚本自动生成为 `version=v1.3.7` / `versionCode=89`。
- 构建命令：`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk python3 tools/package_zygisk.py`（含 `:app:assembleRelease` 与 native zygisk 打包）→ 成功产出 APK 与 zip。
- 校验：`aapt2 dump badging` 确认 `versionCode='89' versionName='1.3.7'`；Zygisk zip 内 `payload/modernqq.apk` sha256 与独立 `app-release.apk` 完全一致（`8f3461d4...16ee`）；payload `classes.dex` 中打包进 APK 的 libxposed `ClassDef`（类定义数，非引用 type_ids）= `0`（与 v1.3.6 完全一致；type_ids 引用同为 7 条 `XposedModule`/`XposedInterface$*`）。
- 产物 sha256（位于 `build/release-staging/`）：
  - `ModernQQ-v1.3.7.apk`（6,066,160 B）：`8f3461d493729ae5645ea8bda153c73ae8bdb8ba6a1435c6c1510334425016ee`
  - `ModernQQ-v1.3.7-zygisk.zip`（11,568,380 B）：`1eb2ec3df59f6aec78db29ccc4bd6cbc38c876fcc997a6439988af74c07f8d79`
- 远端发布与同步（2027-01-02 18:15 完成）：
  - 因 `/etc/hosts` 中 `github.com -> 57.155.223.240` 直连 git 仍不可达，沿用 v1.3.5/v1.3.6 的 `gh api` Git Data REST API 推送：release commit `6d0b073adf9af3730a0f232fef5cd67cd01964f6`（远端 tree/commit SHA 与本地完全一致），快进 `main`，建轻量 tag `89-1.3.7`。
  - Release：https://github.com/HaperWu/ModernQQ/releases/tag/89-1.3.7 （`v1.3.7 (versionCode 89)`，非 draft / 非 prerelease），已上传 `ModernQQ-v1.3.7.apk` 与 `ModernQQ-v1.3.7-zygisk.zip` 两个资产，GitHub 侧 `digest` sha256 与本地完全一致。
  - GitHub issue #22 已评论引用 v1.3.7 并关闭。
  - `sync-module-repo.yml` 自动触发（run id `53283228712`）执行 `conclusion=success`；模块仓库 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 已生成非 draft release `89-1.3.7`（`ModernQQ v1.3.7`，含 `ModernQQ-v1.3.7.apk`）。
- 真机 `7d047e79` 已安装本次正式 `1.3.7 / 89` APK 并 `am force-stop com.tencent.mobileqq`，待用户从桌面打开 QQ 验收 #22。

## 修复 #22：底栏未读红点 `animateScrollToItem` 滚动中顶栏模糊消失（2027-01-02 18:06，已构建装机并随 v1.3.7 发布，待用户桌面打开验收）

- 现状：基于当前 `main`（`9faa1cb`，v1.3.6 / 88）在本地修复，**未 commit、未 push、未 bump 版本号**，GitHub issue #22 尚未在远端关闭。
- 改动文件（仅 2 个生产代码文件）：
  1. `app/src/main/java/io/github/haperwu/modernqq/ui/component/miuix/hyper/HyperTopAppBar.kt`：`GlassTopAppBar` 传 `progressiveBlur = true`（miuix 默认 `false` 只画 90% 白 `bandBrush` 渐变、无模糊且文字会透出；开启后走 `progressiveTextureBlur` 画真正的渐进模糊带，不影响已开启「高斯模糊」选项的分支，该分支在此之前提前 `return`）。
  2. `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatMiuix.kt`：底栏未读索引 `LaunchedEffect(jumpRequests)` 调用 `lazyListState.animateScrollToItem(targetIndex)` 前将 `programmaticJumping = true`，结束后 `delay(150)` 覆盖顶栏 100ms 遮罩过渡，`finally { programmaticJumping = false }`（协程取消安全复位）；`topBar` 的 `listScrolled` 改为 `derivedStateOf { programmaticJumping || lazyListState.canScrollBackward || lazyListState.isScrollInProgress }`。
- 根因（真机 16ms 状态采样 + 60fps 逐帧取证）：
  1. `animateScrollToItem` 启动有 ~35ms 延迟，`canScrollBackward`/`isScrollInProgress` 不是请求一发出就为真；仅靠 `canScrollBackward || isScrollInProgress`（PR #23 的 `e215f9e`）在动画初期与停稳瞬间存在 `contentScrolled=false` 窗口，miuix `maskProgress` 100ms 淡入跟不上 230ms 左右的短跳动画。
  2. `progressiveBlur=false` 下顶栏带本身没有模糊，只是 90% 白渐变，卡片文字会透出；真机基线（HEAD）触发真实 `ChatListJumpRequests.requestJump()` 时顶栏标题/加号按钮被列表卡片遮住、模糊带不可见。
- 真机验证（设备 `7d047e79`，LSPosed 模式，不模拟点击输入，仅通过临时 property 触发 `ChatListJumpRequests.requestJump()` 同方法路径，验证后临时测试钩子已全部删除）：
  - 基线 HEAD：见对比图左半与 `/tmp/base60_1to1.png`（`PenOSCrack 交流群` 卡片直接压在顶栏位置，「消息」标题与 `+` 消失）。
  - 修复版：见对比图右半与 `/tmp/fix60_1to1.png`（「消息」、`+`、搜索栏与顶栏模糊带持续正常显示），整段 3 次循环对比图 `/tmp/cmp_side_by_side.png`。
  - 干净最小修复最终构建与冒烟：`./gradlew :app:compileDebugKotlin :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 23s`；`adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` → `Success`；启动后 logcat 无 `FATAL EXCEPTION`，ModernQQ hook 与 `overlay attached` 正常，最后已 `am force-stop com.tencent.mobileqq` 留给用户从桌面打开验收。
- 影响面与回滚：仅 Miuix Glass 顶栏风格下默认 Glass 带改为渐进模糊（Material 顶栏与 Gaussian 高斯模糊开关分支不变）；如需回滚，仅还原上述 2 个文件的对应行即可。


- 用户指令：`v1.3.6`。本版主内容即 PR #23 的**高斯模糊选项与参数调节**（外观/颜色 → 模糊卡片：高斯模糊开关默认关、模糊半径 5–60 默认 25、背景遮罩不透明度 20%–100% 默认 87%，作用于顶栏 Glass 与底栏含悬浮底栏）；同时包含 PR 内对消息页 `HyperTopAppBar` 补传 `isContentScrolled` 的尝试（仅停稳后恢复，#22 滚动动画中模糊消失仍未解决，issue #22 保持开放）。
- 版本号：`app/build.gradle.kts` 与 LSPosed `module.prop` 均为 `1.3.6` / `88`；Zygisk `module.prop` 为 `version=v1.3.6` / `versionCode=88`。
- 构建命令：`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk python3 tools/package_zygisk.py`（内含 `:app:assembleRelease`）→ `BUILD SUCCESSFUL in 1m 27s`，native 打包成功。
- 校验：`aapt2 dump badging` 确认 `versionCode='88' versionName='1.3.6'`；payload `modernqq.apk` sha256 与独立 APK 一致；payload `classes.dex` 的 `Lio/github/libxposed/api/` Class descriptor 数 = `0`。
- 产物 sha256：
  - `ModernQQ-v1.3.6.apk`：`61a83cedf19e3188b62611172c976cb37e8d331bcffebd590ff601b564fac0ce`
  - `ModernQQ-v1.3.6-zygisk.zip`：`c38c7267b1c659289857d49c0df416ca1994bb525fe4497eab5cf2dec587de82`
- 推送方式：与 v1.3.5 相同，`github.com` 受 `/etc/hosts` 旧 IP `57.155.223.240` 影响直连 git 超时，走 `gh api` Git Data REST API 推送 commit/快进 `main`/建 tag `88-1.3.6`，再 `POST /releases` + `uploads.github.com` 上传两个资产（远端 SHA 与本地 commit SHA 一致）。

## 合并 PR #23（高斯模糊选项与模糊参数调节，2027-01-02 14:35，已构建验证）

- PR #23（taoxike，`fix/topbar-blur-scroll-attempt`，head `141a98b`，base 原为 `bcc81e4`）：新增「外观/颜色 → 模糊卡片」下的**高斯模糊**开关（默认关闭）及**模糊半径**（5–60，默认 25）、**背景遮罩不透明度**（20%–100%，默认 87%）滑块；经 `LocalGaussianBlurConfig` 下发到 `HyperTopAppBar` / `BlurredBar` / `BottomBarMiuix`（顶栏 Glass 风格与底栏含悬浮底栏在开启后改用统一 `textureBlur` 替代 miuix 玻璃模糊，关闭时行为不变）。
- PR 还包含提交 `e215f9e`：给 `ChatMiuix.kt` 的 `HyperTopAppBar` 补传 `isContentScrolled = derivedStateOf { canScrollBackward || isScrollInProgress }`，仅为 issue #22 的部分尝试（作者注明「滚动动画进行中模糊仍会消失」），**#22 未关闭、未修复**。
- 冲突解决：仅 `app/build.gradle.kts` 与 `module.prop` 的版本行冲突（PR 提到 1.3.6/88，main 已为 1.3.5/87），合并时按惯例保留 `main` 的 **1.3.5 / 87**（未 bump 版本）；其余 16 个代码/资源文件自动合并无冲突（模糊卡片 UI 在 Miuix ColorPalette，Material wrapper 同步传参）。
- 合并前验证：`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 ANDROID_HOME=/home/haper/android-sdk ./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 12s`（仅有既有的其它设置页 deprecation warning）。
- 网络说明：因 `/etc/hosts` 的 `github.com -> 57.155.223.240` 不通，本次通过 `gh api` 把 PR 两个 commit 及差量 blob/tree 按原始 SHA 精确物化到本地 ODB 后做标准 `git merge --no-ff`，再通过 Git Data REST API 推送双父 merge commit 并快进 `main`，GitHub 正常识别 PR #23 为 Merged。

## 发版 v1.3.5（versionCode 87，tag `87-1.3.5`，2027-01-02 14:06）

- 用户指令：`v1.3.5`（m09988）。包含刚合入 `main` 的 **PR #21** 全部内容（头像点击预览与方形原图长按保存、长按菜单按消息类型过滤仅复制、文件下载完成态回填路径不重播动画、好友资料页「QQ 空间」入口 `openUserQzone`），Material/Miuix 同步。
- 版本号：`app/build.gradle.kts` `versionCode = 87` / `versionName = "1.3.5"`；LSPosed `module.prop` 为 `1.3.5` / `87`；Zygisk `module.prop` 为 `version=v1.3.5` / `versionCode=87`。
- 构建命令：`python3 tools/package_zygisk.py`（含 `:app:assembleRelease`）及单独 `./gradlew :app:assembleRelease --console=plain` → 均 `BUILD SUCCESSFUL`。
- 校验：`aapt2 dump badging` 确认 `versionCode='87' versionName='1.3.5'`；payload `modernqq.apk` sha256 与独立 APK 一致；payload `classes.dex` 的 `Lio/github/libxposed/api/` Class descriptor 数 = `0`。
- 产物 sha256：
  - `ModernQQ-v1.3.5.apk`：`96664b9e00675290443d18167dc46bceb679ab82e44450ad526ac5007ee2a80b`
  - `ModernQQ-v1.3.5-zygisk.zip`：`f3fb0019326831c19cc615379ceea685dd7ca40360e156a272061dcd30c62c3b`
- 网络排障备注：本轮 `git push`/`git fetch` 全部超时，原因是 `/etc/hosts` 把 `github.com` 写死为不可达旧 IP `57.155.223.240`（`api.github.com` `20.205.243.168` 与 `uploads.github.com` `20.205.243.161` 均正常可达）。改用 **GitHub Git Data REST API（`gh api`）** 推送 blob/tree/commit、快进 `main` ref、创建 tag `87-1.3.5` 与 Release 并上传资产；commit 对象字段与本地完全一致，本地 commit SHA 与远端 SHA 相同。后续若要 `git push`，需先更新 `/etc/hosts` 的 `github.com` 或改用 SSH。

## 合并 PR #21（2027-01-02 13:43，已并入 main，未发新版）

- 用户指令：`合并PR21`（m09970）。PR #21（taoxike，`fix/avatar-preview-qzone`，head `746c3e3`）基于 `280d529`（v1.3.3 之后），本地先与 `main`（`31b1133`，v1.3.4 已发版提交之后）试合并，**无冲突**，`app/build.gradle.kts` 与 `module.prop` 双方同为 `1.3.4` / `86` 自动合并一致。
- 合入内容（20 个文件，Material 与 Miuix 同步改）：
  1. 头像点击预览大图（优先 qlogo 方形原图，本地缓存 `modernqq_avatar_square/`，失败回退）、长按保存方形原图（png/gif/webp/jpg 魔数识别存 `Pictures/ModernQQ`，失败回退本地文件）；
  2. `LocalMessageMenuAllowedActions` 长按菜单按消息类型过滤：`SYSTEM` / 只读聊天记录页 / 本地乐观消息仅允许「复制」，过滤占位文本，无动作不触发长按震动；
  3. 文件点击与下载完成态：已下载直接外部打开不重播动画，未下载完成后回填 `mediaPath` 切「打开」图标并 `markFileDownloaded` 同步 `baseMessages`/`olderMessages`/`localMessages`；
  4. 好友资料页新增「QQ 空间 · 查看空间」入口：`HostPageSource.openUserQzone(uin)`（接口默认 `false`）→ `QqBridge.openUserQzone` 走 `launchQZoneScheme` 原生路由，失败回退 `mqqapi://qzoneschema/` 与 `user.qzone.qq.com` H5；非好友/资料未就绪隐藏。
- 构建验证：合并结果执行 `./gradlew :app:assembleRelease --console=plain`（`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2`）→ `BUILD SUCCESSFUL in 1m 29s`。
- 版本与发布说明：按项目规则未 bump 版本号，`main` 仍为 `1.3.4` / `86`；已发布 tag `86-1.3.4` 指向发版提交 `5fe1da3`（不含 PR #21），因此 PR #21 的功能目前在 `main` 上待下次发版携带。

## 发版 v1.3.4（versionCode 86，tag `86-1.3.4`，2027-01-02 13:38）

- 用户指令：`V1.3.4`（m09929）。包含 v1.3.3 之后的全部未提交改动：
  1. 半屏相册横条缩略图上滑直接发送图片（超过 70.dp 松开发送，未达阈值回弹）；
  2. 半屏相册选中 2 张及以上（含视频）时「编辑」置灰不可点；
  3. 图片查看器原生编辑器右下角改为「完成」，点击弹出「发送给好友 / 保存到手机 / 收藏」3 选项（`QqBridge.startNativeImageEdit` 对齐 `BrowserDependImpl`）。
- 版本号：`app/build.gradle.kts` `versionCode = 86` / `versionName = "1.3.4"`；LSPosed `module.prop` 同步 `version=1.3.4` / `versionCode=86`；Zygisk `module.prop` 为 `version=v1.3.4` / `versionCode=86`。
- 构建命令：`python3 tools/package_zygisk.py`（内含 `:app:assembleRelease`）与单独 `./gradlew :app:assembleRelease --console=plain` → 均 `BUILD SUCCESSFUL`。
- 校验：payload `classes.dex` 中 `Lio/github/libxposed/api/` 的 `Class descriptor` 数量 = `0`。
- 产物 sha256：
  - APK（`ModernQQ-v1.3.4.apk`，6,050,608 B）：`52ac4f366a511aef3788ba30005880e81026ec709f90813db82a155a627b1275`
  - Zygisk（`ModernQQ-v1.3.4-zygisk.zip`，11,544,408 B）：`a7222e8fdfbc4ff452d813c950aa0e3b4d9663a8f9da576ecf6f905ebe596cad`
- 流程：commit `release: v1.3.4 (versionCode 86)` → push `main` → 推 tag `86-1.3.4` → `gh release create`（标题 `v1.3.4 (versionCode 86)`，资产为上述 APK 与 Zygisk zip）→ 由 `sync-module-repo.yml` 自动同步至 `Xposed-Modules-Repo/io.github.haperwu.modernqq`。

## 图片查看器原生编辑器「完成」+ 三选项弹窗（2027-01-02 13:22，已真机端到端验证）

- 改动文件：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`（`startNativeImageEdit`，`:10925-10985`，工作区未提交，版本仍 `1.3.3`/`85`）。
- 根因与修法：原先把 `IMAGE_EDIT_REQUEST_CODE`（`0x4D34`）当 `businessId` 传给 `IAELaunchEditPic.startEditPic`，导致底栏按钮变成直接「发送」；现按原版图片查看器 `BrowserDependImpl.startEditPicActivity` 传 `businessId=2`（第 8 个参数）、`entranceType=126`、`picEntranceType=7`（优先选 10 参重载），并补 extras：`uintype`（0/1）、`open_chatfragment=true`、`PhotoConst.SEND_BUSINESS_TYPE=1041`、`key_enable_edit_title_bar=true`。Activity 仍用 `startActivityForResult(intent, IMAGE_EDIT_REQUEST_CODE)` 拉起，结果回调/预览回填逻辑不变。
- 构建验证：`./gradlew :app:compileDebugKotlin --console=plain`（`JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2`）→ `BUILD SUCCESSFUL in 41s`（此前 `assembleRelease` 已装机 `7d047e79`）。
- 真机端到端（`7d047e79`，QQ 冷启后 Haper 会话 → 点图片进 `ChatImageScreen` → 顶栏铅笔「编辑」）：
  - `topResumedActivity` 切到 `com.tencent.aelight.camera.aioeditor.takevideo.EditPicActivity`；日志 `ModernQQ: imageEdit: launched chat=tim_1_u_... requestCode=19764 via=SplashActivity`。
  - 编辑器右下角为蓝底 `完成`（`android.widget.Button`，`text=完成 desc=完成`，bounds `[1166,2931][1382,3046]`），无顶栏「发送」，截图 `/tmp/ed2.png`。
  - 点击 `完成` 弹出底部菜单：`发送给好友` / `保存到手机` / `收藏` / `取消`，与用户参考图 `23982` 完全一致，截图 `/tmp/opt_menu.png`；随后点 `取消` 并返回键退出编辑器，无残留 Activity。
- 排查备注：该会话里有一张图片消息本身就是「带 `<`、红 `4` 涂鸦和 `文字/裁剪/…/发送` 工具栏的编辑器截图」，此前 `screencap` 看到的「发送」其实是气泡/查看器里图片自身的像素；判断前台页面应以 `dumpsys activity activities | grep topResumedActivity` + `uiautomator` 为准。

## 上滑图片直接发送（半屏横条缩略图，2027-01-02 11:51，已真机自测）

- 改动文件：仅 `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatHalfAlbumPanel.kt` 中的 `HalfAlbumStripCell`（Material/Miuix 共用）。
- 手势：按住缩略图上拖，方向判定为向上且超过 touchSlop 后进入拖拽跟手（上移+轻微缩小+提层级，消费事件防止误触点开预览）；超过 `70.dp` 阈值遮罩变为蓝底「↑ 松开发送」，松手直接 `dispatchSend(listOf(photo), false)` 发送这一张（带原图开关），未达阈值松手 `spring` 回弹不发送。横向滑动不消费，横条左右滚动与右上角勾选圆圈不受影响。
- 构建与装机（版本仍 1.3.3/85，未 commit/push）：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 13s；`adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` → Success。
- 真机自测（Haper 会话）：向上滑第 2 格缩略图（`input swipe 655 2450 655 1850 450`）后面板收起并发出 1 张对应图片气泡（`/tmp/su_after_swipe.png`）；上滑仅 100px（未达阈值）后回弹，面板仍在且未发消息（`/tmp/su_small_swipe_rebound.png`）。

## 小修：选中 2 张图时「编辑」不可点（2027-01-02 11:35，已装机验证，未发版）

- `ChatHalfAlbumPanel.kt`：底部 Strip 工具栏 `canEdit` 改为 `selectedItems.size == 1 && !selectedItems.first().isVideo`（0 张保持原有不可点，1 张可编辑该图，2 张及以上不可点且文字 alpha 0.35f 置灰）；大图预览 `PreviewScreen` 的「编辑」增加 `selectedItems.size <= 1` 判断，选中多张时同样置灰且禁用点击。
- 构建：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 10s；`adb -s 7d047e79 install -r` 装机 Success。
- 自测：半屏面板勾选 2 张图（底栏显示 `发送(2)`），`编辑` 变灰且 uiautomator `enabled=false`，手动点击 `编辑` 未跳转编辑器（topResumedActivity 仍为 `SplashActivity`）。截图 `/tmp/edit_two_selected.png`。

## 发版：v1.3.3 (versionCode 85)（2027-01-02）

- 包含：半屏内置相册面板（h1.jpg 同款样式，含缩略图自适应宽高比、预览页点图勾选/未选中进预览不自动勾选/原图/闪照/编辑/切换相册/目录多选）、设置「原版半屏图片选择」开关、真·闪照发送（`PicElement.isFlashPic = true`）。
- 版本号已同步 `app/build.gradle.kts` 与 `module.prop`（85 / 1.3.3），tag `85-1.3.3`。


## 当前最新：半屏相册预览不自动勾选 + 闪照真发送（2027-01-02 10:47，已真机自测通过）

- 用户要求（m08785）：1) 未选中的图进预览不要自动纳入选中；2) 修复发送闪照功能。
- 改动（未 commit/push，版本保持 `1.3.2`/`84`）：
  - `ui/screen/chat/ChatHalfAlbumPanel.kt`：`openPreview` 去掉自动 `togglePhoto`；预览页顶栏圆钮反映真实勾选状态；预览页点「发送」时若已有勾选则发已选集合，否则发当前预览的这一张（`selectedItems.ifEmpty { listOfNotNull(currentItem) }`）；底栏「闪照」单选接通真发送（含视频勾选的闪照发送拦截 Toast）；`onSendPhotos` 签名扩为 `(List<HalfAlbumPhoto>, Boolean, Boolean)`（第 3 参 `flashPic`）。
  - `ChatDetailScreen.kt` / `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：`onSendHalfAlbumPhotos` 同步三参回调，闪照模式下直接调用 `messageSource.sendImagesWithText(chatId, "", staged, original, isFlashPic = true)`，不混入输入框草稿文字。并补齐了 `onEditHalfAlbumPhoto`（调 `QqBridge.startNativeImageEdit` 编辑缓存图）与 `CompositionLocalProvider` 包裹 `when` 的正确括号结构。
  - `AppDataSources.kt` 与 `xposed/QqBridge.kt`：`sendImagesWithText` 增加 `isFlashPic: Boolean = false`；`QqBridge` 建完普通 PicElement 后调用 `PicElement.setIsFlashPic(java.lang.Boolean.TRUE)`（反射包装类参数；失败退字段 `isFlashPic` 写 `Boolean.TRUE`）。
- 构建与真机自测（`7d047e79` LSPosed）：
  - `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 24s`；`adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` → `Success`。
  - 自测 Haper 会话：
    - 选中第 1 张后点第 2 张缩略图中间进预览，预览大图右上角圆钮保持空心、底栏仍 `发送(1)`（截图 `/tmp/verify1_preview_unselected.png`）。
    - 0 勾选状态下进入预览，点「闪照」开关变为实心蓝点（截图 `/tmp/verify2_flash_toggled.png`），点「发送」后发出 1 张闪照：logcat `flashPic send mark: isFlashPic=true`、`sendImagesWithText: ... images=1 elements=1 reply=0 flash=true ok=true`、`sendFlashPic: ... count=1 ... ok=true`，新消息 `subMsgType=8194`（含 8192 闪照位），聊天页气泡右下角显示「闪照」角标（截图 `/tmp/verify3_flash_sent_chat.png`）。

## 当前最新：半屏相册按 P1–P4 对齐勾选 / 大图预览 / 全屏相册目录（2027-01-02 10:24，已自测通过）

- **参考图**：`/sdcard/P1.jpg`（选 1 张）、`P2.jpg`（选 2 张）、`P3.jpg`（点缩略图中间进大图预览）、`P4.jpg`（点相册进全屏网格）。
- **实现要点**（详见 `DECISIONS.md` 决策 15）：
  - 交互分离：点缩略图右上角圆圈 → 勾选/取消（蓝底白字序号 `1`/`2`…、20% 黑蒙层、不加蓝框）；点缩略图中间 → 进入 P3 全屏大图预览（自动把该图纳入已选）。
  - `ChatHalfAlbumPanel.kt` 用 `HalfSubScreen` 三态管理：`Strip`（底部 288dp 浅色半屏照片条，保留状态）+ `GridPicker`（全屏 `Dialog` 4 列深色方形网格，顶栏 `✕` + `最近照片 ⌄` 目录下拉 + 底部 `预览 ○原图 发送(N)`）+ `Preview`（全屏 `Dialog`，`HorizontalPager` 左右滑、右上勾选圆钮、已选缩略图条当前项蓝框、底栏 `编辑 ○闪照 ○原图 发送(N)`）。两个全屏页用 `DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false)` 铺满状态栏，返回按层级逐级退回且保留勾选。
  - 支持视频混选（图片+视频合并排序，视频角标 `▶ mm:ss`）：图片走缓存拷贝 + `sendImagesWithText`，视频走 `copyAndSendPickedVideo`。
- **构建与自测**：
  - `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 12s`，`adb -s 7d047e79 install -r ...` → `Success`（LSPosed 模式更新 APK 即生效，版本号未改）。
  - 真机 `Haper` 会话自测截图：
    - P1 选 1 张：`/tmp/self_p1.png`；P2 选 2 张：`/tmp/self_p2.png`
    - P3 点图中间大图预览（右上 `1`、下方已选缩略图蓝框、`编辑 ○闪照 ○原图 发送(2)`，状态栏黑底白字）：`/tmp/self_p3_edge2.png`；按左上返回退回半屏照片条且勾选保留：`/tmp/self_back_from_p3.png`
    - P4 点「相册」进全屏 4 列网格：`/tmp/self_p4_edge2.png`；`最近照片 ⌄` 目录下拉：`/tmp/self_p4_dropdown.png`；P4 点「预览」进大图预览：`/tmp/self_p4_preview.png`
    - 返回栈验证：P4 预览按系统返回 → 回 P4 网格（`/tmp/self_p4_sysback_to_grid.png`）→ 再按系统返回 → 回底部半屏照片条（`/tmp/self_grid_sysback_to_strip.png`）。
- 未 commit/push、未 bump 版本（仍为 `1.3.2` / `84`）。

## 当前最新：半屏相册缩略图改为宽高比自适应 + 完整显示（2027-01-02 10:02，已装机自测）

- 用户反馈「缩略图太窄了 要自适应」：原实现每个格子固定 `screenWidth/4` 宽（85.dp）+ `ContentScale.Crop` 拉高到 252.dp，把竖屏截图两侧和上下都裁窄了。
- 改动（只动 `ui/screen/chat/ChatHalfAlbumPanel.kt`）：
  - 缩略图宽度 = 照片条高度 × 图片原始宽高比（`photo.width / photo.height`，范围 `0.44..2.4` 防极端比例，`photo` 无宽高时默认 0.75），不再固定 1/4 屏宽。
  - `ContentScale` 由 `Crop` 改为 `Fit`，每张缩略图完整显示整张图内容不裁切。
  - 面板高度 `308.dp → 288.dp`（照片条高 232.dp + 底栏 56.dp）；`loadThumbnail` 请求尺寸提到 `Size(360, 640)`（640dpi 下更清晰），LruCache 改为按 `byteCount` 计字节上限 56MB。
- 构建与自测：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 11s；`adb install -r` Success；force-stop 后用 `monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1` 冷启动（避免 `am start` 投递到仍驻留的原生 AIO 实例导致点进原生会话），等 ModernQQ 消息页出现再点 Haper → + → 相册，截图 `/tmp/halfalbum_fit_adaptive.png` 验证每张竖图完整显示、宽度随比例自适应，测试后保留面板展开在屏幕上。`TODO.md` 同步更新。

## 当前最新：h1.jpg 同款内置半屏相册面板 + 真机自测通过（2027-01-02 08:48，已装机，待用户最终确认）

- **测试机模式**：`7d047e79` 为 **LSPosed 模式**（Override density=640，4px/dp）；更新 APK 用 `./gradlew :app:assembleRelease --console=plain` + `adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` 即生效。自测时以 `screencap` 截图实际像素坐标换算点击（不要用旧缓存 uiautomator bounds）。
- **本次实现**（未 commit/push，versionCode 84 / 1.3.2 未改）：
  - 参考 `/sdcard/h1.jpg` 做了模块内置半屏相册面板 `ui/screen/chat/ChatHalfAlbumPanel.kt`（`ChatPanel.HalfAlbum`），替代此前黑底 `WinkHomeActivity` 半屏窗口方案（旧代码已从 QqBridge/QqUiHook/UiHost 清理）。Material 与 Miuix 两套 `ChatDetail*` 均已接入同一面板。
  - 布局：顶部横向 4 列缩略图条（`loadThumbnail` 解码、蓝圈序号多选），底部 `相册`（相册目录切换）/ `编辑`（调原生图片编辑回待发送）/ `○ 原图` / `发送(N)`。点发送直接发图（复用 `onSend("")`），`sendImagesWithText` 支持 `original` 透传 `createPicElement`。设置「原版半屏图片选择」开关默认开，关闭回退系统相册。
- **构建与真机自测记录**：
  - `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 11s`；`adb install -r` → `Success`。
  - 实测 Haper 会话：「+ → 相册」弹出与 h1.jpg 一致的浅色半屏面板（截图 `/tmp/halfalbum_panel.png`）→ 勾选 2 张出现蓝圈 1/2 与 `发送(2)`（`/tmp/halfalbum_selected.png`）→ 点发送后 2 图合并消息成功发出并刷新（`/tmp/halfalbum_sent.png`）→ 点「相册」进目录列表（`最近照片 67 张` 等，`/tmp/halfalbum_folders.png`）正常；补了目录内返回键只退回照片条。

## 最新任务：#10 原版半屏图片选择已实现装机（2027-01-02 02:04，待用户验收）

- **方案**：见 `DECISIONS.md` 决策 13。原生 `WinkHomeActivity`（`QAlbumPickerFragment` 九宫格）通过 `qbasealbum.a.d(...)` 官方构建 Intent，`startActivityForResult`（requestCode `48215`）拉起；窗口经 hook 调成贴底 78% 高半屏 + 0.45 蒙层，`show_album_mode_tips=false` 去掉切换横幅。结果解析 `ALBUM_RESULT` → `d()` → `getPath()`/`getMMimeType()` 回 ModernQQ。
- **改动文件**：`QqBridge.kt`（`openNativeHalfAlbumPicker`/`applyNativeHalfAlbumWindow`/`handleNativeAlbumPickerResult`/`isNativeHalfAlbumActivity`）、`UiHost.kt`（`dispatchActivityResult` 消费）、`QqUiHook.kt`（`hookActivityResume` 窗口应用）、`ChatDetailScreen.kt`（`ChatAttachAction.Photo` 分支，Material/Miuix 共用）、Settings 全链路开关 `enableNativeAlbumPicker`（默认 true，`settings_native_album_picker`「原版半屏图片选择」）。versionCode 84 / versionName 1.3.2 未 bump，未 commit/push。
- **构建与装机**：`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 26s`；`adb -s 7d047e79 install -r` Success（SHA256 `c81b295d8c496d21ed600e0a6cbdb6b47360e453ed6649f353c3c0d2cac39d19`）并 `am force-stop com.tencent.mobileqq`。
- **待观察**：主题 `@0x7f130015` `windowIsTranslucent=false`，若系统因非半透明 Activity 隐藏了下层窗口导致上方呈暗色/黑色背景，需再加半透明主题 hook；选图/选视频回调和回退路径需用户实际点按验收。
- **上一项待验收**：戳一戳已按 `/sdcard/c1.jpg`、`/sdcard/c2.jpg` 改为官方 `PaiYiPaiHandler.C2`（OIDB `0xed3`）+ `busiId=1061` `<gtip>` 纯居中灰条（无表情气泡），此前已自测出 `你👉戳了戳Haper`，同样等用户确认。

## GitHub Issue 整理（2027-01-02 01:26，当前 open 4 个）

- 本轮关闭 4 个：#17（图片/文件/表情 w13/w7/H5/w1/w12）、#18（通知 H3/H10/H-03）、#19（联系人/搜索/群助手 w2/w8/w10）——对应修复均自 v1.2.0 起发布，已清理 `needs-verification` 并留言说明最新版（v1.3.2）可 reopen；#13 总跟踪单在正文末尾追加最终收口表后关闭（去掉 `bug` 保留 `tracking`），其中 #16 此前已由 @taoxike 复测通过关闭。
- #10 收束标题为「[Feature] 增加原版半屏图片选择」并去掉 `needs-info`（QQ 空间入口已完成：`ProfileMaterial`/`ProfileMiuix` 的 `profile_qzone` 走 `openNativeQzone()` 跳原生空间，另「我的 → 服务 → 空间动态」也有）。
- 仍 open 的 4 个：#15（iOS-like 崩溃需 native 堆栈，`bug, needs-info`）、#6（个别环境聊天返回退出 QQ，已留言请用 v1.3.2 复测，`bug, needs-info`）、#10（原版半屏选图，`enhancement`）、#5（群成员等级/头衔/铭牌显示，`enhancement`）。

## 已发版 v1.3.2（versionCode 84，2027-01-02 01:24）

- 用户输入 `v0.3.2` 后紧跟确认 `v1.3.2`，按 **v1.3.2** 发版（包含 v1.3.1 之后的全部未 commit 改动：「查看系统消息原文」设置、闪照固定普通图查看并移除开关、闪照预览右下角「闪照」角标）。
- `build.gradle.kts`：`versionCode = 84`、`versionName = "1.3.2"`；LSPosed `module.prop` 同步 `version=1.3.2` / `versionCode=84`；Zygisk `module.prop` 自动为 `version=v1.3.2` / `versionCode=84`。
- 构建验证：`compileDebugKotlin` BUILD SUCCESSFUL in 17s；`assembleRelease` BUILD SUCCESSFUL in 1m 26s；`package_zygisk.py` 产出 `ModernQQ-v1.3.2-zygisk.zip`（payload `classes.dex` 内 `Lio/github/libxposed/api/` 定义类数 = 0）。
- 产物 sha256：APK `71c1cc8caebd5af23ffb7e42fab01cf2cfba3087d89713edf47263e068a95f03`；Zygisk zip `7c92e1bf9a2e5528f4040ed1a9c9db1d8a710a25cfc719678410b2d4736b364e`。
- tag `84-1.3.2`，GitHub Release `v1.3.2 (versionCode 84)` 上传 APK 与 Zygisk zip；测试机 `7d047e79` 已安装同包并 force-stop QQ。

## 闪照固定普通图查看 + 预览图右下角「闪照」标记（2027-01-02，已装机未 commit）

- 需求（m08042）：闪照预览图右下角加「闪照」标记，并移除「闪照以普通照片打开」（原设置项「闪照以普通图片查看」）开关——因为本身已按普通照片打开。
- 闪照固定按普通图处理：`FlashPicHook` 去掉 `isEnabled()` 开关判断常驻清 `subMsgType` 的 `8192` 位；`QqBridge.isFlashPicEnabled()` 删除，`mapMsgRecord` 无条件下发闪照判定并用 `rawSubMsgType(record)` 直接反射读字段 `subMsgType`（绕过 `getSubMsgType()` hook 清位），保持 `isFlashPic` 与清位/直下兜底逻辑生效。
- 移除设置项：`enableFlashPic` / `setFlashPic` / `onSetFlashPic` / `KEY_ENABLE_FLASH_PIC` / `settings_flash_pic` 及 `Visibility` 图标 import 全部清理（遗留 prefs 键值残留无害，不再读写）；「查看系统消息原文」开关现紧邻「防撤回」下方。
- 「闪照」角标：`strings.xml` 加 `chat_flash_pic_badge`（「闪照」），`ChatDetailMaterial.kt` `ImageBubbleMaterial` 与 `ChatDetailMiuix.kt` `ImageBubbleMiuix` 在外层缩略图 Box 内加 `Alignment.BottomEnd` 半透明黑底白字圆角标（padding 6.dp、圆角 6.dp、10.sp），不拦截点击进入大图。
- 构建验证：`./gradlew :app:compileDebugKotlin --console=plain` BUILD SUCCESSFUL in 30s；`./gradlew :app:assembleRelease --console=plain` BUILD SUCCESSFUL in 1m 31s；已 `adb -s 7d047e79 install -r` 并 force-stop QQ；版本号仍为 `83 / 1.3.1` 未 bump。

## 新增「查看系统消息原文」设置（2027-01-02，已装机未 commit）

- 需求（m08006）：在设置中添加「查看系统消息原文」功能。
- 行为：默认关闭（保持原有逻辑：仅未识别兜底灰条可点击查看原文）；开启后，聊天里所有系统消息/灰条（撤回、入群、戳一戳等）都可点击弹出「系统消息原文」弹层，显示 XML/JSON/结构化快照（本地纯文本灰条无快照时显示原始文本）。从设置页切回聊天页时通过 `ON_RESUME` 自动重读开关。
- 存储键：`enable_view_system_raw`（`SettingsRepository.enableViewSystemRaw`），位于设置页「防撤回」下方（后续已移除原「闪照以普通图片查看」项），Material/Miuix 两套设置 UI 同步添加（`Icons.Filled.Description`）。
- 改动文件（10 个）：`SettingsRepository.kt`、`SettingsRepositoryImpl.kt`、`SettingsUiState.kt`、`SettingsViewModel.kt`、`SettingsScreen.kt`、`strings.xml`、`SettingsMaterial.kt`、`SettingsMiuix.kt`、`ChatDetailMaterial.kt`（`SystemMessageMaterial`）、`ChatDetailMiuix.kt`（`SystemMessageMiuix`）。
- 构建验证：`./gradlew :app:compileDebugKotlin --console=plain` BUILD SUCCESSFUL in 10s；`./gradlew :app:assembleRelease --console=plain` BUILD SUCCESSFUL in 1m 20s；已 `adb -s 7d047e79 install -r`（Success）并 `am force-stop com.tencent.mobileqq`，版本号保持 `83 / 1.3.1` 未 bump。

## 已发版 v1.3.1（versionCode 83，2027-01-02 01:10）

- 用户指令 `v0.3.1` 经确认为笔误，按 **v1.3.1** 发版。
- `build.gradle.kts`：`versionCode = 83`、`versionName = "1.3.1"`；LSPosed `app/src/main/resources/META-INF/xposed/module.prop` 同步为 `version=1.3.1` / `versionCode=83`；Zygisk `module.prop` 由 `tools/package_zygisk.py` 自动生成 `version=v1.3.1` / `versionCode=83`。
- 包含 v1.3.0 后的全部未提交改动（联系人首页「频道」移入「其他」、服务号/频道/关联QQ官方图标、服务号行去小喇叭、Miuix 卡片配色修复、MD3「其他」格子图标改 `MoreHoriz`）。
- 构建验证：`compileDebugKotlin` BUILD SUCCESSFUL in 22s；`assembleRelease` BUILD SUCCESSFUL in 1m 19s；`package_zygisk.py` 产出 `ModernQQ-v1.3.1-zygisk.zip`（payload `classes.dex` 内 `Lio/github/libxposed/api/` 定义类数 = 0）。
- 产物 sha256：APK `6406cc0c6b4616c350aa2397a62e4f6459a1ae2db3cc3892b4c8a7e7728d1282`；Zygisk zip `f524c04490332e2045618c9f77e53abd4905e193ce31193b7d2824a1054f6024`。
- tag `83-1.3.1`，GitHub Release `v1.3.1 (versionCode 83)` 已上传 APK 与 Zygisk zip 两个产物；测试机 `7d047e79` 已安装同包并 force-stop QQ。

## 当前最新：修正 MD3 联系人首页「其他」入口图标（2027-01-02 01:03，已装机）

- 用户澄清（m07948）：是联系人首页顶部快捷入口格子里「其他」控件的图标不对（不是 OthersChatsScreen 里面的行）。
- 根因：`ContactsMaterial.kt` 的 `materialQuickEntries` 中 `R.string.contacts_robots`（字符串值「其他」）仍用旧机器人页遗留的 `Icons.Filled.SmartToy`。Miuix 对应项为 `MiuixIcons.Messages`（用户未要求改 Miuix）。
- 改动：仅 `ContactsMaterial.kt` 将 `Route.Others` 图标改为 `Icons.Filled.MoreHoriz`（并补 import、移除无用的 SmartToy import）。
- 版本不变（1.3.0 / 82），未 commit/push。`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 14s`（8 executed）；`install -r` Success；已 `force-stop com.tencent.mobileqq`。

## 当前最新：MD3「联系人 → 其他」服务号图标与 Miuix 统一为 Promotions（2027-01-02 00:59，已装机）

- 原因：MD3 分支此前用的是 Material `Icons.Filled.Campaign` 实心喇叭 + `MaterialTheme.colorScheme.primary`（随 MD3 主题变紫/绿），与用户指定的 `MiuixIcons.Promotions` 不一致。
- 改动：`OthersChatsScreen.kt` 的 `OthersChatRowMaterial` 服务号分支改用 `MiuixIcons.Promotions`（`ImageVector` 在 Material `Icon` 直接绘制），tint 固定 QQ 蓝 `#1677FF`，尺寸 36.dp、48.dp 居中 Box 不变。`Campaign` import 若已无引用则后续清理（仅 warning）。
- 版本不变（1.3.0 / 82），未 commit/push。`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 14s`（8 executed）；`install -r` Success；已 `force-stop com.tencent.mobileqq`。

## 当前最新：服务号列表 QQ提醒 小喇叭图标一并去掉（2027-01-02 00:55，已装机）

- 用户反馈「QQ提醒还没删掉」：Miuix 分支里 `badgeReminder` 用的正是 `MiuixIcons.Promotions`（喇叭）。
- `ServiceFolderScreen.kt`：`FolderRowMaterial` / `folderRowCardMiuix` 标题右侧小图标条件收紧为仅 `row.isRobot` 显示机器人标记，QQ提醒与普通服务号对话均不显示。
- `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 13s`（8 executed）；`install -r` Success；已 `force-stop com.tencent.mobileqq`。

## 当前最新：服务号列表内对话去掉标题后小喇叭图标（2027-01-02 00:43，已装机）

- `ui/screen/contacts/ServiceFolderScreen.kt`：`FolderRowMaterial` 和 `folderRowCardMiuix` 中，普通服务号会话（非 `badgeReminder` 且非 `isRobot`）不再渲染标题右侧的 `Icons.Filled.Campaign` / `MiuixIcons.Promotions` 小图标（含前面的 4.dp Spacer 一起省掉）；QQ提醒（铃铛）和机器人小图标保留。清理了无用的 `Campaign` import。
- 版本不变（1.3.0 / 82），未 commit/push。`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 14s`（8 executed）；`install -r` Success；已 `force-stop com.tencent.mobileqq`。

## 当前最新：「其他」页服务号/频道与「我的关联QQ账号」图标对齐（2027-01-02 00:41，已装机，待用户验收）

- **需求**：服务号图标改 `MiuixIcons.Promotions`；频道图标参考 `/sdcard/pd1.jpg`（蓝圆 `#0366FF` + 白方环 `#`）；「我的关联QQ账号」参考 `/sdcard/gl.jpg`（蓝圆白企鹅+链接）。版本未 bump（仍 1.3.0 / 82），未 commit/push。
- **图标资源**（新增 `app/src/main/res/drawable-nodpi/`）：
  - `ic_subaccount_avatar.png`：QQ 官方资源 `icon_recent_subaccount`（156x156 RGBA，与 gl.jpg 一致）。
  - `ic_guild_entry_avatar.png`：由 pd1.jpg 圆区（排除右侧文字）4x 超采样解混生成的 192x192 干净图标。
- **改动文件**（两套 UI 同步）：
  - `ui/component/ChatAvatar.kt`：`avatarIcon == "guild_entry"` / `"associated"` 绘制上述两个官方 PNG。
  - `ui/screen/contacts/OthersChatsScreen.kt`：`guildEntry.avatarIcon` 改为 `"guild_entry"`；服务号行（`isServiceFolder || id == SERVICE_FOLDER_CHAT_ID`）Miuix 分支用 `MiuixIcon(MiuixIcons.Promotions, tint = colorScheme.primary)`，Material 分支用 `Icons.Filled.Campaign`，均置于 48.dp 居中 Box（icon size 36.dp），其余行仍走 `ChatAvatar`。
  - `ui/screen/contacts/ServiceFolderScreen.kt`：`FolderRow` 增加 `avatarIcon` 并在 Material/Miuix 两个 `ChatAvatar` 透传 `row.avatarIcon`（修复此前 FolderRow 漏传 `avatarIcon` 导致图标分支不生效的问题）。
  - `xposed/QqBridge.kt`：`isAssociatedAccount` 会话 `avatarPath` 置 null（走 `avatarIcon = "associated"` 固定官方图标，不再拉子账号头像），移除无用的 `associatedAccountAvatarPath()`。
- **验证**：`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 14s`（8 executed，非 UP-TO-DATE）；`adb -s 7d047e79 install -r ...` → Success；`am force-stop com.tencent.mobileqq` 已执行并拉起 SplashActivity。按规则未模拟点按，待用户桌面点开 QQ 查看：
  - 「联系人 → 其他」：服务号喇叭图标、频道蓝圆白框 `#` 图标。
  - 「联系人 → 其他 → 服务号」：列表内「我的关联QQ账号」显示 gl.jpg 蓝圆企鹅链图标。

## 修正：「其他」页 Miuix 模式误用 MD3 TonalCard（2027-01-02 00:29，已装机）

- **根因**：上一轮改 `OthersChatsScreen.kt` 时 Miuix 分支 `othersCardItemMiuix` 误用了 Material3 `TonalCard`（`MaterialTheme.colorScheme.surfaceBright` 底色）。
- **修复**：改回 Miuix 原生 `groupedCardItems(keyPrefix="othersFlat")` + `CardItem`（底层 `CardSegment` 用 `MiuixTheme.colorScheme.surfaceContainer`、squircle 16.dp、内容与联系人主页卡片一致），行内用 `Modifier.clickable` + `MiuixText`（`colorScheme.onSurface`/`onSurfaceVariantSummary`）。Material 分支仍保留 `TonalCard`。已验证 Miuix 函数体内无 `TonalCard`。
- **构建与安装**：`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 9s`；`adb -s 7d047e79 install -r app-release.apk` → `Success`，已 `am force-stop com.tencent.mobileqq`。未 commit/push，版本仍 `1.3.0 (versionCode 82)`。

## 当前最新：公众号与频道移到「联系人 → 其他」（2027-01-02，已装机未提交）

- **改动文件**（Material/Miuix 同步）：`ServiceFolderScreen.kt`、`OthersChatsScreen.kt`、`ContactsMaterial.kt`、`ContactsMiuix.kt`、`ContactsPager.kt`，另更新 `HANDOFF.md`/`TODO.md`。
- **内容**：
  - `ServiceFolderScreen.kt`：`serviceChats` 过滤加 `!isPublicAccountChatItem(it)`（`chatType=30` / `avatarIcon="public_account"`），公众号移出服务号聚合页。
  - `OthersChatsScreen.kt`（「其他」页）：平铺 3 行（无分组标题）：`服务号`（进 `Route.ServiceFolder`）、`公众号`（优先取 liveChats 真实 `chatType=30` 会话并保留 `avatarIcon="public_account"` 蓝图标，缺失时以 `tim_30_0` 兜底；点击 `openNativeServiceEntry`→`openNativeChatById`→`openNativeRecent`，全失败回退模块聊天页）、`频道`（`avatarIcon="guild"`，点击走原 `ContactsPager.onOpenGuild` 逻辑：有已加入频道进 `Route.MyGuilds`，否则切原生频道主页）。
  - 联系人首页顶部快捷卡片移除「频道」（剩 新朋友/群聊/标签/其他 4 个），清理 `hostPage` 字段与 `onOpenGuild` 参数传递。
- **版本与状态**：`versionName` 仍为 `1.3.0`、`versionCode` `82`（在已发布 tag `82-1.3.0` 之后的本地改动，未 commit/push）。
- **验证**：`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 15s`；已 `adb -s 7d047e79 install -r app-release.apk`（`Success`，LSPosed 模式）并 `am force-stop com.tencent.mobileqq`，等用户桌面点开 QQ 验收。

## 当前最新：服务号页去掉分组标题平铺（2027-01-02，已装机未发版）

- 「联系人 → 其他 → 服务号」（`ui/screen/contacts/ServiceFolderScreen.kt`）去掉「通知」和「服务号」分组标题（删除 `FolderSectionHeaderMaterial`/`FolderSectionHeaderMiuix`），QQ提醒与普通服务号/机器人共用 `rows` 平铺在一个列表（Miuix 用同一组 `groupedCardItems`）。Material 与 Miuix 同步修改。
- 版本 `1.3.0 (versionCode 82)` 不变（在 `82-1.3.0` tag 之后的本地改动，未 commit/push）。`assembleRelease` 通过并已 `adb install -r` 到 `7d047e79`（LSPosed 模式），force-stop QQ 待用户桌面打开验收。

## 当前最新：发布 v1.3.0（versionCode 82）正式版（2027-01-02）

- 版本 `versionCode = 82` / `versionName = "1.3.0"`（`module.prop` 同步 `1.3.0 / 82`）。
- tag 采用合规名 `82-1.3.0`，GitHub Release 标题 `v1.3.0 (versionCode 82)`，资产 `ModernQQ-v1.3.0.apk` 与 `ModernQQ-v1.3.0-zygisk.zip`。`release` published 事件会自动触发 `sync-module-repo.yml` 同步到 `Xposed-Modules-Repo/io.github.haperwu.modernqq`。

## 当前最新：本地版本改为 1.3.0 并安装到测试机（2027-01-01）

- 用户指定版本名改为 `1.3.0`，保留 `versionCode = 82`；`build.gradle.kts` 与 `module.prop` 已同步（本地修改，未 commit/push）。
- 验证与安装：`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 25s`；测试机 `7d047e79`（LSPosed 模式）`adb install -r` 安装 `Success`，`dumpsys` 确认 `versionCode=82 versionName=1.3.0`，已 `am force-stop com.tencent.mobileqq`，等用户从桌面点开 QQ 验收。

## 当前最新：合并 PR #14（taoxike:fix/feedback-20261227）到 main（2027-01-01）

- **合并方式**：本地 `git merge --no-ff pr-14`（PR head `c0a8003`，25 个提交，分叉自旧 `main` `afa1809`），解完 16 个冲突文件（44 处冲突块）+ 4 处编译期重复符号后提交 merge commit 并推 `main`，GitHub 自动将 PR #14 标为 Merged。
- **版本号**：采用 PR 侧 `versionCode = 82` / `versionName = "1.3.36"`（高于 main 的 `44/1.2.5`）；`app/src/main/resources/META-INF/xposed/module.prop` 已同步 `1.3.36` / `82`。**本次仅合并到 main，未打 release tag。**
- **冲突合并原则**（双方语义保留，Material/Miuix 同步）：
  - 保留 main 的 `ModuleLifecycle` + 中立 `HookHost` 生命周期架构（Zygisk/LSPosed 共用，业务代码不得引用 `ModernQQModule` 以免 Zygisk 加载到 libxposed 基类）：`ModernQQModule` 仍只做入口转发；`QqUiHook`、`HostRuntimeProbe` 内 PR 的 `ModernQQModule.hostClassLoader` 已改为 `HostState.hostClassLoader`；`FlashPicHook.install` 参数改为 `HookHost`。
  - PR 的热更新插件 `PluginHost.install` 移入 `ModuleLifecycle.onPackageReady`（在 `QqBridge`/`QqUiHook` 业务类加载前调用），LSPosed 与 Zygisk 均可生效；插件不存在或失败自动回退内置实现。
  - 保留 main 的 `PaiYiPaiHandler.C2` 戳一戳 + `busiId=1061` 无胶囊灰条（`systemPlain`）、`ModernQQRoot` 现有路由、`NativeNotifyHook` TPUSH 清理保护（合并 PR 的 guild 待机通知抑制与 `chatType in {1,2}` 条件）、群助手 PR 版 `primary + fallback` 合并逻辑、`ReplyReceiver` main 的 `clearModuleNotification(chatId, revision)` 已读失败保留通知逻辑。
  - `loadOlderMessages` 超时保持 main 的 6s、`loadAllChatImages` 保持 main 的游标直扫原始记录实现；`downloadedFilePath` 同时保留缓存/`filePath` 优先与 2s 节流扫目录；`sendPlusOne` 双方非文本/占位过滤条件取并集；`describeElements` 保留 `chatId` 参数与 PR 的 QQ空间动态卡片/structMsg 优先解析。
  - 设置页两套 UI 同时保留 main 的「支持戳一戳」「拍照后自动删除照片」与 PR 的外部表情/链接卡片/卡片跳转/防撤回/闪照入口。键盘避让两套 UI 统一走 PR 的 `dockShift` offset + `HostImeInsets`。
- **编译验证**：`./gradlew :app:compileDebugKotlin --console=plain`（BUILD SUCCESSFUL）与 `./gradlew :app:assembleRelease --console=plain`（R8 + 资源压缩，BUILD SUCCESSFUL）均通过；`python3 tools/package_zygisk.py --skip-apk` 打包通过；GitHub 合并时额外纳入 PR 分支追加提交 `e3cb268`（`1.3.36`/`82`，豆腐块原生 QZone 路由）生成 `3953f845`，对该最终 main 再跑 `./gradlew :app:assembleRelease --console=plain` 同样 `BUILD SUCCESSFUL in 1m 33s`。

## 当前最新：下拉通知栏再关闭后模块通知被 QQ TPUSH 清理误删的修复（随 v1.2.5 发布，versionCode 44）

- **测试机模式**：`7d047e79` 为 **LSPosed 模式**（`modernqq_zygisk/disable` 保留，`zygisk_lsposed` 启用），APK `pm install -r` 生效，不改 Zygisk 目录。已随 v1.2.5（versionCode 44）发布。注意：22:48 测试装机后 QQ 旧主进程 PID 20429（22:20 启动）未被当次 force-stop 终止，22:58–22:59 仍跑旧代码导致 reason=8 取消；23:00 已二次 force-stop 确认进程退出。v1.2.5 正式包装机后仍需用户桌面点开 QQ 做最终验收。
- **根因**：关通知栏焦点回 QQ `SplashActivity` → `QQAppInterface.removeNotification` → `ThirdPushProcessorImpl.d`（`classes.dex` `com/tencent/mobileqq/pushnotice/proxy/ThirdPushProcessorImpl;`，`d(Context, Filter)` 同线程同步调私有 `e(Filter)` 或云控分支 `QQNotificationManager.cancelAll()`）→ `e` 遍历活跃通知清 `id<378 || id>477`（`QQNotificationManager.cancel("TPUSH", id)` 底层即 `NotificationManager.cancel(int)`，`cancelUseTag` 底层是 `NotificationManager.cancel(String,int)`）→ 模块 `m3tim_messages` 通知 id 不在 `[378,477]` 被 reason=8 清掉且无重发。
- **改动**（最小窄拦截，不动 `QqBridge` 各取消点）：
  - `NativeNotifyHook.kt` 新增 `tpushCleanScope = ThreadLocal<Int>()`：只 hook `ThirdPushProcessorImpl` 的 `d(2参)` 和 `e(1参)` 进入时 +1、`finally` 恢复原值。
  - 在 `tpushCleanScope > 0` 的同线程窗口内：拦截 `NotificationManager.cancel(int)` 与 `cancel(String,int)`，若该 id 对应活跃通知 `channelId == QqBridge.NOTIFY_CHANNEL_ID`（`QqBridge.NOTIFY_CHANNEL_ID` 改为 `internal const`）则保留（不 proceed，日志 `keep module notification from TPUSH clear id=...`），其余 id 放行；`cancelAll` 在原有保留 `FLAG_BUBBLE` 基础上额外保留 `m3tim_messages`，作用域外行为不变。异常均 fail-open `chain.proceed()` + `Log.w(TAG,...)`。
  - 模块自己的「标为已读」(`ReplyReceiver` → `clearModuleNotification`)、`previousId` 替换、切换模式等 `manager.cancel` 发生在模块自身线程，不在 `tpushCleanScope` 内，旧通知照常真正取消。新 hook 统一在 `installTpushKeepProtection` 由 `NativeNotifyHook.install` 调用（主进程已装，`HookHost` 中立接口，LSPosed/Zygisk 通用）。
- **构建与静态验证**（22:47）：
  - `./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 13s。
  - `./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 14s。
  - `python3 tools/package_zygisk.py` → 成功（sha256 `194e77b3c148b09e9374d3f3ad81ffd23ad660d2828f6323aa78f0fbf697c94b`）；release APK 与 Zygisk `payload/classes.dex` 按 `Class descriptor` 统计 `Lio/github/libxposed/api/` 类定义均为 `0`。
- **验收步骤**：v1.2.5 正式包安装并 force-stop 后由用户桌面点开 QQ → 收测试消息 → 下拉通知栏看一眼关闭确认模块通知仍在 → 点「标为已读」确认能消掉；随后取证 `logcat -b events -d | grep notification_canceled`（过滤模块 ID）与 `logcat -d | grep ModernQQ`（应含 `tpush clear keep-module-notify cancelHooked=2 scopeHooked=2` 与 `keep module notification from TPUSH clear`）。

### v1.2.4 发布与同步结果（22:40 完成）
- 提交与 tag：`7eb0aae release: v1.2.4 (versionCode 43)`，tag `43-1.2.4` 均在 `HaperWu/ModernQQ`（本地与远端 commit SHA 完全一致）。
- 版本号：`app/build.gradle.kts` `versionCode = 43` / `versionName = "1.2.4"`；`app/src/main/resources/META-INF/xposed/module.prop` 与 Zygisk ZIP 内 `module.prop`（`version=v1.2.4` / `versionCode=43`）均已同步。
- GitHub Release：https://github.com/HaperWu/ModernQQ/releases/tag/43-1.2.4 （`v1.2.4 (versionCode 43)`，非草稿、非 prerelease，`releases/latest` 已指向 `43-1.2.4`）。
- 资产与 sha256（已与 GitHub API `digest` 核对一致）：
  - `ModernQQ-v1.2.4.apk`（4,959,701 B）：`823d9ce6656bb2b50ed1ae5d471e8e13f6383acabd38051e9af5c306162b0274`
  - `ModernQQ-v1.2.4-zygisk.zip`（9,489,063 B）：`822d703c72c47ff554f0032cf4734ecf4a6833e5418599b6a22da1780fdd4ce6`
- LSPosed 镜像仓 `Xposed-Modules-Repo/io.github.haperwu.modernqq`：release `43-1.2.4`（`ModernQQ v1.2.4`，非 draft）已同步，APK sha256 与主仓一致。
- 内容（相对 v1.2.3）：设置新增「支持戳一戳」开关（默认关闭，Material/Miuix 同步）；开启后群/私聊双击对方头像经官方 `PaiYiPaiHandler.C2`（OIDB `0xed3`）发送原版戳一戳，`busiId=1061` `<gtip>` XML 灰条按 `Haper👉戳了戳你` / `你👉戳了戳Haper` 纯居中无胶囊文字显示（不再发表情气泡）。详见 `DECISIONS.md` 决策 12。
- 验证命令与结果：
  - `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 35s`。
  - `python3 tools/package_zygisk.py` → 成功产出 ZIP；`dexdump` `Class descriptor` 统计 payload 内 `Lio/github/libxposed/api/` 类定义数 = `0`（注意普通 `grep` 字符串会命中 21 处引用常量，须查 `Class descriptor`）。
  - 测试机 `7d047e79` 已 `install -r` 正式 v1.2.4 APK，`dumpsys package` 确认 `versionCode=43` / `versionName=1.2.4` 并 `am force-stop` QQ（当前为 LSPosed 模式）。
- 发版踩坑记录（下次避免）：
  1. 本机直连 `github.com:443`（`57.155.223.240`）超时，而 `api.github.com` 与 `uploads.github.com` 直连正常。改用 `gh api` Git Data API（blobs → tree → 精确 author/committer/message 的 commit，SHA 与本地完全一致）更新 `refs/heads/main` 与 tag ref，再用 `uploads.github.com` 上传 Release 资产。
  2. 切勿先建非 draft Release 再传 APK——`release: published` 事件会立刻触发 `sync-module-repo.yml` 因「release 里没有 apk 资产」失败；下次应先建 draft → 传资产 → 发布（发布 draft 触发 published）或事后 `gh workflow run sync-module-repo.yml -f tag=...` 补同步（本次已用 dispatch 成功补同步）。

## 当前最新：戳一戳按 c1/c2.jpg 原版灰条对齐（2027-01-01 22:24，已装机自测，待用户确认）

- **测试机模式**：`7d047e79` 为 **LSPosed 模式**（`modernqq_zygisk` 保持 `disable` 不动），`./gradlew :app:assembleRelease --console=plain` 后 `adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` 生效。
- **根因与定案**：原版 `c1.jpg`（`Haper👉戳了戳你`）/ `c2.jpg`（`你👉戳了戳Haper`）是服务端下发的 `busiId=1061` XML 灰条（`<gtip>` 内两个 `<qq>` + `<img>` 手指图 + `<nor txt="戳了戳"/>`），不是 `faceType=5` 的 `PokeMsgItem` 表情气泡（后者由 `AIOPokeContentComponent` 渲染为表情动画）。官方发送入口为拍一拍/双击头像 `PaiYiPaiHandler` 的 `OidbSvc.0xed3`。
- **改动**（未 commit/push，versionCode 42 不变）：
  - `QqBridge.kt` `sendPokeToUser`：改调 `getBusinessHandler(BusinessHandlerFactory.PAI_YI_PAI_HANDLER).C2(chatType, 0, targetUinStr, groupCodeOrPeerUinStr)`（`nudgeType=0`）。
  - `QqBridge.kt` 灰条解析：`grayTipText(gray, chatId)` 最前优先 `gtipXmlGrayText`（避免 TIM 解码器只出 `戳了戳`），`<qq>` 以 `uin == myUid` 判「你」（不可判 `tp="0"`），`<img>` 输出 `👉`；`isNudgeGrayTip` 标 `systemPlain=true`。已清理临时 `pokeDiag`/`gtipDbg` 日志。
  - UI 同步：`Message.kt` 加 `systemPlain`（默认 false）；`ChatDetailMaterial.kt` `SystemMessageMaterial` 与 `ChatDetailMiuix.kt` `SystemMessageMiuix` 加 `plain` 参数，纯居中文字不套胶囊底色。
- **构建与真机自测**：
  - `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 16s`。
  - 真机 `tim_2_1136847965`：19:26 显示 `Haper👉戳了戳你`，20:33/22:10 显示 `你👉戳了戳Haper`；双击头像新戳（logcat `sendPokeToUser: C2 sent chat=tim_2_1136847965 chatType=2 toUin=569146273 peer=1136847965`）后收到 `22:23 你👉戳了戳Haper` 灰条，无 `[表情]` 气泡。截图 `/tmp/inchat_final1.png`、`/tmp/inchat_poked2.png`。
- **注意**：Kotlin 普通字符串里正则单词边界要写 `"\b"`（写 `""` 会变成退格字符导致匹配 0 次）。
## 未提交对齐修复（第 2 轮）：戳一戳走 QQ 原版完整转换链 `AIOElementType$b` → `b.g` → `f.d` → `z.sendMsg(preMsgId)`（2027-01-01 21:05，已装机待验收）

> 第 1 轮（20:05）只手工填了 `FaceElement` 5 个字段 + `sendElements`（`msgId=0L`），用户实测（参考 `/sdcard/c1.jpg`、`/sdcard/c2.jpg` 原版居中灰字「Haper👉戳了戳你」）反馈（m06439）发出的仍是普通表情而非原版戳一戳。本轮用 JADX 完整反编译 QQ 9.2.55 原生链并逐行复刻。

### 根因（JADX 定案）
1. 原版聊天里居中的「昵称 + 手指 + 戳了戳 + 昵称」（如 `c1.jpg` / `c2.jpg`）由 `AIOMsgItemFactoryExtProvider` 在 **`msgRecord.msgType == 2` 且 `com.tencent.qqnt.msg.i.C(msgRecord)` 为 true** 时创建 `PokeMsgItem`（`i.B(faceElement)` 判 `faceElement.faceType == 5`）。第 1 轮发出的 `faceType=5` 却因元素其余字段缺失被服务端/内核当作普通表情。
2. 手工 `new FaceElement()` 只设了 `faceType`/`faceText`/`pokeType`/`pokeStrength`/`oldVersionStr` 5 个字段，其余 `Integer`（尤其 **`msgType`**、`pokeFlag`、`faceIndex`、`doubleHit` 等）和 String（`packId`、`spokeSummary`、`stickerId` 等）全为 `null`；而官方 `f.d` 转换出的 `FaceElement` 这些字段是**非空 `0` 和 `""`**（只有 `spokeSummary` 等在官方默认下也显式置 `""`）。
3. 官方发送用 `msgService.t0(chatType)` 预分配非零 `msgId` 再调 `z.sendMsg(msgId, contact, elements, HashMap, callback)`，第 1 轮复用的 `sendElements` 传的是 `msgId=0L`。

### 官方原版链路（逐字节/反编译核实）
`pluspanel/processor/x.a` → `new AIOElementType$b()`（默认 int=0、String=`""`）→ `E(1)`（pokeType=1）、`B(res.getString(0x7f125802))`（`oldVersionStr`）→ `PokeSendHelperImpl.sendPokeMsg` 里 `A(5)`（faceType=5）、`D(getStrengthStatus(runtime, peerUid, pokeType, -1))` → `AIOSendMsgVMDelegate` 事件消费：`com.tencent.mobileqq.aio.msg.data.b.a.g(item)`（包 `a(6,0,2,null)`）→ `com.tencent.mobileqq.aio.utils.f.a.d(1, list)` 生成填满全部默认字段的 `MsgElement`（`faceType=5`、`faceText=""`、`pokeType=1`、`msgType=0`、`packId=""`、`spokeSummary=""` 等）→ `z.t0(chatType)` 取 `preMsgId` → `z.sendMsg(preMsgId, contact, elements, HashMap<Int,Any>(), callback)`。

### 改动文件与验证
- 仅改 `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 的 `sendPokeToUser(chatId, targetUid, targetUin)`：完整走上述官方转换链（反射 `b.a` / `f.a` 单例、`MobileQQ.sMobileQQ` 读 `2131908610` 字符串、`QRoute` `IPokeSendHelper` 单例 `getStrengthStatus`（fallback `PokeSendHelperImpl` 直接实例）、`t0` 预分配 msgId），发到当前会话 `chatId`。所有反射包 `try/catch` + `Log.w`，失败返回 `false` 不抛 UI。日志关键字：`sendPokeToUser: chat=... msgId=... strength=... code=... msg=... ok=true`。
- 未改两套 UI（手势与开关上轮已同步），未 bump 版本、未 git commit。
- **构建**：`export JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2 && ./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 15s`。APK sha256：`91def57f3bfe6738ac026f8cbf2a6110b8f1c0eeab38184624e8745d5e997518`。
- **装机**：测试机 `7d047e79`（当前 **LSPosed 模式**，`modernqq_zygisk/disable` 标记存在保留不动）已 `adb -s 7d047e79 install -r app-release.apk`（`Success`）+ `am force-stop com.tencent.mobileqq`。按规则未模拟点击，待用户从桌面点开 QQ 验收。

## 未提交对齐修复：戳一戳改为 QQ 原版发送方式（2027-01-01 20:05，已被上方第 2 轮取代）

> 用户反馈（m06187）「戳一戳和原版方式不一样 请对齐原版」。保留「支持戳一戳」开关与头像手势，重写发出的消息本体与目标会话。

### 原版差异根因（对照 QQ DEX 字节码）
1. 初版强制发到私聊 `tim_1_$targetUid`：在群聊里点群友头像，戳一戳被发到了私聊窗口，群里没反应。原版 `PokeSendHelperImpl.sendPokeMsg` 取当前 `AIOContact`（当前打开的会话）发送，群聊戳一戳发在当前群。
2. `FaceElement` 字段不对齐原版：
   - 官方 `pluspanel/processor/x.a` + `PokeSendHelperImpl.sendPokeMsg` + `com.tencent.mobileqq.aio.utils.f.d` 转换器：默认 `faceText=""`（空串）、`faceType=5`、`pokeType=1`、`oldVersionStr="[戳一戳]请使用最新版手机QQ体验新功能。"`，`pokeStrength` 由 `getStrengthStatus` 计算（首次为 0/小整数，`-1` 是参数占位而非字段值）；
   - 初版传了 `faceText="[戳一戳]"`、`pokeStrength=-1` 且缺 `oldVersionStr`，内核把它当普通小黄脸表情发送，气泡不是原版戳一戳样式。

### 改动文件
- `app/src/main/java/io/github/haperwu/modernqq/data/source/AppDataSources.kt`：`MessageSource.sendPoke(chatId, targetUid, targetUin)`。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：`sendPokeToUser(chatId, targetUid, targetUin)` 发进当前 `chatId` 会话；`pokeStrength` 反射调用官方 `PokeSendHelperImpl.getStrengthStatus(runtime, peerUid, 1, -1)`（`coerceIn(0,3)`，异常兜底 0）；设置 `faceText=""`、`faceType=5`、`pokeType=1`、`oldVersionStr="[戳一戳]请使用最新版手机QQ体验新功能。"`；`MsgElement.elementType=6`。
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatDetailScreen.kt`：双击对方头像（500ms 内第二次点击）调 `sendPoke(chat.id, uid, uin)`。
- `app/src/main/res/values/strings_settings.xml`：开关说明更新为「开启后在当前群聊/私聊内双击对方头像发送原版戳一戳（单击头像停留 500ms 未再次点击则打开资料页）」。

### 验证与装机
- `./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL（33s）；`python3 tools/package_zygisk.py` → 成功；`dexdump` `Lio/github/libxposed/api/` 类数 = 0。versionCode 保持 42 / versionName 1.2.3。
- APK sha256 `efc112c830fc9ad7a49f49db7969ac8a4490436940615367ef1c3fe85ed0950d`；Zygisk ZIP sha256 `405347ecb9eae0f2ec03984dd23184b2d832d2dcdc757ec05b899c6ab8e3e945`。
- 重要环境事实：测试机 `7d047e79` 自 18:13 起为 **LSPosed 模式**（`modernqq_zygisk` 有 `disable`，`zygisk_lsposed` 启用，不要删 `modernqq_zygisk/disable`）。已通过 `pm install -r` 安装上述 APK（远端 base.apk sha256 校验一致）并 `am force-stop com.tencent.mobileqq`（`QQ_STOPPED_OK`），待用户从桌面打开 QQ 验收。

## 发布：v1.2.1（versionCode 40，已发布）

- **提交与 tag**：`1afc0ca release: v1.2.1 (versionCode 40)`，tag `40-1.2.1`，已 push `origin main` 与 tag；本文件与 TODO 随后的发布记录单独以 `docs: v1.2.1 发布记录` 提交。
- **发布范围**：设管理员/取消管理员同步修复（弹层协程作用域 + 5 分钟成员角色缓存失效与乐观更新），群主/管理员徽标按 QQ 原生参考色（`#FFC62E` 金黄 / `#4FD6C8` 青绿），群公告列表页 Material/Miuix 下拉刷新（新 `refreshGroupNotices` 绕过 5 分钟缓存）。
- **产物与 digest（主仓与远端一致）**：
  - `ModernQQ-v1.2.1.apk`：4,926,309 B，sha256 `36eadb7bd837190d81952ec744abd4bda4f458979ab135bd529978b39e808eb7`；
  - `ModernQQ-v1.2.1-zygisk.zip`：9,436,016 B，sha256 `5afb340da6ae2ab75db430c280ec2fdfcfd27770d2411ec9da637b5a11040530`（内含 `module.prop` `version=v1.2.1` / `versionCode=40`）；
  - `dexdump` 检查 release APK `Lio/github/libxposed/api/` 类数 = `0`。
- **Release 链接**：
  - 主仓 https://github.com/HaperWu/ModernQQ/releases/tag/40-1.2.1 （含 APK + Zygisk ZIP，远端 sha256 与本地一致）；
  - 镜像仓 https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/40-1.2.1 （`ModernQQ v1.2.1`，APK 自动同步，远端 sha256 `36eadb7b…` 一致）。
- **验证**：`./gradlew :app:compileDebugKotlin --console=plain` 与 `python3 tools/package_zygisk.py` 均 `BUILD SUCCESSFUL`。测试机 `7d047e79` 已 `pm install -r` 正式 v1.2.1 APK（`versionName=1.2.1` / versionCode 40）、`ksud module install` 正式 ZIP 并同步原子替换当前生效 payload 文件（QQ 处于 force-stop 状态，待用户从桌面点开 QQ 验收）。
- **未自动关闭 issue**：#16–#19 在 v1.2.0 已标 `needs-verification` 并评论，本轮小版本未逐个发评论；如需在 #13 或相关 issue 补充 v1.2.1 链接可后续再做。

- 16:37 名称调整：消息列表 `chatType == 30` 文件夹显示名由宿主给的「订阅号」改为「公众号」（`QqBridge.mapRecentContact` 的 `title` `when` 中 `chatType == 30 -> "公众号"`，Material/Miuix 共用）。`compileDebugKotlin`（11s）与 `package_zygisk.py` 通过；已装机（APK sha256 `68200abdc5ffbd2fc02c232f00dbac1bde947d687ca6b698ba32412989245a9c`，ZIP sha256 `0cfc19e0ffe4bf42f09f99bac90e9a9868392fdcbf74a0f5fca7c54f9d1b095f`）并 force-stop QQ，待用户从桌面打开验收名称与点击跳转。

- 16:44 目标 Activity 按用户指定改为 `com.tencent.mobileqq.activity.QPublicFragmentActivity`（用户消息 m05653）：`openNativeQsubscribeFeeds()` 的 `setClassName` 与 `mqqapi://app/action` 兜底 `cmp=` 均已改为 `QPublicFragmentActivity`（不带额外 fragment extra，完全按用户指令直启）。`compileDebugKotlin`（12s）与 `package_zygisk.py` 通过；已 `pm install -r`（Success）+ 原子替换 Zygisk `payload/` + `force-stop` QQ（APK sha256 `a52ffd661ba8d6be8e1b2877ab66a347805cd1080499260537ea8eef6bab946c`，ZIP sha256 `16324050c626e93ebe9e18c6909ee92caf32a11d2fbcabbbdd1f98e1155911a6`），待用户从桌面打开验收。

- 17:24 补上 Fragment 参数进入公众号页（用户反馈 m05670「请启动到公众号页」）：单独裸启 `QPublicFragmentActivity` 缺 fragment extra 会空白。DEX 核对 `public_fragment_class` 是标准 extra key，宿主对应列表 Fragment 为 `com.tencent.biz.pubaccount.serviceAccountFolder.fragment.ServiceAccountFolderListFragment`（继承 `QIphoneTitleBarFragment`）；同时确认完整原生聚合页 Activity 为已注册在 manifest 的 `com.tencent.biz.pubaccount.serviceAccountFolder.ServiceAccountFolderActivityNew`（内含 `FolderFollowTabFragment`/`FolderRecommendTabFragment`）。现 `openNativeQsubscribeFeeds()` 主路径为 `QPublicFragmentActivity` + `putExtra("public_fragment_class", "...ServiceAccountFolderListFragment")`，失败回退直启 `ServiceAccountFolderActivityNew`。已编译、打包并装机（APK sha256 `371006777cf7d8fbe71acccc17ff3064b677b9960614710545108188c53fa61c`，ZIP sha256 `edafec589b8dc006823b73b08e1eada9c48e115400c9a536ae199bf5fed8d33e`）+ force-stop QQ，待用户从桌面打开验收。

- 17:30 公众号图标按参考图重绘（用户提供 `/sdcard/gzh.jpg`，已 pull 到 `/tmp/gzh.jpg`）：PIL 取样参考图蓝色主色精确为 `#0088FE`（QQ 品牌蓝），结构为纯蓝圆底 + 白色圆角方页 + 两条长短蓝色横线（几何比例从像素实测换算）。新增共享组件 `ui/component/PublicAccountAvatar.kt`（纯 Canvas，Material/Miuix 通用），在 `ChatAvatar` 里 `avatarIcon == "public_account"` 短路绘制（不触网解码头像）；`QqBridge.mapRecentContact` 对 `chatType == 30` 设 `avatarPath=null` 和 `avatarIcon="public_account"`。`compileDebugKotlin`（12s）与 `package_zygisk.py` 通过；已 `pm install -r` + 原子替换 Zygisk payload + force-stop QQ（APK sha256 `ff3c865fdd7f0ab3576304b1d6ec1e0e00e76bc58440464fe10f77fd907c150b`，ZIP sha256 `cb01fc3d43b32014fe0e06740000c82f0d66ccbd6e41d1bcdc3a7ed1c7b16a62`），待用户从桌面打开验收。

## 未提交新功能：设置「支持戳一戳」（2027-01-01 19:23，已装机待用户验收）

> 当前本地工作区版本 `versionCode 42 / versionName 1.2.3`（GitHub 上 v1.2.3 已发布，本改动未 commit）。已 `pm install -r` + 原子替换 Zygisk `payload`/`zygisk`/`module.prop` + force-stop QQ。测试机 `7d047e79` Zygisk-only。

### 需求与交互逻辑
- 设置项：「我的 → 设置」→「支持戳一戳」（`enable_poke_avatar` 存 `prefs`，**默认 false**；Material `SegmentedSwitchItem` 与 Miuix `CardItem`+`SwitchPreference` 同步）。
- 点击聊天页对方消息头像：
  - 开关关闭（或 DataLine 设备会话 / 系统消息 / `senderUid` 空）：直接打开用户资料页（不变）。
  - 开关开启：第一次点击取消上一个未完成的延迟任务并启动 **500ms** 协程 `delay(500L)` 后才 `navigator.push(Route.ContactDetail(...))` 打开资料页；在这 500ms 内**再次点击同一个发送者（`senderUid`）的头像**，取消延迟任务（不再打开资料页）并对该用户发送**私聊戳一戳**（`"tim_1_$senderUid"`），Toast 提示「已戳一戳」/「戳一戳发送失败」。离开聊天页 `DisposableEffect` 自动取消未触发任务；连续两次戳同一人的最小间隔保护 1200ms。

### 技术实现（NT 内核消息直发，不依赖原生 AIOContext）
- DEX 定案依据（QQ 9.2.55 `/tmp/qq-dex`，用修正宽度后的 `/tmp/dexutil.py` 核对）：
  - `AIOMsgPokeProcessor.n` 与 `PokeSendHelperImpl.sendPokeMsg`：戳一戳 `MsgElement.elementType = 6`（`ELEMENT_TYPE_FACE`），内嵌 `FaceElement` 的 `faceType = 5`（普通小黄脸为 1/2），带 `pokeType`（默认取 1）与 `pokeStrength`（默认 -1）。走 QQ 原生 AIO EventBus 需要 `AIOContext`，故绕过 AIO 直接发内核 `sendMsg`。
- 新增代码：
  - `QqBridge.sendPokeToUser(targetUid, targetUin)`（紧邻 `sendPlusOne` 上方）：确保 `ensureKernelContact("tim_1_$targetUid", ChatMeta(chatType=1, ...))` 写入 `contacts`；构造 `FaceElement`（`setFaceType(5)`、`setFaceText("[戳一戳]")`、`setPokeType(Integer(1))`、`setPokeStrength(Integer(-1))`）放入 `newMsgElement(cl, ELEMENT_TYPE_FACE)` 的 `faceElement`；复用既有 `sendElements(privateChatId, arrayListOf(element))`（内部走 `IKernelMsgService.sendMsg` + `IOperateCallback`）。日志 TAG `ModernQQ`，关键字 `sendPokeToUser:`。
  - `AppDataSources.MessageSource` 新增 `fun sendPoke(targetUid: String, targetUin: Long): Boolean = false`；`QqMessageSource` override 调 `QqBridge.sendPokeToUser`。
  - 设置链路 8 文件：`SettingsRepository` / `SettingsRepositoryImpl` / `SettingsUiState` / `ui/viewmodel/SettingsViewModel` / `SettingsScreen` / `SettingsMaterial` / `SettingsMiuix` / `strings_settings.xml` + `strings.xml`（`chat_poke_sent` / `chat_poke_failed`）+ `ChatDetailScreen.kt`（`enablePokeAvatar` ON_RESUME 重读、`pendingPokeAvatarJob` / `pendingPokeAvatarUid` / `lastPokeAt` 与 `onAvatarClick` 分支）。

### 构建与部署验证
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 25s`（首次因 `message.senderUin` 是 `String` 报类型不匹配，`.toLongOrNull() ?: 0L` 后通过）。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；APK sha256 `5d5111bd64aa99a348396b5383958b811ac4581e34a411fdcbb7ff4976f097d2`；ZIP sha256 `0e5f5f1ddfb651a729a57f67137b2e71c40fd5123e1e65dd9908111d12696faf`（`ModernQQ-v1.2.3-zygisk.zip`）。
- 装机：`pm install -r` `Success` + Zygisk 三件套原子替换 + `module.prop` 同步 + `am force-stop com.tencent.mobileqq`。按规则未模拟点击，待用户从桌面打开 QQ 开启开关并点按头像验收（真机观察内核回执与私聊气泡是否为正常戳一戳卡片；若 `sendElements` 返回 false 或 QQ 端拒收 `pokeStrength=-1`，查 logcat `sendPokeToUser` 并把 `pokeStrength` 改为 `0` 重试）。

## 最新发布：v1.2.3（versionCode 42，2027-01-01 19:03）

- 发布提交：`release: v1.2.3 (versionCode 42)`（`bfb226b`），tag `42-1.2.3` 已 push 到 `HaperWu/ModernQQ`。
- GitHub Release：https://github.com/HaperWu/ModernQQ/releases/tag/42-1.2.3
- 资产与 sha256（已与 GitHub API `digest` 校验一致）：
  - `ModernQQ-v1.2.3.apk`（4,952,945 B）：`4566678392c9db23968fa09df30cde25a1df47e32ca8374b05faca15efb64afc`
  - `ModernQQ-v1.2.3-zygisk.zip`（9,477,289 B，内含 `module.prop` `version=v1.2.3` / `versionCode=42`）：`dda6a65d5c8be128bcf00bc64dfccef09ba278daec74045fc9f5fb779169a3d9`
- 内容（相对 v1.2.2 `068067f` 仅以下两项新功能）：
  1. 图片查看器顶栏新增「转发」（复用 `Route.Forward` 选人转发页）与「编辑（QQ 原生图片编辑器 `IAELaunchEditPic`）」（Material / Miuix 同步）；桥接 `startImageEdit` 增加 `autoSendWhenUnhandled` 参数，查看器传 `false` 时未投递结果只保留 `LiveEvents` 暂存绝不自动发送，返回 `ChatDetailScreen` 后进输入框预览条由用户确认发送。
  2. 设置新增「拍照后自动删除照片」开关（默认 `true`，Material / Miuix 同步），`ChatDetailScreen` 拍照回调 `deleteSource` 改为读取 `SettingsRepositoryImpl().autoDeleteCameraPhoto`。
- 验证命令与结果：
  - `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 14s`。
  - `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；`dexdump` 校验 `Lio/github/libxposed/api/` 类数 = `0`。
  - 发布包同时已 `pm install -r` 并部署到测试机 `7d047e79` 的 Zygisk 模块目录。

## 未提交修复：订阅号文件夹打开原生页上一版未生效的原因与修正（2027-01-01 16:33）

- 根因（已用代码核对与 logcat 证实）：
  1. 上一版把 `if (icon == "qsubscribe")` 放在 `openNativeService` 的 `val url = when (icon) { ... else -> return false }` **之后**，`"qsubscribe"` 不在 `url` 表里，提前 `return false`，后面分支是**死代码**，导致 `ChatPager` 的 `handled=false` 回退进了 `ChatDetail("tim_30_0")`（logcat 16:26:03 `ime: chat detail keyed chat=tim_30_0` 证实）。
  2. `mqqapi://qsubscribe` 裸根路径在 QQ 9.2.55 的 JumpParser 中未确认有效处理器（DEX 中有效的是 `mqqapi://qsubscribe/opendetail?...uin=` 与 `openhomepage?...uid=`，均针对单个公众号而非文件夹）。manifest 中已注册原生聚合流 Activity：`com.tencent.biz.pubaccount.subscript.SubscriptFeedsActivity`。
- 本次改动（仅 `QqBridge.kt`）：
  - 把 `if (icon == "qsubscribe") return openNativeQsubscribeFeeds()` 提到 `openNativeService` 开头（与 `wallet`/`more` 并列），删掉死代码。
  - 新增 `openNativeQsubscribeFeeds()`：优先直启 manifest 注册的 `com.tencent.biz.pubaccount.subscript.SubscriptFeedsActivity`（成功打 `openNativeQsubscribeFeeds: launched SubscriptFeedsActivity via=...`），失败兜底 `mqqapi://app/action?...cmp=com.tencent.biz.pubaccount.subscript.SubscriptFeedsActivity`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL 12s；`python3 tools/package_zygisk.py` → 成功（APK sha256 `07712a13e3e9cbf8197ff8b0e16ed41775a68e9421e3616a9095b8e294d3b85a`，ZIP sha256 `854ef5487623c26f8883b7f75b480a2165895a9157142b0ea6462148a227ed51`）。
- **部署状态：已装机（16:34）**。设备重连后已执行 `pm install -r`（Success，versionCode=40 / versionName=1.2.1）+ `.old3` 原子替换 `payload/` 与 `zygisk/` + `am force-stop com.tencent.mobileqq`。SHA256 核对一致（APK `07712a13...`、ZIP `854ef548...`）。注意：重装后 `/data/adb/modules/zygisk_lsposed/disable` 不存在（LSPosed 处于启用态），与 Zygisk 共存时由后端抢占机制保证只有一个后端生效。待用户从桌面点开 QQ 点订阅号文件夹验收。长按键标已读跳过 `tim_30_` 在上一版已生效（logcat 有 `setChatUnread skip subscribe folder chatId=tim_30_0`）。

## 未提交修复：腾讯会议恢复原跳转、腾讯文档/微云小程序主线程直启、订阅号聚合项进原生页（2027-01-01 16:22）

> 用户反馈（m05478「原本腾讯会议是正常跳转到小程序」及上一轮反馈）：腾讯会议跳成了网页、腾讯文档/微云小程序直启失败后也进了网页；订阅号文件夹聚合项（`tim_30_0`，chatType=30，`getIsFolder()=true`）点击进聊天页崩溃，长按标已读也崩溃。

### 改动
1. `QqBridge.openNativeService`：
   - `meeting` 恢复原 `mqqapi://miniapp/open?_atype=0&_mappid=wx33fd6cdc62520063&_mvid=&_miniapptype=2&_vt=3&via=modernqq`（QQ `JumpActivity` 原路由，与「服务」组原始一致），失败回退 `meeting.tencent.com`。
   - `doc`（appId `1108338344`）与 `cloud`（appId `1107999468`）仍走小程序直启 `openMiniAppService`，但改为 `Handler(Looper.getMainLooper()).post` 主线程执行 `MiniSDK.startMiniApp(Activity, appId, 1001, null, "release", LaunchParam(), ResultReceiver(mainHandler))`（之前直接在工作线程调用并在 `MiniFragmentLauncher.startTranslucent` 抛无 message 的 `InvocationTargetException`）；失败打印完整 cause 堆栈，再回退 Tier 2 `IMiniAppService.startMiniApp` 打开 QQ 官方小程序短链 `https://m.q.qq.com/a/p/$appId`，最后才回退 H5。
2. 订阅号聚合项 `chatType == 30`（如 `tim_30_0`）：
   - `ChatPager.kt`（Material/Miuix 共用入口）`onOpenChat` 中新增 `chatId.startsWith("tim_30_") -> host?.openNativeService("qsubscribe") == true`，`QqBridge` 对 `icon == "qsubscribe"` 走 `openNativeServiceJumpUrl("mqqapi://qsubscribe")`（QQ 原生 JumpParser 注册 schema，与原生点击一致）打开订阅号列表原生页；失败保留原聊天页兜底。
   - `QqBridge.setChatUnread` 对 `chatId.startsWith("tim_30_")` 直接打日志并返回 `false`，不再抛给 UI。

### 验证
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 11s`；`python3 tools/package_zygisk.py` → 成功（ZIP sha256 `159e2109e5dff86477adff2bff8fb28bdda97924552e98a7954895b51f31f195`，APK sha256 `7f8b9043019b717e0dbeb61a8a515be77e9e594b2cefeb23ef6bb7e426b3be27`）。
- 已 `pm install -r`（Success）并通过 `.old` + `mv` 原子替换 Zygisk `payload/` 与 `zygisk/`，随后 `am force-stop com.tencent.mobileqq`。请用户从桌面打开 QQ 点按验收这 3 项；若腾讯文档/微云仍失败，logcat `service: miniapp MiniSDK failed` 会带完整异常栈可直接定位。

## 未提交功能：群公告列表页支持下拉刷新（2027-01-01 14:05，待用户点按验收）

- **范围**：群公告列表页（`Route.ChatNotice` → `ChatNoticeScreen` + `ChatNoticeMaterial.kt` + `ChatNoticeMiuix.kt`），两套 UI 同步加下拉刷新。
- **数据链路**：
  - `AppDataSources.kt` 的 `ChatSource` 新增默认方法 `refreshGroupNotices(chatId)`（默认委托 `loadGroupNotices`，其它实现不受影响）；`QqBridge` 新增 `refreshGroupNoticesNow(chatId)`，在 IO 线程同步执行完整公告慢路径 `refreshGroupNoticesBlocking`（H5 CGI / 0x852_48 SSO / hook 捕获 / 本地 DB），写入 `groupNoticeCache` 覆盖 5 分钟 TTL 旧缓存，并在 `ChatDataSource` 适配器 override。
  - `ChatNoticeScreen` 新增 `isPullRefreshing` 与 `onPullRefresh`：下拉时 `Dispatchers.IO` 调 `refreshGroupNotices`，`withTimeoutOrNull(25_000L)` 兜底避免转圈卡死；拿到最新列表直接替换 `notices`，结束后收起下拉动画并触发一次缓存重读同步群名与发布权限（此时 `loadGroupNotices` 读到的已是刚更新的缓存，不会回退成旧列表）。独立 App（无数据源）退化为 bump `refreshTick`。
- **UI 实现**：
  - Material：外层包 M3 `PullToRefreshBox`（带 `PullToRefreshDefaults.LoadingIndicator`），`innerPadding` 移到 `PullToRefreshBox`。
  - Miuix：外层包 Miuix `PullToRefresh`（复用消息页同款 `chat_refresh_pulling/release/refreshing/complete` 四段文案），按 `miuix-components` 技能参考用 **Topology A**（传 `topAppBarScrollBehavior = scrollBehavior` 与 `contentPadding = PaddingValues(top = innerPadding.calculateTopPadding())`，内部 `LazyColumn` 移除重复的 `nestedScroll(scrollBehavior.nestedScrollConnection)`，避免双重挂载）。
- **构建与装机**：
  - `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 13s`（首次编译即通过）。
  - `python3 tools/package_zygisk.py` → 成功（`assembleRelease` 内含）。
  - 测试机 `7d047e79`：`pm install -r` 成功 + `ksud module install` 暂存 + 原子 `mv` 替换当前 `payload/{modernqq.apk,classes.dex}`（未动 `.so`，不重启手机）+ `am force-stop com.tencent.mobileqq`。未 bump 版本、未 git commit。
  - **待用户验收**：从桌面点开 QQ → 群聊详情 → 群公告 → 顶部下拉（非模拟点击，由用户手势验收）：出现加载动画，转完公告列表为最新远端数据。

## 未提交修复：设管理员成功后未同步显示（2027-01-01 13:45，待用户点按验收）

- **现象与取证**：用户在群 `1136847965` 把成员 `569146273`（`u_ZMgijubPO7KsigerDPkUUg`）设为管理员。设备日志显示：
  - `13:32:05.110 groupManage: setAdmin start ...` → `13:32:05.252 rsp code=0 msg=success ok=true`（内核/服务端**已成功**）；
  - 但之后没有任何 `chatInfo: invalidate cache` 日志，且 `13:32:26` 之后多次 `userProfile ... myRole=OWNER`（`targetMember.isAdmin` 仍是旧值）。
- **两个叠加根因**：
  1. **UI 弹层协程随关闭被取消**：`MemberActionsSheetMaterial` / `MemberActionsDialogMiuix` 里 `onClick` 先 `onDismiss()` 再 `perform { ... }`，`perform` 用的是弹层自己的 `rememberCoroutineScope()`。`onDismiss` 立即销毁弹层组合并取消 Job；IO 上的 `setGroupMemberAdmin` 跑完了，回到主线程 `withContext` 恢复时抛取消异常，后面的 Toast 与 `onSuccess()` 全被跳过。调用方在用户资料页（`ContactDetailMaterial` / `ContactDetailMiuix`）传 `onRefresh = onProfileRefresh` 因此从没执行。
  2. **成员缓存未失效**：`invalidateChatInfoCache` 原先只删 `chatInfoCache`，而群成员列表 `loadGroupChatInfo` 实际读 `groupMembersFast`（`groupMembersCache`，**5 分钟 TTL**）；`setGroupMemberAdmin` 成功后本身也不更新/失效成员缓存。
- **改动**（Material/Miuix 同步）：
  - `ChatMembersMaterial.kt` / `ChatMembersMiuix.kt`：`MemberActionsSheetMaterial` / `MemberActionsDialogMiuix` 新增 `actionScope: CoroutineScope` 参数，`perform` 改用 `actionScope.performGroupManageAction`（UI 动画仍用弹层本地 scope）。
  - `ContactDetailMaterial.kt` / `ContactDetailMiuix.kt`：调用处传 `actionScope = scope`（页面级 `rememberCoroutineScope()`，弹层关闭不会取消它）。
  - `QqBridge.kt`：`invalidateChatInfoCache` 同时触发 `scheduleGroupMembersRefresh(groupCode)` 重拉成员；`setGroupMemberAdmin` 内核/兜底成功后调 `onGroupAdminChangedLocally` 立即乐观更新 `groupMembersCache` 里该成员的 `isAdmin` 并重新排序、清 `chatInfoCache`、800ms 后补拉一次内核列表，并发出 `DataUpdate(MEMBERS)`。
- **构建与装机**：
  - `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 12s`。
  - `python3 tools/package_zygisk.py` → 成功（本地 release APK 4,925,481 B，Zygisk zip sha256 `4917f6eaebbc9c2eaed6cd19bfdd34ab08922780fc5ea8cd85d5e2b9723eb9e6`；本地未 bump 版本号，versionCode 仍为 39 / versionName 1.2.0）。
  - 测试机 `7d047e79`：`pm install -r` + `ksud module install`（已暂存到重启）+ 对当前生效 `/data/adb/modules/modernqq_zygisk/payload/{modernqq.apk,classes.dex}` 用 `mv` **原子换 inode** 热替换（未触碰 mmap 中的 `zygisk/arm64-v8a.so`，无需重启手机），随后 `am force-stop com.tencent.mobileqq` 确认进程为空。
  - **待用户验收**：按规则 10 不代开 QQ，请用户从桌面点开 QQ → 进群 `1136847965` → 查看成员列表/资料页 `569146273` 是否已显示「管理员」徽标；若之前已设成功则现在会直接显示，再次设置/取消管理员也应即时生效并弹 Toast。未 git commit/push。

- 13:47 追加小修（未提交）：应用户「管理员徽标改为青色」，将气泡发送者管理员徽标（`SenderRoleBadgeMaterial` / `SenderRoleBadgeMiuix`）底色由 `secondaryContainer` 改为青色 `#FF0097A7`（Cyan 600）、文字白色（群主保留主题色）；成员列表右侧管理员标签文字也由 `primary` 改为 `#FF0097A7`（`ChatMembersMaterial.kt` / `ChatMembersMiuix.kt`，群主仍为主题色）。已 `compileDebugKotlin`（BUILD SUCCESSFUL in 6s）与 `package_zygisk.py` 通过，并同样 `pm install -r` + `ksud` 暂存 + 原子替换 payload + `force-stop` QQ（APK sha256 `9f7bde91e4817ce090b8d5a2fab7e6f4c6f0ec7778571cd669678a6cb95a4818`），待用户从桌面打开 QQ 验收管理员徽标与颜色。
- 13:58 徽标参考色调整（未提交）：按用户提供的 QQ 原生徽标参考图 `/tmp/gr.jpg`（群主）与 `/tmp/gm.jpg`（管理员）取样，气泡徽标改为精确参考底色——**群主 `#FFC62E` 金黄、管理员 `#4FD6C8` 青绿，均白字**（`SenderRoleBadgeMaterial` / `SenderRoleBadgeMiuix`）；成员列表纯文字标签因白底可读性用同色系加深色 `#D99800` / `#2EB5A8`。`compileDebugKotlin`（5s 成功）与 `package_zygisk.py`（ZIP sha256 `88631d1bad7e07bdc980f9eb7b5d986c273dbbba7df900f809cb726b764deb3f`）通过；已 `pm install -r` + `ksud` 暂存 + 原子替换 payload + `force-stop` QQ（APK sha256 `707f58cf992627624bb3166d72423832ce4c14b3b27beb9e8d40b1293e840dab`），待用户从桌面打开 QQ 验收。

## 第三轮 Open issues 整理（v1.2.0 发布后，2027-01-01 13:28）

本轮只整理 GitHub 上 14 个 open issue 的标题、标签、互相关联与口径；对已经追问且报告者未回复的 issue **不重复刷评论**。全部操作经 `gh` 返回 URL 成功，未执行 git commit/push。

- **#2**（`bug` + `needs-verification`）：原先只有标签、无维护者文字说明，补上维护者评论：说明三方 ARK 卡片跳转与左右滑已在 v1.1.3/v1.2.0 实现，图片左右滑与 #7 第 2 项为同一项（串页衍生问题归 #17 w13），楼内「莫名通知」归 #1。
- **#5**：标题改为 `[Feature] 群成员等级、头衔与铭牌显示`，标签 `enhancement`（去掉 `needs-info`）。评论收束范围：Zygisk 已随 v1.1.5 发布；群管（踢人/禁言/设管理员/群名片/全员禁言/群名/公告）大部分已实现（部分受宿主降级限制）；返回敏感子项归 #6；剩余未实现仅群等级/头衔/铭牌（代码中 `ChatMember` 无 level/title 字段，气泡只有群主/管理员徽标）。
- **#8**（QQ 农场入口）：补 `needs-info`（现 `enhancement` + `needs-info`），标签口径与 #10 一致；通知重复早已归 #1，农场入口未实现、报告者未回复入口位置追问，不发新评论。
- **#9**（支持戳一戳）：去掉 `needs-info`（现 `enhancement`）。报告者 12-31 已补齐全部细节（双击头像戳一戳、QQ 9.2.55、双 UI、文案随原生）但维护者未回。已发确认评论记录需求；代码核查确认目前只有单击头像进资料页和气泡 `+1` 复读，无双击头像手势与 GroupNudge 桥接，属未实现新功能。
- **#18 / #19 更正评论**：核对 #13 原文与实际提交 `1198ce6` 后发现发版时手写的 #18/#19 评论把编号对应的文字写偏了（代码本身改的是对的！），已各发一条更正说明：
  - #18：`H3` = 频道（chatType=16）免打扰弹通知（`resolveGuildNotifyMute`）；`H10` = 断网标为已读失败仍清通知（`ReplyReceiver` 仅 `ok==true` 清）；`H-03` = 非会话推送变私聊样式（过滤非 1/2 chatType）。先前评论写的待机替换/正文重发属同版本额外增强。
  - #19：`w2` = Miuix 联系人搜索无结果；`w8` = 非联系人入口无备注；`w10` = 群助手在原生查看后消失。
- **#13**（`bug` + `tracking`）：发布「维护者第三轮索引整理」表格，列全 17 项原编号 + 频道入口 → 子 issue 映射与状态（w6 归 #1、频道入口为有意调整非 bug、其余归 #16–#19 或外部关联 #1/#2/#7/#15/#6/#5/#9/#8/#10）。
- **未动的 open issue**（避免重复催促刷屏）：#1（通知重复/图标等，`needs-verification`，#8 与 #13 w6 归口处）、#6（返回直退，`needs-info`，#5 返回敏感已并入）、#7（超长图/左右滑/画廊，`needs-verification`）、#10（QQ 空间/半屏选图，`needs-info`）、#15（iOS-like 崩溃，`needs-info` 等 native tombstone）、#16/#17（保持 v1.2.0 评论与 `needs-verification`）。全部保持 open，等报告者复测回复后再逐项关闭。
## 当前版本状态：v1.2.0（versionCode 39）已发布（2027-01-01）

- 本批已将此前未提交的 #15、#16–#19 修复及后续真机回归发现的通知修复（图片内嵌大图、原生 `id=517` 双通知、无头 `m3tim` 替代 `push_oplus` 裸通知）一并纳入 v1.2.0。
- 版本号：`app/build.gradle.kts` `versionCode = 39` / `versionName = "1.2.0"`；`app/src/main/resources/META-INF/xposed/module.prop` 同步 `version=1.2.0` / `versionCode=39`。
- 关键架构决策已追加到 `DECISIONS.md` 决策 10（通知刷新换 id、原生角标 channel 压制、`push_oplus` 替换策略）。
- 本批验证命令：
  - `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL`；
  - `python3 tools/package_zygisk.py`（内含 `:app:assembleRelease`）→ 成功；
  - release APK 4,922,325 B，sha256 `cc4304c560e8c830d37bcb64f31b67c4839e615f43522a3d0d9126d5b3c08972`；
  - Zygisk ZIP `ModernQQ-v1.2.0-zygisk.zip` 9,429,192 B，sha256 `448960b16f362e7e60b38e5e8e367374931463591f59141b10c660aafaa0e9cf`（内部 `module.prop` `version=v1.2.0` / `versionCode=39`）；
  - `dexdump` 检查 release APK `classes.dex` 中 `Lio/github/libxposed/api/` 类定义数 = `0`。

## 未提交修复：图片通知始终无图（imagePath 不回填）根因与修复（2027-01-01 12:10）

- **用户反馈与日志实证**：用户回复「没有」（图片通知没图）。统计 PID 8455 在 11:03–12:03 间的日志：`notify: post` 共 83 条，其中 7+ 条 `body=[图片]` 纯图片消息，但 `image=` 全部为非路径的 `-`（`post_with_image=0`）；即图片路径从未进入 `NotifyPreview`。
- **根因链**（`QqBridge.kt`）：
  1. 新到图片消息首次构建通知时本地未下载，`notifyPreview` 走 `resolvePicPart` 得到 `imagePath=null`（日志 `notify: pic unresolved source=null thumbs=null url=/download?...`），随后 `scheduleNotificationImageRefresh` 调 `requestPicThumb`（内核下载 120–400ms 后即 `richmedia complete ... err=0 downType=2` 成功）。
  2. 下载完成回调 `refreshPendingNotifyImagesForElement` → `refreshPostedNotificationImage` 原来只用 `recoverBuilder().setLargeIcon(bitmap)` 改大图，**从不写回 `notifyLines` 对应 `msgId` 行的 `imagePath`**，所以 `buildMessagingStyle` 的 `setMessageData`（29255–29259）永远拿不到路径；且 ColorOS 的 `MessagingStyle` 模板不显式展示 `largeIcon`；下一条文本消息再来重建时通知又被覆盖回纯文字。另外 `notifyImageRefreshedIds` 对同一 notifyId 永久去重，多图/后续图片无法再刷新。
  3. `maybePostMessageNotification` 的 `refreshOnly=true` 分支直接复用旧 `notifyLines` 列表不更新 `imagePath`（尽管 `appendNotifyLine` 本就支持按 `msgId` 更新行），且摘要文本会被旧图片覆盖。
- **本次改动**（仅 `QqBridge.kt`）：
  - 新增 `mergeNotifyImagePath(chatId, msgId, imagePath)`：按 `msgId` 更新 `notifyLines` 中尚无图的对应行，有变化才返回 true。
  - `refreshPostedNotificationImage`：移除永久去重集合和 `recoverBuilder` 方案，改为解析到 `imagePath` 后调用 `mergeNotifyImagePath` 写回行，再调 `maybePostMessageNotification(chatId, record, refreshOnly = true)` 原地重建通知（保留未读计数、不重发提示音），日志新增 `notify: image path merged ...`。
  - `maybePostMessageNotification`：`refreshOnly` 分支也先 `mergeNotifyImagePath`，且当行列表非空时用 `lines.last()` 生成最新 `summaryText`，避免历史图片下载完成时把摘要倒退回旧消息。
  - 加上前一节的 `notificationFileUri`（QQ `FileProvider7Helper` + `HostPaths.FILE_PROVIDER_AUTHORITIES` + `isNotifyUriReadable` + SystemUI 授权）一起生效。
- **构建与部署**：
  - `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 11s`。
  - `python3 tools/package_zygisk.py`（含 `assembleRelease`）→ `PKG_EXIT=0`，`dexdump` 查 `Lio/github/libxposed/api/` 类数 = `0`；最终 ZIP sha256 `d84293cf24fab9261ad5ef192a8bf0d13def6b8a601377c36ad850f5d78a5865`（size 9,429,411 B）。
  - `pm install -r` 模块 App + `ksud module install` + `reboot` 完成；重启后 QQ 主进程 PID 8721、`:MSF` 9342、另一子进程 10154 均 `loader backend claimed: zygisk-lsplant`，无 FATAL。

## 未提交修复：QQ 不在后台时 OPPO Push 无图/不能快捷回复（2027-01-01 12:45）

### 13:01 双通知修复追加
- 用户反馈「现在通知栏有两个 QQ 通知」：`dumpsys` 证实同群同时存在 QQ 原生 `id=517`（`channel=CHANNEL_ID_SHOW_BADGE`）与模块 `m3tim` 通知。
- 根因 1：QQ NT 推送原生通知 `id=517` 的 `category` 为 `null`，且 `title` 带 `「(7条新消息)」` 后缀，导致 `isNativeChatNotification` 和 `nativeNotificationMatchesChat` 双双漏判，`NativeNotifyHook` 直接放行、`cancelNativeChatNotifications` 也不清它。
- 根因 2：`notifyChatInfo` 在 `recentChatsCache`/`chatMeta` 未就绪时把回退名「新消息」写进 30s 缓存，导致模块通知标题一直是 `「新消息：xxx」` 且 nativeTitle 弱匹配对不上。
- 修复（均在 `QqBridge.kt`）：剥掉标题尾部 `（\s*\(\d+条新消息\)$）` 后缀后再匹配；`CHANNEL_ID_SHOW_BADGE/HIDE_BADGE` 不受 `CATEGORY_MESSAGE` 限制（仍排除 summary/promo/recommendation/call 及模块自身通知）；全量清扫无条件清理非摘要的这两个原生聊天 channel；`notifyChatInfo` 不缓存回退名「新消息」，并在无头冷启动缓存为空时 20s 节流异步触发 `loadRecentChats()` 清缓存。
- 真机验证（13:06，已 `ksud module install` + `reboot` 装机，新 APK 4,922,321 B / ZIP sha256 `4c4b49b235e941df8abbb3f51af943b8640c5245a4222bdcd080efa86df211cd`）：
  - 无头冷启动（不开 UI，焦点留在桌面）后群消息自然到达：首条 `title=新消息` → 90ms 后 `loadRecentChats` 填充 → 第二条即恢复 `title=PenOSCrack 交流群`；
  - 日志出现 `notify: held native handled by module id=517`，QQ 原生 `id=517` 被 4s 暂存后丢弃，不再落到通知栏。

### 根因（真机取证）
- OPPO 的离线推送由 ColorOS 的 `com.heytap.mcs` 系统进程**直接以 QQ 包名发布**，channel = `push_oplus_category_important`（`opPkg=android` / `uid=10370`），完全绕过 QQ 进程里的 `NotificationManager.notify` hook。
- 用 `aapt2` 和 MCS 数据库取证：腾讯推给 OPPO Push 的服务端载荷里 `logo` 全为 `null`、无图片 URL，`extras` 只有 `title`/`text`（如 `冰岛未语: [图片]`）、加密点击参数，**本身不含图片也不含内联回复**。
- 只要用户没打开 QQ 主进程，屏幕通知栏就只有这种 `push_oplus` 裸通知（无图片、无快捷回复）。
- 但 QQ 的 `AuthenticationService`（`com.tencent.mobileqq.contactsync.authenticator.AuthenticationService`，exported 且无权限要求）可以在**不弹任何 Activity**的情况下把 QQ 主进程无头拉起；模块已有的 `PushWarmupHook` 会在 `Application.onCreate` 后无 UI 预热内核监听（`push: background listener ready (no ui)`），随后 QQ 自己拉取离线消息、模块发出带图 + `回复`/`标为已读` 的 `m3tim` 通知。

### 改动
1. `QqBridge.cancelNativeChatNotifications`（`QqBridge.kt`）：全量清理（`onlyChatId == null` 且接管开启）时额外识别并取消 OPush 裸消息通知（`channel.startsWith("push_oplus")` 或 `extras` 含 `opushMsgTime`，排除 `GROUP_SUMMARY`）。`m3tim` 每次 `notify` 后及 +1.5s 延迟本就会调该清理。
2. `PushWarmupHook.kt`：无头预热就绪（`ready`）后立即调用 `QqBridge.cleanupNativeChatNotifications()`，并延迟 +1.5s、+7.5s 各补清一次（清理唤醒期间先到达的 OPush 裸通知）；`isNotificationTakeoverEnabled()` 关闭时不清理（保留系统默认推送行为）。

### 构建与真机验证
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 11s`；`python3 tools/package_zygisk.py` → 成功（ZIP 9,430,354 B，sha256 `bd35dc83b0703dfb2707f02051af6731fe8fb9f44b994519f0de2df87f39ad5b`）。
- 部署：`pm install -r` + `ksud module install` + `reboot`（12:44 装机）。
- 无头冷启动验证（非模拟点击）：`am force-stop com.tencent.mobileqq`（确认 PID 为空）→ 仅 `am startservice -f 32 -n com.tencent.mobileqq/.contactsync.authenticator.AuthenticationService` → 20 秒后：
  - `mCurrentFocus` 仍为桌面 `com.android.launcher.Launcher`（无任何界面弹出）；
  - QQ 主进程 PID 10495 存活，日志 `loader backend claimed: zygisk-lsplant`、`push: kernel msg listener registered`、`push: background listener ready (no ui)`。
- `dumpsys activity broadcasts` 确认无头主进程内 `ReplyReceiver` 动态广播已注册（action `io.github.haperwu.modernqq.action.REPLY` / `.MARK_READ`，scheme `modernqq` authority `reply`），模块通知的回复 PendingIntent 带 `FLAG_MUTABLE` + 显式包名。
- 12:53 后续观察：无头预热后 QQ 主进程在后台持续存活（未打开任何界面）；7.5 分钟观察窗内群无新 OPush 离线推送（`OPUSH_LEFT=0`，通知栏中现存 1 条 `m3tim` 且 `actions=2`）。新加的 `cancel opush chat` 等待真实 OPush 冷推送时自然触发（用户可划掉 QQ 后台卡片后让群友发一张图验收）。
- 边界说明：若用户在系统设置里「强行停止」QQ（`stopped=true`），Android 会禁止 OPPO Push/服务拉起 QQ，离线推送本就无法由 QQ 处理；正常划掉卡片（非强行停止）时走 OPPO Push → MCS → QQ 服务/预热流程。

## 未提交修复：通知图片 URI 的 TIM 遗留 FileProvider 硬编码（2027-01-01 10:58）

- **过夜证据**：测试机连续 8h14m 未重启，QQ PID 9894（02:37 启动）存活无 FATAL，`logcat -b crash` 为 0；但主 logcat 出现 **50 次** `notify: image uri failed: IllegalArgumentException Couldn't find meta-data for provider with authority com.tencent.tim.fileprovider`（真实图片消息通知触发）。
- **根因**：`QqBridge.notificationFileUri` 硬编码 TIM 的 `"com.tencent.tim.fileprovider"`（QQ manifest 不存在，违反规则 14 收口到 `HostPaths`）；导致图片消息通知的 `MessagingStyle.setData` 附件 URI 全部生成失败，通知缩略图缺图。除 class/activity 反射名外，源码已无其它硬编码宿主 FileProvider authority。
- **改动**（仅 `QqBridge.kt`）：`notificationFileUri` 改为先用宿主 `FileProvider7Helper.getUriForFile`，再按 `HostPaths.FILE_PROVIDER_AUTHORITIES` 回退；新增 `isNotifyUriReadable`（`contentResolver.openInputStream` 本进程验证）与 `grantNotifyUriToSystemUi`（显式授权 `com.android.systemui` 读权限）；首成功时输出一次日志 `notify: image uri ready via ...`。
- **装机后验证（10:58–11:02）**：重启后 Zygisk 正常注入（主进程 PID 8455、`:MSF` 9589），无 FATAL；收到 13 条真实群文本消息通知（`image=-`），`image uri failed` 与 `FileProvider uri failed` 计数为 0。`notificationFileUri` 仅当 `notifyLines` 历史行含 `imagePath` 时调用（29255 行），重启后内存历史已清空，这 3 分钟内群里尚无新图片消息，因此 `notify: image uri ready via ...` 分支仍需下一条真实图片消息（或用户在聊天页收到/点开图片消息）触发确认，截图 `/tmp/notifyuri-smoke.png`。
- **构建/部署**：`compileDebugKotlin`（BUILD SUCCESSFUL 13s）与 `python3 tools/package_zygisk.py`（内部 `assembleRelease` BUILD SUCCESSFUL）通过；APK sha256 `d3290137c2b1326b00695de91ed9737e20f482dc83d5d574ed700ca134ac2136` 后一次最终 ZIP 为 `f963d197cfa39f8dd17c77eabf32700e1c3d42e0f4748de7a92408a0a043e44f`。装机方式：`su -c 'pm install -r ...'` + `ksud module install ...` + `reboot`（未直接热覆盖 modules 目录）。

- **12:22 最终验收通过**（自然到达的真实群消息，未模拟点击）：WhiteGX 发的图片首帧 `image=-`（id `-2076424152`）→ 17ms 后 `notify: image path merged` → 280ms 后 `notify: image uri ready via FileProvider7Helper` → `refreshOnly` 换新 id `-2076424151` 重发并 cancel 旧 id。`dumpsys notification` 确认新 id 的 `actions` 含 `[0] "回复"` 与 `[1] "标为已读"`、`android.largeIcon` 存在、消息 Bundle 带 `uri=content://com.tencent.mobileqq.fileprovider/...` 与 `type=image/*`。通知栏截图 `/tmp/notify-image-shade-final.png`：图片大图直接内嵌显示、发送者头像正常、底部「浮窗回复」「回复」「标为已读」三个按钮齐全（截图后已 `cmd statusbar collapse` 收起通知栏）。

## 未提交修复：issue #15（iOS-like 崩溃自救与撤回通道，2027-01-01 02:36，已装机验证）

> 与 #16–#19 同批在本地工作区，**未 commit / 未 push**，versionCode 38 / versionName 1.1.5。测试机 `7d047e79` 当前 **Zygisk-only**（经 `ksud module install` + `reboot` 更新到含 #15 的最终包，LSPosed 带 `disable` 标记），模块 App 已装最新 release APK。

### 根因与范围核实
- 「iOS-like 外观」指 Miuix 悬浮底栏 `floating_navigation_bar_style == 2`（`enable_floating_bottom_bar=true` 时走 `FloatingBottomBar` 多层 backdrop + AGSL `Lens` shader），不是独立 `UiMode`；`ui_mode` 只有 `miuix`/`material`。开启后写进 QQ 的 `modernqq_host.xml`（本地优先于模块远端），所以只清模块 App 数据无效、只能清整个 QQ 数据。
- `pager_interception_mode == 2` 不是风险源：miuix `PagerInterceptionMode` 枚举只有 `Native(0)`/`CrossAxis(1)`，`MainActivity.kt` 会把 2 回退为 `Native`。
- reporter 原始崩溃栈尚未提供（#15 保留 `needs-info` 标签等 reporter 提供具体 native 堆栈以根治 shader/渲染问题）；本批交付的是完整的防锁死/自愈/撤回通道，避免再次被迫清空 QQ 数据。

### 改动文件与内容
1. `app/src/main/java/io/github/haperwu/modernqq/data/repository/UiAppearanceRecovery.kt`：
   - **手动恢复标记**：`<cacheDir>/modernqq_safe_ui.flag`（宿主下即 `/data/user/0/com.tencent.mobileqq/cache/modernqq_safe_ui.flag`），触发后同步 `.commit()` 回滚为 `floating_navigation_bar_style=0`、`pager_interception_mode=0`、`enable_floating_bottom_bar_blur=false`，写恢复报告 `<cacheDir>/modernqq_recovery_report.txt` 并删除 flag。
   - **防重入 StackOverflow 修复**：`fallbackLatched = true` 与删除 flag 移到 `prefs.edit()...commit()` **之前**（否则 `HostSettingsPrefs.commit()` 同步回调 listener 重读 getter 会无限递归）。
   - **崩溃循环自动回滚**：存活确认窗口 `60s`，有效时间窗 `120s`，连续 2 次未确认存活即在下次启动自动回滚。
   - **setter 即时 arm**：新增 `onRiskySettingEdited(context, prefs)`，`isRisky` 只看 `barStyle == 2`；进程内开启 iOS-like 立即写入 `risky_active=true`（不依赖下次进程首次读 getter）。
   - **早期检查**：新增 `checkAndApplyEarly(context)`。
2. `app/src/main/java/io/github/haperwu/modernqq/data/repository/SettingsRepositoryImpl.kt`：
   - `pagerInterceptionMode` 与 `floatingNavigationBarStyle` setter 调 `onRiskySettingEdited`；`enableFloatingBottomBarBlur` getter 也走 `shouldUseSafeAppearance` 保护（避免回滚首帧残留 blur=true）。
3. `app/src/main/java/io/github/haperwu/modernqq/xposed/UiHost.kt`：
   - `AppEnvironment.init(moduleContext)` 后立即调用 `UiAppearanceRecovery.checkAndApplyEarly(moduleContext)`，在 ComposeView 首帧组合/draw 前完成回退。

### v1.2.0 发布与同步结果（13:21 完成）
- 提交与 tag：`1198ce6 release: v1.2.0 (versionCode 39)`，tag `39-1.2.0`，均已推送到 `HaperWu/ModernQQ`（`git push origin main` 与 `git push origin 39-1.2.0` 均成功）。
- 主仓 Release：https://github.com/HaperWu/ModernQQ/releases/tag/39-1.2.0 （`v1.2.0 (versionCode 39)`，非草稿、已设为 Latest）
  - `ModernQQ-v1.2.0.apk`：4,922,325 B，远端 digest `sha256:cc4304c560e8c830d37bcb64f31b67c4839e615f43522a3d0d9126d5b3c08972`（与本地一致）；
  - `ModernQQ-v1.2.0-zygisk.zip`：9,429,192 B，远端 digest `sha256:448960b16f362e7e60b38e5e8e367374931463591f59141b10c660aafaa0e9cf`（与本地一致）。
- LSPosed 镜像仓 `Xposed-Modules-Repo/io.github.haperwu.modernqq`：release `39-1.2.0`（`ModernQQ v1.2.0`）已自动同步，APK `ModernQQ-v1.2.0.apk` 4,922,325 B，digest `sha256:cc4304c560e8c830d37bcb64f31b67c4839e615f43522a3d0d9126d5b3c08972`（与本地一致；镜像 Zygisk zip 在主仓）。
- 测试机 `7d047e79`：已用 `pm install -r` + `ksud module install` + `reboot` 安装正式 v1.2.0 包；`versionCode=39` / `versionName=1.2.0`，QQ PID 6277 存活，日志 `loader backend claimed: zygisk-lsplant`、`onPackageReady com.tencent.mobileqq first=true`，Zygisk 模式运行正常。
- GitHub issues 已同步：#16–#19 各发修复明细评论并加 `needs-verification` 标签（保持 open 等报告者验证）；#15 发防锁死/自救说明并保留 `needs-info` 等 native tombstone；#13 发汇总回链评论。

### 验证命令与结果（均为非交互配置级测试，未模拟点击）
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL`；`python3 tools/package_zygisk.py` → 成功（ZIP sha256 `1f74e1d61f60fba34462dfd2d4d160ded689da87d05272e59c11461c64814d5d`）。
- 装机：`adb push app-release.apk` + `su -c 'pm install -r ...'`；Zygisk 更新：`ksud module install ModernQQ-v1.1.5-zygisk.zip` + `reboot`（注意：**不要直接 `cp` 热覆盖运行中的 `/data/adb/modules/modernqq_zygisk` 文件**，本次实测会导致 ZygiskSU `libzygisk.so` 在 `Zygote_nativeSpecializeAppProcess` 内 SIGSEGV，地址 `0x45060`；`ksud` + 重启后完全正常）。
- 手动 flag 验证（最终 APK）：在 QQ `cache/` 放 `modernqq_safe_ui.flag` 后重启 QQ，logcat 输出：
  `W ModernQQ: ui appearance recovery applied: manual recovery file /data/user/0/com.tencent.mobileqq/cache/modernqq_safe_ui.flag (bar 2->0, pager -1->0)`
  `modernqq_host.xml` 落盘 `style=0`/`pager=0`，flag 已删，报告文件写入 `before: style=2` → `after: style=0...`；截图 `/tmp/ioslike-recovery-test.png` UI 正常，无 FATAL。
- 崩溃计数回滚验证：预置 `fail_count=1`/`risky_active=true` 后下次启动自动回滚并写 `reason=consecutive risky appearance crashes (2)` 报告。测试后已恢复测试机原始 `modernqq_host.xml`（`style=2`）并重启 QQ，PID 9894 正常存活、iOS-like 在本机正常工作。

### 给 #15 报告者的临时自救（适用于未含本修复的版本）
- root 执行 `touch /data/user/0/com.tencent.mobileqq/cache/modernqq_safe_ui.flag`（chown 给 QQ 用户）后 `am force-stop com.tencent.mobileqq` 再启动；或直接把 `modernqq_host.xml` 中 `floating_navigation_bar_style` 改为 `0`、`enable_floating_bottom_bar_blur` 改为 `false`（不要只删 key，删 local 会回落读模块远端仍为 2）。
- 仍请报告者提供开启 iOS-like 崩溃时的 native tombstone / logcat（若含 `Lens` AGSL shader 或 GPU fault 栈，再做渲染层根治）。

## 未提交修复批次：issue #16–#19（2027-01-01 02:22，已装机，待用户验收）

> 代码均在本地工作区，**未 commit / 未 push**，versionCode 保持 38 / versionName 1.1.5（仅工作区覆盖装机）。测试机 `7d047e79` 当前为 **Zygisk-only**（`modernqq_zygisk` 已更新本批 payload 且启用，`zygisk_lsposed/disable` 已存在），模块 App 已装本批 `app-release.apk`。

### 代码改动（Material / Miuix 同步）
- **#19（w2 / w8 / w10，联系人/搜索/群助手）**：
  - `ContactsPager.kt`、`ContactsMiuix.kt`、`ContactDetailScreen.kt`、`GroupAssistantScreen.kt`、`QqBridge.kt`：联系人搜索任意关键词搜不到结果（仅 Miuix，`ContactsPager.kt` resultStatus 推导 + `ContactsMiuix.kt`）（w2）、非联系人入口打开资料页无备注（`ContactDetailScreen.kt` 回填 loaded.remark 与 remarkUid）（w8）、群助手列表分页与缓存状态（w10）。注：先前误把 `UiAppearanceRecovery.kt` 归入 w2，它实际归属 issue #15（见下节）。
- **#18（H10 / H-03 / H3，通知）**：
  - `QqBridge.kt` + `ReplyReceiver.kt`：H10 标为已读仅在 `setChatUnread` 返回 `ok=true` 时清通知（失败保留可重试）；H-03 过滤非 1/2 会话类型推送避免渲染成私聊；H3 新增 `resolveGuildNotifyMute` 处理 chatType=16 频道免打扰（未知不弹）；另含通知正文覆盖重发、图片通知内嵌等增强。
  - `NativeNotifyHook.kt`、`MiPushHook.kt`、`QqBridge.buildStandbyNotification`：H3 在 `:MSF` 待机通知构建后投递到主进程（`MainNotifyRegistry`）统一替换样式并走 `remoteService`/模块点击入口，保留原生 tag/id/channel。
- **#16（w3 / w4 / w5 / w9 / w11，聊天与消息）**：
  - `Message.kt`、`QqBridge.kt`：w3 首帧头像兜底 `selfAvatarPath`/`SelfAvatar.resolve`（`Message.kt` 字段与 `ChatDetailScreen` 同步）；w9 图文混排 `+1` 走消息元素（不再把 `[图片]` 当纯文本重发）。
  - `KeyboardInsets.kt`、`ChatAutoFollow.kt`、`ChatScrollAnimator.kt`、`ChatDetailScreen.kt`：w4 键盘弹出高度变化时底对齐抬升末条；w5 键盘打开时新消息平滑跟随避免抖动。
  - `QqBridge.loadOlderMessagesInternal`：w11 拉取 `count+1` 去重推进 `nextSeq`，空页/游标不推进才置 `nextSeq=0` 结束，错误返回 `null`（`hasMoreOlder` 不误判到底）；`ChatDetailMaterial.kt` 与 `ChatDetailMiuix.kt` 同步去掉分页列表 `overScrollVertical` 多余嵌套并补自动加载历史 effect。
- **#17（w13 / w7 / H5 / w1 / w12，图片/文件/表情）**：
  - `QqBridge.kt`：w13 原图缓存按 elementId 隔离（非 1 下载类型不写 `downloadedImageOrig[msgId]`、多图不回退他人原图），移除 `pendingRichMediaPaths` 缩略图短路，HTTP 原图原子 tmp→rename 防半截残片。
  - `QqBridge.kt` + `ChatDetailScreen.kt`（w7）：新增 `receivedFileCache` 与接收目录（`Android/data/.../QQfile_recv`、`/sdcard/Tencent/QQfile_recv`）磁盘扫描，聊天中无 `mediaPath` 的 FILE 消息后台回填，Material/Miuix 同步消费 `resolvedMessages`。
  - `QqBridge.loadAllChatImages`（H5）：独立游标不污染聊天分页，增量 `mapChatRecordMessages` 去重映射，20s/240 步/单页 6s 超时并打印 `exhausted`。
  - `QqBridge.kt` + `ChatEmojiPanel.kt`（w1）：`loadFavoriteEmojis` 空结果触发后台 `maybeKickFavEmojiSync`；fav 下载 `.tmp` 加纳秒+线程 id 防覆盖；面板用 `requestGeneration` 丢弃首次慢请求过期结果。
  - `QqBridge.kt` + `QqFaceEmoji.kt` + `SuperEmojiAnimation` 调用处（w12）：真机已核 `sys_emoji_config.json` 中 `describe="/蛇年快乐"`、`emojiId="429"`、`aniStickerPackId=0`、本机目录 `.../EmojiSystermResource/429` 存在；`superEmojiDiskAsset` 直接从磁盘读 `429` 的 lottie/png，正文 `[/名字]` 拆为 inline super emoji `ChatPart` 渲染，非 super 兜底走 `QqFaceEmoji.display`（Material/Miuix `fallbackText` 同步去掉硬编码 `"🙂"`）。
  - `ChatImageScreen.kt`：`HorizontalPager` 加 `key`，合并时只收非系统/超级表情且 `imagePath` 非空的项，按 `lastAnchorKey` 定位 `liveTarget` 页防串页。

### 验证命令与结果
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 14s`（`/tmp/compile-i17b.log`）。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`，产物 `app/build/outputs/zygisk/ModernQQ-v1.1.5-zygisk.zip`（9,427,928 B，sha256 `e775442a2376bd62afda82d54889eced63657838d90fc5c1fac6b0b4c80fa0c3`）。
- `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL`，APK 4,922,385 B，sha256 `1e770ec0e816d4db8454fabba1f3a95a44155e05ac8683f25aad3c486f6970f1`；`dexdump` 查 `Lio/github/libxposed/api/` 类数 = `0`。
- 装机：`pm install -r` 成功（versionCode 38 / versionName 1.1.5）；热更新 `/data/adb/modules/modernqq_zygisk/{payload,zygisk}` 后重启，Zygisk-only 启动 QQ：PID 9683 存活，日志 `loader backend claimed: zygisk-lsplant`、`ZygiskEntry ready via LSPlant`、`loadRecentChats: 9 conversations, avatars=8...`，`FATAL EXCEPTION` 为 0；截图 `/tmp/smoke-i16-19.png` 显示 Miuix 消息页正常、群预览昵称/头像正常。

### 下一步（需用户点按验收，遵循规则 10 不模拟点击）
1. 在 Zygisk 模式逐项验收 #19（好友空态/搜索/群助手）、#18（新消息连发覆盖、待机通知点击跳转）、#16（自己发图首帧头像、键盘弹起/收消息不遮挡不抖、图文 `+1`、向上翻更早历史）。
2. 验收 #17（图片左右滑不串页且加载全量、QQfile_recv 已下载文件重进显示已下载、收藏表情首开加载、发/看 `[/蛇年快乐]`）。
3. 用户确认验收后再决定 bump 版本、git commit/push、Release 以及在 GitHub #16–#19 评论并勾选已验项。

## 最新发布：v1.1.5（versionCode 38，2027-01-01 01:44）

- 提交与标签：release 提交 `2f044fa`（`release: v1.1.5 (versionCode 38)`）已推送 `main`；远端 tag `38-1.1.5` 指向 `2f044fa`。
- 仓库与镜像（均已核验）：
  - 主仓 `https://github.com/HaperWu/ModernQQ/releases/tag/38-1.1.5`：资产 `ModernQQ-v1.1.5.apk`（4,906,549 B）与 `ModernQQ-v1.1.5-zygisk.zip`（9,395,841 B），远端 digest 与本地一致。
  - LSPosed 镜像仓 `Xposed-Modules-Repo/io.github.haperwu.modernqq`：release `38-1.1.5`（`ModernQQ v1.1.5`）已自动同步，APK sha256 与主仓一致。
- 产物 sha256：
  - APK `9695839d34bd6fc3b4f35638ef3dc7e30f7e52aceefebb5d4142a10df99d2b93`（v2 签名证书 sha256 `6eb546daf2edb839e8c9e5b5d539b944278a419598b629faab4904f31ff6c7c3`）
  - Zygisk ZIP `00c343f5fd9101990537b6adc1e793d29026f0076e6f33b184c977b2fcaa8491`
- 版本号：`app/build.gradle.kts` 与两处 `module.prop`（LSPosed META-INF 与 Zygisk 包内）均为 `1.1.5` / `versionCode=38`。构建命令 `./gradlew :app:compileDebugKotlin --console=plain` 与 `python3 tools/package_zygisk.py` 均 BUILD SUCCESSFUL。
- 测试机 `7d047e79`：模块 App 已安装 v1.1.5（versionCode 38）；`/data/adb/modules/modernqq_zygisk/` 文件已更新为 v1.1.5。当前设备在 01:33 被外部切换为 `zygisk_lsposed` 启用、`modernqq_zygisk` 带 `disable`（未擅自改回）；LSPosed v1.1.5 实测主进程与 `:MSF` 均 `loader backend claimed: libxposed` 并正常挂载 UI，`image url download failed` 为 0、无 FATAL，截图 `/tmp/v115-lsposed-ui.png`。


## 当前总览（2027-01-01，Zygisk / LSPosed 双模式）

> 2026-12-31 的 v1.1.4 发布记录保留在下方；当前状态以本节为准。

### Zygisk 双模式（阶段 1–3 已落地）

- 目标：同一个 release APK 支持 LSPosed（libxposed API 102）与 Magisk/KernelSU 的 Zygisk（LSPlant + Dobby）两种加载方式。
- 中立 Hook API：`app/src/main/java/io/github/haperwu/modernqq/hook/HookApi.kt`；LSPosed 适配器 `xposed/XposedHookHost.kt`；Zygisk 注册表/适配器 `zygisk/ZygiskHookHost.kt`。30 个原 `module.hook(...)` 调用点已迁移，Xposed 文件只依赖 `HookHost`；`QqBridge/QqCompat/QqUiHook/UiHost` 通过 `HostState` 取宿主状态，不再引用 `ModernQQModule`（只剩入口类自身与适配器引用）。
- 共享生命周期：`xposed/ModuleLifecycle.kt`（LSPosed 与 Zygisk 共用，使用中立 `PackageReadyInfo`）；状态 `xposed/HostState.kt`。
- Zygisk 原生：`app/src/main/cpp/zygisk.cpp`、`zygisk.h`、`CMakeLists.txt`；Zygisk API v4，`preAppSpecialize` 过滤包名与 `:MSF`/`:map` 子进程，`postAppSpecialize` 加载 payload APK + LSPlant，hook `Instrumentation.callApplicationOnCreate` 后调用共享生命周期。payload 与 liblsplant 复制到 QQ files/modernqq。
- 设置读取：Zygisk 模式不能直接读模块 App 私有目录。新增原生 companion 固定路径读取 `/data/user/<userId>/io.github.haperwu.modernqq/shared_prefs/settings.xml`，在 `preAppSpecialize` 预读并缓存（API v4 的 `connectCompanion()` 此时才有效）；`ZygiskHookHost.getRemotePreferences` 解析并缓存为 `SharedPreferences`；模块 App/设置文件不存在时返回 null 走默认值。实现：`app/src/main/cpp/zygisk.cpp`、`zygisk/ZygiskNative.kt`、`zygisk/ZygiskRemotePreferences.kt`、`zygisk/ZygiskHookHost.kt`。
- 双注入防护：`ModuleLifecycle.claimBackend()` 用进程级 `System.getProperties()` key `modernqq.loader.backend` claim；Zygisk 先 claim 后 LSPosed 的 `onModuleLoaded/onPackageReady` 会记录 `loader duplicate skipped` 并退出。已实测 LSPosed 与 Zygisk 同时启用时只有 Zygisk 生效。
- UI 修复：`UiHost.attachToDecor` 每次重新挂载前补挂 ViewTree owner，修复 Activity/decor 重建（以及双加载器混用不同版本 APK 时）ComposeView 抛 `ViewTreeLifecycleOwner not found from DecorView` 的问题。

### 构建产物与验证（测试机 7d047e79，QQ 9.2.55 / versionCode 12840，KernelSU + Zygisk Next）

- `python3 tools/package_zygisk.py` 成功：同时产出 `app/build/outputs/apk/release/app-release.apk`（4,905,393 B，sha256 `4e6ef599d1084e03212728f80b0b7c79a41c6235e773e78ebe76ffdb454b42ac`）与 `app/build/outputs/zygisk/ModernQQ-v1.1.4-zygisk.zip`（9,393,405 B，sha256 `2b3a377d5d1c0911f140e2f6c6e3e7a7e10bb5cfa1f971c503b8a709050545ae`，含 `module.prop`、`customize.sh`、`zygisk/arm64-v8a.so`、`payload/{classes.dex,liblsplant.so,modernqq.apk}`）。
- `./gradlew :app:compileDebugKotlin --console=plain` 通过（8 tasks，BUILD SUCCESSFUL）；`python3 tools/package_zygisk.py` 内 `:app:assembleRelease` 通过。
- `dexdump` 检查 release APK 与 payload `classes.dex`：没有 `io.github.libxposed.api.*` 类定义；Zygisk 入口签名与 R8 keep 规则见 `app/proguard-rules.pro`。
- Zygisk-only：日志 `loader backend claimed: zygisk-lsplant`、`settings preload ok`、`remote prefs loaded`、`onPackageReady`；截图 `/tmp/zygisk-final.png` 显示 Compose UI 正常挂载，无 `FATAL EXCEPTION`。
- LSPosed-only（最终 APK）：日志 `loader backend claimed: libxposed`、`onModuleLoaded ... backend=libxposed`；截图 `/tmp/lsposed-final.png` 显示 UI 正常挂载。
- 双加载器启用：同一 APK 同时启用 LSPosed 与 Zygisk，日志出现 `loader duplicate skipped: libxposed active=zygisk-lsplant`；无 FATAL，PID 存活；截图 `/tmp/dual-same-apk.png` 显示 UI。注意两个加载器必须使用同一构建 APK（先前实验曾因 LSPosed 用旧 APK、Zygisk 用新 APK 导致资源/owner 不一致崩溃，已用重新安装同一 APK 验证修复）。
- 远程设置：临时将模块 App `settings.xml` 的 `ui_mode` 改为 material，重启后截图 `/tmp/remote-material3.png` 为 Material 3；随后已恢复模块 XML 与 QQ 本地 host prefs 为 `miuix`。
- 模块设置缺失：临时移走 `settings.xml` 并 force-stop 模块 App，Zygisk 仍挂载 Miuix UI、无崩溃。
- 完整卸载模块 App（2027-01-01 01:01）：`adb uninstall io.github.haperwu.modernqq` 后重启 QQ，Zygisk 日志 `settings preload unavailable`、`companion read settings missing`、`loader backend claimed: zygisk-lsplant`；UI 截图 `/tmp/uninstalled-module-app.png` 正常，无 FATAL；随后已重新安装最终 release APK（versionCode 37）。
- `:map` 真机触发（2027-01-01 01:00）：root 直接启动 `com.tencent.mobileqq/com.tencent.biz.PoiMapActivity`，Zygisk 日志出现 `preAppSpecialize process=com.tencent.mobileqq:map`、`map process snapshot hook installed`、`location snapshot saved: maptest.png`；截图 `/tmp/maptest.png` 为 1440x720 腾讯地图，文件在 QQ `files/modernqq/maptest.png`（测试后已删除）。注意测试前必须确认 `modernqq_zygisk/disable` 不存在，否则 `:map` 不会注入。
- 2027-01-01 01:05：以上两项 P0 验证并更新 HANDOFF/TODO 后执行 `./gradlew :app:compileDebugKotlin --console=plain`：`BUILD SUCCESSFUL`（`UP-TO-DATE`，8 tasks）。
- 2027-01-01 01:08 Zygisk 模式既有功能初步回归：主进程与 `:MSF` 均 `loader backend claimed: zygisk-lsplant`；`loadRecentChats: 9 conversations, avatars=8, c2cAvatars=6/7, groupAvatars=2/2`、`loadContacts: 3 friends`；消息页群预览显示发送者昵称 `大肥鱼已老实版`（截图 `/tmp/zygisk-regression.png`）；`:MSF` 日志 `mipush: hooks installed click=true arrived=true`、`notify: native chat suppression hooked=2` 与 `notify: post chat=tim_2_961114239 title=PenOSCrack 交流群 ... channel=m3tim_messages`；`dumpsys notification` 存在 `m3tim_messages` 通道（应用位于前台，未保留活动通知记录）。日志仍有两条 `image url download failed ... FileNotFoundException`，图片下载/画廊回归待查。
- 独立 App：`am start -n io.github.haperwu.modernqq/.ui.LauncherAlias` 进程存活，无 FATAL。
- 上一轮 Zygisk 回归结束时的设备状态（截至 01:09）：LSPosed 曾通过 `disable` 禁用、Zygisk 模块启用；01:33 后设备外部状态变为 LSPosed 启用、Zygisk 模块目录带 `disable`，最新状态见顶部 v1.1.5 发布记录。

- 2027-01-01 01:23 图片 URL 失败根因与修复（`QqBridge.kt`）：
  - 根因（两名子代理独立核实）：`multimedia.nt.qq.com.cn` 无 `rkey` 裸 URL 直接 HTTP GET 恒 400 `invalid rkey`（`FileNotFoundException` 来自 `connection.inputStream`），LSPosed 日志同样有 `image url download failed`，与 Zygisk 加载器无关。
  - 修复：`requestImageUrlDownload` 跳过无 `rkey` 的 `multimedia.nt.qq.com.cn` 裸链、`.part` 落盘后 rename、失败清理 `urlImageDownloadStarted` 与 `urlImageReadyCallbacks`；`scheduleNotificationImageRefresh` 改调 `requestPicThumb`（内核同时下缩略图 2 和原图 1、有 `pic:` 去重），不再调 `requestVideoThumb` 或重复 `requestOriginalImageDownload`；内核完成回调和签名 URL 回调改调新增的 `refreshPostedNotificationImage`（`recoverBuilder` 只补 `largeIcon` + `setOnlyAlertOnce(true)`，`notifyImageRefreshedIds` 去重），避免重跑 `maybePostMessageNotification` 导致 `appendNotifyLine` 消息行重复与未读虚增。
  - 构建：`./gradlew :app:compileDebugKotlin --console=plain` BUILD SUCCESSFUL（1 executed）；`python3 tools/package_zygisk.py` 成功，zip sha256 `1c2a6e2ec7ab65dc895572fb058db5d02112ffc0bfc830f7a1185e1c91ef5557`，release APK sha256 `d45a06769924f1218198486a3052c207c4582c608e893bc61d76a1b1b6d8c922`（未 bump versionCode 37）。
  - 部署：把 zip 内 `payload/classes.dex` 和 release `modernqq.apk` 直接替换到 `/data/adb/modules/modernqq_zygisk/payload/`（companion 每次进程 specialize 从这里复制到 QQ `files/modernqq/`，只 `adb install -r` App 不会更新 Zygisk payload），并 `adb install -r` 模块 App。
  - 真机验证（Zygisk-only，`7d047e79`）：前台启动 30s 与切后台 75s 两轮日志（`/tmp/imgfix-modernqq.log`、`/tmp/imgfix-bg.log`）中 `image url download failed` 均为 **0**、`download image url:` 均为 0、无 FATAL；截图 `/tmp/imgfix-screen.png` 与 `/tmp/imgfix-final-ui.png` 消息列表正常。后台窗口实际收到 PenOSCrack 群多条新消息：原生通知被 `notify: hold native chat id=512` 抑制并 `notify: held native handled by module`，模块自建通知多次 `notify: post ... channel=m3tim_messages`，`dumpsys notification` 存在 `m3tim_messages` 的 `NotificationRecord`（`id=-2076424129`，actions=2）。独立 App `LauncherAlias` 启动 PID 存活。
  - `dexdump` 复核精确口径：`io.github.libxposed.api.*` 类 = **0**；`io.github.libxposed.service.*` 类 = **32**（模块 App 独立形态用的 AIDL/RemotePreferences 客户端类，Zygisk 不会初始化），README 已同步措辞。
  - 待用户人工验收：发一张未缓存新图触发 `refreshPostedNotificationImage` 大图回填、聊天图片查看器/左右滑画廊、通知点击跳转与快捷回复、真实后台推送。

### 剩余风险 / 下一步（Zygisk）

1. 双加载器“同一 APK”约束需在文档/发布说明中强调；不同构建 APK 混用时资源 ID 不一致会让 ViewTree owner 失效。
2. 最后需要按项目流程更新 HANDOFF/TODO/DECISIONS，并在文档改动后再跑一次 `python3 tools/package_zygisk.py` / `./gradlew :app:compileDebugKotlin --console=plain`；不要提交 commit。
3. 验证 `:map` 前须确认 Zygisk 模块未被 `disable` 标记停用；当前测试机已恢复 Zygisk 启用、LSPosed 禁用。模块 App 已重装最终 release APK。

## 交接总览（2026-12-31，接手 AI 先读这里）

> 下方是按时间顺序的旧工作记录（约 3300 行，含每轮构建/装机/验证细节）；当前状态以本节为准。

### 项目是什么

ModernQQ 是 LSPosed / libxposed 模块（包名 `io.github.haperwu.modernqq`），在 QQ（`com.tencent.mobileqq`，NT 架构）进程内挂全屏 Jetpack Compose 自写 UI 接管 QQ 官方界面，保留 Material 3 Expressive 与 Miuix 两套界面风格。`QqBridge.kt` 通过反射调用 QQ 内部类。

### 当前状态

- 版本：**v1.1.4**（`versionCode = 37` / `versionName = "1.1.4"`），`app/build.gradle.kts`、`app/src/main/resources/META-INF/xposed/module.prop` 一致。
- git：v1.1.4 已发布：release commit `22a4922 release: v1.1.4 (versionCode 37)`，tag `37-1.1.4`，main 与 tag 已推送；本记录随 docs commit 提交。
- 已发布产物：`app/build/outputs/apk/release/app-release.apk` / GitHub asset `ModernQQ-v1.1.4.apk`，4,897,325 B，sha256 `e14343780a515e86e2c5f10a452b27bc50c87ab8ed17cadbb43291f027f2d191`；`aapt` 核对 versionCode 37 / versionName 1.1.4，apksigner V2 验签通过。上一版 v1.1.3 包为 4,896,225 B，sha256 `4e509ffb072a8bbe0829fdfea0ff281d5637cec5d8cd7d11aa047039577730a7`。
- Release：v1.1.4 的 `37-1.1.4` 已在 `HaperWu/ModernQQ` 与 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 发布，asset `ModernQQ-v1.1.4.apk` 已上传且 digest 与本地 sha256 一致。
- 真机：测试机 `7d047e79`（OPPO/OnePlus，QQ 9.2.55）已于 22:40–22:41 安装 v1.1.4（versionCode 37）、重注册 LSPosed（enabled=1、scope=`com.tencent.mobileqq`、clean db sha256 `a85194e6…`）并重启（`boot_completed=1`）；QQ 已 force-stop，尚未打开，双返回计时器点按验收待人工完成。另一台 `3B164300U8A00000`（Android 17 / QQ 9.3.95）此前仅验证过 PR #11 的 UI 接管。
- 无单测：最低验证门槛是 `./gradlew :app:compileDebugKotlin --console=plain` / `assembleRelease`，功能靠真机 `logcat`（TAG `ModernQQ`）+ 截图验收。

### 已完成（近期版本）

- **v1.1.4（已发布，release commit `22a4922`，tag `37-1.1.4`）**：修复「两次返回退出」计时器：切 Tab 或应用退到后台（ON_PAUSE/ON_STOP）后清零，必须重新连续两次返回才退出；同步修正 README/docs 中 QQ 9.3.75 versionCode（16920 → 16580）。
- **v1.1.3**：主题设置新增「两次返回退出」开关（Material + Miuix；消息首页第一次返回 Toast，2 秒内再按一次 `moveTaskToBack`）；issue #1/#2/#7 修复：`CHANNEL_ID_THIRD_PUSH_MSG` 纳入原生通知压制/清理、通知小图标改用宿主 QQ 资源、群聊发送者昵称（聊天+通知预览）、三方 ARK 卡片 http(s) 优先 ExternalLink；#1-2/#1-4/#1-5/#1-6/#7-1/#2-2/#7-2/#7-3 核对为 v0.9.6+ 已实现。
- **v1.1.2**：Miuix iOS-like 悬浮底栏「我的」点不到（复制层 isSample 不挂 longPressTab 指针输入）。
- **v1.1.1**：合并 PR #11，QQ 9.3.95 / Android 17 生命周期 hook 适配（`hookHostLifecycle` 补 onResume/onWindowFocusChanged）。
- **v1.1.0**：撤回消息「重新编辑」（持久化、多条互不覆盖）；频道列表去「[无消息]」。
- **v1.0.6–v1.0.4**：通知「不推送 @全体成员」+ 例外群聊；免打扰群「收进群助手」；群公告 p_skey 动态反射修复。
- **v1.0.0–v1.0.2**：Material3TIM v0.3.0 迁移收尾、通知选项独立子页、通知「标为已读」、通知 id 去重与回复按钮修复。

### 未完成 / 待确认

- [P1] v1.1.4 真机点按验收：已安装到 `7d047e79`（versionCode 37）并重启，QQ 已 force-stop 待打开。开启双返回→首页第一次返回 Toast→切 Tab 或退回桌面再回来（2 秒内）按返回应重新 Toast 而非退出；2 秒内连续两次返回才退出。人工验收待补。
- [P0] 真实消息触发确认 v1.1.3 项：HMS/OPush 推送与模块通知不再重复、通知小图标为 QQ 图标、通知内群聊发送者显示昵称、三方 ARK 卡片跳转。
- [P1] Open issues 整理：20:19 首轮完成 10 个 open issue 统一标题/标签/逐条评论（全部保持 open）；21:40 二轮把 #13 的已复现问题拆为 4 个模块子 issue：#16 聊天与消息、#17 图片/文件/表情、#18 通知、#19 联系人/搜索/群助手，并回链到 #13。w6 归 #1 验证；#13 保留原始记录、频道入口、兼容性备注和代码审计线索。详见 20:19 / 21:40 / 21:55 记录；21:55 已确认频道入口属有意移除，并修正 README/docs 中 QQ 9.3.75 versionCode（16920 → 16580）。
- [P1] QQ 9.3.95 其它桥接功能回归（聊天收发/群文件/群管理/通知跳转）。
- [P2] 群公告次级数据源（SSO 0x852_48、本地 TroopNotificationCache）。

### 已知问题 / 注意

- 测试机安装：`./tools/install_and_enable.sh 7d047e79` 第 4 步曾出现 LSPosed DB 拉取为空。workaround：su 把 `/data/adb/lspd/config/modules_config.db`（及 `-wal`/`-shm`）拷到 `/data/local/tmp/modernqq-config.db*` → `adb pull` → 运行 `python3 tools/lspd_enable.py /tmp/modernqq-lspd/modules_config.db com.tencent.mobileqq`（enabled=1、scope=`com.tencent.mobileqq`）→ 推回并删 wal/shm → 重启。模块 APK 路径变更后必须重注册再重启。
- 本网络 `github.com` DNS 返回不可达 IP `57.155.223.240`。push 用 `git -c http.curloptResolve=github.com:443:140.82.113.3 push origin main` 可通；22:39 推 tag 时 113.3 卡住，改用备用 `140.82.114.4` 成功（`git -c http.curloptResolve=github.com:443:140.82.114.4 push ...`）；`api.github.com` 正常。镜像 release 创建若报 HTTP 500，先用 `gh release view` / API 核对，可能已实际创建。
- AGENTS 规则：不模拟点击/输入做功能测试（`am force-stop com.tencent.mobileqq` 后由用户从桌面点开 QQ）；两套 UI（`*Material.kt` / `*Miuix.kt`）同步改；桥接失败返回 false/null + 日志；宿主包名/路径收口 `HostPaths.kt`；不擅自 commit/push、日常小修不 bump 版本；每次改动更新 `HANDOFF.md` 与 `TODO.md` 并跑构建。
- 旧 TODO 历史条目里的「未提交」「随下次发版」是当时记录，以顶部快照为准。

### 下一步最小任务

1. 请用户从桌面点开 QQ 并人工点按验收 v1.1.4 双返回计时器：开启开关→首页第一次返回 Toast→切到联系人再回消息页（2 秒内）按返回应再次 Toast 而非退出；首页第一次返回 Toast 后按 Home 回桌面再回来（2 秒内）按返回应再次 Toast；正常连续两次返回仍退出；验收后把开关恢复关闭。详见 TODO 的 P1 待验收项。
2. 保持 v1.1.3 其余项不动，等待一次真实 HMS/OPush 推送与一条三方 ARK 卡片消息，核对通知不重复、小图标、通知内群聊昵称与卡片跳转。
3. 回归主题设置页开关、群聊发送者昵称、图片左右滑 + 宫格画廊；待对应报告者在 issue 中确认后，按需关闭 issue #1/#2/#7，不顺手开发新功能。
4. Open issues 已完成 #13 的模块拆分（#16–#19，见 21:40）；#5（群管/等级头衔/Zygisk）、#10（空间/半屏选择器）、#15（iOS-like 崩溃）仍暂缓拆分，等需求细节或日志。

### 新 AI 必读文件

- 规则：`AGENTS.md`、`docs/AGENTS-detail.md`、`HANDOFF.md`（本节）、`TODO.md`、`DECISIONS.md`
- 架构/宿主兼容：`docs/QQ适配.md`、`app/src/main/java/io/github/haperwu/modernqq/xposed/ModernQQModule.kt`、`.../xposed/QqUiHook.kt`、`.../xposed/UiHost.kt`、`.../xposed/HostPaths.kt`、`.../xposed/QqCompat.kt`、`.../xposed/QqBridge.kt`、`.../xposed/NativeNotifyHook.kt`
- 数据契约 / UI 入口：`.../data/source/AppDataSources.kt`、`.../ui/ModernQQRoot.kt`、`.../ui/MainActivity.kt`、`.../ui/screen/chat/ChatDetailScreen.kt`、`.../ui/screen/chat/ChatImageScreen.kt`、`.../ui/util/ExternalLink.kt`、`.../ui/screen/colorpalette/ColorPaletteScreenMiuix.kt`、`.../ui/screen/colorpalette/ColorPaletteScreenMaterial.kt`、`.../ui/screen/settings/SettingsUiState.kt`、`.../ui/viewmodel/SettingsViewModel.kt`、`.../ui/viewmodel/MainActivityUiState.kt`、`.../ui/viewmodel/MainActivityViewModel.kt`、`.../data/repository/SettingsRepository.kt`、`.../data/repository/SettingsRepositoryImpl.kt`
- 构建/发布：`app/build.gradle.kts`、`app/src/main/resources/META-INF/xposed/module.prop`、`tools/install_and_enable.sh`、`tools/lspd_enable.py`

（以上 `...` 均指 `app/src/main/java/io/github/haperwu/modernqq/`；仓库根 `/home/haper/Documents/deepseek-harness/ModernQQ/`。）

---

### 22:45 v1.1.4 发布记录（versionCode 37，tag `37-1.1.4`）

- 用户 22:32 指定发布 v1.1.4。包含：`MainActivity.kt` 双返回计时器 P1 修复（ON_PAUSE/ON_STOP 与 `selectedPage`/开关变化清零）、版本号 37 / 1.1.4、QQ 9.3.75 versionCode 文档修正（16920 → 16580）以及本轮交接/issue 记录；**不含** w8 联系人备注等未修复项。
- 构建：`./gradlew :app:compileDebugKotlin :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 19s（52 actionable tasks: 22 executed, 30 up-to-date，仅有既有 Kotlin 警告）；`aapt` 核对 `versionCode=37 / versionName=1.1.4`，`apksigner verify --print-certs` V2 通过（cert SHA-256 `6eb546daf2edb839e8c9e5b5d539b944278a419598b629faab4904f31ff6c7c3`）。文档定稿后 `./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 1s（UP-TO-DATE）。
- 产物：`app/build/outputs/apk/release/app-release.apk`，4,897,325 B，sha256 `e14343780a515e86e2c5f10a452b27bc50c87ab8ed17cadbb43291f027f2d191`。
- Git：release commit `22a4922bcda67e8fd3636a3b6feb4649c3456ec3`，annotated tag `37-1.1.4`（本地 tag object `6e07914d8c7c6fd3c531fb99bf045b8e1755a027`）；main 与 tag 已推送。tag push 时 `140.82.113.3` 卡住，改用 `140.82.114.4` 成功（`git -c http.curloptResolve=github.com:443:140.82.114.4 push origin refs/tags/37-1.1.4`）。
- Releases：主仓 https://github.com/HaperWu/ModernQQ/releases/tag/37-1.1.4 （`v1.1.4 (versionCode 37)`）；镜像 https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/37-1.1.4 （`ModernQQ v1.1.4`）。两仓 asset 均为 `ModernQQ-v1.1.4.apk`，size 4,897,325，digest `sha256:e1434378…2d191`，已上传。
- 镜像发布注意：`gh release create` 首次报 HTTP 500 但 release 已实际创建（id 505473044，asset 已上传）；重试报 `tag_name already exists`。以后先 `gh release view`/API 核对再决定是否重试，避免误判。镜像 tag 指为空树 orphan commit（与 v1.1.3 相同做法）。
- 真机：`adb -s 7d047e79 install -r` Success（versionCode 37 / 1.1.4），APK path `/data/app/~~XHvkcSYwhcDljLERWDP8rw==/io.github.haperwu.modernqq-_B4n1l9sA0j-prFMXSG-Ow==/base.apk`；LSPosed 重注册成功（enabled=1、scope_request_blocked=0、scope=`com.tencent.mobileqq`；clean db sha256 `a85194e65f01a96f517d751bd8c160b2520f7e044e25fea6b632bbafb0c61a3b`），推回并删除 wal/shm 后重启，`boot_completed=1`（6 轮等待）。22:42 `am force-stop com.tencent.mobileqq`；尚未打开 QQ，点按验收待用户完成。
- 发布前备份：LSPosed 原始 db 备份在 `/tmp/modernqq-lspd-v114/`（原始 db sha256 `c84915ea…`，含 wal/shm 备份）。

### 22:35 v1.1.4 发版准备（versionCode 37，未提交）

- 内容：P1 `MainActivity.kt` 双返回修复：在 `MainScreenBackHandler` 中注册生命周期观察，`ON_PAUSE`/`ON_STOP` 与 `selectedPage`/`enableDoubleBackExit` 变化时清零 `lastExitBackAt`；版本号 37 / 1.1.4；版本文档修正 QQ 9.3.75 versionCode 16920 → 16580 与 #13 频道入口确认记录。
- 构建：`./gradlew :app:compileDebugKotlin :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 19s**（52 actionable tasks: 22 executed, 30 up-to-date；compile 仅既有 Kotlin 警告）；APK 4,897,325 B，sha256 `e14343780a515e86e2c5f10a452b27bc50c87ab8ed17cadbb43291f027f2d191`。
- 尚未 commit/tag/push/创建 release；尚未装机。真机点按验收待补。

### 21:55 Open issue #13 收尾：频道入口确认与 versionCode 文档修正（未提交）

- 频道页入口：已确认**有意移除**。`ChatViewModel.kt:58` 固定过滤 `ChannelEntryChatId`，首页不会出现频道伪会话；`Route.Channels` 仍注册在 `ModernQQRoot.kt:381`，但只有 debug 包 `qa_route=channels` 深链可达（`ModernQQRoot.kt:392-402`）。后续不恢复首页入口/设置开关；残留代码是否清理另议。
- versionCode 备注：确认 QQ 9.3.75 = **16580**，16920 对应 QQ 9.3.85（[TencentVersion 页面](https://hdshare.github.io/TencentVersion/version/QQAndroid.html)等可查）。已将 `README.md`、`docs/QQ适配.md`、`docs/AGENTS-detail.md` 和 `ModernQQModule.kt` 版本日志注释中的 16920 改为 16580；无逻辑改动。全仓 grep `16920` 无命中。
- w8（归 #19）：`ContactDetailScreen.kt:196-206` 映射会话 profile 时将 remark 固定为空串；`UserProfile` 当前无 remark 字段，而 `QqBridge.kt:11082-11154` 已可从宿主读 remark 但只并入 displayName。修复需加字段并贯通映射，未实施。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → **BUILD SUCCESSFUL in 2s**（1 executed, 7 up-to-date）。未 commit/push、未改版本号、未装机。
- #13 已评论回链：https://github.com/HaperWu/ModernQQ/issues/13#issuecomment-8255878842

### 21:40 Open issues 二轮：拆分 #13 为 4 个模块子 issue（仅 GitHub，未改代码）

- 来源：#13 `[Tracking] QQ 9.3.75 / v1.1.0 实测问题汇总（17 项）`；按模块新建 4 个 `bug` issue，均保持 open、无 assignee：
  - #16 `[Bug] 聊天与消息问题（#13 w3/w4/w5/w9/w11）`
  - #17 `[Bug] 图片、文件与表情问题（#13 w13/w7/H5/w1/w12）`
  - #18 `[Bug] 通知问题（#13 H3/H10/H-03；w6 归 #1）`
  - #19 `[Bug] 联系人、搜索与群助手问题（#13 w2/w8/w10）`
- #13 文末追加「维护者拆分索引（2026-12-31）」并评论回链；原 body 未删改；w6 已由 v1.1.3 修复，验证/关闭归 #1，不重复计入 #18；w11/w13/w2 的「仅 Miuix」标记保留在子 issue 正文。
- #13 继续跟踪：频道页无入口的去留、QQ 9.3.90 兼容性、README versionCode 笔误、H-01/H-02/H-04/H-06–H-09 代码审计线索；本轮未关闭 issue，未改仓库代码/版本号。
- 当前 open issue 共 14 个（#1/#2/#5/#6/#7/#8/#9/#10/#13/#15 + #16–#19）；后续可按子 issue 逐项在 v1.1.3 新包复测。

### 20:25 P1 修复装机（等待人工点按验收）

- 设备：`7d047e79`（OnePlus 9 Pro LE2120，Android 16，QQ 9.2.55 / 12840）。
- 安装前备份：`/tmp/modernqq-lspd-20261231-202430/before/` 保存设备 LSPosed `modules_config.db`（sha256 `b042bd05514d8f0c2a188ca269f3cca296c6c9f48faf2daabf9bc3b1d5498bf4`）、`-wal`（8272 B）、`-shm`（32768 B）；完整性校验 `ok`，modules 4 / modules_state 4 / scope 5。
- `adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` → `Success`；`dumpsys package` 核对 `versionCode=36 / versionName=1.1.3`；新 APK 路径 `/data/app/~~96hvsDjK8RfH-cuXfAU7eQ==/io.github.haperwu.modernqq-CpFtLKyYmlc0Y0WDRj8Dxw==/base.apk`。
- LSPosed 重注册：`python3 tools/lspd_enable.py ... io.github.haperwu.modernqq <新APK路径> com.tencent.mobileqq` → `enabled=1`、`scope_request_blocked=0`、scope=`com.tencent.mobileqq`、`wal checkpoint: ok`；用 SQLite backup API 生成一致性单文件，本地 sha256 `c84915eae957bba19face0145686cfdac3c8c6204aa23c6613876ecaafc3c466`，推回设备后 `sha256sum` 一致；删除旧 WAL/SHM，`adb reboot` → `boot_completed=1`（16s）。
- 已确认 `versionCode=36 / versionName=1.1.3`，执行 `adb shell am force-stop com.tencent.mobileqq` 并 `adb logcat -c`。
- 21:09 启动取证（用户授权由 AI 自行打开）：`adb shell input keyevent KEYCODE_WAKEUP` + `wm dismiss-keyguard` + `monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1`；`mCurrentFocus=com.tencent.mobileqq/.activity.SplashActivity`，ModernQQ 日志出现 `onModuleLoaded` / `onPackageReady` / `loadRecentChats: 9 conversations, avatars=8, c2cAvatars=6/7, groupAvatars=2/2`，FATAL EXCEPTION 0 条；截图 `/tmp/modernqq-p1-open.png` 显示 ModernQQ 会话列表。尚未做双返回人工点按验收，未 commit/push。

### 20:19 Open issues 首轮整理（GitHub 仅标题/标签/评论，未关闭）

- 范围：`HaperWu/ModernQQ` 10 个 open issue；`gh auth status` 确认当前账号 HaperWu。本轮不改代码、不关闭 issue、不新建子 issue（避免一次批量新建约 11 个 issue）。
- 新增标签（3 个）：`needs-verification`（`fbca04`）、`needs-info`（`d4c5f9`）、`tracking`（`1d76db`）；未引入 priority 标签。已核对现有默认标签为 bug / documentation / duplicate / enhancement / good first issue / help wanted / invalid / question / wontfix。
- 标题/标签/评论整理（均保持 open，最新维护者评论为实际发布内容）：
  - #1 → `[Bug] 通知重复/图标、群昵称、频道、相册与相机问题`，`bug`+`needs-verification`；评论说明 v1.1.3 已修项、仍需真实 HMS/OPush 推送验证，并请补 QQ/Android/ROM/UI 与 `logcat`。
  - #2 → `[Bug] 聊天页三方卡片打不开与图片不能左右滑`，`bug`+`needs-verification`；说明卡片修复已由 v1.1.3 覆盖、图片左右滑与画廊更早已实现并真机验证过，请用 v1.1.3 复测；通知重复归 #1。
  - #5 → `[Feature] 群聊/群管、等级头衔与 Zygisk 安装`，`enhancement`+`needs-info`；返回手势敏感/连跳并入 #6，请补具体群管能力、入口与版本。
  - #6 → `[Bug] 聊天界面按返回直接退出 QQ`，`bug`+`needs-info`；QQ 9.2.55 暂未复现，请补版本/ROM/手势/录屏/ModernQQ 日志并确认「两次返回退出」开关。
  - #7 → `[Bug] 超长图放大模糊、图片不能左右滑与缺少画廊入口`，`bug`+`needs-verification`；说明长图区域解码、左右滑/画廊（v1.1.2 已验证）现状，请用 v1.1.3 复测三项。
  - #8 → `[Feature] 增加 QQ 农场入口`，`enhancement`；通知重复归 #1，本 issue 只留农场入口，请补进入路径/期望位置/版本。
  - #9 → `[Feature] 支持戳一戳`，`enhancement`+`needs-info`；正文为空，请补入口/交互、版本、双 UI 和文案要求。
  - #10 → `[Feature] 增加 QQ 空间入口与原版半屏图片选择`，`enhancement`+`needs-info`；请分别补流程、版本与 UI；需求明确后可拆两条。
  - #13 → `[Tracking] QQ 9.3.75 / v1.1.0 实测问题汇总（17 项）`，`bug`+`tracking`；先 tracking 不关闭，请确认是否在 v1.1.3 仍复现并附日志；w6 归 #1；频道无入口属有意移除、待转文档；H-01/H-02/H-04/H-06/H-07/H-08/H-09 留作代码审计线索；评论里的 patch 上传失败，请开 PR 或重传。
  - #15 → `[Bug] 开启 iOS-like 外观后崩溃，需清 QQ 数据恢复`，`bug`+`needs-info`；请补具体开关（Miuix 悬浮底栏风格 vs 页面切换手势）、版本/ROM、崩溃时机与 FATAL 堆栈；说明只清模块数据未必生效，清 QQ 数据是已验证恢复路径。
- 已执行：`gh label create` ×3、`gh issue edit` ×10、`gh issue comment` ×10；TODO 已同步。代码审计确认：#1-1/#1-3/#2-1 由 v1.1.3 修复，#1-4/#1-5/#1-6/#2-2/#7-1/#7-2/#7-3 更早已实现，#5 返回手势去重在 `HostOwners.kt`；#5 群管/等级头衔/Zygisk、#8 农场、#9 戳一戳、#10 空间/半屏选择器未实现；#15 无配置回退通道。
- 暂未做：关闭任何 issue；拆分 #13 为模块子 issue、#5 为功能 issue、#10/#15 独立需求（等 reporter 回复或用户确认后再做）。

---

### 20:06 P1 修复：双返回计时器在切 Tab / 后台后重置（未提交）

- 来源：接手审查 P1「两次返回退出计时器未在切页/后台重置」；用户选择先处理 P1。范围最小化，只改返回处理逻辑，不改 UI、不改版本号（仍 versionCode 36 / 1.1.3），未 commit/push。
- 修改 `app/src/main/java/io/github/haperwu/modernqq/ui/MainActivity.kt`：
  - 新增导入 `androidx.lifecycle.Lifecycle`、`androidx.lifecycle.LifecycleEventObserver`、`androidx.lifecycle.compose.LocalLifecycleOwner`。
  - `MainScreenBackHandler` 中新增 `DisposableEffect(lifecycleOwner)`，监听生命周期 `ON_PAUSE` / `ON_STOP` 时把 `lastExitBackAt = 0L`。
  - 新增 `LaunchedEffect(mainState.selectedPage, enableDoubleBackExit) { lastExitBackAt = 0L }`，切根 Tab 或开关状态变化后重置计时。
  - 原有逻辑未动：首页第一次返回记录 `SystemClock.uptimeMillis()` 并 Toast `double_back_exit_hint`，`DOUBLE_BACK_EXIT_WINDOW_MS = 2000L` 内第二次返回 `moveTaskToBack(true)`；非首页返回仍先 `animateToPage(0)` 并清计时；默认关闭。
- 构建验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 3s（8 tasks: 1 executed, 7 up-to-date）；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 13s（44 tasks: 8 executed, 36 up-to-date）。无错误，无新警告。
- 产物：当前工作树 release APK 4,897,325 B，sha256 `392f73092ce5ddcf58138a015bb526a8e8536df845d2adeb2d9722504599e769`。
- 未完成：尚未装机、未重注册 LSPosed、未做真机点按验收；测试机当前仍为官方 v1.1.3 包（4,896,225 B / `4e509ffb…`）。人工验收步骤见 TODO 的 P1 项。

### 19:10 接手 AI 完成 v1.1.3 装机与冷启验证

- 设备/基线：`7d047e79`（OnePlus 9 Pro LE2120，Android 16，QQ 9.2.55 / 12840）；安装前模块为 v1.1.2 / versionCode 35。
- 备份：`/tmp/modernqq-lspd-20261231-190754/current/` 保存 LSPosed `modules_config.db`、`-wal`、`-shm`（db sha256 `261548a18123868a33d582bf987f02eec047ba8b1b5633fce83e37f43c52898e`）。`adb -s 7d047e79 install -r app/build/outputs/apk/release/app-release.apk` 成功；安装后核对 `versionCode=36 / versionName=1.1.3`，APK 路径为 `/data/app/~~9eeFXOkLqY-6B7vA8CaPFg==/io.github.haperwu.modernqq-8V4WRBY9SeUdG7I1wzeLgw==/base.apk`。
- LSPosed 重注册：在备份副本上运行 `python3 tools/lspd_enable.py ... io.github.haperwu.modernqq <新APK路径> com.tencent.mobileqq`（`enabled=1`、`scope_request_blocked=0`、scope=`com.tencent.mobileqq`，`wal checkpoint: ok`）；再用 SQLite backup API 生成一致性单文件并推回，设备端校验 `sha256sum = b042bd05514d8f0c2a188ca269f3cca296c6c9f48faf2daabf9bc3b1d5498bf4`，删除旧 WAL/SHM 后重启，`sys.boot_completed=1`。本轮按更稳流程操作，避开 `tools/install_and_enable.sh` 只推主库并删除 WAL/SHM 的丢配置风险。
- 冷启验收（`am force-stop com.tencent.mobileqq` 后由用户从桌面点开 QQ）：`topResumedActivity=com.tencent.mobileqq/.activity.SplashActivity`；截图 `/tmp/modernqq-v113.png` 显示 ModernQQ 会话列表（9 个会话）；`ModernQQ` 日志 `loadRecentChats: 9 conversations, avatars=8, c2cAvatars=6/7, groupAvatars=2/2`；`FATAL EXCEPTION` 未命中，crash buffer 中 QQ 记录 0 条。启动期 `onPackageReady` 行未出现在当前 256 KiB logcat 缓冲中，但 UI 与 `loadRecentChats` 桥日志证明模块已生效。
- 通知链路观察：19:50:33 收到 QQ游戏中心公共服务消息后，`ModernQQ` 记录两次 `notify: post`（count=1 id=-253658895；count=2 id=-253658896），同时 QQ 自身 `BaseAIOUtils [checkUinValid]: java.lang.Throwable: uin invalid 0` 经 `QqBridge.ensureConversationUi` 反射链打出 info 堆栈；无崩溃，通知正常弹出。记录为观察项，不据此判定回归失败。
- 仍未验证：真实 HMS/OPush 推送不重复、通知小图标、通知内群聊昵称、三方 ARK 卡片跳转；这些需要真实消息触发。前序 v1.1.2/35 上的「两次返回退出」、群昵称、图片左右滑/画廊已有 HANDOFF 17:12/17:52 的设备验证记录，本轮未重复点按。

### 18:20 发布 v1.1.3（versionCode 36）

- 包含内容：设置「两次返回退出」（HANDOFF 17:12）与 issue #1/#2/#7 修复（HANDOFF 17:52）。
- 版本：`app/build.gradle.kts` → `versionCode = 36` / `versionName = "1.1.3"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=1.1.3` / `versionCode=36`。
- 构建：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 15s（44 actionable tasks: 20 executed, 24 up-to-date）；APK 4,896,225 B，sha256 `4e509ffb072a8bbe0829fdfea0ff281d5637cec5d8cd7d11aa047039577730a7`。
- 提交与推送：`fefa29e release: v1.1.3 (versionCode 36)`，tag `36-1.1.3`。直连 github DNS 解析到 57.155.223.240 不可达，`git push` 两次超时/SSL EOF；使用 `git -c http.curloptResolve=github.com:443:140.82.113.3 push origin main` 与同 tag 推送成功；`git -c http.curloptResolve=... ls-remote origin main refs/tags/36-1.1.3` 确认 main 与 tag 均为 `fefa29e093218584a582f6eabe160feb5174d253`。
- 两仓库 release 均含 `ModernQQ-v1.1.3.apk`（4,896,225 B，sha256 `4e509ffb072a8bbe0829fdfea0ff281d5637cec5d8cd7d11aa047039577730a7`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.1.3 (versionCode 36)`，https://github.com/HaperWu/ModernQQ/releases/tag/36-1.1.3）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.1.3`，镜像自动生成，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/36-1.1.3）。
- 装机验证：本轮结束时 `adb devices` 无设备（7d047e79 不在线，重启 adb server 后仍无），**未做 v1.1.3 装机验证**；手机重新连上后需 `adb install -r` + LSPosed 重注册（`tools/lspd_enable.py`）并回归「两次返回退出」与 #1/#2/#7 项。

### 17:52 处理 issue #1、#2、#7（未提交，版本仍 35 / 1.1.2）

- 需求（m38144）：处理 issue #1（系统推送通知逻辑）、#2（聊天页面内的问题）、#7（图片展示问题）。
- #1-1 推送重复 + 通知图标：`NativeNotifyHook.SUPPRESS_CHANNELS` 与 `QqBridge.NATIVE_CHAT_CHANNELS` 加入 `CHANNEL_ID_THIRD_PUSH_MSG`（QQ 系统通知设置里的「新消息通知」channel，厂商推送 HMS/OPush 走这里）；`QqBridge.timNotificationIconRes()` 改用宿主 `notifyContext()` 的包名/资源查 `qui_notify`/`notification_icon`/`qq_notification_icon`/`icon_recent_lbs_hello_notify_small`/`notification_icon_small`（drawable/mipmap），兜底 `applicationInfo.icon` 再 `stat_notify_chat`。
- #1-3 群聊发送者显示 QQ 号：`QqBridge.resolveSenderDisplayName(record, chatId, senderUid, senderUin, isGroup)` 新增，跳过与 QQ 号相同的占位值；群聊回查 `groupMembersCache[groupCode]?.list`（uid 或 uin 匹配）取群名片/昵称，单聊回落 peerName；已接入 `mapMsgRecord` 与 `notifyPreview(record, chatId)`（调用点传 chatId）。
- #2-1 三方卡片打不开：`ChatDetailScreen.openArkCard` 改为 http(s) 链接一律先走 `ExternalLink.open`（Custom Tabs / QQ 浏览器）成功即返回，失败再交宿主 `openArkUrl`；非 http 的 QQ scheme 才走 `openArkUrl`/`openArkJumpUrl`，失败打日志（QQ JumpActivity 对普通网页链接经常静默销毁）。lua 卡片仍优先 `ExternalLink.openInQq`。
- #1-2（频道显示）、#1-4（相册 QQ 图片编辑器）、#1-5（预测性返回）、#1-6（相机临时照片自动删除）与 #7-1（超长图放大清晰度/区域解码）、#2-2/#7-2（左右滑切换图片）、#7-3（多媒体按钮画廊）经核对已在 v0.9.6 起的版本实现（`chat_image_edit`、`deleteSource`、`ChatImageGalleryOverlay`/`HorizontalPager`/区域解码均落于 01a203b），本轮未改。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 14s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 13s；APK 4,896,229 B，sha256 `db545c47f2b54e8936e2f5db3bcd837b03463fa43ab94bc24dc64e8f48e044d8`。
- 装机 `7d047e79`：`./tools/install_and_enable.sh 7d047e79` 的安装成功（versionCode=35 / 1.1.2 未变），但第 4 步 LSPosed DB 拉取为空；改为 su 把手动 `/data/adb/lspd/config/modules_config.db*` 拷到 `/data/local/tmp/modernqq-config.db*` 后 `adb pull`，运行 `tools/lspd_enable.py ... com.tencent.mobileqq`（enabled=1、scope 正确、wal checkpoint ok）→ 推回并删除 wal/shm → reboot → `boot_completed=1`；冷启 QQ：`onPackageReady`、`loadRecentChats: 9 conversations`、`FATAL_QQ=0`。
- 真机验证：群聊 PenOSCrack 中发送者显示昵称「猪咪 / 挽风屿你 大肥鱼他爸 / [X7p]Kaelan」而非 QQ 号（`/tmp/fx2.png`）；Haper 会话点第一张图片后左滑切到第二张（`/tmp/fx4.png` → `/tmp/fx5.png`）；图片查看器点九宫格按钮打开「聊天图片与视频（7）」（`/tmp/fx9.png`）。推送重复/通知图标/通知内群昵称需真实 HMS 推送消息触发后再验收。

### 17:12 设置新增「两次返回退出」（未提交）

- 需求（m37988）：在设置添加「两次返回退出」类功能——在主页消息页返回第一次弹出 Toast，再按一次才退出。
- 修改：
  - `data/repository/SettingsRepository.kt` / `SettingsRepositoryImpl.kt`：新增 `enableDoubleBackExit`（prefs key `enable_double_back_exit`，默认 false），并加入 `UI_SETTINGS_KEYS` 监听集合。
  - `ui/screen/settings/SettingsUiState.kt`、`ui/viewmodel/SettingsViewModel.kt`：新增 `enableDoubleBackExit` 状态与 `setEnableDoubleBackExit`。
  - `ui/screen/colorpalette/ColorPaletteUiState.kt`、`ColorPaletteScreen.kt`：`onSetEnableDoubleBackExit` action 接线。
  - `ColorPaletteScreenMiuix.kt`（SwitchPreference + ArrowBack 图标）与 `ColorPaletteScreenMaterial.kt`（SegmentedSwitchItem）双 UI 新增「两次返回退出」开关。
  - `ui/viewmodel/MainActivityUiState.kt` / `MainActivityViewModel.kt`：透传 `enableDoubleBackExit`；`ui/ModernQQRoot.kt` 传给 `MainScreen`。
  - `ui/MainActivity.kt`：`MainScreen` 增加 `enableDoubleBackExit` 参数；`MainScreenBackHandler` 在 `Route.Main && backStackSize()==1` 且 `selectedPage==0` 且开关开启时启用返回处理器——第一次返回记录时间并 `Toast`「再按一次返回退出」，`DOUBLE_BACK_EXIT_WINDOW_MS = 2000L` 内再按一次 `activity.moveTaskToBack(true)`；非首页页返回仍先 `animateToPage(0)`。
  - `res/values/strings.xml`：`settings_enable_double_back_exit`、`settings_enable_double_back_exit_summary`、`double_back_exit_hint`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 29s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 19s；APK 4,896,009 B，sha256 `55fd9fc674fb5c10d89dac58ed39b5e9c33b77c91995ae4d5b196728ae011118`（版本未 bump，仍 35 / 1.1.2）。
- 装机 `7d047e79`：`adb install -r` Success → LSPosed 重注册（`/data/app/~~S9vKW7LAhhu4MGWXMelcHg==/io.github.haperwu.modernqq-AI2ul1MHdXzpgyL7ej6tjg==/base.apk`，enabled=1、scope=com.tencent.mobileqq）→ reboot → `boot_completed=1`；`FATAL_QQ=0`。
- 真机验证：主题设置页出现「两次返回退出」开关（截图 `/tmp/db2.png`）；开启后消息首页按一次返回出现 Toast「再按一次返回退出」且停留在 QQ（`/tmp/db4.png`）；2 秒内再按一次返回 → 焦点变为 launcher（已退出）；验证后已把开关恢复为关闭（`/tmp/db6.png`）。

### 16:10 v1.1.2 装机与发布记录

- 提交：`7fb353f release: v1.1.2 (versionCode 35)`，tag `35-1.1.2`；首次 push 网络超时，重试成功；`git ls-remote origin` 确认 main 与 tag 均为 `7fb353ffbab176aa5443c39d314a91432017f777`。
- 两仓库 release 均含 `ModernQQ-v1.1.2.apk`（4,894,957 B，sha256 `271e097ca68162b6cf0386fad8c01ff362dde70ac579f810ba4f536abadcee4e`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.1.2 (versionCode 35)`，https://github.com/HaperWu/ModernQQ/releases/tag/35-1.1.2）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.1.2`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/35-1.1.2）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；LSPosed 重新注册（`/data/app/~~AeoOynZJmKQojTiAl7nDfA==/io.github.haperwu.modernqq-_iQ4KgSij_QRRlOcNyxDlg==/base.apk`，enabled=1、scope=com.tencent.mobileqq）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=35 versionName=1.1.2`；冷启 QQ：焦点 `SplashActivity`、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v112.png`。

### 16:05 发版 v1.1.2（versionCode 35）

- 包含 issue #12 修复（Miuix iOS-like 悬浮底栏点不到「我的」）。
- 构建：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 13s；APK 4,894,957 B，sha256 `271e097ca68162b6cf0386fad8c01ff362dde70ac579f810ba4f536abadcee4e`。

### 15:58 修复 issue #12：Miuix iOS-like 玻璃底栏点不到「我的」（未提交）

- 根因（issue #12）：`FloatingBottomBar` 在模糊模式下于主 Row 之上叠了一层 `alpha(0f)` 的复制 Row（折射/着色层），复制 Row 再次调用 `content(::activateTab)`；`BottomBarMiuix` 给 Profile 项挂了 `longPressTab`（带 `pointerInput`）。透明复制层命中「我的」却只做长按检测、不处理短按，主底栏的 pointerInput 收不到事件 → 短按无反应；消息/联系人无指针修饰符所以正常，滑动走主 Row 拖拽也正常。
- 修复（2 文件，+8/-6）：
  - `ui/component/FloatingBottomBar.kt`：`content` 回调签名改为 `@Composable RowScope.((Int) -> Unit, Boolean) -> Unit`（第二参 `isSample`）；主 Row（L401）传 `false`，模糊复制 Row（L435）与非模糊指示器复制 Row（L521）传 `true`。
  - `ui/component/bottombar/BottomBarMiuix.kt`：iOS-like 分支 lambda 接 `(activateTab, isSample)`，仅 `!isSample && index == BottomBarDestination.Profile.ordinal` 时挂 `Modifier.longPressTab(onProfileLongPress)`；附注释说明复制层不能挂指针输入。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 2s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 2s；APK 4,894,949 B，sha256 `48b66914ad7e19c3325b7c26bcea94bd88f7e6e99579fd2e228203f58e047c3f`（版本未 bump，仍 34 / 1.1.1）。
- 装机 `7d047e79`：`adb install -r` Success → LSPosed 重注册（新路径 `/data/app/~~5tZYbl5QSnsE4ECzG3SOQA==/io.github.haperwu.modernqq-kgD0vZgJI2Ww7dWOrEGwog==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1`；冷启 QQ：`compose lifecycle -> RESUMED`，`FATAL_QQ=0`。
- 真机验证（临时开启主题设置「悬浮底栏 + 模糊 + iOS-like」）：主界面底栏点「消息」→ 切到消息页，再点「我的」→ 切到我的页（修复前点「我的」无反应）；验证后已恢复原设置（悬浮底栏关、模糊关、风格 Glass），见 `/tmp/fb2.png`、`/tmp/fb3.png`、`/tmp/rs5.png`。

### 15:05 v1.1.1 装机与发布记录

- 合并 PR #11（asdukw，QQ 9.3.95 / Android 17 生命周期 hook 适配）：PR 基于 `cb73268` 与 main 的 `HANDOFF.md` / `TODO.md` 冲突；代码（`QqUiHook.kt`）与 `docs/QQ适配.md` 无冲突，已 `git apply` 到 main 并手工并入文档条目。
- 提交：`ebd9624 release: v1.1.1 (versionCode 34)`，tag `34-1.1.1`；main 与 tag 均已 push 到 origin。
- 两仓库 release 均含 `ModernQQ-v1.1.1.apk`（4,895,021 B，sha256 `4129e7c7ca673e8f9810212cb0620d7ce7bee28ea8bc99ab4ce2437d7c1af824`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.1.1 (versionCode 34)`，https://github.com/HaperWu/ModernQQ/releases/tag/34-1.1.1）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.1.1`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/34-1.1.1；由镜像自动生成，digest 与本地一致）。
- 构建：`:app:compileDebugKotlin` → BUILD SUCCESSFUL in 24s；`:app:assembleRelease` → BUILD SUCCESSFUL in 1m 23s。
- 装机（`7d047e79`）：`adb install -r` → `Success`；LSPosed 重注册（`/data/app/~~ggGeQSQhIGB0cy4O7fXDSQ==/io.github.haperwu.modernqq-diHC1xEPXseP4lInhKX0XA==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=34 versionName=1.1.1`；冷启 QQ 日志：`hookHostLifecycle mqq.app.AppActivity: onResume/onWindowFocusChanged/onStop/onDestroy`、`hookHostLifecycle com.tencent.mobileqq.activity.SplashActivity: onWindowFocusChanged/onDestroy`、`hosted compose ui on com.tencent.mobileqq.activity.SplashActivity, moduleRes=true`、`loadRecentChats: 10 conversations …`，`FATAL_QQ=0`。

### 16:12 feat/qq-9.3.95：适配 QQ 9.3.95（Android 17）UI 接管未挂载（PR #11）

- 现象：模块与全部 hook 正常安装、日志有 `host com.tencent.mobileqq 9.3.95 (17218)`，但无 `hosted compose ui` / 无登录重试日志，界面保持 QQ 原生。
- 根因：只 hook 框架 `Activity.onResume` / `Activity.onWindowFocusChanged` 在 Android 17 + QQ 9.3.95 上抓不到回调；QQ 的 `mqq.app.AppActivity` 自己声明了 `onResume`，`com.tencent.mobileqq.activity.SplashActivity` 自己声明了 `onWindowFocusChanged`。
- 修复：`xposed/QqUiHook.kt` 的 `hookHostLifecycle` 在保留 onStop/onDestroy 的基础上补 hook 宿主声明的 `onResume` / `onWindowFocusChanged`（`mqq.app.AppActivity`、`SplashActivity`），复用 `onActivityEvent` 并加 300ms 去重（宿主调 super 时框架/宿主两条 hook 都命中）；新增 `hookHostLifecycle <class>: ...` 日志。`docs/QQ适配.md` 同步补充升级注意点。
- 构建/验证（作者 PR 记录，基于 `cb73268`）：`:app:compileDebugKotlin` / `:app:assembleRelease` 均 BUILD SUCCESSFUL（APK 4,890,905 B，sha256 `fbdc8e0015b3aa64687fa83ab86f40905799b9f9875571e22be80da65b29a576`，debug 签名）；真机 3B164300U8A00000 / Android 17 / QQ 9.3.95 冷启日志 `hookHostLifecycle mqq.app.AppActivity: onResume/onWindowFocusChanged/onStop/onDestroy`、`hookHostLifecycle ...SplashActivity: onWindowFocusChanged/onDestroy`、`host com.tencent.mobileqq 9.3.95 (17218)`、`hosted compose ui on ...SplashActivity, moduleRes=true`，`uiautomator dump` 见 `ComposeView`，`loadRecentChats: 104 conversations`、`loadContacts: 152 friends`、`FATAL_QQ=0`。
- 备注：ColorOS `LOG_FLOWCTRL` 有每进程 300 行配额（冷启动日志洪峰会丢弃部分行，例如 `hosted compose ui` 偶尔被丢）；用 `uiautomator` 的 ComposeView + 截图交叉确认。
- 并入方式：PR 基于 `cb73268` 与 main 的 `HANDOFF.md`/`TODO.md` 冲突；代码与 `docs/QQ适配.md` 无冲突，已 `git apply` 到 main，文档条目手工并入下方历史。并入当前 main（`e785d75`）后在临时 worktree 跑 `:app:compileDebugKotlin` → BUILD SUCCESSFUL in 1m 7s。

### 21:52 v1.1.0 装机与发布记录

- 提交：`6bed714 release: v1.1.0 (versionCode 33)`，tag `33-1.1.0`；main 与 tag 均已 push 到 origin 并核对指向 `6bed7148938826d06cf42175a11f9933e476e89a`。
- 两仓库 release 均含 `ModernQQ-v1.1.0.apk`（4,892,641 B，sha256 `7f4c2161c21f51cbc0f90725a04f6777e87ac57cf69554d5396700884f880aeb`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.1.0 (versionCode 33)`，https://github.com/HaperWu/ModernQQ/releases/tag/33-1.1.0）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.1.0`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/33-1.1.0；首次创建时模块仓库镜像 tag 尚未同步导致 404，待 tag 出现后重试成功）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；LSPosed 重注册（`/data/app/~~62DaRQNJAlnIFoUplRFXJA==/io.github.haperwu.modernqq-lDQGiJA54qjudxYDoI1l4w==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=33 versionName=1.1.0`；冷启 QQ：`onPackageReady`、`loadRecentChats: 9 conversations …`、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v110.png`。

### 21:40 撤回重新编辑：多条撤回互不覆盖（未提交）

- 需求（m37425 / m37426）：新消息撤回后旧消息的「重新编辑」也会消失。
- 根因：`RecallReeditStore` 每个 chatId 只存一条 `_tip` / `_text`，新撤回覆盖旧撤回；`ChatDetailScreen` / 两套 UI 也只传单个 `RecallReedit`。
- 修改：
  - `RecallReeditStore.kt` 改为按 chatId 存 JSON 映射「灰条消息 id → 原文」，每群最多保留 50 条；`load` 返回 `Map<String, String>`，`save(context, chatId, tipMessageId, text)` 合并写入。
  - `ChatDetailScreen.kt`：状态改为 `recallReedits: Map<String, String>`；撤回成功后追加到 map 并落盘；向两套 UI 传 `recallReedits`。
  - `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：参数改为 `recallReedits`；`onRecallReedit: (String) -> Unit` 接收原文；`ChatMessageItem*` 改为 `recallReeditText` + `onRecallReedit: ((String) -> Unit)?`，按每条灰条各自取值。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 8s；APK 4,892,637 B，sha256 `5874e0557aab468274cfbfdbf7d3204efcc3c3da3c7b1a7a0f3531bdb09af554`（未 bump，仍 32 / 1.0.6）。
- 装机 `7d047e79`：install Success → LSPosed 重注册（新路径 `/data/app/~~3u9GxLUp_YsPlsqBcnwWWA==/io.github.haperwu.modernqq-u6XyWQGK-aIimVt3qIJSOA==/base.apk`）→ reboot → `boot_completed=1`；`versionCode=32 versionName=1.0.6`；冷启 QQ 焦点 `SplashActivity`、`FATAL_QQ=0`；截图 `/tmp/rr4.png`。

### 21:35 撤回重新编辑持久化（未提交）

- 需求（m37399）：「退出聊天后重新进入重新编辑就没了」。
- 实现：
  - 新增 `ui/screen/chat/RecallReeditStore.kt`：SharedPreferences `modernqq_recall_reedit`，按 `chatId` 保存 `_tip`（撤回灰条消息 id）与 `_text`（被撤回原文），`load/save` 均 `runCatching`。
  - `ChatDetailScreen.kt`：`recallReedit` 初值改为 `RecallReeditStore.load(context, chat.id)`；撤回成功后同时 `RecallReeditStore.save(context, chat.id, reedit)`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 4s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 4s；APK 4,892,845 B，sha256 `38642c3245f65996cab63a6a2f62c2e2daf9face088eb2f2c3a75b63986fd621`（未 bump，仍 32 / 1.0.6）。
- 装机 `7d047e79`：install Success → LSPosed 重注册（新路径 `/data/app/~~j0-tqgnkxZK-N-FTaWtdjQ==/io.github.haperwu.modernqq-YwqYBqsOlRloPcoaGGGxxQ==/base.apk`）→ reboot → `boot_completed=1`；`versionCode=32 versionName=1.0.6`；冷启 QQ 焦点 `SplashActivity`、`FATAL_QQ=0`；截图 `/tmp/rr3.png`。

### 21:25 重新编辑放进灰色框里（未提交）

- 需求（m37373）：重新编辑放进灰色框里。
- 修改：`ChatDetailMaterial.kt` 的 `SystemMessageMaterial` 与 `ChatDetailMiuix.kt` 的 `SystemMessageMiuix` 去掉外层 Row，把「重新编辑」可点文本放进灰条 Surface/Box 内部，与灰条文字同一行，内边距统一由灰条容器提供。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 6s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 4s；APK 4,889,697 B，sha256 `a66fb851279621b20996493ecabc859d681fede6bb1a9a24da0f8d484dd0d8b2`（未 bump，仍 32 / 1.0.6）。
- 装机 `7d047e79`：install Success → LSPosed 重注册 → reboot → `boot_completed=1`；版本 `versionCode=32 versionName=1.0.6`；冷启 QQ 日志 `ModernQQ: loadContacts: 3 friends`、`msfWake: cancel chain (app foreground)`，`FATAL_QQ=0`；截图 `/tmp/rr2.png`。

### 21:05 撤回消息「重新编辑」（未提交）

- 需求（m37192）：撤回重新编辑功能。
- 实现：
  - `ui/screen/chat/ChatDetailScreen.kt`：新增 `internal data class RecallReedit(val tipMessageId: String, val text: String)`；`onRecallMessage` 在撤回前记录自己 TEXT 消息文本与旧消息 id 集合，撤回成功并 reload 后查找新增/同 id 的「撤回」SYSTEM 灰条，记录 `recallReedit` 状态并传给两套 ChatDetail。
  - `ui/screen/chat/ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：新增参数 `recallReedit`；`onRecallReedit` 把原文写回 `composer.onTextChange`、清 `@` 目标、收起面板、`chatInputFocusRequester.requestFocus()` + `imeController.requestShow("recall-reedit")`；`ChatMessageItem*` 把匹配灰条的 `onReedit` 传给 `SystemMessage*`。
  - `SystemMessageMaterial` / `SystemMessageMiuix` 新增 `onReedit`，在「撤回」灰条右侧显示主色「重新编辑」可点文本。
  - `res/values/strings_chat.xml` 新增 `chat_recall_reedit`（重新编辑）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 12s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 8s；APK 4,891,913 B，sha256 `75551bfbbb64f1740e89605855e7f531dcfc5871dfa928571a474ca02504f075`（版本未 bump，仍 32 / 1.0.6）。
- 装机 `7d047e79`：`adb install -r` Success → LSPosed 重注册（新路径 `/data/app/~~Nl9CBg-LzIrbOPEathAmTQ==/io.github.haperwu.modernqq-Rl-QuQSaP7qEyXMD8104Sg==/base.apk`）→ reboot → `boot_completed=1`；冷启 QQ：`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/rr1.png`。

### 20:40 频道列表去掉「[无消息]」（未提交）

- 需求（m37129）：频道去掉“[无消息]”。
- 根因：`QqBridge.mapRecentContact` 对 abstract 为空的会话统一兜底 `"[无消息]"`，QQ 频道（guild，chatType=16）摘要始终为空，因此列表每行都显示 `[无消息]`。
- 修改：
  - `xposed/QqBridge.kt`（~4865）：`ifBlank` 兜底改为 `when { isTroopAssistant -> "点击查看收进群助手的群消息"; isGuild -> ""; else -> "[无消息]" }`。
  - `ui/screen/chat/ChatMaterial.kt`（`ChatListRowMaterial` 的 `supportingContent`）与 `ui/screen/chat/ChatMiuix.kt`（列表行摘要 `Text`）改为摘要为空时不渲染摘要行（两套 UI 同步）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 33s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 21s；APK 4,889,861 B，sha256 `29f10ed1f250e9892c1916acbbffb17585324c5ba9f8de15d160417533bd1905`（版本未 bump，仍 32 / 1.0.6）。
- 装机 `7d047e79`：`adb install -r` Success → LSPosed 重注册（新路径 `/data/app/~~iqsM7FHt2PEdypQqsLBLVw==/io.github.haperwu.modernqq-X5-JjxgtsFKS1mLBn6Dj0g==/base.apk`，enabled=1、scope=com.tencent.mobileqq）→ reboot → `boot_completed=1`；冷启 QQ：`loadRecentChats: 9 conversations`、`FATAL_QQ=0`；截图 `/tmp/gd1.png`：腾讯QQ频道# 行不再显示 `[无消息]`，摘要行收起，其余会话（如 PenOSCrack 交流群无摘要时仍显示 `[无消息]`）不变。

### 16:00 v1.0.6 装机与发布记录

- 提交：`a3b4524 release: v1.0.6 (versionCode 32)`，tag `32-1.0.6`；main 与 tag 均已 push 到 origin。
- 两仓库 release 均含 `ModernQQ-v1.0.6.apk`（4,889,829 B，sha256 `e9e02f8d4d15385fb54499d5fb77c50bc81c09f4d61356be3033d5c213807fa3`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.0.6 (versionCode 32)`，https://github.com/HaperWu/ModernQQ/releases/tag/32-1.0.6）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.6`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/32-1.0.6）；模块仓库首次创建 release 上传资源报 404，重试成功（两仓库资源 digest 与本地一致）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；LSPosed 重新注册（新路径 `/data/app/~~ryAuOkYh38OVmsMA7n65xg==/io.github.haperwu.modernqq-YjSMBDDe7rZpsgbDiLOIdg==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=32 versionName=1.0.6`；冷启 QQ：`loadRecentChats: 9 conversations, avatars=8, c2cAvatars=6/7, groupAvatars=2/2`、`FATAL_QQ=0`；截图 `/tmp/v106.png`。

### 15:56 v1.0.6 发版记录

- 版本：`versionCode = 32` / `versionName = "1.0.6"`；`module.prop` → `version=1.0.6` / `versionCode=32`。
- `./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 13s；APK 4,889,829 B，sha256 `e9e02f8d4d15385fb54499d5fb77c50bc81c09f4d61356be3033d5c213807fa3`。
- 发布内容（v1.0.5 之后）：
  - 通知选项新增「不推送 @全体成员」开关；开启后可设置「例外群聊」名单（这些群的 @全体成员 仍正常推送）。
  - 内核通知、MiPush 离线推送、`:MSF` 待机通知三条路径均支持静默，静默时记录日志。
  - 例外群聊独立子页（Material / Miuix 两套 UI），群聊免打扰内「收进群助手」相关逻辑保持不变。

### 15:50 通知选项：不推送「@全体成员」+ 例外群聊（随 v1.0.6 发布）

- 需求（m36749）：通知选项中添加「不推送 @全体成员」（群聊 @全体成员 不推送），并提供设置例外（可推送 @全体成员 的群聊）。
- 设置层：
  - `data/repository/SettingsRepository.kt`：新增 `notificationSuppressAtAll: Boolean`、`notificationAtAllExceptions: Set<String>`。
  - `data/repository/SettingsRepositoryImpl.kt`：新增 `KEY_NOTIFICATION_SUPPRESS_AT_ALL = "notification_suppress_at_all"`、`KEY_NOTIFICATION_AT_ALL_EXCEPTIONS = "notification_at_all_exceptions"`（集合按 `|` 拼接存成单字符串，便于 XML 兜底与 `SettingsSyncReceiver` 同步）。
  - `ui/screen/settings/SettingsUiState.kt`：新增两个字段；`SettingsScreenActions` 新增 `onSetNotificationSuppressAtAll`、`onOpenNotificationAtAllExceptions`。
  - `ui/viewmodel/SettingsViewModel.kt`：新增 `setNotificationSuppressAtAll(enabled)`、`setNotificationAtAllException(chatId, enabled)`（写 repo + 更新 state + `notifyOptionsChanged()`）；`refresh()` 读入新字段。
  - `ui/screen/settings/SettingsScreen.kt`：补齐 action（`onOpenNotificationAtAllExceptions` → `Route.NotificationAtAllExceptions`）。
- 路由与 UI：
  - `ui/navigation3/Routes.kt`：新增 `Route.NotificationAtAllExceptions`；`ui/ModernQQRoot.kt` 注册 `NotificationAtAllExceptionsScreen()`。
  - `ui/screen/settings/NotificationOptionsScreen.kt`：两套 UI 在「回复后清除历史」后新增开关「不推送 @全体成员」；开启后出现「例外群聊」入口（Material `SegmentedListItem`，Miuix `ArrowPreference`），点击进入例外页。
  - 新增 `ui/screen/settings/NotificationAtAllExceptionsScreen.kt`：两套 UI（Material `ExpressiveScaffold` + `LazyColumn` + `TonalCard` + `ExpressiveSwitch`；Miuix `Scaffold` + `groupedCardItems` + `SwitchPreference`），列出 `LiveChats` 中的群聊（含名单里不在当前会话列表的残留 id）供勾选例外。
  - `res/values/strings_settings.xml`：新增 `settings_notification_suppress_at_all(_summary)`、`settings_notification_at_all_exceptions(_summary)`、`settings_notification_at_all_exceptions_note`、`settings_notification_at_all_exceptions_empty`。
- 桥接层（`xposed/QqBridge.kt`）：
  - 新增 `readNotificationSettingString`（与 int/bool 相同的三级读取链：HostSettingsPrefs → `modernqq_host.xml` 正则 → 模块远端偏好）。
  - 新增 `isNotificationSuppressAtAllEnabled()`、`isNotificationAtAllException(chatId)`、`shouldSuppressAtAllNotification(chatId)`（开启开关且不在例外名单）。
  - 新增 `isAtAllText(vararg)`（文本含 `@全体成员`，用于 MiPush/待机通知）、`isAtAllRecord(record)`（扫描 `TextElement.atType & AT_TYPE_ALL`、内容含 `@全体成员`、`MsgRecord.atType & AT_TYPE_ALL`）、`shouldSuppressStandbyAtAll(info)`。
  - `maybePostMessageNotification`：在 `preview.isMe` 之后检查 `shouldSuppressAtAllNotification(chatId) && isAtAllRecord(record)` → 打日志 `notify: skip at-all chat=...` 并 return（此前已更新 `lastModuleHandleAt`，`NativeNotifyHook` 持有的原生通知 4s 后会被判为「已被模块处理」而丢弃）。
  - `postMiPushNotification`：`chatId != null && shouldSuppressAtAllNotification(chatId) && isAtAllText(title, content)` → 日志 `notify: mipush skip at-all chat=...`，返回 false。
  - `xposed/NativeNotifyHook.kt`：待机通知 `standby != null` 时先判 `shouldSuppressStandbyAtAll(standby)` → 日志 `notify: suppress standby at-all ...`，`return@intercept null` 直接吞掉原生通知。
- 构建：
  - `./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 41s（修复后 2s）。
  - `./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 42s；APK 4,889,817 B；sha256 `2044dc42381704f01269b7c4deff79b198343ef0240e9f5e69c613e860e3a20c`（版本未 bump，仍 31 / 1.0.5）。
- 装机 `7d047e79` 验证：`adb install -r` Success → LSPosed 重注册（新路径 `.../io.github.haperwu.modernqq-ZZhLNE3R7xOvkXOmTO6mVw==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1` → 冷启 QQ `loadRecentChats: 9 conversations`、`FATAL_QQ=0`。
  - 设置 → 通知选项：可见「不推送 @全体成员」开关（`/tmp/op1.png`）；开启后出现「例外群聊」入口（`/tmp/op2.png`）；点开进入例外群聊页，列出 PenOSCrack 交流群等群聊及开关（`/tmp/ex1.png`）。
  - 勾选 PenOSCrack 为例外 → `modernqq_host.xml` 写入 `notification_suppress_at_all=true` 与 `notification_at_all_exceptions=tim_2_961114239`；取消勾选 → 例外清空；关闭开关 → `notification_suppress_at_all=false`（已恢复原状态）。
  - 未实测真实 @全体消息触发（需群内有人发 @全体成员）。

### 13:45 v1.0.5 装机与发布记录

- 提交：`9d6c7cc release: v1.0.5 (versionCode 31)`，tag `31-1.0.5`；首次 push SSL 失败导致远端 tag 被指到旧 main，已 `--force` 重推，`git ls-remote origin` 确认 main 与 tag 均为 `9d6c7cc410ef895565144ffb0f9c8842e55731e5`。
- 两仓库 release 均含 `ModernQQ-v1.0.5.apk`（4,883,229 B，sha256 `a36448211aadc4472a8f6439209a99440def00e9618fbf44d9d6af9b98f54dd2`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.0.5 (versionCode 31)`，https://github.com/HaperWu/ModernQQ/releases/tag/31-1.0.5）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.5`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/31-1.0.5）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；LSPosed 重新注册（`/data/app/~~S82Who0T5qbDdIudySZ95g==/io.github.haperwu.modernqq-jPeZs6tjw1K4sglzpt57Og==/base.apk`，enabled=1、scope=com.tencent.mobileqq）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=31 versionName=1.0.5`；冷启 QQ：焦点 `SplashActivity`、`loadRecentChats: 9 conversations`、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v105.png`。

### 12:25 群聊免打扰后新增「收进群助手」子选项（未提交）

- 需求（m36545）：群聊添加到免打扰后出现子选项「收进群助手」。
- 桥接（QqBridge.kt）：
  - 抽取 `groupMsgMaskByName(name)`（NOTIFY/RECEIVE/ASSISTANT/SHIELD），`groupMsgMask(muted)` 复用之。
  - 新增 `isGroupInAssistant(chatId): Boolean?`：群聊读 `groupMuteCache` 的 maskName / `TroopInfo.troopmask`，未知时 `batchQueryGroupMuteMasks` 现查；ASSISTANT→true，NOTIFY/RECEIVE/SHIELD→false。
  - 新增 `setGroupInAssistant(chatId, inAssistant)`：`IKernelGroupService.setGroupMsgMask(groupCode, ASSISTANT|RECEIVE)`（ASSISTANT=收进群助手且不提醒；RECEIVE=仅免打扰），`IOperateCallback code==0` 为准；成功后更新 `groupMuteCache`（muted=true, maskName）、清 `chatInfoCache[chatId]`、`refreshChatsSoon()`；失败返回 false + 日志。
  - `setChatMuted` 群分支成功后同步写 `groupMuteCache` 并清 `chatInfoCache`；关免打扰（NOTIFY）会把群移出群助手。
  - `buildFallbackChat` 为不在主列表的群（含已收进群助手）按 mask 还原 `isMuted`，避免群助手内打开 ChatInfo 时免打扰显示为关闭、子选项消失。
  - `QqChatSettingSource` 实现 `isGroupInAssistant` / `setGroupInAssistant`。
- 数据源（AppDataSources.kt）：`ChatSettingSource` 新增带默认实现的 `isGroupInAssistant` / `setGroupInAssistant`（独立 App 不崩）。
- 两套 UI（ChatInfoMaterial.kt / ChatInfoMiuix.kt）：仅 `chat.isGroup && muted` 时在「消息免打扰」下方显示「收进群助手」开关（Material 用 `Icons.Filled.AllInbox`，Miuix 用 `MiuixIcons.Community`），带说明文字；状态在免打扰开启时 IO 读取，切换走 `updateChatSetting` 乐观更新+失败回滚；`strings.xml` 新增 `chat_info_assistant` / `chat_info_assistant_summary`。
- 构建：compileDebugKotlin BUILD SUCCESSFUL in 32s / 13s；assembleRelease BUILD SUCCESSFUL in 1m 16s → 4,883,253 B sha256 `057a07ee…`；修复 fallback 后 1m 11s → 4,883,233 B sha256 `35c7c5c6f23836051a6ba7211c5044b33edcd09684372a8d6b558bf390252dba`（版本未 bump，仍 30 / 1.0.4）。
- 装机 `7d047e79` 验证（adb install -r → LSPosed 重注册 → reboot）：
  - 12:13 打开 PenOSCrack 群 > 聊天信息 > 打开「消息免打扰」→ 出现「收进群助手」子开关（截图 `/tmp/ga4.png`）；`chatSetting: setChatMuted(tim_2_961114239, muted=true) ok=true code=0`。
  - 12:14 打开「收进群助手」→ `setGroupInAssistant(tim_2_961114239, inAssistant=true) ok=true code=0 mask=ASSISTANT`；返回消息列表该群消失、出现「群助手」伪会话（截图 `/tmp/ga6.png`）；群助手页列出该群（`/tmp/ga7.png`）。
  - 修复后 12:20 从群助手打开该群 ChatInfo → 「消息免打扰」与「收进群助手」均为开（`/tmp/gb2.png`）。
  - 12:22 关闭「收进群助手」→ `inAssistant=false ok=true mask=RECEIVE`；12:23 关闭「消息免打扰」→ `muted=false ok=true`；群助手页显示「暂无群助手消息」（`/tmp/gb4.png`），主列表该群恢复（`/tmp/gb5.png`），`FATAL_QQ=0`。已恢复原状态（未改用户设置）。

### 10:10 v1.0.4 装机与发布记录

- 提交：`1437cb5 release: v1.0.4 (versionCode 30)`，tag `30-1.0.4`；main 与 tag 均已 push 到 origin。
- 两仓库 release 均含 `ModernQQ-v1.0.4.apk`（4,878,469 B，sha256 `52678d72dc3ca50f4f640f3709e63f0501f10f78de075a677e56a119898c4bf0`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.0.4 (versionCode 30)`，https://github.com/HaperWu/ModernQQ/releases/tag/30-1.0.4）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.4`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/30-1.0.4）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；LSPosed 重新注册（`/data/app/~~UZo1d_SGAOjSj94m1jmS5Q==/io.github.haperwu.modernqq-1vbYFhEgPP1gnIEkvFEu2A==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=30 versionName=1.0.4`；冷启 QQ：焦点 `SplashActivity`、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v104.png`。

### 09:40 群公告「看不全」修复验证通过（pskey 根因）

- 真正根因：H5 接口本身没问题（实测 `GET get_t_list` 与页面 JS 的 `POST list_announce` 都可用），问题在 Cookie 缺少 `qun.qq.com` 的 `p_skey`：缺它时服务端返回 `ec=1`（页面 JS 注释：`群公告首屏 ec=1(pskey未下发)`）。
- QQ 9.2.55 的 pskey 回调接口已变为混淆名 `fk1.a`，原代码写死 `com.tencent.mobileqq.pskey.api.a` 导致 `Class.forName` 失败被吞；改为从 `IPskeyManager.getPskey(String[], callback)` 的 `parameterTypes[1]` 动态取回调接口，用 `Proxy` 实现 `onSuccess/onFail`，等待 6s。
- 实测日志（09:35）：`mannounce pskey: service=com.tencent.mobileqq.pskey.api.impl.PskeyManagerImpl callback=fk1.a`、`done=true keys=[qun.qq.com] lens=[44]`、`mannounce cookie via pskey service (len=44)` → `ec=0 ok=true recv=12459B` → `mannounce web notices: 11 (pages=1)` → `refreshGroupNotices(961114239): 11 notices (dbRows=1 web=11 48=0 captured=0 raw=0)`；群公告页显示 11 条完整公告（首条 2026-12-21 18:26 全文可见）。
- 代码补充：`resolveMannounceAuth()` 在拿到 pskey 后追加 `uin/p_uin; p_skey=…` 两种 bkn 变体，并把 pskey 拼进已有 skey cookie；注释更正为 `get_t_list`。
- 构建/装机：`compileDebugKotlin` BUILD SUCCESSFUL in 39s；`assembleRelease` BUILD SUCCESSFUL in 2m 12s；APK 4,878,465 B，sha256 `e8481f0e9808760c92686048fd6d632fee57cb99bc86026c0fa9367a0133b045`（未 bump 版本，仍 29/1.0.3）；装机 `7d047e79`：install Success → LSPosed 重注册 → reboot → `boot_completed=1` → `versionCode=29 versionName=1.0.3`、logcat 32 MiB。
- 已按用户要求改为自己导航验证：`uiautomator dump` 取坐标 → `input tap` 打开群聊 → 聊天信息 → 群公告卡片 → 截图 `/tmp/nav6.png` 显示完整公告。

### 09:10 群公告「看不全」根因定位与 H5 接口修复（未提交）

- 用户打开公告页抓到的日志（08:52）：`perf: loadGroupNotices cache … size=1`、`notice=68ch`（只有本地截断 memo）；H5 拉取全部 `mannounce post 200 69B ec=1`；`auth candidates: [I0(long)]`、`0x852_48 no auth bytes`。
- 根因 1：`fetchNoticesFromWeb` 用的接口 `POST /cgi-bin/announce/list_announce` 不存在（QQ 9.2.55 dex 中真实接口是 `GET /cgi-bin/announce/get_t_list`，参数 `bkn,qid,ft=23,ni=1,n=20,i=1,log_read=1,platform=1,s=-1`；参考 MiraiGo `client/http_api.go` / NapCat `webapi.ts`）。
- 根因 2：QQ 9.2.55 反射方法名变化：`TroopAnnouncementHandler.S(String)` 不存在（混淆方法 `C2/D2/H2/I2…`）；`TroopInfoHandler.m0/t0` → 现为 `I0(long)`，且返回空；本地 `TroopNotificationCache.xmlBytes` 为混淆字节，`getLatestMemo()` 只返回 `extDBInfo.strLastAnnouncement ?: troopmemo`。
- 修复：`QqBridge.kt` 新增 `announceListUrl()` 与 `httpGet()`；`fetchNoticesFromWeb` 改为 GET `get_t_list`，成功判定 `ec==0 || has("feeds") || has("inst")`，列表解析保持 `feeds`/`inst` 的 `fid/pubt/msg.text`（与 MiraiGo 的 `groupNoticeRsp` 一致）；Cookie 候选组合沿用 TicketManager skey/p_skey 变体。
- 构建：compileDebugKotlin BUILD SUCCESSFUL in 13s；assembleRelease BUILD SUCCESSFUL in 2m 20s；APK 4,876,781 B，sha256 `07e9b291d3b69eb2e46d8733cacc266f025450c96da8955d4220990ce087416c`（版本未 bump，0.9.9 之后的 29/1.0.3 仍为 29/1.0.3）。
- 装机 `7d047e79`：install Success；LSPosed 重注册（`/data/app/~~YiHLiWNZ2NVrzbRrSwd2MQ==/io.github.haperwu.modernqq-rDq5-0Gj0VQ4KdRKNQLe_g==/base.apk`，enabled=1、scope=com.tencent.mobileqq）→ reboot → `boot_completed=1`；`versionCode=29 versionName=1.0.3`；logcat 扩到 32 MiB；冷启 QQ `onPackageReady`/`loadRecentChats` 正常，`FATAL_QQ=0`。

### 08:20 群公告看不全修复（未提交）

- 用户报告（m35793）：「群公告看不全」。
- 根因：
  1. `QqBridge.mergeNoticeHistory` 只要 `remote` 非空就当作远端完整公告覆盖本地 `m3tim_notices/<groupCode>.json` 缓存；但快路径在 DB/hook 为空时只返回单条 `id="memo"` 的群资料兜底公告（`groupMemo` 常被截断），于是截断文本会覆盖/顶掉本地完整历史，线上刷新全失败时只剩这一段。
  2. `ChatNoticeScreen` 事件回调只在列表为空时才用 `loadChatInfo().notice`，缓存里的 memo 不会更新为 SSO 刷新后的完整 memo；`ChatNoticeDetailScreen` 不监听 `LiveEvents.dataUpdates`，快路径进入详情后后台刷新完成也不会刷新正文。
- 修复：
  - `QqBridge.kt:16448` `mergeNoticeHistory`：仅 `id` 非 `memo` 且非 `msg_` 的远端公告才写入缓存；否则读 v2 本地缓存（新增 `readStoredNoticeHistory:16504`）并合并去重，本地为空时才返回远端兜底，不把截断 memo 落盘。
  - `ChatNoticeScreen.kt`：收到 NOTICES/CHAT_INFO/MEMBERS 更新时，若缓存条目 `id=="memo"` 且 `info.notice` 更长则替换内容。
  - `ChatNoticeDetailScreen.kt`：新增 `LiveEvents.dataUpdates` 监听重读详情；`loadGroupNotice` 优先用更长的新 memo 覆盖 memo 条目。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 44s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 32s（APK 4,876,301 B，sha256 `6313578b7361aedb...`，版本仍 29/1.0.3）。
- 装机 `7d047e79`：install Success；LSPosed 重注册（新 APK `/data/app/~~y-OHT8Hqs8WgQA_tB-8EiA==/io.github.haperwu.modernqq-1PMDgI9zyYSlBQxzg9ZRYg==/base.apk`）→ reboot → `boot_completed=1`；`versionCode=29 versionName=1.0.3`；冷启 QQ `loadRecentChats: 9 conversations`、`FATAL_QQ=0`；截图 `/tmp/gn4.png`。
- 待用户点按验收：群公告列表/详情显示完整正文与历史；后台刷新完成后详情自动更新。

### 10:50 v1.0.3 装机与发布记录

- 提交：`c593536 release: v1.0.3 (versionCode 29)`，tag `29-1.0.3`；main 与 tag 均已 push 到 origin（首次 push 网络超时，重试成功）。
- 两仓库 release 均含 `ModernQQ-v1.0.3.apk`（4,874,229 B，sha256 `9f65f18790f893a333b4c46fbbe173197e332e70657f4d132eea14506a1b4331`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.0.3 (versionCode 29)`，https://github.com/HaperWu/ModernQQ/releases/tag/29-1.0.3）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.3`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/29-1.0.3）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；`lspd_enable.py` 重新注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、删设备 wal → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=29 versionName=1.0.3`；冷启 QQ：`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v103.png`。

### 10:42 v1.0.3 发版准备与提交

- 版本：`app/build.gradle.kts` → `versionCode = 29` / `versionName = "1.0.3"`；`module.prop` → `version=1.0.3` / `versionCode=29`。
- 包含 v1.0.2 后改动：全局搜索结果分区顺序改为「联系人 → 群聊 → 聊天记录」，分区标题「消息」改「聊天记录」，搜索占位/空态文案同步。
- 构建：compileDebugKotlin BUILD SUCCESSFUL in 15s；assembleRelease SUCCESSFUL，APK 4,874,229 B，sha256 `9f65f18790f893a333b4c46fbbe173197e332e70657f4d132eea14506a1b4331`。

### 10:40 全局搜索分区顺序调整：联系人 → 群聊 → 聊天记录（未提交）

- 用户要求（m35703）：「消息上方搜索功能先搜联系人名字 下面是群聊 再下面是聊天记录（参考QQ原生）」。
- 改动：
  - `GlobalSearchMaterial.kt` / `GlobalSearchMiuix.kt`：搜索结果分区顺序由「消息 → 联系人 → 群聊」改为「联系人 → 群聊 → 聊天记录」。
  - `strings.xml`：`global_search_section_messages` 文案「消息」→「聊天记录」；`global_search_hint` / `global_search_idle` 改为「搜索联系人、群聊、聊天记录」。
- 构建：compileDebugKotlin BUILD SUCCESSFUL in 3s；assembleRelease SUCCESSFUL（APK 4,874,221 B，sha256 `3983281b4d28263ec1a51d41ce141b3297f8939995f33079c1afd68d4ad239c1`，版本仍 28/1.0.2）。
- 装机 `7d047e79`：install Success；LSPosed 重注册 + reboot；冷启 QQ `compose lifecycle RESUMED`，FATAL_QQ=0；真机截图确认搜索「hap」时联系人排在最前、其下为聊天记录。

### 10:30 v1.0.2 装机与发布记录

- 提交：`474afa5 release: v1.0.2 (versionCode 28)`，tag `28-1.0.2`；main 与 tag 均已 push 到 origin。
- 两仓库 release 均含 `ModernQQ-v1.0.2.apk`（4,874,201 B，sha256 `9f1dbbd26c18ebe3dd0bcb262f868a60d5c76aebe2f02f529dfdf913d41abae9`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.0.2 (versionCode 28)`，https://github.com/HaperWu/ModernQQ/releases/tag/28-1.0.2）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.2`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/28-1.0.2）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；`lspd_enable.py` 重新注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、删设备 wal → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=28 versionName=1.0.2`；冷启 QQ：`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v102.png`。

### 10:25 v1.0.2 发版准备与提交

- 版本：`app/build.gradle.kts` → `versionCode = 28` / `versionName = "1.0.2"`；`module.prop` → `version=1.0.2` / `versionCode=28`。
- 包含 v1.0.1 后全部改动：通知「标为已读」按钮（清未读并移除通知）；修复回复后 / 偶发通知按钮消失（`allocateNotifyId` 每次发布使用全新 id，ColorOS 同 id 更新会清 actions）；通知选项「历史消息条数」改为 1-10 滑块；移除「首页显示频道」设置与首页频道伪会话入口；「隐藏桌面图标」说明文字改为「隐藏后仍可从 LSPosed 打开」。
- 构建：compileDebugKotlin BUILD SUCCESSFUL in 19s；assembleRelease SUCCESSFUL，APK 4,874,201 B，sha256 `9f1dbbd26c18ebe3dd0bcb262f868a60d5c76aebe2f02f529dfdf913d41abae9`。
- 提交：`release: v1.0.2 (versionCode 28)` + tag `28-1.0.2`（待推送）。

### 10:10 修复通知「回复一次后按钮消失」/ 按钮偶尔消失（未提交）

- 根因：ColorOS SystemUI `SmallWindowReplyController`（/tmp/swrc.txt）在通知条目 **update**（同 id 重发）时会把 actions 替换为只剩「浮窗回复」；只有 **新增条目**（新 id）才保留模块 actions。模块此前 `allocateNotifyId(chatId, revision)` 仅由 revision 派生 id：用户回复后 `onQuickReplySent(chatId, record, revisionOverride)` 复用原 revision 重建通知 → 同一 id → 走 onEntryUpdated → 「回复」「标为已读」消失。`onNativeChatNotification` 换新 revision 时则是新 id，所以有时正常。
- 修复（`QqBridge.kt`）：新增 `notifyIdSeq = AtomicInteger(0)`；`allocateNotifyId` 改为 `do { id = (chatId.hashCode() * 31) xor notifyIdSeq.incrementAndGet() } while (id == previous || id == 0)`，不再依赖 revision；每次发布都是新 id（先 cancel previousId 再 notify）。
- 构建：compileDebugKotlin BUILD SUCCESSFUL in 13s；assembleRelease 成功（APK 4,874,201 B，sha256 `7be7260062b5e47f4bfb50c54f433bec2ca658df6fbc27f922f4611ec3039b96`，版本仍 27/1.0.1）。
- 装机 `7d047e79`：install Success；LSPosed 重注册 + reboot；versionCode=27 / 1.0.1；冷启 QQ `compose lifecycle -> RESUMED`、FATAL_QQ=0；等待用户点按「回复」验证按钮保留。

### 01:38 隐藏桌面图标描述文案修正（未提交）

- 用户反馈：隐藏桌面图标的描述文字错误，应为「可以从 LSPosed 打开」。
- 改动：`app/src/main/res/values/strings.xml` 的 `about_hide_desktop_icon_summary` 由「隐藏后仍可从 QQ 内的 ModernQQ「关于」页重新显示」改为「隐藏后仍可从 LSPosed 打开」。Material / Miuix 两套关于页共用该字符串，无其它改动。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 1s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL（10 executed）；APK 4,873,601 B，sha256 `943a766301080ab130838da337885e9015cd7157734dc8eefeb24729a2bf98bc`（versionCode 仍 27 / 1.0.1，未 bump，未 commit）。
- 装机验证 `7d047e79`：`adb install -r` Success；LSPosed 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot → `boot_completed=1`；`dumpsys package` → `versionCode=27`；解锁冷启 QQ：`compose lifecycle -> RESUMED`、`FATAL_QQ=0`。
- 待用户验收：独立 App 关于页「隐藏桌面图标」的说明文字显示为「隐藏后仍可从 LSPosed 打开」。

### 01:34 去掉「首页显示频道」设置选项（未提交）

- 用户要求：「去掉“首页显示频道”设置选项」。
- 设置层删除该开关：`SettingsRepository.showChannelOnHome`、`SettingsRepositoryImpl.KEY_SHOW_CHANNEL_ON_HOME` + 属性实现；`SettingsUiState.showChannelOnHome` 与 `SettingsScreenActions.onSetShowChannelOnHome`；`SettingsViewModel` 映射与 `setShowChannelOnHome`；`SettingsScreen` / `NotificationOptionsScreen` 对应 action 占位；`SettingsMaterial.kt`（`SegmentedSwitchItem` + `Icons.Filled.Forum`）/`SettingsMiuix.kt`（`CardItem("showChannelOnHome")` + `Icons.Filled.Forum`）；`strings_settings.xml` 删除 `settings_show_channel_on_home` / `_summary`；`ChatViewModel.kt` 删除 `KEY_SHOW_CHANNEL_ON_HOME`/`SettingsRepositoryImpl`/`SharedPreferences` 导入、`homeSettingsPrefs`、`showChannelOnHome`、`channelVisibilityListener`、`onCleared` 注销、`withChannelEntry`/`channelEntryChat` 两个死函数；`composeHomeChats` 现固定为 `dedupeChatsById(chats).filterNot { it.id == ChannelEntryChatId }`。
- 影响：首页不再出现「频道」伪会话入口（此前默认关闭）；`Route.Channels` 路由与频道页文件保留不动。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 4s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 58s；APK 4,873,629 B，sha256 `665e24df5219a751907b0ac5927f989fa0f15bb896d5fac8d546bf6ef6fe101a`（versionCode 仍 27 / 1.0.1，未 bump，未 commit）。
- 装机验证 `7d047e79`：`adb install -r` Success；新 APK 路径 `/data/app/~~72ZtFRY_5Gvuy-NFMqcCMQ==/io.github.haperwu.modernqq-Mxig3Xwf_y5LNqBvwmRkxw==/base.apk`；LSPosed 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=27`；解锁冷启 QQ：`compose lifecycle -> RESUMED`、截图 `/tmp/sc1c.png` 首页正常、`FATAL_QQ=0`。
- 待用户点按验收：设置页不再出现「首页显示频道」；首页消息列表无「频道」伪会话；其它设置项不变。

### 01:32 通知选项历史消息条数改用滑块（1-10，未提交）

- 用户要求：「通知选项历史消息条数 用滑块，范围：1-10」。
- `app/src/main/java/io/github/haperwu/modernqq/data/repository/SettingsRepositoryImpl.kt`：`NOTIFICATION_HISTORY_LIMITS` 由 `intArrayOf(3, 5, 7, 10)` 改为 `1..10`；新增 `NOTIFICATION_HISTORY_LIMIT_MIN = 1`、`NOTIFICATION_HISTORY_LIMIT_MAX = 10`；getter/setter 仍用 `in NOTIFICATION_HISTORY_LIMITS` 校验，越界回落默认 5（兼容旧存档 3/5/7/10）。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：`notificationHistoryLimit()` 由 `when (value) { 3,5,7,10 -> value; else -> 5 }` 改为 `if (value in 1..10) value else 5`。
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/settings/NotificationOptionsScreen.kt`：Material 用 `Slider(valueRange=1f..10f, steps=8)` + 当前值文本替换 `FilterChip` 行；Miuix 用 `MiuixSlider`（`top.yukonga.miuix.kmp.basic.Slider` 别名）+ `MiuixText` 替换 `TextButton` 行；拖动时本地 `draft`（`mutableFloatStateOf`，`remember(uiState.notificationHistoryLimit)`）仅在 `onValueChangeFinished` 调 `onSetNotificationHistoryLimit(draft.roundToInt())`，避免拖动过程中反复 `onNotificationSettingsChanged()` 重发通知；删除 `FilterChip`/`TextButton`/`ButtonDefaults` 导入。
- `app/src/main/res/values/strings_settings.xml`：`settings_notification_history_limit_summary` → 「通知中保留的最近消息条数（1-10）」。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 20s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 14s；APK 4,876,837 B，sha256 `bc9cba328eb2c09464473b51b375135601969d661cdcec84300bdbde7bd77161`（versionCode 仍 27 / 1.0.1，未 bump，未 commit）。
- 装机验证 `7d047e79`：`adb install -r` Success；新 APK 路径 `/data/app/~~6ZgpAbeysn8AYhVE6OytWw==/io.github.haperwu.modernqq-8V_js-fakV50PHOiTsveeA==/base.apk`；LSPosed 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=27 versionName=1.0.1`；解锁冷启 QQ：`compose lifecycle -> RESUMED`、`FATAL_QQ=0`、截图 `/tmp/hl1c.png`。
- 待用户点按验收：设置页/子页「历史消息条数」显示滑块（1-10 共 10 档，步进 1），松手后保存值并重建通知；Material/Miuix 两套 UI。

### 01:20 通知新增「标为已读」按钮（未提交）

- 用户要求：「通知上添加标为已读按钮 按了之后就清除通知」。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/ReplyReceiver.kt`：新增 `ACTION_MARK_READ = "io.github.haperwu.modernqq.action.MARK_READ"`，加入动态 receiver 的 `IntentFilter`（`addAction`），`onReceive` 分流 `handleMarkRead`：校验 `replyRouteMatches(chatId, data)` → 线程 `m3tim-mark-read` 里 `QqBridge.install()` → `QqBridge.setChatUnread(chatId, false)` → `finally` 中 `QqBridge.clearModuleNotification(chatId)`，全 try/catch + 日志（`notify: mark read received/chat=… ok=…/failed/rejected route`）。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：新增 `markReadAction(context, chatId, revision)`（title「标为已读」、icon `android.R.drawable.ic_menu_view`、action `ReplyReceiver.ACTION_MARK_READ`、data=`notifyReplyUri(chatId)`、requestCode `chatId.hashCode() xor 0x52454144`、`FLAG_UPDATE_CURRENT or FLAG_MUTABLE`、extras `EXTRA_CHAT_ID`/`EXTRA_REVISION`）；新增 `clearModuleNotification(chatId)`（清 `notifyLines`/`notifyCurrentRevisions`/`notifyAggByChat`/`lastNotifyRecord`、`manager.cancel(chatId.hashCode())`、`cancelNativeChatNotifications`，全 try/catch）；在 `maybePostMessageNotification` 与 `postMiPushNotification` 追加该 action。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 4s；APK 4,881,497 B，sha256 `1b113fa39603cff1f7aa8c144ab846ad2ebd4d6f35dfb060c8a148cb31ab3e86`（versionCode 仍 27 / 1.0.1，未 bump）。
- 装机验证 `7d047e79`：`adb install -r` Success；LSPosed 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ reboot；`dumpsys package` → versionCode=27 / 1.0.1；解锁冷启 QQ：`reply: receiver registered`、会话列表正常、`FATAL_QQ=0`。
- 待用户点按验收：通知上的「标为已读」→ 会话未读清零 + 该通知被清除；Material/Miuix 无关；未清通知时原「回复」行为不变。
- 未决：用户 00:46 报告「回复一次后回复按钮就没了」，32 MiB logcat 已就绪，待复现日志后再查。

### 00:50 v1.0.1 装机与发布记录

- 提交：`adbea2d release: v1.0.1 (versionCode 27)`，tag `27-1.0.1`；`git push origin main` 与 `git push origin 27-1.0.1` 成功。
- 两仓库 release 均含 `ModernQQ-v1.0.1.apk`（4,880,861 B，sha256 `fd1323f8659ebca02b94ec54b61b6456714db3eb822ce807d377723c9aebe0de`，与本地 APK 一致）：`HaperWu/ModernQQ`（`v1.0.1 (versionCode 27)`，https://github.com/HaperWu/ModernQQ/releases/tag/27-1.0.1）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.1`，https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/27-1.0.1）。
- 装机（`7d047e79`）：`adb install -r` → `Success`；新 APK `/data/app/~~mNLyeXAmfPlQtYfhP7_eVg==/io.github.haperwu.modernqq-8Xx8K4utc6wRrmP3cF2FDQ==/base.apk`；`lspd_enable.py` 重新注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、删设备 wal/shm → reboot → `boot_completed=1`；`dumpsys package io.github.haperwu.modernqq` → `versionCode=27 versionName=1.0.1`；解锁冷启 QQ：焦点 `SplashActivity`、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/v101c.png`。
- 版本未再改动；发布记录随本段 docs commit 推送。

### 00:45 发版 v1.0.1（versionCode 27）

- 版本号：`app/build.gradle.kts` → `versionCode = 27` / `versionName = "1.0.1"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=1.0.1` / `versionCode=27`。
- 包含内容（自 v1.0.0 起未提交改动）：
  - shadereply QQ 通知进化增量迁移：群聊发送者头像（QQ 原生头像，失败回退会话头像）、通知历史从系统活跃通知恢复、回复回显去重、Shortcut 原地更新、快捷回复 Intent data 路由、revision 防错回复。
  - 通知设置：`notification_mode`（ModernQQ 通知 / QQ 原生通知）、独立子页 `Route.NotificationOptions` + `NotificationOptionsScreen.kt`（历史条数 3/5/7/10、快捷回复、通知气泡、群聊发送者头像、回复后清除历史）；QqBridge 门控 `onNotificationModeChanged`/`onNotificationSettingsChanged` 与 `NativeNotifyHook` 开关。
  - 修复：通知快捷回复发不出去/一直转圈（ReplyReceiver IntentFilter 补齐 data scheme+authority、失败刷新通知结束 spinner）；聊天页「回到底部」按钮滑动隐藏停滑 1s 再显示（`ChatAutoFollow.kt`）；移除通知快捷回复上方 emoji 候选条。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 19s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 14s；APK 4,880,861 B，sha256 `fd1323f8659ebca02b94ec54b61b6456714db3eb822ce807d377723c9aebe0de`。
- 提交与发布：`release: v1.0.1 (versionCode 27)`，tag `27-1.0.1`；两仓库 release 均含 `ModernQQ-v1.0.1.apk`（4,880,861 B）：`HaperWu/ModernQQ`（`v1.0.1 (versionCode 27)`）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.1`）。

### 00:40 通知设置子菜单改为独立子页面（未提交）

- 用户要求：「改成打开子页面」（原 `AlertDialog`/`GlassDialog` 弹窗改为独立路由子页）。
- 改动：
  - `app/src/main/java/io/github/haperwu/modernqq/ui/navigation3/Routes.kt`：新增 `Route.NotificationOptions`（`data object`）。
  - 新增 `app/src/main/java/io/github/haperwu/modernqq/ui/screen/settings/NotificationOptionsScreen.kt`：`NotificationOptionsScreen()` 入口 + `NotificationOptionsMaterial`（`ExpressiveScaffold` + `LargeFlexibleTopAppBar` 返回按钮 + `SegmentedColumn`：`FilterChip` 选 3/5/7/10 + 4 个 `SegmentedSwitchItem`）与 `NotificationOptionsMiuix`（`Scaffold` + `HyperTopAppBar` 返回 + `groupedCardItems`：`CardItem("historyLimit")` 内 `TextButton` 选条数 + 4 个 `SwitchPreference`）；底部说明复用 `settings_notification_options_summary`。
  - `ModernQQRoot.kt`：注册 `entry<Route.NotificationOptions>(swipeDismiss = swipeDismiss) { NotificationOptionsScreen() }`。
  - `SettingsUiState.kt`：`SettingsScreenActions` 新增 `onOpenNotificationOptions`；`SettingsScreen.kt`：`onOpenNotificationOptions = { navigator.push(Route.NotificationOptions) }`。
  - `SettingsMaterial.kt` / `SettingsMiuix.kt`：删除 `showNotificationOptions` 状态、`NotificationOptionsDialogMaterial/Miuix` 与 `NotificationSwitchRowMaterial/Miuix`；「通知方式」下拉选 ModernQQ（index 0）时调 `actions.onOpenNotificationOptions()`；常驻「通知选项」入口行改为 `actions.onOpenNotificationOptions`。
  - `strings_settings.xml`：删除已无引用的 `settings_notification_done`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 23s（删除字符串后复跑 1s）；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 20s；APK 4,880,861 B，sha256 `c429903f1d86f601f185ba2c735ac9063a7a435761cab833cf87836cc99a236c`。版本未 bump（1.0.0/26），未 commit/push。
- 装机验证（`7d047e79`）：`adb install -r` Success（APK 路径 `/data/app/~~Jf3lngKJooPHdExKClK54A==/io.github.haperwu.modernqq-0hEn6xwBxQ1bNYK8TBcgzg==/base.apk`）；`exec-out su -c "cat …"` 拉 db+wal+shm → `lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、`su -c 'cp …; rm -f …-wal …-shm'` → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=26 versionName=1.0.0`；解锁冷启 QQ：`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/sp1c.png`。
- 待用户点按验收：QQ → 我的 → 设置 →「通知方式」选「ModernQQ 通知」直接打开「通知选项」子页（带返回）；子页内 3/5/7/10 与四个开关生效；设置页「通知选项」入口进入同一子页；Material/Miuix 两套；返回键回设置页。

### 00:30 「ModernQQ 通知」子菜单：通知设置选项（未提交）

- 用户要求：设置「通知方式」选「ModernQQ 通知」时弹出子菜单，定义通知设置选项（用户：「是子菜单」「是设置选项」）。
- 改动：
  - `SettingsRepository.kt` / `SettingsRepositoryImpl.kt`：新增 `notification_history_limit`（3/5/7/10，默认 5）、`notification_quick_reply`（默认 true）、`notification_bubbles`（默认 true）、`notification_sender_avatars`（默认 true）、`notification_clear_history`（默认 false）；`NOTIFICATION_HISTORY_LIMITS`、`DEFAULT_NOTIFICATION_HISTORY_LIMIT`、`KEY_NOTIFICATION_*`。
  - `SettingsUiState.kt` / `SettingsViewModel.kt` / `SettingsScreen.kt`：5 项状态 + 5 个 setter；任一变更后调 `QqBridge.onNotificationSettingsChanged()`。
  - 两套设置 UI：`SettingsMaterial.kt`（`AlertDialog` + `FilterChip` + 4 个 `NotificationSwitchRowMaterial` + 完成按钮；通知方式下拉 index==0 时弹窗；ModernQQ 模式下新增常驻「通知选项」入口行 `Icons.Filled.Tune`）；`SettingsMiuix.kt`（`GlassDialog` + `GlassDialogButton(role=Primary/Normal)` + 4 个 `NotificationSwitchRowMiuix`；`listOfNotNull` 条件 `CardItem("notificationOptions")` + `ArrowPreference`）。
  - `strings_settings.xml`：`settings_notification_options(_summary)`、`settings_notification_history_limit(_summary)`、`settings_notification_quick_reply(_summary)`、`settings_notification_bubbles(_summary)`、`settings_notification_sender_avatars(_summary)`、`settings_notification_clear_history(_summary)`、`settings_notification_done`。
  - `QqBridge.kt`：`readNotificationSettingInt/Bool`（HostSettingsPrefs → `modernqq_host.xml` 正则 → remote prefs 三级读取）、`notificationHistoryLimit()`、`isNotificationQuickReplyEnabled()`、`isNotificationBubblesEnabled()`、`isNotificationSenderAvatarsEnabled()`、`isNotificationClearHistoryEnabled()`、`onNotificationSettingsChanged()`（`repostActiveNotifications(force = true)`）。门控：`restoreNotifyLines` 与 `appendNotifyLine` 用历史条数；`onQuickReplySent` 清历史时只留 `isMe` 并 `mergeNotifyLines`；`buildMessagingStyle` 群聊 `loadSenderFaceIcon` 受头像开关门控；`maybePostMessageNotification` 气泡与回复动作、`postMiPushNotification` 回复动作受开关门控。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 22s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 22s；APK 4,883,061 B，sha256 `82c3c6701a080002fac63405bf7e447ba7e85f8b0ac3875b068a5e1a3bd99dbb`。版本未 bump（1.0.0/26），未 commit/push。
- 装机验证（`7d047e79`）：`adb install -r` Success（APK 路径 `/data/app/~~92AA5kO_6yVpyuPO_p_aMA==/io.github.haperwu.modernqq-O_D2jRVz34mqgIrXCl-0xw==/base.apk`）；`exec-out su -c "cat …"` 拉 db+wal+shm → `lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、`su -c 'cp …; rm -f …-wal …-shm'` → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=26 versionName=1.0.0`；解锁冷启 QQ：`loadRecentChats: 8 conversations …`、`compose lifecycle -> RESUMED`、`FATAL_QQ=0`；截图 `/tmp/so1c.png`。
- 待用户点按验收：QQ「我的 → 设置」→「通知方式」选「ModernQQ 通知」弹出设置选项子菜单；历史条数 3/5/7/10、快捷回复、气泡、群聊发送者头像、回复后清历史开关生效；关闭快捷回复后通知无「回复」动作；关闭气泡后不再浮动气泡；关闭清历史时回复保留收到历史；Material/Miuix 两套；切「QQ 原生通知」后这些入口隐藏。

### 23:50 设置新增「通知方式」：ModernQQ 通知 / QQ 原生通知（未提交）

- 用户要求：「通知接管 通知方式应支持在设置中选择」。
- 新增设置 `notification_mode`（`SettingsRepositoryImpl.KEY_NOTIFICATION_MODE = "notification_mode"`，Int：0 = ModernQQ 通知/接管，默认；1 = QQ 原生通知）。
- 改动：
  - `app/src/main/res/values/strings_settings.xml`：`settings_notification_mode` / `_summary` / `_modernqq` / `_native` 四条。
  - `app/src/main/java/io/github/haperwu/modernqq/data/repository/SettingsRepository.kt`：`var notificationMode: Int`；`SettingsRepositoryImpl.kt` 实现（`getInt(..., 0).coerceIn(0, 1)` / `putInt(..., value.coerceIn(0, 1))`）。
  - `SettingsUiState.kt`：`SettingsUiState.notificationMode = 0`、`SettingsScreenActions.onSetNotificationMode: (Int) -> Unit`；`SettingsViewModel.kt`：`refresh()` 映射 + `setNotificationMode(mode)`（写 repo → 更新 state → `runCatching { QqBridge.onNotificationModeChanged() }`）；`SettingsScreen.kt` 透传。
  - 两套设置 UI 同步：`SettingsMaterial.kt` 用 `SegmentedDropdownItem`（`Icons.Filled.Notifications`），`SettingsMiuix.kt` 用 `MiuixDropdownPreference`，位置都在「首页显示频道」之后。
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：`NOTIFICATION_MODE_KEY`、`isNotificationTakeoverEnabled()`、`readNotificationModeSetting()`（① `AppEnvironment.context.getSharedPreferences("settings")` 主进程 HostSettingsPrefs → ② 直接解析 `dataDir/shared_prefs/modernqq_host.xml` 里的 `<int name="notification_mode" …/>`（:MSF 等无 AppEnvironment 进程）→ ③ `ModernQQModule.instance.getRemotePreferences("settings")` → 默认 0）、`onNotificationModeChanged()`（切原生：取消模块通知并清空 `lastNotifyRecord/notifyLines/notifyCurrentRevisions/notifyAggByChat/notifiedMsgIds`；切回接管：`repostActiveNotifications(force = true)`）。
  - 门控：`shouldSuppressNativeChatNotify()`、`shouldHoldNativeChatNotify()` 加 `isNotificationTakeoverEnabled()`；`repostActiveNotifications`、`cleanupNativeChatNotifications`、`onNativeChatNotification`、`enqueueMessageNotification`、`maybePostMessageNotification` 开头 `if (!isNotificationTakeoverEnabled()) return`；`postMiPushNotification` 返回 false；`buildStandbyNotification` 返回 null。`NativeNotifyHook.kt` 的 standby 匹配加 `if (QqBridge.isNotificationTakeoverEnabled())`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 27s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 24s；APK 4,861,733 B，sha256 `2e8db0be7ac33e6ed48b8d2bf0b1c24ed2691516a79d8072f1ff71c3e1b85be2`。版本未 bump（1.0.0/26），未 commit/push。
- 装机验证（`7d047e79`）：`adb install -r` Success（新 APK 路径 `/data/app/~~rJB1E7ApIhMV05T9Ojyr-Q==/io.github.haperwu.modernqq-pc7PhI-H26vKj_UtZzURoA==/base.apk`）；`adb exec-out su -c "cat …"` 拉 db+wal+shm → `lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、`su -c 'cp …; rm -f …-wal …-shm'` → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=26 versionName=1.0.0`；解锁冷启 QQ，焦点 `SplashActivity`，`FATAL_QQ=0`；截图 `/tmp/nm1c.png` 会话列表正常。
- 待用户点按验收：QQ「我的 → 设置」显示「通知方式」下拉；选「QQ 原生通知」后现有模块通知被清掉、新消息由 QQ 原生通知显示；选回「ModernQQ 通知」恢复接管。

### 23:31 修复通知快捷回复发不出去、一直转圈（未提交）

- 用户反馈：「回复发不出去 一直在转圈」。截屏显示锁屏通知内联回复框已填「ok」并停在发送中 spinner。
- 根因：本次 shadereply 迁移给回复广播 `Intent` 加了 `data = modernqq://reply/<conversationKey>/<chatIdHash>`，而 `ReplyReceiver.register` 动态注册的 `IntentFilter(ACTION_REPLY)` 没有声明 data scheme/authority，广播匹配不到接收器，`handle()` 从未执行 → 既不发送也不更新通知，系统内联回复一直转圈。
- 改动：
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/ReplyReceiver.kt`：`register` 的 filter 补 `addDataScheme("modernqq"); addDataAuthority("reply", null)`；`m3tim-reply` 线程体整段 `try/catch/finally`（异常 `Log.e`），以 `sent` 记录发送结果；成功后才 `onQuickReplySent`（`.onFailure` 打日志）；`finally` 中 `!sent` 时调 `QqBridge.refreshNotificationAfterReplyFailure(chatId)`。
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：新增 `internal fun refreshNotificationAfterReplyFailure(chatId)`，取 `lastNotifyRecord[chatId]` 经 `notifyExecutor` 调 `maybePostMessageNotification(chatId, record)`（失败 `Log.w` 不抛出），让发送失败/超时/异常时系统结束 spinner、可重试。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 37s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 25s；APK 4,859,417 B，sha256 `c22e7bf5490a575edf7019a28a476b6f9703ab8bf7aca5dc52c3732fcdd17133`。版本未 bump（1.0.0/26），未 commit/push。
- 装机验证（`7d047e79`）：`adb install -r` Success（APK 路径 `/data/app/~~Eb1RlqcuL8C-2OiV2WOcCg==/io.github.haperwu.modernqq-0jV49IvLi784V2AjamFpoA==/base.apk`）；脚本内 db 拉取因 su 引号失效失败，改 `adb exec-out su -c "cat …"` 拉取 db+wal+shm → `lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、`su -c 'cp …; rm -f …-wal …-shm'` → reboot → `boot_completed=1`；`dumpsys package` → `versionCode=26 versionName=1.0.0`；冷启 QQ 日志：`onPackageReady entry pkg=com.tencent.mobileqq first=true`、`reply: receiver registered`、`FATAL_QQ=0`；截图 `/tmp/rf1c.png` 会话列表正常。
- 待用户点按验收：锁屏/通知栏点「回复」或「浮窗回复」输入文字发送（QQ 发得出去且 spinner 结束、通知更新）；发送失败或超时（如断网）时 spinner 结束可重试，不出现未捕获异常。

### 22:02 通知快捷回复去掉 emoji 候选条（未提交）

- 用户要求：把快捷回复上面的 emoji 删掉（群聊通知「浮窗回复 / 回复」按钮上方那一排小黄脸候选）。
- 改动：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 的 `replyAction`：移除 `quickReplyTexts()` / `quickReplyFaces()` 构造 `choices` 的整段逻辑以及 `RemoteInput.Builder(...).setChoices(...)`，RemoteInput 只保留 `setLabel("回复")`；`ReplyReceiver` 仍按文本结果发送。原有的快捷回复候选收集（`rememberQuickReplyFace`）与 prefs 未动。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 12s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 15s；APK 4,858,965 B，sha256 `fed005e5c210868e109ec47ecc93ff77fe3d269b0dc496dc3c35049665eb0c70`。版本未 bump（1.0.0/26），未 commit/push。
- 装机验证（`7d047e79`）：`adb install -r` Success；重注册 LSPosed（db 拉取需 `su -c chmod 644 /data/local/tmp/modules_config.db*` 后 `adb pull`）→ 推回 db、删 wal/shm → reboot；`dumpsys package` → `versionCode=26 versionName=1.0.0`；解锁冷启 QQ：`compose lifecycle -> RESUMED`、`msfWake: cancel chain (app foreground)`、`FATAL_QQ=0`；截图 `/tmp/noc2.png` 会话列表正常。
- 说明：单聊通知「通知栏上没有回复按钮」问题仍未修复（证据：QQ 单聊通知 id=1882839504 确有 1 个 action「回复」+ MessagingStyle 3 条 + isGroupConversation=false + shortcut valid；用户展开后看得到与否仍待确认，ColorOS 展开 53s 仍反馈无按钮，待继续排查）。

### 21:50 聊天页「回到底部」按钮：滑动时隐藏、停滑 1s 后再出现（未提交）

- 用户要求：滑动时不显示回到底部的按钮，停止滑动 1 秒后再出现。
- 改动：`app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatAutoFollow.kt`
  - `ChatAutoFollowState` 新增 `scrollInProgress`、`scrollIdle` 两个私有参数；`bottomButtonVisible = !nearBottom && !suppressBottomButton && !scrollInProgress && scrollIdle`。
  - `rememberChatAutoFollow` 新增 `snapshotFlow { listState.isScrollInProgress }` 收集到 `scrollInProgress`；`LaunchedEffect(scrollInProgress)`：滑动中置 `scrollIdle=false`，停止后 `delay(1_000)` 再置 `true`。
  - 两套 UI（`ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`）共用该状态机，无需分别改；顶部 `@我` 箭头不受影响。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 6s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 10s；APK 4,857,309 B，sha256 `0af9e77995e3f5d8f8fe391d0ffb95c050d6c0bea91e95bdaca31d7905fcaf85`。版本未 bump（1.0.0/26），未 commit/push。
- 装机验证（`7d047e79`）：`adb install -r` Success；新 APK 路径 `/data/app/~~3u3exS6ESKe_ZrwlAGupaA==/io.github.haperwu.modernqq-RNrbMIMPVSEd03pJ_4ceyQ==/base.apk`；LSPosed 重注册 + 重启；`dumpsys package` → `versionCode=26 versionName=1.0.0`；解锁冷启 QQ：`loadRecentChats: 8 conversations …`、`notify: post …` 正常、`FATAL_QQ=0`；截图 `/tmp/sb2.png` 会话列表正常。

### 21:10 增量迁移 shadereply QQ 通知进化（未提交）

参考：`https://github.com/Xinhuaaa/shadereply` commit `b5f9796c08ed4a01d80a0fbbbca465f3f8ab59fa` 的 `src/main/kotlin/io/shadereply/QQNotifications.kt`（已落 `/tmp/QQNotifications.kt` 对照）。仅迁 QQ 通知进化，不迁 SystemUI 手势/动画/模糊；ModernQQ 已有 MessagingStyle / 快捷回复 RemoteInput / 常用语 / 小黄脸 / largeIcon / ensureNotifyChannel / ShortcutId / 5 条历史 / msgId 去重不重复做。

- **a 群聊发送者头像**：`QqBridge.kt` 新增 `loadSenderFaceIcon(uin)`（反射 `mqq.app.MobileQQ.sMobileQQ.peekAppRuntime()` → `QQAppInterface.getFaceBitmap(String, boolean)` → `Icon.createWithBitmap`，失败 `Log.w(TAG, "notify: sender face icon failed uin=…")` 返回 null）；`buildMessagingStyle` 非 me 行：群聊 `loadSenderFaceIcon(line.senderUin) ?: personIcon(chatId, line)`，私聊 `personIcon(chatId, line) ?: loadSenderFaceIcon(line.senderUin)`；me 行 person key 改为 `"me"`。
- **b 回复回显去重**：新增 `normalizeNotifyLine` / `notifySameBubble`（空白归一 + QQ 首行截断比较）/ `mergeNotifyLines`；`appendNotifyLine` 改为从 `restoreNotifyLines(chatId)` 恢复历史后，按 msgId 更新或按 ECHO_WINDOW 600s 回显规则合并（对方 keyed 的己方回显丢弃、己方重复回显保留本地）；`isNotifyEcho` 在 `maybePostMessageNotification` 中对 120s 内、正文等同于刚发文字的己方回显预览 `Log.i(TAG, "notify: skip echo chat=…")` 后 return。
- **c 历史恢复**：新增 `restoreNotifyLines(chatId)`，从 `NotificationManager.activeNotifications` 按 `EXTRA_CONVERSATION`（`notifyConversationKey`=SHA-256 前 16 字节）取最新通知，读取 `Notification.EXTRA_MESSAGES` 的 Bundle（text/time/sender_person/extras），恢复 `senderUid/senderUin/isMe/imagePath/msgId`，取最后 5 条；通知构建后在 extras 写 `CONVERSATION` + `REVISION`；`notifyLines` 首次访问用恢复结果初始化。消息 Bundle 写入 `senderUid/senderUin/isMe/msgId/imagePath`。
- **d Shortcut 原地更新**：`ensureConversationUi` 改用平台 `ShortcutManager`：SplashActivity `getAliasIntent(context)`（反射失败退回 `Intent(context, SplashActivity)`）+ `key_peerId/key_peerUin/key_chat_type/entrance=6/key_notification_click_action=true/key_chat_name` + `EXTRA_CHAT_ID`；按 existing 的 `isEnabled/shortLabel/extras iconVersion` 判断过期：`updateShortcuts(listOf(info))` 或 `pushDynamicShortcut(info)`，不再每次重建；长按入口/长标签/图标版本/Person（SDK≥29）保留。
- **e click intent 处理**：shortcut chat intent 经 `BaseAIOUtils.g(Intent, IntArray(0))` 反射准备（失败 `Log.w(TAG, "notify: shortcut intent prepare failed …")` 用原 intent）并设 `action = com.tencent.mobileqq.action.MAINACTIVITY`。
- **f revision 路由防错回复**：新增 `notifyCurrentRevisions`（200 清空）与 `replyAction(context, chatId, revision)` 的 `data = notifyReplyUri(chatId)`（`modernqq://reply/<conversationKey>/<chatIdHash>`）与 `EXTRA_REVISION`；`ReplyReceiver.EXTRA_REVISION` 透传 `onQuickReplySent(chatId, text, revision)`；`replyRouteMatches` 校验 intent.data；`onQuickReplySent` 在 `notifyCurrentRevisions[chatId]` 存在且不等于 revision 时 `Log.i(TAG, "notify: quick reply superseded chat=…")` 跳过重发；`maybePostMessageNotification` 的 revision 由 override 或 UUID 生成并随通知 extras 记录；`postMiPushNotification` 同样写入 revision + 记录 current。
- **构建**：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 15s；APK 4,859,509 B，sha256 `9b5327ee2453a4257f6ddf5faa4577fb4d890a67d79ea2caa289757dafa1c325`。版本未 bump（1.0.0/26），未 commit/push。
- 改动文件：`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`（+422/-42）、`app/src/main/java/io/github/haperwu/modernqq/xposed/ReplyReceiver.kt`（+8/-2）。
- **装机与取证**（`7d047e79`，未 commit）：
  - `adb install -r` Success；新 APK 路径 `/data/app/~~z59S2L_mvfivBjzeuUOANA==/io.github.haperwu.modernqq-VjfyasCQ02BBxD8A1UrAIA==/base.apk`；`dumpsys package` → `versionCode=26 versionName=1.0.0`。
  - `tools/install_and_enable.sh` 因 `su cp` 到 `/data/local/tmp` 后文件属主 root 600、`adb pull` Permission denied 而非 0 字节；手动 `su -c 'cp … && chmod 644 …'` 拉取 db(+wal+shm) → `lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ push db、`rm -f` 设备 -wal/-shm → `reboot` → `sys.boot_completed=1`。
  - 解锁后 `am force-stop com.tencent.mobileqq` → `am start SplashActivity`：`loadRecentChats: 8 conversations, avatars=7, c2cAvatars=5/6, groupAvatars=2/2`，`FATAL_QQ=0`。
  - 21:12/21:16 收到真实群消息后的模块日志：`notify: post chat=tim_2_961114239 title=PenOSCrack 交流群 … channel=m3tim_messages`；`held native handled by module` 正常。无 `sender face icon failed` / `shortcut intent prepare failed` 日志。
  - `dumpsys notification --noredact`：QQ 通知（id=-482623420）extras 含 `modernqq.notify.conversation=modernqq.c5b8745cc6b8008bb3a88aa23ecb4850`、`modernqq.notify.revision=<uuid>`；`Notification.EXTRA_MESSAGES` 5 条 Bundle 均含 `sender_person` 与 `modernqq.notify.{is_me,sender_uid,sender_uin,msg_id}`；通知 `shortcut=m3tim_chat_-482623420 found valid? true`。
  - `dumpsys shortcut`：`m3tim_chat_-482623420` 为动态长按快捷方式，activity=`com.tencent.mobileqq/.activity.SplashActivity`，label=`PenOSCrack 交流群`，extras `modernqq.shortcut.icon_version=3`，persons 有 Person，intents 为 `act=com.tencent.mobileqq.action.MAINACTIVITY … /PersistableBundle[{open_chatfragment=true, entrance=6, key_notification_click_action=true, m3tim_chat_id=tim_2_961114239, key_peerUin=961114239, key_peerId=961114239, key_chat_name=PenOSCrack 交流群, key_chat_type=2}]`，bitmapPath 存在（30251 B）。
  - `cmd statusbar expand-notifications` + `uiautomator dump /sdcard/ui.xml`：通知文本含 `PenOSCrack 交流群`、`[X5]INFC`、`在官网下载`、`浮窗回复`、`回复`；screencap `/tmp/sr4.png` 显示 5 条 MessagingStyle 群消息、每条带不同发送者 QQ 头像（[x7p]、[X5]INFC、LumeY 等）+ 表情快捷回复按钮（未模拟点击）。
  - 未做：快捷回复回显去重 / 旧 revision 拒绝 / shortcut 原位更新的用户点按验收（需要用户从通知栏点「回复」实测）。

### 20:20 Material3TIM 迁移项目结束

- 按用户要求结束 Material3TIM v0.3.0 → ModernQQ 迁移项目，不再继续后续验收与迭代。
- 已发版内容：P0 随 v0.9.8（versionCode 24）、P1 随 v0.9.9（versionCode 25）、P2（多账号切换、频道页、超级表情/小黄脸点击播放动画、QqBridge 渐进拆分设计文档）及本地修复（群聊头像、撤销联系人页频道改动）随 v1.0.0（versionCode 26，commit `4f7fcf9`，tag `26-1.0.0`）提交发布；发布记录文档提交 `20c1dc8`。
- 未迁/未启动项：拖动呼出键盘开关（依赖 `ImeInsetDragController` 输入区重构）、QqBridge 渐进拆分实现（仅 `docs/QqBridge渐进拆分.md` 设计文档，未动代码）、频道页联系人「特殊」分区（已按用户要求撤销）。`Material3TIM/` 参考目录保留只读，未删除。
- 本轮仅更新 HANDOFF/TODO/迁移文档的项目状态，无源码改动。

### 20:06 发版 v1.0.0（versionCode 26）

- 版本号：`app/build.gradle.kts` → `versionCode = 26` / `versionName = "1.0.0"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=1.0.0` / `versionCode=26`。
- 包含内容（自 v0.9.9 起 P2 全部批次）：
  - 多账号切换完整链路（`83e1854`..`c6201d9` + `6a9c864`）：长按底栏「我的」账号菜单、切号刷新会话/资料/回主界面、底部三套悬浮底栏兼容、Material 与 Miuix 两套。
  - 频道页完整迁移（`7a03720`/`fc2de04`/`01cce72`/`039ae69`）：首页「频道」伪会话入口（可本地置顶）、设置「首页显示频道」、自写 Compose 外壳 + 内嵌 WebView（按当前 uin 注入 Cookie、UA 追加 QQ 标识、无登录态提示与重试、右上用 QQ 内置浏览器打开、返回键回退 H5 历史、进频道清旧身份、切号清 WebView 鉴权）。
  - 超级表情 / 小黄脸点击播放动画（`b3e71d0`）：默认静态，点击整块气泡播放一次 Lottie / APNG-GIF，播完回静态可重播。
  - QqBridge 渐进拆分设计文档（`392e71f`）：`docs/QqBridge渐进拆分.md`。
  - 修复：联系人页按用户要求撤销频道改动（恢复原样）；QQ>联系人>群聊 群聊行不显示头像。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 24s**；APK 4,855,301 B，sha256 `34ea97a13b24c63a3cb28d520df8077da638a4fe05740c49e0e2d98c95c5de1a`。
- 提交与发布：`4f7fcf9 release: v1.0.0 (versionCode 26)`，tag `26-1.0.0`；`git ls-remote` 校验 main 与 tag 均指向 `4f7fcf9`。两仓库 release 均含 `ModernQQ-v1.0.0.apk`（4,855,301 B，sha256 `34ea97a13b24c63a3cb28d520df8077da638a4fe05740c49e0e2d98c95c5de1a`）：`HaperWu/ModernQQ`（`v1.0.0 (versionCode 26)`）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v1.0.0`）。
- 装机 `7d047e79`：`adb install -r` Success；`dumpsys package` → `versionCode=26 versionName=1.0.0`；新 APK 路径 `/data/app/~~Gsi-xWJPjOjEgvZsKcn_BQ==/io.github.haperwu.modernqq-1XKHrNjCT0vX2V3ftsx7Jg==/base.apk`；`lspd_enable.py` 重新注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db → reboot；解锁冷启 QQ：`loadRecentChats: 8 conversations, avatars=7, c2cAvatars=5/6, groupAvatars=2/2`，会话列表截图正常，QQ 进程 `FATAL EXCEPTION` 0。

### 19:55 P2 收尾：超级表情点击播放动画 + QqBridge 渐进拆分设计文档（未提交）

- **超级表情/小黄脸点击播放动画（`b3e71d0`）**
  - `data/model/Message.kt`：`ChatPart`/`ChatMessage` 各加 `faceServerId: Int = 0`。
  - `data/source/AppDataSources.kt`：`EmojiSource.loadSystemFaceAnimDrawable(serverId): Drawable? = null`。
  - `xposed/QqBridge.kt`：`ElementInfo.faceServerId`；`describeElementsWithParts`/`describeElements` 的超级表情与小黄脸解析写入 `faceServerId`；`buildMessage` 透传；新增 `systemFaceAnimDrawable`（`QQSysFaceUtil.convertToLocal` + `getFaceGifDrawable`，失败 `Log.w(TAG, "sysFace: anim drawable failed …")` 返回 null）；`QqEmojiSource` override。
  - `ui/component/SuperEmojiAnimation.kt`：重写为「默认静态 PNG + `clickToPlay` 时 `LottieAnimatable` 播放一次（`playToken` 可由整个气泡触发）+ 再次点击可重播」；`ui/component/SystemFaceAnimation.kt` 新增（点击加载 APNG/GIF Drawable 播放一次，1500ms 超时回退静态 PNG）。
  - `ui/screen/chat/ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：`InlinePartsBubble*` 增加 `facePlayToken`，系统小黄脸改走 `SystemFaceAnimation`、超级表情 `clickToPlay = true`；`SystemFaceBubble*` / `SuperEmojiBubble*` 外层整块 `Box.clickable(indication = null)` 递增 token 并传 `faceServerId = message.faceServerId`；两套同步。
- **QqBridge 渐进拆分设计文档（`392e71f` docs）**：新增 `docs/QqBridge渐进拆分.md`（背景：`QqBridge.kt` 约 29,332 行 / 846 个函数声明；目标/非目标、硬约束、当前区块行号锚点表、阶段 0-3 拆分顺序、风险应对、最小下一步）。只写文档，未开始代码拆分。
- **构建**：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 31s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 34s（APK 4,855,321 B，sha256 `959eada347a0837d23fa6fe1fa227285467183fb6580f0530bbf085385018975`）；版本未 bump（0.9.9/25），未 commit/push。
- **装机 `7d047e79`**：`adb install -r` Success；新路径 `/data/app/~~TJH4q7mvXDRKcqX0TFy3dw==/io.github.haperwu.modernqq-ePEr-rgWnAYFFLo_TupLjA==/base.apk`；重新注册 LSPosed（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db → reboot；`dumpsys package` versionCode=25 / versionName=0.9.9；解锁冷启 QQ：`compose lifecycle -> RESUMED`，会话列表截图正常，QQ 进程 `FATAL EXCEPTION` 0。
- **待用户点按验收**：聊天里点超级表情播放一次动画、播完回静态、再点可重播；点小黄脸播放一次 APNG/GIF、无资源保持静态；文字+表情混排整块可点；Material/Miuix 两套。日志关键字 `ModernQQ: sysFace: anim drawable failed`.

### 19:35 修复：QQ>联系人>群聊 群聊行不显示头像（未提交）

- 根因：`GroupChatsMaterial.kt` 与 `GroupChatsMiuix.kt` 的群聊行只传了 `name/seed/size/isGroup=true`，未像首页消息列表那样传 `avatarPath`，`ChatAvatar` 只能回退到群图标占位。
- 修复：两处 `ChatAvatar` 调用补 `avatarPath = rememberContactAvatarPath(chat.id, chat.avatarPath)`（import `io.github.haperwu.modernqq.ui.component.rememberContactAvatarPath`），与首页会话列表同源（本机已下载/缓存群头像优先，否则用 `chat.avatarPath`）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 2s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 5s（APK 4,850,861 B，sha256 `3b50da143bc5dca3332805a24cf6692f5d86b8e64d701087c4ade6dfc226d428`）；版本未 bump（0.9.9/25），未 commit/push。
- 装机 `7d047e79`：`adb install -r` Success；新路径 `/data/app/~~JTOrFN4zdepnUo4sNHRrPA==/io.github.haperwu.modernqq-XaQQpyeSFfY3aVp-QJHo3g==/base.apk`；重新注册 LSPosed（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db → reboot；`versionCode=25 versionName=0.9.9`；解锁冷启 QQ：`compose lifecycle -> RESUMED`、`loadRecentChats: 8 conversations, avatars=7, c2cAvatars=5/6, groupAvatars=2/2`，会话列表截图正常，QQ 进程 `FATAL EXCEPTION` 0。
- 待用户点按验收：QQ → 联系人 → 群聊，每行应显示群头像（与首页消息列表一致）；Material 与 Miuix 两套风格各看一遍；无头像的群仍显示群图标占位。

### 19:18 撤销联系人页频道改动（用户要求，未提交）

- 用 `git checkout HEAD --` 还原 `ContactsMaterial.kt` / `ContactsMiuix.kt` / `ContactsPager.kt`：联系人页恢复原样（快捷入口仍含「频道」→ 原宿主频道跳转逻辑 `onOpenGuild`/`MyGuilds`/原生频道 tab；无「特殊」分区；第四项仍非「公众号」）。
- `strings.xml` 删除已无引用的 `contacts_special`；其余频道相关 strings（`profile_channels`/`channel_login_unavailable`/`channel_open_in_tim_browser`/`channel_retry`）保留，供频道页使用。
- 频道页其余部分（`Channels*`/`ChannelEntryAvatar`/首页频道入口/设置「首页显示频道」/`QqBridge.openInTimBrowser`）保持不动。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 4s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 5s（APK 4,850,841 B，sha256 `e59120ab0b89d6dc2ae75799ee4c693cd6c7025576ebcdb4470a7e19b8c520e0`）；版本未 bump（0.9.9/25）。

### 18:20 Material3TIM v0.3.0 → ModernQQ 迁移 P2-2：频道页完整迁移（`7a03720`/`fc2de04`/`01cce72`/`039ae69` 页面侧，未提交）

- 新增：`ui/component/ChannelEntryAvatar.kt`（首页「频道」固定图标圆底头像，Material/Miuix 各取 `primaryContainer`/`onPrimaryContainer`）；`ui/screen/profile/ChannelWebContent.kt`（内嵌系统 WebView，`CHANNELS_URL="https://pd.qq.com/"`、`ChannelWebController`、`applyCookieHeaderToSystemWebView` 跳过 Path/Domain/Expires 属性并 host-only 写入、`clearChannelWebAuthState`/`clearChannelWebAuthStateAwait`、UA 补 ` QQ/8.9.85`、`channelWebCookie` 注入 + `skey/p_skey` 判定、无登录态显示 `channel_login_unavailable` + 「用 QQ 内置浏览器打开」/重试；页面内 BackHandler 优先回退 H5 历史）；`ChannelsScreen.kt`；`ChannelsMaterial.kt`（Material3 Scaffold/TopAppBar + `expressiveTopAppBarColors` + `TopBarBackButton` + 右上 OpenInBrowser 按钮）；`ChannelsMiuix.kt`（HyperTopAppBar/HyperTopBarGlassButton/MiuixIcons.Back + `LocalPageBackdrop`）。
- 数据/桥接：`AppDataSources.kt` MessageSource 新增 `fun openInTimBrowser(url: String): Boolean = false`；`QqBridge.kt` 在 `openArkUrl` 前新增 `openInTimBrowser`/`openInTimBrowserOnMain`（`QQBrowserDelegationActivity` + `fling_action_key=2`/`fling_code_key=activity.hashCode()`/`useDefBackText`/`param_force_internal_browser`/`url`，失败回退 `openArkUrlOnMain`）；`QqMessageSource.openInTimBrowser` override。
- 设置：`SettingsRepository` 加 `var showChannelOnHome: Boolean`；`SettingsRepositoryImpl` 加 `const val KEY_SHOW_CHANNEL_ON_HOME = "show_channel_on_home"`（默认 false）；`SettingsUiState` 加字段与 `SettingsScreenActions.onSetShowChannelOnHome`；`SettingsViewModel` 映射 + `setShowChannelOnHome`；`SettingsScreen`/`SettingsMaterial`（`SegmentedSwitchItem` + `Icons.Filled.Forum`）/`SettingsMiuix`（`CardItem("showChannelOnHome")` + `SwitchPreference`）接线；strings_settings 新增 `settings_show_channel_on_home(_summary)`。
- 会话首页：`ChatViewModel.kt` 新增 `ChannelEntryChatId="modernqq_channels_entry"`、`channelEntryChat`、`dedupeChatsById`、`withChannelEntry`（未置顶时排最前；置顶时排置顶组末尾）、`channelEntryPrefs` 用 `modernqq_host` key `home_channel_entry_pinned`；`showChannelOnHome` 读 `SettingsRepositoryImpl` 并监听 prefs 变更；`composeHomeChats` 接入 allChats 初始/实时/刷新；`setPinned` 对频道伪会话本地持久化置顶；`onCleared` 注销监听。
- 列表/点击：`ChatMaterial.kt`/`ChatMiuix.kt` 点击 `ChannelEntryChatId → navigator.push(Route.Channels)`；头像分支优先 `ChannelEntryAvatar`；`ChatAvatar` 调用传 `showGroupMarker = false`；`ChatCardActionMenu` 对频道伪会话只返回置顶/取消置顶项；`ChatAvatar.kt` 加 `showGroupMarker: Boolean = true` 并 `if (isGroup && showGroupMarker)`。
- 路由/联系人：`Routes.kt` 加 `Channels`；`ModernQQRoot.kt` 注册 `entry<Route.Channels> { ChannelsScreen() }` 并支持 qa 深链 `channels`；`ContactsMaterial/Miuix` 快捷入口移除「频道」改「公众号」（`Campaign`/`Promotions`），新增「特殊」分区（频道 / 群助手，Material `SegmentedColumn` + `SegmentedListItem`；Miuix `Text` + `groupedCardItems`/`CardItem` + `ArrowPreference`）；`ContactsPager.kt`、两套联系人页去掉 `onOpenGuild` 参数与宿主频道跳转逻辑；strings.xml 增 `contacts_special/profile_channels/channel_login_unavailable/channel_open_in_tim_browser/channel_retry`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 42s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 44s（APK 4,852,977 B，sha256 `e916c5e6327c593a925a3a2d57c63eda1b919273213e60407f70ec936af49689`）；版本未 bump（0.9.9/25），未 commit/push。
- 装机 `7d047e79`：`adb install -r` Success；新路径 `/data/app/~~xtxx4JKyPteLEw5Vkyt-RA==/io.github.haperwu.modernqq-yKBgTY2CA9A4W2tV4ZwYhQ==/base.apk`；`adb shell su -c 'cat /data/adb/lspd/config/modules_config.db'` 拉 db → `lspd_enable.py` 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 + `adb reboot`；`versionCode=25 versionName=0.9.9`；解锁冷启 QQ：`onModuleLoaded process=com.tencent.mobileqq:MSF`、`onPackageReady entry pkg=com.tencent.mobileqq first=true`、`loadRecentChats: 8 conversations …`，截图会话列表正常；QQ 进程 `FATAL EXCEPTION` 0。
- 待用户点按验收：设置里打开「首页显示频道」→ 消息列表顶部出现「频道」卡片（图标头像、无群角标），点击进入内置 WebView 频道页并带登录态；长按频道卡片只出现置顶/取消置顶；联系人页「特殊」分区有「频道」「群助手」两项（频道→频道页；群助手→群助手页），「群聊/分组/公众号/新的朋友」快捷入口不变；频道页右上按钮可用 QQ 内置浏览器打开；无登录态时显示提示与重试/内置浏览器按钮；返回键先回退 H5 历史。

### 17:30 Material3TIM v0.3.0 → ModernQQ 迁移 P2-1：多账号切换完整链路（`83e1854`..`c6201d9` + `6a9c864`，未提交）

- 数据层：新增 `data/model/Account.kt`（`AccountEntry(name, uin, isCurrent)`、`displayName = "${name.ifBlank { uin }}($uin)"`）；`data/source/AppDataSources.kt` 新增 `interface AccountSource`（`listAccounts()`/`switchAccount(uin)`/`resetAfterAccountSwitch()`/`loadCurrentProfile()` 默认实现）、`@Volatile var accountSource: AccountSource?`、`hasLiveAccounts`。
- 桥接：`QqBridge.kt` 新增 `listAccounts()`（`com.tencent.mobileqq.account.repository.d` 的 `d()`/`b()` 读 QQAccount 缓存，type 1/0 保留，昵称空时用 `loadSelfProfile()`/`loadUserProfile()` 按 uin 补齐；fallback `mqq.app.MobileQQ.sMobileQQ.sortAccountList`；缓存为空时回退当前账号；日志 `accounts: list size=…`）、`switchAccount(uin)`（`qrouteApiClass("com.tencent.mobileqq.login.api.IDirectLoginService")` + `com.tencent.mobileqq.login.api.a` Proxy，`mainHandler.post` 调用，1.5s 等回调 a()=成功/b()=失败，超时按已发起处理，相同 uin 直接 true）、`resetAfterAccountSwitch()`（`resetSessionState()` + `appRuntime = null` + 清 `recentChatsCache`/`cachedBuddyReqs`/`buddyReqTimeByUid`/`suspiciousFetchedOnce` + `channelForceFreshAuth = true`；ModernQQ 无 `processedFriendRequests` 字段未迁）；文件末尾新增 `internal class QqAccountSource : AccountSource`。`UiHost.kt` install 注册 `AppDataSources.accountSource = QqAccountSource()`。
- 底栏长按：新增 `ui/component/bottombar/BottomBarLongPress.kt`（`Modifier.longPressTab(onLongPress)`，Initial pass + longPressTimeout，长按后消费后续事件）；`BottomBar.kt`/`BottomBarMaterial.kt`/`BottomBarMiuix.kt`（标准 NavigationBarItem、Original FloatingNavigationBarItem、GlassNavigationBar 整体 modifier、iOS-like FloatingBottomBarItem）/`LauncherFloatingBottomBar.kt` 透传 `onProfileLongPress`。
- 菜单：`ui/component/miuix/glass/GlassMenuHost.kt` 的 `GlassMenuEntry` 新增 `contentColor: Color? = null`，`GlassMenuItem` 用 `entry.contentColor ?: if (entry.isDanger) GlassMenuDangerColor else onSurfaceContainer`（`6a9c864`：Miuix 当前账号高亮 primary，M3E 不做文字上色）。
- UI：`ui/MainActivity.kt` MainScreen 新增多账号状态与回调（`accountScope`/`accountSource`/`GlassMenuState`/`rememberGlassPopupAnchor`/`rootSize`/`navBottomPx`/`bottomBarHeightPx`、锚点 = `(rootSize.width*5/6, rootSize.height-navBottomPx-80.dp)`）；`onSelectAccount`（切号→`LiveChats.update(null)`/`LiveContacts.update(null)`/`ChatMessagePreviewCache.clear()`/`LocalImageCache.clear()`→`resetAfterAccountSwitch()`→20×600ms 轮询 `loadCurrentProfile()` 直到 `timId == uin`→`LiveProfile.update`→`LiveChats.refresh()`→`findHostActivity(localView.context)?.recreate()`）；`onProfileLongPress`（无 `accountSource` Toast `account_switch_unavailable`；Miuix `GlassMenuHost` 当前账号 primary、`contentColor`；M3E `OffsetAnchoredExpressiveMenu` + `SelectableDropdownMenuItem`）；根布局包 `Box(...onGloballyPositioned { rootSize = it.size })`，Miuix 1dp `glassPopupAnchor(..., cornerRadius = 24.dp, floating = true)` + `GlassMenuHost(accountGlassMenu)`；`strings_settings.xml` 新增 `account_switch_unavailable`、`account_switch_failed`。`findHostActivity` 在 ModernQQ 是顶层普通函数（非 Context 扩展），调用写 `findHostActivity(localView.context)`。
- 未迁子项：`clearChannelWebAuthState()`（频道页 P2 未迁，频道 WebView Cookie/localStorage 清理随频道页处理）；ModernQQ 无 `processedFriendRequests`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 28s（APK 4,834,653 B，sha256 `d639e98949c554f0950974f3ab4afc5a6f87808224762a5c3668efa08366a61f`）；版本未 bump（0.9.9/25），未 commit/push。
- 装机 `7d047e79`：脚本第 4/6 步拉取 db 为空（su cp 未生效），改用 `su -c 'cat /data/adb/lspd/config/modules_config.db' > /tmp/modernqq-lspd/modules_config.db` 后手动 `python3 tools/lspd_enable.py …` → modules/state(1,0)/scope(`com.tencent.mobileqq`)/wal checkpoint ok；推回 db、删 wal/shm 报 Permission denied 后手动 `adb reboot`；`dumpsys package io.github.haperwu.modernqq` → `versionCode=25 versionName=0.9.9`；解锁冷启 QQ：`ModernQQ: onPackageReady entry pkg=com.tencent.mobileqq first=true`、`onModuleLoaded process=com.tencent.mobileqq:MSF`、`loadRecentChats: 8 conversations …`，截图会话列表正常；QQ 进程 `FATAL EXCEPTION` 0。
- 待用户点按验收：长按底栏「我的」（M3E / Miuix 标准、Original/Glass/iOS-like 悬浮底栏）弹出账号菜单；当前账号在 Miuix Glass 里高亮 primary、M3E 不上色；点击其他账号后切号、资料/会话刷新并回到主界面；相同账号不切换；独立 App 长按提示「多账号切换仅在 QQ 中可用」；未找到账号时菜单显示「未找到可切换账号」；日志 `accounts: list size=…` / `accounts: switch requested`。

### 17:10 v0.9.9 发布与装机记录

- 提交：`0c80c05 release: v0.9.9 (versionCode 25)`，tag `25-0.9.9`；`git ls-remote` 校验 main 与 tag 均指向 `0c80c05`。
- 两仓库 release 均含 `ModernQQ-v0.9.9.apk`（4,828,073 B，sha256 `9e55cf2bd2d12053dd698a2610379c57b8f8245bd76bb1f150d2cec42315bb83`）：`HaperWu/ModernQQ`（`v0.9.9 (versionCode 25)`）、`Xposed-Modules-Repo/io.github.haperwu.modernqq`（`ModernQQ v0.9.9`）。
- 装机（`7d047e79`）：`./tools/install_and_enable.sh 7d047e79` → `pm install -r` Success；`dumpsys package io.github.haperwu.modernqq` → `versionCode=25 versionName=0.9.9`；LSPosed 重注册（APK 路径 `/data/app/~~_Y5drcj-hKgV7DHqGCn19g==/io.github.haperwu.modernqq-3k19W799E_uVGrnI-PNZGg==/base.apk`，enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 手动 reboot（脚本末尾 rm wal/shm Permission denied 中止）；解锁冷启 QQ：`ModernQQ: onModuleLoaded process=com.tencent.mobileqq:MSF`、`onPackageReady entry pkg=com.tencent.mobileqq first=true`、`loadRecentChats: 8 conversations …`，截图会话列表正常；QQ 进程 `FATAL EXCEPTION` 0。

### 17:06 发版 v0.9.9（versionCode 25）

- 版本号：`app/build.gradle.kts` → `versionCode = 25` / `versionName = "0.9.9"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=0.9.9` / `versionCode=25`。
- 包含内容（自 v0.9.8 起 Material3TIM v0.3.0 迁移 P1 全部批次）：
  - 多选消息逐条转发 / 合并转发；AOSP 风格导航转场；QQ 原生通知点击跳会话修复。
  - 多图消息 elementId 缓存防串图；会话列表去重 + 群助手置顶本地持久化；群主/管理员身份徽标；图文复合消息 + 待发图片预览条。
  - 机器人 Markdown 渲染、内联键盘按钮与机器人标识、微信互通小程序卡片跳转修复。
  - 频道 Cookie；消息发送状态与离线同步（发送失败标记/重试、新消息缺口加载）；通知接管（模块通知、快捷回复/表情/常用语、原生通知去重、MiPush 离线推送、:MSF 待机通知）。
  - 隐藏桌面图标（独立 App 关于页）+ 隐藏后可从 LSPosed 启动（InfoAlias）；QQ 宿主内「关于/设置」精简。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 16s**；APK 4,828,073 B，sha256 `9e55cf2bd2d12053dd698a2610379c57b8f8245bd76bb1f150d2cec42315bb83`。

### 17:00 Material3TIM v0.3.0 → ModernQQ 迁移 P1：频道 Cookie + 消息发送状态/离线同步 + 通知接管（未提交）

- 频道 Cookie（`8b13a8e`）：`QqBridge.kt` 在 `sendTextMessage` 前新增 `channelForceFreshAuth`/`channelLastAuthUin`、`currentChannelUin()`、`channelCookieUin()`、`channelCookieBelongsTo()`、`channelCookieWithCurrentUin()`、`channelWebCookie(url)`（`SwiftBrowserCookieMonster.r(url)` + TBS `CookieManager` + `resolveMannounceAuth` 兜底；切号后按当前 uin 重取，只接受当前账号候选；日志 `channelWeb: cookie(...)`）；`QqMessageSource.channelWebCookie` 转发。
- 消息发送状态/离线同步（`7efb8ec`）：`data/model/Message.kt` 新增 `enum class ChatSendState { SENDING, SENT, FAILED }` 与 `ChatMessage.sendState: ChatSendState? = null`；`QqBridge.mapMsgRecord` 由 `msgRecord.sendStatus` 映射（0=FAILED，1=SENDING，2/3=SENT，其余 null），新增 `requestMessageSync()`（15s 节流 → `msgService.startMsgSync()`）、`loadNewerMessages(chatId, afterSeq, count)`（`getMsgsBySeqAndCount` 5 参 asc=false，2.5s 等）、`resendMessage(chatId, msgId)`（`msgService.resendMsg` 3 参，8s 等）、`invalidateKernelIfHostRestarted()`、`onHostUiAttached()`、`resetSessionState()`；`initKernel` 重置会话状态；`UiHost` install/onActivityResumed 调 `onHostUiAttached()`；`ChatViewModel` 下拉刷新调 `requestMessageSync()`；`AppDataSources.MessageSource` 补 `loadNewerMessages`/`channelWebCookie`/`requestMessageSync`/`resendMessage` 默认方法。
- 发送失败 UI + 断网缺口（`32d8f66`）：`ChatDetailScreen.kt` 新增 `failedLocalMessageIds`、`retryMessage`、`hasNewerGap`、`newerCursorSeq`、`loadingNewerPage`、`refreshNewerGap()`、`loadNewerPage()`、`onRequestNewerMessages`、`markLocalSendFailed`/`redeliverLocalMessage`；文本/图片/视频/图文复合发送失败时标记本地消息失败；`onRetryFailedMessage` 确认后重发；两套 `ChatDetailMaterial/Miuix` 接 `failedMessageIds`/`onRetryFailedMessage`/`newerGapActive`/`newerGapBoundary`/`onRequestNewerMessages`，失败消息旁红色重试图标（`SendFailedBadge*`）+ 点击重试对话框 + 顶部「有新消息」缺口提示；`strings_chat.xml` 新增 `chat_message_send_failed`、`chat_message_resend_failed`、`chat_retry_send_title/confirm/content/dismiss`、`chat_newer_messages_gap`、`chat_newer_messages_load`。
- 通知接管（`7560401`/`b3444af`/`229124e`/`af39608` 等）：`QqBridge.kt` 在 object 收尾前插入上游通知块（`NOTIFY_CHANNEL_ID="m3tim_messages"`、`maybePostMessageNotification`、快捷回复/表情/自定义常用语、`cancelNativeChatNotifications`、`notificationPendingIntent`/`splashChatIntent`、图片刷新等）及 helper（`warmUpPushListener`、`shouldSuppressNativeChatNotify`、`shouldHoldNativeChatNotify`、`moduleHandledSince`、`hasActiveModuleNotification`、`cleanupNativeChatNotifications`、`repostActiveNotifications`、`onAppForeground`、`chatIdForPushPeer`、`uidFromUinForPush`、`prepareReplyChat`、`sendQuickFace*` 等）；`requestImageUrlDownload` 支持 `onReady` 回调与 `absoluteImageUrl`；`handleKernelMsgPush` 的 NEW 事件调用 `enqueueMessageNotification`。
- 新增文件：`data/model/QqFaceEmoji.kt`（146 个系统表情 Unicode 映射）；`xposed/MiPushHook.kt`、`MsfWakeHook.kt`、`NativeNotifyHook.kt`、`PushWarmupHook.kt`、`ReplyReceiver.kt`、`StandbyNotifyHook.kt`（包名 `io.github.haperwu.modernqq.xposed`，`TimUiHook`→`QqUiHook`、`TimBridge`→`QqBridge`）。
- 接线：`AppUiState.kt` `NavigationRequests` 新增 `EXTRA_PUSH_CHAT_TYPE="m3tim_push_chat_type"`、`EXTRA_PUSH_UIN="m3tim_push_uin"`；`QqUiHook` 新增 `installNotifyHooks`、`hookHostLifecycle`（AppActivity/SplashActivity onStop/onDestroy）、`handlePushIntent`（10s 内轮询解析 chatId → 打开会话），onStop/onDestroy 调 `MsfWakeHook.onMainActivityStopped/Destroyed`，onActivityEvent 调 `QqBridge.onAppForeground/repostActiveNotifications/cleanupNativeChatNotifications` 与 `MsfWakeHook.onAppForeground`；`ModernQQModule.onPackageReady` 非主进程（`:MSF`）也安装通知 hook。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 34s（APK 4,828,077 B，sha256 `951d50b71817467cd491c8f0bbbe87a9f9b56dbdf34f39249b721447b94bd246`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：`./tools/install_and_enable.sh 7d047e79` → `pm install -r` Success、`lspd_enable.py` enabled=1 / scope=com.tencent.mobileqq / wal checkpoint ok；脚本末尾 rm wal/shm 报 Permission denied 中止，手动 reboot；验证 `modules_config.db` modules/state/scope 正常。解锁冷启 QQ：`push: onRecvMsg chat=tim_103_… n=1` → `notify: channel created id=m3tim_messages` → `notify: post chat=tim_103_… title=腾讯新闻 body=对方: [卡片] channel=m3tim_messages`；截图 heads-up 通知与会话列表正常；`FATAL EXCEPTION` 0（设备 log 中唯一一条来自 `com.android.launcher` 的 Oplus 模糊异常，与本模块无关）。
- 待用户点按验收：断网发送文本/图片失败后显示失败标记、点击可重试并更新状态；下拉刷新/重连后离线消息补齐，顶部有新消息缺口时可加载；收到消息弹出模块通知（含标题、正文、头像/图片、快捷回复/表情、常用语），点击/滑动回复跳转对应会话；QQ 退后台且开了通知权限时应替代原生通知不重复；MiPush 离线推送点击（带 chatType/uin）可打开对应会话；杀主进程后待机通知由 `:MSF` 发布；MiuiX/Material 两套风格正常；独立 App 示例页不崩。

### 15:53 QQ 宿主内「关于 / 设置」精简（未提交）

- `AboutScreen.kt` 把已有的 `standalone = AppDataSources.chatSource == null` 传给 `AboutMaterial` / `AboutMiuix` 的 `showStandaloneEntries`；两套 UI 的「示例页面 / 界面风格 / 隐藏桌面图标」整组改为仅独立 App 主界面显示，QQ 宿主内「QQ → 我的 → 关于」只保留头部、简介、GitHub、开源许可。
- 两套设置页（`SettingsMaterial.kt` / `SettingsMiuix.kt`）删除「关于」条目；`SettingsScreen.kt` 去掉 `onOpenAbout`，`SettingsUiState.kt` 的 `SettingsScreenActions` 删除 `onOpenAbout` 字段。
- 构建：compileDebugKotlin（首轮报 `SettingsScreen.kt:23:40 Unresolved reference 'Route'`，恢复 `Route` import 后通过）→ BUILD SUCCESSFUL；`assembleRelease` → BUILD SUCCESSFUL in 1m 4s（APK 4,764,693 B，sha256 `1a7c3d01aa3c2f40b6de7410849ffe4c11b076b40e33916a1a0da983d6dd71b6`）；版本未 bump。
- 装机 `7d047e79`：push + `pm install -r` Success；新路径 `/data/app/~~fAHqIqVzbPxTh250-L3AXQ==/io.github.haperwu.modernqq-xrU_DnjmTy8pwAzNy5kh9A==/base.apk`；`lspd_enable.py` 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁冷启 QQ：`ModernQQ: onPackageReady entry pkg=com.tencent.mobileqq first=true`，FATAL 0。
- 独立 App（`am start -n io.github.haperwu.modernqq/.ui.LauncherAlias`）截图确认「关于」页仍有 示例页面 / 界面风格 / 隐藏桌面图标；QQ 宿主内是否隐藏待用户点按验收。

### 15:46 修复：隐藏桌面图标后无法从 LSPosed 启动（未提交）

- 根因：LSPosed 管理器（`org.lsposed.manager`）通过 `PackageManager.getLaunchIntentForPackage(pkg)` 启动模块；隐藏桌面图标会禁用 `LauncherAlias`，包内不再有启用的 `MAIN + CATEGORY_LAUNCHER`、`CATEGORY_INFO` 组件 → 返回 null，管理器无法启动模块。
- 修复：`AndroidManifest.xml` 新增常开 `<activity-alias android:name=".ui.InfoAlias" android:targetActivity=".ui.MainActivity" android:enabled="true" android:exported="true">`，只带 `MAIN + CATEGORY_INFO` 过滤器。AOSP `getLaunchIntentForPackage()` 在找不到 `CATEGORY_LAUNCHER` 时会优先解析 `CATEGORY_INFO`；`CATEGORY_INFO` 不会出现在桌面应用列表里。`LauncherAlias` 仍只由 `LauncherIconController` 控制显隐。
- 构建：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 23s（APK 4,765,441 B，sha256 `7acf28ffb85b08b0850574270298b3a8a04c8c31edc185716f620ef3fefb0eb1`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push + `pm install -r` Success；新路径 `/data/app/~~zXD3hvefroXzvORJjKMEgQ==/io.github.haperwu.modernqq-DhE6ROsXgbOnbBVYn6vv5g==/base.apk`；`lspd_enable.py` 重注册（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot。
- 真机解析验证（root `pm disable LauncherAlias` 模拟隐藏图标）：
  - `cmd package resolve-activity -a MAIN -c LAUNCHER io.github.haperwu.modernqq` → `No activity found`；`query-activities` 同样为空（桌面上图标消失）。
  - `cmd package resolve-activity -a MAIN -c INFO io.github.haperwu.modernqq` → `io.github.haperwu.modernqq/.ui.InfoAlias`（隐藏状态下仍可被 `getLaunchIntentForPackage` 解析）。
  - `pm enable LauncherAlias` 恢复后 `LAUNCHER` 解析回到 `.ui.LauncherAlias`。
  - 解锁冷启 QQ：`ModernQQ: onPackageReady entry pkg=com.tencent.mobileqq first=true`，截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：独立 App「关于」页打开「隐藏桌面图标」→ 桌面图标消失 → 从 LSPosed 管理器模块入口点击启动应能打开 ModernQQ 主界面（InfoAlias → MainActivity）；从 QQ 内「关于」页重新开启图标后桌面图标恢复。

### 15:35 隐藏桌面图标功能（独立 App 主界面 / 关于页，未提交）

- 入口拆分：`AndroidManifest.xml` 中 `MainActivity` 去掉 MAIN/LAUNCHER 过滤器并改为 `exported=false`，新增 `<activity-alias android:name=".ui.LauncherAlias" android:targetActivity=".ui.MainActivity" android:exported="true" android:enabled="true" android:icon="@mipmap/ic_launcher" android:label="@string/app_name">` 承载桌面入口（仅桌面图标受影响，内部显式跳转和注入形态不变）。
- 新增 `sync/LauncherIconController.kt`：`KEY_HIDE_DESKTOP_ICON="hide_desktop_icon"`（`settings` 偏好，默认 false）；`apply(context)` 读开关并 `setComponentEnabledSetting(ComponentName(BuildConfig.APPLICATION_ID, "io.github.haperwu.modernqq.ui.LauncherAlias"), ENABLED/DISABLED, DONT_KILL_APP)`，内部 `runCatching`，日志 `launcherIcon: visible=…` / `launcherIcon: failed …`。
- 设置链路：`SettingsRepository.hideDesktopIcon` + `SettingsRepositoryImpl`（键 `hide_desktop_icon`，加入 `UI_SETTINGS_KEYS`）；`SettingsUiState.hideDesktopIcon`；`SettingsViewModel.setHideDesktopIcon(enabled)` 写仓库并更新状态，仅当 `AppEnvironment.context.packageName == BuildConfig.APPLICATION_ID`（独立 App 进程）时直接调 `LauncherIconController.apply`；宿主 QQ 进程里写入经 `HostSettingsPrefs` 的显式组件广播（`SettingsSyncReceiver`）落到模块 App 进程，由接收器在 `commit` 成功后调 `LauncherIconController.apply(context)`。
- 进程启动对齐：`ModernQQApplication.onCreate` 在 `AppEnvironment.init` 后调 `LauncherIconController.apply(this)`。
- UI（两套同步）：`AboutScreen.kt` 把 `uiState.hideDesktopIcon` 与 `viewModel::setHideDesktopIcon` 传给 `AboutMaterial` / `AboutMiuix`（参数 `hideDesktopIcon: Boolean = false, onSetHideDesktopIcon: (Boolean) -> Unit = {}`）；AboutMaterial 的 entries `SegmentedColumn` 新增 `SegmentedSwitchItem(title=stringResource(R.string.about_hide_desktop_icon), summary=…, checked, onCheckedChange)`；AboutMiuix 的 `aboutEntries` 分组新增 `CardItem("hideDesktopIcon") { SwitchPreference(title, summary, checked, onCheckedChange) }`。字符串 `strings.xml` 新增 `about_hide_desktop_icon`=隐藏桌面图标、`about_hide_desktop_icon_summary`=隐藏后仍可从 QQ 内的 ModernQQ「关于」页重新显示。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 2s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 8s（APK 4,765,373 B，sha256 `e5ad58149f7b00c49f8c4f80e33e8a962a9643a9f0209dad105cf5c7f49075b0`）；版本未 bump（0.9.8/24）。
- 待用户点按验收：独立 App「关于」页（同时是独立 App 主界面）出现「隐藏桌面图标」开关 → 打开后桌面图标消失（约 1~2 秒）；重开 QQ → 我的 → 关于 里的同名开关仍为开，关闭后桌面图标恢复；MiuiX / Material 两套风格一致；独立 App 示例页不崩。

### 15:07 Material3TIM v0.3.0 → ModernQQ 迁移 P1：机器人内联键盘 + 识别标记（`e8acd3b..61b8a9e`，未提交）

- 数据模型：`data/model/Message.kt` 新增 `RobotButtonItem(label, buttonId, callbackData, enter, isReply, botAppid, msgSeq, chatType, peerUid, anchor)`；`ChatMessage` 新增 `isRobot: Boolean = false`、`robotButtons: List<List<RobotButtonItem>> = emptyList()`（紧跟 `markdown`）；`data/model/Chat.kt` 的 `ChatItem` 新增 `isRobot: Boolean = false`。
- 数据契约：`data/source/AppDataSources.kt` 的 `MessageSource` 新增 `clickRobotButton(chatId, button): Boolean = false`。
- 桥接 `xposed/QqBridge.kt`：`ELEMENT_TYPE_INLINE_KEYBOARD = 17`；`ElementInfo.robotButtons`；`describeElementsWithParts` 解析 `getInlineKeyboardElement` → `getBotAppid` / `getRows` → `row.getButtons` → `label/id/data/enter/isReply/anchor`（空 label、空 row 丢弃；日志 `robotKeyboard: msg=… rows=… anchors=… labels=…` / `robotKeyboard: parse failed …`）；`ChatMessage` 映射 `isRobot = !isMe && isRobotUin(senderUin)`、`robotButtons` 填 `msgSeq=recordSeq`、`chatType=meta?.chatType ?: 0`、`peerUid=meta?.peerUid.orEmpty()`；`mapRecentContact` 判定 `isRobot = !isGroup && !isTroopAssistant && dataLineKind == 0 && isRobotUin(peerUin)`；新增 `clickRobotButton`（8 参 `InlineKeyboardClickInfo("", peerUid, botAppid, msgSeq, buttonId, callbackData, 0, chatType)` + `IClickInlineKeyboardButtonCallback` 动态代理 + `msgService.clickInlineKeyboardButton(info, callback)`，`mainHandler.post`，`CountDownLatch.await(5s)`，`code==0` 判成功，日志 `robotKeyboard: clicked label=… result=…` / `click cb method=… code=…` / `click failed …`）与 `isRobotUin`（`QRoute.api(com.tencent.qqnt.robot.api.IRobotServiceApi)` 反射 `isRobotUin(String)`，`robotUinCache` 只缓存非 null 结果）；`QqMessageSource` 转发 `clickRobotButton`。
- 两套 UI（`ChatDetailMaterial.kt` / `ChatDetailMiuix.kt` 同步）：`TextBubble*` 的 Markdown 分支改为 `Column { MarkdownText(...); RobotInlineKeyboard* }`；Material 用 `ExpressiveToggleButton` + `ButtonGroupDefaults.connectedLeading/Middle/TrailingButtonShapes()` + `expressiveToggleButtonColors(secondaryContainer/onSecondaryContainer)`，行内多按钮等分、`row.size==1 || any(anchor!=0)` 时整行；Miuix 用 `RoundedCornerShape(12.dp)` + `primary.copy(alpha=0.10f)` 底 + 13sp primary 文本；点击走 `robotButtonBusy` + `AppDataSources.messageSource?.clickRobotButton`（IO 线程）并 `Toast`「操作失败，请稍后重试」。机器人图标 `Icons.Rounded.SmartToy`（需 `import androidx.compose.material.icons.rounded.SmartToy`）：会话列表名称后 15dp（`ChatMaterial.kt` / `ChatMiuix.kt`，Material `Icon`；Miuix `Image(rememberVectorPainter)` + `ColorFilter.tint(titleColor)`）、聊天顶栏 19dp、发送者昵称后 14dp。
- 字符串：`res/values/strings_chat.xml` 新增 `robot_badge`=机器人、`robot_button_failed`=操作失败，请稍后重试。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 35s（首次失败两处：`clickRobotButton` 误插到 `QqBridge` object 外导致 `TAG`/`hostClassLoader` unresolved，已移回 object 内；`Icons.Rounded.SmartToy` unresolved，补 `SmartToy` 扩展属性 import；另补 `ChatMiuix.kt` 的 `width` import）；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 2m 16s（APK 4,758,929 B，sha256 `4a33774aa3fcbf5a1cb1ef7e888b75464315077c7082f9346ef7d8be214eddde`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~CjPiJrQt7ysVt7LuJYLXuw==/io.github.haperwu.modernqq-dLoYuXAS4Kzq6ntcuEQy3A==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot（boot_completed=1）；待解锁冷启验证。
- 待用户点按验收：在机器人会话（私信 bot）里收到带按钮的消息 → 气泡下方出现按钮排（多按钮一行等分、单按钮/大按钮整行）；点按钮后服务端回执成功（无 Toast），失败弹「操作失败，请稍后重试」；首页会话列表、聊天顶栏、机器人消息昵称旁出现机器人图标；Material 与 MiuiX 两套风格一致；独立 App 示例页不崩。

### 14:40 Material3TIM v0.3.0 → ModernQQ 迁移 P1：互通卡片跳转修复（`d27e32f` 子项，未提交）

- `ui/util/ExternalLink.kt`：新增 `openInQq(context, url): Boolean`（`mqqapi://forward/url?url=<Uri.encode(url)>&src=<packageName>`，`setPackage("com.tencent.mobileqq")` + CATEGORY_BROWSABLE + NEW_TASK，`UiHost.expectExternalLaunch()`，日志 `opened in QQ:` / `open in QQ failed:`）；`open(context, url, forceExternal: Boolean = false)`，`forceExternal=true` 时 `isQqLink=false` 跳过 QQBrowserActivity 走 Custom Tab / 系统浏览器。
- `ui/screen/chat/ChatDetailScreen.kt`：`openArkCard(context, url, forceExternal: Boolean = false)` 并传 `ExternalLink.open(context, url, forceExternal)`。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：ARK 卡片点击分支在群公告之后新增 `jumpUrl.isNotBlank() && message.arkApp == "com.tencent.miniapp.lua" && ExternalLink.openInQq(context, jumpUrl)` → 交给完整版 QQ 打开；否则 `openArkCard(..., forceExternal = message.arkApp == "com.tencent.miniapp.lua")`。两文件新增 import `io.github.haperwu.modernqq.ui.util.ExternalLink`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 13s（APK 4,750,633 B，sha256 `67ec222f0e4ba3d51b373d4e56d1d2c247a76b4b2c59ad69e9ffc07a92a4e39a`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~svCp2eRpKESpLini-5gB4Q==/io.github.haperwu.modernqq-uv34SaVMdc3gpR1m732vaA==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → am start SplashActivity；截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：聊天里点一个微信互通小程序卡片（`com.tencent.miniapp.lua`）→ 应交给本机完整版 QQ 打开（未登录 QQ 进登录页属预期）；QQ 不可用时应退回外部浏览器；普通第三方 ARK 卡片、群公告 ARK 行为不变。

### 14:35 Material3TIM v0.3.0 → ModernQQ 迁移 P1：机器人 Markdown 渲染（`d27e32f` 子项，未提交）

- 新增 `ui/component/markdown/MarkdownText.kt`（自上游 origin/main 404215d 657 行版本适配：package/import/`R.string.chat_info_copied`/TAG=`ModernQQ`/缓存目录 `cacheDir/modernqq_md_img/<md5>.img`；含 `MarkdownColors` 无 buttonBackground、`MarkdownText`、`LocalMarkdownInlineCmd`、`inlineCmdSender`、`parseBlocks/parseInline/parseInlineCmd`、`MarkdownImage`（`localPathNow` 点击时现算）、`CodeBlockView`）。
- `data/model/Message.kt`：`ChatMessage` 新增 `val markdown: String = ""`（位于 `parts` 后）。
- `ui/screen/chat/ChatComposerState.kt`：新增 `pendingImeWake`、`setInlineCommand(botAt, command)`（群聊前置 `@bot`、重建 atTargets、置 pendingImeWake）、`consumePendingImeWake()`。
- `xposed/QqBridge.kt`：`ElementInfo` 新增 `val markdown = ""`；`describeElements` 的 `ELEMENT_TYPE_MARKDOWN` 分支改为剥协议头（`Regex("^\\s*\\[\\]\\([^)]*\\)\\s*\\n?")`）→ `headerless.take(8000)` 存 markdown、去标记纯文本 `plain.take(2000)` 作 content；`describeElementsWithParts` 新增 `markdownRaw` 与 `ELEMENT_TYPE_MARKDOWN` 分支（原文累积 + 纯文本进 textBuffer），单 TEXT part 带 `markdown=markdownRaw`、单 IMAGE part 带 `elementId=part.elementId`、primary 带 `markdown=markdownRaw`；`ChatMessage(markdown = described.markdown)`；`resolvePicPart` 的 `sourcePath` 兜底收紧为 `takeIf { pathUsable(it) }`；新增 `requestPicThumb(chatId, msgId, elementId)`（`getRichMediaElement` + `buildRichMediaElementGetReq(downloadType=2, thumbSize=0, downSourceType=1, triggerType=1)`，key `pic:$msgId:$elementId` 去重，日志 `requested pic thumb:`/`request pic thumb failed:`）；消息映射在 VOICE 触发后新增 `IMAGE && !pathUsable(imagePath)` → `requestPicThumb` 触发。
- `ui/screen/chat/ChatDetailScreen.kt`：`key(chat.id)` 块内新增 `onInlineCmd`（群聊 `chat.isGroup && senderUid` 时构造 `AtTarget("@昵称"/"@uin"/"@机器人", uid)`；`composer.setInlineCommand(botAt, command)`；`autoSend` 时 `onSend(composer.text)` + `composer.clearText()`），`CompositionLocalProvider` 增加 `LocalMarkdownInlineCmd provides onInlineCmd`。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：import `asImageBitmap`/`MarkdownColors`/`MarkdownText`/`inlineCmdSender`；`TextBubble*` 在 `message.markdown.isNotBlank()` 时渲染 `MarkdownText`（主题色：Material `surfaceContainerHighest`、Miuix `surface`；link 自己=content 否则 primary；onButton 无底色可点文字；`onInlineCommand = inlineCmdSender(message)`；`onImage` 用 `asImageBitmap` + 宽度标记/实际比例 + `clickable` 跳 `Route.ChatImage(imagePath=localPath, chatId, msgId, elementId=0L)`，占位灰框；其余分支保持原 `linkifyContent` 文本）；`ChatInputBar*` 新增 `LaunchedEffect(composer.pendingImeWake)`：`consumePendingImeWake()` → `requestFocus()` → `delay(350)` → 键盘不可见则 `imeController.requestShow("inlineCmd")`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 29s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 30s（APK 4,751,017 B，sha256 `9cc342b2be7473e3f3a9924da32f3363f59f44523f3a9f0ce3973309a571d47d`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~xoD2wsXVTGQnB9V87c4wyA==/io.github.haperwu.modernqq-aR3d6m7DXQJWkHFk0kGi-g==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → am start SplashActivity；截图会话列表正常，`ModernQQ: push: onRecvMsg` 等日志正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：给机器人发消息/在机器人对话里看 Markdown 气泡（标题/列表/引用/代码块/行内链接/图片）；点击代码块复制；点击 Markdown 图片进图片预览；点击内联命令文字：输入框填入命令（群聊自动 `@机器人`）并拉起键盘；`enter` 命令直接发送。
- 未迁（`d27e32f` 其余子项，留下一轮）：互通卡片 `ExternalLink.openInQq/forceExternal` 与 `arkApp == "com.tencent.miniapp.lua"` 处理；内联键盘（`e8acd3b` 等，type 17 `robotButtons`/`clickInlineKeyboardButton`）。

### 14:20 Material3TIM v0.3.0 → ModernQQ 迁移 P1：图文复合消息 + 待发送图片预览条（`8b13a8e` 子项，未提交）

- 与 VHAqq 选图确认层（`PickedImagesEditDialog` + 相册确认 + QQ 原生图片编辑器）合并：相册/拍照选图后仍走确认/编辑，确认后不再立即发送，而是进入输入框下方预览条，可继续输入文字一起发送；编辑器不可用（独立 App）时直接进入预览条。
- `data/model/Message.kt`：新增 `PendingImage(path, width, height)`。
- `ui/screen/chat/ChatComposerState.kt`：新增 `pendingImages` 状态与 `addPendingImages`/`removePendingImage`/`clearPendingImages`；saver 序列化到 `path\u0002w\u0002h`（`\u0001` 分隔）作为第 5 项，恢复时解析。
- `ui/screen/chat/ChatPendingImageStrip.kt`（新增）：输入框下方 64.dp 正方形横向滚动预览条，右上角圆形关闭按钮，两套 UI 共享。
- `data/source/AppDataSources.kt`：`MessageSource` 新增默认方法 `sendImagesWithText(chatId, text, images, replyToMsgId=0, replySenderUid="", replySourceText="") = false`（位于 `sendImage` 前）。
- `xposed/QqBridge.kt`：新增 `sendImagesWithText(...)`（`createReplyElementForSend` + `newPlainTextElement` + `qrouteMsgUtilApi().createPicElement(path,false,0)` 循环 + `sendElements`；跳过缺失文件；无图片时退化为文本；日志 `sendImagesWithText: … ok=` / `sendImagesWithText failed:`）；`QqMessageSource` 增加 override。
- `ChatDetailScreen.kt`：`composer` 提前到选图代码之前；`copyAndSendPickedImage` → `copyAndStagePickedImage`（复制/解码后 `addPendingImages` + `closePanels`）；相册 picker 的编辑器分支与 `canEdit=false` 分支、`onSendPickedImages`、编辑器结果（drafts 为空时）全部改为入队；`onSend` 增加 `send@` 复合分支（待发图片非空：构建 parts / 单图无文字走旧单图字段、乐观 `ChatMessage(type=IMAGE)`、`sendImagesWithText`、清空 pending/at/text；成功 reload+`adoptLocalMedia`，失败移除乐观消息并 Toast）；`isOptimisticEcho` 增加双方含 IMAGE part 匹配。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：输入栏下方插入 `ChatPendingImageStrip`；`submit` 改为 `text.isNotEmpty() || composer.pendingImages.isNotEmpty()`；加号按钮显示条件改为 `(text.isEmpty() && pendingImages.isEmpty()) || voiceMode`。
- `strings.xml`：`chat_image_edit_dialog_summary` 改为「…确定后进入输入框下方，可继续输入文字一起发送」；`chat_image_edit_dialog_send`「发送（%d）」→「确定（%d）」；`ChatPickedImagesDialog` 注释更新。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 27s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 26s（APK 4,735,209 B，sha256 `aa57c1cac6eef20450d7ea97ae229b7294d264f491ce206f2b6547664e4c7365`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~6f9GsOk5ROcx_Gp_MNPK-A==/io.github.haperwu.modernqq-6NjYXUW7VlTWep2xDl4hVQ==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → am start SplashActivity；截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：相册选 1~9 张图 → 确认层（可编辑）→ 点「确定」后输入框下方出现方形预览条（可左滑、点 × 移除）；不输文字点发送 → 只发图片；输入文字点发送 → 对方收到文字+多图同一条复合消息；拍照后同样进入预览条；发送后乐观气泡（单图/多图+文字）出现且回显不重复；独立 App 示例页选图不崩。

### 14:05 Material3TIM v0.3.0 → ModernQQ 迁移 P1：群主/管理员身份徽标（`8b13a8e` 子项，未提交）

- `data/model/Message.kt`：`GroupMemberRole` 枚举后新增 `List<ChatMember>.toGroupRoleMap()`（uid / uin / name:xxx 三 key；name 仅兜底）与 `ChatMessage.groupRoleOf(roles)`（senderUid → senderUin → name:senderName）。
- `data/source/AppDataSources.kt`：`ChatSource` 新增 `loadGroupMemberRoles(chatId): Map<String, GroupMemberRole>? = null`。
- `xposed/QqBridge.kt`：`ensureGroupMembersForManage` 前新增 `fun loadGroupMemberRoles(chatId)`（`ensureGroupMembersForManage` → `members.toGroupRoleMap()`，空返回 null，失败 log `groupRoles($chatId) failed`）；`QqChatSource` 增加 override；import `toGroupRoleMap`。
- `ui/screen/chat/ChatDetailScreen.kt`：新增 `memberRoles` 状态（`remember(chat.id)`）；`canRecallOthers` 的 LaunchedEffect 中追加 `AppDataSources.chatSource?.loadGroupMemberRoles(chat.id)`；`LiveEvents` MEMBERS 刷新段追加 `memberRoles = refreshed.toGroupRoleMap()`；两处 UI 调用传 `memberRoles = memberRoles`。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：`ChatDetail*`、`ChatMessageItem*`、`MessageRow*` 增加 `memberRoles` / `senderRole` 参数；items 处 `senderRole = item.message.groupRoleOf(memberRoles)`；发送者昵称块包进 `Row(verticalAlignment = Alignment.CenterVertically)`，`group.isGroupStart && (senderRole == OWNER || ADMIN)` 时在昵称前渲染 `SenderRoleBadgeMaterial`（:3287）/ `SenderRoleBadgeMiuix`（:3364）。
- `res/values/strings_chat.xml`：新增 `chat_pending_image_remove`=移除图片、`chat_role_owner`=群主、`chat_role_admin`=管理员。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 27s（仅既有 warning）；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 23s（APK 4,735,137 B，sha256 `d6b291271cc6e0cb155cb731822f529dc0a7fbe996c2e0f9fffeb71348a7a76c`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~KUx0ny8oe4djFcViY-nl6Q==/io.github.haperwu.modernqq-jM77ElS5wcCYMid0uyJ4VA==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → am start SplashActivity；截图会话列表正常，`dumpsys package` versionName=0.9.8，`FATAL EXCEPTION` 0。
- 待用户点按验收：群聊里群主/管理员的每条分组首条消息昵称前出现「群主/管理员」小徽标（成员/普通消息不显示，私聊不显示）；两套 UI 风格样式一致；新成员被设为管理员后（LiveEvents MEMBERS）徽标自动刷新。

### 13:52 Material3TIM v0.3.0 → ModernQQ 迁移 P1：会话列表去重 + 群助手置顶本地化（`8b13a8e` 子项，未提交）

- `xposed/QqBridge.kt`：
  - `loadRecentChats` 映射后按 `chat.id` 去重（`LinkedHashMap`，重复时优先保留 `isPinned` 的一条），避免群助手 chatType=7 与 peerUin=9994 等重复导致 LazyColumn key 冲突。
  - 群助手置顶改本地持久化：`assistantPinnedLocalCache` + `assistantPinPrefs`（prefs `"modernqq_host"`，key `"modernqq_troop_assistant_pinned"`，默认 false）+ `assistantPinnedLocal()/setAssistantPinnedLocal()`；`mapRecentContact` 的 `isPinned` 对 `isTroopAssistant` 走本地值，其余保持 `topFlag != 0 || topTime > 0L`。
  - `setChatPinned`：`tim_troop_assistant` 直接写本地并 `refreshChatsSoon()` 返回 true（内核 topFlag 恒 1，无法真实置顶）；其余会话按 chatType 分流：`1/2/8/30/103/118` 走 `RecentContactService.setContactListTop(ContactTopData)`（仅 chatType==2 用 groupCode），其他走 `MsgService.setContactLocalTop(Contact, bool)`；失败且走 topData 时才回退 localTop。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 7s（APK 4,730,801 B，sha256 `8c1c574048fdba957fdff2ac0958f200034c27b2cd3ab326a278b27f5fece086`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~ytB0rg2mX5ep8Ywk0GOgxg==/io.github.haperwu.modernqq-in4P8bDx5S3jo0U-r7xgAQ==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → 冷启 QQ；截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：会话列表无重复会话、LazyColumn 滚动不报 key 冲突；群助手条目默认不置顶，长按置顶/取消置顶后列表刷新仍保持；其他会话置顶/取消置顶正常；群助手仍始终免打扰。

### 13:43 Material3TIM v0.3.0 → ModernQQ 迁移 P1：大图/多图消息修复（`8b13a8e` 子项，未提交）

- 根因（上游 `8b13a8e`）：`downloadedImageThumbs/downloadedImageOrig` 只按 `msgId` 缓存，同一 msgId 下多个 PicElement（多图消息）会互相覆盖；`resolvePicPart` 回退 msgId 维度路径时也会串图。
- `xposed/QqBridge.kt`：
  - 新增 `downloadedImageThumbsByElement`、`downloadedImageOrigByElement`（ConcurrentHashMap<Long,String>），richmedia 完成回调 `downType==2` 同时写 thumbsByElement、`downType==1` 同时写 origByElement、else 分支 `origByElement.putIfAbsent`。
  - 新增 `private fun downloadedOriginFor(msgId, elementId)`：elementId!=0 时优先读 origByElement，再回退 orig[msgId]；`loadChatImageOriginal` 起始缓存查询与轮询循环均改用该方法（`:3425`/`:3476`）。
  - `resolvePicPart(element, msgId, allowMsgIdFallback: Boolean = true)`：`downloadedOrigin` 改为 `origByElement → originImageCacheFile → （allow 时）orig[msgId]`；`path` 链增加 `thumbsByElement`、`origByElement`，且 `thumbs[msgId]/downloadedImagePath(msgId)` 回退仅在 `allowMsgIdFallback` 时生效。
  - 调用处先统计 `picElementCount = elements.count { 类型 == ELEMENT_TYPE_PIC }`，`describeElementsWithParts` 传 `allowMsgIdFallback = picElementCount <= 1`；`describeElements` 的 `ELEMENT_TYPE_PIC` 分支同理按元素内图片数判断。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 5s（APK 4,729,957 B，sha256 `c7fdbc816082d4f14c4754c3a279243410116bf2aa99234619c5bd2d42b83cf7`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~6rP3sJQHDzcwGddKF8oPJA==/io.github.haperwu.modernqq-hMXMCUKNuLeVE4TicsZhPg==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → 冷启 QQ；截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：打开含多张图片的消息（群聊/长图多图）→ 每张应显示各自正确的图，不再串图/一直占位；点开大图时各张应加载自己的原图；单图消息行为不变；两套 UI 会话列表正常。
- `8b13a8e` 剩余未迁子项：图文复合（`sendImagesWithText` + `PendingImage` 待发预览条，与现有 VHAqq 选图确认层流程冲突需合并）、聊天列表按 id 去重、群助手置顶本地持久化、身份徽标（`GroupMemberRole`、`toGroupRoleMap`/`groupRoleOf`）、频道 Cookie（依赖 P2 频道页）。

### 13:30 Material3TIM v0.3.0 → ModernQQ 迁移 P1：AOSP 风格导航转场（`5a25a3d`，未提交）

- 新增 `ui/navigation3/CrossActivityTransition.kt`（从 Material3TIM `5a25a3d` 原样导入，包名改为 `io.github.haperwu.modernqq.ui.navigation3`）：经典 push/pop 滑动 + 83ms alpha 轨道（`ClassicActivityOpen`/`ClassicActivityClose`）、预测性返回跟手缩放卡片 + fling bounce + scrim + 取消回弹（`CrossActivityPredictive`）、`CrossActivityTransition = navDirectionalTransition(...)`。
- 设置链路：`SettingsRepository.navTransitionStyle`（0=Miuix 默认，1=AOSP）、`SettingsRepositoryImpl` 持久化 `nav_transition_style` 并加入 `UI_SETTINGS_KEYS`、`SettingsUiState.navTransitionStyle`、`SettingsViewModel.setNavTransitionStyle`、`MainActivityUiState/ViewModel` 映射、`ColorPaletteUiState` 新增 `onSetNavTransitionStyle`、`ColorPaletteScreen` 传 `viewModel::setNavTransitionStyle`。
- 两套 UI：`ColorPaletteScreenMaterial.kt` 在滑动手势分组新增 `SegmentedDropdownItem`（`Icons.Rounded.Animation`，MiuiX/AOSP）；`ColorPaletteScreenMiuix.kt` 新增 `MiuixLayoutSettingRow.NavTransitionStyle`（在显示底栏之前）及 `ColorPaletteDropdownPreference` 分支；`strings.xml` 新增 4 条文案（`settings_nav_transition_style` / `_summary` / `_miuix` / `_aosp`）。
- `ModernQQRoot.kt`：`NavDisplay` 增加 `transition = if (uiState.navTransitionStyle == 1) CrossActivityTransition else NavTransitions.MiuixDefault`。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 6s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 1s（APK 4,729,477 B，sha256 `96db12ff78f9e1b586a3bc1ee3bade47ac69ca58e6b1803beb0a7937843c6eb1`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：`pm install -r` Success；新路径 `/data/app/~~AionrkHhkrY7-geCB-H4Kg==/io.github.haperwu.modernqq-t3cKHqqmCg1TO_05-q_Rjg==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → 冷启 QQ；`ModernQQ: onPackageReady entry pkg=com.tencent.mobileqq first=true`，截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：设置 → 主题设置 → 布局/手势分组出现「导航转场」下拉（MiuiX/AOSP）；切到 AOSP 后进入/返回会话、打开/关闭图片页走经典滑动；侧滑手势跟手缩放卡片、松手后 bounce 与回弹；切回 MiuiX 恢复默认转场。

### 13:20 修复：点击 QQ 原生通知不跳转到发送人界面（未提交）

- 根因：QQ 原生通知点击 Intent（`com.tencent.qqnt.notification.struct.BaseUinTypeProcessor.j`）带的是 `key_peerId`（= `RecentContactInfo.peerUid`）、`key_chat_type`（= `RecentContactInfo.chatType`）、`key_peerUin`、`key_chat_name`，没有本模块自定义的 `m3tim_chat_id`；`NavigationRequests.requestFromIntent` 只认 `m3tim_chat_id`，所以热启动（`onNewIntent`）和冷启动（`onResume` 读 `activity.intent`）都不会发起跳转。
- `data/source/AppUiState.kt` `NavigationRequests`：新增 `EXTRA_QQ_PEER_ID = "key_peerId"`、`EXTRA_QQ_CHAT_TYPE = "key_chat_type"`；新增 `readChatId(intent)`：优先 `m3tim_chat_id`，否则 `key_peerId` + `key_chat_type>0` 拼 `"tim_${chatType}_$peerId"`（与 `buildChatId` 的 `tim_<chatType>_<peerUid>` 规则一致）；`requestFromIntent` 增加同一 Intent 对象去重 + 1.5s 内同 chatId 去重，成功时打 `nav: request chat=$id`。
- `xposed/QqUiHook.kt` `hookNewIntent`：改为先于 `chain.proceed()` 读取 Intent 并发起跳转（宿主 `doOnNewIntent` 会 `setIntent` / 清理部分 extra），再 `chain.proceed()`。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 2s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 5s（APK 4,724,197 B，sha256 `a742d0bdbcbaa729b1cd90b3ea020fe51dd43677ab2b62f3c3bbcaa4e42cc3ab`）；版本未 bump（0.9.8/24）。
- 装机 `7d047e79`：push → `pm install -r` Success；新路径 `/data/app/~~6enkZqDty7TRs2igrd8m9g==/io.github.haperwu.modernqq-0EjJuQ_P4BqCf2iGB4gk1A==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + 删 wal/shm → reboot → 解锁 → 冷启 QQ；`ModernQQ: onPackageReady entry pkg=com.tencent.mobileqq first=true`，截图会话列表正常，`FATAL EXCEPTION` 0。
- 待用户点按验收：QQ 退到后台 → 收到消息出现 QQ 通知 → 点通知 → 应进入 ModernQQ 的该会话页；冷启动（杀进程后点通知）同样；logcat 关键字 `ModernQQ: nav: request chat=tim_…`。

### 12:53 Material3TIM v0.3.0 → ModernQQ 迁移 P1：多选消息逐条转发 / 合并转发（`01e9bd0` + `multiForwardMessages`，未提交）

- 来源：Material3TIM `origin/main`（v0.3.0 `404215d`）`01e9bd0 feat: 多选消息支持逐条转发与合并转发`，及 `TimBridge.kt` 的 `multiForwardMessages`（`:5569-5663`）。
- `xposed/QqBridge.kt`：`forwardMessages` 后新增 `fun multiForwardMessages(srcChatId, msgIds, dstChatIds): Boolean` —— `ensureServices()`；src/dst Contact 从 `contacts` 取，缺失时 `chatMeta ?: ensureChatContext` + `ensureKernelContact`；反射构造 `com.tencent.qqnt.kernel.nativeinterface.MultiMsgInfo(Long, String(""))` 列表与 `IOperateCallback`；查找 `msgService` 上 `name == "Y" && parameterCount == 5` 或参数匹配 `ArrayList, *Contact, *Contact, ArrayList, *IOperateCallback` 的 wrapper 方法；逐目标 `method.invoke(service, ArrayList(infos), srcContact, dstContact, ArrayList<Any>(), callback)`，`CountDownLatch(1)` 等 10s 读 `onResult(code, message)`；日志 `multiForward: msgs=… dst=… method=…`、`multiForward: dst=… code=… msg=…`、`multiForward: src/dst contact unavailable chat=…`、`multiForward: wrapper method not found`、`multiForward failed: …`；全部 code==0 才 true。`QqMessageSource` 增加 override 转发。
- `data/source/AppDataSources.kt`：`MessageSource` 在 `forwardMessages` 后新增默认方法 `fun multiForwardMessages(srcChatId: String, msgIds: List<Long>, dstChatIds: List<String>): Boolean = false`。
- `ui/navigation3/Routes.kt`：`Route.Forward` 增加 `val merged: Boolean = false`（true=合并转发为聊天记录卡片，false=逐条转发）。
- `ui/ModernQQRoot.kt`：`ForwardScreen(key.srcChatId, key.msgIds, key.preview, key.merged)`。
- `ui/screen/forward/ForwardScreen.kt`：`ForwardScreen(..., merged: Boolean = false)`；发送处 `if (merged) messageSource.multiForwardMessages(...) else messageSource.forwardMessages(...)`。
- `ui/screen/chat/ChatDetailScreen.kt`：`onForwardSelected` 改为 `(merged: Boolean) -> Unit`，`navigator.push(Route.Forward(chat.id, ids, merged = merged))`。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：`onForwardSelected: (merged: Boolean) -> Unit = {}`；多选顶栏「转发」改为弹出两项菜单：
  - Material：`ForwardModeOptions`（`forward_mode_one_by_one`→false、`forward_mode_merged`→true）；`Box(Modifier.trackPressPosition { anchor = it.round() })` + `TextButton("转发")` + `OffsetAnchoredExpressiveMenu` + 两个 `DropdownMenuItem`。
  - Miuix：`ForwardModeOptionsMiuix`；actions 里中心 1dp `Box(Modifier.glassPopupAnchor(rememberGlassPopupAnchor(), cornerRadius=24.dp, floating=true))` + `HyperTopBar` 的 `TextButton("转发")` + `ForwardMenuMiuix`（`LocalGlassMenu.current?.show(owner, anchor, entries=GlassMenuEntry, backdrop=LocalPageBackdrop.current, onDismiss)`，`DisposableEffect` 里 `hideIfOwner`）。
- `res/values/strings_chat.xml`：新增 `forward_mode_one_by_one=逐条转发`、`forward_mode_merged=合并转发`（`chat_send_failed`/`chat_resend_*` 属另一批，暂未加）。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 19s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 19s（APK 4,723,869 B，sha256 `7d5ec9d3d7191c079138060e024027124c82f42686bb6527dc34df2d8840dad5`）；版本仍 0.9.8/24；未 commit/push。
- 装机 `7d047e79`：push + `pm install -r` Success；新路径 `/data/app/~~ccv_1L3ReS_NuNiJBiffZg==/io.github.haperwu.modernqq-5Lh_pkye15zuwyKz-wN8Cg==/base.apk`；`lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 db + reboot → 解锁 → 冷启 QQ；日志 `push: onRecvMsg chat=tim_2_961114239 …`、`ModernQQ` 正常；截图会话列表正常；`FATAL EXCEPTION` 0。
- 待用户点按验收：① 多选若干消息 → 顶栏「转发」弹两层菜单（逐条转发/合并转发）；② 选「合并转发」→ 选目标会话 → 对端收到一张聊天记录卡片、点开可见多条；③ 选「逐条转发」→ 行为与旧版一致；④ Material/Miuix 两套界面菜单样式与点击正常；⑤ 独立 App 预览里转发仍提示不可用不崩。

### 12:4x Material3TIM v0.3.0 → ModernQQ 迁移：ChatAutoFollow 共享状态机 + 回底动画 + Miuix 顶栏头像几何（3a2a678/92a48a1 未迁部分，未提交）

- 来源：`Material3TIM` `origin/main`（v0.3.0 `404215d`）的 `ChatAutoFollow.kt`/`ChatScrollAnimator.kt`/`ChatDetailMiuix.kt` 顶栏几何 diff。
- 新增 `ui/screen/chat/ChatAutoFollow.kt`（按 ModernQQ 包名导入）：`ChatAutoFollowState`、`rememberChatAutoFollow`；新增 `ui/screen/chat/ChatScrollAnimator.kt`：`LazyListState.animateToBottomWithSpring`。
- `ChatScrollStateStore.kt` 移除 `isNearChatBottom`/`estimateBubbleHeightPx`/`rememberNearChatBottom`（迁移到 ChatAutoFollow 私有实现）。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：用 `rememberChatAutoFollow` 替换旧的 `canScrollForward`/`scrollInProgress`/`bottomFabVisible`/`scrollAnchor`/新消息 `animateScrollToItem` 块；`ChatFloatingActions*` 增加 `newMessageCount` 徽标（Material Badge / Miuix 18dp 圆 + 9sp 文本，>99 显示 99+）；`onBackToBottom` 改 `animateToBottomWithSpring`；Miuix `followSpec = folmeSpring<Float>(damping=1f, response=0.35f)`。
- `ChatDetailMiuix.kt`：`HyperTopAppBar` 外层和返回/更多按钮外包 `Box(onGloballyPositioned)` 记录 `topBarTopRoot/topBarLeftRoot/backButton*/actionsLeftRoot`；`ChatTopBarTitleWithAvatarMiuix` 改 `Modifier.fillMaxSize()`，按返回按钮真实垂直中心对齐、头像左边界 ≥ 返回按钮右+6dp、标题右边界 ≤ actions 左−8dp、标题优先居中，超长 ellipsis；新增 `import androidx.compose.ui.layout.positionInRoot`、`import kotlin.math.roundToInt`。
- 验证：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 3s；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 4s（APK 4,716,321 B，sha256 `9365b74474c6f97b40837607301a856f71056cea5bbc6f16f1698628bb97fced`）；未 bump 版本（仍 0.9.8/24）；未 commit/push。
- 装机 `7d047e79`：push `/data/local/tmp/mq.apk` → `pm install -r` Success；`dumpsys package` versionCode=24/versionName=0.9.8；APK 路径 `/data/app/~~XCaMRa3_gypAF4ahvSW3Pg==/io.github.haperwu.modernqq-UEl8GoU8QGK996CvnOUpUQ==/base.apk`；拉 LSPosed db → `lspd_enable.py`（enabled=1、scope=com.tencent.mobileqq、wal checkpoint ok）→ 推回 + reboot → 解锁 → 冷启 QQ；日志 `loadRecentChats: 8 conversations, avatars=7, c2cAvatars=5/6, groupAvatars=2/2`；截图会话列表正常；`FATAL EXCEPTION` 0。
- 待用户桌面点开 QQ 点按验收：① 会话底部收到他人新消息自动跟随；② 上滑离开底部（>2 气泡高度）回底按钮出现、有新消息显示角标、点回底走平滑动画无瞬移；③ 发送消息后短时间上滑不被拉回；④ Miuix 顶栏长标题/Glass/Original 模式下头像不压返回键、标题过长省略。

### 12:25 v0.9.8 发布与装机记录

- 提交：`e74de12 release: v0.9.8 (versionCode 24)`（已 rebase 到远端 main `d9ad243`），tag `24-0.9.8`；`git ls-remote` 校验 main 与 tag 均指向 `e74de12`。
- 两仓库 release 均含 `ModernQQ-v0.9.8.apk`（4,712,373 B，sha256 `43b0eafc4a02edbf6b82b65f3c76dc5582027643a9c4763f62f15f12d5c468ea`）：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。
- 装机（`7d047e79`）：`pm install -r` → Success；`dumpsys package` → `versionCode=24 versionName=0.9.8`；LSPosed 重新注册（APK 路径 `/data/app/~~5q9YjcBey1QEqAvuhjcPNw==/io.github.haperwu.modernqq-kcscxOR1ISV56YtVjd1sxw==/base.apk`，`wal checkpoint: ok`）→ 推回 db 删 wal/shm → reboot → 解锁 → 冷启 QQ；Compose UI 列表正常（截图 480x1072，8 个会话），`ModernQQ: loadRecentChats: 8 conversations …`，`FATAL EXCEPTION` 0。

### 12:21 发版 v0.9.8（versionCode 24）

- 版本号：`app/build.gradle.kts` → `versionCode = 24` / `versionName = "0.9.8"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=0.9.8` / `versionCode=24`。
- 包含内容：Material3TIM v0.3.0 → ModernQQ 迁移 P0 批次全部改动（`1d0830c`/`d6cc757`/`888457c`/`fc64ac3`/`79f6780`/`da774ac`/`3a2a678`/`92a48a1`）：置顶 badge 清理、免打扰未读对比度、左滑引用阈值、媒体乐观回显本地预览、头像有限重试与群头像下载、release 调试日志门控、聊天页滚动状态复用与回底按钮两气泡阈值。
- 构建：`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 14s**；APK 4,712,373 B，sha256 `43b0eafc4a02edbf6b82b65f3c76dc5582027643a9c4763f62f15f12d5c468ea`。

### 12:18 Material3TIM v0.3.0 → ModernQQ 迁移：聊天页滚动状态复用 + 回底按钮两气泡阈值（3a2a678 + 92a48a1，未提交）

- 来源：`Material3TIM` `3a2a678`「fix: 修复聊天页返回后滚动错位与返回最底部失效」、`92a48a1`「fix: 恢复聊天页回到最底部按钮的两气泡阈值逻辑」。
- 新增 `ui/screen/chat/ChatScrollStateStore.kt`：`ChatScrollStateHolder(chatId) { listState, initialScrollDone, leftToChild }` + `ChatScrollStateStore.holder(chatId)`（LRU 上限 24）；共享 `LazyListState.isNearChatBottom(messages)` / `estimateBubbleHeightPx`（可见 TEXT 气泡高度中位数，距底 ≤ 2 个气泡视为在底部）与 `@Composable rememberNearChatBottom(listState, messages)`。
- `ChatDetailScreen.kt`（`ChatDetailContent` 的 `key(chat.id)` 内）：`chatScrollHolder = remember(chat.id) { ChatScrollStateStore.holder(chat.id) }`、`chatListLazyState`；`DisposableEffect(chat.id)` 的 onDispose 判断 `navForScroll.current()` 是否为 `Route.ChatRecord / ChatImage / ChatVideo / Forward / ChatInfo / ChatSearch` → 写 `leftToChild`，非子页面时 `initialScrollDone = false`；两套 UI 传入 `listState = chatListLazyState`。
- `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：函数新增 `listState: LazyListState` 参数并删除局部 `rememberLazyListState()`；新增 `isChatPageTop`（`derivedStateOf { navigator.current() is Route.ChatDetail }`）；删除 `savedAnchor*` 记录/恢复与第二帧校正，改为 holder + `initialScrollRequested = scrollHolder.initialScrollDone`，首次 SideEffect `if (!scrollHolder.leftToChild) listState.requestScrollToItem(groupedMessages.lastIndex, Int.MAX_VALUE)`；新消息 effect `prev.count < 0 -> Unit`，仅 `isChatPageTop` 时 `lastIsMe || atBottomNow` 才 `animateScrollToItem(messages.lastIndex, Int.MAX_VALUE)`；`onBackToBottom` 改 `animateScrollToItem(target, Int.MAX_VALUE)`；`bottomFabVisible` 改为基于 `rememberNearChatBottom`（`!nearChatBottom && !scrollInProgress` → 延迟 1s 显示）。
- 未迁上游同 commit 的 Miuix 顶栏头像几何测量；未引入上游 `ChatAutoFollow.kt`（ModernQQ 无输入区重构/共享状态机），自动跟随仍用 `!canScrollForward` 判定。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 6s（3a2a678）/ 5s（含 92a48a1）；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 4s**；APK 4,712,373 B，sha256 `b5f1566b123522f798a2d92cdcc6a3b19ec53bacb06852c4ad05c850c07e7abe`；版本号 0.9.7 / 23 未改；未 commit/push、未装机。
- 待用户点按验收：会话滚到中段 → 进图片/聊天记录页 → 返回位置保持不抖；从会话列表重新进入仍滚到底部；上滑离开底部超过约两个气泡高度才出现「回到底部」按钮，点击回到真正末尾（聊天记录大卡片不被截断）。

### 11:53 Material3TIM v0.3.0 → ModernQQ 迁移：P0 诊断日志收口 + 头像缓存 mtime/群头像下载（da774ac 部分，未提交）

- 来源：`Material3TIM` `da774ac`「fix: P0 可靠性收口 + 调试日志收口」。
- `xposed/QqBridge.kt`：
  - 新增 `import io.github.haperwu.modernqq.BuildConfig` 与 `private val verboseDebugLogs: Boolean = BuildConfig.DEBUG`。
  - release 收口的诊断日志：`loadMessages(...) msgs`、`reply element ready`、`atMe:`、`reply element:`、`fetchMessagesByIds(): no records / fetched`、`pic missing:`、`logOnceRecordMedia()`（record 媒体 probe 全部直接 return）。错误级 `Log.e/w` 与状态日志保留。
  - 新增 `requestGroupAvatarDownload(groupCode)`（`IKernelAvatarService.forceDownloadGroupAvatar(groupCode, size, callback)`，`avatarDownloadRequested` 去重，`scheduleLiveChatsRefresh` 回调，`isMappingSideEffectsSuppressed` 守卫）；`chatAvatarPath` 群分支路径不可用时调用。
- `ui/component/LocalBitmap.kt`：`LocalImageCache.key` 加文件 `lastModified():length()` 戳，文件被覆盖后自动重新解码。
- 未迁（ModernQQ 当前无对应功能/入口）：频道 Cookie 身份隔离（`openInTimBrowser`）、多账号列表/switchAccount、切号清 `LocalImageCache`（`MainActivity.kt` 无账号切换入口）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 11s（两次）；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 7s**；APK 4,714,361 B，sha256 `1e0591832004fd127e71d1df4dde1f33cbea41804630ea034e34f339bcc0b67b`；版本号 0.9.7 / 23 未改；未 commit/push、未装机。
- 待用户点按验收：release 包下长聊/翻历史不再逐条刷 `ModernQQ: loadMessages/atMe/reply element/pic missing` 日志；头像被更新后重新显示新图；群头像占位后 1~5 秒内自动出现。

### 11:46 Material3TIM v0.3.0 → ModernQQ 迁移：P0 头像缺失短时缓存 + 有限重试（79f6780，未提交）

- 来源：`Material3TIM` `79f6780`「fix: 头像加载缺失结果短时缓存 + 有限重试」。
- `ui/component/LocalBitmap.kt`：`rememberLocalImage(path, maxDimension, retryWhileMissing = false)` 新增有限重试（最多 20 次；文件存在但解码失败重试 3 次、150ms；文件不存在 250ms 间隔，约 5s）；`key` 含 `retryWhileMissing`。
- `ui/component/ChatAvatar.kt`：`rememberLocalImage(..., retryWhileMissing = true)`。
- `xposed/QqBridge.kt`：
  - 新增 `legacyHeadMissAt: ConcurrentHashMap<Long, Long>`；`legacyHashHeadPath` 不再永久缓存 `""`，缺失只做 1.5s 防抖（`SystemClock.uptimeMillis()`），找到文件后移除 miss。
  - `userAvatarPath` / `memberAvatarPath`：路径非空但 `!pathUsable(path)` 时也 `requestAvatarDownload(uid, realUin)`。
  - `chatAvatarPath` 改为块体，`if (!pathUsable(path)) requestAvatarDownload(meta.peerUid, meta.peerUin)`；群分支保持原逻辑（未含群头像下载触发）。
- 未迁：`resetSessionState` 清理 legacy 缓存（ModernQQ 当前没有多账号切换/会话重置函数，留待多账号迁移时补）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 28s；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 22s**；APK 4,711,429 B，sha256 `720133d032168697fb68450ec865b6e21c2db6c55010e44210be0caa8368ece5`；版本号 0.9.7 / 23 未改；未 commit/push、未装机。
- 待用户点按验收：首屏头像占位后 1~5 秒内自动出现（不再永久空白/渐变）；换账号后头像不串（当前版本无多账号切换）。

### 11:45 Material3TIM v0.3.0 → ModernQQ 迁移：P0 媒体乐观回显保留本地预览（fc64ac3，未提交）

- 来源：`Material3TIM` `fc64ac3`「fix: 媒体乐观消息回显时保留本地图片/视频预览」。
- `ChatDetailScreen.kt`：
  - 新增 `existingFileOr`（文件真实存在才采用）、`ChatMessage.withLocalMediaFallback(local)`（真实字段优先，imagePath/mediaPath/videoPath/videoThumbPath 缺失或文件不存在时回退乐观消息本地路径；宽高/时长/fileSize/isEmojiImage/parts 同步兜底）与 `isOptimisticEcho(local, real, windowMs)`（isMe + 时间窗 + type/content 匹配，图片/视频允许 content 被改写按 type 兜底）。
  - `mergeHistoryMessages`：真实消息与本地乐观消息匹配时先 `withLocalMediaFallback` 合并进真实消息（`adoptedReal`），再隐藏本地气泡，避免双气泡/闪没；无 timestampMs 的本地消息取最近真实时间。
  - 新增 `List<ChatMessage>.adoptLocalMedia(locals)`：发送成功 reload 后先用本地预览兜底再 `localMessages = emptyList()`，覆盖图片/视频/自定义表情三处发送 reload（替代原来的直接覆盖）。
  - 图片/视频/表情乐观 `ChatMessage` 补 `timestampMs = System.currentTimeMillis()`，让 15s 时间窗匹配有效（原为 0，仅靠 content 匹配）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 3s；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 3s**；APK 4,712,925 B，sha256 `bda60084a6222e78f15a4f1340785de52fa8a42cc01aa0bd867ba6fa31bc4fc1`；版本号 0.9.7 / 23 未改；未 commit/push、未装机。
- 待用户点按验收：发图片/视频/自定义表情，回显瞬间本地预览不闪没、不变灰底占位、无双气泡；缩略图下载完后正常更新。

### 11:29 Material3TIM v0.3.0 → ModernQQ 迁移：P0 低风险 3 项（未提交）

- 上游：`Material3TIM/` fetch 到 `origin/main=404215d`（v0.3.0），本地工作区仍留 `ab6d869`（v0.2.0，未 checkout）。评估表与执行顺序写入 `docs/Material3TIM-v0.3.0迁移.md`。
- 批次 1：置顶 badge 清理（上游 `1d0830c`）：`ChatMaterial.kt` 删除 `StatusTag(chat_pinned)` 与 `StatusTag` import；`ChatMiuix.kt` 同删；`strings.xml` 删 `chat_pinned`。`compileDebugKotlin` BUILD SUCCESSFUL in 4s。
- 批次 2：免打扰未读徽标对比度（上游 `d6cc757`）：`ChatMaterial.kt`/`ChatMiuix.kt` muted unread 改 `secondaryContainer`/`onSecondaryContainer`。`compileDebugKotlin` BUILD SUCCESSFUL in 2s。
- 批次 3：降低左滑引用触发距离（上游 `888457c`）：`SwipeToReplyRow.kt` `MinSwipeThreshold 112.dp→64.dp`、`SwipeThresholdWidthRatio 0.35f→0.22f`，注释同步。`compileDebugKotlin` BUILD SUCCESSFUL in 1s。
- 批次汇总：`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 4s**；APK 4,711,501 B，sha256 `2b0531555fc0f2339dcc8c09c5bd5a8a8d1a3a89145051a23fa0630275672c13`；版本号/签名/module.prop 未改（0.9.7 / 23）；未 commit/push、未装机。
- 待用户点按验收：会话列表置顶会话无「置顶」标签；免打扰会话未读数更清楚；会话内左滑引用更易触发且不误触。

### 10:59 v0.9.7 发布与装机记录

- 提交：`269717b release: v0.9.7 (versionCode 23)`（已 rebase 到远端 main `e9ee432`），tag `23-0.9.7`；`git ls-remote` 校验 main 与 tag 均指向 `269717b`。
- 两仓库 release 均含 `ModernQQ-v0.9.7.apk`（4,712,013 B，sha256 `942091aaafe94f7afb41d04debfbe6a866fa79d3ff6e840ce5d183ac25caa6c0`）：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。
- 装机（`7d047e79`）：`pm install -r` → Success；`dumpsys package` → `versionCode=23 versionName=0.9.7`；LSPosed 重新注册（APK 路径 `/data/app/~~EjZ_aM6F1vgCiq0d_-GSew==/io.github.haperwu.modernqq-9-r8vnC8v3ME94v5Z9gyPg==/base.apk`，`wal checkpoint: ok`）→ 推回 db 删 wal/shm → reboot → 解锁 → 冷启 QQ；Compose UI 列表正常（截图 480x1072），`ModernQQ: compose lifecycle -> RESUMED`，`FATAL EXCEPTION` 0。

### 10:51 发版 v0.9.7（versionCode 23）

- 版本号：`app/build.gradle.kts` → `versionCode = 23` / `versionName = "0.9.7"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=0.9.7` / `versionCode=23`。
- 产物：`app/build/outputs/apk/release/app-release.apk`，**4,712,013 B**，sha256 `942091aaafe94f7afb41d04debfbe6a866fa79d3ff6e840ce5d183ac25caa6c0`；`aapt2 dump badging` → `versionCode='23' versionName='0.9.7'`。
- 本版内容：VHAqq 迁移 P2 语音（应用内 MediaRecorder 按住说话、QQ 风格录音浮层、震动反馈、取消区域；转文字入口按用户要求已删）；本地补丁：图片查看器双击放大/还原缓动动画、视频查看器双指/双击放大 + 全屏横屏修复（`hookPadOrientationLock` 跳过 QQ `pad.c.c` 方向锁，视频页随手机横屏/退出）、以及此前未提交的 P0/P1/P2 收尾改动。
- 构建：`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 5s**。

### 10:48 VHAqq 迁移项目结束

- 按用户要求结束 VHAqq → ModernQQ 迁移项目，不再继续 P0/P1/P2 的后续验收与迭代。
- 当前工作区保留全部未提交改动：14 个源码文件（P0）+ 查看器/语音迁移文件 + 本地补丁（图片双击放大动画、视频缩放/全屏横屏、`hookPadOrientationLock`）+ 文档；`VoiceRecordOverlay.kt` 为新增未跟踪文件。未 commit、未 push。
- 已发版内容：v0.9.5（versionCode 21）、v0.9.6（versionCode 22）已在之前提交发布；本轮末尾的视频全屏横屏修复与 P2/删转文字等改动仍为工作区未提交状态。
- 后续若恢复：见 `docs/VHAqq迁移.md` 与 `TODO.md`「VHAqq → ModernQQ 迁移」节的验收清单。

### 10:30 视频全屏横屏回弹 / 手机横屏视频页不跟随 修复（未提交）

- 根因：`SplashActivity.doOnConfigurationChanged` 无条件调 `com.tencent.mobileqq.pad.c.c(activity)`；该函数在手机形态下 `activity.setRequestedOrientation(PORTRAIT)`，于是按全屏 `SENSOR_LANDSCAPE` 旋转一次后立刻被打回竖屏，手机横屏时也被强制竖屏。
- 改动：
  - `xposed/QqBridge.kt`：`videoRotationOverride` 开关 + `setVideoRotationOverride(active)` / `isVideoRotationOverrideActive()`（日志 `videoRotationOverride: active=…`）。
  - `xposed/QqUiHook.kt`：`hookPadOrientationLock(module, classLoader)` 反射 `com.tencent.mobileqq.pad.c` 的 `c(Activity)`，`QqBridge.isVideoRotationOverrideActive()` 时跳过原调用，其他时间放行；日志 `hookPadOrientationLock: hooked pad.c.c` / `skipped pad.c.c during video fullscreen`。
  - `ui/screen/chat/ChatVideoScreen.kt`：`deviceLandscape` 来自 `LocalConfiguration`；进入视频页若已横屏直接全屏；全屏按钮 → 锁定 `SENSOR_LANDSCAPE`；设备旋转 → `SENSOR` 跟随（转横自动全屏、转回竖屏自动退出）；横屏下主动退出全屏用 `exitRequested` 先锁 `PORTRAIT` 转回竖屏再恢复跟随；`DisposableEffect` 视频页存活期间开启 override、离页关闭；`BackHandler` 走同一个 `exitFullscreen`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL in 2s；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 8s**，APK 4,712,081 B，sha256 `57263b765d4a35e322570508338c87423eb45923609ddc615346b2de1b730180`（versionCode 22 / versionName 0.9.6 未改）。
- 装机（`7d047e79`）：push + `pm install -r` → Success；拉 db 重新注册 LSPosed（`wal checkpoint: ok`）→ 推回 db 删 wal/shm → reboot → 解锁 → 冷启 QQ：`hookPadOrientationLock: hooked pad.c.c` 出现，`FATAL EXCEPTION` 0、消息列表正常。未 commit/push。
- 待用户点按验收：视频页按全屏进入横屏并保持；手机转横屏视频页跟随横屏、转回竖屏自动退出；全屏态返回/再点退出回竖屏；离页后 QQ 原生竖屏行为不受影响。

### 10:00 VHAqq 迁移 P2 调整：删除语音「转文字」选项（未提交）

- 按用户要求（m25887「删掉转文字选项」）移除按住说话右滑转文字入口，只保留「取消」（左滑）与「松开 发送」：
  - `VoiceRecordOverlay.kt`：`VoiceHoldZone` 从 `{ Send, Cancel, Text }` 改为 `{ Send, Cancel }`；删除右侧「滑到这里 转文字」胶囊、`TextFields`/`AutoAwesome` 图标与 Text 配色/文案分支；`voiceHoldZoneAtRoot` 的取消区域改为整行「取消」胶囊（x 落在 margin 内）。
  - `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt`：删除 `onTranscribeVoiceRecord` 参数、传参与 `VoiceHoldZone.Text` 分支。
  - `ChatDetailScreen.kt`：删除 `voicePressTranscribe`、`showVoiceTranscribeResult`、`onTranscribeVoiceRecord` 及录音启动期间松手的 transcribe 分支；松手只走发送/取消。
  - `strings.xml`：删除 `chat_voice_slide_text` / `chat_voice_release_text` / `chat_voice_converting` / `chat_voice_to_text_sent` / `chat_voice_to_text_fallback`。
  - 桥接层 `QqBridge.stopVoiceRecordAsText` / `AppDataSources.stopVoiceRecordAsText` 暂保留（UI 已不调用，便于以后恢复）。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → **BUILD SUCCESSFUL in 6s**；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 3s**，APK 4,710,233 B（09:58），sha256 `487d305fb1a3fb06ac63eae6fb0a541e31e0b5b05768ad095140a31899f6da27`；versionName 0.9.6 / versionCode 22 未改。
- 装机 `7d047e79`：`pm install -r` Success；LSPosed 注册新路径 `/data/app/~~KcM3KltDXgfC-nH1DShmNA==/io.github.haperwu.modernqq-ZOiZZOVo_L8tGIRJtlp_4g==/base.apk`（`wal checkpoint: ok`）；reboot → 解锁 → 冷启 QQ：`ModernQQ:` 日志在（`onModuleLoaded` / `module resources ready`）、`FATAL EXCEPTION` 0、聊天主界面正常。未 commit/push。

### 09:42 VHAqq 迁移 P2：语音（按住说话 / MediaRecorder / 录音浮层 / 震动 / 转文字）（未提交）

- 来源：VHAqq `943308c`(21-0.9.5，应用内 MediaRecorder)、`a471559`(25-0.9.9，QQ 风格语音输入栏)、`441c790`(26-0.9.10，录音浮层/震动/转文字)、`c48d811`(27-0.9.11，浮层动画+退出取消录音)。
- 改动文件：
  - `xposed/QqBridge.kt`：在 `startSystemVoiceRecord` 前插入 VHAqq HEAD 的「应用内录音」段：`startVoiceRecord(chatId)`/`stopVoiceRecord()`/`stopVoiceRecordInternal`/`stopVoiceRecordAsText()`/`sendRecordedVoiceAsText`/`fetchLatestRawRecords`/`findLatestSentPttElement`/`extractPttText`/`translateSentPttToText`/`cancelVoiceRecord()`；`sendVoiceElement` 改为 `VoiceSendOutcome(ok, code, md5, fileName)` + `sendVoiceElementDetailed`，旧 `sendVoiceElement` 只取 ok/code；`QqMessageSource` 补 4 个 override。
  - `data/source/AppDataSources.kt`：`MessageSource` 新增默认方法 `startVoiceRecord(chatId)`、`stopVoiceRecord()`、`stopVoiceRecordAsText(): Int`（2=已转文字，1=转文字失败按语音发，0=失败）、`cancelVoiceRecord()`（独立 App 返回 false/0）。
  - `ui/screen/chat/ChatComposerState.kt`：新增 `voiceMode` / `setVoiceInputMode(Boolean)`（切语音模式时收起 Emoji/Attach 面板与 @ 面板），Saver 第 4 项持久化。
  - `ui/screen/chat/ChatDetailScreen.kt`：旧「系统录音机」block 整体换成 VHAqq 应用内录音接线：`voiceRecordRequesting/voiceRecording/voicePressHeld/voicePressCancelled/voicePressTranscribe/voiceOverlayVisible/voiceZone`、`showVoiceTranscribeResult`、`onStartVoiceRecord`/`onEndVoiceRecord`/`onCancelVoiceRecord`/`onTranscribeVoiceRecord`/`onVoiceZoneChange`（转文字成功后 delay 300ms reload 消息）；`DisposableEffect(chat.id)` 离页时 `runCatching { AppDataSources.messageSource?.cancelVoiceRecord() }`；两套 UI 调用点补传 `onEndVoiceRecord/onCancelVoiceRecord/onTranscribeVoiceRecord/onVoiceZoneChange/voiceOverlayVisible/voiceZone`。
  - `ui/screen/chat/ChatDetailMaterial.kt`：顶部签名新增 6 个语音参数；`CompositionLocalProvider` 内用 `Box(Modifier.fillMaxSize())` 包住 `ExpressiveScaffold`，末尾渲染 `VoiceRecordOverlay(visible, zone)`；`ChatInputBarMaterial` 左侧麦克风改为「语音模式切换」（普通模式 `Icons.Filled.Mic` / 语音模式 `Icons.Filled.Keyboard`，切模式时清焦点/收 IME，退出时 requestShow），`voiceHoldModifier` + 按住说话条（`chat_voice_hold_to_talk`/`release_to_send`），输入行 `start = if (voiceMode) 0.dp else 14.dp`，右侧加号条件加 `|| composer.voiceMode`。
  - `ui/screen/chat/ChatDetailMiuix.kt`：同上（签名、调用点、`VoiceRecordOverlay` 放在 `GlassMenuHost` 之前、输入栏语音切换/按住条/右侧条件）。
  - `ui/screen/chat/VoiceRecordOverlay.kt`（新增，来自 VHAqq HEAD，包名归一化）：`VoiceHoldZone`、`rememberVoiceHoldModifier`（按下/移动到 取消/转文字 区震动、松手回调）、波形气泡 + 「取消 / 滑到这里 转文字」胶囊 + 「松开 发送」条 + 动画。
  - `res/values/strings.xml`：新增 13 条 `chat_voice_*`（sending/failed/hold_to_talk/release_to_send/switch/switch_keyboard/slide_cancel/slide_text/release_cancel/release_text/converting/to_text_sent/to_text_fallback）；`chat_voice_record_started`/`chat_voice_record_unavailable` 文案对齐 VHAqq。`AndroidManifest.xml` 加 `VIBRATE` 权限。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → **BUILD SUCCESSFUL in 16s**；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m 11s**，APK 4,716,825 B（09:40）；versionName 0.9.6 / versionCode 22 未改。
- 装机（`7d047e79`）：push + `pm install -r` → Success；LSPosed 重新注册新 APK 路径（`wal checkpoint: ok`）→ 推回 db → reboot → 解锁 → 冷启 QQ：`ModernQQ:` 日志在、`FATAL EXCEPTION` 0、聊天页正常渲染。未提交、未发版。
- 待用户点按验收：语音模式切换、按住 1 秒以上松开发送、滑到左侧取消并震动、滑到右侧松手转文字（成功显示「已转为文字发送」并撤回原语音；失败按语音发送）、录制中离开页面取消录音不发送。

### 09:12 发版 v0.9.6（versionCode 22）

- 版本号：`app/build.gradle.kts` → `versionCode = 22` / `versionName = "0.9.6"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=0.9.6` / `versionCode=22`。
- 产物：`app/build/outputs/apk/release/app-release.apk`，**4,691,025 B**，sha256 `4e0c12b64976c7c3ee6e964fd7e119e73f815f85b21518d3fd25aa628f16967c`；`aapt2 dump badging` → `versionCode='22' versionName='0.9.6'`。
- 本版内容：VHAqq 迁移 P1（图片查看器左右滑/九宫格「聊天图片/视频」/历史上拉分页收集/视频播放进全屏/超长图区域解码/相册选图确认 + QQ 编辑器/相机临时文件复制后删除）；本地补丁：图片查看器双击放大/还原 220ms 缓动动画、视频查看器双指/双击放大 + 全屏横屏（SENSOR_LANDSCAPE + 隐藏系统栏）。
- 装机（新机 `7d047e79`）：`pm install -r` → Success；`dumpsys package` → `versionCode=22 versionName=0.9.6`；LSPosed 重新注册（APK 路径 `/data/app/~~M2iRrXmZxsECHJPehHIsXA==/io.github.haperwu.modernqq-r2Su784E5W_D2BE6TYwlzw==/base.apk`）→ 推回 db → reboot → 解锁 → 冷启 QQ；`ModernQQ:` 日志在、8 会话列表正常、`FATAL EXCEPTION` 0。
- 提交：`01a203b release: v0.9.6 (versionCode 22)`，tag `22-0.9.6`；两仓库 release 均上传 `ModernQQ-v0.9.6.apk`（4,691,025 B，sha256 `4e0c12b64976c7c3ee6e964fd7e119e73f815f85b21518d3fd25aa628f16967c`）：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。
- 未做：P2 语音（按住说话、MediaRecorder、录音浮层、震动、转文字）。

### 09:08 视频查看器支持双指/双击放大 + 全屏横屏（本地补丁，未提交）

- 改动三文件：`ui/screen/chat/ChatVideoScreen.kt`、`ui/screen/chat/ChatVideoMaterial.kt`、`ui/screen/chat/ChatVideoMiuix.kt`。
- `ChatVideoScreen.kt`：
  - 新增 `internal class VideoZoomState { var scale; var offset; var animJob; fun reset() }`、`rememberVideoZoomState()`、`findHostActivity(context)`、`videoContentSize(viewW, viewH, ratio)`；
  - 新增 `Modifier.videoZoomGestures(zoom, ratio, scope, onSingleTap)`：双指缩放 `1f..4f` + 平移 clamp 到内容边界；双击以点为中心 2.5x / 还原（与图片查看器同款 220ms `FastOutSlowInEasing` 三路并行 `animate` 过渡，`zoomAnimJob` 可被新手势取消）；单击延时 320ms 调 `onSingleTap` 切换控制条；子控件消费过的触摸（`childTook`）不触发单击/双击；
  - `ChatVideoScreen`：`rememberVideoZoomState()` + `findHostActivity` + `LaunchedEffect(fullscreen, activity)`：全屏时 `requestedOrientation = SCREEN_ORIENTATION_SENSOR_LANDSCAPE` 并 `WindowInsetsControllerCompat.hide(systemBars)`，退出全屏恢复 `originalOrientation` + `show(systemBars)`；`DisposableEffect(activity)` 离页时兜底还原方向与系统栏；失败只打日志 `videoFullscreen: set orientation failed` / `videoFullscreen: system bars failed`；切换全屏时 `zoom.reset()`。通过 `gestureModifier` 把缩放手势交给两套 UI。
- `ChatVideoMaterial.kt` / `ChatVideoMiuix.kt`：函数签名新增 `zoom: VideoZoomState, gestureModifier: Modifier`；播放区 Box 由 `.clickable(...)` 改为 `.fillMaxSize().then(gestureModifier)`；`VideoSurface(... modifier = Modifier.align(Alignment.Center).graphicsLayer { scaleX = zoom.scale; scaleY = zoom.scale; translationX = zoom.offset.x; translationY = zoom.offset.y })`；移除不再使用的 `clickable`/`MutableInteractionSource`/`remember` import。
- 说明：缩放通过 `graphicsLayer` 作用于 `VideoSurface` 外层，默认渲染器 `TEXTURE` 下生效；若用户手动切到 `videoview/surface_on_top` 等 SurfaceView 渲染器，放大画面可能不跟随（SurfaceView 不支持变换），此为已知限制。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → **BUILD SUCCESSFUL in 3s**（仅原有 deprecated 警告）；`./gradlew :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL in 1m**；APK 4,690,969 B，sha256 `8deb464f4d4857f97f3116f5bf46e8c99b66024a4e5892542f199e5090b7550a`；versionCode 21 / versionName 0.9.5 未改。
- 装机 `7d047e79`：`pm install -r` → Success；LSPosed 重新注册（`wal checkpoint: ok`，APK 路径 `/data/app/~~nSug3_0Fzowvhttwk6YszQ==/io.github.haperwu.modernqq-wvwzEdEih3FBuXl7fdF3Jg==/base.apk`）→ 推 db、reboot、解锁、冷启 QQ；`ModernQQ:` 日志出现（loadRecentChats 8 条）、`FATAL EXCEPTION` 0、列表 UI 正常。未提交。

### 09:00 图片查看器双击放大/还原加动画（VHAqq P1 补丁，未提交）

- 问题：双击放大/还原直接 `scale`/`offset` 赋值，无过渡动画。
- 改动（仅 `ChatImageScreen.kt`）：`import androidx.compose.animation.core.{FastOutSlowInEasing, animate, tween}`、`kotlinx.coroutines.coroutineScope`；`ChatImagePage` 增加 `var zoomAnimJob by remember(key) { mutableStateOf<Job?>(null) }`；`awaitEachGesture` 在 `awaitFirstDown` 后 `zoomAnimJob?.cancel()`（手势优先）；双击分支改为先算 `targetScale/targetOffset`，再用 3 个并行 `animate`（220ms、FastOutSlowInEasing）分别过渡 scale、offset.x、offset.y；再次双击/按下取消旧动画并从当前帧继续。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL（3s）；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 59s；APK 4,684,845 B，sha256 `09df3a66b72eb41b063cb2c3634178baad1bd42dace3ef2a8cee5c557ffc05c1`（versionCode 21 / versionName 0.9.5 未改）。
- 装机 `7d047e79`：push + `pm install -r` → Success；重注册 LSPosed 新 APK 路径（`wal checkpoint: ok`）→ 推回 db → reboot → 解锁 → 冷启 QQ 注入成功（`ModernQQ:` 日志在）、列表正常、`FATAL EXCEPTION` 0。未提交。
- 待用户点按：双击图片有 220ms 缩放过渡；放大态双击平滑回到 1x；双击后立刻单指拖动不跳变。

### 08:49 VHAqq 迁移 P1：图片/视频查看器（未提交，versionName 仍 0.9.5）

- 来源：VHAqq `0a864a2`(24-0.9.8) / `a471559`(25-0.9.9) / `441c790`(26-0.9.10) / `c48d811`(27-0.9.11)，包名归一化到 `/tmp/vh-norm` 后按文件合并。
- 查看器（`ChatImageScreen.kt` 1207 行，`ChatImageMaterial.kt`/`ChatImageMiuix.kt`）：左右滑 `HorizontalPager`；`ChatImageGallery`（12 会话 LRU）九宫格 overlay（`ChatImageGalleryOverlay`）；`ChatGalleryVideoPage`（封面+播放按钮 → `Route.ChatVideo` 全屏）；历史扫描用 `loadAllChatImages`（`loadMessages(100, triggerDownloads=false)` + 最多 80 次 `loadOlderMessages(100, …)`、8s deadline、会话取消标记）；超长/超宽图 `BitmapRegionDecoder` 区域解码（`ViewerBaseMaxSide=2560`、`ViewerRegionMaxPixels=24_000_000L`、`chooseRegionSample`/`visibleSourceRect`/`drawViewerBitmap`）。
- 路由：`Route.ChatImage` 加 `isVideo/videoPath/videoWidth/videoHeight`（`Routes.kt`、`ModernQQRoot.kt`）；视频气泡点击 `openVideoMessage` 改为 `Route.ChatImage(isVideo=true)` 进混合查看器（`ChatDetailMaterial.kt`，Miuix 共用）。
- 数据：`MessageSource.loadAllChatImages(chatId)` 默认 null；`QqMessageSource`/`QqBridge.loadAllChatImages` 实现；`ChatDetailScreen` 新增 `LaunchedEffect(chat.id, messages)` 同步可见图片/视频到 `ChatImageGallery.update`。
- 相册确认 + QQ 编辑器：新增 `ChatPickedImagesDialog.kt`（`PickedImageDraft`、`PickedImagesEditDialog` Material/Miuix）；`ChatDetailScreen` 图片先入 `pendingImageDrafts`，可「编辑」→ `QqBridge.startNativeImageEdit`（`IAELaunchEditPic.startEditPic`，requestCode `0x4D34`）→ `QqUiHook`/`UiHost` 回收结果（`handleImageEditActivityResult` / `handleNativeImageEditResultIntent`）→ `LiveEvents.ImageEditResult` 替换草稿或直接发送；`LiveEvents.kt` 加 `ImageEditResult`、`imageEditResults`、`emitImageEditResult`、`takePendingImageEditResult`；`AppDataSources.kt` 无新 API（已新增 `loadAllChatImages`）。
- 相机临时文件：`copyAndSendPickedImage/Video(deleteSource=true)` 复制进缓存后 `deleteTemporaryMediaUri` 删 MediaStore 条目，取消/失败也清理；`cameraLauncher`/`cameraVideoLauncher` 接入。
- 新增字符串：`chat_image_gallery`、`chat_image_gallery_title`、`chat_image_play_video`、`chat_image_edit_dialog_*`、`chat_image_edit_launch_failed`。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL；`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 7s（APK 4,685,525 B，sha256 `0b36ebc8fae0e8af4b849852cadf5d31e536fb57b51e184b51f8d811ec7ff697`，versionCode 21 / versionName 0.9.5 未改）。
- 装机：`7d047e79` 上 push + `pm install -r` → Success；重新注册 LSPosed（新 APK 路径）→ reboot → 解锁 → 冷启 QQ 注入成功（`ModernQQ:` 日志在）、界面正常、`FATAL EXCEPTION` 0。未提交、未发版。
- 待用户点按：图片/视频查看器左右滑、九宫格、上拉加载历史、视频进全屏、超长图放大、相册选图确认/编辑、拍照后相册无残留。

### 08:35 发版 v0.9.5（versionCode 21）

- 版本号：`app/build.gradle.kts` → `versionCode = 21` / `versionName = "0.9.5"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=0.9.5` / `versionCode=21`。
- 产物：`app/build/outputs/apk/release/app-release.apk`，**4,649,865 B**，sha256 `aa19a80e3785d60fc2ad9b1867d460ec805eb9acc5d54cf82da66471d1ebc375`；`aapt2 dump badging` → `versionCode='21' versionName='0.9.5'`。
- 装机（新机 `7d047e79`）：`adb push … /data/local/tmp/mq.apk` + `pm install -r` → `Success`；`dumpsys package` → `versionCode=21 versionName=0.9.5`；拉 LSPosed `modules_config.db`(+wal/shm) → `tools/lspd_enable.py` 重新注册新 APK 路径 → `wal checkpoint: ok` → 推回并删 `-wal/-shm` → reboot。
- 本版内容：VHAqq 迁移 P0 批次（推送去重交 QQ 原生推送；返回键多层兜底 + 去重 + 预测性返回默认开启；入群 JSON 灰条/QQ 邮箱卡片兜底/第三方 ARK 卡片修复；会话列表 `[无消息]` 摘要兜底；图片查看器退出即取消在途下载并抑制映射副作用）。
- 未做：P1 图片/视频查看器（左右滑、九宫格、历史分页、视频全屏、超长图解码、相册确认+QQ 编辑器、相机临时文件）、P2 语音（按住说话、MediaRecorder、录音浮层、震动、转文字）。

### 12-19 02:40 迁移 VHAqq（0.9.5–0.9.11）P0 批次

- 来源 clone：`/tmp/vhaqq-src`（HEAD `c48d811` / tag `27-0.9.11`）；差异报告见 [docs/VHAqq迁移.md](docs/VHAqq迁移.md)。
- P0-1 推送去重：删 `QqBridge.kt` 整块自建通知与 `handleKernelMsgPush` NEW 分支通知调用，统一交 QQ 原生推送。
- P0-2 返回键：`enable_predictive_back` 默认改 `true`（`ModernQQModule.kt` / `SettingsRepositoryImpl.kt` / `SettingsUiState.kt`）；`HostOwners` 150ms 去重 + `legacyDispatchBack` 进度 0f；`ModernQQRoot` 根级 `NavigationBackHandler`；`UiHost.registerPredictiveBack` API34/API33 分叉；`QqUiHook.hookBackPressed` 沿 `MAIN_ACTIVITY`/`mqq.app.AppActivity` 继承链找第一处 `onBackPressed`。
- P0-3 消息卡片：`QqBridge.jsonGrayTipText`（`JsonGrayTipElement.getJsonStr` → 入群灰条「xxx加入了群聊」）、`xmlGrayText` 去标签不留空格；`describeArkElement` 改跨 candidates 取 title/desc/tag/preview/jumpUrl，`template.public` 兜底 `https://mail.qq.com/`；`ExternalLink.open` 改返回 `Boolean`；`ChatDetailScreen.openArkCard`（`MessageSource.openArkUrl` / `openArkJumpUrl` / `ExternalLink`）接入 `ChatDetailMaterial.kt` 与 `ChatDetailMiuix.kt` 各 2 处（`jumpUrl` 与名片兜底）。
- P0-4 [无消息] 兜底：`QqBridge` 新增 `emptyAbstractPreviewCache`、`chatListPreviewOf`、`fetchLatestPreviewMessage`（`getAioFirstViewLatestMsgs(contact,5,cb)`）、`scheduleEmptyAbstractPreviewFetch`（15s 节流），`mapRecentContact` 在 `lastContent` 为空时用 `previewChatId` 触发并回填 `fallbackPreview`，完成后 `scheduleLiveChatsRefresh()`；日志 `previewFetch: chat=... preview=...`。
- P0-5 查看器退出停止流量：`MessageSource`/`QqMessageSource`/`QqBridge` 新增 `beginImageViewerSession`/`endImageViewerSession`/`loadChatImageOriginalCancellable`/`cancelImageViewerRequest`、在途 `activeImageViewerConnections` 断连、`downloadOriginImageByUrl` 分块 16KB 可取消、`loadChatImageOriginalInternal` 多处取消早退、`awaitLatchWithCancel`、`galleryMappingSuppression` + `withoutMappingSideEffects`，`loadMessages/loadOlderMessages` 加 `triggerDownloads`/`shouldCancel` 参数并抑制映射副作用（头像/ARK 预览/语音/视频缩略图/图片 URL/表情包/红包状态）；`ChatImageScreen` `DisposableEffect(chatId)` 会话 + 每图 `originalRequestId` 取消。当前仓库查看器是单图版（无九宫格/历史扫描），批量历史扫描取消留给 P1。
- 构建：`./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL`；`./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 52s`（APK 4,649,865 B）。
- 新机装机：`7d047e79` 上 `pm install -r /data/local/tmp/mq.apk` → Success；LSPosed 用 `su -c cat` 拉 db+wal+shm → `tools/lspd_enable.py` → 推回 → reboot；冷启 QQ 后 `ModernQQ: onModuleLoaded ... onPackageReady`、UI 正常、`FATAL EXCEPTION` 0。
- 未提交（按规则不擅自 commit/push）。

### 12-19 01:59 新测试机（OnePlus 9 Pro / LE2120）

- 设备序列号 `7d047e79`（旧机 `3B157N001GB00000` 已不在线）；Android 16（SDK 36），1440x3216，`wm density` 覆盖值 640；KernelSU + LSPosed（zygisk_lsposed），QQ 9.2.55（12840）。
- 该机上另有 `io.github.jhl337.qqhook`，同样对 QQ 启用；目前 `Tencent` 目录属主仍是 QQ（u0_a370/10370），暂无抢属主问题。
- 装法差异：`adb install -r` 在这台机上直接失败（`Failure [-99]`）；改成 `adb push … /data/local/tmp/mq.apk` + `pm install -r /data/local/tmp/mq.apk` 成功。
- LSPosed 注册照旧：拉 `modules_config.db`（必须连 `-wal/-shm` 一起拉，否则表是空的）→ `tools/lspd_enable.py` → 推回并删 `-wal/-shm` → 重启。重启后需 `KEYCODE_WAKEUP` + 上滑解锁（电源键可唤醒），屏幕超时很短，建议 `settings put system screen_off_timeout 1800000`。
- 验证：冷启 QQ 后 `logcat` 有 `ModernQQ:` 日志（注入成功），界面正常显示消息列表（8 个会话，头像/红点/时间都对），`FATAL EXCEPTION` 0。

### 12:47 v0.9.4 发版（versionCode 20）

- 版本号：`app/build.gradle.kts` → `versionCode 20` / `versionName "0.9.4"`；`module.prop` → `version=0.9.4` / `versionCode=20`。
- 产物：`app/build/outputs/apk/release/app-release.apk`，4,649,745 B，sha256 `196462e7cb2412eeee52327f2fbab5f5bb3bb1dab0dc6cadd9367eddbdbe997c`。
- 本版内容：名片链路（群名片走服务端签发 authSig、个人名片复用真机原始 JSON，对端已验证）、群名片点击改为宿主群资料页、「界面风格」改下拉候选（Miuix 玻璃下拉 / Material 锚定菜单）、示例页面精简与示例频道补齐。

### 12:16 个人名片（推荐联系人）也改成「复用真机原始 JSON」

- 现象：群名片修好后，用户反馈「之前个人名片也收不到」——`sendContactCard` 自造的 `com.tencent.contact.lua/view=contact` JSON 本机正常、对端收不到。
- 做法与群名片同构：`describeArkElement` 解析到**非群名片**且 `rawData` 含 `show_pslcard` 的卡片时，按 `jumpUrl` 的 `uin=` 缓存原始 JSON 到 `nativeContactCardArk`（ConcurrentHashMap<Long,String>），日志 `nativeContactCardArk: cached uin=… len=…`。
- `sendContactCard` 开头改成模板优先：
  ```kotlin
  nativeContactCardArk[uin]?.let { template ->
      Log.i(TAG, "sendContactCard: reuse native template uin=$uin len=${template.length}")
      return sendCardArk(chatId, cl, template)
  }
  ```
  取不到才走原来的自建 JSON。
- 真机：冷启后自动缓存 `uin=2909828061 len=717`（HaHa）、`2445076301 len=684`（自己）、`569146273 len=681`；在「名片 → 选择好友 → HaHa」发送得 `sendContactCard: reuse native template uin=2909828061 len=716`，会话里 12:16 出现该名片。
- **已确认**：用户在另一台设备上收到了 12:16 的个人名片与 11:40 的群名片 —— 名片链路（群 + 个人）到此闭环。自造 JSON 的旧路径仅在没有历史模板时兜底，对端可能收不到，属已知限制。

### 11:44 群名片「对方收不到」：改用服务端签发的整段 ARK JSON

- 根因（dex 实证）：带 `authSig` 的群名片 ARK **不是客户端拼的**，是服务端按模板 `ark_contact` 签发的。全部 35 个 dex 里 `qun.share` 出现 0 次、`wSourceSubID=40001` 0 次；客户端的 `authSig` 只被读取和拼 URL。缺它时接收侧命中 `"missing 'authSig' when join group"` 直接丢弃 —— 这就是「本机渲染、对方收不到」。
- 取签名的两条原生链路：
  - 新（当前实际走）：`TroopManagerBizHandler.f0(int scene=2, String troopUin, boolean, boolean)` → `IKernelGroupService.createGroupProfileShare(CreateGroupProfileShareReq{info{busiId="group_info_share", resourceId=<群号>, plat=1, templateName="ark_contact"}}, ICreateGroupProfileShareCallback)` → 回包 `CreateGroupProfileShareRsp.templateData` 就是签好的整段 JSON。
  - 旧：`TroopManagerBizHandler.B(String,ZZ)` → `OidbSvcTrpcTcp.0x9162_10`，回包 `join_group_link$RspBody.ark` 同样。
- 落地（`QqBridge.kt`）：`nativeGroupCardArk`（ConcurrentHashMap<群号, JSON>）+ `onNativeGroupCardArk()` + `requestNativeGroupCardArk(groupUin, 4000ms)`；`sendGroupCard` 改为**签名优先**，拿不到才退回自造 JSON。
- 落地（`QqUiHook.kt`）：`hookGroupCardShareArk()` —— hook `com.tencent.mobileqq.troop.troopmanager.api.impl.a#onResult`，读到 `templateName == "ark_contact"` 就把 `templateData` 交给缓存。
- 还有个更省事的来源：`describeArkElement` 解析到**任何**含 `qun.share` + `authSig` 的历史群名片时，按 `jumpUrl` 里的 `uin=` 直接缓存 —— 真机冷启后立刻拿到 `nativeGroupCardArk: cached resource=1136847965 len=1356` / `961114239 len=1331` / `1004342178 len=1372`。
- 「选择群聊」的 `onPickGroup` 改回**发送优先**（`sendGroupCard` → 成功 reload；失败才 `openNativeTroopInfo` 兜底并提示「点右上角分享发送」）。
- 真机：点「选择群聊 → PenOSCrack 交流群」后日志 `sendGroupCard: sent native-signed ark uin=961114239 len=1143`，会话里新增一张群名片（11:40）。
- **仍未验证**：另一台设备上是否正常显示 —— 需要用户用另一个账号确认。
- 教训：`adb install -r` 会换 APK 路径导致 LSPosed 静默不注入，装完必须再跑 `tools/install_and_enable.sh`；重启后会停在锁屏，需 `KEYCODE_WAKEUP` + 上滑，并关掉「USB 用于」对话框。

### 11:02 群名片点击 → 宿主「群资料页」（不是进会话）

- 反馈：`User said (m24083): "群名片是跳转到加群页面 而不是跳转到聊天界面"`，随后确认 `User said (m24147): "刚才那样（群资料页）"`。
- 正解：`QqBridge.openArkJumpUrl(url)` —— 用名片自带的 `jumpUrl` 构造 `Intent(ACTION_VIEW, Uri.parse(url))` 并 `setClassName(HostPaths.PACKAGE, "com.tencent.mobileqq.activity.JumpActivity")`（非 Activity context 加 `FLAG_ACTIVITY_NEW_TASK`），让 QQ 自己解析 `mqqapi://card/show_pslcard?…&card_type=group`。日志 `openArkJumpUrl: launched via=SplashActivity url=…`。
- 真机：点群名片打开 **PenOSCrack 交流群资料页**（群头像、1547 人、群号 961114239、群介绍、活跃/性别/地域占比、群精华、底部「分享群聊 / 发消息」），5 秒后仍停留，不会自动退。
- 两套 UI 的 `GroupCardBubbleMaterial` / `GroupCardBubbleMiuix` 点击统一改为「有 jumpUrl 就交宿主打开资料页，否则退回本地会话」，`HostPageSource` 增加 `openArkJumpUrl(url): Boolean`。
- 走过的弯路（已删除）：试过 `QPublicFragmentActivity` + `public_fragment_class=com.tencent.mobileqq.activity.JoinTroopVerifyFragment` 打「加群页」，真机 1 秒内自己退回，等于打不开；`openNativeJoinTroop` 及其数据层转发已经删干净。
- 取证笔记：截图要在点击后 2 秒内抓，晚了抓到的是退回来的聊天页，会误判成「什么都没发生」。

### 10:22 示例页面：删 4 项、我的频道补示例数据

- `ui/screen/samples/SamplesScreen.kt` 的 `sampleEntries` 去掉「钱包 / 公众号 / 编辑资料 / 关于」四项，剩 11 项（聊天详情、聊天信息、联系人资料、我的文件、服务、分组、我的频道、新的朋友、群聊、界面风格、设置）。
- 独立 App 下「我的频道」原来是空白（数据只来自 `AppDataSources.hostPageSource?.loadJoinedGuilds()`，注入 QQ 时才有）：`ui/screen/contacts/MyGuildsScreen.kt` 里改成 `AppDataSources.hostPageSource?.loadJoinedGuilds() ?: sampleGuilds`，并新增 `internal val sampleGuilds`（4 条：ModernQQ 官方频道 12800 / Compose 中文社区 6400 / Material 3 设计交流 3200 / Miuix 用户组 860），只用 `id/name/memberCount`，不填 `avatarUrl`（避免去下载不存在的图片）。
- 真机（独立 App）：示例页面 11 行，无钱包/公众号/编辑资料/关于；「我的频道」显示 4 条示例频道、成员数正常，`FATAL EXCEPTION` = 0。

### 10:04 Material 侧「界面风格」改用 Expressive 锚定菜单

- 反馈：Material 模式下这个下拉用的是系统 `DropdownMenu`，风格与项目其它菜单不一致。
- 改法：`AboutMaterial.kt` 的「界面风格」行改为 `Box(Modifier.trackPressPosition { styleAnchor = it.round() })` + `OffsetAnchoredExpressiveMenu(expanded = styleExpanded, onDismissRequest = onOpenUiStyle, anchorOffset = styleAnchor)`，菜单项 `DropdownMenuItem(text, trailingIcon = Icons.Rounded.Check)`。与「我的文件」⋮ 菜单、聊天气泡长按菜单同一套组件。
- 踩坑：`content = listOf({...},{...})` 里插入带 `remember` 的块时，若把旧的 `DropdownMenu` 块残留几行删不干净，会报 `No parameter with name 'onClick' found` + `Unresolved reference 'index'`；直接整段重写 `item(key = "entries") { SegmentedColumn(...) }` 最稳。另需补 `remember` / `getValue` / `setValue` 三个 import。

### 10:00 「界面风格」改为下拉候选（Miuix 玻璃下拉 / Material 锚定菜单）

- 反馈：Miuix 下点「界面风格」弹出的是 M3 的 AlertDialog，像 MD3；要求做成主题设置页「顶栏风格」那种下拉。
- 改法：
  - `AboutMiuix.kt` 新增私有 `AboutDropdownPreference(title, items, selectedIndex, backdrop, onSelectedIndexChange)`，与 `ColorPaletteScreenMiuix.kt:895` 的 `ColorPaletteDropdownPreference`、`EditProfileMiuix.kt:404` 同一套实现：`backdrop != null && isRuntimeShaderSupported()` → `top.yukonga.miuix.kmp.glass.GlassDropdownPreference`，否则 `top.yukonga.miuix.kmp.preference.OverlayDropdownPreference`。页面 `backdrop` 来自 `rememberPageBackdrop(enableBlur)`，`Scaffold` 默认 `MiuixPopupHost` 正好是玻璃下拉需要的宿主。
  - `AboutMaterial.kt` 用 `Box { SegmentedListItem(...); DropdownMenu(...) }`，两项带 `Icons.Rounded.Check`。
  - `AboutScreen.kt` 删掉 `UiStyleDialog`（AlertDialog + RadioButton）与内联展开版本，只保留 `styleDialogVisible` 作为下拉开关 + `onPickUiStyle` 落库。
- 踩坑记录：`top.yukonga.miuix.kmp.basic.DropdownImpl(text, optionSize, isSelected: Boolean, index: Int, onSelectedIndexChange)` 是**内联展平**组件，放进页面里只会渲染成左上角一个小胶囊，不是主题设置那种下拉；Miuix 图标集里没有 `Check`（只有 `Ok`），所以行内打勾用 `Text("✓")` 或在 dropdown 内部处理。

### 09:45 发版 v0.9.3（versionCode 19）

- `app/build.gradle.kts` → `versionCode = 19` / `versionName = "0.9.3"`；`app/src/main/resources/META-INF/xposed/module.prop` 同步。
- `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 4s`；APK **4,646,329 B**，sha256 `c14696a8fafd8059a72966cc205c485d23a364d6f0df4bb8f081805406bec42b`；`aapt2 dump badging` → `versionCode='19' versionName='0.9.3'`。
- 装机 `Success`，`dumpsys package` → `versionCode=19 versionName=0.9.3`；冷启 `host com.tencent.mobileqq 9.2.55 (12840)`、`loadRecentChats: 12 conversations, avatars=10, c2cAvatars=8/9, groupAvatars=2/3`，`FATAL EXCEPTION` = 0。
- 提交 `6b89d45 release: v0.9.3 (versionCode 19)`，tag `19-0.9.3`；两仓库 release 均上传 `ModernQQ-v0.9.3.apk`（4,646,329 B）：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。
- 本版内容：群名片（发送 + 选择器重做 + 显示分流修复）、语音无声修复与全项验收、+1 语音重发、+1 同步骨架、独立 App 启动即关于页并在其中提供示例页面/界面风格。

### 09:39 群名片在本项目 UI 里被画成「推荐联系人」（已修）

- 反馈：Miuix 下群名片显示成联系人卡片。
- 根因：`ChatMessage.isContactCard` 只判断 `arkJumpUrl.contains("show_pslcard")`，而**个人名片和群名片共用这个 schema**，群名片只是多了 `card_type=group`；所以群名片走进了联系人卡片分支（去查用户头像、副标题写「推荐好友」）。
- 修复：
  - `data/model/Message.kt` 新增 `isGroupCard`（`isContactCard && jumpUrl.contains("card_type=group")`）与 `groupCardUin`。
  - `ChatDetailMaterial.kt` / `ChatDetailMiuix.kt` 在名片分支最前面拦群名片，新增 `GroupCardBubbleMaterial` / `GroupCardBubbleMiuix`：群图标徽标（圆形底 + 「群」字）+ 群名 + 固定副标题「群名片」+ 右侧箭头，点击 push `Route.ChatDetail(chatId = "tim_2_<群号>")`。
- 真机（Miuix）：历史群名片全部变成「群」徽标 + 「群名片：PenOSCrack…」，个人名片仍是头像 + 「推荐好友」；`FATAL EXCEPTION` = 0。
- 顺带清理：临时诊断 hook `hookCardPickerDiag` 已删除。

### 09:16 群名片「对方收不到」的定位结论：缺服务端签发的 authSig

- 用临时探针 `cardProbe2`（`rawData.contains("com.tencent.contact.lua")`）抓了 4 条名片的原始 JSON，其中两条对照最有价值：
  - **我方发的群名片**（msg `7718585209180700087`）：`jumpUrl = mqqapi://card/show_pslcard?src_type=internal&source=sharecard&version=1&uin=961114239&card_type=group`，`legacyUrl` 只有 `group_code`，**没有 authSig，也没有 k/authKey**。
  - **569146273 发的正确群名片**（msg `7718589010832157352`）：`jumpUrl` 带 `authSig=EQ4wSwyVlwRUGdyhklnEjuPnI2HqxgTs84ImGw01SRJ8DN/oLjK19nNa8dosZm33` + `wSourceSubID=40001`，`legacyUrl` 带 `k=RxuQ3mrs0_Z1TFkteqrMEpwT5l1w6dmQ` 和 `authKey=…`，`pcJumpUrl` 与两者一致。
- 这两串东西是**服务端签发的**。`https://qm.qq.com/cgi-bin/qm/qr?...&group_code=961114239` 直接用 curl 访问返回 `var ret = 100001`（未登录/无 authKey 就被拒），所以拿不到 `k/authKey`，`authSig` 更不可能本地算出来。
- 结论：自造 JSON 的群名片**只能本地渲染**（QQ 读本地库里的 Ark 就能画卡），但消息到服务端/对端时缺签名，对方拿不到可解析的卡 → 表现为「自己能看到、别人收不到」。
- 已尝试但没定位到：QQ 原生「选择联系人」名片页的 Activity 类名（`strings -a dex/*.dex | grep 选择群聊` 无命中；`ITroopShareApi` 只暴露 `isNewShareLinkSwitchOn` / `parseArkJson` / `useNewSharePanel` / `a(ArrayList)`；`TroopShareUtilityImpl`、`QRDisplayTroopShareCard` 方法名全被混淆成单字母，`getAuthSig` 只以字段名出现在 dex 里）。
- 现状：探针已删；群名片仍按原生字段发（头像 `_1` + `tagIcon` + `config` 对齐），**但缺少 authSig，对方大概率仍收不到**。

### 09:07 「我的」页不再显示「示例页面」（注入 QQ 时）

- 用户反馈：QQ 里的「我的」仍能看到示例页面入口，但该入口已移到关于页，且只在独立 App 需要。
- `ProfileMaterial.kt` / `ProfileMiuix.kt`：该行改为受 `AppDataSources.chatSource == null` 控制 —— 注入形态不渲染，独立 App 仍保留（虽然独立 App 启动直接落在关于页，一般走不到这里）。
- 编译坑：Material 那份是 `listOf({...},{...})` 的 lambda 列表，直接塞一个裸 `if` 会报「'if' must have both main and 'else' branches」+ 一串 `@Composable invocations can only happen…`；正确写法是把 `if` 包在 `{ … }` 里，并保留列表里的逗号（我第一版删逗号又报了构造器不匹配）。
- 真机（注入 QQ）：我的页只剩 我的文件 / 钱包 / 服务 / 设置 / 关于 / 进入原生 QQ 页面；`FATAL EXCEPTION` = 0。

### 09:03 独立 App 启动即「关于」，关于页内置示例页面与界面风格

- 需求：打开 ModernQQ（独立 App）主界面**只有关于页**；关于页里增加「示例页面」「界面风格」两项。注入 QQ 的形态不动。
- `app/src/main/java/io/github/haperwu/modernqq/ui/ModernQQRoot.kt`：起始路由改为 `if (AppDataSources.chatSource == null) Route.About else Route.Main` —— 独立 App 没有宿主数据源，直接落在关于页；注入形态仍从会话列表开始。
- `ui/screen/about/AboutScreen.kt`：重写为「壳」——`standalone = AppDataSources.chatSource == null`，独立 App 时 `onBack = null`（没有上一级，顶栏不画返回键）；用 `SettingsViewModel` 读 `uiState.uiMode`（**String**，不是 UiMode 枚举，`uiModeFromIndex(index)` 用于写回），内置 `UiStyleDialog`（Material AlertDialog + 两个 RadioButton）。
- `AboutMaterial.kt` / `AboutMiuix.kt`：签名改成 `onBack: (() -> Unit)?` + `onOpenSamples` / `onOpenUiStyle` / `uiStyleLabel`；在 GitHub 条目之上插入一组卡片：「示例页面」「界面风格（右侧显示当前风格）」。
- 真机（独立 App）：冷启动直接是「关于」，无返回箭头；点「界面风格」弹层选 Material → 标签立即变 Material 且页面换成 Material 版；点「示例页面」进入 15 行示例列表；`FATAL EXCEPTION` = 0。
- 注入形态回归：启动 QQ 仍是会话列表（`loadRecentChats` 正常），群名片预览「群名片：PenOSCrack 交流群」不受影响。

### 08:56 名片：新增群名片 + 选择器重做（对齐原生「选择联系人」页）

- 需求：支持发**群名片**，选择器做成 `/sdcard/a4.jpg` 那个样子（QQ 原生「选择联系人」：取消 + 搜索 + 选择好友/选择群聊 + 最近聊天）。
- 新文件 `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/CardSharePicker.kt`：一个内容体 `CardShareSheetBody`，Material 走全屏 `Dialog(usePlatformDefaultWidth=false)`，Miuix 走 `GlassDialog`（`showHeader=false`，避免标题重复两次）；三个视图 Recent/Friends/Groups，搜索框过滤。
- 桥接：新增 `QqBridge.sendGroupCard(chatId, groupUin, groupName)` 与 `sendFriendCardByUin(...)`，并把名片 JSON 抽成 `buildCardJson(...)` + 发送抽成 `sendCardArk(...)`。数据层 `MessageSource.sendGroupCard/sendFriendCardByUin`（默认 false）+ `QqHostMessageSource` 转发。
- **群名片被当成个人名片的原因（已修）**：真机抓原生的群名片 JSON 对比后，关键是 `meta.contact.avatar` 必须是 `https://p.qlogo.cn/gh/<gid>/<gid>_1/100`（少 `_1` 就不认），且 `tagIcon` 必须是同一个群头像 URL（原来的实现给的是 null）；另外 `contact` 用「在这里，发现更多~」、`config` 按原样 collect=0/forward=1/reply=0、`meta.contact` 里**不放** `card_type`。改完原生 QQ 能正常渲染成「群名片」卡片（带群头像）。
- 真机：选择器布局与 a4 一致（取消/搜索/选择好友/选择群聊/最近聊天）；选「选择群聊 → PenOSCrack 交流群」发出，日志 `sendGroupCard: chat=… gid=961114239 name=PenOSCrack 交流群`；原生 QQ 会话列表预览「群名片：PenOSCrack 交流群」、气泡是群头像 + 群名 + 「群名片」。

### 08:38 更正：那条「[语音] 1"」文本气泡是 +1 产生的，不是跨端语音

- 用户指出：08:05 那条蓝色 `[语音] 1"` 是**按「+1」**出来的，不是我此前推测的「跨端自发 PTT 结构不同」。原推测作废。
- 真实原因：`QqBridge.sendPlusOne` 对非文本消息一律走 `forwardMessages(chatId, [msgId], [chatId])`，而转发链路对 PTT 只会产出**文本占位**（`[语音] 12"`），于是在本会话里又多了一条文本气泡。
- 修复（`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 的 `sendPlusOne`）：新增 VOICE 分支——有本地文件就用 `sendVoiceElement(chatId, path, durationMs)` 原样重发一条真语音；拿不到文件（对方语音没下载）才退回 `forwardMessages`，并分别打 `plusOne: repeat voice …` / `plusOne: voice fallback via forward …`。
- 仍未端到端验证：adb 下没法稳定触发语音气泡的 +1（见下），代码路径与 `sendVoiceElement` 本身在「录制发送」流程里已验证可用。
- 顺带发现：冷启动后第一次播放语音时，`z(String,int)` 会抛 `NullPointerException … audioplayer.k.d()`（helper 内层 `k` 为空），靠 `invokePlay` 的 `u(String)` 兜底才成功（`ok=true via=u`）。后续可把 `k` 一并初始化，减少一次无效尝试。

### 08:16 语音：silk 与接收分支补齐验证

用户提供了真 silk 样本 `/sdcard/a.silk`（358,085 B，文件头 `02 23 21 53 49 4c 4b 5f 56 33` = `\x02#!SILK_V3`）。

| 用例 | 做法 | 结果 |
|---|---|---|
| `.silk` 播放 | 把 `/sdcard/a.silk` 覆盖到 `…/ptt/7e850aea….mp3`（同名、内容是 silk），点那条 12" 气泡 | `SoLoadCore: System.loadLibrary, lib = codecsilk suc` + `voicePlay ... ok=true via=z`；2s 后 `voicePause: positionMs=11800 ok=true`（时间轴在走）→ **按文件头识别格式，扩展名不影响**。验证后已用备份恢复原 mp3 |
| 接收分支（对方语音） | 对方 08:04 发来 1" 语音（elem `7718572817679346471`、md5 `6e3fc3347bdfdb207c1fce63e82113fd`、`name=6e3fc3347bdfdb207c1fce63e82113fd.amr`） | 加载时 `voice map: … pttPath=null … mapped=…/244507630` → 自动落盘；点它 → `codecsilk` 加载 + `voicePlay: path=…/6e3fc3347bdfdb207c1fce63e82113fd.amr ok=true via=z` ✔ |

- 顺带发现的解析缺口：**本账号在另一台设备发出的语音**，在我们界面里渲染成蓝色文本气泡「[语音] 1"」（不是语音条）。原因待查（大概率是跨端自发 PTT 落到文本占位，`elementType` 与 `pttElement` 不同），已记入 TODO。
- 又一条取证经验：语音气泡没有任何语义节点，`uiautomator` 里只能看到旁边的「08:04」时间戳；用它反推气泡 y（时间戳 y-100 左右）比按像素找蓝底更稳。

### 04:23 「示例页面」收成子菜单（我的 → 示例页面）

- 背景：示例/演示页面原先只能通过 debug 包的 `qa_route` 深链（`MainActivity` 里 `--es qa_route wallet` 那套）进入，散落且不可发现。
- 新增：
  - `ui/navigation3/Routes.kt`：`data object Samples : Route`。
  - `ui/screen/samples/SamplesScreen.kt`：`SampleEntry(labelRes, route)` + `sampleEntries`（聊天详情 / 聊天信息 / 联系人资料 / 我的文件 / 钱包 / 服务 / 分组 / 公众号 / 我的频道 / 编辑资料 / 新的朋友 / 群聊 / 界面风格 / 设置 / 关于）+ 按 `LocalUiMode` 分发。
  - `SamplesMaterial.kt`：`ExpressiveScaffold` + `SegmentedColumn` 行。
  - `SamplesMiuix.kt`：`HyperTopAppBar` + `groupedCardItems` + `ArrowPreference`（`rememberPageBackdrop(LocalEnableBlur.current)`）。
- 入口：`ProfileMaterial.kt` / `ProfileMiuix.kt` 在「关于」上方新增「示例页面」行（`profile_samples` / `profile_samples_summary`）。
- 字符串：`profile_samples`、`profile_samples_summary`、`samples_title`、`samples_summary`、`samples_chat`、`samples_chat_info`、`samples_contact`、`samples_my_guilds`、`samples_edit_profile`、`samples_color_palette`。
- 真机（独立 App，`io.github.haperwu.modernqq`）：我的 → 示例页面 → 列表 15 项；点「聊天详情」进入示例会话（ModernQQ 项目组），`FATAL EXCEPTION` = 0；Material / Miuix 两种风格均正常渲染。
- 未复现「打开 ModernQQ 主界面直接落在关于页」：`MainActivity` 的 launcher 入口固定 `Route.Main`（`ModernQQRoot.kt:159 rememberNavigator(Route.Main)`），pager `initialPage = 0`，实测冷启落在「消息」。若在别的入口（LSPosed 模块页 / 通知 / 快捷方式）看到关于页，需要具体入口再查。

### 04:12 发版 v0.9.2（versionCode 18）

- 相对 v0.9.1 的实质变更只有一条：`8380beb fix(voice): 适配 QQ 9.2.55 播放入口改名(z/v/u)与设备 helper 初始化(H)，修复语音无声`（另有两条验收/验证文档提交）。
- 版本号：`app/build.gradle.kts:84-85` → `versionCode = 18` / `versionName = "0.9.2"`；`app/src/main/resources/META-INF/xposed/module.prop` → `version=0.9.2` / `versionCode=18`。
- 产物：`app/build/outputs/apk/release/app-release.apk`，4,626,065 B，sha256 `b391b827205b90a49be59e296c2de98c8565e696a032f71c50bbbc720fedaaf9`。
- 装机：`adb -s 3B157N001GB00000 install -r` → `Success`；`dumpsys package io.github.haperwu.modernqq` → `versionCode=18 versionName=0.9.2`；冷启后 `loadRecentChats: 12 conversations, avatars=10`，`FATAL EXCEPTION` = 0。
- 提交 `c31772e release: v0.9.2 (versionCode 18)`，tag `18-0.9.2`；两仓库 release 均有 `ModernQQ-v0.9.2.apk`（4,626,065 B）。
- **仓库名坑（重复踩过）**：模块仓库是 `Xposed-Modules-Repo/io.github.haperwu.modernqq`（haperwu，不是 hapwerwu / hapweru）；`git remote` 里只有 `HaperWu/ModernQQ`，模块仓库只能用 `gh release ... --repo` 显式指定，拼错直接 `HTTP 404`。

### 04:10 语音功能验收（结论：核心链路通过，两项缺样本未覆盖）

验收方式：`screencap` 取图 → 按行统计蓝底像素（`b>190 && r<120 && g<160`）定位气泡带 → 换算设备坐标点击 → `logcat -d --pid=$(pidof com.tencent.mobileqq)` 取证。

| # | 用例 | 结果 | 证据 |
|---|---|---|---|
| 1 | 短语音 2" `.amr` 播放 | 通过 | `voicePlay … ok=true via=z` + `requestAudioFocus` |
| 2 | 长语音 12" `.mp3` 播放 | 通过 | `voicePlay: path=…7e850aea….mp3 ok=true via=z` |
| 3 | 暂停 | 通过 | `voicePause: positionMs=11219 decoder=false ok=true` |
| 4 | 续播 | 通过 | `voiceResume: positionMs=11219 ok=true` |
| 5 | seek | 通过 | `voiceSeek: positionMs=11460 ok=true` |
| 6 | 播放中切另一条 | 通过 | 先点 2"、1s 后点 12"，日志只有新的一条 `voicePlay`（旧的已停） |
| 7 | 播完自动复位 | 通过 | 12s 后截图：图标回到 ▶、进度条回到最左 |
| 8 | 听筒/扬声器切换 | 通过 | 点气泡左侧话筒图标 → `voiceRoute: toggle enabled=true changed=true`，图标由话筒变喇叭 |
| 9 | 快速连点不重复起播 | 通过 | 同帧三次点击只产生 1 条 `voicePlay` + 1 条 `voicePause`（0ms） |
| 10 | 播放中离开页面 | 通过 | `MediaPlayer: _release native called`（资源释放，声音停止） |
| 11 | 录制→发送 | 通过 | 麦克风 → 录音笔 12s → 保存 → 会话出现 12" 蓝色语音条，`ptt/` 落 `.mp3`（461290 B） |
| 12 | `.silk` 播放 | **未覆盖** | 本机 `ptt/` 无 silk 样本（QQ 9.2.55 录音笔产物是 mp3） |
| 13 | 接收分支（对方语音） | **未覆盖** | 群里 13:36/13:37 两条语音不在 34 条解析范围、无 `voice map`/`pttDownload` 日志，`ptt/` 无对方文件，无样本可点 |
| 14 | 独立 App（无宿主）语音 | **未覆盖** | 独立形态的示例数据没有真实语音文件，`File.isFile` 直接拦下 |

- 判据说明：`via=z` 表示走的是 QQ 9.2.55 的新入口 `z(String,int)`（旧名 `A(String,int)` 已不存在）；`voiceDevice: helper ready via H()` 表示设备层 helper `qqaudio.audioplayer.e` 已补建。
- 待补样本的办法：让对端发一条语音，或先在**原生 QQ**里点开群里的那条语音让它落盘，再切回我们界面点同一条。

### 04:08 语音细节验证（短/长、暂停续播、seek、格式、接收分支）

验证环境：设备 `3B157N001GB00000`，宿主 QQ 9.2.55，`ModernQQ` 日志按 pid 过滤（`logcat -d --pid=$(pidof com.tencent.mobileqq)`）。

| 用例 | 样本 | 结果 |
|---|---|---|
| 短语音播放 | 对方/自己 2" `.amr`（`.../2445076301/ptt/b5c3…amr`，4259 B） | `voicePlay try z(2) -> true` / `ok=true via=z`，随后 `MediaFocusControl requestAudioFocus … qqaudio.audioplayer.g`，2s 后 `abandonAudioFocus` ✔ |
| 长语音播放 | 自己录的 12" `.mp3`（`.../ptt/7e850aea26f84019578d75958e260baa.mp3`，461290 B） | `voicePlay … ok=true via=z` ✔ |
| 暂停 | 上条长语音 | `voicePause: positionMs=11219 decoder=false ok=true`（播到 11.2s 时暂停，说明确实在走时间轴）✔ |
| 续播 | 上条 | `voiceResume: positionMs=11219 ok=true`（从 11.219s 重播）✔ |
| seek | 上条 | `voiceSeek: positionMs=11460 ok=true`（拖动进度条到约 80%）✔ |
| 录制→发送 | 输入栏麦克风 → QQ「录音笔」录 12s → 保存 | 会话出现 12" 蓝色语音条；`ptt/` 落 `.mp3`（461290 B）✔ |
| 格式覆盖 | `.amr`（2"）与 `.mp3`（12"） | 均能播 ✔；**`.silk` 本机没有样本**，未覆盖 |
| 接收分支 | 对方发来的语音 | **未跑通**：群里那两条语音在 34 条消息的解析范围外/未触发 `voice map` 日志；`ptt/` 里也没有对方语音文件，无样本可点。代码路径存在（`requestPttDownload` ← 解析到 `ChatMessageType.VOICE && mediaPath == null` 时自动触发），但本轮没有实证 |

- 录制入口说明：点输入栏麦克风走的是 `startSystemVoiceRecord(chat.id)` → 拉起 QQ「录音笔」（设计如此，不是 bug），录完保存后由桥接转码发送；首次会弹「录音个人信息保护政策」，要点「同意并使用」。
- 取证坑：气泡是无语义的自绘 `Surface`，`uiautomator` 拿不到 bounds，只能按截图裁片反算设备坐标（432 宽预览 ≈ ×2.5）；点击前必须等滚动停 2–3 秒，否则点到隔壁的气泡（本轮多次误点成视频页）。
- 遗留：silk 样本、对方语音（接收分支）实测、长语音在「暂停后拖动 seek」组合下的表现。

### 03:57 修复语音播放（QQ 9.2.55 改了两个入口）

- 现象：点语音条无声，`logcat` 只有 `voiceRoute: toggle ...`，紧接着
  `voicePlay: play method A(String,int) not found`。
- 两个真因（都在 `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`）：
  1. **播放入口改名**：QQ 9.2.55 的 `AudioPlayerBase` 里已经没有 `A(String,int)`，实测替代是
     `z(String,int)`（带起点偏移），另有 `v(String,int)`、`u(String)` 两个候选。现在抽成
     `invokePlay(player, path, offsetMs): Pair<Boolean, String>`，按 `z → v → u` 顺序尝试，
     返回命中的方法名并打进日志。
  2. **设备 helper 没被创建**：`CommonAudioPlayer.L()`（老的音频设备初始化入口）在这个版本不存在
     （`NoSuchMethodException`），导致播放器内部字段 `qqaudio.audioplayer.e` 为 null，
     之后任何播放方法都抛 `NullPointerException: ... e.g() on a null object reference`。
     新增 `ensureVoiceDevice(player)`：依次试 `I()/H()/f()/i()/s()/E()` 这些无参方法，
     每次试完检查 helper 字段 —— 实测 **`H()` 能把它建起来**（日志 `voiceDevice: helper ready via H()`）。
- `resumeVoice()` 与 `seekVoice()` 原来也各自找 `A(String,int)`（同样失效），一并改成走 `invokePlay`。
- 真机（单聊 `tim_1_u_ZMgijubPO7KsigerDPkUUg` 里 01:49 那条 2" 语音）：
  - 播放：`voicePlay try z(2) -> true` / `ok=true via=z`，随后 `MediaFocusControl requestAudioFocus ... qqaudio.audioplayer.g`，
    2s 后 `abandonAudioFocus` —— **真的出声了**（`SoLoadCore: System.loadLibrary lib = codecsilk suc`）；
  - 暂停：`voicePause: positionMs=520 decoder=false ok=true`（解码器拿不到，走 stop 兜底并记住位置）；
  - 继续：`voiceResume: positionMs=520 ok=true`（从 520ms 重播）；
  - 拖动进度条 seek：`voiceSeek: positionMs=1361 ok=true`；
  - `FATAL EXCEPTION` = 0。
- 遗留：`VOICE_PROBE = false` 的 `dumpVoicePlayerMethods()` 保留（下次 QQ 改签名时打开即可打印方法表）；
  **语音录制/发送**这条路本轮没动也没验。

### 03:40 发版 v0.9.1（versionCode 17）

- `app/build.gradle.kts` → `versionCode = 17` / `versionName = "0.9.1"`；`app/src/main/resources/META-INF/xposed/module.prop` 同步。
- 产物 `app/build/outputs/apk/release/app-release.apk` 4,624,229 B，sha256 `abb36e02bf29bc524512717ad829ae8b1a53174d0d20c1ee29a4844afd1e2a49`；`aapt2 dump badging` → `versionCode='17' versionName='0.9.1'`。
- 装机 `Success`，`dumpsys package` 显示 `versionCode=17 versionName=0.9.1`，冷启 `FATAL EXCEPTION` = 0。
- 提交 `8643980 release: v0.9.1 (versionCode 17)`，tag `17-0.9.1`；两仓库 release 均上传 `ModernQQ-v0.9.1.apk`（4624229 B）：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。
- 本版内容：「+1」同步骨架（幂等键/冲突策略/失败回退/可替换 transport）+ `PlusOneMarks.unmark`。

### 03:35 「+1」加上服务器同步骨架（幂等键 / 冲突策略 / 失败回退）

- 新增 `app/src/main/java/io/github/haperwu/modernqq/data/repository/PlusOneSync.kt`：
  - `PlusOneAction { Mark, Unmark }`、`PlusOneOp(chatId, msgId, action, updatedAtMs, key)`；
  - **幂等键** `PlusOneOp.keyOf(chatId, msgId, action)` = `"$chatId|$msgId|$action"` 的 MD5（16 进制），重试/重放/重复点击都收敛到同一条；
  - `PlusOneOutbox`（prefs `modernqq_plus_one_outbox`，JSON 数组，上限 500，同 key 只留最新）；
  - `interface PlusOneTransport { kind; push(ops); pull(sinceMs) }` + `NoopPlusOneTransport`（一律 `Unavailable("no-server-transport")`）；
  - `PushOutcome { Ok | Partial(rejected) | Unavailable | Failed }`：Ok/Partial 才 ack（Partial 里被明确拒绝的直接丢弃并记日志），Unavailable/Failed 保留队列等下次；
  - `resolveConflict(current, incoming)`：`updatedAtMs` 大者胜，相同则 **Unmark 胜**；
  - `PlusOneSync.record(...)` 本地立即生效 + 入队；`flush()` 推送；`pullAndMerge(sinceMs)` 拉取并合并。
- `PlusOneMarks` 补 `unmark(chatId, msgId): Boolean`（撤销标记，空会话自动清 key）。
- `ChatDetailScreen.kt`：+1 成功分支由 `PlusOneMarks.mark` 改为 `PlusOneSync.record(chat.id, msgId)`；ON_RESUME 里补 `PlusOneSync.flush()`。
- **现实约束（写进代码注释）**：QQ 没有开放「往服务器写 +1/表情回应」的接口，`sendPlusOne` 只是本地重发/转发，服务器上并没有标记。所以这轮是**可替换的同步骨架**，接服务端时只需实现 `PlusOneTransport` 并赋给 `PlusOneSync.transport`。
- 真机（群 `tim_2_1136847965`，Material）：长按 `666` → `+1` → `plusOne: repeat text ok … msg=7792668632421384921`；`shared_prefs/modernqq_plus_one_outbox.xml` 出现
  `{"chatId":"tim_2_1136847965","msgId":7792668632421384921,"action":"Mark","updatedAtMs":1797103743272,"key":"04bcefa447bcbd418d09df41abf66cbb"}`；
  退出再深链进入会话 → `plusOneSync: unavailable(no-server-transport) pending=1`（**失败回退：本地照常、队列保留**）；
  再次长按同一条点 `+1` → 只走「已 +1」分支，**没有**第二次 `sendPlusOne`，outbox 仍是 1 条（幂等生效）。
- 未验证：`Unmark` 路径（UI 没暴露撤销入口）、`pullAndMerge` 与冲突消解（没有真实 transport）。

### 03:12 单聊举报闭环：不提交，改开对方资料页

**背景**：群聊举报走 `TroopJuBaoUtils.a(activity, 1, uin, true)` → scene 22000，只弹「违规场景」选择页；
单聊曾试 scene 22001，**实测会直接提交举报**（HANDOFF `### 17:57` 的事故记录），所以单聊必须换路子。

**做法**
- `QqBridge` 新增两个方法：
  - `fun openNativeProfileCard(chatId: String): Boolean`（起 `com.tencent.mobileqq.profilecard.activity.FriendProfileCardActivity`，
    带 `uin` / `uin_type` / `source_id` / `from_source`）；
  - `fun chatPeerUin(chatId: String): Long`（`chatPeerUins` 优先，退回 `uid → uinForUid`）。
- `HostPageSource` 增加 `openNativeProfileCard(...)` / `chatPeerUin(...)`，`QqHostPageSource` 转发。
- 两套 ChatInfo 的 `onReport` 统一：
  - 群聊 → `openNativeReport(chat.id)`（选择页，不提交），失败 Toast `chat_info_report_open_failed`；
  - 单聊 → **不调用任何举报接口**，`navigator.push(Route.ContactDetail(chatId, uin = chatPeerUin(chat.id)))` 打开对方资料页，
    并 Toast `chat_info_report_single_hint`「已打开对方资料；单聊举报请在 QQ 内进行」；拿不到 QQ 号才报失败。
- 新文案：`chat_info_report_single_hint`、`chat_info_report_open_failed`（旧 `chat_info_report_failed` 保留未用）。

**真机验证**（群 `tim_2_1136847965`、单聊 569146273，Material 模式）
- 群聊：点「投诉」→ 日志 `openNativeReport: invoked … group=true uin=1136847965 chatType=1` → 弹「违规场景」选择页，未提交；
- 单聊：点「投诉」→ 打开我们自己的「用户资料」页（Haper / QQ 569146273 / 发消息 / 语音·视频通话），期间**没有任何举报 API 调用**；
- `FATAL EXCEPTION` = 0。

**为什么没用宿主原生资料页**：`FriendProfileCardActivity` 用 `uin`/`uin_type` 直接起，日志显示已 launch，但 `topResumedActivity`
仍是 `SplashActivity`、界面停在「聊天信息」——它要 `AllInOne` 之类的内部参数，缺了会自行退出。
`IProfileCardApi`（`classes10.dex`/`classes11.dex`）里有 `isProfileCardActivity(Context)`，其余方法签名尚未取到，留作后续。

### 03:05 编辑资料写回：昵称走内核、签名/性别走 IProfileProtocolService（入口待定）

**做了什么**
- `data/source/AppDataSources.kt`：新增 `interface SelfProfileSource { setSelfNickname / setSelfSignature / setSelfGender }`，
  `object AppDataSources` 加 `var selfProfileSource: SelfProfileSource? = null`。
- `xposed/QqBridge.kt`：
  - `fun setSelfNick(nickname: String): Boolean` —— `ensureServices()` 取 `profileService`，
    反射 `setSelfNick(String, IOperateCallback)`（内核 `com.tencent.qqnt.kernel.api.impl.ProfileService` 里确有这个方法），
    用 `Proxy` 实现 `IOperateCallback` 打 `setSelfNick: onResult code=… msg=…`。
  - `fun updateProfileDetail(entries: Map<String, Any>): Boolean` ——
    `qrouteApiClass("com.tencent.mobileqq.profilecard.api.IProfileProtocolService")` 后调 `setProfileDetail(Bundle)`；
    键值按 `Int/Boolean/String` 塞 Bundle。
  - `internal class QqSelfProfileSource` 把三个 setter 接到上面两个方法；`UiHost` 里注册。
- 两套编辑页（`EditProfileMaterial.kt` / `EditProfileMiuix.kt`）的「完成」按钮改调 `saveSelfProfile(...)`（Material 文件里 `internal`）：
  只提交**改动过的**字段；任一失败 → Toast `edit_profile_save_failed`「保存失败：%1$s（草稿已保留）」并**留在页面**（不 `onBack()`、不动输入框）；
  全部成功才提示 `edit_profile_saved` 并返回；独立 App（`selfProfileSource == null`）维持旧行为。
- 新增文案 `edit_profile_save_failed`（`strings_profile_pages.xml`）。

**验证到哪一步**
- `./gradlew :app:compileDebugKotlin` / `:app:assembleRelease` 通过，`adb install -r` → `Success`，冷启 `FATAL EXCEPTION` = 0。
- **宿主里点不到我们这套 UI**：`我的 → 编辑资料` 打开的是 QQ 原生页（`FriendProfileMoreInfoActivity`，
  日志 `topResumedActivity=com.tencent.mobileqq/.activity.FriendProfileMoreInfoActivity`），
  所以新增的写回逻辑目前只有独立 App（source=null，走旧行为）和「原生打不开」的兜底路径能遇到。

**待定（需要拍板）**
1. 把「我的 → 编辑资料」改成进我们自己的页面（页内再放一行「用 QQ 原生资料页编辑」）；
2. 或者保留原生页为默认入口，另加一个入口（长按 / 次级菜单）进我们的编辑页；
3. `setProfileDetail` 的 `signature` / `sex` 键名与取值来自推测（`IProfileProtocolService` 的调用点里只确认到
   `birthday` / `age` / `key_constellation` 这类整数键），需要真机回读校验才能算数。

### 02:47 编辑资料：生日 / 地区接本地选择器 + 回到「我的」页重拉资料

**需求**（`User said (m22047): "编辑资料生日/地区：接原生编辑或本地选择器，保存后刷新资料页。"`）

**先说清现状（重要）**：宿主 QQ 里「我的 → 编辑资料」走的是 `openNativeEditProfile()`，
打开的是 **QQ 原生资料页**（能看到真实的 头像/签名/昵称/性别/生日 2008-1-1/个性标签/教育经历），
我们自己的 `EditProfileScreen` 只是「原生打不开」时的兜底。所以：
- 宿主里改生日/地区，本来就该用原生页（那边是账号真数据）；
- 我们自己的编辑资料页只在**独立 App**（或原生失败）时出现，这里才需要本地选择器。

**改动**：
- 新增 `app/src/main/java/io/github/haperwu/modernqq/data/repository/EditProfileExtras.kt`
  （`object EditProfileExtras`，prefs `modernqq_edit_profile`，键 `birthday` / `region`，`flow: StateFlow<Snapshot>`，
  `ensureLoaded/saveBirthday/saveRegion`）。类注释写明「宿主没有读写接口，先做本机生效」。
- `EditProfileMaterial.kt` / `EditProfileMiuix.kt`：两行不再是死值 `2000年1月1日` / `中国 · 北京`，
  改成读 `EditProfileExtras.flow`，空值显示「未设置」，点行打开选择器；保存后写 prefs 并 Toast。
- 选择器在 `ui/screen/profile/EditProfilePickers.kt`：生日用 M3 `DatePickerDialog`（两套 UI 共用，`yyyy年M月d日`），
  地区用省级单选列表（Material `AlertDialog` / Miuix `GlassDialog`）。
- 新文案 `app/src/main/res/values/strings_profile_pages.xml`：`edit_profile_unset`「未设置」。
- 「保存后刷新资料页」：`HostPageSource` 加 `refreshSelfProfile(): Boolean = false`，
  `QqBridge.refreshSelfProfile()` 重读 `loadSelfProfile()` 并推给 `LiveProfile`；
  `ProfileMaterial` / `ProfileMiuix` 改成 `LiveProfile.flow.collectAsState()` 优先，并在进入页面时调一次刷新。

**验证**：
- 独立 App：编辑资料页两行显示「未设置 >」；点生日 → 日期选择器 → 选 1 日 → 完成 → 行变 `2026年12月1日`；
  点地区 → 列表 → 选「北京」→ 行变 `北京`；`am force-stop` 后重进仍是这两个值（prefs 持久化）；`FATAL EXCEPTION` = 0。
- 宿主：`我的` 页正常渲染；`profileRefresh` 这条日志**没有在 logcat 里出现**（同一进程里 `loadRecentChats` 等日志正常），
  所以「回到我的页自动重拉资料」这条**尚未验证生效**，先记在这里，别当已完成。

**待办**：查清 `ProfileMiuix/ProfileMaterial` 顶部的 `LaunchedEffect(Unit)` 为何没打日志（是否页面在别的分支渲染）。

### 02:28 建群入口统一抽公共逻辑（消息页加号菜单 = 群聊页摘要卡）

**需求**（`User said (m22009): "建群入口统一：做完 #11 后抽公共逻辑，消息页与摘要卡行为一致"`）：
上一轮把「群聊页汇总卡的创建群聊」接上原生页后，消息页加号菜单里还是**另一份**同样的判断代码，
以后只改一处就会分叉。

**改动**：
- 新增 `app/src/main/java/io/github/haperwu/modernqq/ui/util/CreateGroupEntry.kt`
  ```kotlin
  @Composable
  fun rememberCreateGroupEntry(): () -> Unit {
      val navigator = LocalNavigator.current
      return remember(navigator) {
          {
              val launched = AppDataSources.hostPageSource?.openNativeCreateGroup() == true
              if (!launched) navigator.push(Route.CreateGroup)
          }
      }
  }
  ```
  注释里写明为什么先走原生（内核自研链路缺服务端 `createFlag`，会回 `code=2`）。
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/contacts/GroupChatsScreen.kt`：删掉本地 lambda 与
  `LocalNavigator`/`Route` import，改 `val onCreateGroup = rememberCreateGroupEntry()`。
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatPager.kt`：`val createGroupEntry = rememberCreateGroupEntry()`，
  `ChatActions(onCreateGroup = createGroupEntry, …)`。

**真机验证**（四个组合都过了）：
| 形态 | 入口 | 结果 |
|---|---|---|
| 宿主 QQ | 消息页 `+` → 创建群聊 | `openNativeCreateGroup: launched via=SplashActivity`，`topResumedActivity=…QPublicFragmentActivity`，QQ 原生「创建群聊」页 |
| 宿主 QQ | 联系人 → 群聊 → 创建群聊 | 同上（原生页） |
| 独立 App | 消息页 `+` → 创建群聊 | 自研「创建群聊 / 确认(0)」选人页 |
| 独立 App | 联系人 → 群聊 → 创建群聊 | 同上（选人页） |

两轮 `FATAL EXCEPTION` = 0。

### 02:20 群聊页「创建群聊」接宿主原生页，失败回退自研选人页

**需求**（`User said (m21957): "群聊摘要卡建群：接 openNativeCreateGroup，失败回退自研选人页。"`）：
联系人 → 群聊页顶部汇总卡上的「创建群聊」按钮原来只弹「敬请期待」（`showComingSoon`）。

**改动**：
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/contacts/GroupChatsScreen.kt`：新增
  ```kotlin
  val navigator = LocalNavigator.current
  val onCreateGroup: () -> Unit = {
      val launched = AppDataSources.hostPageSource?.openNativeCreateGroup() == true
      if (!launched) navigator.push(Route.CreateGroup)
  }
  ```
  并把它传给两套 UI。
- `GroupChatsMaterial(groupChats, onCreateGroup)` / `GroupChatsMiuix(groupChats, onCreateGroup)`：签名加参数，
  汇总卡的 `onCreateGroup` 由 `showComingSoon` 换成传入的回调；顺手删掉两份已无用的 `showComingSoon`、
  `comingSoon` 文案引用与 `android.widget.Toast` / `LocalContext` import。

**真机验证**：
- 宿主形态（QQ 内）：群聊页点「创建群聊」→ `openNativeCreateGroup: launched via=SplashActivity`，
  `topResumedActivity=com.tencent.mobileqq/.activity.QPublicFragmentActivity`，页面是 QQ 原生「创建群聊」
  （按分类建群 / 面对面建群 / 从群聊中选择 / 最近联系人列表），没有回 code=2 的问题；
- 独立 App 形态（`io.github.haperwu.modernqq/.ui.MainActivity`，无 hostPageSource）：同一按钮进入我们自己的
  「创建群聊 / 确认(0)」选人页 —— 即回退分支生效；
- 两轮 `FATAL EXCEPTION` = 0。

### 02:12 「回到底部」按钮：滑动中不显示，停手 1s 后才出现

**需求**（`User said (m21904): "滑动时不显示回到底部按钮 停止滑动1s后再出现"`）：
原来按钮的显隐只跟着 `listState.canScrollForward`，手指还在拖/惯性还在滑时它就弹出来了。

**改动**（两套 UI 各一处，逻辑相同）：
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatDetailMaterial.kt`
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatDetailMiuix.kt`

```kotlin
var scrollInProgress by remember { mutableStateOf(false) }
LaunchedEffect(listState) {
    snapshotFlow { listState.isScrollInProgress }.collect { scrollInProgress = it }
}
var bottomFabVisible by remember { mutableStateOf(false) }
LaunchedEffect(canScrollForward, scrollInProgress, chat.id) {
    if (canScrollForward && !scrollInProgress) {
        kotlinx.coroutines.delay(1_000)
        bottomFabVisible = true
    } else {
        bottomFabVisible = false
    }
}
```
`bottomButtonVisible = canScrollForward` 改成 `bottomButtonVisible = bottomFabVisible`。
（`LaunchedEffect` 的 key 变化会取消上一次的 `delay`，所以「滑一下 → 停 0.5s → 再滑」不会误显示。）

**真机验证**（群 `tim_2_1136847965`）：
- 2.2s 的长按拖拽，在 0.9s 时截图 → **没有按钮**；
- 拖拽结束后 1s 内截图 → 仍然没有；
- 结束后约 2s 截图 → 按钮出现；
- 点按钮回到底部 → 按钮立刻消失。

**说明**：Miuix 与 Material 是同一份逻辑（两个文件同步改），机器上切换界面风格后复测过一遍行为一致；
这次没有单独再截 Miuix 的图（风格切换入口按坐标点容易点歪）。

### 01:57 名片改为原生格式（com.tencent.contact.lua / view=contact）

**问题**（`User said (m21748): "名片格式不对 我在569146273发了正确格式的名片"`）：
我们发出去的名片是自己拼的 `com.tencent.structmsg` / `view=news`，不是 QQ 原生名片结构。

**取证**：在 `describeArkElement` 里加临时探针把名片类 ARK 的完整 JSON 打出来，从与 569146273 的会话里抓到两条真机名片（群名片 + 个人名片）：

- 群名片：`app=com.tencent.contact.lua`、`view=contact`、`bizsrc=qun.share`、`prompt=群名片: <群名>`，
  `meta.contact.avatar=https://p.qlogo.cn/gh/<群号>/<群号>_1/100`、`tag=群名片`、
  `jumpUrl=…card_type=group&src_type=internal&uin=<群号>&version=1&wSourceSubID=40001`、`nickname=<群名>`、`contact=在这里，发现更多~`。
- 个人名片：同 app/view，`bizsrc=cardshare.cardshare`、`prompt=推荐联系人：<昵称>`，
  `meta.contact{avatar=http://thirdqq.qlogo.cn/g?b=oidb&k=…&kti=…&s=140, nickname, contact=账号：<uin>, tag=推荐好友, tagIcon=null, jumpUrl=…show_pslcard?src_type=internal&source=sharecard&version=1&uin=<uin>}`，
  `config{autosize:0, collect:1, ctime, forward:0, height:225, reply:1, round:1, token:<32hex>, type:"normal", width:526}`，
  顶层还带 `appID/sourceName/actionData/actionData_A/sourceUrl` 与尾部 `text/extraApps/sourceAd/extra` 这些空字段。

**改动**（`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 的 `sendContactCard`）：
按上面的结构重写 JSON —— `app/view/bizsrc/ver/prompt` 对齐、`meta.contact` 五个字段齐、`config` 数值对齐、
空字段也补上（少字段会让 QQ 走另一套渲染路径）。头像用 `https://q1.qlogo.cn/g?b=qq&nk=<uin>&s=140`。

**真机验证**：
- 发出去的卡片 `cardProbe` 结构已与原生一致；原生 QQ 会话列表预览显示 `推荐联系人：HaHa`；
- 切到原生 QQ 页面看气泡：标题「HaHa」+ 副标题「推荐好友」，结构与原生名片一致；
- **但头像仍是灰色占位图**（试过 https/http 两种 scheme、以及完全不带 avatar 字段，都不行）。

**未解决（已知限制）**：原生个人名片的头像 URL 是 `thirdqq.qlogo.cn/g?b=oidb&k=<不透明串>&kti=<token>&s=140`，
这个 `k/kti` 由 QQ 自己签发，我们既拿不到也给不出等价物；QQ 的名片控件不会退回「按 uin 自己去取」。

### 21:56 发版 v0.9.0（versionCode 16）

- `app/build.gradle.kts:84-85` → `versionCode = 16` / `versionName = "0.9.0"`；`app/src/main/resources/META-INF/xposed/module.prop` 同步 `version=0.9.0` / `versionCode=16`。
- `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 10s`；
  APK 4,462,741 B，sha256 `9c92a28cd7a4d58f961d4d15ac7227ee6bee83d3863ff605dcf84280d0e29129`；
  `aapt2 dump badging` → `versionCode='16' versionName='0.9.0'`。
- 装机：`adb install -r` → `Success`；`dumpsys package io.github.haperwu.modernqq` → `versionCode=16 versionName=0.9.0`；
  冷启 `FATAL EXCEPTION` = 0，会话列表正常。
- 提交 `f2c1f67 release: v0.9.0 (versionCode 16)`，tag `16-0.9.0`，push 成功。
- 两仓库 release 均就位（资产名 `ModernQQ-v0.9.0.apk`、4,462,741 B、同一 sha256）：
  `HaperWu/ModernQQ` 与 `Xposed-Modules-Repo/io.github.haperwu.modernqq`。

### 21:52 视频画面：五种渲染实现逐个上机对比，定案 TextureView

用户要求「把那次全部尝试试一遍」。为了能**客观**判断「有没有画面」，先造了洋红样本（`MODERNQQ-TEST`，
见上一条），再把渲染方式做成可切换的五种实现（`app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/VideoRenderers.kt`），
用 `adb shell settings put global modernqq_video_renderer <mode>` 切换（改完重进播放页生效，不用重编译）。

**实测结果**（同一台机、同一条洋红视频，`screencap` 里画面区的洋红像素占比作为判据）：

| mode | 实现 | 洋红占比 | 结论 |
|---|---|---|---|
| `videoview`（旧默认） | VideoView(SurfaceView) + `PixelFormat.OPAQUE` | 0.000 | 只有声音，画面黑 |
| `videoview_z` | VideoView + `setZOrderMediaOverlay(true)` | 0.000 | 同上 |
| `surface_on_top` | VideoView + `setZOrderOnTop(true)` + TRANSLUCENT | **0.834** | 有画面，但 surface 在窗口之上，**我们的控件被盖住** |
| `texture` | TextureView + `MediaPlayer.setSurface(SurfaceTexture)` | **0.834** | 有画面，控件正常叠在上面 → **选它** |
| `bitmap` | `MediaMetadataRetriever` 逐帧 Bitmap 交给 Compose | **0.834** | 有画面，但 10fps + 单帧解码开销，作兜底 |

**定案**：默认 `texture`（硬件解码、30fps、控件在上）。理由：
- `SurfaceView` 这条路在这套「叠在宿主窗口上的 Compose 覆盖层」里出不了画面（两种 z-order 都试过），
  只有把 surface 顶到窗口之上去（`surface_on_top`）才有画面，但那样返回键/进度条会被盖住，不可接受；
- `TextureView` 是普通 View、参与 Compose 层级，画面与控件都对；
- `bitmap` 保底可用，但要逐帧软解，仅作诊断/兜底。

**顺带修好的**：`VideoPlaybackState` 原来只认 `VideoView`，`texture` 模式下进度条不动。
现在加了 `texturePlayer` 字段，轮询循环按「VideoView / MediaPlayer / bitmap 自管」三分支取值，
`togglePlay`/`seekTo` 也跟着支持 —— 真机确认 `0:02 / 0:06` 正常走动。

**保留**：`modernqq_video_renderer` 这个全局开关（排查/回退用）、洋红测试样本（群里 21:28 那条）、
`screencap` 只能作为「有没有画面」的判据而不能反过来证明黑屏。

### 21:35 视频画面：定位到 SurfaceView 的裁剪与摆放，并留下可辨的测试样本

**用户反馈**（m21602）：「视频还是只可播放音频 画面是黑的」。

**这轮拿到的硬证据**（`dumpsys SurfaceFlinger` + 代码日志）：

- 播放页 `VideoSurface` 里 `VideoView` 布局后 `1080x1920 at (0,228)` —— 尺寸、位置都正确；
- SurfaceFlinger 里对应层 `visible … buffer=… frame=180 geomBufferSize=[0 0 720 1280] contentDirty`
  —— 帧缓冲**是有的、层是可见的**，说明 MediaPlayer→Surface 这一段通着。
- 之前 `clip(RoundedCornerShape(14.dp))` 直接套在 `SurfaceView` 的父 `Box` 上：
  **SurfaceView 不支持裁剪/变换**，父级一旦带 clip，这一层就可能整块变黑（有声音没画面）。
  → 已移除该 clip（`ChatVideoScreen.kt` 的 `VideoSurface` 注释写明原因），改为「不裁剪」；
  需要圆角时只能给上层画遮罩，不能 clip surface。

**为了能客观判断"有没有画面"**，造了一个可辨样本并已发到测试群 `tim_2_1136847965`：
- `ffmpeg -f lavfi -i color=c=magenta:s=720x1280:d=6 -vf drawtext=…'MODERNQQ-TEST'` → `/tmp/testvideo.mp4`（525,605 B，6.0s）；
- `adb push … /sdcard/DCIM/Camera/testvideo.mp4` + `am broadcast … MEDIA_SCANNER_SCAN_FILE` 让它出现在相册；
- 走「+ → 相册 → 选它 → 发送」，聊天里出现洋红缩略图（21:28，0:06）。
- **判据**：播放页若是洋红 + `MODERNQQ-TEST` 白字＝画面正常；若是纯黑＝仍未渲染。
  （不能再拿"聊天录屏"当样本 —— 那玩意儿和底层聊天页长得一模一样，之前就是被它误导的。）

**已回退/保留**：
- 保留 `holder.setFormat(PixelFormat.OPAQUE)`（填掉 SurfaceView 的洞）；
- 保留「用其他应用打开」入口；
- 新增一行排查日志 `videoPlayback: surface WxH at=x,y`（`screencap` 拍不到 SurfaceView，只能靠它确认摆放）。

### 21:20 更正：视频播放一直是正常的（此前「黑屏」是误判），恢复 OPAQUE，保全「用其他应用打开」

**结论更正**：20:00–21:00 这段时间我判定「覆盖层里放 VideoView/TextureView 都出不了画面、视频只有声音」，
**这是错的**。用户指出后我做了取证：

- 把源文件拉出来验内容：`adb shell su -c "cat …/shortvideo/7d28a1110f51….mp4"` → 7,595,221 B，
  `ffprobe` = `720x1584 / 9.754s`，`ffmpeg -vf "select=eq(n\,60)"` 抽第 60 帧 ——
  **画面就是 QQ 聊天页的录屏**（顶部系统媒体通知 `00:00`、聊天里的 666.txt、位置卡片、HaHa 名片都在）。
- 也就是说我之前当成「页面透明、聊天页透出来」的那张截图，其实是**视频自己的内容**在播放。
- 同时 `videoPlayback: surface available` / `first frame rendered` / `AvrFps 121` 这些日志本来就在报正常出帧。

**据此回退的错误改动**：
1. `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatVideoScreen.kt` 的 `VideoSurface`：
   恢复 `holder.setFormat(android.graphics.PixelFormat.OPAQUE)`。它解决的是**真问题** ——
   SurfaceView 在窗口上打透明洞，首帧之前洞里透出底下的 QQ 聊天页；OPAQUE 把洞填黑。
   （之前把它当"画面全黑根因"删掉，是误判的一部分。）
2. 移除误加在播放页顶栏的「用系统播放器打开」按钮与其文案 `chat_video_open_external*`。

**保留**：用户明确要求保留「用其他应用打开」这个入口 —— 已按语义改名并保留实现：
- `ChatVideoScreen.onOpenExternal` → `AppDataSources.messageSource.openLocalFile(source)`；
- Material 顶栏 `Icons.Filled.PlayArrow`、Miuix 顶栏 `MiuixIcons.Share`；
- 文案 `chat_video_open_external`「用其他应用打开」、`chat_video_open_external_failed`「没有本地文件，无法用其他应用打开」；
- 真机可用：`videoOpenExternal: openLocalFile ok=true` → `com.heytap.yoli/…SysVideoPlayActivity`。

**真机**：`assembleRelease` 通过、`install -r` `Success`、冷启 `FATAL EXCEPTION` = 0，
播放页顶栏恢复成「返回 / 视频 / 用其他应用打开 / 保存视频」四个按钮。

**教训**（写在这里防复发）：
- 判断"视频有没有画面"不能只看 `screencap`：它拍不到 SurfaceView 的合成层，黑屏截图不等于没画面；
- 看到"页面里出现熟悉的 UI"时，先怀疑**视频内容本身**就是录屏，而不是合成出问题 —— 拉源文件抽帧比对最省事。

### 20:44 视频页：确认「用系统播放器打开」可用；应用内出画面仍未解决

**已验证可用（这是目前唯一能看到画面的路径）**：
- 播放页顶栏「用系统播放器打开」按钮（Material `Icons.Filled.PlayArrow` / Miuix `MiuixIcons.Share`，两套都在），
  点下去 → `fileOpen: ok name=7d28a1110f51…mp4 mime=video/mp4 authority=FileProvider7Helper` →
  `videoOpenExternal: openLocalFile ok=true` → 起 `com.heytap.yoli/com.oplus.video.ui.SysVideoPlayActivity`，
  系统播放器正常播放（真机确认）。
- 注意：**点这个按钮要等悬浮控件完全出现**（单击画面后约需 0.9s；控件 3s 后自动隐藏，
  在 0.2s 内连点会被 `AnimatedVisibility` 动画吞掉，日志里连 `tap` 都不会出现）。

**仍未解决**：应用内播放页依旧只有声音、画面全黑。本轮新增的排除项：
- `RichMediaBrowserApiImpl.enterVideoPreview` 的实际实现是
  `enterToGallery(AIOMsgItem, List<AIOMsgItem>, View, vp2.c, ArrayList, Context, Bundle)`
  （`classes7.dex`，`9f5c94: invoke-direct/range {v0…v7}`），需要 7 个实参且包含内部类型 `vp2.c`；
  我们只传 `null` 锚点时它会静默不弹页，传 `decorView` 则抛 `InvocationTargetException` —— 这条路要凑齐内部参数才可能通。
- `TextureView` 那条：`onSurfaceTextureUpdated` 会回调（有帧），但屏幕上没有任何画面，
  说明问题在「覆盖层窗口的合成」而不是解码。

**当前可交付状态**：视频默认仍进我们的播放页（黑屏，但能听、能拖进度、能全屏），
顶栏提供「用系统播放器打开」作为逃生口；`MEDIA_INFO_VIDEO_RENDERING_START` 会关掉转圈。
`FATAL EXCEPTION` = 0，两套 UI 都已装机确认按钮存在。

**下一步建议**（按可行性排序）：
1. 在模块 APK 里加一个自己的 `PlayerActivity`，用 QQ 的 FileProvider URI + `FLAG_GRANT_READ_URI_PERMISSION` 打开文件，
   在自己的窗口里播（跨 uid 读文件必须走这个授权，不能直接读 QQ 私有目录）；
2. 或者凑齐 `enterToGallery` 的 7 个参数交给宿主画册页；
3. 兜底：把「用系统播放器打开」提到视频气泡的长按菜单里，减少一次进黑屏页的操作。

### 20:33 ⚠️ 视频「只有声音、画面全黑」——调查过程与当前状态

**现象**：`User said (m21158): "视频只可播放音频 画面是黑的"`。我们自己的播放页
（`ChatVideoScreen` + `ChatVideoMaterial/Miuix`）能出声、进度条会走，但画面区域全黑。

**已排除 / 已试过的方案（都真机跑过）**：
1. **`holder.setFormat(PixelFormat.OPAQUE)`**（之前为修「打洞透出聊天页」加的）——
   怀疑它让 SurfaceFlinger 把洞填成不透明黑，已删除；删掉后仍然黑。
2. **`TextureView` + `MediaPlayer`**（替换 VideoView）——
   `onSurfaceTextureAvailable` 与 `onSurfaceTextureUpdated` 都回调（日志 `first frame drawn`），
   解码器 `c2.qti.avc.decoder 720x1584 AvrFps 121` 确实在出帧，**但屏幕上依旧没有画面**；
   而且整页（含黑底）在 `screencap` 里变成透明/残缺。
3. **把播放页包进独立全屏 `Dialog` 窗口** —— 页面变成「全黑 + 转圈」，视频仍然不可见。
4. **交给宿主原生播放**：`IRichMediaBrowserApi.enterVideoPreview(AppRuntime, Context, View, AIOMsgItem, long, boolean, boolean, Bundle, List)`
   - `AIOMsgItem` 实现类是 `com.tencent.mobileqq.aio.msg.ShortVideoMsgItem`（`VideoMsgItem` 不存在），
     构造 `ShortVideoMsgItem(MsgRecord)` 能成功；
   - 锚点 View 传 **null** → 方法正常返回，但**不弹播放页**（只有声音从后台出来）；
   - 锚点 View 传 `activity.window.decorView` → `InvocationTargetException`（内部异常 message 为 null）。

**当前结论（写下来避免重复踩）**：本模块的 UI 是叠在 QQ 窗口上的**一层 ComposeView**，
视频类 `SurfaceView`/`TextureView` 在这种「宿主窗口 + 覆盖层」结构里合成不出来 ——
解码在跑、帧在出，就是不显示。继续在覆盖层里换播放控件是死路。

**本轮实际落地的改动**：
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatVideoScreen.kt`：
  - 删掉 `holder.setFormat(PixelFormat.OPAQUE)`（保留 `setBackgroundColor(BLACK)`），并写明注释为什么不能加；
  - `setOnInfoListener` 里捕获 `MEDIA_INFO_VIDEO_RENDERING_START`，日志 `videoPlayback: first frame rendered`，
    同时把 `buffering` 置 false（不再无限转圈）；
  - 新增 `onOpenExternal`：把本地视频文件交给系统播放器（`AppDataSources.messageSource.openLocalFile`），
    失败 Toast「没有本地文件，无法用系统播放器打开」。
- 两套 UI 顶栏各加一个「用系统播放器打开」按钮（Material `Icons.Filled.PlayArrow`、Miuix `MiuixIcons.Share`），
  与原有的「保存视频」并排。
- 新文案：`chat_video_open_external`「用系统播放器打开」、`chat_video_open_external_failed`。
- 编译通过、装机 `Success`、`FATAL EXCEPTION` = 0。

**下一步（未做，需要决策）**：
- 方案 A：**把视频播放移到模块自己的 Activity**（独立窗口，不受覆盖层影响）——这是架构上的正解，
  但模块目前没有 Activity，需要新增 + 从 `UiHost` 拉起；
- 方案 B：用 `enterVideoPreview` 但找到 QQ 传的锚点 View 到底要什么类型（`dexdump` 里
  `RichMediaBrowserApiImpl.enterVideoPreview` 对 View 有判空与类型使用，需要逐条读指令）；
- 方案 C：直接调用 QQ 的短视频播放 Activity（`ShortVideoPlayerActivity` 之类），以 `Intent` 起在宿主进程里。

### 19:44 聊天页顶栏：头像不再压住返回键（长标题场景）

**问题**：聊天页顶栏「头像 + 名字」整组居中是把**整条顶栏宽度**当画布的：
`ChatTopBarTitleWithAvatarMiuix` 里 `maxTitleWidth = maxWidth - avatar*2 - gap*2`，
`groupLeft = (maxWidth - groupWidth)/2` —— 完全没算返回键（44dp）和右侧更多键（44dp）。
标题一长（比如这个 20 位的群号 1234566764646464646），整组就往左顶出去，把返回键盖住了。

**修复**：
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatDetailMiuix.kt`
  - 新增 `sideReservePx = with(density) { 56.dp.roundToPx() }`（44dp 按钮 + 间隙）；
  - `innerWidth = maxWidth - sideReservePx * 2`，`maxTitleWidth = innerWidth - avatar - gap`；
  - 整组在 **innerWidth 内**居中：`groupLeft = sideReservePx + (innerWidth - groupWidth)/2`。
  这样头像左边界永远 ≥ 56dp，不会压到返回键。
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatDetailMaterial.kt`
  - 同策略的 overlay 原来 `padding(horizontal = 48.dp)`，而 M3 顶栏按钮占满 48dp 会贴脸，
    改成 `56.dp`，与 Miuix 侧数值统一。

**真机验证**（1080x2376）：
- Miuix + 长标题群（`tim_2_1136847965`，20 位群号）：返回箭头完整可见，头像在其右侧，
  标题在更多键前省略成「123456676464646…」；
- Miuix + 短标题单聊（Haper）：返回、头像、名字、更多四段互不重叠，整组仍居中；
- Material + 同一个长标题群：返回箭头与头像之间有明显间隙，标题同样省略；
- 两轮 `FATAL EXCEPTION` = 0。

**提醒**：这个 bug 是当初「把头像+标题整组居中」时引入的（只算组宽、没算两侧按钮占位）。
以后改这类顶栏 overlay，务必用「可用区（扣除两侧按钮）内居中」而不是「整栏居中」。

### 19:30 视频页全屏切换改成图标（两套 UI 共用一份自绘 ImageVector）

**起因**：Miuix 图标集（`top.yukonga.miuix.kmp.icon.extended`，实测 156 个）**没有** `Fullscreen` /
`FullscreenExit`，所以 Miuix 侧早先只能退化成文字按钮「全屏 / 退出全屏」，和 Material 侧的图标按钮不一致。

**实现**：新增 `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/VideoIcons.kt`，
用 `ImageVector.Builder` + Material Icons 的公开路径数据自建 `FullscreenIcon` / `FullscreenExitIcon`
（24dp 视口，四个角块；`fill` 只是占位，颜色交给 `Icon` 的 `tint`）。
- Material（`ChatVideoMaterial.kt`）：`Icons.Filled.Fullscreen/FullscreenExit` → 共享图标，顺手删掉两个 icons import。
- Miuix（`ChatVideoMiuix.kt`）：`TextButton(text = 全屏/退出全屏)` → `IconButton(40.dp, backgroundColor = White 0.12f, cornerRadius 20.dp)`
  + `MiuixIcon(tint = White, 22.dp)`；`TextButton` import 随之删除，类注释同步改。
- 文案 `chat_video_fullscreen` / `chat_video_exit_fullscreen` 保留，用作 `contentDescription`（无障碍不退化）。

**真机验证**（群 `tim_2_1136847965` 的视频消息）：
- Material：未全屏时图标是「四角朝外」，点一下进入全屏（顶栏消失）后变成「四角朝内」；
- Miuix：同一位置的圆底图标按钮（不再是文字），点击同样在「朝外/朝内」间切换；
- 两轮 `FATAL EXCEPTION` = 0。

**已知边界**：图标是自绘矢量（路径取自 Material Icons 的公开数据），不是 Miuix 官方图标；
若后续 Miuix 补了 `Fullscreen`，可以直接换成官方图标（只改 `VideoIcons.kt` 的用法处）。

### 19:22 名片卡片重做：头像 + 姓名 + 副标题，点击进自家资料页

**起因**：名片（推荐联系人）以前和普通分享卡片共用 `ArkCardBubbleMaterial/Miuix`，
显示成「来源=分享 / 标签=推荐联系人 / 标题=名字 / 页脚=prompt」的通用 Ark 样式，
点击只会把 `mqqapi://card/show_pslcard?...` 丢给宿主 `JumpActivity`，体验和 QQ 差很远。

**模型**（`app/src/main/java/io/github/haperwu/modernqq/data/model/Message.kt`）：
- 两个**计算属性**（历史消息零迁移）：
  - `val isContactCard get() = arkJumpUrl.contains("show_pslcard", ignoreCase = true)`；
  - `val contactCardUin: Long` —— 从 `arkJumpUrl` 的 `uin=` 参数解析，解析不出为 0。
- 名片只带 uin 不带 uid，但 `loadUserProfile(chatId, uid, uin)` 内部会 `uidByUin`，所以 uin 足够开资料页。

**桥接**（`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`）：
- 新增 `fun avatarPathForUin(uin: String): String?`：`uidByUin` → 复用私有 `userAvatarPath(uid, uin)`
  （Kernel 头像 → legacy proavatar → hash 目录 → CDN 缓存，取不到会顺手发起一次下载）。
- `data/source/AppDataSources.kt` 的 `ContactSource` 加默认方法 `avatarPathForUin(uin: String): String? = null`，
  `QqContactSource` 转发到桥接。

**界面**（两套同步）：
- Material：`ChatDetailMaterial.kt` 的 `ArkCardBubbleMaterial` 在 `com.tencent.map` 分支后加
  `if (message.isContactCard) { ContactCardBubbleMaterial(...); return }`；
  新 composable = `Surface(shape 16dp, color = 气泡色)` + `ChatAvatar(44dp, avatarPath)` +
  姓名（`titleSmall`，单行省略）+ 副标题（`arkTag` 或「个人名片」，`labelSmall`）+ 右侧箭头
  （`Icons.AutoMirrored.Filled.KeyboardArrowRight`，本文件没有 `Icons.Rounded.*` 的既有用法）。
- Miuix：`ChatDetailMiuix.kt` 同结构，用 `Box(clip RoundedCornerShape(16.dp), background(container))` +
  `MiuixTheme.textStyles.title4 / footnote2` + `MiuixIcons.ChevronForward`。
- 点击：`uin != 0` → `navigator.push(Route.ContactDetail(contactId = "", chatId = message.chatId, uid = "", uin = uin))`；
  否则退回 `arkJumpUrl`（`ExternalLink.open`）；都没有就 Toast 新文案
  `chat_contact_card_open_failed`「打不开这个名片的资料页」。副标题兜底文案 `chat_contact_card_subtitle`「个人名片」。

**真机验证**（群 `tim_2_1136847965`，自己给自己发一张 HaHa 的名片）：
- 发送日志 `sendContactCard: chat=… uid=u_nG02j6ZjCZtlOdY-PlKJGQ uin=2909828061 name=HaHa`；
- Miuix 模式：气泡是圆角卡片，头像为 HaHa 真实头像，副标题「推荐联系人」，右侧箭头；
- 点卡片 → 进「用户资料」页，头像/昵称 HaHa/QQ 号 2909828061/签名都在，
  日志 `userProfile: chat=… uid=… uin=2909828061 isFriend=true kernelBuddy=true name=HaHa avatar=true`；
- 切到 Material 再发/再点：卡片与资料页同样正常；两轮 `FATAL EXCEPTION` = 0。

**已知边界**：
- 只验证了「自己发出的名片」；别人发来的名片 Ark 结构一致（同一 `jumpUrl` 形态），但**未实测**。
- 名片没有 uid，若 `uidByUin` 查不到（非好友且无缓存），资料页会走 `loadFailed` 分支显示加载失败。
- 头像取不到时 `ChatAvatar` 的「首字渐变」兜底仍在（不会出现空白圆圈）。

### 19:10 系统消息（灰条）解析扩展 + 原文可展开

**起因**：灰条原来只覆盖 JSON / XML / 撤回 / 好友 / 群 / 本地 / feedMsg / fileReceipt 几类，
落到 `[系统消息]` 就只剩一句「看不懂」，用户也没法自己看原始内容。

**解析侧**（`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`）：
- 用 dexdump 摸了 `GrayTipElement` 的**权威字段表**（`classes2.dex` 定义，14 个子元素）：
  `aioOpGrayTipElement / blockGrayTipElement / buddyElement / emojiReplyElement / essenceElement /
  feedMsgElement / fileReceiptElement / groupElement / jsonGrayTipElement / localGrayTipElement /
  proclamationElement / revokeElement / walletGrayTipElement / xmlElement`。
- 新增四类分支（原来直接掉到兜底）：
  - `emojiReplyElement` → 「有成员用表情回应了消息」；
  - `blockGrayTipElement` → `getBlock()` 为 true「该会话的消息已被屏蔽」，false「消息屏蔽已解除」；
  - `walletGrayTipElement` → 解 `getReceiverRichContent/getSenderRichContent/getBroadcastRichContent`
    的 UTF-8 JSON，取 `title/summary/wishing/desc/content/text` 之一；
  - `aioOpGrayTipElement` → 「会话操作提示（type=N）」（operateType 语义无公开文档，不猜）。
- XML 灰条提取增强（`xmlGrayText`）：属性名增加 `brief/desc/message/tips/tip`；
  没有可读属性时再扫标签体 `<title|summary|content|text|desc|brief>…</…>`。
- 新增 `grayTipRaw(gray)`：拼出 `subElementType=N` + `json=`/`abstract=`/`xml=`/`localExtra=`；
  这些都没有就退回 `gray.toString()`（各子元素都有 toString，能一眼看到 operatorNick/wording 等）。
  上限 `GRAY_TIP_RAW_MAX = 4000` 字符。

**模型侧**：`ChatMessage` 加 `systemRaw: String = ""` 与 `systemUnknown: Boolean = false`
（`data/model/Message.kt`）；`ElementInfo` 同名两字段，`describeElements` 的
`ELEMENT_TYPE_GRAY_TIP` 分支改成 `ElementInfo(type = SYSTEM, content = text, systemRaw = …, systemUnknown = text == GRAY_TIP_FALLBACK_TEXT)`。
`systemUnknown` 只在真的掉到 `[系统消息]` 兜底时为 true。

**界面侧**：
- Material（`ui/screen/chat/ChatDetailMaterial.kt`）：`SystemMessageMaterial(text, raw, unknown)`，
  有 `raw` 时胶囊 `clickable` → `AlertDialog` + `SelectionContainer` + 竖向滚动展示原文；
  `unknown` 时正文后面追加「· 点击查看原文」。
- Miuix（`ui/screen/chat/ChatDetailMiuix.kt`）：同签名同交互，弹层用新增的
  `ui/component/miuix/glass/GlassDialogs.kt#GlassRawTextDialog(show, onDismissRequest, title, text, closeText)`
  （`GlassDialog` + 可滚动的 `SelectionContainer` + 单个「关闭」按钮）。
- 新增文案：`chat_system_raw_title`「系统消息原文」、`chat_system_raw_hint`「点击查看原文」、
  `chat_system_raw_close`「关闭」。

**真机验证**（群 `tim_2_1136847965`）：发一条文本 → 撤回，生成灰条「你猜猜撤回了什么。」；
- Miuix 模式点灰条 → 玻璃弹层「系统消息原文」，内容为
  `subElementType=1` + `GrayTipElement{subElementType=1,revokeElement=RevokeElement{operatorNick=Haper,
  … isSelfOperate=true,wording=你猜猜撤回了什么。},…}`；
- 切到 Material 再点 → M3 对话框同样弹出、内容一致；两轮 `FATAL EXCEPTION` = 0。

**已知边界**：
- `systemUnknown` 的「兜底文案 + 点击查看原文」这条分支**没有真实数据触发过**（手上的灰条都能识别）。
- `aioOpGrayTipElement` 只给中性描述：`operateType` 的取值含义没有公开定义，不臆测。
- 原文是快照不是原文二进制：XML 截断到 4000 字符，钱包 richContent 只取可读 JSON 字段。

### 19:00 「+1」标记改为按会话持久化 + 非文本复读的失败提示

**问题**：气泡旁那个小「+1」原先只存在 `ChatDetailScreen` 的 `remember` 里，离开聊天页再进来标记就没了，
同一条消息还会被再点一次；非文本消息（图片/视频/语音/文件/红包/聊天记录）复读走「转发到当前会话」，
但失败时只弹一句笼统的「+1 失败」，用户不知道是哪种失败。

**改动**：
- 新增 `app/src/main/java/io/github/haperwu/modernqq/data/repository/PlusOneMarks.kt`：
  prefs `modernqq_plus_one`，按 `chatId -> Set<msgId>` 存，内存 `cache` 兜住热路径；
  每个会话最多留 200 条（`MAX_PER_CHAT`，超了丢最旧）；提供 `marks / mark / clear`。
  只记「本机自己点过的」，不读服务器表情回应状态。
- `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatDetailScreen.kt`：
  `plusOneMessageIds` 初值改成 `PlusOneMarks.marks(chat.id)`；成功（或兜底转发成功）后
  `PlusOneMarks.mark(chat.id, msgId)`，再点亮标记。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 的 `sendPlusOne`：
  **文本**重发失败时补一条兜底 —— 走 `forwardMessages(chatId, [msgId], [chatId])`（转发到当前会话），
  日志 `plusOne: text fallback via forward … ok=…`；非文本原本就是这条转发链路。
- `app/src/main/res/values/strings.xml` 新增 `chat_plus_one_forward_failed`
  「+1 失败：这条消息无法转发到当前会话」；`ChatDetailScreen` 里按消息类型选文案
  （文本 → `chat_plus_one_failed`，非文本 → 新文案）。

**真机验证**（`3B157N001GB00000`，群 `tim_2_1136847965`）：
- 长按视频消息 → 菜单「+1」→ `forwardMessages: msgs=1 dst=1 code=0 msg=success` +
  `plusOne: repeat via forward … type=VIDEO ok=true`，气泡左侧出现「+1」标记；
- 退出聊天页再进（深链重进）→ 标记仍在；`su -c 'cat /data/data/com.tencent.mobileqq/shared_prefs/modernqq_plus_one.xml'`
  确认落盘，形如 `<set name="tim_2_1136847965"><string>7792541138979594220</string></set>`；
- `install -r` 后冷启（进程重启）→ 两个「+1」标记依旧显示，`FATAL EXCEPTION` = 0。

**已知边界**：
- 标记只代表「本机点过」，换设备/清数据即丢；不做服务器同步。
- 「已经 +1 过了」的判断依赖这份本地记录，所以对「别人也点过 +1」的消息仍显示为未点过。

### 18:47 设置写回模块 App：显式组件广播（四条通道试错记录）

需求：宿主（QQ 进程）里改的设置要写回模块 App 自己的偏好，跨进程重启都保持。

**四条通道，前三条真机全废（这是本轮最值钱的结论）**：

| 通道 | 结果 |
|---|---|
| `getRemotePreferences("settings").edit()` | `UnsupportedOperationException: Read only implementation` —— libxposed 给宿主的是只读实现 |
| `ContentResolver.call(content://<模块>.settingssync, …)` + 自建 provider | `IllegalArgumentException: Unknown authority`，而同一个 authority 在 `PackageManager.resolveContentProvider` 能解析且 `exported=true`、`getPackageInfo` 也拿得到（包可见性没问题） |
| `startService`（显式组件） | `BackgroundServiceStartNotAllowedException: app is in background` —— 被禁的是**模块 App 自己** |
| **显式组件广播 → 模块自己的 receiver** | ✅ 通了 |

**实现**：
- `app/src/main/java/io/github/haperwu/modernqq/sync/SettingsSyncReceiver.kt`（新）：`exported=true` 的 manifest receiver，收到 `keys` + `values`(Bundle) + `clear` 后用**自己的** Context 写 `shared_prefs/settings.xml`，日志 `settingsSync: receiver write clear=… written=… ok=…`。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/HostSettingsPrefs.kt`：
  - 写本地（QQ 的 `modernqq_host`）保持同步落盘 + 通知监听者，行为不变；
  - 同一批改动丢进 `pendingRemote` 队列，单线程 `modernqq-settings-sync` 去 `sendBroadcast(显式组件 + FLAG_INCLUDE_STOPPED_PACKAGES)`；
  - **启动时全量补发**（`scheduleFullResync()`）：广播没有回执，模块 App 处于 stopped 时首次广播会被系统拦掉，所以每次 QQ 进程起来把 `local.all` 整份推一次来收敛；
  - 不再用 `remote.edit()`，也不再需要 provider（已删）。
- `app/src/main/java/io/github/haperwu/modernqq/xposed/HostPaths.kt`：新增 `MODULE_PACKAGE = "io.github.haperwu.modernqq"`。

**真机验证**（`3B157N001GB00000`，QQ 9.2.55）：
- 宿主里切「双击加一」→ `settings sync: sent 1 keys clear=false to module receiver` → `settingsSync: receiver write clear=false written=1 ok=true`；
- 两份文件同步：`modernqq_host.xml` 与模块 `settings.xml` 的 `enable_double_tap_plus_one` 一致（先 false 后 true 各测一轮）；
- 重启 QQ 后设置保持、`FATAL EXCEPTION` = 0；模块 `settings.xml` 现在有 11 个 key，与宿主完全对齐。

**已知限制**：
- 模块 App 被系统/OEM 标成 stopped（例如刚 `install -r` 之后）时，广播会被
  `OplusAppStartupManager: prevent start io.github.haperwu.modernqq … scenePriority = 0` 拦掉；
  点开过模块 App 一次即解除，之后靠启动时全量补发收敛。
- 广播是「发出即算成功」，没有回执；写失败的窗口靠下一次改动或下次进程启动兜底。

### 18:21 「新的朋友」去重 / 方向分组 / 接受后状态同步

- 三条需求逐一核对后的落点：
  1. **去重**：桥接层原来用内联的 `"${isIncoming}:$who"` 作为去重键，UI 层再没有兜底；现在把键抽成
     `FriendRequest.listKey`（`data/model/Content.kt`，= `方向:uid ?: uin ?: id`），
     桥接与 UI 共用同一个定义，`QqBridge.loadFriendRequests` 改成 `distinctBy { it.listKey }`；
     页面侧新增 `dedupeFriendRequests(list)`（排序「pending 优先 → 新申请优先」+ 按 listKey 去重），加载后统一过一遍。
  2. **方向分组**：本来就有「收到 / 发出」两段（`SegmentedColumn` / `groupedCardItems`，空分组自动隐藏）；
     这次修的是**键的唯一性**——原来 `NewFriendsMiuix` 用 `CardItem(request.id)`，而 `id` 就是 uid，
     同一个人同时有「收到」「发出」两条时会撞 LazyColumn key（历史崩溃 `Key "incoming:u_xxx" was already used`）；
     Material 侧用 `in_${index}_${request.id}` 虽然带下标，但行匹配仍按 `id`，会一次改到两条。
     现在 Material 的 item key 与 Miuix 的 `CardItem` 都用 `request.listKey`。
  3. **接受后状态同步**：`onRespond` 改成
     - 逐行 `busyKeys`（原来是全局 `actionInProgress`，一处操作锁住整列表）；
     - **乐观更新**：先在本地把该行置为 `ACCEPTED`/`REJECTED`（行右侧立刻从按钮变成「已同意/已拒绝」标签）；
     - 宿主返回成功后 `refreshTick += 1` 重新拉列表，并用 `localStates` 覆盖表兜底：
       服务端有延迟时宿主仍报 PENDING，覆盖值让行保持已处理状态，等宿主也报出非 pending 才退役；
     - **失败回滚**：`rollback(key, before)` 把这一行还原成操作前状态 + Toast `group_manage_failed`。
- 验证（`3B157N001GB00000`，QQ 9.2.55）：`assembleRelease` 通过、装机 `Success`；
  「新的朋友」页正常渲染，日志 `manage: newFriends normal=0 filtered=0 total=0 incoming=0 outgoing=0 gotCallback=true reqCode=0`，
  `FATAL EXCEPTION` = 0。
- **未验证**：本机没有任何真实好友申请（宿主返回 0 条），去重/乐观更新/失败回滚三条分支没有真实数据可跑；
  不接受「自己造一条好友申请」的做法（会打扰真人），所以只做到编译 + 空列表渲染 + 静态审查。

### 18:08 「我的文件」接宿主事件刷新（不再是一次 LaunchedEffect）

- 问题：`FilesMaterial` / `FilesMiuix` 原来各有一个 `LaunchedEffect(Unit)`，只在首次进入读一次
  `loadStorage()` / `loadFiles()`，之后宿主来了新消息（可能带新文件）页面完全不动。
- 方案（数据层 + 页面层分工，避免推送一来就全量扫描）：
  - 新增 `app/src/main/java/io/github/haperwu/modernqq/data/repository/LiveFiles.kt`：
    `Snapshot(files, storage, loadedAt)` + `state: StateFlow<Snapshot?>` + `version: StateFlow<Int>`；
    `invalidate()` 只把 `version` +1（零 IO），`publish(snapshot)` 由页面算完回填，`peek()` 取当前快照。
  - 宿主侧：`QqBridge.liveRefreshLoop()`（推送去抖循环里 `LiveChats.refresh()` 之后）调 `LiveFiles.invalidate()`，
    日志行追加 `filesDirty=true`。
  - 页面侧：`FilesScreen.kt` 新增 `rememberMyFilesUiState()`，两套 UI 改成 `val myFiles = rememberMyFilesUiState()`
    再取 `storage/files/loading`；触发条件 = 首次进入 + `LiveFiles.version` 变化 + `ON_RESUME`，
    800ms 去抖 + 两次扫描最小间隔 2000ms，且只在 `RESUMED` 时才真读数据（后台不白跑）。
  - 首次有无缓存也分流：有宿主数据源且 `LiveFiles.peek()` 有值就直接用它当初始值，不再闪示例数据。
- 真机验证（`3B157N001GB00000`，QQ 9.2.55）：
  - 初次进入：`18:04:55 myFiles: count=12 chats=11 elapsedMs=114`；
  - 宿主推送：`18:04:56 push: live chats refreshed n=11 … filesDirty=true`（更早一轮实测在 2s 节流窗口外时
    紧跟着出现第二次 `myFiles: count=12`，即版本号变化确实触发了重算）；
  - 离开再回页面：`18:06:17 myFiles: count=12`（ON_RESUME 路径生效）；
  - Miuix 与 Material 两种风格都打开过页面、列表与存储卡片正常，`FATAL EXCEPTION` = 0。
- 已知取舍：活跃群聊持续推送时，页面最多每 2s 重扫一次（`loadMyFiles` ≈ 90–115ms / 11 个会话）。

### 17:57 ⚠️ 事故记录：单聊举报 scene=22001 会直接提交（已回滚）

- 背景：`User said (m20243): "修改举报继续修单聊文案"` —— 想把单聊里「该群聊发布了违规言论」的措辞改成单人版。
- 做法：绕开 `TroopJuBaoUtils.a(...)`（它把 `Bundle.chattype` 写死成 1），自己调
  `IChatSettingForTroopApi.getReportMsgIfNull("", uin, uin, 22001, Bundle{chatuin, chattype=0}, cb)`，
  回调用宿主自己的 `TroopJuBaoUtils$doReportInTroopSetting$1(activity, isTroopMember=false, uin)`。
- **后果**：scene=22001 这条链路**不弹选择页，直接提交举报**。真机上对 `569146273` 出现「举报完成 /
  预计24小时之内完成审核，并将结果通过QQ安全中心订阅号反馈给你」，并收到 QQ 安全中心的卡片消息。
  这与用户此前明确约束 `User said (m20187): "别真投诉"` 冲突 —— 是我的验证方式越界，不是代码判断失误。
- 处置：`QqBridge.openNativeReport` 的单聊分支改为直接 `return false`（不调用任何举报 API），
  删掉整个 `reportSingleChat` 辅助函数；`ChatInfoMaterial/Miuix` 的失败文案「打不开举报页，请稍后重试」继续生效。
  重新 `assembleRelease` + 装机，冷启 `FATAL EXCEPTION` = 0。
- 教训（写进规则）：
  1. 举报/投诉/删除这类**不可撤销**动作，验证只能停在「页面出现」，任何会走服务端的参数组合都不许试；
  2. 宿主里同名 API 的 scene 号语义完全不可从常量表推断（22001 与 22000 一字之差，一个是提交、一个是选择页）；
  3. 群聊路径（`TroopJuBaoUtils.a`，scene 22000/22003/20014）已验证只弹「违规场景」选择页，可以保留。
- 单聊文案的需求**未完成**：要安全实现，只能找真正会弹选择页的单聊场景号，或者走「打开对方资料页」让用户自己点举报。

### 17:50 「投诉」入口接入宿主原生举报页（只到选择场景，不自动提交）

- `User said (m20008): "将 ChatInfoMaterial/Miuix 的举报入口接入宿主举报页或举报接口，传入 chat.id，失败使用明确错误文案。"`；补充约束 `User said (m20187): "别真投诉"` —— 实现只拉起宿主举报页，绝不代用户提交。
- 链路（dex 实证，`/tmp/qqapk/dex`）：`com.tencent.mobileqq.troop.troopsetting.modules.jubao.TroopJuBaoUtils.a(QBaseActivity activity, int chatType, String chatUin, boolean fromAIO)`（`classes18.dex`）
  → `QRoute.api(IChatSettingForTroopApi).getReportMsgIfNull("", uin, uin, scene, Bundle{chatuin, chattype}, Function1)`（接口在 `classes3.dex`，实现 `ChatSettingForTroopApiImpl` 直接转发 `com.tencent.biz.webviewplugin.NTJuBaoUtil.b(...)`）
  → 回调 `TroopJuBaoUtils$doReportInTroopSetting$1`（`classes20.dex`）拼 `com.tencent.mobileqq.dt.api.b`（`classes26.dex`）后 `QRoute.api(IDTAPI).jumpReport(context, b)` → `com.tencent.mobileqq.dt.report.c.b(...)`。
  scene：`chatType == 1002`（临时会话）→ `20014`，否则 `fromAIO ? 22000 : 22003`。直接拼 `dt.api.b` 的混淆字段太脆，因此整段复用宿主工具方法。
- 改动：
  - `app/src/main/java/io/github/haperwu/modernqq/data/source/AppDataSources.kt` 的 `HostPageSource` 新增 `fun openNativeReport(chatId: String): Boolean = false`。
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 新增 `openNativeReport(chatId)`：从 `tim_<type>_<peer>` 判群/单聊（type 2/3 = 群），`peerUin` 先取 `chatPeerUins[chatId]`，单聊回落 `uinForUid(chatId.substringAfter("_u_"))`；`activity` 必须是 `com.tencent.mobileqq.app.QBaseActivity` 实例（否则打日志返回 false）；反射 `TroopJuBaoUtils.a`，群传 `chatType=1`、单聊传 `0`，`fromAIO=true`。日志 `openNativeReport: invoked chat=… group=… uin=… chatType=…`。
  - `QqHostPageSource` 加 `override fun openNativeReport(chatId) = QqBridge.openNativeReport(chatId)`。
  - `ChatInfoMaterial.kt` / `ChatInfoMiuix.kt`：`onClick = comingSoon` → `onClick = onReport`，`onReport` 里 `AppDataSources.hostPageSource?.openNativeReport(chat.id) == true`，失败 Toast 新文案 `chat_info_report_failed`「打不开举报页，请稍后重试」。
  - `strings.xml` 新增 `<string name="chat_info_report_failed">打不开举报页，请稍后重试</string>`。
- 真机验证（只到页面出现，未提交）：群 `tim_2_1136847965` → 日志 `openNativeReport: invoked chat=tim_2_1136847965 group=true uin=1136847965 chatType=1`，弹出 QQ 原生「违规场景」页（该群聊发布了违规言论 / 资料信息存在违规 / 其他违规行为 + 下一步）；单聊 `tim_1_u_ZMgijubPO7KsigerDPkUUg` → `openNativeReport: invoked chat=tim_1_u_… group=false uin=569146273 chatType=0`，同样弹出该页。`FATAL EXCEPTION` = 0。
- 已知限制：单聊走的是同一个群举报工具方法，宿主页面选项文案仍是「该群聊…」（`TroopJuBaoUtils` 内部把 `Bundle` 的 `chattype` 固定成 1，且 `dt.api.b` 的混淆字段无法手工拼出单聊形态）。要改成单人版文案，需要自己实现 `Function1` 回调并复用 `NTJuBaoUtil.b(...)`，属后续任务。
- 安全约束：本轮与后续验证一律不点「下一步」，不产生任何真实举报提交。

### 17:22 发版 v0.8.1（versionCode 15）

- 内容：宽屏「侧边栏风格」Original / Glass（`NavigationRailGlass` + 设置项）。
- `app/build.gradle.kts:84-85` → `versionCode = 15` / `versionName = "0.8.1"`；`app/src/main/resources/META-INF/xposed/module.prop` 同步 `version=0.8.1` / `versionCode=15`。
- `./gradlew :app:assembleRelease --console=plain` → `BUILD SUCCESSFUL in 1m 5s`；产物 4,438,037 B，sha256 `db673753f23f2d0071aa9306dac54e1efc4e04e40e6586a957ae6062178f7299`；`aapt2 dump badging` → `versionCode='15' versionName='0.8.1'`。
- 装机验证：`adb install -r` → `Success`；`dumpsys package io.github.haperwu.modernqq` → `versionCode=15 versionName=0.8.1`；冷启 `ModernQQ: host com.tencent.mobileqq 9.2.55 (12840)`、`loadRecentChats: 11 conversations, avatars=10`，`FATAL EXCEPTION` = 0。
- 提交 `96a4c23 release: v0.8.1 (versionCode 15)`，tag `15-0.8.1`；两仓库 release 均上传 `ModernQQ-v0.8.1.apk`（4,438,037 B）：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。

### 17:10 宽屏补上「侧边栏风格」（Sidebar Style：Original / Glass）

- 需求（`User said (m19537): "宽屏 Sidebar Style 未实现。"`）。此前 `docs/AGENTS-detail.md:230`、`docs/CHANGELOG-legacy.md:900`、`README.md:107`、`TODO.md` 都记着同一个缺口：宽屏只有一种 rail，设置页没有样式行。
- 对齐上游 `miuix` example（`example/shared/src/commonMain/kotlin/SettingsPage.kt`）：`Layout` 分组里 `Show NavigationRail` 之后是 **`Sidebar Style`（条件 `showNavigationBar && isWideScreen`）**，选项 `Original / Glass`；渲染侧 `useGlassSidebar = hasNavigationRail && navigationRailStyle == 1`，玻璃侧栏**不占列宽、覆盖在页面之上**，靠 `overlayStart` 把页面内容推开。
- 本仓库落地（Original 保持原样）：
  - 数据层：`SettingsRepository.navigationRailStyle` + `SettingsRepositoryImpl`（prefs key `navigation_rail_style`，`coerceIn(0, 1)`，已加进 `UI_SETTINGS_KEYS`）；`SettingsUiState.navigationRailStyle`、`SettingsViewModel.setNavigationRailStyle`、`MainActivityUiState.navigationRailStyle`（供 `ModernQQRoot` 注入 CompositionLocal）。
  - 设置页：`ColorPaletteScreenMiuix.kt` 的 `MiuixLayoutSettingRow` 新增 `SidebarStyle`，`buildList` 里 `if (uiState.showNavigationBar && wideScreen) add(SidebarStyle)`（顺序对齐上游：显示底栏 → 侧边栏风格 → 导航栏角标），渲染成 `ColorPaletteDropdownPreference`；`wideScreen` 用 `shouldShowSplitPane()`。
  - 注入：`Theme.kt` 新增 `LocalNavigationRailStyle`，`ModernQQRoot.kt` 用 `uiState.navigationRailStyle` provide。
  - 渲染：新增 `ui/component/bottombar/NavigationRailGlass.kt`（`GlassNavigationRail` + `GlassNavigationItem(badge = navigationBadgeFor(...))`，展开态与 Original 共用 `navigationRailExpanded` 持久化）；`MainActivity.kt` 的宽屏分支在这两种风格间分叉 —— Original 仍是 `Row { SideRail; Box(weight(1f)) }`，Glass 是「页面铺满 + `padding(start = (Margin + ExpandedWidth) * progress)` + `NavigationRailGlass` 覆盖」。
- 真机验证（`wm density 150` 触发 `shouldShowSplitPane()`，验证后 `wm density reset`）：
  - 设置页 `我的 → 设置 → 主题设置` 出现「侧边栏风格」，默认 `Original`；切 `Glass` 后返回首页 → 左侧玻璃侧栏 + 内容右移，点「联系人」正常切页；
  - 折叠态是顶部横向胶囊（miuix 原生行为），展开态才是左侧栏，所以 Glass 默认 `initialExpanded = true`；
  - 手机宽度下该行隐藏、底栏照常，`FATAL EXCEPTION` = 0。
- 已知限制：玻璃侧栏展开时是**整列高度**（miuix 当前实现），不是逐项高度的浮动胶囊；模糊效果跟随「模糊」开关（关掉时回退纯色，不崩）。

### 16:40 图片/视频详情页补齐 Miuix 版本（并把视频页的两个真 bug 修掉）

- 需求（`User said (m18565): "图片/视频详情页仍是单一 M3E 风格，Miuix 风格详情页未补齐。"`）。
- 拆分范式沿用项目既有做法（`ChatRecordScreen` / `ScanQrScreen`）：`XxxScreen.kt` 只放状态与逻辑，渲染交给 `XxxMaterial.kt` / `XxxMiuix.kt`，用 `when (LocalUiMode.current)` 分派。
- 图片页（原 `ChatImageScreen.kt` 471 行单文件 → 3 个文件）：
  - `ChatImageScreen.kt`：保留 `chromeVisible/scale/offset/saving`、原图加载、`pointerInput`（1f..6f 缩放 + 拖动 + 双击 2.6f + 单击 320ms 切 chrome）、`onSave`；新增两套 UI 共用的 `ViewerImageBody(...)`（有静态原图用 `Image(bitmap, ContentScale.Fit)`，否则 `AnimatedOrStaticImage(maxDimension = 2048)`）。
  - `ChatImageMaterial.kt`：原 M3E 外观原样搬出（黑底 + 右下加载点 + `AnimatedVisibility` 渐变顶栏 + 44.dp 圆形 `IconButton`）。
  - `ChatImageMiuix.kt`：同参数同结构，控件换 `top.yukonga.miuix.kmp.basic.IconButton(backgroundColor, cornerRadius = 22.dp)` + `MiuixIcon(MiuixIcons.Back / MiuixIcons.Download)` + `InfiniteProgressIndicator`。
- 视频页（原 `ChatVideoScreen.kt` 757 行 → 3 个文件）：
  - `ChatVideoScreen.kt`：抽出 `VideoPlaybackState`（`videoView/isPlaying/buffering/position/duration/dragging` + `togglePlay()` / `seekTo(ms)`）、`rememberVideoPlaybackState(source)`（250ms 轮询）、两套共用的 `VideoSurface(...)`。
  - `ChatVideoMaterial.kt`：M3 `TopAppBar`（透明、`windowInsets = WindowInsets(0)`）+ 中央 64.dp 播放钮 + M3 `Slider` + `Icons.Filled.Fullscreen/FullscreenExit`。
  - `ChatVideoMiuix.kt`：手写悬浮顶栏 + `MiuixIcons.Pause/Play` + Miuix `Slider` + 文字 `TextButton`（「全屏 / 退出全屏」）—— **Miuix 图标集 156 个里没有 Fullscreen/FullscreenExit**，只能用文字。
  - 新增字符串 `chat_video_exit_fullscreen`「退出全屏」。
- **修 bug 1：视频页黑底失效（透出聊天页）**。真因是 `android.widget.VideoView` 内部的 `SurfaceView` 默认「打洞」：视频还没出画面时那块是透明的，直接透出下层 Compose 内容。定位手段是把根 `Box` 的 `background(Color.Black)` 临时改红 → 点开仍是聊天页（说明背景被洞盖住）；再把 `VideoSurface(...)` 整段注释 → 红底立刻铺满整屏。修法（`VideoSurface` 里 `VideoView` 初始化时）：
  ```kotlin
  holder.setFormat(android.graphics.PixelFormat.OPAQUE)
  setBackgroundColor(android.graphics.Color.BLACK)
  ```
- **修 bug 2：视频播不出来，`MediaPlayer: FileNotFoundException: No content provider: /storage/.../shortvideo/<md5>/<md5>.mp4`**。文件真实存在（`ls` 确认 934996 B、属主 `u0_a347`），真因是 `VideoView.setVideoPath()` 内部走 `setVideoURI(Uri.parse(path))`，没有 scheme 的绝对路径会被当 content URI 解析。修法：
  ```kotlin
  val local = java.io.File(source)
  if (local.isFile) setVideoURI(android.net.Uri.fromFile(local)) else setVideoPath(source)
  ```
  修完 `logcat` 出现 `MediaPlayer start called` + `c2.qti.avc.decoder 1080x2376`，进度条从 `0:01` 走到 `0:04`。
- 真机（设备 `3B157N001GB00000`，QQ 9.2.55，测试群 `tim_2_1136847965` 的视频消息 msg `7792541337542681164`）：
  - Material：黑底铺满、顶栏/播放钮/进度条/全屏正常，播放到 `0:04 / 0:06`；
  - Miuix：黑底铺满、Miuix 风格进度条与蓝色滑块、`全屏` → 点击后变 `退出全屏` 且顶栏隐藏；
  - `FATAL EXCEPTION` = 0；`./gradlew :app:compileDebugKotlin --console=plain --rerun-tasks` → `BUILD SUCCESSFUL in 26s`。
- 取证坑：`screencap` 抓不到 `SurfaceView` 的硬件合成层，视频画面在截图里是纯黑 —— 判断是否真的在播要看 `logcat` 的 `MediaPlayer start called` / `VideoRenderFps` 与进度条数值，不要看截图。
- 待办（`TODO.md`）：Miuix 版全屏按钮暂时只能用文字，等图标集补 `Fullscreen` 再换。

### 15:35 记录：实时模糊 / 悬浮底栏是 Miuix 专属，M3E 不等价

- 用户确认（`User said (m18509): "实时模糊、悬浮底栏是 Miuix 专属，M3E 未完全等价。"`）。
- 代码核对结果：
  - `ui/component/bottombar/BottomBar.kt:111` 的 `BottomBar()` 里，`UiMode.Material -> BottomBarMaterial(navigationBadge)` 根本不传 `blurBackdrop`；`BottomBarMaterial.kt:31` 用的是纯色 `ShortNavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer)`。
  - `BottomBarMiuix.kt:85` 才是 `BlurredBar(blurBackdrop)` + 胶囊 `Modifier.textureBlur(backdrop = barBlur, blurRadius = 25f)` + `FloatingNavigationBar` 的居中/靠左/靠右三种摆位（`settings_floating_navigation_bar_style` 的 Original/Glass/iOS-like）。
  - 四个开关 `settings_floating_bottom_bar`、`settings_floating_bottom_bar_blur`、`settings_floating_navigation_bar_style`、`settings_floating_navigation_bar_position` 只在 `ColorPaletteScreenMiuix.kt:510/519/484/497` 出现，Material 设置页没有（`grep` 确认 Material 侧 0 命中）。
  - 同类先例：`LocalShowNavigationBar`（「显示底栏」）也只服务 Miuix，`MainActivity.kt:194` 是 `LocalShowNavigationBar.current || uiMode == UiMode.Material`。
- 落地：写入 `DECISIONS.md` 决策 9 + `docs/AGENTS-detail.md` 第 5 节「两套 UI 必须同步」的例外条目。约束是**双向的**：不给 M3E 硬造假玻璃，也不因此删掉 Miuix 的模糊。
- 注意：这不是「功能缺失待补」，是设计边界。以后有人提「两套 UI 必须完全同步」时，以本条与决策 9 为准。

### 15:15 发版 v0.8.0（versionCode 14）

- 版本：`versionCode 14` / `versionName "0.8.0"`，`module.prop` 同步 `version=0.8.0` / `versionCode=14`。
- 产物：4,385,161 B，sha256 `5f6fb895320b464eeaf5d97cc545acce1f44b49bc995b3f7f56d4c266fa81f62`。
- 装机核对 `versionCode=14` / `versionName=0.8.0`，冷启 `ModernQQ: host com.tencent.mobileqq 9.2.55 (12840)`，`FATAL EXCEPTION` = 0。
- 本版内容（相对 0.7.2，共 14 个提交）：
  - 文件：点文件改走 QQ 原生流式预览（`FileMsgItem(MsgRecord)` + `IRichMediaBrowserApi.enterFileBrowser`），zip 可直接列目录；
  - 文件：下载通道改走 `NTFileManageBridger.J`（与 QQ 自身同链路），进度扫描只认文件名/uuid 匹配的临时文件（修掉 mmkv 被当成下载中文件的假进度）；
  - 文件：`我的文件` 行右侧 ⋮ 换成真菜单（打开 / 转发 / 查看来源聊天 / 复制文件名，两套 UI）；
  - 文件：新增 `probeFileDirWritable()` 自检 —— 定位到「任何文件都下载不到」的真因是 `Tencent/` 属主被其他模块（`io.github.jhl337.qqhook`）占用，QQ 建不了下载目录。
- 两仓库 release 上传 `ModernQQ-v0.8.0.apk`：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。

### 15:05 「我的文件」行右侧 ⋮ 换成真菜单（两套 UI）

- 需求（`User said (m17370): "实现我的文件右边3个点"`）：列表行尾的 `MoreVert` 以前和行点击一样都是 `openFile(file)`，等于没菜单。
- 共享定义（`ui/screen/profile/FilesScreen.kt`）：`internal enum class FileMenuAction { Open, Forward, Locate, CopyName }` + `internal data class FileMenuEntry(val labelRes: Int, val action: FileMenuAction)` + `internal fun fileMenuEntries(file: FileItem)`。`Open`/`CopyName` 恒有；只有 `chatId.isNotBlank() && msgId > 0L` 时才给 `Forward`/`Locate`（60 天前的老条目没有来源信息）。
- 四个动作：`Open` → 原来的 `openFile(file)`；`Forward` → `navigator.push(Route.Forward(srcChatId = file.chatId, msgIds = listOf(file.msgId), preview = file.name))`；`Locate` → `navigator.push(Route.ChatDetail(chatId = file.chatId, jumpToMsgId = file.msgId))`（`ChatDetailScreen` 的 `LaunchedEffect(chat.id, jumpToSeq, jumpToMsgId, initialMessagesLoaded)` 会滚动定位）；`CopyName` → `LocalClipboardManager.setText(AnnotatedString(file.name))` + Toast `files_menu_name_copied`。
- Material（`ui/screen/profile/FilesMaterial.kt`）：`FileRowMaterial` 的第三参由 `onMoreClick: () -> Unit` 改成 `onMenuAction: (FileMenuAction) -> Unit`；按钮外包 `Box(Modifier.trackPressPosition { menuAnchor = it.round() })`，弹层用 `OffsetAnchoredExpressiveMenu(expanded, onDismissRequest, anchorOffset = menuAnchor)` + `DropdownMenuItem`（`leadingIcon` 用 `MenuDefaults.LeadingIconSize`），点击先 `menuExpanded = false` 再执行。图标 `Icons.Rounded.OpenInNew / Forward / Chat / ContentCopy`。
- Miuix（`ui/screen/profile/FilesMiuix.kt`）：页面加 `val glassMenu = remember { GlassMenuState() }`、`var menuFile by remember { mutableStateOf<FileItem?>(null) }`，`CompositionLocalProvider(LocalPageBackdrop provides backdrop, LocalGlassMenu provides glassMenu)` 外套 `Box(Modifier.fillMaxSize())`，页面末尾 `GlassMenuHost(glassMenu)`。行内 `val rowAnchor = rememberGlassPopupAnchor()` + 1dp 透明 `Box(...glassPopupAnchor(anchor = rowAnchor, cornerRadius = 24.dp, floating = true))`（位置取自 `awaitFirstDown(pass = PointerEventPass.Initial).position`），`if (menuVisible) FileActionsMenuMiuix(...)` 里 `withFrameNanos { }` 后 `glassMenu.show(owner, anchor, entries, backdrop, onDismiss)`。图标 `MiuixIcons.File / Forward / Messages / Copy`。
- 编译坑：① `import ... as MiuixFileIcon` 这种**别名 import 对 `MiuixIcons.File` 无效**（`Unresolved reference`），要普通 import + `MiuixIcons.xxx`；② `stringResource` 不能写在 `LaunchedEffect` 里（`@Composable invocations can only happen from the context of a @Composable function`），先在组合期 `val labels = entries.map { stringResource(it.labelRes) }`；③ 漏 `kotlin.math.roundToInt` / `foundation.layout.fillMaxSize` / `OffsetAnchoredExpressiveMenu` 各报一次。
- 真机（设备 `3B157N001GB00000`，QQ 9.2.55）：Material 点 `aa.xml` 行「更多」→ 四项从按钮处展开；「复制文件名」Toast「已复制文件名」；「查看来源聊天」→ 进 `ChatDetail` 并定位到 `aa.xml` 气泡 + 「文件「aa.xml」」。切 Miuix 后同样四项、玻璃弹层样式正确，「复制文件名」/「查看来源聊天」都通过。`FATAL EXCEPTION` = 0。
- 操作坑：菜单弹出后如果先 `uiautomator dump` 再 `tap`，中间的截图/等待会让菜单被吃掉，点击落到文件行上（弹出「即将离开QQ 打开其他应用」的 Resolver）。重开菜单后立刻按 dump 坐标点才可靠。

### 11:15 收到的文件下载不下来：定位到 richmedia 拒绝 + 修掉假进度

- 现象（`User said (m12042): "我在568146273发了文件下载不下来"`）：与 568146273（`tim_1_u_ZMgijubPO7KsigerDPkUUg`）的会话里点对方发来的 `LSPosed-v2.2.2.zip`（msg `7718246371246184491`、elem `7718246371246184490`），气泡出现进度条但一直不动。
- 已修（本次提交）：`QqBridge.findPartialDownloadFile()` 原来在「文件名/uuid 都不匹配」时会退化成「取近 10 分钟内最近修改的最大文件」，结果把 `files/mmkv/common_mmkv_configurations` 当成下载中的临时文件，UI 上表现成 8% 假进度。现在只认文件名含 fileName 或 fileUuid 的文件，匹配不到就返回 null（UI 显示不确定状态）。
- 根因（未解决）：`RichMediaElementGetReq{msgId, peerUid=u_ZMgij…, chatType=1, elementId, downloadType=1}` → `IKernelMsgService.getRichMediaElement` 立刻回调 `err=2006045`（`downType=1/2/3` 都一样）。`FileElement` 探针：`getExpireTime=1798253269`（未过期）、`getFileSize=5942906`、`getFileUuid=a17bec21…`、`getFile10MMd5=9e0a0a76…`、`getFileMd5=` 空、`getFilePath=` 空、`getTransferStatus=5`、`getIsInApplicationDataPath=true`，**没有下载 URL 字段**。
- 对照：同一会话在宿主原生界面点同一个 zip，原生 QQ 直接打开了 zip 内容预览（`action.sh`/`customize.sh`/`daemon`），说明服务端文件有效；`QQfile_recv` 与 `data/data/com.tencent.mobileqq` 里都找不到落盘副本 → 原生走的是 QQ filemanager/传输通道，不是 richmedia。
- 待办方向：文件下载要走 QQ 的 filemanager（`IKernelFileAssistantService` / `FileBridge*` / `downloadFileForFileUuid` 等），richmedia 只适用图片/语音/视频。必要时改为「跳到宿主原生会话让 QQ 自己下」或抓 FileManagerApiImpl 的下载调用。

### 10:55 「我的文件」里的文件可以点开了

- 需求：`我的文件` 列表点文件以前只弹「该功能将在后续版本实现」，现在要真能打开。
- 数据：`FileItem`（`data/model/Content.kt`）新增 `path/chatId/msgId/elementId`；`QqBridge.loadMyFiles()` 从消息回填（`mediaPath`、`chat.id`、`message.msgId`、`message.elementId`）。
- 交互：`FilesMaterial.kt` / `FilesMiuix.kt` 的行点击与「更多」都走 `openFile(file)` → `AppDataSources.messageSource.downloadAndOpenFile(chatId, msgId, elementId, path)`（IO 线程；失败弹 `files_open_failed`）。两套 UI 同步。
- 桥接补强：`QqBridge.downloadAndOpenFile()` 在「内核缓存表没命中」之后、发起 richmedia 下载之前，先按「文件名 + 大小」在 `Tencent/QQfile_recv`、`Tencent/TIMfile_recv`、`cacheDir`、`filesDir` 等常见目录扫一遍（`findCachedFile`，深度/数量都有上限），命中直接开。
- 真机（`a1.jpg` 411.7 KB，10:50 发到测试群）：
  `fileOpen: msg=7792461494160244898 elem=7718244458628933293 cached path=/data/user/0/com.tencent.mobileqq/cache/chat_media/…/a1.jpg`
  `fileOpen: ok name=a1.jpg mime=image/jpeg authority=FileProvider7Helper`
  `topResumedActivity=com.coloros.gallery3d/.app.ViewGallery` —— 点了就打开系统图库。
- 已知限制：60 天前的两条老文件（`666.txt`、`Zygisk…zip`）服务端已过期（`richmedia complete err=2006045/2006024`），本地点开只能给失败提示，属数据问题。

### 14:12 真凶：`Tencent/` 目录属主被别的模块占了，QQ 建不了下载目录

- 现象：任何文件都下载不下来（json/zip/jpg 全失败），`2006045 / errCode[6]`，关掉本模块用纯原生 QQ 也一样。
- 真正原因（内核日志）：
  `NTKernel: file_msg_down_mgr.cc(953)::CheckFileExist CreateDir Fail path=/storage/emulated/0/Android/data/com.tencent.mobileqq/Tencent/QQfile_recv/...`
  `NTKernel: rm_utils.cc(845)::GetSaveDir CreateDir Fail. error:-5 path=.../Tencent/QQfile_recv/nt_qq`
  即 QQ **无法创建下载目录**，于是「取下载地址」之后的落盘步骤直接失败（`step_err_code_:5 detail_err_code_:1005023`，`srv_err_code_:0`——根本没到服务端）。
- 属主错乱实测：
  `ls -ld .../Tencent/QQfile_recv` → `drwx--S--- u0_a350`，而 `com.tencent.mobileqq` 是 **u0_a347**；`pm list packages -U` 显示 **u0_a350 = io.github.jhl337.qqhook**（另一个 QQ 模块）——它在 QQ 的外部数据目录下建过目录，导致 QQ 之后再也写不进去。
- 修复（root）：
  `su -c 'chown -R 10347:3452 /storage/emulated/0/Android/data/com.tencent.mobileqq/Tencent'`
  修完后立刻见效：`file_msg_down_mgr.cc(1421)::OnCompelte Download OnCompelte Suc biz_name=[C2CFile]`，
  `MapAdKiller-20261127-2037.json` 落到 `Tencent/QQfile_recv/`，QQ 弹「即将离开QQ 打开其他应用」→ 允许后由系统应用打开。
- 新增诊断（本模块）：`ModernQQModule.probeFileDirWritable()` 在 `onPackageReady` 里检查 `Tencent/QQfile_recv` 是否可写，日志
  `fileDirProbe: <path> exists=true writable=true|false`；不可写时额外 `Log.w` 给出上面那条 chown 命令（含从 `/data/data/<pkg>` 读到的 uid:gid）。
- 教训：Kotlin 块注释**可嵌套**，注释里写 `Tencent/*` 会开一个嵌套注释，编译报 `Syntax error: Missing '}'` + `Unclosed comment`，要避免。

### 14:00 定案：文件下载 2006045 在「关掉模块的原生 QQ」里同样复现

- 判别实验（关键）：把 `io.github.haperwu.modernqq` 在 LSPosed 里置 `enabled=0`，重启，走**完全原生**的 QQ 界面点 HaHa 发来的 `MapAdKiller-20261127-2037.json`：
  `NTKernel: transfer_report ReportWithResult step_err_code_:5 detail_err_code_:1005023 srv_err_code_:0`
  → `OnFileTransferEnd … errCode[6], errMsg[传输失败，请稍后重试。]`，`FileBrowserActivityV2` 停在「继续下载(7.33KB)」。
- 与模块内的结果完全一致 → **不是本模块的问题**，是 QQ 自己的 C2C 文件下载通道在这台设备/这个账号上失败（`srv_err_code_:0` 说明连服务端错误码都没拿到，卡在 step 5 取下载地址阶段）。
- 另外排除了 DNS 拦截：`/system/etc/hosts` 只有 `127.0.0.1 localhost` 与 `::1 ip6-localhost`；`/data/adb/modules` 里没有 hosts 类模块。
- 已恢复 `enabled=1` 并重启，`FATAL EXCEPTION` = 0。
- 结论/建议（给用户）：换网络（WiFi ↔ 流量）、换设备登录同账号、或让对方改用「我的电脑/文件传输助手」再试；若都失败，属账号侧文件服务异常，需要从 QQ 这边排查（必要时退出重登）。

### 13:50 重发后的 json 仍然 2006045（说明不是过期）

- 用户重发 `MapAdKiller-20261127-2037.json` 后重测：新 elementId `7718290046165778862`（msgId `…863`），预览页正常打开（`14天后到期 / 继续下载(7.33KB)`），点「继续下载」仍是：
  `onNTDownloadFail ntMId:…863 ntEId/uniseq:…862 peer:u_ZMgijubPO7KsigerDPkUUg/569146273 errCode:2006045`
  → `OnFileTransferEnd errCode[6]`；`ModernQQ: richmedia complete: … err=2006045 downType=1 path=`。
- 结论更新：**不是文件过期**（新 uuid 依旧被拒），也不是我们参数错（`ntMId`/`ntEId` 对得上）。当前模块里已经没有任何自定义传输代码，走的全是 QQ 自己的 `enterFileBrowser` 预览页 + 它自己的下载按钮，所以这是 QQ 文件通道对该会话/该账号这些文件的服务端拒绝（`2006045`）。
- 已恢复 `io.github.haperwu.modernqq` `enabled=1` 并重启，`FATAL EXCEPTION` = 0，装机版本 `versionName=0.7.2`。
- 待验证方向（需要用户配合）：换一个发送方（另一个账号/QQ PC 端）发同样的 json，或用「我的电脑」发一次；若能下载，说明是该发送方的文件服务问题。

### 13:45 json 文件打不开：预览页需要下载，而下载通道被服务端拒绝（2006045）

- 复现（与 569146273 的会话，`MapAdKiller-20261127-2037.json` 7.33 KB）：点气泡 → `filePreview: enterFileBrowser elem=7718246077694927050 msg=7718246077694927051` → 页面显示「14天后到期 / 继续下载(7.33KB)」，说明**页面本身已经正确打开**，只是 json 没有流式预览、必须下载。
- 点「继续下载」后：
  `NTC2CFileTransferMgr: onNTDownloadFail ntMId:…051 ntEId/uniseq:…050 peer:u_ZMgijubPO7KsigerDPkUUg/569146273 errCode:2006045 errMsg: fileError:2006045`
  → `FMObserver<FileAssistant>: OnFileTransferEnd … errCode[6], errMsg[传输失败，请稍后重试。]`
- 关键对照：**同一会话里的 zip 走这条下载通道也是 2006045**（`Zygisk - Sui-v13.5.4.3.zip`），而 zip 能看目录是因为走了「流式预览」不落盘。也就是说 2006045 是 QQ 内核/服务端对这几个文件的统一拒绝，不是我们传错参数（`ntMId`/`ntEId` 与 msgId/elementId 对得上）。
- 排除「是我们先触发下载污染了状态」：把气泡点击里预调用的 `requestNtFileDownload(...)` 删掉后重测，json 依旧 `errCode:2006045`。
- 现状：json/文本类（无流式预览的文件）点开 → 预览页正常 → 点「继续下载」会失败。要打开只能等文件下载通道可用（原样重发一条）。
- 改动：`startFileDownload` 里去掉预览前的 `requestNtFileDownload(...)` 预调用，只保留 `openNativeFilePreview(...)`，避免先起一个注定失败的任务。

### 13:30 文件预览定案：`FileMsgItem(MsgRecord)` + `enterFileBrowser`

- 真机探针（hook `RichMediaBrowserApiImpl.enterFileBrowser`）抓到 QQ 自己点文件气泡时调用的就是：
  `enterFileBrowser(mqq.app.AppRuntime, Context, AIOMsgItem)`，且传入的 `AIOMsgItem` 运行时类是
  **`com.tencent.mobileqq.aio.msg.FileMsgItem`**，它有现成构造 **`FileMsgItem(MsgRecord)`**。
- 于是 `QqBridge.openNativeFilePreview` 改为：
  1. `fetchRawMsgRecord(chatId, msgId)` → `MsgRecord`
  2. `Class.forName("com.tencent.mobileqq.aio.msg.FileMsgItem").getConstructor(MsgRecord::class.java).newInstance(record)`
  3. `QRoute.api(IRichMediaBrowserApi)` → `enterFileBrowser(AppRuntime, Context, AIOMsgItem)`
- 真机结果（`Zygisk - Sui-v13.5.4.3.zip`，1.53 MB）：页面直接列出 zip 目录
  `共28项 / META-INF / lib / CHANGELOG.md / action.sh …`，与原生点气泡完全一致；`FATAL EXCEPTION` = 0。
  两条入口都验证过：聊天里点文件气泡、`我的 → 我的文件` 点条目（日志 `fileOpen: … native preview`）。
- 之前踩的坑（保留作为教训）：`enterOnlineFileBrowser` 打开的是「在线文件」变体页，只有「转离线查看 / 拒绝接收」，「转离线」必报「操作失败，请退出页面后重试」；`NTFileManageBridger.J` 无论 Activity 传 null 还是真实 Activity 都 `errCode:2006045`。文件本身没问题（关闭模块后在原生界面点同一条能直接看目录）。
- 探针（`fileClickProbe`）已删除，`BUILD SUCCESSFUL in 58s`。

### 13:15 文件预览的坑：`enterOnlineFileBrowser` 打开的是「在线文件」变体页

- 现象：`IRichMediaBrowserApi.enterOnlineFileBrowser(...)` 打开 `FileBrowserActivityV2` 后，页面只有「转离线查看 / 拒绝接收」，点「转离线查看」→ QQ 自己 Toast「操作失败，请退出页面后重试」。
- 控制实验（决定性）：把本模块在 LSPosed 里 `enabled=0` 后重启，走**原生界面点同一条 `Zygisk - Sui-v13.5.4.3.zip`** → `FileBrowserActivityV2` 直接列出 zip 目录（`共28项 / META-INF / lib / CHANGELOG.md`），说明**文件本身有效**，原生走的是「流式预览」而不是「转离线」。
- 因此 `2006045` 与「转离线失败」都是**在线文件下载通道**的问题；`enterOnlineFileBrowser` 这个名字对应的就是「在线文件」变体，不是气泡点击用的那条。
- 反证记录：把 `NTFileManageBridger.J` 的 `Activity` 参数从 null 改成真实 Activity 后重试，日志仍是 `addDownloadTaskContext … cSize:1` → `takeOutDownloadTaskContext … cSize:0` → `errCode:2006045`，说明不是「无 UI 模式」的锅。
- 当前构建行为：点文件气泡 → 先尝试 bridger 下载（失败）→ 再打开预览页（zip 会停在「转离线查看」）。图片/已有本地缓存的文件仍走系统应用打开，正常。
- 下一步二选一：① 复刻 `enterFileBrowser(AppRuntime, Context, AIOMsgItem)`（需要构造 AIOMsgItem，QQ 气泡点击的真正入口）；② 直接拼 `file_browser_extra_params` Bundle + `IFileBrowserService.putFileModel/browserFile`，把「在线文件」标记去掉走流式预览。

### 12:20 点文件改为打开 QQ 原生「在线文件预览」（复刻原生行为）

- 逆向定位到 QQ 自己的入口：`com.tencent.qqnt.aio.adapter.api.IRichMediaBrowserApi`
  方法 `enterOnlineFileBrowser(mqq.app.AppRuntime, Context, MsgRecord, FileElement)` —— 内部就是起 `com.tencent.mobileqq.filebrowser.FileBrowserActivityV2`。
  获取方式：`QRoute.api(IRichMediaBrowserApi::class.java)`（QRoute 是 `com.tencent.mobileqq.qroute.QRoute`，静态 `api(Class)`）。
- 落地 `QqBridge.openNativeFilePreview(chatId, msgId, elementId)`：`fetchRawMsgRecord` 取 `MsgRecord` → `fileElementOfRecord(record, elementId)` 取 `FileElement` → `QRoute.api` → 反射调用，Context 用 `lastResumedActivity ?: appContext()`。
- 两处接入：
  - 聊天里点文件气泡（`startFileDownload` 开头）→ 直接开预览；
  - 「我的文件」点条目（`downloadAndOpenFile` 的 2.8 步，本地已存在则仍用系统应用打开）→ 开预览。
- 真机（`Zygisk - Sui-v13.5.4.3.zip`，msg `7718256343117165264` / elem `7718256343117165263`）：
  `filePreview: enterOnlineFileBrowser elem=… msg=…` → `topResumedActivity=com.tencent.mobileqq/.filebrowser.FileBrowserActivityV2`，页面显示文件卡片「1.53MB / 转离线查看 / 拒绝接收」，与原生点文件完全一致；FATAL 0。
- 说明：`2006045` 是 C2C **下载**通道的错，本版起不再依赖它；「转离线查看」按钮走 QQ 自己的离线保存，能落盘。

### 11:50 文件下载：新增「自造实体」通道 + 发现 QQ 原生点文件走的是预览页

- 新增入口 2：`QqBridge.requestFileDownloadEntity(chatId, msgId, elementId)` —— `bi.h(app, null, MsgRecord, elemId)` 造 `FileManagerEntity`（`nSessionId = uniseq = elemId`、`cloudType = 1`），显式把 `fileName/fileSize/str10MMd5/strFileMd5/Uuid` 从 `FileElement` 拷进去，再 `app.getFileManagerEngine().Q(entity)`；日志 `fileDownload: entity name=… size=… cloudType=… status=… uuid=… path=…`。
- 下载顺序现在是：实体通道 → `NTFileManageBridger.J` → `downloadFileForFileInfo`。
- **关键反证**：你 11:36 新发的 `Zygisk - Sui-v13.5.4.3.zip`（1.5 MB，msg `7718256343117165264` / elem `7718256343117165263`）用 bridger 通道依旧 `onNTDownloadFail … errCode:2006045`，但**宿主原生界面点同一条文件不会触发下载**，而是直接开 `com.tencent.mobileqq/.filebrowser.FileBrowserActivityV2` 预览页 —— 说明 QQ 自己点文件走的是「预览/流式」通道，不是 C2C 下载通道，所以「原生能看、我们不能」不是过期问题。
- FileBrowser 一族的 intent 键（从 dex 字符串得到）：`file_browser_extra_params`、`file_browser_extra_msg_record_params`、`file_browser_extra_params_uin`、`file_browser_optype`、`file_browser_title`、`file_browser_type`、`file_browser_v`、`file_browser_ui_control_hide_share_btn`。下一步要做的是构造这些参数直接起预览页（相当于复刻 QQ 的点击行为），而不是继续硬碰下载。
- `probeFileDownloadApis`/`fileProbe` 等探针均已删除；`BUILD SUCCESSFUL in 1m 2s`。

### 11:35 文件消息下载改走 QQ 自己的 filemanager 通道（NTFileManageBridger.J）

- 背景：`IKernelRichMediaService.getRichMediaElement(downloadType=1)` 对 `FileElement` 恒回 `err=2006045`，QQ 自己的 `AIOFileManagerApiNtImpl.downloadFile()` 也是这么调的，所以文件必须走 filemanager 通道（逆向结论见 `fm-api` 报告）。
- 落地：`QqBridge.requestNtFileDownload(chatId, msgId, elementId)`
  - `appRuntime.getNTFileManageBridger()` → 反射 `J(J elemId, Activity, NTFileManageBridger$d, bi$b, MsgRecord, String)`；
  - **`Activity` 传 `null`** = 无 UI 直接下载（非 null 会走 `i71/g.c` 的判重/收费弹窗）；`bi$b` 传 `null`（chatType 取 `MsgRecord.getChatType()`）；
  - `Proxy` 实现 `NTFileManageBridger$d.onResult(int, String)`，`code=0` 记 `downloadedNtFileRequested`；
  - `startFileDownload`（气泡点下载）与 `downloadAndOpenFile`（我的文件）都改成「bridger 优先，失败回落 `downloadFileForFileInfo`」。
- `downloadAndOpenFile` 的等待循环每轮加一次 `findCachedFile(fileName, fileSize)` —— filemanager 通道落盘不写内核缓存表，只能靠本地扫描接住。
- 真机（`LSPosed-v2.2.2.zip`，msg `7718246371246184491` / elem `7718246371246184490`）：
  `fileDownload: ntBridger invoked elem=… msg=…` → `fileDownload: ntBridger onResult code=0 msg=`（**已受理**）→ `NTC2CFileTransferMgr: onNTDownloadFail … errCode:2006045 … 传输失败，请稍后重试。` → `FMObserver<FileAssistant>: OnFileTransferEnd … errCode[6]`。
  在**宿主原生界面**点同一条 zip：同样 `OnFileTransferEnd … errCode[6]` —— 两边行为一致，说明该文件在服务端已不可下（约 6 天前发的 C2C 文件过期），我们的链路已与 QQ 自身对齐。
- 清理：`probeFileDownloadApis`、`probeFileElement`、`downloadType` 试验循环、`fdProbe` 日志全部删除；`BUILD SUCCESSFUL in 1m 7s`，冷启 `FATAL EXCEPTION` 0。

### 10:10 位置卡片首次渲染就带底图

- 背景：旧实现要「点开一次地图页」才由 `:map` 进程截图生成缩略图，新坐标首次只有文字。
- 做法：选点页（a3）打开时就把地图区截下来当缩略图 —— `QqUiHook.isNativeLocationPicker` 认 `QPublicFragmentActivity` + `public_fragment_class=com.tencent.biz.map.poi.PoiMapPartFragment`；`schedulePickerSnapshot` 延迟 1,200 ms 用 `PixelCopy` 截整窗，裁「上起 `height/8`、高 `width/2`」的一条 2:1 地图区，先存 `cacheDir/m3tim_locmap/_picker_pending.png`。
- `handleLocationPickerResult` 里拿到坐标后调 `QqBridge.adoptPickerSnapshot(lat,lng)`：目标缩略图不存在就把 pending 文件复制成 `<md5(lat,lng)>.png` 并删除 pending —— 发送出去的位置卡片第一帧就带底图。
- 真机：`picker snapshot saved` → `picker snapshot adopted: 419a2ce5792d8506e302da97a7c99133.png`，新发的卡片立即显示地图缩略图。
- 注意：同一坐标之前已缓存过旧图会保留（adopt 不覆盖），要换新裁剪就把 `cacheDir/m3tim_locmap/<md5>.png` 删掉重发。

### 01:10 发版 v0.7.2（versionCode 13）

- 版本：`versionCode 13` / `versionName "0.7.2"`，`module.prop` 同步 `version=0.7.2` / `versionCode=13`。
- 产物：4,368,481 B，sha256 `15e6fba3ab871781e889cd9eb6be08f51167c0c710d027f2c0772aa02eee71e2`。
- 提交 `8f6477e release: v0.7.2 (versionCode 13)`，tag `13-0.7.2`；装机核对 `versionCode=13` / `versionName=0.7.2`，冷启 FATAL 0。
- 两仓库 release 均上传 `ModernQQ-v0.7.2.apk`：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`。
- 本版内容：选位置改宿主原生选点页（`QPublicFragmentActivity` + `PoiMapPartFragment`，对齐 a3）、选点结果字段映射修正（`title`/`description`=地点名、`summary`=地址）。

### 01:03 选位置改用宿主原生选点页（a3）

- 需求：`User said (m11069): "选位置也用qq原本的 参考a3.jpg"`。
- 定位方法：切宿主原生界面 → 群聊「更多功能 → 位置 → 发送位置」，临时在 `QqUiHook.hookActivityResume` 里加 `pickerProbe`（打印 `QPublicFragmentActivity` 的 intent extras 与 `fragmentManager.fragments`），得到真相：
  `Intent { cmp=…/.activity.QPublicFragmentActivity (has extras) }`，extras 关键项 **`public_fragment_class=com.tencent.biz.map.poi.PoiMapPartFragment`**（topResumedActivity 就是 `QPublicFragmentActivity`）。
- 落地：`QqBridge.openNativeLocationPicker` 从 `QQMapActivity`（选点形态但不带搜索/POI 列表）改为 `QPublicFragmentActivity` + `public_fragment_class`；仍用 `startActivityForResult`（`REQ_LOCATION_PICKER`），仍带 `friend_uin`/`peer_uid`。页面即 a3：地图 + 「取消/发送」+「搜索地点」+ POI 列表（`100m内 | 地址`，选中项带 ✓）。
- 结果回传键（实测 PoiMapPartFragment）：`title`=POI 名、`description`=POI 名、`summary`=地址（**与老 `QQMapActivity` 的 summary=名字、description=地址相反**）、`latitude`/`longitude`、`dianping_id`。`handleLocationPickerResult` 改成按「谁像地点名」取值：`name = title ?: description ?: summary`，`address = summary（且 != name）?: description ?: address`。
- 真机验证：面板「更多 → 位置」→ a3 页 → 选「中山市紫茵庭园(富湾南路东)」→ 发送 → 会话里出现位置卡片，抬头为「中山市紫茵庭园(富湾南路东) / 广东省中山市中山市富湾南路2号12号卡」，顺序与原生一致（缩略图要等点开一次生成，首次为纯文字）。
- 探针已删（`pickerProbe` 与逐键日志），`assembleRelease` `BUILD SUCCESSFUL in 1m 9s`。

### 00:45 发版 v0.7.1（versionCode 12）

- 版本：`versionCode 12` / `versionName "0.7.1"`，`app/src/main/resources/META-INF/xposed/module.prop` 同步 `version=0.7.1` / `versionCode=12`。
- 产物：`app/build/outputs/apk/release/app-release.apk`，4,368,441 B，sha256 `cff212802c064413d65cdbfbdfedf2487f81cf8de026b4cc3d72660da42b8667`。
- 提交 `e788d07 release: v0.7.1 (versionCode 12)`，tag `12-0.7.1`；`HaperWu/ModernQQ` 与 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 两个 release 均上传 `ModernQQ-v0.7.1.apk`。
- 装机核对：`versionCode=12`、`versionName=0.7.1`，冷启动 FATAL 0。
- 本版内容：位置卡片原生外观（白底卡片 + 地点名/地址 + 腾讯地图缩略图）、位置消息改用原生 Ark 收发一致、卡片点击打开宿主位置详情页 `com.tencent.biz.PoiMapActivity`、`:map` 进程截图 hook。
- 坑：`git push --tags` 若远端已有同名 tag 会整体报错（提示「该标签在远程已经存在」），但 `main` 仍会推上去；用 `git ls-remote` 对 tag/head 的 SHA 双重核对。

### 00:58 原生界面模式下返回键直接回桌面（**未修好，进行中**）

- 用户报：进原生 QQ 页面 → 打开一个会话 → 返回 → 直接到桌面（应回原生消息列表）。
- 取证：`ActivityClient: activity finished by caller` 的 finish 栈为
  `SplashActivity.finish ← SplashActivity.doOnBackPressed ← mqq.app.AppActivity.onBackPressed ← HostOwners.platformBackInvoked ← UiHost$registerPredictiveBack$callback$1.onBackInvoked`。
  即 `QQ 的 AppActivity.onBackPressed()` 不调 super，最终直接 `finish()`。
- `dumpsys activity activities`：原生聊天时任务里只有 `SplashActivity`（`sz=1`），聊天页是它内部的 Fragment。
- 对照：我们自己的 Compose 界面里返回是正常的（`platformBackInvoked handled=true`，聊天 → 列表）。
- 已落地但**未解决问题**的改动（`UiHost.kt` / `HostOwners.kt`）：
  - `switchToNativeUi()` 增调 `unregisterPredictiveBack(activity)` 与 `clearViewTreeOwners(activity)`（把 decorView 的 `ViewTreeOnBackPressedDispatcherOwner` 换回 Activity）；
  - `switchToOurUi()` 重新 `registerPredictiveBack`；
  - `HostOwners.platformBackInvoked()` 的 native 分支只 `platformBackInProgress = false; return`。
- 验证：`predictive back registered/unregistered` 日志都出现；但原生聊天里按返回仍退到桌面。
- 下一步见 `TODO.md` 顶部该条。

### 23:30 位置消息改成原生 Ark 结构（发送 + 解析）

- 用户给的线索：原生位置消息是自己发给自己的那条（`User said (m10468)` 同时要求「位置测试只发群 1136847965」）。
- 探针结论：**原生「位置」不是 `ShareLocationElement`，而是 Ark（`elementType = 10`）**；`getShareLocationElement()` 分支在真机上一次都没命中。原生样本原文：
  `{"app":"com.tencent.map","config":{"autosize":false,"ctime":1797001299,"forward":true,"token":"699fa4b2c6267673a5e0d1d2ce27b15d","type":"normal"},"desc":"","from":1,"meta":{"Location.Search":{"address":"广东省中山市中山市康湾路","enum_relation_type":0,"from":"plusPanel","from_account":2445076301,"id":"","lat":"22.537861","lng":"113.403754","name":"中山市东区街道老富头村","uint64_peer_account":2445076301}},"prompt":"[位置]中山市东区街道老富头村","ver":"1.1.2.21","view":"LocationShare"}`
- 发送（`QqBridge.sendLocationMessage`）：按上面结构生成 Ark（`lat/lng` 也是字符串、`from_account`=自己 uin、`uint64_peer_account`=对方 uin、`token` 随机 32 位 hex、`ctime` 当前秒），用 `ArkElement(String bytesData, LinkInfo, Integer)` + `newMsgElement(cl, ELEMENT_TYPE_ARK)` + `setArkElement` + `sendElements`。
- 解析（`QqBridge.describeArkElement`）：`app == "com.tencent.map" && view == "LocationShare"` 时读 `meta["Location.Search"]` 的 `name/address/lat/lng`，渲染成「📍 地点 / 地址」两行，并把 `lat,lng` 以 `\u0000` 附在末尾，点击仍走 `openNativeLocationView()`。
- 真机验证：解析侧那条原生消息从「`{位置}…` 的蓝色 Ark 卡片」变成两行「📍 中山市东区街道老富头村 / 广东省中山市中山市康湾路」；发送侧用一次性临时触发发到群 `1136847965`（`tim_2_1136847965`），列表预览出现 `Haper: [位置]中山市东区街道老富头村`，进群可见同样的两行气泡。
- 临时物已清理：`QqBridge.describeElements` 的 `locProbe` 探针、`QqUiHook.hookActivityResume` 里的临时发送触发都已删除；清理后重新构建装机冷启 `FATAL` 为 0。
- 位置卡片外观（2026-12-11 23:59 补齐）：用户要求「卡片外观与地图页面都用原生的」（参照 `/sdcard/a1.jpg`、`a2.jpg`）。
  - 卡片：`ChatDetailMaterial.kt` / `ChatDetailMiuix.kt` 新增 `LocationCardBubbleMaterial/ Miuix`，`arkApp == "com.tencent.map"` 时走它 —— 白底卡片、上面地点名 + 地址、下面地图缩略图，整卡点击 `openNativeLocationView`；不再借用通用 ARK 卡片的「来源/标签/页脚」结构。
  - 缩略图：**不联网抓瓦片**（`rt0.map.gtimg.com` 的 vector 瓦片无鉴权全白、`sateTiles` 高倍全白），改为「让宿主自己画、我们截图」：`QqBridge.openNativeLocationView` 在 intent 里带 `modernqq_loc_snap=<cache>/m3tim_locmap/<md5(lat,lng)>.png`；`QQMapActivity` 跑在 **`:map` 进程**，所以 `ModernQQModule.onPackageReady` 对 `com.tencent.mobileqq:map` 单独安装 `QqUiHook.installMapSnapshot()`（只 hook `Activity.onWindowFocusChanged`，不装任何 UI hook），`PixelCopy` 截窗口 → 裁中间 2:1 → PNG 落地；解析侧用 `locationThumbFile(lat,lng)` 命中缓存即作为卡片缩略图。
  - 真机验证：点位置卡片 → `openNativeLocationView: lat=22.537861 lng=113.403754` → `location snapshot saved: 15bfddf5….png` → 返回会话两张位置卡片都带上了腾讯地图底图与红蓝点，布局与原生一致。
- 地图页改原生详情页（2026-12-12 00:16，参照 `/sdcard/a2.jpg`）：`QqBridge.openNativeLocationView` 从 `com.tencent.mobileqq.activity.QQMapActivity`（选点形态、右上「发送」）改为 `com.tencent.biz.PoiMapActivity`（宿主位置详情页：蓝顶栏「位置」+ 地图 + 底部「地点名 / 距离 x 公里 / 地址 / 导航」），extras 用 `lat`/`lon`（**字符串**）+ `title`（地点名，空则「位置」）+ `loc`（地址）；UI 侧调用点改成 `openNativeLocationView(coords, name = message.arkTitle, address = message.arkDesc)`。
  - `PoiMapActivity` 同样跑在 `com.tencent.mobileqq:map` 进程，所以 `QqUiHook` 的截图判定抽成 `isNativeMapPage(activity)`（同时认 `com.tencent.biz.PoiMapActivity` 与 `com.tencent.mobileqq.activity.QQMapActivity`），`:map` 进程的 `installMapSnapshot` 也走它。
  - 真机：点卡片 → `topResumedActivity=…/com.tencent.biz.PoiMapActivity t420`，页面即 a2 那种详情页（名称被截断为「中山市东区街道老富…」、`距离我1.9公里`、`广东省中山市中山市康湾路`、右下「导航」）。
- 未做：原生客户端里我们自己发出的这条 Ark 的实际外观尚未截图确认；`PoiMapActivity` 只有「导航」，a2 里的「打车」按钮 QQ 这版没有。

# 项目交接

## 更新时间
2026-12-11 23:30（Asia/Shanghai）

## 项目目标
用自写的 **Jetpack Compose** 界面整体接管 **QQ（NT 架构，`com.tencent.mobileqq`）** 的官方 UI。
APK 双形态：装进 QQ 进程 = **LSPosed 模块**（数据来自 QQ 内核 / QRoute）；独立安装 = 普通演示 App（`AppDataSources` 全为 null，走示例数据，不能崩）。

- 模块名 / 应用名：**ModernQQ**
- `applicationId` / `namespace`：`io.github.haperwu.modernqq`
- 上游参考（只读克隆，未入库）：`Material3TIM/`（https://github.com/linx3141/Material3Tim ，GPL-3.0）
- 本仓库：https://github.com/HaperWu/ModernQQ
- 发布仓库：https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq

## 当前阶段
**「我的收藏」已移除，「我的文件」已接宿主真实数据，「编辑资料 → 头像」可换（本机生效）**，全部双 UI 装机验过。

**换头像「真上传」进展（2026-12-05 20:25）**：已定位并打通宿主上传 API —— `IQQAvatarIpcUpdateAvatarUtilsApi.setUserAvatar(String path, boolean syncQzone, callback)`（实现 `com.tencent.mobileqq.avatar.api.impl.QQAvatarIpcUpdateAvatarUtilsApiImpl`，经 `QRoute.api(...)` 取），内部走 QIPC `QIPCClientHelper.getClient().callServer("CommonModule", "set_avatar", bundle, cb)`，Bundle 键 `param_avatar_path` / `PhotoConst.SYNCQZONE` / `param_need_crop_to_square`，回调 `onResult(boolean, String)`，服务端结果码键 `param_result_code`。**当前阻塞**：服务端对所有由我们提供的路径一律回 `code: -10000, desc: file not exist`（已试 10 种写法：私有 `filesDir`、`getExternalFilesDir`、`/sdcard/Pictures`、`/sdcard/DCIM/Camera`、`cacheDir`、`externalCacheDir`，以及是否加 `file://` 前缀），判断应在服务端而非文件系统 —— QQ 自己的流程是先走它内部裁剪（`PhotoCropForPortraitActivity` / `SDKAvatarSettingManager.q(path)`）再把裁剪产物交给上传，路径可能限定在它自己的临时目录。UI 侧已接：上传成功弹「头像已上传到 QQ」，失败弹「头像已更换（仅本机生效）」。

- 2026-12-05 19:40 我的文件：`MyFilesSource` + `loadMyFiles()` / `loadFileStorage()`，真机 `myFiles: count=1 chats=8`、`storage used=12.7 GB/935.9 GB`。
- 2026-12-05 20:00 换头像：新增 `data/repository/SelfAvatar.kt`（复制到 `filesDir/modernqq_self_avatar.jpg` + 独立 prefs + `StateFlow`），编辑资料页头像卡片改为系统 `PickVisualMedia` 选图；`ProfileHeaderMaterial` / `ProfileHeaderMiuix` 用 `collectAsState` 跟随。**只在本机生效，不上传 QQ 服务器**（`IKernelProfileService` 无写入接口）。
- 观察（非本轮引入）：`self profile loaded: 2445076301 / 2445076301` 出现过一次宿主昵称返回成 QQ 号，前几次都是 `Haper / 2445076301`，属宿主侧返回波动。
**0.1.2 已发版（`versionCode 3`），真机可跑通主链路**，正在收尾细节适配。

- 已完成：骨架改名、宿主层 QQ 适配、数据桥（最近会话 / 消息 / 联系人 / 自己资料）、头像（含 CDN 兜底）、两套 UI 编译通过、签名、GitHub + Xposed 模块仓库发布。
- **真机验收已完成（2026-12-05 14:00–14:15，设备 `3B157N001GB00000`，宿主 QQ 9.2.55 (12840)，模块 0.1.1 (2)）**：
  - 消息列表：7 条会话 6 条有头像，日志 `loadRecentChats: 7 conversations, avatars=6, c2cAvatars=5/6, groupAvatars=1/1`。唯一占位「QQ用户(0)」（我的关联QQ账号）本机无真实头像，属预期。
  - 联系人：3/3 全部有头像（`loadContacts: 3 friends, avatars=3`）。
  - 我的：自己头像（qlogo CDN）正常。
  - 群聊：群头像正常；群成员 1533 人列表里 `,,`（QQ 3753519061）与 `Clark` 无头像，经用户确认为对方本身就没有头像（Clark 是文字头像），非缺陷。
  - 表情面板：默认落在「表情」页，「最近使用」8 个 + 「超级表情」32 个全部渲染；`sysFace: loadSystemFaces count=166 withImage=155`；插入输入框 → 删除均正常。
- **2026-12-05 19:40 变更：移除「我的收藏」，修复「我的文件」**（用户要求：「移除我的收藏功能 修复我的文件功能」）。
  - **移除我的收藏**（彻底删除，不留死代码）：
    - 删文件 `ui/screen/profile/FavoritesMaterial.kt`、`FavoritesMiuix.kt`、`FavoritesScreen.kt`
    - `ui/navigation3/Routes.kt` 删 `data object Favorites : Route`（**踩坑**：它上面两行 `@Parcelize` / `@Serializable` 必须一起删，否则变成孤立注解，编译报 `This annotation is not repeatable` 并连带 `Files` 报错）
    - `ui/ModernQQRoot.kt` 删 import、`entry<Route.Favorites>`、`"favorites" ->` 分支；`ui/MainActivity.kt` 删 import
    - `ProfileMaterial.kt` / `ProfileMiuix.kt` 删「我的收藏」入口
    - `data/source/AppDataSources.kt` 删 `FavoritesSource` / `favoritesSource` / `hasLiveFavorites`；`xposed/UiHost.kt` 删注册
    - `xposed/QqBridge.kt` 删 `loadFavorites` / `mapCollectionItem` / `cleanFavoriteText` / `QqFavoritesSource`（**踩坑**：整段删除会把 `object QqBridge` 的闭合 `}` 一起吃掉，编译报 `QqBridge.kt:22776:2 Syntax error: Missing '}'` 并连带 `UiHost.kt` 一堆 `Unresolved reference 'QqChatSource'`；修法是在 `/** 宿主里的群文件数据源… */` 前补回 `}`）
    - `data/model/Content.kt` 删 `FavoriteType` / `FavoriteItem`；`data/repository/ContentRepository.kt` 删 `val favorites`
    - `res/values/strings.xml` 删 `profile_favorites` / `favorites_*` 共 9 条（**保留** `emoji_favorites_empty` / `emoji_add_to_favorites_failed`，表情收藏仍在用）
  - **修复我的文件**：原页面 `ContentRepository.storage` / `.files` 全是硬编码示例，现在读宿主真数据。
    - 新数据源：`data/source/AppDataSources.kt` 增 `interface MyFilesSource { fun loadFiles(limit: Int = 60): List<FileItem>? = null; fun loadStorage(): StorageInfo? = null }` + `@Volatile var myFilesSource: MyFilesSource?`；`xposed/UiHost.kt` 注册 `QqMyFilesSource()`
    - 桥接（`xposed/QqBridge.kt`）：`loadMyFiles(limit: Int = 60)` 遍历 `loadRecentChats()` 逐会话 `loadMessages(chat.id, count = 40)`，取 `ChatMessageType.FILE` 映射成 `FileItem`（`id = "<chatId>:<msgId>"`、`name = content`、`size = fileSize`、`from = chat.name`、`timeLabel` 由 `timestampMs` 走 `formatSeparator`）；新增 `fileKindOf(name)` 按扩展名分 DOC/PDF/IMAGE/VIDEO/ZIP/APK/MUSIC/OTHER；新增 `loadFileStorage()` 用 `StatFs(Environment.getDataDirectory())` 取真机已用/总量，再递归扫 `HostPaths.externalDataDir()/Tencent` 与 `/data/data/com.tencent.mobileqq`（上限 40000 项）按类型累计
    - `QqMyFilesSource` 必须放在 `object QqBridge` **外面**（与 `QqGroupFileSource` 同级），放在里面会导致 `UiHost.kt` 报 `Unresolved reference 'QqMyFilesSource'`
    - 两套 UI（`FilesMaterial.kt` / `FilesMiuix.kt`）同步改为 `remember { mutableStateOf(...) }` + `LaunchedEffect(Unit)` + `withContext(Dispatchers.IO)`，失败回退示例数据
    - 真机日志：`myFiles: storage used=12.7 GB/935.9 GB img=165.7 MB vid=34.2 MB doc=342.8 MB other=487.9 MB files=8757 elapsedMs=52`；`myFiles: count=1 chats=8 elapsedMs=50`（列出真实文件 `Zygisk - Sui-v13.5.4.3.zip 1.5 MB · 今天 19:18 · Haper`）
    - 构建/装机器材：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 8s；`:app:assembleRelease` BUILD SUCCESSFUL in 1m 27s（4,290,169 B）；两套 UI 均真机通过，FATAL 0

- **2026-12-05 17:43 小修：「我的收藏」接 QQ NT 内核真实数据**（用户要求）。原页面是 7 条 `ContentRepository.favorites` 硬编码示例，现在读宿主 `IKernelCollectionService`。
  - 新数据源接口：`data/source/AppDataSources.kt` 增 `interface FavoritesSource { fun loadFavorites(limit: Int = 50): List<FavoriteItem>? = null }`，`object AppDataSources` 增 `@Volatile var favoritesSource: FavoritesSource?` 与 `hasLiveFavorites`。默认返回 null，保证独立 App 形态（所有 source 为 null）不崩。
  - 桥接：`xposed/QqBridge.kt` 增 `fun loadFavorites(limit: Int = 50): List<FavoriteItem>?` + `mapCollectionItem(raw: Any?): FavoriteItem?`；服务链是现成的 `kernelService` → `getCollectionService()` → `getCollectionItemList(CollectionSearchInfo, IGetCollectionItemListCallback)`，回调用 `awaitCallback()` + `Proxy.newProxyInstance`。
  - **内核参数校验（踩坑，勿重犯）**：`CollectionSearchInfo.count` 上限 **50**、`groupId` 必须 **-1**，否则返回 `code=5 err=param.count is error`。依据是宿主自己的写法（`/tmp/c26.dump` 里 `com.tencent.mobileqq.fav.nt.service.c.j(JZ)V`：`const/16 v0,#int 50` → `iput count`；`const/4 v2,#int -1` → `iput groupId`）。
  - 只读本地库要 `forceFromDb=true`（快，3 ms）；要拉服务端漫游必须 `forceDb=false + forceSync=true`（约 400–1300 ms）。
  - 类型映射：`KTEXT→TEXT`、`KLINK→LINK`、`KGALLERY→IMAGE`、`KFILE→FILE`（`fileSize` 由 `CollectionFileInfo.size` 格式化）、`KAUDIO/KHIGHQUALITYAUDIO→VOICE`（`durationSeconds`）；**`KRICHMEDIA/KVIDEO`（聊天记录、图片卡、视频卡）带 `picList` 走 IMAGE、否则走 FILE**；`KLOCATION→TEXT`（名字 + 地址）；只剩 `KUNKNOWN/KALL` 跳过。`id=cid`、`source=author.groupName(空则 strId)`、`timeLabel` 由 `collectTime` 秒级时间戳格式化。
  - **文本清洗（踩坑）**：QQ 的聊天气泡类收藏 `brief` 前缀带私有标记 `0x16`（SYN）+ `U+01AB`，不清掉会在 UI 上渲染成乱码字形（实测截图里标题显示成 `ɸModernQQfavoritetest`、副标题 `ƫModernQQfavoritetest`）。新增 `cleanFavoriteText()` 去掉开头的控制字符（`< 0x20`）与 `U+01A0..U+01BF` 段标记后再展示。
  - 同一坑：`snippet = brief.takeIf { it != title }` 里的 `title` 必须用**最终展示标题**（`cleanTitle.ifBlank { cleanBrief }`），用原始空 `title` 变量会导致标题和副标题重复显示同一行。
  - **真机复验（多轮，用户逐条收藏后）**：最终 `favorites: count=7 raw=7 hasMore=true code=0 elapsedMs=716`，页面正确渲染 7 条，覆盖到 4 种真实形态：
    - `KGALLERY`（图片收藏）→ IMAGE 绿图标
    - `KRICHMEDIA pics=1 head=`（纯图聊天记录）→ IMAGE，标题兜底「图片」
    - `KRICHMEDIA head=https://github.com/Xposed-…`（只发链接的聊天记录）→ 自动识别成 **LINK**，蓝色链接图标，顶部「链接」筛选生效
    - `KFILE`（`Zygisk - Sui-v13.5.4.3.zip`）→ FILE，`1.5 MB` 由 `CollectionFileInfo.size` 格式化
    - `KRICHMEDIA pics=0`（纯文字聊天记录「啥啊？」「ModernQQfavoritetest」）→ **TEXT**（不能用文件图标）
    - `KRICHMEDIA pics=1 head=Haper:[视频]` → IMAGE，标题取 `brief` 首行、次行 `Haper:/菜汪` 当摘要
  - 截图 `docs/screenshots/2026-12-05-favorites-live-material.png`、`-miuix.png`、`-favorites-filter-link.png`（目录被 `.gitignore` 排除）。
  - 已知小瑕疵：一条收藏的 `brief` 是单个 `U+013D`（`Ľ`），`cleanFavoriteText()` 只清 `0x01A0..0x01BF` 段没清掉它，页面显示成一个怪字符；该条很可能是 QQ 用标记字符表示「大表情」的消息，暂未处理。
  - 两套 UI（`FavoritesMaterial.kt` / `FavoritesMiuix.kt`）均改为 `var favorites by remember { mutableStateOf(ContentRepository.favorites) }` + `LaunchedEffect(Unit) { withContext(Dispatchers.IO) { AppDataSources.favoritesSource?.loadFavorites() }?.let { favorites = it } }`，`remember(selectedFilterIndex, favorites)`。宿主不可用/异常时仍回退示例数据。
  - 每条映射独立 `runCatching`，单条坏数据只丢它自己，不拖垮整表。
  - **真机结果**：`favorites: count=0 raw=0 hasMore=false code=0 err= elapsedMs=406` —— 接口打通、无报错，但**本机账号（QQ 2445076301）一条收藏都没有**（收藏库 `/data/data/com.tencent.mobileqq/databases/nt_db/nt_qq_b7f306f59fffc33f8b49507b5893e5fe/collection.db` 只有 5120 B 空骨架）。因此页面显示「暂无收藏内容」空态，两套 UI 均正常；各类型映射分支因无数据尚未在真机执行到。
  - 已解决的确认点：原生 QQ 消息长按菜单只有「删除 / 多选 / 截图」，没有「收藏」入口；改由用户手动收藏一条消息后复验，`KRICHMEDIA` 分支已验证通过。TEXT/LINK/IMAGE/FILE/VOICE 五个原生类型分支仍待有对应数据时复验。
- 未做：QQ 通知栏消息接入、部分二级页仍是示例数据（我的文件 / 钱包 / 服务 / 表情包）、群管理部分能力降级。
- **新发现（表情包 tab 空列表）**：`emoji: stickerPacks count=0 raw=0 withCover=0 first=[]`，`emoji: favorites loaded count=0 withPath=0 raw=0`。原生 QQ 同机对照：原生表情面板「最近使用 / 超级表情」有内容，但原生表情包 tab 的封面格也是空的（只有 1 个绿色仙人掌图标 + 空灰格），底部「收藏」页同样无内容 → **本机未安装任何表情包/未收藏表情**，桥接返回 0 与宿主一致，不是桥接缺陷。
- **2026-12-05 14:52 小修：聊天详情顶栏去掉「语音通话」按钮**（用户要求）。单聊页顶栏原来右侧是「语音通话 + 更多」两个图标，现在只剩「更多」。改动仅删代码，无新增：
  - `ui/screen/chat/ChatDetailMaterial.kt`：删 `actions` 里 `if (!chat.isGroup) { IconButton(comingSoon, Icons.Filled.Call) }` 整块；删随之无用的 `val comingSoon = remember(context) {...}`（原 :472-476）。
  - `ui/screen/chat/ChatDetailMiuix.kt`：同上，删 `HyperTopBarIconButton(onClick = comingSoon, icon = MiuixIcons.Phone)` 整块；删无用 `comingSoon`（原 :502-506）。
  - 保留：`R.string.contact_audio_call`（联系人详情页 `ContactDetailMaterial.kt:631` / `ContactDetailMiuix.kt:572` 仍在用）、消息气泡内的通话记录图标（`Icons.Filled.Call`/`Videocam`）、群聊顶栏（原本就没有该按钮）。
  - 验证：`./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL in 4s（仅 2 条既有 `BasicTextField` 弃用 warning）；`./gradlew :app:assembleRelease` BUILD SUCCESSFUL in 1m 1s，产物 4,306,393 B（14:50）。
  - **真机复验通过（14:55）**：`adb install -r` Success；LSPosed db 中 APK 路径已更新为新 `/data/app/~~E1HmF7.../base.apk`（`enabled=1`、scope `com.tencent.mobileqq`），模块正常注入。单聊（Haper）顶栏只剩「⋮」，「⋮」点击仍正常进聊天信息页；群聊（PenOSCrack 交流群）顶栏不变；logcat 无 FATAL。截图 `docs/screenshots/2026-12-05-chat-topbar-nocall.png`。
- **2026-12-05 15:26 小修：聊天页顶栏「头像 + 名字」整组居中 + 超长名省略号**（用户要求「聊天顶栏 名字头像未居中」→ 追加「标题名称可以被截断」）。
  - 问题实测：改前 Miuix 单聊，标题文字块 `[459,180][621,251]` 中心 540（标题本身居中），但头像块 `[303,150][435,282]` 挂在标题左边缘 → **整组中心 462，偏左 78px**。根因是 `ChatTopBarTitleWithAvatarMiuix` 只居中标题、头像挂在标题左侧。
  - `ui/screen/chat/ChatDetailMiuix.kt`（`ChatTopBarTitleWithAvatarMiuix`，约 :2782）：`MultiContentMeasurePolicy` 的 place 逻辑由「标题居中 + 头像挂左侧」改为整组居中——`groupWidth = avatarSizePx + gapPx + title.width`、`groupLeft = ((constraints.maxWidth - groupWidth) / 2).coerceAtLeast(0)`，头像 `placeRelative(groupLeft, …)`，标题 `placeRelative(groupLeft + avatarSizePx + gapPx, …)`；标题测量已带 `Constraints(maxWidth = constraints.maxWidth - avatarSizePx*2 - gapPx*2)`，超长自动走 `TextOverflow.Ellipsis`（`maxLines = 1` 原本就有）。
  - `ui/screen/chat/ChatDetailMaterial.kt`：Material 顶栏原本**左对齐**且长名被截成「PenOSCrack 交…」，同步改。**踩了两个坑**：① 换 `CenterAlignedTopAppBar` 后长群名整组中心 570（右偏 30px），因为它把 title 放在扣除返回键宽度后的剩余区域居中；② 在 title 里放 `Modifier.fillMaxWidth()` 的 Box 仍偏 60px。**最终方案**：照抄 Miuix 策略——`TopAppBar(title = {})` 标题槽留空，外套 `Box`，再叠一层自绘 overlay `ChatTopBarTitleOverlayMaterial(chat, showAvatar)`：`fillMaxWidth().padding(top = statusBarTop).height(64.dp).padding(horizontal = 48.dp)` + `contentAlignment = Alignment.Center`，内部 `Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center)` 放 40.dp 头像 + `Spacer(8.dp)` + `ChatTopBarTitleMaterial(chat, modifier = Modifier.weight(1f, fill = false))`。`weight(fill = false)` 让短名按内容收缩、长名吃满剩余宽度被 `TextOverflow.Ellipsis` 截断。`ChatTopBarTitleMaterial` 新增 `modifier: Modifier = Modifier` 形参。需补 `import androidx.compose.foundation.layout.statusBars`（原文件没导，编译报 `Unresolved reference 'statusBars'`）。
  - 验证：`./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL in 3–4s；`./gradlew :app:assembleRelease` BUILD SUCCESSFUL in 1m 2s。
  - **真机复验通过（15:15–15:25）**：Miuix 单聊头像 `[381,150][513,282]` + 名字 `[537,180][699,251]` → 整组 381..699 中心 **540** ✅；Miuix 群聊整组中心同样 540 ✅。Material 群聊整组 `[174,156][906,258]` 中心 **540** ✅。截断验证：`wm size 480x2376` 压窄后长群名自动变「PenOSCrack…」不压按钮，验证完 `wm size reset` 恢复 1080x2376。logcat 无 FATAL。截图 `docs/screenshots/2026-12-05-chat-topbar-centered.png`。

- **2026-12-05 16:23 小修：联系人详情「语音通话 / 视频通话」直接拉起 QQ 原生通话**（用户要求「联系人详情『打电话』直接调用QQ原生电话即可」）。
  - 原来两套 UI 的 `ContactDetailActions*` 里两个通话按钮都接到 `showComingSoon`（Toast「敬请期待」），从未接线。
  - `ui/screen/contacts/ContactDetailScreen.kt`：新增 `onStartCall: (Boolean) -> Unit`（`true` = 语音），走既有 `AppDataSources.callSource`（`QqCallSource` → `QqBridge.startVoiceCall/startVideoCall`）；无 `callSource`（独立 App）Toast `chat_call_host_only`，拉起失败 Toast `chat_call_failed`。补 `import androidx.compose.runtime.rememberCoroutineScope` / `androidx.compose.ui.platform.LocalContext` / `kotlinx.coroutines.launch`，函数头加 `val context = LocalContext.current` + `val scope = rememberCoroutineScope()`。
  - `ui/screen/contacts/ContactDetailMaterial.kt` / `ContactDetailMiuix.kt`：顶层签名加 `onStartCall: (Boolean) -> Unit = {}`；`ContactDetailActionsMaterial` / `ContactDetailActionsMiuix` 的 `onCall: () -> Unit` 改为 `onCall: (Boolean) -> Unit`，语音按钮 `onClick = { onCall(true) }`、视频按钮 `onClick = { onCall(false) }`（原来是两个按钮共用同一个 lambda）。
  - **桥接 bug 一并修好**（`xposed/QqBridge.kt`）：实测 QQ 9.2.55 里 `ChatActivityUtils.h0` 已经把 `com.tencent.av.ui.AVActivity` 拉起来（界面显示「正在呼叫 HaHa」）却仍返回 `false`，导致 UI 误弹「无法发起通话」。新增 `lastResumedActivityName` + `ensureCallActivityTracker()`（用公开 API `Application.registerActivityLifecycleCallbacks` 记录 `onActivityResumed` 的类名）、`callUiLaunched()`、`awaitCallUiLaunch(timeoutMs = 1200L)`；`startCallInternal` 开头调 `ensureCallActivityTracker()`，h0/i0 分支改为 `val launched = ok || awaitCallUiLaunch()` 并返回 `launched`，日志改为 `raw=$ok launched=$launched`。**踩坑**：先试 `ActivityThread.mActivities` 反射取当前 Activity，被新版 Android 隐藏 API 限制挡住直接失败（日志 `launched=false` 但界面确实起来了），换公开 lifecycle 回调才通过。
  - 验证：`./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL in 9–10s；`./gradlew :app:assembleRelease` BUILD SUCCESSFUL in 1m 2s。
  - **真机复验通过（16:16–16:22，QQ 9.2.55 / 模块 0.1.2 现场重装）**：联系人 HaHa（QQ 2909828061）→ 点「语音通话」`AM start` `com.tencent.av.ui.AVActivity`，界面「正在呼叫 HaHa」✅，日志 `call: voice chat=tim_1_u_nG02j6ZjCZtlOdY-PlKJGQ uinType=0 peerUin=2909828061 ... impl=ChatActivityUtils.h0 raw=false launched=true`；点「视频通话」同样拉起 AVActivity 且带摄像头画面 ✅，日志 `raw=false launched=true`；挂断后正常回到联系人详情页，logcat 无 FATAL。

## 技术栈

| 项 | 版本 / 值 |
|---|---|
| Kotlin | 2.4.21 |
| AGP | 9.4.1 |
| Gradle | 9.7.1（`gradle/wrapper/gradle-wrapper.properties` 用腾讯镜像 `https://mirrors.cloud.tencent.com/gradle/gradle-9.7.1-bin.zip`） |
| JDK | 21（`gradle.properties` 里 `org.gradle.java.home=/home/haper/jdk/jdk-21.0.13.1+2`，系统只有 JRE 25 无 javac） |
| Android SDK | `/home/haper/android-sdk`（`local.properties` 的 `sdk.dir`） |
| compileSdk / targetSdk | 37（`build.gradle.kts` 根 ext：`androidCompileSdkVersion=37`、`androidCompileSdkVersionMinor=2`） |
| minSdk | 26 |
| buildTools | 37.0.0（SDK 只装了 37.2 platform，**不要改成 37.2.0**，会找不到） |
| Compose | BOM 2026.11.01 |
| Miuix | 0.9.5-beta03（`miuix-ui/icons/nav/preference/blur/glass/glass-icons`） |
| MaterialKolor | 6.0.0（`material-kolor-core` + `material-kolor-material3`，**不要用聚合 artifact `material-kolor`，6.0 不再发布**） |
| Xposed | `io.github.libxposed:api:102.0.0`（compileOnly）、`annotation:1.0.0`（compileOnly）、**`service:102.0.0`（必须 implementation，见 DECISIONS 决策 2）** |
| 签名 | `/home/haper/.keys/modernqq-release.jks`，证书 SHA-256 `6eb546daf2edb839e8c9e5b5d539b944278a419598b629faab4904f31ff6c7c3` |

## 目录结构

```
ModernQQ/                                  # 仓库根 = Gradle 根工程
├── app/
│   ├── build.gradle.kts                   # 版本号、签名、R8、dependencies（libxposed 三件套在此）
│   ├── proguard-rules.pro                 # keep xposed.** 与 io.github.libxposed.**
│   └── src/main/
│       ├── AndroidManifest.xml            # xposedmodule / queries(com.tencent.mobileqq) / 两套主题
│       ├── java/io/github/haperwu/modernqq/
│       │   ├── ModernQQApplication.kt     # 独立 App 形态入口
│       │   ├── MainActivity.kt            # 独立 App 形态 Activity（Theme.ModernQQ.Starting）
│       │   ├── xposed/                    # ★ 宿主侧（模块形态）
│       │   ├── data/{model,source,repository}/
│       │   ├── ui/{component,screen,navigation3,theme,viewmodel,util}/
│       │   └── ui/ModernQQRoot.kt         # 导航入口，按 UiMode 分发
│       └── res/                           # strings.xml 429 条 + 9 个分文件、图标 XML
├── docs/
│   ├── QQ适配.md                          # ★ QQ vs TIM 差异表 + 适配策略 + 升级检查清单 + LSPosed 排障
│   ├── CHANGELOG-legacy.md                # 上游 130KB README 存档
│   ├── at-sheet-predictive-back.md
│   └── screenshots/                       # 被 .gitignore 排除（防真实聊天数据泄露）
├── tools/
│   ├── rename_to_modernqq.py              # 上游 → ModernQQ 的批量改名脚本（已跑完，留档）
│   ├── lspd_enable.py                     # 直接改 LSPosed modules_config.db（无管理器 APK 时唯一办法）
│   ├── install_and_enable.sh              # 构建产物 → 安装 → 注册作用域 → 重启
│   └── gen_launcher_text_icon.py          # 图标文字轮廓生成（fonttools + Google Sans Flex）
├── Material3TIM/                          # 上游只读克隆，.gitignore 已排除
├── AGENTS.md / HANDOFF.md / TODO.md / DECISIONS.md / README.md
└── gradle/libs.versions.toml              # 全部依赖版本
```

规模：208 个 `.kt` 文件 / 78,433 行；`res/values/strings.xml` 429 条 `string`。

## 关键文件及作用


### 宿主侧（`app/src/main/java/io/github/haperwu/modernqq/xposed/`）

| 文件 | 行数 | 作用 |
|---|---|---|
| `ModernQQModule.kt` | 194 | libxposed 入口。`onModuleLoaded` 记录进程名（`:66 currentProcessName()` 读 `/proc/self/cmdline` 兜底）；`onPackageReady` 过滤非主进程（`:168-171`）；`logHostVersion`（`:121`）打 `host com.tencent.mobileqq 9.2.55 (12840)` |
| `QqUiHook.kt` | 377 | Activity 生命周期 hook + 登录守卫。`MAIN_ACTIVITY = "com.tencent.mobileqq.activity.SplashActivity"`；`isHostLoggedIn()`（`:48`，读 `peekAppRuntime().getCurrentUid()/getCurrentUin()`）；`onActivityEvent`（`:324`）；未登录时 `scheduleLoginRetry`（1s × 180 次） |
| `UiHost.kt` | 501 | 在宿主 decorView 顶层挂全屏 `ComposeView`，**不清空宿主 content**（避免宿主 NPE）；`ensureHosted` 是全仓唯一挂载点；提供「切回原生 QQ 界面」按钮 |
| `QqBridge.kt` | **22,722** | ★ 宿主反射桥，约 730 个方法。所有数据能力的唯一实现 |
| `QqCompat.kt` | 539 | ★ QQ 版本兼容层（日志前缀 `qqcompat:`）：`recentContacts()` 三级回退、`nativeAvatarService()` 三档回退、`capabilityReport()`、`findClassOrNull()` |
| `HostPaths.kt` | 56 | ★ QQ 路径常量唯一出口：`PACKAGE`、`FILE_PROVIDER` / `FILE_PROVIDER_EXTERNAL` / `FILE_PROVIDER_AUTHORITIES`、`externalDataDir()`、`headCacheDirs()`、`shortVideoDirs()`、`HOST_PREFS="modernqq_host"` |
| `ModuleContext.kt` | 51 | 指向模块 APK 资源的 Context；`getTheme()` 必须 `applyStyle(android.R.style.Theme_DeviceDefault, true)`（空主题会让长按放大镜 `Bitmap.createBitmap(0,0)` 崩） |
| `ModuleResources.kt` | 220 | 模块 APK 资源加载 |
| `HostSettingsPrefs.kt` | 151 | 宿主侧偏好读写（remote prefs `settings`） |
| `HostOwners.kt` | 232 | 宿主对象持有/释放 |

### 数据层

| 文件 | 作用 |
|---|---|
| `data/source/AppDataSources.kt`（628 行） | 15 个接口（`ChatSource` / `MessageSource` / `ContactSource` / `ProfileSource` / `EmojiSource` / `SearchSource` / `GroupFileSource` / `ChatSettingSource` / `FriendManageSource` / `AddFriendSource` / `GroupCreateSource` / `GroupManageSource` / `QrActionSource` / `CallSource` / `NativeUiSource` 等），默认实现全部安全返回 null/false。UI **只**从这里取数 |
| `data/source/LiveEvents.kt` | `messageEvents` / `dataUpdates`，局部刷新，不整页重载 |
| `data/repository/ChatRepository.kt` | 示例数据（`sampleProfile` 的 `name = "Haper"`，会话 `ModernQQ 项目组` 等） |
| `data/repository/ContentRepository.kt` | 收藏 / 文件 / 服务 / 公众号示例数据 |

### UI 层

| 路径 | 作用 |
|---|---|
| `ui/ModernQQRoot.kt`（389 行） | `NavDisplay` 路由注册 + `UiMode` 分发（Material / Miuix 两套） |
| `ui/navigation3/Routes.kt` | 全部 Route 定义（`Main` / `Settings` / `ColorPalette` / `About` / `ChatDetail` / `GroupAssistant` …） |
| `ui/screen/chat/ChatEmojiPanel.kt` | 表情面板。**默认 tab 在 `:343`（M3E）与 `:1121`（Miuix）** |
| `ui/screen/profile/ProfileMaterial.kt` / `ProfileMiuix.kt` | 我的页面入口（编辑资料 → 收藏/文件/钱包/服务 → 设置 → 关于 → 进入原生 QQ） |
| `ui/screen/about/AboutMaterial.kt` / `AboutMiuix.kt` | 关于页（只剩 GitHub 一个外链） |
| `ui/component/material/*`、`ui/component/miuix/*` | 两套组件（`SearchAppBar` / `ExpressiveAlertDialog` / `ExpressiveMenu` / `SuperSearchBar` / `OverlayDialog` 等） |

### 资源与元数据

| 路径 | 作用 |
|---|---|
| `app/src/main/resources/META-INF/xposed/scope.list` | `com.tencent.mobileqq` |
| `app/src/main/resources/META-INF/xposed/java_init.list` | `io.github.haiperwu…` 实为 `io.github.haperwu.modernqq.xposed.ModernQQModule` |
| `app/src/main/resources/META-INF/xposed/module.prop` | `minApiVersion=101` / `targetApiVersion=101` / `staticScope=true`。**注意：`version=0.1.0` / `versionCode=1` 已滞后，见 TODO** |
| `app/src/main/res/drawable/ic_launcher_{foreground,monochrome,splash}.xml` | 图标（两行文字 M3 / QQ，由 `tools/gen_launcher_text_icon.py` 生成） |

## 已完成功能及对应文件

| 功能 | 实现位置 | 状态 |
|---|---|---|
| 模块加载 + 主进程过滤 | `ModernQQModule.kt:168-171`、`QqUiHook.kt` | ✅ 真机验证 |
| 全屏 Compose 接管（不清空宿主） | `UiHost.kt:ensureHosted` | ✅ `uiautomator dump` 见 `ComposeView` 全屏 |
| 登录守卫（未登录不挂载） | `QqUiHook.kt:48 isHostLoggedIn` | ✅ |
| 最近会话列表 | `QqBridge.loadRecentChats():3332` → `QqCompat.recentContacts()` | ✅ 6 条会话，L1 `getRecentContactListSync` 命中 |
| 消息列表 / 发送文本 | `QqBridge`（`registerMsgListenerIfReady():2633` + `IKernelMsgService`） | ✅ 真机可收发 |
| 联系人 | `QqBridge.loadContacts():7514` | ✅ 3 个好友 |
| 自己资料 | `ensureServices():2214` 里 profile/uin 解析 | ✅ `self profile loaded: 2445076301` |
| **头像（单聊/群/联系人/自己）** | `avatarPath():2370`、`avatarCdnPath():2307`、`chatAvatarPath():2577`、`userAvatarPath():2562`、`memberAvatarPath():2610`、`selfAvatarPath():2602` | 🔶 代码完成，日志 `avatars=5 / 4-5 单聊 / 1-1 群`，待目视确认 |
| 群头像下载 | `ensureGroupAvatar():11384`、`scheduleGroupAvatarDownload():11418`（已改用 `nativeAvatarService`） | 🔶 同上 |
| 表情面板（默认「表情」页） | `ChatEmojiPanel.kt:343`、`:1121` | ✅ 代码完成，待目视确认 |
| 两套 UI（M3E + Miuix）同步 | `ui/screen/**/xxxMaterial.kt` + `xxxMiuix.kt` | ✅ 编译通过 |
| 独立 App 形态（示例数据） | `MainActivity.kt` + `data/repository/*` | ✅ 可装可跑，`sampleProfile.name = "Haper"` |
| 签名 release | `app/build.gradle.kts` `signingConfigs.release` + `~/.gradle/gradle.properties` | ✅ 证书已上机 |
| 发版（GitHub + Xposed 仓库） | 见「安装/运行/测试/构建命令」 | ✅ `3-0.1.2` |
| 关于页（仅 GitHub 外链） | `AboutMaterial.kt` / `AboutMiuix.kt` | ✅ Telegram 已移除 |
| 我的页（无「支持开发」） | `ProfileMaterial.kt` / `ProfileMiuix.kt` | ✅ |

## 进行中/未完成功能

1. **头像目视验收**：`a17f162` 已装机，等用户点开「消息 / 群聊 / 联系人 / 我的」。日志已证明 4/5 单聊 + 1/1 群解析成功，但**截图未取到**（设备锁屏，`screencap` 全黑）。
2. **1 个单聊头像缺失**（`c2cAvatars=4/5`）：怀疑是服务号/机器人会话，`peerUin` 为 0 且 `uinForUid()` 映射不到，CDN 兜底拿不到 uin。需要补「按 uid 查 uin 失败时的兜底」（如 `ProfileService` 兜底或跳过）。
3. **群管理部分降级**：`com.tencent.qqnt.troop.h` 是接口且唯一方法 `b(III)V` 与期望回调形状不符 → 踢人/管理员等走不到内核。
4. **仍依赖混淆名的点**：`QqBridge.kt:2948`（`name=="m" && parameterCount==2`）、`:3494`（`name=="o" && parameterCount==5`）。
5. **二级页仍示例数据**：钱包 / 服务 / 标签 / 公众号 / 表情包（「我的收藏」已移除、「我的文件」已接真实数据，见下）。
6. **通知栏消息**未接（已读回执不做）。
7. **Xposed 模块仓库 Description 仍为空** —— 不填就不会出现在 modules.lsposed.org 与 LSPosed 管理器列表（由用户在浏览器手动填 `ModernQQ`）。
8. ~~`module.prop` 版本滞后~~ —— 已在 0.1.2 修正为 `version=0.1.2` / `versionCode=3`，与 `build.gradle.kts` 一致。

## 核心数据结构、接口、API、数据库表

### 桥接调用的 QQ 内核 API（QQ 9.2.55 / 9.3.75 dexdump 实测）

```
mqq.app.MobileQQ.sMobileQQ            → peekAppRuntime()
android.app.AppRuntime.getRuntimeService(IKernelService, "") → KernelServiceImpl
IKernelService.getRecentContactService() → IKernelRecentContactService（CppProxy）
   ├ getRecentContactListSync()             : CompleteRecentContactInfo
   ├ getRecentContactListSyncLimit(int)     : CompleteRecentContactInfo
   ├ getRecentContactInfos(cb)              : void，cb=IKernelRecentGetContactCallback
   │     onResult(int code, String msg, ArrayList<RecentContactInfo>)
   └ （9.2.55 上前两者 errCode=1 "msg service is nullptr"，只有回调那条可用）
IKernelService.getMsgService()       → IKernelMsgService
IKernelService.getBuddyService()     → IKernelBuddyService
IKernelService.getProfileService()   → IKernelProfileService
IKernelService.getAvatarService()    → Lcom/tencent/qqnt/kernel/api/h;   ← 混淆接口，只有两个方法
   ├ getAvatarPath(String uid, AvatarSize size)      : String
   └ getGroupAvatarPath(long groupUin, AvatarSize)   : String
IKernelService.getWrapperSession()   → IQQNTWrapperSession
IQQNTWrapperSession.getAvatarService() → IKernelAvatarService（★真正的原生头像服务）
   ├ getAvatarPath(String, AvatarSize) / getAvatarPathByUin(long, AvatarSize)
   ├ getAvatarPaths(ArrayList, AvatarSize) / getGroupAvatarPath(long, AvatarSize)
   ├ getConfGroupAvatarPath(long) / getGroupPortraitPath(long, int, AvatarSize)
   ├ forceDownloadAvatar(String, AvatarSize, IOperateCallback)
   ├ forceDownloadAvatarByUin(long, AvatarSize, IOperateCallback)
   ├ forceDownloadGroupAvatar(long, AvatarSize, IOperateCallback)
   └ addAvatarListener(IKernelAvatarListener) / removeAvatarListener(long)
com.tencent.qqnt.kernel.nativeinterface.AvatarSize   枚举只有 SMALL / BIG
```

**头像关键语义**：`getAvatarPath*` **只返回已落盘缓存**，从不触发下载；下载必须靠 `forceDownloadAvatar*`。
QQ 原生界面被我们接管后，QQ 自己不再渲染头像 → 缓存永远为空 → 必须自己触发下载或走 CDN。

### 桥接对外接口（`data/source/AppDataSources.kt`，15 个接口 / 105 函数）

适配器实现集中在 `QqBridge.kt` 末尾（约 `:22300` 之后），形如 `override fun loadContacts(): List<ContactItem>? = QqBridge.loadContacts()`。
宿主注册在 `UiHost`。UI 侧只认接口，接口默认实现返回 null/false，所以独立 App 形态不会崩。

### 数据库 / 配置文件

| 路径 | 说明 |
|---|---|
| `/data/adb/lspd/config/modules_config.db` | LSPosed 配置（设备侧）。表：`modules(module_pkg_name, apk_path)`、`modules_state(module_pkg_name, user_id, enabled, scope_request_blocked)`、`scope(module_pkg_name, app_pkg_name, user_id)`、`module_configs`、`app_configs`、`lspd_configs`。`modules` 行由 LSPosed 的 PMS hook 在安装时自动写；`apk_path` **每次重装都变** |
| 宿主共享偏好 `modernqq_host` | 见 `HostPaths.HOST_PREFS` |
| 模块 remote prefs `settings` | 模块自身设置 |

### 头像缓存（本项目新增）

```
/data/data/com.tencent.mobileqq/cache/modernqq_avatar/<md5(url)>.png
```
由 `QqBridge.avatarCdnPath():2307` 写入，URL 规则：
- 单聊 `https://q1.qlogo.cn/g?b=qq&nk=<uin>&s=640`
- 群 `https://p.qlogo.cn/gh/<groupCode>/<groupCode>/640`

## 关键架构决策及原因
详见 `DECISIONS.md`。摘要：

1. **在仓库根做干净 fork，`Material3TIM/` 只读保留** —— 避免改名污染上游，必要时能 diff。
2. **必须 `implementation("io.github.libxposed:service:102.0.0")`** —— 缺它就完全不加载（清单缺 `XposedProvider`）。
3. **头像走 `wrapperSession.getAvatarService()` + CDN 兜底** —— QQ 的 wrapper 没有 `getService()`，且内核只认已落盘缓存。
4. **`QqCompat` 分层回退（L1 公共接口 → L2 签名泛扫 → L3 null）** —— 按混淆名猜（`name=="a"`）在 QQ 上必然踩空。
5. **`HostPaths` 收口所有宿主路径/authorities 常量** —— 换 QQ 版本只改一个文件。
6. **不改协议层，不做自动化点按测试** —— 功能验收由用户点，用 logcat / 截图取证。

## 已知 bug、坑、失败尝试

### 00:26 聊天信息页名字过长自动滚动（跑马灯）

- 现象：聊天信息页头部名字超长时只被截断，不会滚动。
- 修法（两套 UI 同改）：
  - `ui/screen/chat/ChatInfoMaterial.kt` 的 `ChatInfoHeaderMaterial`：名字 `Text` 由
    `overflow = TextOverflow.Ellipsis` 改为 `overflow = TextOverflow.Clip` + `softWrap = false`，
    modifier 前面加 `Modifier.basicMarquee()`（`basicMarquee()` 只在内容溢出时才滚），
    再接原来的 `.clickable(onClick = onNameClick)`。
  - `ui/screen/chat/ChatInfoMiuix.kt` 的 `ChatInfoHeaderMiuix` 同样处理（原本是 19.sp / FontWeight(600)）。
  - 两个文件都补了 `import androidx.compose.foundation.basicMarquee`。
- 真机验收：用被改名成长数字串的群（群号 1136847965，列表里显示 `12345667646464646…`），
  进「聊天信息」连拍 3 帧，Material 与 Miuix 两套的名字都在左右移动（帧间数字位置不同）。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 4s；`:app:assembleRelease` BUILD SUCCESSFUL in 55s。

### 00:18 发布 0.2.1

- 版本：`app/build.gradle.kts:84-85` `versionCode = 6` / `versionName = "0.2.1"`；`module.prop` `version=0.2.1` / `versionCode=6`。
- 构建：`./gradlew :app:assembleRelease --console=plain --rerun-tasks` BUILD SUCCESSFUL in 1m 24s。
  产物 4,315,181 B，sha256 `c5d28e8e1d28da7ea3203aa97e464f5ee8d59a138973d753a186c351e90df671`。
  签名 `CN=HaperWu, OU=ModernQQ, O=ModernQQ, L=Beijing, ST=Beijing, C=CN`，证书 SHA-256 `6eb546daf2edb839e8c9e5b5d539b944278a419598b629faab4904f31ff6c7c3`。
- 提交 `3ce5247`「0.2.1：…」→ tag `6-0.2.1` → push 成功（第一次 push 失败，重试后成功；`git ls-remote origin refs/heads/main` = `3ce5247`）。
- 两仓库 release 均有 `ModernQQ-v0.2.1.apk`，下载复算 sha256 与本地一致：
  - https://github.com/HaperWu/ModernQQ/releases/tag/6-0.2.1
  - https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/6-0.2.1
- 0.2.1 内容：@ 艾特标蓝可点跳资料页；QQ号/电话标蓝 + 复制/呼叫/加通讯录/找人·群；聊天信息页长按改对方头像（本机）并同步到消息·联系人列表与聊天顶栏；点头像全屏预览 + 长按存相册；「QQ频道」「我的关联QQ账号」不再显示「QQ用户(0)」；加号「创建群聊」改走 QQ 原生建群页。

### 17:10 发版 v0.7.0（versionCode 11）

- `app/build.gradle.kts`：`versionCode = 11` / `versionName = "0.7.0"`；`META-INF/xposed/module.prop`：`version=0.7.0` / `versionCode=11`（装机核对 `versionName=0.7.0`、`versionCode=11`）。
- APK：4,363,325 B，sha256 `252e53a6795ec81fffc67553018965c539d33518aa5d88a836a2246cc5b5bd11`。
- 提交 `e6e52ad`，tag `11-0.7.0`；两个仓库都已建 release 并上传 `ModernQQ-v0.7.0.apk`（`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`）。
- 本版内容：面板拖动排序（跟手 + 换位动画）、移除排序提示、面板「名片」（真实 Ark）、面板「红包」（宿主原生发红包页）、位置气泡点击打开 `QQMapActivity`、位置消息显示「📍 地点 / 地址」。

### 17:03 位置气泡点击 → 打开宿主原生地图（QQMapActivity）

- 需求：`点击位置卡片跳转到QQ原生地图`。
- `QPublicFragmentActivity` + `com.tencent.mobileqq.location.ui.LocationShareFragment` / `LocationPickFragment` 实测**必崩**：
  `java.lang.NullPointerException … at com.tencent.mobileqq.location.data.LocationRoom$b.hashCode`
  （两个 Fragment 都依赖实时共享会话 `LocationRoom`，无法展示一条静态位置消息）。
- 改为 `com.tencent.mobileqq.activity.QQMapActivity`：`QqBridge.openNativeLocationView(coords)` 传 `latitude/longitude/lat/lon/title`，
  真机 `openNativeLocationView: lat=22.519842 lng=113.412624` → `topResumedActivity=com.tencent.mobileqq/.activity.QQMapActivity`，
  地图定位到该坐标，FATAL 0。缺点：`QQMapActivity` 是选点页形态（标题「选择位置」+ 右上「发送」），不是纯展示页。
- 坐标传递：解析 `ELEMENT_TYPE_SHARE_LOCATION` 时把 `"lat,lng"` 用 `\u0000` 附在气泡文本尾部；
  `ChatDetailMaterial.kt` 的 `TextBubbleMaterial` 与 `ChatDetailMiuix.kt` 的 `TextBubbleMiuix` 只在显示时取分隔符前半段，
  并在有坐标时给气泡加 `Modifier.clickable` 调 `QqBridge.openNativeLocationView(coords)`。
- 探针全部删除：`locMsgProbe`、`probeAllLocationMessages()`、`probeElementTypeConstants()`、`QqUiHook.hookLocationProbe` 及其 `install()` / `hookActivityResume` 调用。
- 仍开放：我们发出的位置消息在**原生 QQ 里仍显示「[该消息类型暂不支持查看]」**（`ELEMENT_TYPE_SHARE_LOCATION = 28` 是猜的，`MsgElement` 里没有任何元素类型常量）；原生入口其实是「+ → 位置 → ActionSheet」。
### 16:25 移除加号面板的「长按快捷方式可拖动排序」提示

- `ChatAttachPanel.kt` 里四个面板实现（`ChatAttachPanelMaterial`、`ChatAttachPanelMiuix`、`ChatAttachPanelMiuixCardList`、`ChatAttachPanelMiuixGrid`）的提示行/提示卡整块删除，同时删掉私有 `AttachHintMaterial`（`git diff` 纯删除 123 行）。
- `hintVisible` / `onDismissHint` 两个参数仍留在函数签名上（调用方还在传），暂不影响编译；后续要清就把这两参数一起删。
- 真机：Material 面板只剩三排图标（无提示、无关闭按钮），Miuix 面板只剩 3 行胶囊 + `常用/更多` tab，FATAL 0。

### 16:12 加号面板拖动排序：跟手指 + 换位动画

- `AttachOrder.kt` 两处增强：
  - `attachReorder(..., onDragDelta: (Offset) -> Unit = {})`：每次 `onDrag` 先把累计位移回吐给面板（`dragDelta(accum)`），跨格触发 `move()` 后把 `accum` 清零并回吐 `Offset.Zero`；`onDragStart/End/Cancel` 也回吐 `Offset.Zero`。
  - 新增 `@Composable Modifier.attachPlacement(index, columns, cellWidthPx, cellHeightPx)`：记住每项**上一次**的下标，顺序变化时按 `dx = ((old % columns) - (index % columns)) * cellWidthPx`、`dy = ((old / columns) - (index / columns)) * cellHeightPx` 先 `snapTo` 到旧槽位，再用 `spring(StiffnessMediumLow, DampingRatioNoBouncy)` 动画回 `Offset.Zero`，通过 `offset { IntOffset(...) }` 输出 —— 视觉上就是整块滑动换位。
  - `attachReorder` 里的 `attachDrag` 调试日志已删。
- `ChatAttachPanel.kt`：新增 `var dragOffset by remember { mutableStateOf(Offset.Zero) }`，拖动项 modifier 链补 `.zIndex(2f)` + `.offset { IntOffset(dragOffset) }` + `.graphicsLayer { scale 1.06f }` + `.alpha(0.95f)`，非拖动项维持原样；两处网格（Material 4 列、Miuix 2 列）的 item 都加了 `.attachPlacement(index, columns, cellWidthPx, cellHeightPx)`。
- 缺少的 import：`androidx.compose.ui.draw.alpha`、`androidx.compose.ui.graphics.graphicsLayer`、`androidx.compose.ui.zIndex`（`ChatAttachPanel.kt`），`androidx.compose.animation.core.{Animatable,Spring,VectorConverter,spring}` + `androidx.compose.foundation.layout.offset`（`AttachOrder.kt`）。
- 真机：Material 面板长按 → 图标放大 1.06 + 跟手位移，松手后按 spring 滑到新槽位，顺序落盘；`assembleRelease` 约 1m；FATAL 0。
- 已知限制：Miuix 面板外层是玻璃弹层，**横向拖动会被弹层自身的滑动关闭手势抢走**（截图里整块面板跟着右移），纵向拖动正常；后续要么在 Miuix 里禁用该方向 dismiss，要么改成只在纵向判定。

### 16:05 「红包」：打开宿主原生发红包页

- 入口改成真实页面：`ChatAttachAction.RedPacket` → `HostPageSource.openNativeRedPacket(chat.id)` → `QqBridge.openNativeRedPacket(chatId)` → `com.tencent.mobileqq.qwallet.hb.send.impl.SendHbActivity`。
- 关键事实（从 `classes22.dex` 反汇编 `SendHbActivity` 读出来的）：宿主**不是**从 Intent 标量 extra 取参数，而是先把 `extra_info` 当 JSON 解析成 `Map`，再 `Map.get("recv_uin")` / `Map.get("recv_type")`，赋给 `mRecvUin` / `mRecvType`。所以正确写法是：
  `intent.putExtra("extra_info", "{\"recv_uin\":\"<uin>\",\"recv_type\":\"<1|2>\",\"hb_from_type\":\"0\"}")`（同时冗余放一份标量 extra 不影响）。
- `recv_type`：本实现按会话前缀判断——`tim_2_/tim_3_` 视为群（"2"），其它视为单聊（"1"）。群会话打开后是「拼手气 + 红包个数」属正常；单聊分支未在真机上验证。
- 真机：`openNativeRedPacket: chat=tim_2_961114239 uin=961114239 type=2` → `topResumedActivity=…qwallet.hb.send.impl.SendHbActivity`（「发红包」页：拼手气/普通/语音/口令），FATAL 0。
- 探测用的临时 hook（`hookHbProbe`，hook `ContextWrapper.startActivity` 打印红包 Intent 的 extras）已删除。
- 注意：原生 AIO 的加号面板在 QQ 9.2.55 里**没有「红包」项**（两页分别是 语音/视频/位置/文件/收藏/转账/屏幕分享/名片 与 礼物/一起听歌），所以无法「照抄原生入口」，参数是读 dex 得到的。

### 15:52 「分享屏幕」：先拉视频通话，接通后自动开共享

- 结论先行：**QQ 9.2.55 没有「聊天里直接共享屏幕」的入口**。dex 里屏幕共享只存在于通话与频道：
  `com.tencent.av.screenshare.ScreenShareCtrl`（混淆方法 `d(String)/e(Bitmap,RecordParam)/f/g/h/i/j/k/l(…)/m(SessionInfo)/n(long,AVActivity)/p(long)`）与 `com.tencent.mobileqq.guild.*screen*`；`ScreenShareManager` 不存在，`IScreenShareApi`/`IAIOScreenShareApi`/`IAVScreenShareApi` 三个 QRoute 名字都是空的。
- 所以 `ChatAttachAction.ScreenShare` 的实现是：`QqBridge.startScreenShare(chatId)`
  1. 若当前前台已经是 `com.tencent.av.ui.AVActivity`（在通话中）→ 直接 `shareOnAvActivity(activity, uin)`，不重新拨号；
  2. 否则记下 `pendingScreenShareUin` 并 `startCallInternal(chatId, video = true)` 发起视频通话；对端秒接时 `awaitAvActivity(2500L)` 立刻共享；
  3. 否则等 `ensureCallActivityTracker` 的 `onActivityResumed`：一旦 resume 的是 `com.tencent.av.ui.AVActivity` 且 `pendingScreenShareUin != null`，在新线程里 `shareOnAvActivity` 并清空 pending。
- `shareOnAvActivity` 反射调用 `ScreenShareCtrl.n(long, AVActivity)`：**第二个参数必须正好是 `com.tencent.av.ui.AVActivity`**，第一次我们传了刚 resume 的 `com.tencent.av.ui.AVLoadingDialogActivity`，直接
  `IllegalArgumentException: method …ScreenShareCtrl.n argument 2 has type com.tencent.av.ui.AVActivity, got com.tencent.av.ui.AVLoadingDialogActivity`
  —— 这就是为什么中间要 `awaitAvActivity()` 严格比类名、而不是 `startsWith("com.tencent.av.")`。
- 真机：点「分享屏幕」→ `startScreenShare: video call started, 等接通后自动共享 uin=961114239`，通话界面正常拉起，FATAL 0。
- **未验证部分（如实记）**：本机联系人不会接听，`AVActivity` 起不来，所以 `ScreenShareCtrl.n` 真正触发「开始共享屏幕」这一步没有在真机上跑到成功分支；等对端接通的自动共享逻辑只能算「按代码路径合理」。

### 15:35 「位置」能发了：宿主地图选点 → 回传经纬度 → ShareLocationElement

- 入口：`ChatAttachAction.Location` → `QqBridge.openNativeLocationPicker(chatId)`（原先只弹 `feature_coming_soon`）。
  - 先 `uiautomator`/日志探到 QQ 9.2.55 的地图选点页是 **`com.tencent.mobileqq.activity.QQMapActivity`**（`:map` 进程，标题「选择位置」，右上角「发送」）；`IAIOLocationShareApi` 只有 `getLocationShareStatus(a)` / `onClickLocationShare(Context, MsgRecord)`，是**查看**已有位置消息用的，不能发起。
  - 用 `startActivityForResult(intent, REQ_LOCATION_PICKER = 0x5A21)` 拉起，并把「当前要发给哪个会话」记在 `pendingLocationChatId`。
- 结果回传：`QqUiHook` 增加对 `Activity.onActivityResult` 的 hook → `QqBridge.handleLocationPickerResult(requestCode, resultCode, data)`。
  - QQMapActivity 回传的 extras（真机日志）：`latitude`、`longitude`、`summary`（地点名，无名点常是 `Unknown Address`）、`description`（详细地址）、`title`（「位置分享」）、`dianping_id`。
- 发送：`QqBridge.sendLocationMessage(chatId, lat, lng, address, name)` 用 `MsgElement.setShareLocationElement(ShareLocationElement)` + `ELEMENT_TYPE_SHARE_LOCATION = 28` 走 `sendElements`。
  - **`ShareLocationElement` 的真实形状**：构造 `(String, String)`，`getText/getExt` + `setText/setExt`；**第一个构造参数是气泡显示文本，第二个是 ext JSON**（一开始按 `(ext, text)` 传，气泡里直接显示了一坨 JSON，交换后正常）。
  - ext 目前写 `{lat,lng,latitude,longitude,address,name,poi,zoom}`；真机本 App 能正常回读，与其它客户端逐字段兼容性还没验证。
  - `summary` 为空或等于 `Unknown Address` 时改用 `description`，所以无名点也能显示「广东省中山市东区街道齐乐路2号」而不是 `Unknown Address`。
- 解析侧顺带改造：`ELEMENT_TYPE_SHARE_LOCATION` 分支除了 `getText`，还会解析 `getExt` 里的 `name`/`address`，拼成两行并加 `📍 ` 前缀，气泡里读起来像位置消息。
- 真机：`openNativeLocationPicker: chat=tim_2_961114239 peerUin=961114239 via=SplashActivity` →（地图选点 → 发送）→ `handleLocationPickerResult: keys=summary,description,latitude,title,longitude,dianping_id` → `sendElements(tim_2_961114239) result=0`，会话里出现 `📍 广东省中山市东区街道齐乐路2号`，FATAL 0。

### 15:05 加号面板：长按拖动排序（两套 UI） + 「名片」真正能发

- **长按拖动排序**：新增 `ui/screen/chat/AttachOrder.kt`
  - `AttachOrder.load/save`：顺序按枚举名存 SharedPreferences `modernqq_attach_order`，读到未知项忽略、新版本新增的动作自动补到末尾。
  - `rememberAttachOrder()` → `Pair<List<ChatAttachAction>, (Int, Int) -> Unit>`，移动即落盘。
  - `Modifier.attachReorder(index, columns, total, cellWidthPx, cellHeightPx, onDraggingChange, onMove)`（**必须 `@Composable`**，内部用了 `rememberUpdatedState`）：`detectDragGesturesAfterLongPress`，把拖动位移换算成「跨了几格」（水平 ÷ 单格宽、竖直 ÷ 单格高），落到目标下标就调用 move 并清零位移。
  - Material：`ChatAttachPanelMaterial` 改成 `attachOrder.chunked(4)`，外层 `BoxWithConstraints` 用 `cellWidthPx = (constraints.maxWidth - 14.dp*3)/4`、`cellHeightPx = MaterialAttachCellHeight(96.dp)`；拖动中的项 `alpha(0.55f)`。
  - Miuix：`ChatAttachPanelMiuix` 的 `pages` 改成 `attachOrder.chunked(MiuixAttachPageSize=6)`，同样 `BoxWithConstraints`（`columns = 2`、`MiuixAttachCellHeight = 64.dp`）。
  - 两个必踩坑：① `BoxWithConstraints` 的内容是 **BoxScope，不会纵向堆叠**——三排会互相重叠、只看到最后一排，必须在里面再包一层 `Column`；② 网格项必须 `key(action) { … }`（`androidx.compose.runtime.key`），否则列表重排后节点按位置复用，拖动手势在中途被重建，`idx` 一直停在原值、`target` 在 0/1 之间反复跳而不落地。
- **名片**（`User said (m09065): "修复发送名片功能"`）：
  - `AppDataSources` 的聊天接口新增 `fun sendContactCard(chatId, contactUid, name): Boolean = false`；`QqBridge.sendContactCard` 构造 QQ 名片 Ark（`app=com.tencent.structmsg`、`view=news`，`meta.news.jumpUrl = mqqapi://card/show_pslcard?...&uin=<uin>&card_type=person&source=sharecard`），`ELEMENT_TYPE_ARK = 10`，走和文本相同的 `sendElements`。
  - **ArkElement 在 9.2.55 上是不可变对象**：`methods` 只有 `getBytesData/getLinkInfo/getSubElementType`，构造函数只有 `(String bytesData, LinkInfo, Integer)` —— 没有 `setBytesData(byte[])`（会 `NoSuchMethodException`），必须用这个三参构造，`LinkInfo` 传 null、subElementType 传 0。
  - UI：新增 `ui/screen/chat/ContactCardPicker.kt`（Material `AlertDialog` / Miuix `GlassDialog`），按首字母分组显示（`groupBy { letterLabel(contact.letter) }.toSortedMap()`，非 A-Z 归 `#`），每行 `ChatAvatar(name, seed, 36.dp, rememberContactAvatarPath(id, avatarPath))` + 名字，和联系人列表样式一致。
  - 坑：不要在弹层里「先显示 loading 再异步填数据」——Miuix `GlassDialog` 的内容不会随外部 state 刷新，会一直停在「正在读取好友…」。改成**先把好友读出来再 `visible = true`**（`openContactCardPicker()`）。
  - 真机：`sendContactCard: chat=tim_2_961114239 uid=… uin=2909828061` → `sendElements(...) result=0`，会话里出现蓝色「推荐联系人」卡片（title=好友名、desc=`[推荐联系人]<名字>`），FATAL 0。

### 14:05 附件面板：移除「收藏 / 腾讯文档 / 收钱」，新增「转账」

- `ChatAttachPanel.kt` 现在 10 项、三排：`相册 / 拍照 / 语音通话 / 视频通话`、`文件 / 分享屏幕 / 红包 / 转账`、`位置 / 名片`。
  删掉的三项原本都只落到 `Toast(feature_coming_soon)`，**没有功能回退**。
- `strings.xml`：删 `attach_panel_favorites` / `attach_panel_tencent_docs`，`attach_panel_receive_money` 改名 `attach_panel_transfer`「转账」。
- 转账链路：`ChatDetailScreen.onAttachAction` → `AppDataSources.hostPageSource.openNativeTransfer(chat.id)` → `QqBridge.openNativeTransfer(chatId)`。
  - `uid = chatId.substringAfterLast("u_")`，uin 先查新增的 `chatPeerUins[chatId]`（`mapRecentContact` 里 `if (peerUin > 0L) chatPeerUins[chatId] = peerUin` 填充），再回落 `uinForUid(uid)` —— 后者对 `uid=nG02j6ZjCZtlOdY-PlKJGQ` 返回 0，必须靠前者。
  - 宿主接口：`com.tencent.mobileqq.qwallet.transaction.IToPayManager`，实测只有 `sendTopay(AppActivity, ArrayList, QQCustomDialog)` 与 `topay(AppActivity, ArrayList)` 可用。
  - **两条接口在 QQ 9.2.55 上都是「调用成功、无任何 UI」**（`ArrayList<String>` 与 `ArrayList<Long>` 都试过，`topResumedActivity` 始终停在 `SplashActivity`）。所以当前实现是：先尝试 `sendTopay`，然后**落到 `openNativeWallet()`**（实测能打开 `QPublicFragmentActivity` 原生钱包页，用户可在里面发起转账）。
  - 踩坑：`return runCatching { … }.getOrElse { … }` 会让后面的 `return openNativeWallet()` 变成不可达代码，改成 `runCatching { … }.onFailure { … }` 之后钱包兜底才真正执行。
- 真机：面板「更多」页 = 红包 / 名片 / 位置 / 转账；点「转账」→ `openNativeTransfer: sendTopay … attempted` → `openNativeWallet: launched via=SplashActivity` → `topResumedActivity=…QPublicFragmentActivity`（QQ 钱包页），FATAL 0；`assembleRelease` 1m 7s。

### 13:33 发版 v0.6.0（versionCode 10）

- `app/build.gradle.kts`：`versionCode = 10` / `versionName = "0.6.0"`；`META-INF/xposed/module.prop`：`version=0.6.0` / `versionCode=10`（APK 内已核对）。
- 产物 4,351,389 B，sha256 `9490a588ef0c15b81c856f8bda743511753eee4eb3f303af63b4572ea019853f`。
- 本版包含三个修复：用户资料页分组写入（内核真实 categoryId）、消息列表频道标题蓝色井号、通话记录气泡点击回拨。
- 装机复验：`versionName=0.6.0`，冷启动 FATAL 0。

### 13:28 通话记录气泡支持「点击回拨」

- 需求（`User said (m08550): "点击通话记录可以回拨"`）；QQ 原生气泡本来就写着「已取消，点击重拨」，我们之前只画了文字没有点击。
- 做法：新增 `ui/screen/chat/CallRedial.kt` 的 `val LocalCallRedial = staticCompositionLocalOf<((Boolean) -> Unit)?> { null }`（true=语音、false=视频），避免给 `ChatDetailMaterial/Miuix → ChatBubble* → CallBubble*` 层层加参数。
- `ChatDetailScreen.kt` 的 `CompositionLocalProvider` 里加 `LocalCallRedial provides startTimCall`（复用顶部那套：`AppDataSources.callSource.startVoiceCall/startVideoCall(chat.id)`，失败 Toast `chat_call_failed`，独立形态 `chat_call_host_only`）。
- `CallBubbleMaterial`（`ChatDetailMaterial.kt:1853`）在 `Surface` 上加 `Modifier.clickable { redial.invoke(!message.callVideo) }`；`CallBubbleMiuix`（`ChatDetailMiuix.kt`）在 `Row` 的 modifier 链上加同样点击。`redial == null`（独立 App）时不可点。
- 真机：点「已取消，点击重拨」→ 拉起 `com.tencent.av.ui.AVActivity` 通话界面，挂断后聊天页新增一条通话记录（「对方已拒绝」），FATAL 0；`:app:assembleRelease` 1m 3s。

### 13:22 消息列表：频道会话标题后面加蓝色「#」

- 需求（`User said (m08489): "频道的右边加上蓝色井号以区分"`）。
- 做法：`data/model/Chat.kt` 的 `ChatItem` 新增 `val isGuild: Boolean = false`；`QqBridge.mapRecentContact` 里 `isGuild = isGuild`（原来 `isGuild` 是局部变量，现在一并带进模型）。
- 注意：不能再用 `chat.avatarIcon == "guild"` 判断——频道现在有真实头像，`avatarIcon` 会被置为 null。
- UI：`ChatMaterial.kt` / `ChatMiuix.kt` 的标题改成 `Row { Text(name) + if (chat.isGuild) Text("#", color = primary) }`，两套风格都验证过显示蓝色井号。

### 13:16 分组写入验证完成：真实分组可用，虚拟「特别关心」写不进

用临时分组做了完整验证（建组 → 搬人 → 核对 → 删组），结论已修正：

- 建组：`BuddyService.addCategoryV2(String name, byte[], IModifyCategoryCallback)` 可用，回调 `onResult(0, "success", byte[], name, newId)`。
- 搬人：**必须用内核真实 `categoryId`** —— `BuddyService.setBuddyCategory(uid, categoryId, IOperateCallback)`。
  之前失败是因为传了 `9999`（虚拟「特别关心」），内核回 `code=0 success` 但不搬人；
  改成「按分组名在 `buddyCategories` 里查 `getCategoryId()`」后：
  - HaHa → `M3测试分组`(id=1)：`我的好友 3 人 → 2 人`、`M3测试分组 1 人`；
  - HaHa → 我的好友(id=0)：`我的好友` 回到 3 人，`M3测试分组` 归 0。
  分组页、资料页「分组」行、原生 QQ 联系人页三处一致。
- 删组：`BuddyService.delCategory(int id, IOperateCallback)` 可用（回调同样是 `IOperateCallback`，不是 `IModifyCategoryCallback`）。
  本机建出的 3 个临时 `M3测试分组` 已全部删除，好友也移回「我的好友」，账号状态恢复原样。
- 旧版 `FriendListHandler` 通道在 NT 版彻底不可用：`getFriendGroupList(true|true,true)` 都返回 `null`，`moveFriendToGroup` 无从调用 —— 该分支保留仅作兜底，实际永远落到内核路径。
- 因此 UI 侧做了两处收口：`groups.filterNot { it.id == "9999" }`（选择器不提供「特别关心」，避免选了没反应）；`loadFriendGroups()` 每次强制重读内核分组缓存，新建分组立刻可见。
- 构建：`:app:assembleRelease` 1m 10s，FATAL 0。

### 12:52 发版 v0.5.0（versionCode 9）

- `app/build.gradle.kts` → `versionCode = 9` / `versionName = "0.5.0"`；`META-INF/xposed/module.prop` → `version=0.5.0` / `versionCode=9`（APK 内已核对）。
- 产物 4,351,165 B，sha256 `4baa43f25074a721c01e1e800951da49899274fbb3456e768028032b176e472b`。
- 装机复验：`versionName=0.5.0`，冷启动 FATAL 0。
- 本版内容：分组页点击展开 + 成员真实头像 + 进资料页；用户资料页备注合并成一个可点框、分组行可点选分组（写入见 12:47 的说明）；
  号码/QQ 号面板在 Miuix 下走玻璃对话框；「找人/群」跳原生搜索页并预填号码；服务页点格子不再先弹 Toast；频道/关联账号显示真实头像；「我的频道」列表页。

### 12:47 用户资料页：备注合成一框可直接改；「分组」行可点选分组（写回宿主仍不生效）

- 需求：`User said (m08170): "用户资料页内无法修改分组"` + `"修改备注合为一个框"`。
- **备注合一**：删掉独立的「设置/修改备注」条目（`item(key = "remark_action")`），改成点「备注」信息行直接弹编辑框；
  `ContactInfoRowMaterial(icon, label, value, onClick)` / Miuix `ContactInfoCardMiuix(..., canEditRemark, onEditRemark, canEditGroup, onEditGroup)`。
  真机：详情页只剩一行「备注」，点它弹「设置备注 / 请输入备注 / 取消·确认」。
- **分组选择器**：新增 `ui/screen/contacts/ContactGroupPicker.kt`，Material 用 `AlertDialog` + `RadioButton` 列表，Miuix 用 `GlassDialog`，
  当前分组带 ✓；点「分组」行即打开，选中后调 `HostPageSource.setFriendGroup(uid, groupName)`。
- 桥接侧新增：`QqBridge.setFriendGroup(uid, groupName)`：
  1) 先试旧版 `FriendListHandler.moveFriendToGroup(String uin, byte from, byte to)`（搭配 `getFriendGroupList` 拿 name→byte id）；
  2) 失败回落内核 `BuddyService.setBuddyCategory(String uid, int categoryId, IOperateCallback)`（`java.lang.reflect.Proxy` 造回调，`onResult` 打 code/msg）。
- **实测结论（重要）**：QQ 9.2.55 上这条路走不通——
  - 内核 `setBuddyCategory` 回 `code=0 msg=success`，但**我们界面和原生 QQ 联系人页都不变**（`特别关心 0/0`、`我的好友 3/3`）；
  - 旧版 `FriendListHandler.getFriendGroupList(true)` 在 NT 版直接返回 **null**（`legacyGroups 1arg -> null / 2arg -> null`），拿不到 byte 分组 id，
    所以 `moveFriendToGroup` 也调不到（日志 `moveFriendToGroup: target group '特别关心' not in legacy groups {}`）。
  - 补充：本机只有「特别关心（内核 id 9999）」和「我的好友（id 0）」两个分组，9999 是虚拟的「星标」分组，不排除真实分组能生效，但当前无第二个真实分组可验证。
- 现状：UI 与调用链都通了，点选分组会走宿主写入并弹「已移动到该分组 / 移动分组失败」；**能否真正搬人待找到 NT 版可用通道后再验证**。
- 构建：`:app:assembleRelease` 1m 9s，FATAL 0。

### 12:22 号码/QQ 号操作面板在 Miuix 下走玻璃对话框；「找人/群」跳原生搜索并预填

- 需求：`User said (m07878): "QQ号或电话号码标蓝弹出的ui不像miuix"`、`User said (m07878): "找人/群应跳转到原生找人/找群页并预填"`。
- `ui/screen/chat/NumberActionSheet.kt`：按 `LocalUiMode` 分支——
  - Material 保持原来的自绘 `Dialog`（未改动）；
  - Miuix 改用 `GlassDialog(show = true, backdrop = LocalPageBackdrop.current, title = number)` + 四个 `GlassDialogButton`，
    与分组弹层、`ScaleDialog` 同一套 HyperOS 玻璃写法。
- 「找人/群」不再 push 我们自己的 `Route.GlobalSearch`，改调 `hostPageSource.openNativeAddContact(number)`：
  - `AppDataSources.HostPageSource.openNativeAddContact(keyword: String = "")`（签名加 keyword）；
  - `QqBridge.openNativeAddContact(keyword)`：有关键词时先走 `openNativeSearchWithKeyword()` 起
    `com.tencent.mobileqq.search.activity.UniteSearchActivity`（反射静态 Intent 构造器，拿不到就 `keyword`/`key_word`/`extra_key_word` 等 extras 兜底），
    并把关键词暂存到 `pendingSearchKeyword`；失败才回落原来的 `AddContactsActivity`；
  - 预填实现：`QqUiHook.hookSearchPrefill()` 在 `UniteSearchActivity.onResume` 后 300/900/1600ms 三次调用
    `QqBridge.applyPendingSearchKeyword(activity)` → 遍历 decorView 里所有可见 `EditText`（QQ 是 `QuickPinyinEditText`）`setText` + 选中末尾 +
    派发一次 `KEYCODE_ENTER` 触发搜索；3 次后 `clearPendingSearchKeyword()`。
- 实测（真机 1080×2376，QQ 9.2.55）：点号码 → Miuix 玻璃对话框（标题号码 + 复制/呼叫/添加到手机通讯录/找人/群）；
  点「找人/群」→ `openNativeSearch: keyword=18888888888 via=extras` → 搜索页搜索框已填「18888888888」且结果列表已加载（用户/群聊分段）。
- 无效尝试（记录免得再试）：`AddContactsActivity` 试过 `key_word` / `extra_key_word` / `extra_search_keyword` / `search_keyword` / `keyword` /
  `extra_keyword` / `search_key` / `search_word` / `extra_word` 九个 extras 全部不预填；`UniteSearchActivity` 的静态方法里没有「返回 Intent」或「收 Intent」的构造器
  （`searchDiag` 打印为 0），只能起 Activity 后由我们填输入框。
- 构建：`:app:assembleRelease` 1m 9s，FATAL 0。

### 11:40 分组页改成「点击展开 + 点成员进资料页」

- 需求：`User said (m07739): "分组样式应是点击后展开 点击人物跳转到人物资料"`、`User said (m07817): "没有显示头像"`。
- 数据：`TagGroup` 新增 `memberIds: List<String> = emptyList()`（与 `memberNames` 一一对应，值形如 `tim_friend_<uid>`）；
  `QqBridge.loadFriendGroups()` 用同一个 `uids` 列表同时产出名字与 id（之前只给名字，点击无法路由）。
- UI（Material `TagsMaterial.kt` / Miuix `TagsMiuix.kt`）：
  - 分组卡从「名称 + 成员 chip」改为折叠行：名称 / N 人 / 展开箭头（`ExpandLess`/`ExpandMore`），点整行或整卡切换展开态；
  - 展开后一人一行：真实头像（`rememberContactAvatarPath(id, avatarOf(id))`）+ 名字 + `ChevronRight`，点行 `navigator.push(Route.ContactDetail(contactId = id))`；
  - `TagsScreen` 里用 `expandedIds: Set<String>` 记录展开，`LaunchedEffect` 里同时取分组与联系人（`contactsById`），把 `avatarOf = { contactsById[it]?.avatarPath }` 传下去。
- 坑：排查「点了不展开」时先怀疑点击没命中——临时日志证明 `onToggle` 有触发、`memberIds` 也有值，实际是 `input tap` 的 y 坐标落在卡片空白处；
  `TagsMiuix.kt` 里还踩了 `androidx.compose.material3.Icon` 与 `top.yukonga.miuix.kmp.basic.Icon` 同名重载歧义（把 Material 的那个 `import ... as MaterialIcon` 消歧）。
- 真机：分组页初始折叠；点「我的好友」展开 3 个成员且头像为真实头像（埃菲尔铁塔 / 67 小丑 / 夜景头像）；点成员进「用户资料」页；再点标题收起。FATAL 0，构建 55s。

### 11:26 发布 0.4.0（versionCode 8）

- 版本：`app/build.gradle.kts` `versionCode = 8` / `versionName = "0.4.0"`；`META-INF/xposed/module.prop` 同步 `0.4.0` / `8`（APK 内已核对）。
- 产物：4,336,561 B，sha256 `41be666885505b478051ba3aefa00ea7163100bf44d22515af4769b30ea1ffef`；提交 `1cfb9ef`，tag `8-0.4.0`。
- 发布：`HaperWu/ModernQQ` 与 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 均上传 `ModernQQ-v0.4.0.apk`（notes 见 tag 页面）。
- 装机复验：`adb install -r` + LSPosed 路径更新 + 冷启动，桌面图标为 0.4.0，`FATAL EXCEPTION` 计数 0。
- 发版坑复习：`git push origin main --tags` 若 tag 已存在会整条报错，但 main 可能已经推上去了；先 `git ls-remote --tags origin | grep <tag>` 确认再决定是否重推。

### 11:22 「标签」改成 QQ 原生「分组」；弹层在 Miuix 下走玻璃对话框

- 需求（`User said (m07473): "把标签改成qq的分组"`、`User said (m07620): "弹出菜单ui样式应为miuix"`）：
  之前做的是**本地标签**（自建/改名/加人，存在 `modernqq_contact_tags`），用户要的是 QQ 自己的分组。
- 数据源（真机探测确认）：`BuddyService.getBuddyListFromCache("", BuddyListReqType.KNOMAL)` 返回的就是分组，
  元素 `com.tencent.qqnt.kernel.nativeinterface.BuddyListCategory`，可用 getter：
  `getCategoryId():int`、`getCategroyName():String`（内核拼写就是 `Categroy`）、`getBuddyUids():ArrayList<String>`、
  `getCategroyMbCount():int`、`getCategorySortId():int`、`getOnlineCount():int`。本机两组：`特别关心`(id=9999, 0 人)、`我的好友`(id=0, 3 人)。
  `FriendsManager` / `IFriendDataService` 上 group/category 方法数为 0，旧 `EntityManager` 路也已不存在，只有这条能读。
- 桥接：`QqBridge.refreshBuddyCategories(service)` 一次读入 → `buddyCategories` + `categoryNamesByUid`；
  `loadContacts()` 里调用；`loadContactDetail()` 的 `tags = groupNamesForUid(uid)`；
  新增 `loadFriendGroups(): List<TagGroup>?`（成员名 remark 优先、其次 nick）并挂到 `HostPageSource.loadFriendGroups()`。
- UI：`TagsScreen` 重写为「分组」页（只读）——`Dispatchers.IO` 取 `hostPageSource.loadFriendGroups()`，宿主不可用回落示例数据；
  点分组弹出成员列表；删掉新建/重命名/删除/成员勾选；`TagsMaterial/TagsMiuix` 去掉 `onNew` 与「新建标签」卡片；
  `strings.xml` 把 `contacts_tags` / `contact_tags` / `tags_title` 全部改「分组」，`tags_empty`→「暂无分组」、`tags_members_empty`→「该分组暂无好友」；
  删除 `ContactTagEditor.kt`、`ContactTags.kt`，两套详情页去掉 `tagNames`/`onEditTags` 与重复的「分组」chip 卡（资料行本来就显示分组）。
- 弹层样式：分组详情在 Material 用 `AlertDialog`，Miuix 用 miuix-glass `GlassDialog`（`backdrop = LocalPageBackdrop.current`，
  常驻组合 + `show` 控制显隐，按钮用 `GlassDialogButton`），与项目里 `ScaleDialog` 同一套写法。
- 真机：分组页「特别关心 0 人 / 我的好友 3 人」+ 成员 chip；点开是 HyperOS 玻璃对话框（标题 + 「3 人」+ 成员名 + 完成）；
  联系人页第 3 个快捷入口文字为「分组」；详情页只剩资料行「分组 我的好友」。FATAL 0，构建 56s。

### 11:02 修复：服务页点任意服务都会弹 Toast

- 根因：`ServicesMaterial.kt` / `ServicesMiuix.kt` 里各有一个包装函数
  ```kotlin
  val showComingSoon: (ServiceEntry) -> Unit = { entry ->
      Toast.makeText(context, comingSoon, Toast.LENGTH_SHORT).show()   // 先弹「该功能将在后续版本实现」
      onOpenService(entry)                                            // 再真正打开
  }
  ```
  分组网格传的是 `onClick = showComingSoon`，所以页面上**所有格子**点下去都会先闪一个 toast，
  即使原生页能正常打开（之前只看了 `topResumedActivity`，没注意 toast，漏掉了）。
- 修法：删掉两个文件里的 `showComingSoon` 包装（连同 `context` / `comingSoon` 变量），分组网格直接 `onClick = onOpenService`。
- 顺带把打开失败的兜底文案从 `feature_coming_soon`（「该功能将在后续版本实现」）换成新字符串
  `services_open_failed`「无法打开该服务」，只在宿主真的拉不起来时才出现。
- 真机：Material 点「腾讯文档」→ `openNativeService: icon=doc url=https://docs.qq.com/`，`topResumedActivity=…QQBrowserActivity`，无 toast；
  Miuix 点「QQ 钱包」→ `openNativeWallet: launched via=SplashActivity`，`topResumedActivity=…QPublicFragmentActivity`，无 toast。FATAL 0。
- 构建：`:app:assembleRelease` BUILD SUCCESSFUL in 1m 0s。

### 10:57 用户资料页的「标签」改成可编辑（本地标签，与标签页互通）

- 现象：`ContactDetailMaterial/Miuix` 里标签 chip 的 `onClick = showComingSoon`，且 `QqBridge` 构造 `ContactDetail` 时写死 `tags = emptyList()`，
  所以资料页永远「未设置」且点不动。
- 实现：
  - 新增 `ui/screen/contacts/ContactTagEditor.kt` 的 `TagEditorDialog(contactKey, contactName, tags, onDismiss)`：
    列出全部本地标签 + `Checkbox`，勾选即 `ContactTags.setMembers(...)`；底部「新建标签」→ 输入名 → `ContactTags.create()` 并自动把当前联系人加进去；「完成」关闭。
  - `ContactDetailScreen` 里 `ContactTags.ensureLoaded(context)` + `collectAsState()`，按 `pageDetail.contact.id` 过滤出本联系人的标签名
    （成员 key 与标签页一致，都是 `ContactItem.id`），传 `tagNames = myTagNames`、`onEditTags = { showTagEditor = true }` 给两套 UI。
  - 两套 UI 新增参数 `tagNames: List<String> = emptyList()` / `onEditTags: () -> Unit = {}`；
    Material 把标签卡 `TonalCard` 加 `clickable { onEditTags() }`，Miuix 的 `ContactTagsCardMiuix` 的 `Card` 同样加 `clickable`，这样**没有标签时也能点开编辑器**。
- 真机验证：HaHa 资料页显示 `college` chip → 点开对话框取消勾选 → 卡片变「未设置」→ 标签页里 `college` 从 2 人变 1 人；
  再从资料页「新建标签」输入 `classmate` → 保存 → 资料页出现 `classmate` chip，标签页显示 `classmate 1 人（HaHa）`。FATAL 0。
- 构建：`:app:assembleRelease` BUILD SUCCESSFUL in 1m 0s。
- 已知小瑕疵：编辑标签的对话框用的是 Material `AlertDialog`，Miuix 风格下外观偏 Material（功能一致）。

### 10:48 「频道」换成宿主真实头像；「我的关联QQ账号」按已绑定子账号取头像

- 频道头像链路（已生效）：`IGPSService.getGuildAvatarUrl(guildId, 100)` → `https://groupprohead.gtimg.cn/<guildId>/100?t=…`
  → `QqBridge.guildAvatarFile(guildId, blocking)` 下载到 `cacheDir/m3tim_richmedia/guild_<guildId>.<ext>` 并记在 `guildAvatarPaths`。
  - 消息列表行：`mapRecentContact` 里 `isGuild` 分支走 `blocking = false`（先返回 null，后台下载完成后 `refreshChatsSoon()` 回填）。
  - 「我的频道」页：`loadJoinedGuilds()` 里 `blocking = true` 同步下载后填进 `GuildItem.avatarUrl`；
    `MyGuildsScreen` 的 `LaunchedEffect` 用 `withContext(Dispatchers.IO)` 包住，避免主线程 IO。
  - 真机：日志 `guild avatar cached: 580418224080898225 -> 10772B`；消息列表「腾讯QQ频道」与「我的频道」页都显示企鹅头像，FATAL 0。
- 「我的关联QQ账号」：`QqBridge.associatedAccountAvatarPath()` 用 `ISubAccountApi.getAllSubAccountInfo()` 取第一个子账号的 uin
  （反射试 `getSubUin` / `getUin` / `getSubuin`，再退回遍历字段里的 Number），命中就 `kernelAvatarPathByUin(uin)`。
  - 本机实测 `getAllSubAccountInfo()` 返回 **0 条**（这个号没绑关联账号，QQ 自己那一行也是图标），所以列表仍显示链接图标；
    绑了账号后会自动换成真实头像。
- `avatarIcon` 兜底逻辑改为 `avatarPath != null -> null`，有真图就不再用内置图标。
- 临时诊断 `diagnoseAvatarApis2()` / `diagnoseAvatarPayload()`（`avatarDiag` 日志）已删除。
- 构建：`:app:assembleRelease` BUILD SUCCESSFUL in 1m 8s；`logcat | grep -c "FATAL EXCEPTION"` = 0。

### 10:27 「新的朋友」补完：添加好友走宿主原生页 + 点申请看资料

- 现状核查：列表本身早就接的是宿主真实数据（`QqBridge.loadFriendRequests()`：注册 BuddyListener →
  `getBuddyReq` → 等 `onBuddyReqChange` → `cachedBuddyReqs`，再并入「过滤通知」`OidbSvc.0xd69`）。
  本机实测日志 `normal=0 filtered=0 total=0 gotCallback=true reqCode=0 reqMsg=success listener=true ms=1211`
  —— 回调成功、列表为空，说明这个号确实没有待处理申请，页面显示「暂无新的朋友」是正确结果。
- 真正的缺口是两处交互：
  1. 「添加好友」卡片原来是 `showComingSoon`（Toast「该功能将在后续版本实现」）→ 改成
     `AppDataSources.hostPageSource?.openNativeAddContact()`，失败才 `navigator.push(Route.AddFriend)`。
     两套 UI 各加 `onAddFriend: () -> Unit` 参数（`NewFriendsMaterial` / `NewFriendsMiuix`）。
  2. 申请行原来点了没反应 → 加 `onClickRequest`：push `Route.ContactDetail(contactId = "", uid = request.uid, uin = request.uin)`。
     Material 的 `NewFriendIncomingItemMaterial` / `NewFriendOutgoingItemMaterial` 加 `onClick` 并传给 `SegmentedListItem(onClick=…)`；
     Miuix 的 `NewFriendIncomingRowMiuix` 加 `onClick` + `Modifier.clickable`。
- 真机：新的朋友 → 点「添加好友」→ 原生找人/找群页
  （`topResumedActivity=.activity.contact.addcontact.AddContactsActivity`，日志 `openNativeAddContact: launched via=SplashActivity`），返回后页面正常，FATAL 0。
- 构建：`:app:assembleRelease` BUILD SUCCESSFUL in 58s。
- 未验证：接受/拒绝（`approveFriendRequest` 走旧版 structmsg 通道）需要真实待处理申请才能跑，当前账号没有申请。

### 10:22 联系人「频道」改成「我加入的频道」列表页

- 需求纠正（`User said (m06932): "联系人的频道功能是查看我加入的频道"`）：原来点「频道」是切到 QQ 主框架的频道 tab（推荐流），不是自己加入的频道。
- 数据源（反射探测得到，`guildListDiag`）：`com.tencent.mobileqq.guild.util.bf.f()` → `IGPSService`
  （实现类 `com.tencent.mobileqq.qqguildsdk.api.impl.GPSServiceImpl`）有
  `getGuildList(): List`、`getSortedGuildList()`、`getTopGuildList()`、`getGroupGuildList()`。
  取 `getGuildList()`，元素是 `com.tencent.mobileqq.qqguildsdk.data.GProGuildInfo`：
  `getGuildID(): String`、`getGuildName(): String`；成员数取 `getMemberNum()`，取不到再进
  `getGuild` / `getInnerGuildInfo` 嵌套对象里取。
- 坑：`getMemberMaxNum()` 是**人数上限**（5000000 / 150000），不是当前成员数，误用会显示「5000000 位成员」。
- 代码：`QqBridge.loadJoinedGuilds()` 返回 `List<GuildItem>`（`data/model/Content.kt` 新增
  `GuildItem(id, name, memberCount, avatarUrl)`）；`HostPageSource.loadJoinedGuilds()`；
  新页面 `ui/screen/contacts/MyGuildsScreen.kt`（Material `ExpressiveScaffold` + `TonalCard`，
  Miuix `HyperTopAppBar` + `groupedCardItems`），空态/加载态文案 `guild_*`；点击行 → `openNativeGuild(guild.id)`。
- `ContactsPager.onOpenGuild` 改为：先 `loadJoinedGuilds()`，有数据 push `Route.MyGuilds`；
  拿不到才回落「切原生 UI + `gotoGuildTab`」老行为。
- 真机：联系人 → 频道 → 「我的频道」列出 **腾讯QQ频道 / 2354 位成员**（与原生页一致）；点进去是原生频道页
  （`TopResumedActivity=.guild.base.QPublicFragmentActivityForMainWebActivity`），FATAL 0。
- 构建：`:app:assembleRelease` BUILD SUCCESSFUL in 1m6s。

### 10:05 标签功能做成可用的本地功能（新建 / 加成员 / 重命名 / 删除）

- 先说调研结论：**QQ 9.2.55 原生联系人页没有「标签」**——原生分段只有
  `分组 / 好友 / 群聊 / 频道 / 机器人 / 设备`。内核 `IBuddyService` 也只暴露
  `addCategoryV2(String, byte[], IModifyCategoryCallback)`、`delCategory(int, IOperateCallback)`、
  `setBuddyCategory(String, int, IOperateCallback)` 这些写接口，没有可读的标签列表；
  `FriendsManager`（52 个方法）、`IFriendDataService`（3 个方法）里也没有 tag/category 读取口子。
  所以标签做成本地功能，成员仍用宿主真实联系人。
- 新增 `app/src/main/java/io/github/haperwu/modernqq/data/repository/ContactTags.kt`：
  prefs `modernqq_contact_tags`，一行一个标签 `id \t name \t id1,id2`（名字里可能有空格，所以用 tab 分隔）；
  `flow: StateFlow<List<Tag>>` + `ensureLoaded/create/rename/delete/setMembers`。
- `TagsScreen.kt` 变成状态宿主：`ContactTags.flow` → `TagGroup(id, name, memberNames)`（成员名从
  `AppDataSources.contactSource?.loadContacts()` 里按 id 查，独立形态回落 `ChatRepository.contacts`）；
  新建/重命名共用一个 `TagNameDialog`，删除走二次确认，点标签卡片弹 `TagMemberPickerDialog`（真实联系人多选）。
- 两套 UI 加参数 `TagsMaterial(tags, onBack, onNew, onTagClick, onTagLongClick)` /
  `TagsMiuix(同上)`；卡片从「点了弹即将实现」改成 `onClick = onTagClick`，
  长按用 `combinedClickable`（Material）与 `combinedClickable`（Miuix `TagSegmentMiuix`）打开重命名/删除。
- 字符串：`tags_rename / tags_delete / tags_delete_confirm / tags_name_hint / tags_save / tags_members_title / tags_members_empty`。
- 真机：新建「college」→ 点卡片勾选 HaHa、Haper → 保存后卡片显示「2 人」+ 两个头像 chip；
  长按弹「重命名标签 / 删除标签 / 保存」；force-stop + 重装后标签仍在（证明落盘），`FATAL EXCEPTION` 0。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 57s；`:app:assembleRelease` BUILD SUCCESSFUL in 1m19s。
- 已清理调研期的临时诊断（`diagnoseTagApis` / `loadTags` 桩），不留在代码里。

### 02:09 联系人页「公众号」快捷入口改成「频道」并接宿主原生

- 快捷入口第 4 项由 `contacts_official`（公众号 → `Route.OfficialAccounts`）改为 `contacts_guild`（频道）。
  `ContactsMaterial.kt` / `ContactsMiuix.kt` 的 `ContactQuickEntry*` 新增 `hostPage: Boolean`，
  为 true 时点击不走 `navigator.push(route)`，而是调 `onOpenGuild()`；图标 Material 用 `Icons.Filled.Forum`、Miuix 沿用 `MiuixIcons.Promotions`。
- 新增 `HostPageSource.openNativeGuildHome()` + `QqBridge.openNativeGuildHome()`：
  实测 `IGuildMainFrameApi` 上可用的是 **`gotoGuildTab(Context, int tabIndex, Bundle)`**，直接切主框架到「频道」tab；
  QQ 底部 tab 顺序是 `0 消息 / 1 频道 / 2 联系人 / 3 动态`。失败才退回已知频道 `580418224080898225` 的会话页。
  （`newGuildMainFrame(FrameFragment)` 拿不到 `FrameFragment`；`getGuildMainFrameClass()` 返回的是
  `GuildFragmentDelegateFrame`，不是 Activity，起不了 Intent —— 这两条都验证过走不通。）
- 关键坑：频道主界面就是 QQ 主框架的 tab，**我们自己的 Compose 覆盖层不摘掉就看不到切换**。
  所以 `ContactsPager.onOpenGuild` 里先 `AppDataSources.nativeUiSource?.switchToNativeUi()`（与「我的 → 进入原生 QQ 页面」同一条路径），
  再调 `openNativeGuildHome()`。
- 真机：Material 与 Miuix 两套联系人页都点「频道」→ 日志 `switched to native QQ ui on SplashActivity` +
  `openNativeGuildHome: gotoGuildTab(1) -> ok`，界面停在原生「频道」tab（底栏频道高亮、推荐流正常），FATAL 0。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 8s；`:app:assembleRelease` BUILD SUCCESSFUL in 52s。
- 备注：`Route.OfficialAccounts` 页面代码仍在，只是不再有入口。

### 01:53 「原生界面里会话页按返回直接回桌面」——当前构建已复现不出来（回归关闭）

- 复测方法（干净冷启动，每次都 `am force-stop` → `am start`）：
  1. 我的 → 进入原生 QQ 页面（`switched to native QQ ui on SplashActivity`）；
  2. 点会话进聊天（好友 HaHa / 群 PenOSCrack 交流群都试过）；
  3. `input keyevent KEYCODE_BACK`。
- 结果：连续 5 次（好友 ×3、群 ×1、冷启动 ×1）返回后 `topResumedActivity` 都是
  `com.tencent.mobileqq/.activity.SplashActivity t238/239/240`，截图落在原生消息列表，**没有再退到 launcher**。
  我们自己的 Compose 界面里「聊天页返回 → 列表」也依旧正常。
- 期间试过的手段：加一个 `Activity.finish()` 诊断 hook 抓 `SplashActivity` 的 finish 调用栈 —— 返回时**根本没有触发 finish()**；
  去掉该诊断 hook 重新打包复测，行为不变 → 结论是**当前代码路径本身就不会 finish 了**，
  不是诊断 hook 掩盖了问题。
- 与之前失败版本的差别：`UiHost.kt` 已回退到 `HEAD`（decor 上挂全套 owner、切原生只 `GONE`），
  0.3.0 期间又改过 `ContactsPager` / `ServicesScreen` 等，均不涉及返回链路；
  因此**无法归因到某一个具体改动**，只能说当前构建不复现。
- 已清理：`QqUiHook.kt` 里 `backDiag: AppActivity.onBackPressed …`、`backDiag: doOnKeyDown passthrough …` 两条临时日志已删除；
  保留 `HostOwners.platformBackInvoked()` 的 `if (UiHost.isNativeUiMode()) { platformBackInProgress = false; return }` 守卫
  （原生界面里不再走我们「退到后台」的兜底）。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 8s；`:app:assembleRelease` BUILD SUCCESSFUL in 51s；
  装机后 `logcat | grep -c "FATAL EXCEPTION"` = 0。
- 若后续再复现，下一步直接 hook `MainFragment` / `SplashActivity.doOnBackPressed` 打点，并对比 stock（LSPosed 里 `enabled=0`）。

### 01:45 我的 → 服务：12 个格子全部接宿主原生页面

- 之前「服务」页是 `ContentRepository.serviceGroups` 的示例数据，点格子只弹「该功能将在后续版本实现」。
- 改法：
  - `AppDataSources.HostPageSource` 新增 `openNativeService(icon: String): Boolean = false`。
  - `QqBridge.openNativeService(icon)`：`wallet` 直接走已有的 `openNativeWallet()`（`QPublicFragmentActivity` + `QWalletHomeFragment`）；
    其余走 QQ 自己的内嵌浏览器 `com.tencent.mobileqq.activity.QQBrowserActivity` + `putExtra("url", …)`，仍在 QQ 原生界面里、带 QQ 登录态。
    URL 表：`vip`→vip.qq.com、`game`→game.qq.com、`mail`→mail.qq.com、`recharge`→chong.qq.com、`movie`→maoyan.com、
    `travel`→touch.qunar.com、`bill`→pay.qq.com、`doc`→docs.qq.com、`meeting`→meeting.tencent.com、`cloud`→weiyun.com、`more`→kf.qq.com（腾讯客服）。
  - `ServicesScreen.kt` 新增 `onOpenService`：`hostPageSource?.openNativeService(entry.icon)`，失败才 Toast；
    `ServicesMaterial/Miuix` 的 `ServicesGroup*`/`ServiceCell*` 的 `onClick` 从 `() -> Unit` 改成 `(ServiceEntry) -> Unit`。
- 真机逐条验过（`logcat | grep openNativeService`）：钱包→原生 QQ 钱包；会员中心→SVIP 页；游戏中心→腾讯游戏；QQ邮箱→收件箱；
  充值中心→腾讯手机充值；电影演出→猫眼；出行服务→去哪儿；生活缴费→腾讯充值；腾讯文档→docs；腾讯会议；微云；更多服务→腾讯客服。
- 踩坑：`life.qq.com` 已被腾讯回收（现在跳一个游戏官网）、`ti.qq.com` 是 nginx 默认页、`mqq.qq.com` 直接「无法打开网页」——都已换掉。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 9s；`:app:assembleRelease` BUILD SUCCESSFUL in 55s；装机后 Miuix / Material 两种风格点格子都能拉起原生页，FATAL 0。
- 未发版：本轮改动尚未 commit / push（0.3.0 已发过，等下次一起）。

### 01:34 发布 0.3.0 + 联系人页右上角改走宿主原生「找人 / 找群」

- 版本：`app/build.gradle.kts:84-85` `versionCode = 7` / `versionName = "0.3.0"`；`module.prop` `version=0.3.0` / `versionCode=7`（APK 内已核对）。
- 联系人页右上角图标（`ContactsMaterial.kt` / `ContactsMiuix.kt`）原来只弹「该功能将在后续版本实现」，现在：
  - `ContactsPager.kt` 新增 `onAddContact`：先 `AppDataSources.hostPageSource?.openNativeAddContact()`，拉不起来才 `navigator.push(Route.AddFriend)`（我们自己的加好友/群搜索页）。
  - `AppDataSources.HostPageSource` 新增 `openNativeAddContact(): Boolean = false`。
  - `QqBridge.openNativeAddContact()`：`Intent` → `com.tencent.mobileqq.activity.contact.addcontact.AddContactsActivity`，优先 `lastResumedActivity`，退回 `appContext + FLAG_ACTIVITY_NEW_TASK`；`QqHostPageSource` 转接。
  - 真机：点右上角图标 → `topResumedActivity=com.tencent.mobileqq/.activity.contact.addcontact.AddContactsActivity`，原生「找人 / 找群」页（分段切换 + QQ号/QID/手机号/群 搜索框）正常，日志 `openNativeAddContact: launched via=SplashActivity`。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 36s；`:app:assembleRelease --console=plain` BUILD SUCCESSFUL in 1m 35s。
- 产物：4,318,229 B，sha256 `9c72ed5bf5e0cbe577951da0f7306a5969d0088894eafc9c97323e4797d78604`，签名同前（证书 SHA-256 `6eb546da…c7c3`）。
- 提交 `b3ed2d7` → tag `7-0.3.0` → push（`git ls-remote origin refs/heads/main` = `b3ed2d7`）。
- 两仓库 release 已上传 `ModernQQ-v0.3.0.apk`：
  - https://github.com/HaperWu/ModernQQ/releases/tag/7-0.3.0
  - https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/7-0.3.0

### 01:22 「腾讯QQ频道」「我的关联QQ账号」图标恢复

- 这两行是伪会话，宿主不给头像文件，之前 `ChatAvatar` 只能画首字（「频」「我」）。
- 改法（3 处，两套 UI 共用）：
  - `ui/component/ChatAvatar.kt`：新增 `avatarIcon: String? = null` 参数，没有真实头像时按值画内置图标
    （`"guild"` → `Icons.Filled.Forum`，`"associated"` → `Icons.Filled.Link`），都取不到才回落首字。
  - `data/model/Chat.kt`：`ChatItem` 新增 `avatarIcon: String? = null`。
  - `xposed/QqBridge.kt` 的 `mapRecentContact`：`avatarIcon = when { isGuild -> "guild"; isAssociatedAccount -> "associated"; else -> null }`；
    `ui/screen/chat/ChatMaterial.kt` / `ChatMiuix.kt` 的列表行把 `chat.avatarIcon` 透传给 `ChatAvatar`。
- 真机：Material 与 Miuix 两套消息列表里「腾讯QQ频道」显示频道图标、「我的关联QQ账号」显示链接图标；其余行头像不受影响，FATAL 0。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 24s；`:app:assembleRelease` BUILD SUCCESSFUL in 1m 25s。

### 01:16 「原生界面里会话页按返回直接回桌面」——已定位但**未修好**

- 现象：进原生 QQ → 打开任意会话 → 按返回 → 直接看到桌面（整任务消失），而不是回到原生消息列表。
- **stock 对照**：把本模块在 LSPosed 里 `enabled=0`，同样操作停在 `SplashActivity`（正常回列表）→ 确认是本模块注入导致的回归。
- 硬事实（临时日志 `backDiag`）：返回时只有 `backDiag: doOnKeyDown passthrough native=true result=true finishing=false`，
  `AppActivity.onBackPressed` 一次没走到；紧接着 `dumpsys activity activities` 里 QQ 的 Task/Activity 全部消失 ——
  是 **`SplashActivity` 被真正 finish**，不是 `moveTaskToBack`。
- 原生会话页不是独立 Activity：`SplashActivity tNNN sz=1` 里只有一个 Activity，会话是它内部的 Fragment 页面。
- 已排除的假设（都在真机装过）：
  1. `platformBackInvoked` 里改调 `activity.onBackPressed()` → 走 `SplashActivity.doOnBackPressed` → `finish()`（更糟）。
  2. 合成 `dispatchKeyEvent(ACTION_DOWN/UP, KEYCODE_BACK)` → 仍回桌面。
  3. 切原生时 `unregisterPredictiveBack(activity)` → 日志确认已注销，仍回桌面。
  4. owner 拆分：生命周期类留 decorView、`OnBackPressedDispatcherOwner` + `NavigationEventDispatcherOwner` 只挂我们自己的 ComposeView → 仍回桌面。
  5. 切原生时把 ComposeView 从 decor `removeView`（不只 `GONE`）→ 仍回桌面。
  6. **不能**把 lifecycle owner 从 decor 摘掉：QQ 自己的视图（`o0.onAttachedToWindow`）会抛
     `IllegalStateException: ViewTreeLifecycleOwner not found from DecorView … [SplashActivity]`，宿主首帧崩。
- 当前状态：`UiHost.kt` 已 `git checkout HEAD --` 回退到实验前版本（decor 上挂全套 owner、切原生只 `GONE`）；
  保留 `HostOwners.platformBackInvoked()` 里「native 模式不 `moveTaskToBack`」的守卫，
  以及 `QqUiHook.kt` 的 `backDiag` 诊断日志（临时，修好后要删）。
- 下一步方向：hook `SplashActivity.doOnBackPressed` 与 `MainFragment` 的返回处理打点，看 QQ 为什么认为自己在根页面；
  或检查我们注销 `OnBackInvokedCallback` 是否把 QQ 自己的回调一起弄丢（Android 13+ 的 `OnBackInvokedDispatcher` 是 LIFO 栈）。

### 00:42 频道显示真名 + 「频道」「我的关联QQ账号」点击进宿主原页面

- 频道真名：内核里没有频道资料（`KernelServiceImpl` 只有 `getGuildMsgService`，那里面全是消息方法）。
  改走 QQ 侧 `com.tencent.mobileqq.guild.util.bf.f()` → `IGPSService.getGuildInfo(String)` → `IGProGuildInfo.getGuildName()`，
  失败再退回原来的 `getGuildService().getGuildInfoFromCache(long)`。真机现在显示「腾讯QQ频道」。
- 点击行为：`ChatPager.onOpenChat` 按 `chatId` 分流（这两种不是普通聊天）：
  - `tim_16_<guildId>` → `QqBridge.openNativeGuild(guildId)`：
    `QRoute.api(IGuildMainFrameApi).gotoConversationGuild(Context, JumpGuildParam(guildId, ""))`。
    **注意** `gotoGuild(Context, BaseGuildShareParam)` 用不了——`BaseGuildShareParam` 没有无参构造。
  - `tim_131_9992` → `QqBridge.openNativeAssociatedAccounts()`：
    `Intent` 指到 `com.tencent.mobileqq.activity.AssociatedAccountActivity`。
  - 两者失败才回退 `navigator.push(Route.ChatDetail(chatId))`。
- 真机：点频道行 → `QPublicFragmentActivityForMainWebActivity` 打开「腾讯QQ频道」页（2339 成员、帖子流）；
  点「我的关联QQ账号」→ `AssociatedAccountActivity`「我的关联QQ账号」页（含「添加关联QQ账号」）。无 FATAL。
- 踩坑：`uiautomator` 里这两行的坐标常被底部悬浮 Tab 条盖住，点击要点在 Tab 条右侧（x≈1000）才命中行。

### 00:07 「QQ频道」「我的关联QQ账号」不再显示成「QQ用户(0)」

- 现象：会话列表里 QQ 频道会话显示「QQ用户(0)」。
- 根因：`QqBridge.mapRecentContact` 的标题兜底是 `"QQ用户($peerUin)"`，而这几类伪会话 `peerUin` 恒为 0。
- 真机取证（临时 `recentDebug:` 日志抓到两个零 uin 会话）：
  - `chatType=16 peerUid=580418224080898225` → QQ 频道（guild）
  - `chatType=131 peerUid=9992` → 「我的关联QQ账号」（宿主这几个版本不再给 `peerName`）
- 修法（`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`）：
  - 新增 `associatedAccountUid = 9992L`（与既有 `troopAssistantUin = 9994L` 同风格）；
    `isAssociatedAccount = chatType == 131 && (peerUid == "9992" || peerUin == 9992L)` → 标题「我的关联QQ账号」。
  - `isGuild = chatType == 16` → 标题走 `guildNameOf(peerUid) ?: "频道"`；`guildNameOf` 用
    `kernelService.getGuildService().getGuildInfoFromCache(longGuildId).getGuildName()`。
  - 兜底不再是 `QQ用户($peerUin)`：改为 `if (peerUin > 0L) "QQ用户($peerUin)" else "会话"`。
- 真机：频道行显示「频道」（`guildNameOf` 目前返回 null，即内核缓存里还没这个频道的信息），
  「我的关联QQ账号」行恢复正常；无 FATAL。
- 待办：频道行想显示真实频道名，需要等 `GProGuild` 进缓存（`guildNameOf` 目前是同步取缓存）。

### 23:57 「加号 → 创建群聊」改走宿主原生建群页（修「群创建失败」）

- 现象：+ 菜单「创建群聊」选人后确认 → Toast「群创建失败」。
- 排查过程与结论：
  1. `createGroupByBean` 的回调签名写错了：`com.tencent.qqnt.troop.b` 只有
     `onResult(int code, String groupCode, String groupName, boolean success)`，
     我们原先只拦 `m.name == "a"`，所以永远收不到回调 → 15 s 超时。已改对。
  2. 改对后两条路都回 `code=1006`（100 ms 内，说明是**本地/参数**校验）：把 `classify` 从 10010 改 0 无效；
     把邀请成员从请求里去掉后变成 `code=2 抱歉，服务器忙`（说明已经发到服务端、被服务端拒）。
  3. 用 QQ 原生建群页抓到了「成功请求」的真实参数：
     `gSize:1, gOption:2, class:10010, type:1, inviteMembers:[自己+选中的人]`，
     返回 `errCode:0, groupCode=1136847965`。把我们的 `TroopCreateInfo` 按这个原样对齐
     （`groupOption=2`、`classify=10010`、`inviteMembers` 含自己、`troopSize=1`、群名留空）后，
     服务端**仍然**回 `code=2 抱歉，服务器忙`。
  4. 判断：原生页面在发请求前会先走 `ITroopCreateInfoService.refreshCreateInfo` 拉服务端建群配置
     （`createFlag`/`appId` 等），自研请求拿不到这些值，所以服务端不认。
- 定案：UI 侧「+ → 创建群聊」改为**直接拉起宿主原生建群页**
  `QRoute.api(ITroopCreatePage).launchCreatePage(Activity)`（实现在 `QqBridge.openNativeCreateGroup()`，
  接进 `AppDataSources.HostPageSource`，`ChatPager.kt` 的 `onCreateGroup` 优先用它，独立 App 形态才回退自研选人页）。
  自研 `QqBridge.createGroup` 保留但只作为无宿主时的兜底，函数注释已写清「两条 API 路都建不出群」的原因。
- 真机：+ → 创建群聊 → `QPublicFragmentActivity` 原生建群页；选 2 人 → 立即创建 → `errCode:0`，
  新群「Haper、Haper」出现在会话列表（群号 1136847965，测试群，可自行解散）。
- 备注：`TroopCreateLogicActivity` 是 manifest 里唯一的建群 Activity，但 `am start` 后立刻自毁，
  不能作为入口。

### 23:32 本机改过的他人头像在「消息」「联系人」列表也生效

- 需求：改了对方头像后，消息列表行 / 联系人列表行还在显示宿主原头像。
- 根因两条：
  1. 列表行完全没读 `ContactAvatar`，只用 `chat.avatarPath` / `contact.avatarPath`；
  2. **同一个人的 id 在不同页面不一样**：聊天页 `tim_1_u_xxx`、会话列表 `tim_103_u_xxx`、联系人 `tim_friend_u_xxx`，
     所以就算加了一层覆盖，也会因为 key 对不上而 miss。
- 改法：
  - `data/repository/ContactAvatar.kt` 新增 `uidKeyOf(id)`（正则 `^tim_(?:\d+|friend|group)_(.+)$` 取尾部 uid）、
    `pick(map, id)`（先按原 id、再按 uid 兜底）、`ensureLoaded` 里对老数据补一份 uid 键；
    `save` 时同时写「原 id」与「uid」两个键。
  - 新增 `ui/component/ContactAvatarPath.kt`：`rememberContactAvatarPath(id, fallback)` = `flow.collectAsState()` +
    `ensureLoaded` + `pick(...) ?: fallback`，列表行一行接入。
  - `ChatMaterial.kt` / `ChatMiuix.kt` 的会话行、`ContactsMaterial.kt` / `ContactsMiuix.kt` 的联系人行改用该 helper。
  - **踩坑（重要）**：一开始文件名是固定的 `contact_avatar_<hash>.jpg`，换图后路径不变 → Compose 的
    `rememberLocalImage(path)` 按路径缓存，界面继续显示旧图（表现为「Toast 成功但列表没变」）。
    改成 `contact_avatar_<hash>_<时间戳>.jpg` 并删掉旧文件后，换图立刻刷新。
- 真机（Miuix 列表）：把 Haper 的头像改成纯洋红测试图 → 消息列表行、联系人列表行**同时**变洋红，重启后保持。
- 调试期加的 `rowAvatar` / `avatarList` 临时日志已删（`grep -c` 均为 0）。

### 23:12 修「长按聊天信息头像改他人头像」的 Toast 文案

- 现象：长按对方头像选好图片后，Toast 弹的是「头像已保存到相册」——那是预览页「长按可下载」的文案，语义完全不对。
- 根因：`ChatInfoHeaderMaterial` / `ChatInfoHeaderMiuix` 里 `avatarSavedText` / `avatarFailedText` 直接取
  `R.string.chat_avatar_saved` / `R.string.chat_avatar_save_failed`（给下载头像用的那两条）。
- 修法：`res/values/strings.xml` 新增 `chat_contact_avatar_saved`「已更换对方头像（仅本机生效）」、
  `chat_contact_avatar_failed`「更换对方头像失败」；两套 UI 的 `stringResource` 改指向新文案，并留注释说明不能复用下载文案。
- 真机（Material）：聊天信息页长按 Haper 头像 → 选图 → Toast「已更换对方头像（仅本机生效）」✅
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL in 3s；`:app:assembleRelease` BUILD SUCCESSFUL in 1m 4s。

### 22:58 消息里的号码（QQ 号 / 电话）标蓝 + 四项操作

- `ui/screen/chat/LinkText.kt`：新增 `internal enum class LinkSpanKind { URL, MENTION, QQ, PHONE }`；
  `linkifyContent` 增加 `numberColor: Color? = null` / `onNumber: ((String, LinkSpanKind) -> Unit)? = null`。
  电话 `PhoneRegex = (?<!\d)(?:\+?86[-\s]?)?(?:1[3-9]\d{9}|0\d{2,3}[-\s]?\d{7,8})(?!\d)`，
  QQ 号 `QqNumberRegex = (?<!\d)[1-9]\d{4,11}(?!\d)`；先电话再 QQ，跳过与 URL / `@` 重叠的片段；
  数字 SpanStyle 带 `TextDecoration.Underline`（自己的蓝气泡上纯浅色不够显眼）。
- 新增 `ui/screen/chat/NumberActionSheet.kt`（普通 `Dialog` 实现，两套 UI 共用）：
  标题是号码本身，四项 —— 复制（`ClipboardManager` + Toast 已复制）、呼叫（`Intent.ACTION_DIAL`，
  仅电话号）、添加到手机通讯录（`Intent.ACTION_INSERT` + `ContactsContract.Intents.Insert.PHONE`，仅电话号）、
  找人/群（`navigator.push(Route.GlobalSearch(number))`）。
- 路由：`Route.GlobalSearch` 由 `data object` 改为 `data class GlobalSearch(val keyword: String = "")`；
  `ModernQQRoot` 里 `GlobalSearchScreen(initialKeyword = key.keyword)`；`ChatMiuix.kt` 的搜索框 push 改成 `Route.GlobalSearch()`。
- 两套气泡接入：`TextBubbleMaterial` / `TextBubbleMiuix` 传 `numberColor`（自己气泡 `inversePrimary` / `Color(0xFFBBDEFB)`）
  与 `onNumber = { value, kind -> numberAction = value to kind }`，并把 `NumberActionSheet` 挂在同一 composable 末尾。
- strings：`chat_number_copied`、`chat_number_copy`、`chat_number_call`、`chat_number_add_contact`、
  `chat_number_find`、`chat_number_action_failed`、`chat_number_add_contact_failed`。
- 真机（Material）：发一条 `tel13800138000qq123456789` → `13800138000`、`123456789` 均着色（像素采样 `#BBDEFB`）；
  点号码弹面板（标题 `13800138000`，四项齐全）；点「找人/群」进全局搜索且预填号码、命中该条消息。
- 已知缺口：带真实图片的多元素气泡走 `MultiPartBubbleMaterial/Miuix`，那里的 `linkifyContent` 仍只传 `linkColor`，
  所以图片混排消息里的 @ / 号码不会着色也不会响应点击。

### 22:47 消息里的 @ 艾特标蓝 + 点击跳资料页

- **需求**：消息里的 `@某人` 标蓝，点击直接打开对方主页。
- **模型**（`data/model/Message.kt`）：新增 `@Immutable data class ChatAt(display, uid, type)`；`ChatMessage` 在 `atMe` 后加 `val atList: List<ChatAt> = emptyList()`。
- **桥接**（`xposed/QqBridge.kt`）：新增 `private fun collectAtList(elements)`，遍历 `ELEMENT_TYPE_TEXT` 元素读 `getTextElement().getAtType() > 0` 与 `getAtNtUid()`；`ElementInfo` 加 `atList`；`describeElements` / `describeElementsWithParts` 的 TEXT 分支都带上；`mapMsgRecord` 传 `atList = described.atList`。
  - 关键：**必须用元素里的 uid**，只靠昵称匹配会失败（实测 `@花开富贵` 名字对不上群成员列表，Toast「找不到该成员」）。
- **着色/点击**（`ui/screen/chat/LinkText.kt`）：`linkifyContent` 扩参 `mentionColor` / `onMention` / `mentionDisplays`；先用 `mentionDisplays` 原文精确 `indexOf`（昵称可能带空格，如 `@[X7p长续航] meowjiao`），再用 `MentionRegex = Regex("""@[^\s@，。！？；：、]{1,40}""")` 兜底补漏并跳过重叠；mention 走 `LinkAnnotation.Clickable` + `SpanStyle(color, FontWeight.Medium)`，URL 逻辑不变。
- **跳转**（新增 `ui/screen/chat/MentionProfile.kt`）：`openMentionProfile(context, navigator, scope, chatId, name, failedMessage, uid)` —— `uid` 非空直接 `Route.ContactDetail(chatId, uid)`；否则 `loadChatInfoFast().members` 按名找，再 `loadGroupMembers` 兜底，都没有 Toast `chat_mention_open_failed`。
- **两套 UI 同步**：`ChatDetailMaterial.kt` 的 `TextBubbleMaterial` 与 `ChatDetailMiuix.kt` 的文本气泡都传 `mentionColor`（自己气泡用 `inversePrimary` / `Color(0xFFBBDEFB)`，他人气泡用 `primary`）、`mentionDisplays`、`onMention`。
- **真机（Material，QQ 9.2.55）**：`@[X7P]WozkyBiander(开发証吹中)`、`@花开富贵`、`@[X7p长续航] meowjiao` 全部整段标蓝；点他人气泡的 `@[云浏览器开发者]Magniswan` → 用户资料页（QQ 3457461770）；点自己气泡的 `@[X7p长续航] meowjiao` → 资料页（QQ 3493487882）。
- **踩坑**：ADB 点击要落在蓝色文字本身；自己气泡是右对齐，x 要往右（≈560），y 按内容行算，点偏了落在普通文字上就没反应。
- 构建：`:app:compileDebugKotlin` BUILD SUCCESSFUL；`:app:assembleRelease` BUILD SUCCESSFUL in 1m 5s（装机验证用）。

### 聊天信息页长按对方头像 → 本机改他人头像（2026-12-05 22:34）

- 需求：`User said: "在他人聊天信息界面长按他人头像可以本地修改他人头像"`。
- 新增 `app/src/main/java/io/github/haperwu/modernqq/data/repository/ContactAvatar.kt`（照 `SelfAvatar` 的思路）：
  - `object ContactAvatar`，prefs `modernqq_contact_avatar` 里存 `key \t path` 行格式（key = `chat.id`，含 `/`、`:` 等字符所以不用 `=`）；
  - `flow: StateFlow<Map<String, String>>` 供界面响应式读取；`ensureLoaded` / `resolve` / `save(context, key, uri)` / `clear`；
  - 文件落 `filesDir/contact_avatar_<key.hashCode().toUInt().toString(16)>.jpg`，读回时校验 `File.isFile`。
- 接入（两套 UI 同构）：
  - `ChatInfoMaterial.kt` / `ChatInfoMiuix.kt` 的 `ChatInfoHeaderMaterial` / `ChatInfoHeaderMiuix`：
    `collectAsState` 读覆盖表 + `LaunchedEffect(Unit) { ContactAvatar.ensureLoaded(ctx) }`，
    `val effectiveAvatarPath = contactAvatars[chat.id] ?: chat.avatarPath`；
    头像 modifier 从 `clickable` 改成 `combinedClickable(onClick = 预览, onLongClick = 选图器)`；
    选图回调用 `ContactAvatar.save(ctx, chat.id, uri)` + Toast `chat_avatar_saved` / `chat_avatar_save_failed`。
  - `ChatDetailMaterial.kt` 的 `ChatTopBarTitleOverlayMaterial` 与 `ChatDetailMiuix.kt` 的 `ChatTopBarTitleWithAvatarMiuix`
    也读同一张覆盖表，聊天页顶栏头像跟着变。
  - 群聊不受影响（长按无动作，仍走原来的「更换群头像」）。
- 真机（Material 实测）：聊天信息页长按 HaHa 头像 → 系统 `PhotoPickerActivity` → 选蓝色测试图 → 本页与聊天顶栏头像都变蓝；
  重启 App 后仍是蓝图（`/data/data/com.tencent.mobileqq/files/contact_avatar_85710653.jpg` +
  `shared_prefs/modernqq_contact_avatar.xml` 里 `tim_1_u_nG02j6ZjCZtlOdY-PlKJGQ → 该路径`）。
- 已知限制：会话列表行仍显示宿主原头像（本次只覆盖「聊天信息页 + 聊天页顶栏」两个位置）。
- 构建：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 6s。

### 聊天信息页点头像可预览、长按可下载（2026-12-05 22:23）

- 需求：`User said: "在他人聊天信息界面点击他人头像可以预览他人头像"` + `"长按可下载"`。
- 现状改前：`ChatInfoMaterial.kt:283` / `ChatInfoMiuix.kt:323` 只在 `chat.isGroup && role.canManage` 时挂
  `onAvatarClick`（打开「更换群头像」），**单聊头像完全不可点**。
- 实现：
  - `app/src/main/java/io/github/haperwu/modernqq/ui/screen/chat/ChatInfoScreen.kt` 新增共享
    `@Composable internal fun ChatInfoAvatarPreview(name, seed, avatarPath, isGroup, isOnline, onDismiss)`：
    `Dialog(usePlatformDefaultWidth = false)` + 黑色 0.92 遮罩的 `Column`，240.dp `ChatAvatar` + 底部提示
    `R.string.chat_avatar_long_press_hint`（「长按可下载」）；点遮罩/头像关闭，**长按头像**调
    `saveAvatarToGallery(context, avatarPath)` 并 Toast `chat_avatar_saved` / `chat_avatar_save_failed`。
  - `saveAvatarToGallery`：`SDK_INT >= Q` 走 `MediaStore.Images.Media` 写入 `Pictures/ModernQQ`
    （`IS_PENDING` 两段式），低版本直接写 `Environment.getExternalStoragePublicDirectory(DIRECTORY_PICTURES)/ModernQQ`。
    扩展名只认 `png/jpg/jpeg/webp/gif`，否则回落 `jpg`（QQ 缓存名常是 `xxx.0`，不修会存成 `.0.jpg`）。
  - 两套 UI 的 `ChatInfoHeaderMaterial` / `ChatInfoHeaderMiuix` 内部各加
    `var showAvatarPreview by remember { mutableStateOf(false) }` 与
    `val avatarClick = onAvatarClick ?: if (!chat.isGroup) { { showAvatarPreview = true } } else null`，
    两处 `Modifier.clip(CircleShape).clickable(...)` 由 `onAvatarClick` 改为 `avatarClick`（群聊有权限仍是换群头像）。
  - `strings.xml` 新增 `chat_avatar_saved` / `chat_avatar_save_failed` / `chat_avatar_long_press_hint`。
- 真机（Material 与 Miuix 都验）：HaHa 单聊 → 聊天信息 → 点头像 → 全屏预览 + 「长按可下载」；
  长按 → Toast「头像已保存到相册」，文件落到 `/sdcard/Pictures/ModernQQ/modernqq_avatar_<ts>.jpg`。
- 构建：`./gradlew :app:assembleRelease --console=plain` → BUILD SUCCESSFUL in 1m 4s。

### 0.2.0 发布（2026-12-05 22:03）

- 版本：`app/build.gradle.kts` `versionCode = 5` / `versionName = "0.2.0"`；`module.prop` `version=0.2.0` / `versionCode=5`。
- 相对 0.1.3 的变化：
  - 移除「我的收藏」（页面 / 路由 / `FavoritesSource` / 桥接 `loadFavorites` / 字符串），避免示例数据误导。
  - 「我的文件」接宿主真实数据（会话里的文件消息 + 存储分类统计），并且不再闪现示例数据。
  - 「编辑资料」直接跳宿主原生页 `com.tencent.mobileqq.activity.FriendProfileMoreInfoActivity`（零 extras）。
  - 「钱包」直接跳宿主原生页 `QPublicFragmentActivity` + `public_fragment_class=com.tencent.mobileqq.qwallet.home.QWalletHomeFragment`。
  - 聊天信息页「群成员」宫格：点任意成员头像 → 该成员用户资料页。
  - 「我的」页长按头像 → 换本地头像（本机生效；不要加 `.clip(CircleShape)`，会裁掉在线绿点）。
  - 通话记录按时间正确插入（`getMsgSeq()==0` 导致 `sortTime` 退化成雪花 msgId 的老问题）。
  - 另含远端两个 fix：`module.prop` 补 `description`、`targetApiVersion=102` 对齐 libxposed 102。
- 构建：`./gradlew :app:assembleRelease --console=plain --rerun-tasks` → BUILD SUCCESSFUL in 1m 29s。
- 产物：`app-release.apk` **4,294,137 B**，sha256 `b5e7b90d4803050482d8bcd56e79830edb51b7863ba1da7fea713dd0717a2772`，
  签名 `CN=HaperWu, OU=ModernQQ, O=ModernQQ, L=Beijing, ST=Beijing, C=CN`（证书 SHA-256 `6eb546da…f6c7c3`）。
- tag `5-0.2.0`；提交 `28add46`；两仓库 release 均有 `ModernQQ-v0.2.0.apk`（下载回本地复算 sha256 一致）：
  - https://github.com/HaperWu/ModernQQ/releases/tag/5-0.2.0
  - https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/5-0.2.0
- 装机器冒烟：`dumpsys package` → `versionCode=5 / versionName=0.2.0`；`compose overlay attached to decorView`、
  `capabilities: kernel/recent/msg/buddy/profile/avatar/emoji/group/recentSync 全 ready`；`FATAL EXCEPTION` 计数 0。

### 通话记录不再沉到聊天底部（2026-12-05 22:00，已完成）

- 现象：`User said: "个人聊天界面视频/语音通话记录会在普通消息的下面"` —— 语音/视频通话气泡全被排到最新消息之后。
- 根因（真机日志实测）：`mapMsgRecord` 里 `sortTime = recordSeq.takeIf { it != 0L } ?: msgId`，而**通话记录（AVRecordElement）
  的 `getMsgSeq()` 返回 0**，于是 `sortTime` 退化成雪花 `msgId`（`7715…`），比普通消息的 `seq`（`267…`）大得多 →
  `.sortedWith(compareBy { it.sortTime })` 把所有通话气泡推到列表末尾。日志证据：
  `order: type=CALL seq=0 sort=7715731111966368408 t=1796458641000` vs `order: type=TEXT seq=267906 sort=267906 …`。
- 修法（`app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`）：**展示排序改成时间优先、seq 兜底**
  `compareBy({ it.timeMillis }, { it.sortTime })`，共 4 处：`loadMessages`、`loadHistoryAround`、`loadOlderMessages`、
  `cachedOlderMessages`；同时把「加载更早消息」/`loadHistoryAround` 的游标从 `sortTime` 改成真实 `message.seq`
  （`mapped.mapNotNull { it.message.seq.takeIf { s -> s > 0L } }.minOrNull()`、`older.map { it.message.seq }.filter { it > 0L }.minOrNull()`），
  避免通话记录的 msgId 污染分页游标。
- 真机（HaHa 单聊）：改前顺序 `111(19:18)` → `16:22 通话` → `17:12` → `18:55`；改后 `16:17/16:22 → 17:12 → 18:55 → 111(19:18)`，与 QQ 原生一致。
- 调试用的 `DEBUG_ORDER` / `order: type=…` 日志已删除（`grep -c DEBUG_ORDER` = 0）。

### 「我的」页长按头像 → 换本地头像（2026-12-05 21:50，已完成）

- 需求：`User said (m03939): "长按我的头像本地修改我的头像"`。
- 实现（`ProfileMaterial.kt` / `ProfileMiuix.kt` 的 `ProfileHeaderMaterial` / `ProfileHeaderMiuix`）：
  - 头像外面套 `Box`，`Modifier.combinedClickable(onClick = {}, onLongClick = { avatarPicker.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) })`；
  - `rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia())` → `SelfAvatar.save(selfContext, uri)`
    → 成功/失败分别 Toast `R.string.edit_profile_avatar_saved` / `edit_profile_avatar_failed`；
  - 头像仍取 `selfAvatarPath ?: profile.avatarPath`（`SelfAvatar.flow.collectAsState()`），换完立刻生效。
- **踩坑（已修）**：一开始给 `Box` 加了 `.clip(CircleShape)`，导致**在线小绿点被裁掉一半**
  （用户反馈「在线绿色圆点被裁切」）——`ProfileAvatar` 把在线圆点画在头像圆外，任何 shape clip 都会切掉它。
  去掉 `clip` 即可（点击指示波纹是瞬时的，不影响观感）。
- 真机：长按头像 → 系统 `PhotoPickerActivity` → 选图 → 「我的」页头像立刻换成本地图，绿色在线圆点完整显示。

### 聊天信息页「群成员」宫格：点头像直接进用户资料（2026-12-05 21:40，已完成）

- 现象：聊天信息页群成员宫格里点头像没有反应，只会进「查看全部成员」列表页。
- 根因：Material 侧整张成员卡是 `TonalCard(onClick = onViewAll)`，每个 `MemberItemMaterial` 没有自己的点击，
  点宫格里的头像会冒泡到卡片 → 走 `onViewAllMembers`；Miuix 侧同理（`Card` + `ArrowPreference(onClick = onViewAll)`）。
- 修法（两套 UI 同步）：
  - `ChatInfoScreen.kt`：新增 `onOpenMemberProfile: (ChatMember) -> Unit` —— uid/uin 都为空时 Toast
    `R.string.member_open_profile_failed`，否则 `navigator.push(Route.ContactDetail(contactId = "", chatId = chatId,
    uid = member.uid, uin = member.uin))`（与 `ChatMembersScreen` 里那条完全一致）。
  - `ChatInfoMaterial.kt` / `ChatInfoMiuix.kt`：`onOpenMemberProfile: (ChatMember) -> Unit = {}` 一路透传到
    `ChatInfoMembersMaterial/Miuix` 的 `onMemberClick`；`MemberItemMaterial/Miuix` 加 `onClick: () -> Unit`
    并把根 `Column` 改成 `modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 4.dp)`
    —— **子项自己消费点击**，卡片级「查看全部」不再被宫格点击触发。
- 真机：Material 点 `Huhu (接 有道 安卓 蛋 科大解锁)` → 用户资料页（QQ 3778463774）；Miuix 点 `申辰` → 用户资料页。
  「查看全部 N 位成员」行为不变。

### 「我的文件」不再闪现示例数据（2026-12-05 21:29，已完成）

- 现象：进「我的文件」时先闪一帧示例数据（`2.3 GB / 64 GB`、`ModernQQ_v0.1.0.apk` 之类），再被真数据替换。
- 根因：`FilesMaterial.kt` / `FilesMiuix.kt` 的初始值是 `ContentRepository.storage` / `ContentRepository.files`（示例），
  `LaunchedEffect` 拿到真数据才覆盖，中间那一帧就是假数据。
- 修法（两套 UI 同步）：
  ```kotlin
  val liveSource = AppDataSources.myFilesSource
  var storage by remember { mutableStateOf(if (liveSource != null) null else ContentRepository.storage) }
  var files by remember { mutableStateOf(if (liveSource != null) emptyList() else ContentRepository.files) }
  var loading by remember { mutableStateOf(liveSource != null) }
  LaunchedEffect(Unit) {
      val source = liveSource ?: return@LaunchedEffect
      try { …加载并赋值… } finally { loading = false }
  }
  ```
  渲染侧：`if (storage != null) { item(key="storage") { StorageCardMaterial(storage = storage!!) } }`；
  空态改成 `if (!loading && files.isEmpty())`。
  → **示例数据只在独立 App 形态（没有任何数据源）出现**，宿主形态从第一帧就是真数据。
- 真机：Material / Miuix 都在点击后 0.3 s 抓帧，第一帧已是 `已用 12.6 GB，共 935.9 GB / 图片 114.0 MB …`，无假数据闪现。
- 经验：以后凡是「示例数据 → 真数据」的页面，初始值都要按 `AppDataSources.xxxSource != null` 分流，别拿示例数据当默认。

### 「钱包」直接跳宿主原生页（2026-12-05 21:25，已完成）

- 宿主钱包页 = `com.tencent.mobileqq/com.tencent.biz.TenpayActivity`，但它**不能单独起**
  （`am start -n …/.TenpayActivity` 会立刻 `checkFinished=true` 自杀，logcat 是
  `QWalletToolFragmentActivity.doOnCreate` → `QPublicFragmentActivity.finish()`）。
  该 Activity 继承 `cooperation.qwallet.plugin.QWalletToolFragmentActivity`，自身和父类在
  `/tmp/c22.dump`（类在 `:51510` 与 `:51038`）里都没有 const-string，真正逻辑在
  `com.tencent.mobileqq.qwallet.home.QWalletHomeFragment`。
- **正解**：`QPublicFragmentActivity` 只认两个 extra（`/tmp/c7.dump` 该类在 `:223913`，
  const-string 只有 `public_fragment_class` 与 `public_fragment_window_feature`）：
  ```bash
  am start -n com.tencent.mobileqq/com.tencent.mobileqq.activity.QPublicFragmentActivity \
    --es public_fragment_class com.tencent.mobileqq.qwallet.home.QWalletHomeFragment
  ```
  真机实测打开完整「QQ钱包」页（待认证/余额/Q币/领福利 + 金融理财/游戏娱乐/生活服务/腾讯公益）。
- 实现：
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：`fun openNativeWallet(): Boolean`
    （起 `QPublicFragmentActivity` + `putExtra("public_fragment_class", "com.tencent.mobileqq.qwallet.home.QWalletHomeFragment")`，
    优先 `lastResumedActivity`，退回 `appContext + FLAG_ACTIVITY_NEW_TASK`，日志 `openNativeWallet: launched via=…`）。
  - `AppDataSources.kt`：`ProfileEditSource` 重命名为 `interface HostPageSource { openNativeEditProfile(); openNativeWallet() }`，
    变量 `profileEditSource` → `hostPageSource`。
  - `UiHost.kt`：`AppDataSources.hostPageSource = QqHostPageSource()`（`QqHostPageSource` 实现两个方法，
    定义在 `object QqBridge` 外部）。
  - `ProfileMaterial.kt` / `ProfileMiuix.kt`：钱包行 `onClick` →
    `if (AppDataSources.hostPageSource?.openNativeWallet() != true) navigator.push(Route.Wallet)`。
- 真机：Miuix 与 Material 都点过「钱包」→ `QPublicFragmentActivity`，BACK 正常回 ModernQQ。

### 「编辑资料」直接跳宿主原生页（2026-12-05 21:15，已完成）

- 宿主原生编辑资料页 = `com.tencent.mobileqq.activity.FriendProfileMoreInfoActivity`（真机 `dumpsys activity activities`
  从 `FriendProfileCardActivity` 用 `resultCode=1022` 拉起时抓到的）。
- **零 extras 就能独立打开**（`am start -n com.tencent.mobileqq/.activity.FriendProfileMoreInfoActivity` 实测出图），
  不需要像旧 scheme 那样带 `uin`/`uid`。
- 页面内容：头像、签名、昵称、性别、生日、个性标签、精选照片、教育经历（大学/中学/小学）、公司 ——
  全部由 QQ 自己保存上传，**点「头像」进的是 `AIAvatarProfileThemeActivity`（AI 头像页），那里才是真正能改服务器头像的入口**。
  这条比我们自研上传靠谱得多，别再折腾 `setHeader`/QIPC。
- 实现：
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt`：`fun openNativeEditProfile(): Boolean`
    用 `lastResumedActivity`（由 `UiHost` 挂载覆盖层时 `rememberHostActivity` 注入）`startActivity`，
    拿不到实例时退回 `appContext + FLAG_ACTIVITY_NEW_TASK`；日志 `openNativeEditProfile: launched via=…`。
  - `app/src/main/java/io/github/haperwu/modernqq/data/source/AppDataSources.kt`：新增
    `interface ProfileEditSource { fun openNativeEditProfile(): Boolean = false }` + `@Volatile var profileEditSource`。
  - `app/src/main/java/io/github/haperwu/modernqq/xposed/UiHost.kt`：
    `AppDataSources.profileEditSource = QqProfileEditSource()`。
  - `ProfileMaterial.kt` / `ProfileMiuix.kt`：`onEditClick` 改为
    `if (AppDataSources.profileEditSource?.openNativeEditProfile() != true) navigator.push(Route.EditProfile)` ——
    宿主形态跳原生页，独立 App 形态仍走我们自己的编辑资料页（`EditProfileMaterial/Miuix` 保留作回退）。

### 踩过的坑（已验证，别再重复）

> **换头像「真上传」整条路走不通（2026-12-05 结论，勿再重复尝试）**
>
> 1. **老 QIPC `CommonModule/set_avatar`**（`IQQAvatarIpcUpdateAvatarUtilsApi.setUserAvatar`）在 QQ 9.2.55 上恒回
>    `code: -10000, desc: file not exist`。10 种路径写法（`filesDir` / `getExternalFilesDir` / `cacheDir` /
>    `externalCacheDir` / `/sdcard/Pictures` / `/sdcard/DCIM/Camera`，带与不带 `file://`）全灭，耗时 5–70 ms、
>    报错完全一致 → 是服务端规则拒绝，不是文件路径问题。反编译证据：`/tmp/c17.dump` 里
>    `QQAvatarIpcUpdateAvatarUtilsApiImpl.callIpcSetAvatar` 组 `Bundle{"param_avatar_path", "PhotoConst.SYNCQZONE",
>    "param_need_crop_to_square"}` → `QIPCClientHelper…callServer("CommonModule","set_avatar",bundle,cb)`。
> 2. **NT 内核 `IKernelProfileService.setHeader(String, IOperateCallback)`** 看着是正解，但
>    `IKernelService.getProfileService()` 返回的实现类 `com.tencent.qqnt.kernel.api.impl.ProfileService` 是**混淆包装类**：
>    它既不实现 `IKernelProfileService`（直接 invoke 会抛 `IllegalArgumentException: Expected receiver of type
>    …IKernelProfileService, but got …ProfileService`），方法名也全混淆。按签名 `(String, String→IOperateCallback)`
>    在本类里**唯一**命中的 `x0` 其实是**改昵称**——`NTKernel` 日志明确写着
>    `[set profile]->info: ; nick: /sdcard/Pictures/modernqq_self_avatar.jpg`，也就是说拿它当上传
>    **会把 QQ 昵称写成文件路径**（本次已发生并已用同一方法改回 `Haper`，别重犯）。
> 3. **宿主自己的头像裁剪界面可以起**：`com.tencent.mobileqq.activity.photo.PhotoCropForPortraitActivity` +
>    extras `PhotoConst.SINGLE_PHOTO_PATH` / `PhotoConst.TARGET_PATH` / `PhotoConst.TARGET_WIDTH` /
>    `PhotoConst.TARGET_HEIGHT` / `PhotoConst.CLIP_WIDTH` / `PhotoConst.CLIP_HEIGHT` /
>    `PhotoConst.START_ACTIVITY_FOR_RESULT` 能拉起 QQ 自己的「移动和缩放」（截图 `/tmp/cr2s.png`），
>    点「完成」产出 199,175 B 的裁剪图 —— 但产物同样过不了上面两条上传入口。启动它需要宿主 `Activity` 实例
>    （`QqBridge.rememberHostActivity` 由 `UiHost` 挂载覆盖层时注入），否则报 `cropAvatar: no resumed activity`。
> 4. 结论：**头像只做本机生效**（`data/repository/SelfAvatar.kt`，复制到 `filesDir` + `SharedPreferences`）。
>    `QqBridge.setSelfAvatar` 保留为「恒返回 false」的入口 + 说明。真要上传，下一步应该找 `ProfileService`
>    混淆方法里真正的 `setHeader`（目前只有 28 个方法，其中 `(String, IOperateCallback)` 只有 `x0`，
>    说明 `setHeader` 可能根本不在这个 impl 上，需要找另一条 NT 上传链路，例如 `updateProfileData(String, byte[], cb)`）。

1. **模块装了完全不加载**：只 `compileOnly("io.github.libxposed:api")` 会静默丢弃。必须有 `service` 依赖带出的 `<provider io.github.libxposed.service.XposedProvider authorities="<applicationId>.XposedService">`。验证：`aapt2 dump xmltree --file AndroidManifest.xml <apk> | grep XposedProvider`。
2. **`am start` 起 QQ 拿不到注入**：OPPO AppQuickStart 预热进程绕过 Zygisk。必须让用户从桌面点开。（但 `am force-stop` 后 `am start` 在多数情况下可用，实测 13:36 那次成功。）
3. **`adb logcat -d -s ModernQQ:*` 返回 0 行**：该设备 `-s` 与 `-d` 组合不可靠，用 `grep -a ModernQQ`。日志缓冲小，必要时 `adb shell su -c "logcat -G 16M"`。
4. **`adb logcat -c` 报 `failed to clear the 'main,system,crash,kernel' logs.`**：不影响 `-d`。
5. **正则批量改名会吃掉包名后缀**：`(?<![\w])material3tim(?![\w])` 把 `com.material3tim` 变成 `com.modernqq`（`.` 不是词字符），必须补一遍 `com.modernqq → io.github.haperwu.modernqq`。
6. **换签名后不能覆盖安装**：`INSTALL_FAILED_UPDATE_INCOMPATIBLE`，先 `adb uninstall io.github.haperwu.modernqq`。
7. **`git push` 到 github.com 极不稳定**：`Failed to connect ... after 132580 ms`。可用参数见「常用命令」。
8. **dex 里 `grep -qx` 精确匹配会假阴性**：用宽松 `grep`（教训来源：一度误判 `SplashActivity` 不存在）。
9. **Qt/Kotlin 混淆名会变**：`api.impl.c` / `api.h` 这类单字母类名只能当「当前版本事实」，升级 QQ 必须重跑 `dexdump`。
10. **`insert or replace` 不清孤儿行**：python sqlite 默认 `foreign_keys=OFF`，改 db 后会留 `modules_state` / `scope` 孤儿，需手动删。
11. **`adb shell su -c 'grep -a xxx $L'` 变量会被主机展开**：外层单引号 + 转义。

### 当前已知 bug

- 1 个单聊会话无头像（`c2cAvatars=4/5`，疑似 uin 映射失败）。
- 群管理部分能力降级（`troop.h` 接口签名不符）。
- `QqBridge.kt:2948`、`:3494` 仍按混淆名找方法。
- `module.prop` 版本号滞后。
- `docs/screenshots/` 被 `.gitignore` 排除，README 无截图。

## 安装/运行/测试/构建命令

### 环境准备（一次性）

```bash
# JDK 21（系统只有 JRE 25，无 javac）
export JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2     # 已写入 gradle.properties 的 org.gradle.java.home
# SDK 路径
echo "sdk.dir=/home/haper/android-sdk" > local.properties
```

### 构建

```bash
cd /home/haper/Documents/deepseek-harness/ModernQQ
./gradlew :app:assembleRelease --console=plain       # 约 1m10s
./gradlew :app:compileDebugKotlin --console=plain    # 只查编译
```

产物：`app/build/outputs/apk/release/app-release.apk`

### 安装 + 注册 + 重启（一键）

```bash
export SERIAL=<当前目标机序列号>                      # 先用 adb devices 确认；不要写死序列号
export ANDROID_SERIAL="$SERIAL"
./tools/install_and_enable.sh                        # 自动取 $ANDROID_SERIAL（未设且仅 1 台在线设备时自动选它）
./tools/install_and_enable.sh "$SERIAL"               # 或直接显式传 serial
```

脚本 6 步：检查 APK → `adb install -r` → `pm path` 取真实路径 → 拉 `modules_config.db`(+wal+shm) → `tools/lspd_enable.py` 写 `modules` / `modules_state` / `scope` → 推回单文件 db、删 `-wal/-shm` → `adb reboot` 等 `sys.boot_completed=1`。

### 快速迭代（不重启手机）

```bash
export SERIAL=<当前目标机序列号>
adb -s "$SERIAL" install -r app/build/outputs/apk/release/app-release.apk
# 重装后 apk_path 变了，必须同步 db（否则框架按旧路径打开失败）
APK_PATH=$(adb -s "$SERIAL" shell pm path io.github.haperwu.modernqq | head -1 | tr -d '\r' | sed 's/^package://')
adb -s "$SERIAL" shell su -c "cp /data/adb/lspd/config/modules_config.db /data/local/tmp/m.db"
adb -s "$SERIAL" pull /data/local/tmp/m.db /tmp/m.db
python3 -c "import sqlite3;c=sqlite3.connect('/tmp/m.db');c.execute(\"update modules set apk_path=? where module_pkg_name='io.github.haperwu.modernqq'\",('$APK_PATH',));c.commit()"
adb -s "$SERIAL" push /tmp/m.db /data/local/tmp/m.db
adb -s "$SERIAL" shell su -c "cp /data/local/tmp/m.db /data/adb/lspd/config/modules_config.db && rm -f /data/adb/lspd/config/modules_config.db-wal /data/adb/lspd/config/modules_config.db-shm /data/local/tmp/m.db*"
adb -s "$SERIAL" shell am force-stop com.tencent.mobileqq
# 可用 am start / monkey 拉起，也可从桌面点开（若遇到预加载绕过注入再从桌面点开复验）
adb -s "$SERIAL" shell monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1
```

### 运行 / 取证 / 模拟交互

```bash
# 模块日志（TAG 统一 ModernQQ）
adb -s "$SERIAL" logcat -d | grep -a ModernQQ | tail -40
adb -s "$SERIAL" logcat -d | grep -aE "qqcompat|avatars=|conversations|host "

# LSPosed 侧日志
adb -s "$SERIAL" shell su -c 'L=$(ls -t /data/adb/lspd/log/modules_*.log | head -1); grep -a modernqq $L'

# 挂载判定与控件坐标提取（供 input tap 用）
adb -s "$SERIAL" shell uiautomator dump /sdcard/ui.xml
adb -s "$SERIAL" shell cat /sdcard/ui.xml | head -c 600

# 模拟点击 / 滑动 / 返回
adb -s "$SERIAL" shell input tap <x> <y>
adb -s "$SERIAL" shell input swipe <x1> <y1> <x2> <y2> 300
adb -s "$SERIAL" shell input keyevent KEYCODE_BACK

# 截图
adb -s "$SERIAL" exec-out screencap -p > /tmp/shot.png
```

### 测试

**没有自动化测试**。最低门槛为 `./gradlew :app:compileDebugKotlin` 或 `:app:assembleRelease` 通过；允许用 `input tap/swipe` 等模拟交互直接做功能验收，结合 logcat / `uiautomator dump` / 截图取证（测试后清理临时测试钩子）。

### 发布

```bash
TOKEN=<github pat>
# 源码
git add -A && git commit -m "..."
git -c http.postBuffer=52428800 -c http.lowSpeedLimit=1000 -c http.lowSpeedTime=300 \
    push --force "https://x-access-token:$TOKEN@github.com/HaperWu/ModernQQ.git" main
# 两个仓库各建 release（tag 必须 <versionCode>-<versionName>）
# POST https://api.github.com/repos/{repo}/releases  {"tag_name":"2-0.1.1", ...}
# 上传资产
curl -X POST -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/vnd.android.package-archive" \
  "https://uploads.github.com/repos/{repo}/releases/{id}/assets?name=ModernQQ-v0.1.1.apk" \
  --data-binary @app/build/outputs/apk/release/app-release.apk
```

## 下一步最小任务（按优先级列 3 个）

1. **头像收尾**：确认 4/5 的单聊是哪个会话；在 `QqBridge.memberAvatarPath():2610` / `chatAvatarPath():2577` 里给「`peerUin==0` 且 `uinForUid()` 返回 0」的会话补一条兜底（例如 `IKernelProfileService` 取 uin，或识别服务号跳过）。改动仅限 `QqBridge.kt` 头像段 + 一条 `avatarCdn:` 日志。
2. **`module.prop` 版本对齐**：把 `version=0.1.0` / `versionCode=1` 改成与 `build.gradle.kts` 一致（0.1.1 / 2），避免 LSPosed 管理器显示旧版本号。文件：`app/src/main/resources/META-INF/xposed/module.prop`。
3. **Xposed 仓库 Description**：用户在 https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/settings 填 `ModernQQ`（API 权限不足，只能网页填；不填不会出现在模块列表）。

## 新 AI 开始前必读文件列表

1. `AGENTS.md` —— 工作规则
2. `HANDOFF.md`（本文件）
3. `TODO.md` / `DECISIONS.md`
4. `docs/QQ适配.md` —— QQ vs TIM 差异、升级检查清单、LSPosed 排障（**第 6 节尤其重要**）
5. `app/build.gradle.kts` —— 版本、签名、libxposed 三件套依赖
6. `app/src/main/java/io/github/haperwu/modernqq/xposed/QqCompat.kt` —— 兼容层怎么回退
7. `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` 的**头像段**（`:2300-2640`）与 `loadRecentChats():3332` —— 最能体现 QQ 与 TIM 的差异
8. `app/src/main/java/io/github/haperwu/modernqq/data/source/AppDataSources.kt` —— UI 与宿主的数据契约
9. `tools/install_and_enable.sh` + `tools/lspd_enable.py` —— 装机链路

## 最近变更记录

| 提交 | 内容 |
|---|---|
| `a9c7138` | 0.1.2：聊天顶栏去「语音通话」按钮；顶栏「头像+名字」整组居中（Miuix / Material 双 UI）；超长名省略号；版本 0.1.1/2 → 0.1.2/3 |
| `934862d` | docs：记录 0.1.1 发布资产替换 |
| `0e2a8c7` | 0.1.1：补齐交接文档（HANDOFF/TODO/DECISIONS/AGENTS-detail）；`module.prop` 版本号 0.1.0/1 → 0.1.1/2；重打 release 并替换两个仓库的 `ModernQQ-v0.1.1.apk` |
| `a17f162` | 0.1.1：头像补 CDN 兜底（`avatarCdnPath`）+ 群头像 `forceDownloadGroupAvatar` 改用 `nativeAvatarService` |
| `928735b` | 0.1.1：`QqCompat.nativeAvatarService()` 走 `wrapperSession` 修头像链路；表情面板默认「表情」；版本 0.1.0→0.1.1 |
| `1e342fe` | 0.1.0 首个公开提交（253 文件 / 82,703 行），含改名、宿主层、数据桥、品牌资源 |
| `0097a5b` |  GitHub 侧 GPL-3.0 LICENSE 初始提交 |

发布：`3-0.1.2`（两仓库均有 `ModernQQ-v0.1.2.apk`，4,308,693 B，sha256 `cdd598b0eca5baca6b0579d33f6228d58be3ce6e25de3d4389180490ecc7cdcd`，APK 内 `module.prop` 为 `0.1.2`/`3`，签名 `CN=HaperWu, OU=ModernQQ`）。tag 指向提交 `a9c7138`。
历史发布：`2-0.1.1`（4,308,493 B，sha256 `d6d9da64…229c82`）。

## 未提交新功能：我在群里的昵称（2027-01-01 14:37，在群公告确认收到之上叠加，已装机待验收）

> 与「群公告确认收到」同在本地工作区，**未 commit / 未 push**，versionCode 40 / versionName 1.2.1。测试机 `7d047e79` 已 `pm install -r` + 原子替换 Zygisk `payload/{modernqq.apk,classes.dex}`，QQ 已 `force-stop`，请用户从桌面打开 QQ 验收。

### 修复：群公告确认收到 bkn 失败（2027-01-01 14:42，已装机待复测）
- 根因：官方 H5 `window.DB.getBkn()` 在 `qun.qq.com` 域使用 **`skey || p_skey.substring(0, 10)`** 计算 bkn（官方 `detail.bundle.js` `encryptSkey(getCookie("skey") || getCookie("p_skey")?.substring(0,10))`），我们之前传了完整 44 位 `p_skey` 导致 `csrf error`（retcode 100021），部分把 pskey 当 skey 传的组合触发 `login error`（retcode 100000）。
- 修复：`QqBridge.confirmGroupNotice` 改为：
  - Cookie 候选来自 `CookieManager.getCookie("https://qun.qq.com/")` / `"https://web.qun.qq.com/"` 与 `resolveMannounceAuth()`（服务端 `getPskey("qun.qq.com","web.qun.qq.com")` 的 `p_skey`），Cookie 串固定为 `uin=o$u; p_uin=o$u; p_skey=$pSkey`（`qun.qq.com` 的完整 p_skey）或 `skey=$skey`；
  - bkn 哈希 key 用 `pSkey.take(10)` 或完整 `skey`（另外附带 `resolveMannounceAuth` 自带 key 兜底）；
  - `bkn` 同时放在 URL query（`?bkn=`，官方 CSRFToken 拦截器行为）和表单 POST body（`bkn/feed_id/gc`）中；成功（retcode 0）即写缓存并发 `NOTICES` 更新事件。
- 已通过 `compileDebugKotlin`、`package_zygisk.py` 并部署到 `7d047e79`（`pm install -r` + 原子替换 Zygisk payload，`am force-stop` QQ，`logcat -c` 已清旧日志）。请用户从桌面打开 QQ → 群 `1136847965` → 群公告 → 「群公告测试」点「确认收到」。

### 入口与行为
- 群信息页（聊天信息 → 群公告上方）新增「我在群里的昵称」条目（Material `SegmentedListItem` + Badge 图标 + `supportingContent`；Miuix `Card` + `ArrowPreference(summary=)` + `Contacts` 图标，两套同步）。
- 副标题显示当前群昵称（名片为空则显示昵称；尚未拿到成员列表显示「未设置，当前使用 QQ 昵称」）。
- 点击弹出编辑框（Material `ExpressiveInputDialog` / Miuix `GlassInputDialog`），提示「留空则使用 QQ 昵称」，`confirmEnabled = true`（允许留空清除名片恢复 QQ 昵称），最长 60 字。
- 普通成员也能改自己的名片（内核 `modifyMemberCardName(groupCode, selfUid, card, cb)` 服务端按「是否本人或有管理权限」校验，不需要群主权限）。

### 实现细节
- 桥接直接复用已有 `GroupManageSource.setGroupMemberCard(chatId, uid, card)`（`QqBridge.kt` 内调 `modifyMemberCardName`，已从 QQ 9.3.75 `base.apk` 的 `IKernelGroupService` dexdump 核实签名为 `(JLjava/lang/String;Ljava/lang/String;Lcom/tencent/qqnt/kernel/nativeinterface/IOperateCallback;)V`）。
- `Message.kt` 的 `ChatMember` 新增 `cardName: String = ""`；`queryGroupMembersBlocking` 回填 `cardName = card.orEmpty()`，让弹窗预填真实名片而不是回退昵称。
- `QqBridge.setGroupMemberCard` 成功后：
  - `chatInfoCache.remove(chatId)`；
  - `groupMembersCache` 乐观替换该成员 `name/cardName` 并把 `at` 置 `0L`（保留旧 list 防短暂空列表，同时让 `groupMembersFast` 立即触发后台刷新）；
  - 立即广播 `DataUpdate(chatId, Kind.MEMBERS)` 刷新 UI，并在 `0.6s` 后再 `scheduleGroupMembersRefresh(groupCode)` 拉权威成员列表二次广播。

### 改动文件
`Message.kt`、`QqBridge.kt`、`strings.xml`（3 条文案 `my_group_card_title/hint/not_set`）、`ChatInfoMaterial.kt`、`ChatInfoMiuix.kt`（未新增接口，纯复用 `GroupManageSource`）。`HANDOFF.md`、`TODO.md` 已更新。

### 验证
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 29s`（仅原有 warning，无 error）。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；`dexdump` `Lio/github/libxposed/api/` 类数 = 0。
- 产物 sha256：APK 见部署日志 / 本文件命令记录，Zygisk ZIP 见 `package_zygisk.py` 输出；本批 APK 已在测试机原子替换部署并 `force-stop` QQ。

- **「更多服务」修复（15:18）**：用户问「更多服务跳转的为什么是腾讯客服」——原因是 `QqBridge.openNativeService` 旧代码里把 `"more"` 硬编码成了 `https://kf.qq.com/`（占位 URL）。现改为打开 QQ 原生「更多」服务页：`QPublicFragmentActivity` + `public_fragment_class="com.tencent.mobileqq.leba.more.LebaMoreFragment"`（新增 `openNativeLebaMore()`，失败返回 false + 日志）。已真机非点击验证该 Activity/Fragment 直接启动成功并截图 `/tmp/leba-more-test2.png`（标题「更多」，右上角「管理」，含「动态功能」5 项 +「更多功能」结伴/运动/微视/音乐/新闻/视频/文档/应用宝）。`compileDebugKotlin`（12s 成功）与 `package_zygisk.py` 通过（APK sha256 `3193bd56233c812f19d8d5719685cc85b6a6d4b6e099bd3e2f9f42357030a95a`），已 `pm install -r` + 原子替换 payload + force-stop QQ。

## 未提交调整：效率组「腾讯文档 / 腾讯会议 / 微云」改接小程序（2027-01-01 15:50）

> 叠加在「服务」页动态入口改动上，未 commit，versionCode 40 / versionName 1.2.1。已 `pm install -r` + 原子目录替换（`mv payload` → `payload.old` 改名互换，旧 inode 保留给运行中映射、不触发覆盖 SIGSEGV）更新 Zygisk `payload/` 并 `force-stop` QQ。用户从桌面重新打开 QQ 后从 我的 → 服务 → 效率 验收。

### 跳转 schema 与双源证据
- `腾讯文档`（icon `doc`）：`mqqapi://miniapp/open?_atype=0&_mappid=1108338344&_mvid=&_miniapptype=1&_vt=3&via=modernqq`
  - 证据 1：QQ 本机 `PluginListXmlParser` 原生动态插件列表日志 `resName=腾讯文档 ... _mappid=1108338344 ... via=2066_3`。
  - 证据 2：GitHub 多个项目 `https://m.q.qq.com/a/p/1108338344`（含 `/pages/webview/webview?url=...docs.qq.com...` 路径）。
- `微云`（icon `cloud`）：`mqqapi://miniapp/open?_atype=1&_mappid=1107999468&_miniapptype=1&_mvid=&_vt=3&via=modernqq`
  - 证据 1：微云官方小程序源码 `appid: "qq" === e.AppPlatform ? "1107999468" : "wxd574de764a7b7c7f"`。
  - 证据 2：本机 QQ 日志 `MiniAppLauncher: startMiniApp ... url:mqqapi://miniapp/open?_atype=1&_mappid=1107999468&_miniapptype=1` 原生拉起成功记录。
- `腾讯会议`（icon `meeting`）：`mqqapi://miniapp/open?_atype=0&_mappid=wx33fd6cdc62520063&_mvid=&_miniapptype=2&_vt=3&via=modernqq`
  - 腾讯会议公开检索到的是官方微信小程序 `wx33fd6cdc62520063`（5 个独立 GitHub 源，未检索到独立 QQ 数字 appid 小程序）。QQ 原生小程序运行器（`com.tencent.mobileqq:mini3`）支持直接跑微信小程序：QQ 官方 `PluginListXmlParser` 对「购物」（京东 `wx91d27dbf599dff74`）和「腾讯文档」（`wxd45c635d754dbf59`）正是用 `_miniapptype=2` + `wx...` 拉起。故腾讯会议用 `_miniapptype=2` 接入。
  - **待真机验收项**：若腾讯会议小程序在微信专属 API（登录/跳转）上拒绝 QQ 运行环境，点该格子需看是否弹小程序加载失败；届时可改接 QQ 内 H5 或找官方数字 appid。其余 `doc`/`cloud` 为纯 QQ 数字 appid 原生小程序。

### 改动与验证
- 只改 `QqBridge.kt`：`openNativeService` 对 `doc`/`meeting`/`cloud` 先走 `openNativeServiceJumpUrl(schema)`（`mqqapi://` 经 QQ `JumpActivity` 原生路由），失败回退原 `QQBrowserActivity` H5（新增私有辅助 `openMiniAppService` / `openNativeServiceWebUrl`）。UI 文案与 Material/Miuix 共用 `ContentRepository` 无需改动。
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 12s`。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；`dexdump` `Lio/github/libxposed/api/` = 0。
  - APK sha256 `245db8b23eee96877192030054d6d5c1c1b262ca8619e18dadc20d52527a6a2f`（4,944,701 B）。
  - Zygisk ZIP sha256 `e0535f574ed3da72058d5b01e9834e5cb57ca3435f870378f749e22ec92a78e4`。
- SELinux 排坑：从 `/data/local/tmp` `cp -a` 进 modules 目录的文件会带 `shell_data_file` 标签，QQ 的 `untrusted_app` 域可能拒绝加载；已 `chown -R root:root` 并用 `chcon` 对齐 `zygisk/arm64-v8a.so` 的标签（注意 toybox `chcon` 不支持 `--reference`，要 `ls -Z | awk '{print $1}'` 取标签后显式传入），现全部 `u:object_r:system_lib_file:s0`。
- 排坑记录：Zygisk ZIP 内 payload 路径是 `payload/classes.dex`、`payload/modernqq.apk`、`payload/liblsplant.so`（不是 `payload/module.apk`）。更新模块目录用 `mkdir 新目录 → cp → mv 旧目录 payload.old → mv 新目录 payload` 原子换目录。

## 未提交修复：小程序「schema 签名校验失败」改 MiniSDK appId 直启 + 订阅号 `tim_30_0` 取证（2027-01-01 16:10）

### 1. 小程序打不开根因（用户实测 16:04 logcat 实锤）
- `mqqapi://miniapp/open?_mappid=...` 在 QQ 内部走 `MiniAppController.startAppByLink` → `LightAppSvc.mini_app_info.GetAppInfoByLink`（Link 模式），服务端校验链接 `_sig` 签名；不带合法 `_sig` 时报 `retCode=-101300008 errMsg=schema签名校验失败` 并弹 `DangerousPersonToastUtils`。
- **正确解法**：按 appId 直启 `com.tencent.qqmini.sdk.MiniSDK.startMiniApp(Activity, String appId, int scene, String entryPath, String envVersion, LaunchParam, ResultReceiver)`（从 DEX 核对：它打日志 `minisdk-start_MiniSDK: startMiniApp appId:`，往 Intent 塞 `key_appid` 交给 `MiniFragmentLauncher`，不走 `startAppByLink`，不需要 `_sig`）。
- `QqBridge.openMiniAppService(icon, appId, fallbackWebUrl)` 已改为反射调用该 7 参（或 6 参）重载，处理 static 或单例字段实例，`appId`：doc=`1108338344`、cloud=`1107999468`、meeting=`wx33fd6cdc62520063`；调用抛异常才回退 `QQBrowserActivity` H5。已 `package_zygisk.py`（成功，ZIP sha256 `77b64478002d89fe06136170827242a3c5eb2b9a46eed010754236bdb32021ad`）+ `pm install -r` + 原子替换 Zygisk `payload/`（保留 `u:object_r:system_lib_file:s0` 标签）+ `am force-stop` QQ。
- 运维教训：`adb shell "su -c 'cd /data/local/tmp/X ... rm -rf /data/local/tmp/X ... pm install ...'"` 删掉了 shell 当前工作目录，导致后续 `pm` 报 `getcwd failed: No such file or directory` 退出（exit 134）；以后 su 命令先 `cd /` 且不 `cd` 进待删目录。

### 2. 订阅号/公众号显示为「订阅号」且打不开（用户 m05304 报告，仍在定位中）
- 实锤会话：`chatType=30`（NTKernel `PublicAccountSubscribeFolder` 聚合文件夹），`peerUid=""`、`peerUin=0` 被拼成 `tim_30_0`；点击进普通聊天页拉不到消息、弹输入法。NTKernel `SetFolderLocalHasRead` 支持 `chat_type=30, peer_id=""` 文件夹已读（我们的 `setChatUnread` 因 `peerUid` 空自己提前拒绝，日志 `contact unavailable (peerUid=)`）。
- `RecentContactInfo` 除标准 getter 外还有 `getId(): String`、`getContactId(): Long`、`getNestedSortedContactList(): ArrayList`。
- 上次诊断误插进了群助手/群列表 mapper（`s` 4282 行，不进主消息列表），已移除并移到真正的 `mapRecentContact`（4933 行起，`chatType == 30` 时打 `subscribeFolder info: cls=... id=... contactId=... nestedSize=... first=[ct=... uid=... ...]`）。下次 QQ 启动加载会话列表会自动打这条日志（约 10s 周期刷新也会打），拿到字段后再定具体跳转实现（Material/Miuix 同步）。

## 原生动 态入口搬到「服务」页实现记录（含 QQ 农场，关联 issue #8，已随 v1.2.2 发布）

> 代码在本地工作区（叠加在「群公告确认收到」「我在群里的昵称」之上，均未 commit），versionCode 40 / versionName 1.2.1。已通过 `pm install -r` + 原子替换 Zygisk `payload/` 装机并 force-stop QQ，等用户从桌面打开验收。

### 需求来源与取证
- 用户给 `/sdcard/dt.jpg`（本地副本 `/tmp/dt.jpg`）：QQ 原生「动态」页截图，含 **空间动态、游戏中心、小游戏、QQ经典农场、小说与动漫** 五个入口；要求把里面的控件搬到 ModernQQ「服务」页里，并说明包含 QQ 农场可报告到 issue #8。
- 关键发现：`QQ经典农场` 字符串不在 QQ DEX 里，是服务端下发的动态插件配置；QQ 本地 `files/kt_disk_cache/`（本次命中文件 `e84cee26718607f7d5c2f76637e9a71e`）缓存了原生「动态」页每个入口的跳转 URL（protobuf 结构：中文名称 + 图标 URL + 跳转 URL 字段）。
  - `QQ经典农场`：插件 key `mofangfarm`，小程序 appid **`1112386029`**，跳转 `mqqapi://miniapp/open?_atype=1&_mappid=1112386029&_miniapptype=1&_mvid=&_vt=3&via=dynamic&_sig=...`。
  - `空间动态`：`mqqapi://qzoneschema?schema=bXF6b25lOi8vYXJvdXNlL2FjdGl2ZWZlZWQ/bG9naW5mcm9tPTE=`（解码即 `mqqzone://arouse/activefeed/loginfrom=1`）。
  - `小游戏`：`mqqapi://kuikly/open?page_name=mini_game_home&version=1&src_type=web&bundle_name=mini_game&kr_turbo_display=1&kr_fast_json=1&from=active`。
  - `游戏中心`：`mqqapi://app/action?src_type=app&version=1&pkg=com.tencent.mobileqq&cmp=com.tencent.gamecenter.activities.GameCenterActivity&url=...`。
  - `小说与动漫`：`https://club.vip.qq.com/transfer?...&page_name=vas_qqvip_novel_book_store`（Kuikly 页面）。

### 改动文件
- `ContentRepository.kt`：`serviceGroups` 顶部新增分组 `动态`（`s13 空间动态(qzone)`、`s14 小游戏(minigame)`、`s15 QQ经典农场(farm)`、`s16 小说与动漫(novel)`）；原有「常用」里的 `游戏中心` 保留不重复加。
- `ServicesScreen.kt`：`serviceIcon` 新增 `qzone`（Star）/ `minigame`（PlayArrow）/ `farm`（Home）/ `novel`（Description）映射；`ServicesMaterial` 与 `ServicesMiuix` 本就共用 `filterServiceGroups` 和 `serviceIcon`，自动同步展示与搜索过滤。
- `QqBridge.openNativeService`：新增 `qzone`/`minigame`/`farm`/`novel` 分支，并把 `game` 改为走原生 GameCenter（原 `https://game.qq.com` 仅作兜底）。
  - `dynamicJumpUrl(label, fallback)`：扫描 QQ `files/kt_disk_cache/` 最近修改的小文件，定位中文 label 后用 protobuf varint 长度前缀解析紧随的跳转 URL（`parseProtoJumpUrlAfter`，已在本地用设备真实缓存字节离线验证 5 项全部 100% 精确命中，不串下一项）。读不到回退硬编码官方 URL。
  - `openNativeServiceJumpUrl(url)`：`mqqapi://`/`mqqzone://` 调已有 `openArkJumpUrl`（走 QQ `JumpActivity` 原生路由）；`http(s)` 走 QQ `QQBrowserActivity`。失败返回 `false` + 打日志不抛到 UI。

### 验证与 issue #8 回帖
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 11s`。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；APK sha256 `51c8c05306e330ee07430611c5994601bc723b95e3d23c7b817ba40515b4710b`；Zygisk ZIP sha256 `2a01f09c76afdd15c576a364ae24be0e76e9bcdd1b00394153115c1e460672f0`；`dexdump` `Lio/github/libxposed/api/` = 0。
- 已在 GitHub issue #8 发表评论（说明农场小程序 appid/schema 与服务页整合，说明随下一版发布请楼主复测），标签由 `needs-info` 改为 `needs-verification`。
- 附带好消息：14:53 用户已实测「群公告确认收到」成功，logcat 显示两条公告（fid `5decc243...61b05` 与 `...6fa50900`）在 bkn 取 `p_skey` 前 10 位后最终返回 `retcode=0`！

- **测试机 Zygisk 模块显示版本未变已修正（18:03）**：原因：日常验证只原子替换了 `/data/adb/modules/modernqq_zygisk/{payload,zygisk}`，漏改同目录 `module.prop`（停留在 `version=v1.2.1` / `versionCode=40`），KernelSU/Magisk 列表正是读 `module.prop`。**运维教训**：热替换 payload 时必须连同 `module.prop` 一起同步（或直接 `ksud module install`）。现已从发布的 `ModernQQ-v1.2.2-zygisk.zip` 同步 `module.prop` + `payload/` + `zygisk/` 并重装发布版 `ModernQQ-v1.2.2.apk` + force-stop QQ：设备上 `module.prop` 为 `v1.2.2`/`41`，`classes.dex`、`arm64-v8a.so` 与 APK 的 sha256 均与发布 ZIP/APK 逐字节一致。

## 未提交新功能：设置页「拍照后自动删除照片」开关（2027-01-01 18:45，已装机待验收）

> 用户请求（m05795）：「拍照后会把照片保存到本地，在设置自动删除加开关」。代码在本地工作区，**未 commit / 未 push**，versionCode 41 / versionName 1.2.2（本次只改工作区并装机到测试机）。

### 行为与实现
- 原有行为：`ChatDetailScreen.cameraLauncher`（`ActivityResultContracts.TakePicture`）拍照成功后固定 `handlePickedImage(uri, deleteSource = true)`，把 QQ 预创建的 MediaStore 条目（`M3TIM_*.jpg`，落在系统相册默认图片目录）复制进聊天缓存后立刻 `contentResolver.delete` 删除，用户不可控。取消/失败仍始终清理预创建空条目。
- 新增设置开关：**拍照后自动删除照片**（`autoDeleteCameraPhoto`，偏好 key `auto_delete_camera_photo`，**默认开启=true 保持原行为**；关闭=false 时拍照照片保留在系统相册，聊天发送仍用缓存副本）。
- 位置：「我的 → 设置」的聊天设置分组中，紧跟「聊天顶栏显示对方头像」之后（双击加一/聊天顶栏头像同一卡片），Material `SegmentedSwitchItem` 与 Miuix `CardItem("autoDeleteCameraPhoto")` + `SwitchPreference` 同步添加，图标用 `Icons.Filled.Delete`。

### 改动文件
- `data/repository/SettingsRepository.kt`、`SettingsRepositoryImpl.kt`：新增 `var autoDeleteCameraPhoto: Boolean`（key `auto_delete_camera_photo`，默认 `true`；宿主内经 `ModuleContext` 的 `HostSettingsPrefs` 同步写 QQ 本地 `modernqq_host`）。
- `ui/screen/settings/SettingsUiState.kt`（`autoDeleteCameraPhoto: Boolean = true` 与 `SettingsScreenActions.onSetAutoDeleteCameraPhoto` 默认 `{}`，不破坏 `NotificationOptionsScreen` 的构造）、`ui/viewmodel/SettingsViewModel.kt`（`refresh` 读取 + `setAutoDeleteCameraPhoto`）、`SettingsScreen.kt`（回调绑定）。
- `ui/screen/settings/SettingsMaterial.kt`、`SettingsMiuix.kt`：两套 UI 同步加开关项与 `Delete` 图标导入。
- `app/src/main/res/values/strings_settings.xml`：`settings_auto_delete_camera_photo` / `settings_auto_delete_camera_photo_summary`（注意设置文案集中在此文件而非 `strings.xml`）。
- `ui/screen/chat/ChatDetailScreen.kt`：拍照成功回调改为 `handlePickedImage(uri, deleteSource = runCatching { SettingsRepositoryImpl().autoDeleteCameraPhoto }.getOrDefault(true))`（回调时实时读最新设置，无需注册 listener）。

### 验证与装机
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 6s`。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；`module.prop` 保持 `v1.2.2`/`41`（本次未 bump 版本）。
- 已 `pm install -r`（Success）+ 同步替换 `/data/adb/modules/modernqq_zygisk/{payload,zygisk,module.prop}`（这次连同 `module.prop` 一起更新，遵守教训）+ `am force-stop com.tencent.mobileqq`。
- 工作区构建产物 sha256：APK `17285536f1f3f99d118482dc05cb4e9e2f765294a8a8aecc8a21787cbe6d0e8d`，ZIP `652b56c03285447db3251f606ace1ad139718c8c8bb12dac8b8474c6f4238b0c`（本地工作区构建，非 Release 发布包，GitHub Release v1.2.2 未变）。
- 测试机共享偏好可用 `su -c 'grep auto_delete_camera_photo /data/user/0/com.tencent.mobileqq/shared_prefs/modernqq_host.xml'` 核对开关落盘。

## 未提交新功能：图片查看器「转发」与「编辑（QQ 原生图片编辑器）」（2027-01-01 18:55，已装机待验收）

> 叠加在本地工作区（含上一轮「拍照后自动删除照片」开关），未 commit / 未 push，GitHub v1.2.2 Release 不变。versionCode 41 / versionName 1.2.2。

### 实现方式（Material / Miuix 同步）
- **转发**：`ChatImageMaterial` / `ChatImageMiuix` 右上工具栏在「九宫格」前各加「转发」（Share 图标）与「编辑」（铅笔图标），`ChatImageScreen` 的 `ChatImagePage` 注入回调：
  - 转发：`item.msgId != 0L && item.chatId.isNotBlank()` 时 `navigator.push(Route.Forward(srcChatId = item.chatId, msgIds = listOf(item.msgId), preview = ...))`，复用现有选人转发页（与气泡长按转发同一逻辑）；独立 App 或 `msgId==0` 弹 Toast `chat_forward_unsupported`。
- **编辑（调 QQ 原生图片编辑器）**：复用仓库已有的桥接链路（`QqBridge.canStartNativeImageEdit` / `startNativeImageEdit` → `QRoute.api(IAELaunchEditPic).startEditPic` → `UiHost.startActivityForResult`，结果经 `UiHost.dispatchActivityResult` / `handleNativeImageEditResultIntent` 回填 `LiveEvents.imageEditResults`）：
  - 点「编辑」→ IO 取当前可用原图路径（`savePath` 本地存在即用，否则 `loadChatImageOriginal` 下载原图）→ `source.startImageEdit(item.chatId, editPath, autoSendWhenUnhandled = false)`。
  - 新增桥接参数 `autoSendWhenUnhandled`（接口 `MessageSource.startImageEdit` 默认 `true` 保持聊天页选图编辑既有「无订阅者直接发送」行为；`QqBridge.PendingImageEdit` 携带该标志，`finishNativeImageEdit` 在 `autoSendWhenUnhandled=false` 且无 UI 订阅者时**只保留 LiveEvents 暂存结果，绝不未经确认直发**）。
  - 启动成功后导航回该 `chatId` 的 `ChatDetailScreen`（已在返回栈则 `popUntil` 直达避免重复 key，否则 `pop()` 再 `push`）：`ChatDetailScreen` 既有 `takePendingImageEditResult` + `imageEditResults` 订阅自动把编辑后的图片放进**输入框下方待发送预览条**，由用户确认发送。失败弹 Toast `chat_image_edit_launch_failed`。

### 改动文件
`MessageSource`（`AppDataSources.kt`）、`QqBridge.kt`、`strings.xml`、`ChatImageScreen.kt`、`ChatImageMaterial.kt`、`ChatImageMiuix.kt`。

### 验证
- `./gradlew :app:compileDebugKotlin` → `BUILD SUCCESSFUL in 23s`。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；APK sha256 `f8aa48a505342998ab87e24c846131776c85b45c3d45b1a59794cea09f678175`，Zygisk ZIP sha256 `a6632339ba0649bcde29d30ac42225f2104b566ccd1b9e84a18282db31274ebd`。
- 已 `pm install -r`（`Success`）+ 原子替换 Zygisk `payload`/`zygisk`/`module.prop` + `am force-stop com.tencent.mobileqq`；等用户从桌面打开 QQ 验收转发选人页与编辑后回聊天输入框预览。

## 最新发布：v1.2.2（versionCode 41，2027-01-01 17:35 已发布）

- **提交与标签**：release commit `068067f`（`release: v1.2.2 (versionCode 41)`），tag `41-1.2.2` 已推送 `HaperWu/ModernQQ`，`origin/main` 同步至 `068067f`（发布记录 docs 提交见 git log）。
- **GitHub Release**：<https://github.com/HaperWu/ModernQQ/releases/tag/41-1.2.2>
  - `ModernQQ-v1.2.2.apk`（4,951,209 B，sha256 `e5f3ed68fe83a175f8e316ba28fccf5e07950310a62d2b18e1bb4c80b5465689`）
  - `ModernQQ-v1.2.2-zygisk.zip`（9,475,757 B，sha256 `77c0b51f019a621ac7824fe3dd06cff6afaf880e16dc94435fb5dc7a569c7820`）
  - 远端 API 核对 `digest=sha256:...` 与本地完全一致；LSPosed 官方镜像仓库 `Xposed-Modules-Repo/io.github.haperwu.modernqq` 已自动同步 tag `41-1.2.2` 与 `ModernQQ-v1.2.2.apk`（大小一致 4,951,209 B）。
- **构建与检查**：`./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL；`python3 tools/package_zygisk.py` 成功（内部含 `assembleRelease`）；`module.prop` 已同步 `version=v1.2.2` / `versionCode=41`（模块 App `module.prop` 为 `version=1.2.2`/`versionCode=41`）；`dexdump` 检查 `Lio/github/libxposed/api/` 类数为 `0`。
- **本版包含内容**：此前 v1.2.1 后全部未提交工作均已包含并推送：
  - 群公告「确认收到」（`announce_setread` + `p_skey` 计算 `bkn`，详情页确认按钮与确认状态，Material/Miuix 同步）。
  - 「我在群里的昵称」查看与修改入口（`my_group_card_*` strings，`ChatInfoMaterial`/`ChatInfoMiuix` + `QqBridge`）。
  - 「我的 → 服务」顶部「动态」分组（空间动态、小游戏、QQ经典农场 appid `1112386029`、小说与动漫），游戏中心改原生路由；已在 issue #8 回帖并把标签从 `needs-info` 改为 `needs-verification`（提醒下一版可测，现在随 v1.2.2 已发布）。
  - 腾讯会议恢复原 `mqqapi://miniapp/open` 小程序跳转；腾讯文档（`1108338344`）/ 微云（`1107999468`）主线程 MiniSDK 直启 + `https://m.q.qq.com/a/p/{appId}` 官方短链回退。
  - 公众号文件夹（`chatType=30`）：名称「公众号」、`#0088FE` 蓝圆底白方页双横线图标（`PublicAccountAvatar.kt` / `ChatAvatar` `public_account` 分支）、点击进 `QPublicFragmentActivity`（带 `public_fragment_class=...ServiceAccountFolderListFragment`，回退 `ServiceAccountFolderActivityNew`）、长按标已读跳过防崩。

## 群公告「确认收到」实现记录（已随 v1.2.2 发布）

> 代码在本地工作区，**未 commit / 未 push**。versionCode 40 / versionName 1.2.1。测试机 `7d047e79` 已通过 `pm install -r` + 原子替换 Zygisk `payload/` 方式装机，QQ 已 `force-stop`，等用户从桌面打开 QQ 验收（未模拟点击）。

### 官方接口来源（已核对 QQ H5 官方前端包）
- 接口来自 QQ 官方群公告 Vue 包 `/tmp/mannounce-detail.js`（资源 `https://pub.idqqimg.com/qqmobile/announce/detail.bundle.js`）：
  - 确认收到：`POST https://qun.qq.com/cgi-bin/qunapp/announce_setread`，`application/x-www-form-urlencoded`，参数 `bkn=<skey_hash_cookie>&feed_id=<fid>&gc=<群号>`。
  - 补充接口（本次未做 UI 按钮，只记录）：`announce_remindread`（群主/管理提醒未确认人）、`announce_unread`（未确认名单，`start/num/type/bkn/feed_id/gc`）。
- 公告列表 `https://web.qun.qq.com/cgi-bin/announce/list_announce`（`qid/bkn/ft=23/s=-1/n=2/i=1/ni=1`）返回字段：
  - `settings.confirm_required`（`0` 普通 / `2` 需确认）→ `GroupNotice.confirmRequired`
  - `is_read`（`1` 已确认 / `0` 未确认）与 `read_num`（已确认人数）→ `GroupNotice.isConfirmed` / `confirmCount`；发布者本人（`u` == 当前账号 uin，`myUin`）视为已确认。
  - `fid` 单独存 `GroupNotice.fid`（原 `id` 仍保持 `"web_<fid>"` 以兼容详情页匹配）。

### 改动文件
- `Message.kt`：`GroupNotice` 新增 `confirmRequired/isConfirmed/confirmCount/isMine/fid`（均有默认值，不影响其它构造点）。
- `AppDataSources.kt`：`ChatSource.confirmGroupNotice(chatId, fid): Boolean` 默认实现返回 `false`。
- `QqBridge.kt`：
  - `parseWebFeed` 解析上述字段；提取 `jsonAnyLong(JSONObject, key)` 兼容接口返回字符串数字。
  - `confirmGroupNotice`：IO 线程取 QQ `MobileQQ` cookie → 提取 `bkn` → POST `announce_setread` → 检查返回 `retcode == 0`（含 `code == 0` 兼容）→ 更新 `groupNoticeCache` 该项 `isConfirmed=true`、`confirmCount+1` 并刷新时间戳 → `LiveEvents.emitDataUpdate(DataUpdate(chatId, Kind.NOTICES))`。桥接异常返回 `false` 打日志不抛到 UI。
  - 点确认后同时让公告缓存失效为 5 秒短 TTL（`System.currentTimeMillis() - 4_994L`）以便随后服务端权威值回写。
- `strings.xml`：6 条新文案（确认收到/确认中…/你已确认/已确认收到/确认失败请稍后重试/已确认 %1$d 人）。
- UI（Material 与 Miuix 同步改）：
  - `ChatNoticeScreen.kt`：列表维护 `confirmingIds`，新增共享纯函数 `canConfirmNotice`（需确认 && 未确认 && 非本人发布）、`noticeConfirmStatusLabel`、挂起函数 `confirmNoticeById`（成功 Toast「已确认收到」，失败 Toast「确认失败，请稍后重试」）。
  - `ChatNoticeMaterial.kt` / `ChatNoticeMiuix.kt`：需要确认的公告卡片底部新增状态文字 + 「确认收到」TextButton。
  - `ChatNoticeDetailScreen.kt` / `ChatNoticeDetailMaterial.kt` / `ChatNoticeDetailMiuix.kt`：详情页底部新增确认状态文字与全宽/按钮（成功即更新本地 `notice` 为已确认并 `load()` 刷新）。

### 构建与验证
- `./gradlew :app:compileDebugKotlin --console=plain` → `BUILD SUCCESSFUL in 12s`（仅原有 warning，无 error）。
- `python3 tools/package_zygisk.py` → `PKG_EXIT=0`；APK sha256 `c669110f3bb6ce302529b2be9f219ab9f6d01d8025a7ca391ae7dddc94154787`；Zygisk ZIP sha256 `ec51d55c72a5bc820122c2a5ab110a9185ab08e4eda5330a5001dd8da83e6840`；`dexdump` 查 `Lio/github/libxposed/api/` = 0。
- 下一步验收：用户从桌面打开 QQ → 进入群 → 群信息 → 群公告：找一条需要确认收到的公告点「确认收到」，看状态是否变为「你已确认」、`confirmCount` +1、重进或下拉刷新后保持已确认（只有点真实「确认收到」按钮才写服务端，不会误点）。如测试群没有需确认公告，可在群主/管理账号下用带确认的公告测试。

