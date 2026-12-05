# TODO

## 正在进行
- [x] **发布 v0.1.3** ✅ 2026-12-05 17:09 完成
  - 版本：`versionCode 4` / `versionName 0.1.3`（`app/build.gradle.kts:84-85`）+ `module.prop` `version=0.1.3`/`versionCode=4`
  - 内容：联系人详情「语音通话 / 视频通话」直接拉起 QQ 原生通话 + 桥接 `launched` 判定修复
  - 构建：`./gradlew :app:assembleRelease --console=plain --rerun-tasks` BUILD SUCCESSFUL in 1m 23s，产物 4,310,161 B
  - 签名：`CN=HaperWu, OU=ModernQQ`，SHA-256 `6eb546da…f6c7c3`（正式签名）
  - sha256：`3360bb3aea0d619573194e2847d4b315601580e3f7ae09f7cb9b37a655b6de9a`；下载回本地复算一致 ✅
  - 提交：`466ed5e`「0.1.3：联系人详情通话接 QQ 原生 AV 界面 + 桥接成功判定修复」，已 push `origin/main`
  - 发布：tag `4-0.1.3`，两仓库均有 `ModernQQ-v0.1.3.apk`（4,310,161 B）
    - https://github.com/HaperWu/ModernQQ/releases/tag/4-0.1.3
    - https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/4-0.1.3
  - 装机冒烟：`adb install -r` Success + LSPosed db 路径已更新；`dumpsys package` 显示 `versionName=0.1.3`；点「语音通话」→ `com.tencent.av.ui.AVActivity`，日志 `raw=false launched=true`；挂断正常回 ModernQQ，FATAL 计数 0

- [x] **联系人详情「语音通话 / 视频通话」接 QQ 原生通话** ✅ 2026-12-05 16:22 装机真机复验通过
  - 起因：用户「联系人详情『打电话』直接调用QQ原生电话即可」——原来两个按钮都只弹「敬请期待」Toast
  - `ContactDetailScreen.kt` 新增 `onStartCall: (Boolean) -> Unit` 走 `AppDataSources.callSource`；Material/Miuix 的 `onCall` 由 `() -> Unit` 改为 `(Boolean) -> Unit`，语音传 `true`、视频传 `false`
  - 桥接修复（`QqBridge.kt`）：`ChatActivityUtils.h0` 在 QQ 9.2.55 上拉起了 AVActivity 却返回 `false` → 新增 `awaitCallUiLaunch()` 用 `Application.registerActivityLifecycleCallbacks` 记录的最近 resume 类名兜底，`launched = ok || awaitCallUiLaunch()`
  - 真机：语音 → `com.tencent.av.ui.AVActivity`「正在呼叫 HaHa」✅；视频 → AVActivity + 摄像头画面 ✅；日志 `raw=false launched=true`；挂断正常回详情页，无 FATAL
  - 试错（勿重犯）：`ActivityThread.mActivities` 反射被新版 Android 隐藏 API 限制挡住，判不出 AV 界面，必须用公开 lifecycle 回调

- [x] **发布 v0.1.2** ✅ 2026-12-05 15:32 完成
  - 版本：`versionCode 3` / `versionName 0.1.2`（`app/build.gradle.kts:84-85`）+ `module.prop` `version=0.1.2`/`versionCode=3`（此前滞后于 build.gradle）
  - 构建：`./gradlew :app:assembleRelease --console=plain --rerun-tasks` BUILD SUCCESSFUL in 1m 27s，产物 4,308,693 B
  - 签名：`CN=HaperWu, OU=ModernQQ, O=ModernQQ, L=Beijing, ST=Beijing, C=CN`，SHA-256 `6eb546da…f6c7c3`（正式签名，非 debug）
  - sha256：`cdd598b0eca5baca6b0579d33f6228d58be3ce6e25de3d4389180490ecc7cdcd`；下载回本地复算一致 ✅
  - 提交：`a9c7138`「0.1.2：聊天顶栏去语音通话按钮 + 头像名字整组居中 + 超长名省略号」，已 push `origin/main`
  - 发布：tag `3-0.1.2` 指向 `a9c7138`，两仓库均有资产 `ModernQQ-v0.1.2.apk`（4,308,693 B）
    - https://github.com/HaperWu/ModernQQ/releases/tag/3-0.1.2
    - https://github.com/Xposed-Modules-Repo/io.github.haperwu.modernqq/releases/tag/3-0.1.2
  - 坑：`gh release create --target <sha>` 会报 `HTTP 422 Release.target_commitish is invalid`，去掉 `--target` 即可（默认取当前分支 HEAD）
  - 坑：`gh release create <tag> <apk>` 会把资产名取成文件名 `app-release.apk`，须先 `cp` 成 `ModernQQ-v0.1.2.apk` 再上传

- [x] **头像目视验收** ✅ 2026-12-05 14:15 完成
  - 日志证据：`loadRecentChats: 7 conversations, avatars=6, c2cAvatars=5/6, groupAvatars=1/1`、`loadContacts: 3 friends, avatars=3`
  - 结果：消息列表 6/7 有头像、联系人 3/3、我的 1/1、群头像 1/1，全部正常
  - 剩余占位（经用户确认均为对方本身无头像，不是缺陷）：「QQ用户(0)」= 我的关联QQ账号；群成员 `,,`（QQ 3753519061）、`Clark`（文字头像）
  - 截图存档：`docs/screenshots/2026-12-05-{msglist,contacts,profile,groupmembers}-ok.png`（该目录被 `.gitignore` 排除）
- [x] **表情面板默认页验收** ✅ 2026-12-05 14:15 完成
  - 默认落在「表情」页，「最近使用」8 个 + 「超级表情」32 个全部渲染（`sysFace: loadSystemFaces count=166 withImage=155`）
  - 插入输入框、删除、切换「表情包」tab 均正常
  - 截图：`docs/screenshots/2026-12-05-emoji-default.png`
- [x] **聊天详情顶栏去掉「语音通话」按钮** ✅ 2026-12-05 14:55 装机真机复验通过
  - 改动：`ChatDetailMaterial.kt` / `ChatDetailMiuix.kt` 顶栏 `actions` 只留「更多」，顺带删掉不再使用的 `comingSoon` lambda（纯删除 25 行，0 行新增）
  - 编译：`./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL in 4s；`./gradlew :app:assembleRelease` BUILD SUCCESSFUL in 1m 1s（4,306,393 B）
  - 装机：`adb install -r` Success（14:53:14），LSPosed db 里 APK 路径已更新为新 `/data/app/~~E1HmF7.../base.apk`，`enabled=1`、scope `com.tencent.mobileqq`
  - 真机结果：单聊（Haper）顶栏只剩「⋮」，语音通话图标消失 ✅；点「⋮」正常进聊天信息页（置顶/免打扰/查找记录/清空/投诉/删除好友 全在）✅；群聊（PenOSCrack 交流群）顶栏仍是「⋮」不变 ✅；logcat 无 FATAL，`loadRecentChats: 7 conversations, avatars=6` 正常
  - 截图：`docs/screenshots/2026-12-05-chat-topbar-nocall.png`（顶栏区域裁图）
- [x] **聊天页顶栏「头像 + 名字」整组居中 + 超长名省略号** ✅ 2026-12-05 15:25 装机真机复验通过
  - 起因：用户「聊天顶栏 名字头像未居中」→ 追加「标题名称可以被截断」
  - 问题实测：改前 Miuix 单聊标题块 `[459,180][621,251]` 中心 540（标题自身居中），但头像块 `[303,150][435,282]` 挂在标题左边缘 → 整组中心 **462**，偏左 78px
  - `ChatDetailMiuix.kt`：`ChatTopBarTitleWithAvatarMiuix` 的 `MultiContentMeasurePolicy` 改为整组居中（`groupWidth = avatarSizePx + gapPx + title.width`，`groupLeft = ((maxWidth - groupWidth) / 2).coerceAtLeast(0)`）
  - `ChatDetailMaterial.kt`：原本左对齐且长名截断，改为 `TopAppBar(title = {})` + 自绘 overlay `ChatTopBarTitleOverlayMaterial`（`fillMaxWidth` + `contentAlignment = Center` + `padding(horizontal = 48.dp)`），标题用 `Modifier.weight(1f, fill = false)` 使超长走 `TextOverflow.Ellipsis`
  - 试错记录（勿重犯）：`CenterAlignedTopAppBar` 长名整组中心 570（右偏 30px，因 title 在扣除返回键后的剩余区居中）；title 内放 `fillMaxWidth` 的 Box 仍偏 60px
  - 编译：`./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL in 3–4s；`./gradlew :app:assembleRelease` BUILD SUCCESSFUL in 1m 2s
  - 真机结果：Miuix 单聊整组 `[381,150][699,251]` 中心 **540** ✅；Miuix 群聊中心 540 ✅；Material 群聊整组 `[174,156][906,258]` 中心 **540** ✅；`wm size 480x2376` 压窄验证长名变「PenOSCrack…」不压按钮，验后 `wm size reset`；logcat 无 FATAL
  - 截图：`docs/screenshots/2026-12-05-chat-topbar-centered.png`
- [x] **GitHub 发布 v0.1.1（含替换错误资产）** ✅ 2026-12-05 14:37 完成
  - 提交 `0e2a8c7` 补齐交接文档 + `module.prop` 对齐 `0.1.1`/`2`，已 push 到 `origin/main`
  - tag `2-0.1.1` 从 `928735b` 移到 `0e2a8c7`（`PATCH /git/refs/tags/2-0.1.1`，`git push` 到 github 会超时，别用）
  - **原发布资产是坏的**：`ModernQQ-v0.1.1.apk`（sha256 `24061eab…`）里打包的 `module.prop` 仍是 `0.1.0`/`1`，LSPosed 会显示成旧版本
  - 已重打 `./gradlew :app:assembleRelease --rerun-tasks`（BUILD SUCCESSFUL in 1m 22s），新包 sha256 `d6d9da64…229c82`，APK 内 `module.prop` 为 `0.1.1`/`2`
  - 两个仓库的资产均已替换：`HaperWu/ModernQQ`、`Xposed-Modules-Repo/io.github.haperwu.modernqq`

## 待办（按优先级）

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
