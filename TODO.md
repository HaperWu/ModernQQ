# TODO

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
