package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.runtime.Immutable
import io.github.haperwu.modernqq.ui.theme.PaletteStyle
import io.github.haperwu.modernqq.ui.theme.ColorSpecVersion
import io.github.haperwu.modernqq.ui.UiMode

@Immutable
data class SettingsUiState(
    val uiMode: String = UiMode.DEFAULT_VALUE,
    val themeMode: Int = 0,
    val miuixMonet: Boolean = false,
    val keyColor: Int = 0,
    val colorStyle: String = PaletteStyle.TonalSpot.name,
    val colorSpec: String = ColorSpecVersion.SPEC_2025.name,
    val enablePredictiveBack: Boolean = true,
    val enableSwipeDismiss: Boolean = true,
    /** 两次返回退出：消息首页第一次返回弹提示，再按一次才退出。 */
    val enableDoubleBackExit: Boolean = false,
    val pagerInterceptionMode: Int = 1,
    val enableBlur: Boolean = true,
    /** 高斯模糊：启用后用统一高斯模糊替代 miuix 玻璃模糊。 */
    val enableGaussianBlur: Boolean = false,
    /** 高斯模糊半径（5..60）。 */
    val gaussianBlurRadius: Float = 25f,
    /** 高斯模糊背景遮罩不透明度（0.2..1）。 */
    val gaussianBlurAlpha: Float = 0.87f,
    val enableFloatingBottomBar: Boolean = false,
    val enableFloatingBottomBarBlur: Boolean = false,
    /** Launcher3 微件页同款悬浮底栏。 */
    val enableLauncherFloatingToolbar: Boolean = false,
    val enableNavigationBadge: Boolean = true,
    /** 双击加一：气泡右侧 +1 / 双击复读。 */
    val enableDoubleTapPlusOne: Boolean = false,
    /** 支持戳一戳（头像延迟打开资料页 + 二次点击触发）。 */
    val enablePokeAvatar: Boolean = false,
    /** 拍照后自动删除系统相册里的临时照片。 */
    val autoDeleteCameraPhoto: Boolean = true,
    /** 聊天页顶栏名称左侧显示头像。 */
    val showChatTopBarAvatar: Boolean = true,
    /** 是否显示顶栏（Miuix 页面通用）。 */
    val showTopAppBar: Boolean = true,
    /** 顶栏风格：0=Original（普通 TopAppBar），1=Glass（GlassTopAppBar）。 */
    val topAppBarStyle: Int = 1,
    /** 是否显示底栏/侧栏（Miuix 主导航）。 */
    val showNavigationBar: Boolean = true,
    /** 底部导航栏显示模式：0=图标+文本，1=仅图标，2=选中项显示文本。 */
    val navigationBarMode: Int = 0,
    /** 悬浮底栏风格：0=Original，1=Glass，2=iOS-like。 */
    val floatingNavigationBarStyle: Int = 1,
    /** 悬浮底栏位置（仅 Original 风格）：0=居中，1=靠左，2=靠右。 */
    val floatingNavigationBarPosition: Int = 0,
    /** 导航转场风格：0=Miuix 默认，1=AOSP 跨应用/预测性返回风格。 */
    val navTransitionStyle: Int = 0,
    /** 宽屏侧栏风格：0=Original（NavigationRail 独占一列），1=Glass（悬浮玻璃侧栏）。 */
    val navigationRailStyle: Int = 0,
    val pageScale: Float = 1.0f,
    /** 隐藏桌面图标（独立 App 入口 alias）。 */
    val hideDesktopIcon: Boolean = false,
    /** 通知方式：0=ModernQQ 接管通知（默认），1=QQ 原生通知。 */
    val notificationMode: Int = 0,
    /** ModernQQ 通知历史消息条数（3/5/7/10）。 */
    val notificationHistoryLimit: Int = 5,
    /** ModernQQ 通知内联回复。 */
    val notificationQuickReply: Boolean = true,
    /** ModernQQ 通知显示为系统气泡。 */
    val notificationBubbles: Boolean = true,
    /** 群聊通知发送者 QQ 头像。 */
    val notificationSenderAvatars: Boolean = true,
    /** 通知内回复后清除收到的历史消息。 */
    val notificationClearHistory: Boolean = false,
    /** 群聊 @全体成员 不推送通知。 */
    val notificationSuppressAtAll: Boolean = false,
    /** 「不推送 @全体成员」的例外群聊 chatId 集合（仍推送 @全体成员）。 */
    val notificationAtAllExceptions: Set<String> = emptySet(),
    /** 外部贴纸目录（TGStickersExported）开关。 */
    val enableExternalStickers: Boolean = true,
    /** 卡片消息点击后优先用指定包名 App 打开。 */
    val enableCardAppJump: Boolean = false,
    /** 卡片跳转目标应用包名列表。 */
    val cardJumpPackages: String = "tv.danmaku.bili, com.bilibili.app.in, com.xingin.xhs",
    /** 防撤回（在 ModernQQ 内保留被撤回的原消息）开关。 */
    val enableAntiRecall: Boolean = false,
    /** 允许点击任意系统消息查看原文（XML/JSON 等原始载荷）。 */
    val enableViewSystemRaw: Boolean = false,
    val enableNativeAlbumPicker: Boolean = true,
    val showGroupMemberMeta: Boolean = true,
)

@Immutable
data class SettingsScreenActions(
    val onOpenTheme: () -> Unit,
    val onSetUiModeIndex: (Int) -> Unit,
    val onSetDoubleTapPlusOne: (Boolean) -> Unit,
    val onSetEnablePokeAvatar: (Boolean) -> Unit = {},
    val onSetAutoDeleteCameraPhoto: (Boolean) -> Unit = {},
    val onSetShowChatTopBarAvatar: (Boolean) -> Unit,
    val onOpenNotificationOptions: () -> Unit,
    val onSetNotificationMode: (Int) -> Unit,
    val onSetNotificationHistoryLimit: (Int) -> Unit,
    val onSetNotificationQuickReply: (Boolean) -> Unit,
    val onSetNotificationBubbles: (Boolean) -> Unit,
    val onSetNotificationSenderAvatars: (Boolean) -> Unit,
    val onSetNotificationClearHistory: (Boolean) -> Unit,
    val onSetNotificationSuppressAtAll: (Boolean) -> Unit,
    val onOpenNotificationAtAllExceptions: () -> Unit,
    val onOpenCardJumpOptions: () -> Unit,
    val onOpenExternalStickers: () -> Unit = {},
    val onOpenLinkCards: () -> Unit = {},
    val onSetEnableExternalStickers: (Boolean) -> Unit = {},
    val onSetEnableCardAppJump: (Boolean) -> Unit = {},
    val onSetCardJumpPackages: (String) -> Unit = {},
    val onSetAntiRecall: (Boolean) -> Unit = {},
    val onSetViewSystemRaw: (Boolean) -> Unit = {},
    val onSetNativeAlbumPicker: (Boolean) -> Unit = {},
    val onSetShowGroupMemberMeta: (Boolean) -> Unit = {},
)
