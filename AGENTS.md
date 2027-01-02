# AGENTS.md

> 本文件是**入口与工作规则**。项目细则（UI 规范、两套 UI 同步要求、弹层/搜索栏约定、聊天记录内核语义、主题引擎红线、性能基线等）已完整保留在
> [`docs/AGENTS-detail.md`](docs/AGENTS-detail.md)，动手前请一并读完。

## 工作规则

1. 先读 `HANDOFF.md`、`TODO.md`、`DECISIONS.md`、`AGENTS.md`（本文件）和 `docs/AGENTS-detail.md` 及相关代码，再动手。
2. 不要凭记忆猜代码，必须搜索/读取实际文件（`grep` / `read`），不要引用「大概是」的行号。
3. 一次只做一个最小可验证任务。
4. 修改前先说明计划；不要改无关文件；跨文件改动先用 `grep` 确认影响面。
5. 修改后运行测试/构建，报告命令和结果（本项目**没有单测**，最低门槛是构建；功能用装机 + 模拟交互 + 真机 logcat 验证）。
6. 每轮修改后更新 `HANDOFF.md` 和 `TODO.md`。
7. 关键架构选择写入 `DECISIONS.md`（背景 / 选择 / 原因 / 影响文件）。
8. 不删除未知用途文件；不确定先问。
9. 输出必须包含：改了哪些文件、为什么、测试结果、下一步。

补充的项目硬规则（来自 `docs/AGENTS-detail.md`，这里只列最容易被违反的）：

10. **允许模拟点击/输入做功能测试**：装机 → `am force-stop` → 启动 QQ 后，可以直接用 `input tap/swipe/text/keyevent`、`uiautomator` 手势或受控测试钩子做页面导航、开关切换和表单测试，再用 `logcat`（TAG `ModernQQ`）/ `uiautomator dump` / `screencap` 截图与日志取证。注意部分 ColorOS/OPPO 机型 `am start` 冷启动可能命中 AppQuickStart 预加载绕过注入；排障「未注入」时再从桌面点开复验（见 `docs/QQ适配.md` 6.3 节）。测试结束后清理临时测试钩子/属性。
11. **常用命令不写死序列号**：跑 `adb` 前先 `adb devices` 确认当前连接设备，用变量 `SERIAL`（`adb -s "$SERIAL"` 或 `export ANDROID_SERIAL`）指定目标机；脚本和文档命令里不写死某台手机序列号。
12. **两套 UI 必须同步改**：任何页面/交互都要同时改 `xxxMaterial.kt` 与 `xxxMiuix.kt`。
13. **桥接方法失败必须返回 false/null + 打日志**，绝不抛到 UI；独立 App 形态（所有 source 为 null）不能崩。
14. **不擅自 `git commit` / `git push`**，除非用户明确要求；日常小修不要 bump `versionName` / `versionCode`。
15. **不要在 `HostPaths.kt` 之外硬编码宿主包名/路径/authorities**（统一收敛到 `HostPaths.kt`）。
16. **Xposed 依赖三件套不能省 `implementation("io.github.libxposed:service:102.0.0")`**（省了模块完全不加载且无报错，见 `DECISIONS.md` 决策 2）。

## 常用命令

统一用 `SERIAL` 环境变量指定设备（不写死具体序列号）：

```bash
adb devices -l
export SERIAL=<你的设备序列号>      # 也可用 export ANDROID_SERIAL=$SERIAL，两者都传给脚本最稳妥
```

- 安装：
  ```bash
  ./tools/install_and_enable.sh                 # 安装 + LSPosed 注册 + 重启（取第 1 个参数或 ANDROID_SERIAL；未设且只有 1 台在线设备时自动选它）
  ./tools/install_and_enable.sh "$SERIAL"
  ```
- 运行与模拟交互：
  ```bash
  adb -s "$SERIAL" shell am force-stop com.tencent.mobileqq
  adb -s "$SERIAL" shell monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1   # 或 am start -n com.tencent.mobileqq/.activity.SplashActivity
  # 模拟点击/滑动/按键/输入文本（坐标先经 uiautomator dump 或 screencap 确认）：
  adb -s "$SERIAL" shell input tap <x> <y>
  adb -s "$SERIAL" shell input swipe <x1> <y1> <x2> <y2> <ms>
  adb -s "$SERIAL" shell input keyevent KEYCODE_BACK
  adb -s "$SERIAL" logcat -d | grep -a ModernQQ | tail -40
  ```
- 测试：
  ```bash
  # 无自动化单测。最低门槛为编译通过；功能可用上面的模拟交互 + logcat / 截图自行验收
  ./gradlew :app:compileDebugKotlin --console=plain
  ```
- 构建：
  ```bash
  ./gradlew :app:assembleRelease --console=plain          # 产物 app/build/outputs/apk/release/app-release.apk
  export JAVA_HOME=/home/haper/jdk/jdk-21.0.13.1+2        # 系统只有 JRE 25；已写进 gradle.properties
  ```
- 取证：
  ```bash
  adb -s "$SERIAL" shell uiautomator dump /sdcard/ui.xml  # 判断 ComposeView 是否挂上 / 提取控件 bounds 供 input tap 使用
  adb -s "$SERIAL" exec-out screencap -p > /tmp/shot.png
  adb -s "$SERIAL" shell su -c 'L=$(ls -t /data/adb/lspd/log/modules_*.log | head -1); grep -a modernqq $L'
  ```

## 关键文件

- `HANDOFF.md` —— 项目全貌、当前阶段、桥接 API 事实、命令、下一步
- `TODO.md` —— 正在进行 / 待办 / 已知问题 / 暂不做
- `DECISIONS.md` —— 关键架构与流程决策（编号沿用文件内章节标题，部分历史条目编号有重号，按标题查找）
- `docs/QQ适配.md` —— QQ 适配差异、升级检查清单与 LSPosed 不加载/预加载绕过注入排障（第 6 节）
- `docs/AGENTS-detail.md` —— UI/弹层/搜索栏/聊天记录/主题/性能的项目细则
- `app/build.gradle.kts` —— 版本号（`versionCode` / `versionName` 以此文件为准，勿硬编码记忆值）、签名、R8、libxposed 三件套
- `app/src/main/java/io/github/haperwu/modernqq/xposed/ModernQQModule.kt` —— LSPosed/libxposed 薄入口（委托 `ModuleLifecycle`）
- `app/src/main/java/io/github/haperwu/modernqq/xposed/ModuleLifecycle.kt` —— 模块加载与包就绪共享生命周期逻辑（LSPosed/Zygisk 共用）
- `app/src/main/java/io/github/haperwu/modernqq/hook/HookApi.kt` —— 中立 Hook API（`HookHost`/`Chain` 等），Zygisk 与 LSPosed 共用
- `app/src/main/java/io/github/haperwu/modernqq/zygisk/ZygiskEntry.kt` —— Zygisk 模式入口（不加载 libxposed 类）
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqUiHook.kt` —— Activity 生命周期 hook、登录守卫、通知/推送 hooks 汇总安装
- `app/src/main/java/io/github/haperwu/modernqq/xposed/UiHost.kt` —— 在宿主 decorView 挂 ComposeView（主挂载点）
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqBridge.kt` —— 超大宿主反射桥（数万行，用 `grep` 定位函数名，不要记固定行号）
- `app/src/main/java/io/github/haperwu/modernqq/xposed/QqCompat.kt` —— QQ 版本兼容层
- `app/src/main/java/io/github/haperwu/modernqq/xposed/HostPaths.kt` —— 宿主包名/路径/FileProvider 常量唯一出口
- `app/src/main/java/io/github/haperwu/modernqq/data/source/AppDataSources.kt` —— UI 与宿主的数据契约接口集合（接口与函数数以源码为准）
- `app/src/main/java/io/github/haperwu/modernqq/ui/ModernQQRoot.kt` —— 导航注册与 `UiMode` 分发
- `app/src/main/resources/META-INF/xposed/{scope.list,java_init.list,module.prop}` —— LSPosed 模块元数据（改版本号时需与 `app/build.gradle.kts` 保持同步）
- `tools/install_and_enable.sh` / `tools/lspd_enable.py` —— 无 LSPosed 管理器时的装机与注册链路（APK 须通过设备真实安装路径 `pm path` 写入 db）
