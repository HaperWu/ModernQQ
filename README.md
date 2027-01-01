# ModernQQ

用自写的 **Jetpack Compose** 界面接管 **QQ（NT 架构，`com.tencent.mobileqq`）** 官方 UI 的 LSPosed / Zygisk 双模式模块。
同一个 APK 既是**独立 App**（不装模块也能直接安装预览完整 UI，走示例数据），也是 **LSPosed 模块**
（在 QQ 进程内挂载 Compose 根界面，数据来自 QQ 内核 / QRoute）。

> **项目定位**：不做「外观彩蛋」也不做「小修小补」，而是把 QQ 的界面层整体换成一套自己写的 Compose UI——
> 页面结构、导航、弹层、主题全部由本项目控制，QQ 只作为数据与能力内核。
>
> **宿主基线**：QQ **9.3.75**（versionCode 16580），实测环境 Android 14+ / LSPosed（libxposed API 102）。
> 换 QQ 版本请先过一遍 [docs/QQ适配.md](docs/QQ适配.md) 的升级检查清单。

---

## 目录

- [上游与许可](#上游与许可)
- [两套 UI](#两套-ui)
- [安装与启用](#安装与启用)
- [构建](#构建)
- [功能状态](#功能状态)
- [目录结构](#目录结构)
- [文档](#文档)

## 上游与许可

> **改自 upstream**：本仓库 fork 自 **[taoxike/ModernQQ](https://github.com/taoxike/ModernQQ)**（v1.1.3，提交 `afa1809`），并在其基础上继续开发；以下功能与修复均为本分支新增。

本项目 fork 自 **[Material3Tim](https://github.com/linx3141/Material3Tim)**（作者 [@linx3141](https://github.com/linx3141)），
在其「自写 Compose UI 接管 TIM 界面」的架构与桥接实现之上，把宿主从 TIM（`com.tencent.tim`）换成 QQ
（`com.tencent.mobileqq`），并继续维护。

- **原项目**：<https://github.com/linx3141/Material3Tim>
- **原作者**：linx3141（架构、双 UI 体系、QQ/TIM 内核桥接的原始实现均来自上游）
- **许可证**：**GPL-3.0**，见仓库根目录 [LICENSE](../LICENSE)；本项目所有新增/修改代码同样以 GPL-3.0 发布，
  再分发时请保留原作者署名与本许可证说明。
- **第三方组件**：界面设计参考 [KernelSU Manager](https://github.com/tiann/KernelSU)（GPL-3.0）与
  [Miuix](https://github.com/miuix-kotlin-multiplatform/miuix)（Apache-2.0）；图标字体为 Google Sans Flex（SIL OFL 1.1）。
  关于页「开源许可」列有完整清单。
- **历史变更记录**：从上游继承的开发日志保留在 [docs/CHANGELOG-legacy.md](docs/CHANGELOG-legacy.md)（原文，含当时的 TIM 措辞）。

## 两套 UI

同一份 Screen / ViewModel / 数据层，两套视觉实现，由 `LocalUiMode` 分发，行为保持一致：

| 模式 | 实现文件 | 组件来源 |
|---|---|---|
| **M3E**（Material 3 Expressive） | `*Material.kt` | `ui/component/material/`，Compose Material3 + 自绘 Expressive 弹窗/菜单 |
| **Miuix** | `*Miuix.kt` | `ui/component/miuix/`，[Miuix](https://github.com/miuix-kotlin-multiplatform/miuix) 0.9.5-beta03（含 glass 系列） |

主题支持莫奈取色（MaterialKolor 6.0.0）与手选配色；两套 UI 可在设置里随时切换，各自记住自己的布局开关
（顶栏 / 底栏 / 悬浮底栏 / 导航栏模式等）。

## 安装与启用

1. 设备已 root 并安装 **LSPosed**（libxposed API 102）。
2. 安装 `ModernQQ-vX.Y.Z.apk`。
3. 打开 LSPosed → 模块 → 勾选 **ModernQQ** → **作用域只勾 `QQ`（`com.tencent.mobileqq`）** → 启用模块。
4. **强制停止 QQ 并重新打开**（不重启进程不会生效）：

   ```bash
   adb shell am force-stop com.tencent.mobileqq
   adb shell am start -n com.tencent.mobileqq/com.tencent.mobileqq.activity.SplashActivity
   ```

5. 首次进入若仍是 QQ 原生界面，先确认：作用域勾对了没、QQ 是否已登录（**登录页不挂载 UI**，这是有意为之）、
   模块是否真的加载（`logcat -s ModernQQ` 应能看到 `ModernQQ host com.tencent.mobileqq 9.3.75 (16580)`）。

> 独立 App 形态（不启用模块）：直接打开 APK 即可预览全部页面，数据为内置示例；不装 QQ 也不会崩。

### Zygisk 加载模式（Magisk / KernelSU）

同一份 release APK 也可作为 Zygisk 模块加载，不要求 LSPosed：

1. 设备已启用 **Zygisk Next**（或兼容的 Magisk/KernelSU Zygisk 实现），建议同时安装模块 App（`ModernQQ-vX.Y.Z.apk`）用于设置与独立 App；模块 App 未安装时使用默认设置。
2. 在 KernelSU/Magisk 中安装 `ModernQQ-vX.Y.Z-zygisk.zip`；或在已安装 Zygisk 的 KernelSU 中执行 `ksud module install ModernQQ-vX.Y.Z-zygisk.zip`，然后重启设备。
3. 从桌面打开 QQ；`:MSF` 通知 hook 与 `:map` 截图 hook 由 Zygisk 模块覆盖子进程。可用 `logcat -s ModernQQ:*` 查看 `loader backend claimed: zygisk-lsplant`、`ZygiskEntry ready via LSPlant` 等日志。
4. 如果同时启用 LSPosed 的 ModernQQ 作用域和 Zygisk 模块，进程会通过 `loader duplicate skipped` 只允许先到者加载；**两处必须安装同一构建 APK**，混用不同版本可能造成资源/ViewTree owner 不一致。

构建 Zygisk 刷机包（需要 Android NDK r30，脚本会自动执行 release 构建、native 编译和打包）：

```bash
python3 tools/package_zygisk.py
# 产物：app/build/outputs/zygisk/ModernQQ-vX.Y.Z-zygisk.zip
```

Zygisk 模式读取模块 App 的 `shared_prefs/settings.xml` 通过固定路径的 root companion 完成；模块 App 未安装或没有设置文件时回退到默认值。payload 中不包含 `io.github.libxposed.api.*` Xposed API 类（`dexdump` 实测 0 个；共享的 `classes.dex` 含 32 个供独立 App 连接 LSPosed 服务用的 `io.github.libxposed.service.*` 客户端类，Zygisk 模式不会初始化它们），刷入 Zygisk 后不需要 LSPosed。

## 构建

需要 **JDK 21**（`gradle.properties` 里已固定 `org.gradle.java.home`，本机直接跑即可）。

```bash
# 调试包
./gradlew :app:assembleDebug --console=plain

# 发布包（输出 app/build/outputs/apk/release/app-release.apk）
./gradlew :app:assembleRelease --console=plain
```

技术栈：Kotlin 2.4.21 / AGP 9.4.x / Gradle 9.7.x / Compose BOM 2026.11.01 / Miuix 0.9.5-beta03 / minSdk 26。

## 功能状态

**P0 — 已完成（QQ 宿主下可用）**

| 模块 | 内容 |
|---|---|
| 会话 | 首页消息列表、会话分组、下拉刷新、通知角标/未读跳转、DataLine 设备会话、会话事件标签与事件跳转 |
| 聊天 | 聊天详情、文本/图片/文件发送、引用、删除、单条转发、+1（复读）、首帧预览、滑动引用、双击加一、聊天顶栏头像 |
| 消息类型 | 图片（原图/长图/动图）、语音（播放 / 系统录音机录制发送 / 听筒扬声器切换）、贴纸与收藏表情、超级表情与 QQ 小黄脸、ARK 卡片、合并转发记录 |
| 群 | 群文件（搜索 + 文件夹独立页面）、群管理（踢人 / 管理员 / 禁言 / 退群 / 解散 / 群名 / 群昵称 / 群简介 / 发布公告）、群成员、群公告、群助手 |
| 联系人 | 用户资料页、好友管理（删好友 / 备注）、新的朋友（含过滤通知）、加好友 / 加群 / 扫一扫 |
| 系统 | 全局搜索（分类分组）、系统通知（免打扰过滤 / 点击跳转）、聊天设置（置顶 / 免打扰 / 查找聊天记录）、原生 QQ 页面入口、支持开发页 |
| UI | M3E + Miuix 双实现、Expressive 弹窗与预测性返回、Launcher3 悬浮底栏、莫奈取色 |

**P1 — 逐步适配中**

| 项 | 现状 |
|---|---|
| 通话页 | 仍走 QQ 原生 UI（由「进入原生 QQ 页面」入口承接） |
| 二级页数据 | 我的收藏 / 我的文件 / 钱包 / 服务 / 标签 / 公众号 / 表情包 仍为示例数据 |
| 编辑资料写回 | 未接 |
| 附件面板剩余项、长按菜单「截图」 | 未接 |
| 真 MarketFace 贴纸、APNG / 魔法表情发送 | 部分场景未打通 |
| 通知栏消息与已读回执 | 未接（已读回执不做） |
| 宽屏 Sidebar Style、Miuix 固定头页面的玻璃顶栏穿内容 | 未做 |

**已知限制**

- **QQ 与 TIM 的内核接口差异**：两者共用 `mqq.app.MobileQQ` / kernel / QRoute 链路，但产品层权限不同——
  同一 kernel 命令在 QQ 上更容易返回 `-10122 Product does not have permission`，此时按
  「QRoute → kernel → 旧 OIDB/SSO → 本地实现」逐层回退。
- **部分功能可能降级为空态**：QQ 侧暂无对应数据源/接口的能力，UI 显示空态或占位卡片，**不崩溃、不白屏**；
  这是设计上的默认行为，不是故障。
- **混淆名随 QQ 版本变化**：桥接按「接口优先 + 签名扫描 + 分层回退」实现（见 `xposed/QqCompat.kt`），
  升级 QQ 后若某个能力突然失效，通常需要按新版补一次扫描规则。
- **登录前不挂载 UI**：QQ 的 `SplashActivity` 同时是登录页，未登录时保持原生界面并低频重试。

## 目录结构

```
app/src/main/java/io/github/haperwu/modernqq/
├── xposed/                  # 宿主侧：模块入口、QQ 桥接、Activity 接管、版本适配
│   ├── ModernQQModule.kt     # LSPosed 入口（libxposed 102）、主进程过滤、宿主版本日志
│   ├── QqUiHook.kt           # SplashActivity 生命周期挂载、登录守卫、返回键/ActivityResult 接管
│   ├── QqBridge.kt           # 内核/QRoute/SSO 桥接实现（失败返回 false/null）
│   ├── QqCompat.kt           # QQ 版本适配：接口优先 + 签名扫描 + 分层回退
│   ├── HostPaths.kt          # 包名 / FileProvider authority / 落盘候选目录
│   ├── UiHost.kt             # 宿主侧注册 Qq*Source，把真实数据接到 UI
│   └── ModuleContext.kt      # 模块 Resources / Theme 包装
├── data/
│   ├── model/                # Message / Content / Emoji 等纯数据模型
│   ├── source/               # AppDataSources 接口 + registry、LiveEvents
│   └── repository/           # 示例数据与内存仓库（LiveChats / LiveContacts）
├── ui/
│   ├── component/            # 共享组件：material/、miuix/、ime/、liquid/、AnimatedImage
│   ├── screen/               # 页面：xxxScreen.kt + xxxMaterial.kt + xxxMiuix.kt
│   ├── navigation3/          # Route 定义
│   └── ModernQQRoot.kt       # 导航入口与页面分发
└── MainActivity / service …
app/src/main/res/             # 字符串（QQ 语境）、主题、自适应图标（M3 / QQ 文字图标）
tools/gen_launcher_text_icon.py  # 生成文字图标（Google Sans Flex + fonttools）
docs/                         # QQ 适配说明、历史变更记录、专题设计笔记
```

## 文档

- [docs/QQ适配.md](docs/QQ适配.md)：QQ 与 TIM 的差异、适配策略、升级检查清单、排障入口
- [docs/CHANGELOG-legacy.md](docs/CHANGELOG-legacy.md)：从上游继承的历史更新日志（原文）
- [AGENTS.md](../AGENTS.md)：给 Agent / 协作者的工程约定（构建、UI 规范、桥接要点）
- [LICENSE](../LICENSE)：GPL-3.0
