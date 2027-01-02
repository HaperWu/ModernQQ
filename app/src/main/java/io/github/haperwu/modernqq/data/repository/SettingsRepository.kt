package io.github.haperwu.modernqq.data.repository

/**
 * 仅保留 UI 层需要的设置项。与 KernelSU Manager 的 SettingsRepository 保持相同的键名与默认值，
 * 方便后续继续沿用其实现。
 */
interface SettingsRepository {
    var uiMode: String
    var themeMode: Int
    var miuixMonet: Boolean
    var keyColor: Int
    var colorStyle: String
    var colorSpec: String

    var enablePredictiveBack: Boolean
    var enableSwipeDismiss: Boolean
    /** 两次返回退出：在消息首页第一次按返回提示，2 秒内再按一次才退出。 */
    var enableDoubleBackExit: Boolean
    var pagerInterceptionMode: Int

    var enableBlur: Boolean
    /** 高斯模糊开关：开启后用统一高斯模糊替代 miuix 玻璃模糊（顶栏 / 底栏）。 */
    var enableGaussianBlur: Boolean
    /** 高斯模糊半径（与 miuix textureBlur 的 blurRadius 同量纲，默认 25）。 */
    var gaussianBlurRadius: Float
    /** 高斯模糊背景遮罩不透明度（0..1，越小越透）。 */
    var gaussianBlurAlpha: Float
    var enableFloatingBottomBar: Boolean
    var enableFloatingBottomBarBlur: Boolean
    /** Launcher3 微件页同款可滚动悬浮底栏（ModernQQ FloatingToolbar 风格）。 */
    var enableLauncherFloatingToolbar: Boolean
    var enableNavigationBadge: Boolean
    /** 双击加一：聊天里每条气泡右侧显示 +1，双击气泡复读（与长按菜单 +1 相同）。 */
    /** 聊天页顶栏在聊天名称左侧显示圆形头像。 */
    var showChatTopBarAvatar: Boolean
    var enableDoubleTapPlusOne: Boolean
    /** 支持戳一戳：点击对方头像等待 500ms 打开资料页，500ms 内再点一次触发戳一戳。 */
    var enablePokeAvatar: Boolean
    /** 拍照后复制到缓存后是否自动删除系统相册中的原图（默认开启；关闭则保留在相册）。 */
    var autoDeleteCameraPhoto: Boolean
    /** 是否显示顶部栏（Miuix 页面）。 */
    var showTopAppBar: Boolean
    /** 顶部栏风格：0=Original（普通 TopAppBar），1=Glass（GlassTopAppBar）。 */
    var topAppBarStyle: Int
    /** 是否显示底部导航栏（Miuix）。 */
    var showNavigationBar: Boolean
    /** 底部导航栏显示模式：0=图标+文本，1=仅图标，2=选中项显示文本。 */
    var navigationBarMode: Int
    /** 悬浮底栏风格：0=Original（miuix FloatingNavigationBar），1=Glass（GlassNavigationBar），2=iOS-like。 */
    var floatingNavigationBarStyle: Int
    /** 悬浮底栏位置（仅 Original 风格）：0=居中，1=靠左，2=靠右。 */
    var floatingNavigationBarPosition: Int
    /** 导航转场风格：0=Miuix 默认（整页滑动+视差），1=AOSP 跨应用/预测性返回风格。 */
    var navTransitionStyle: Int
    /** 宽屏侧栏风格：0=Original（NavigationRail 独占一列），1=Glass（悬浮玻璃侧栏，覆盖在页面之上）。 */
    var navigationRailStyle: Int
    var navigationRailExpanded: Boolean
    var pageScale: Float
    /** 隐藏桌面图标（独立 App 的 activity-alias 启停）。 */
    var hideDesktopIcon: Boolean
    /** 通知方式：0=ModernQQ 接管通知（默认），1=QQ 原生通知。 */
    var notificationMode: Int
    /** ModernQQ 通知保留的历史消息条数（3/5/7/10，默认 5）。 */
    var notificationHistoryLimit: Int
    /** ModernQQ 通知是否带内联「回复」按钮/输入框。 */
    var notificationQuickReply: Boolean
    /** ModernQQ 通知是否显示为系统气泡（需系统允许气泡）。 */
    var notificationBubbles: Boolean
    /** 群聊通知中是否显示发送者 QQ 头像。 */
    var notificationSenderAvatars: Boolean
    /** 在通知里回复后清除收到的历史消息，只保留自己发送的消息。 */
    var notificationClearHistory: Boolean
    /** 群聊 @全体成员 不推送通知（默认关）。 */
    var notificationSuppressAtAll: Boolean
    /** 「不推送 @全体成员」的例外群聊 chatId 集合（这些群仍推送 @全体成员）。 */
    var notificationAtAllExceptions: Set<String>
    /** 外部贴纸目录（TGStickersExported/v1 与自建目录）开关（默认开）。 */
    var enableExternalStickers: Boolean
    /** 点击 ARK 分享卡片时优先用指定包名的 App 打开链接（默认关）。 */
    var enableCardAppJump: Boolean
    /** 卡片跳转目标应用包名列表（逗号/分号/换行/空格分隔，按顺序尝试）。 */
    var cardJumpPackages: String
    /** 防撤回（在 ModernQQ 内保留被撤回的原消息）开关（默认关）。 */
    var enableAntiRecall: Boolean
    /** 查看系统消息原文：开启后点击任意系统灰条可弹出原始载荷（默认关）。 */
    var enableViewSystemRaw: Boolean
    /** 聊天「相册」优先使用 QQ 原版半屏选图页（默认开，不可用时回退系统相册）。 */
    var enableNativeAlbumPicker: Boolean
    /** 群成员等级、头衔与铭牌显示在用户名旁（默认开，在群成员列表和聊天消息发送者昵称旁显示群等级/专属头衔/荣誉铭牌）。 */
    var showGroupMemberMeta: Boolean
}
