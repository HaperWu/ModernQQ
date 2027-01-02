package io.github.haperwu.modernqq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haperwu.modernqq.data.repository.SettingsRepository
import io.github.haperwu.modernqq.data.repository.SettingsRepositoryImpl
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.screen.settings.SettingsUiState
import io.github.haperwu.modernqq.ui.theme.ColorMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI 层设置（外观 / 主题 / 导航栏）。与 KernelSU Manager 的 SettingsViewModel 保持同名方法，
 * 去掉所有与 root / 模块相关的部分。
 */
class SettingsViewModel(
    private val repo: SettingsRepository = SettingsRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    uiMode = repo.uiMode,
                    themeMode = repo.themeMode,
                    miuixMonet = repo.miuixMonet,
                    keyColor = repo.keyColor,
                    colorStyle = repo.colorStyle,
                    colorSpec = repo.colorSpec,
                    enablePredictiveBack = repo.enablePredictiveBack,
                    enableSwipeDismiss = repo.enableSwipeDismiss,
                    enableDoubleBackExit = repo.enableDoubleBackExit,
                    pagerInterceptionMode = repo.pagerInterceptionMode,
                    enableBlur = repo.enableBlur,
                    enableGaussianBlur = repo.enableGaussianBlur,
                    gaussianBlurRadius = repo.gaussianBlurRadius,
                    gaussianBlurAlpha = repo.gaussianBlurAlpha,
                    enableFloatingBottomBar = repo.enableFloatingBottomBar,
                    enableFloatingBottomBarBlur = repo.enableFloatingBottomBarBlur,
                    enableLauncherFloatingToolbar = repo.enableLauncherFloatingToolbar,
                    enableNavigationBadge = repo.enableNavigationBadge,
                    enableDoubleTapPlusOne = repo.enableDoubleTapPlusOne,
                    enablePokeAvatar = repo.enablePokeAvatar,
                    autoDeleteCameraPhoto = repo.autoDeleteCameraPhoto,
                    showChatTopBarAvatar = repo.showChatTopBarAvatar,
                    showTopAppBar = repo.showTopAppBar,
                    topAppBarStyle = repo.topAppBarStyle,
                    showNavigationBar = repo.showNavigationBar,
                    navigationBarMode = repo.navigationBarMode,
                    floatingNavigationBarStyle = repo.floatingNavigationBarStyle,
                    floatingNavigationBarPosition = repo.floatingNavigationBarPosition,
                    navTransitionStyle = repo.navTransitionStyle,
                    navigationRailStyle = repo.navigationRailStyle,
                    pageScale = repo.pageScale,
                    hideDesktopIcon = repo.hideDesktopIcon,
                    notificationMode = repo.notificationMode,
                    notificationHistoryLimit = repo.notificationHistoryLimit,
                    notificationQuickReply = repo.notificationQuickReply,
                    notificationBubbles = repo.notificationBubbles,
                    notificationSenderAvatars = repo.notificationSenderAvatars,
                    notificationClearHistory = repo.notificationClearHistory,
                    notificationSuppressAtAll = repo.notificationSuppressAtAll,
                    notificationAtAllExceptions = repo.notificationAtAllExceptions,
                    enableExternalStickers = repo.enableExternalStickers,
                    enableCardAppJump = repo.enableCardAppJump,
                    cardJumpPackages = repo.cardJumpPackages,
                    enableAntiRecall = repo.enableAntiRecall,
                    enableViewSystemRaw = repo.enableViewSystemRaw,
                    enableNativeAlbumPicker = repo.enableNativeAlbumPicker,
                    showGroupMemberMeta = repo.showGroupMemberMeta,
                )
            }
        }
    }

    fun setShowChatTopBarAvatar(enabled: Boolean) {
        repo.showChatTopBarAvatar = enabled
        _uiState.update { it.copy(showChatTopBarAvatar = enabled) }
    }

    /**
     * 通知方式：0=ModernQQ 接管通知（默认），1=QQ 原生通知。
     * 宿主进程里切换后通知 QqBridge 立刻清理/刷新已发出的模块通知。
     */
    fun setNotificationMode(mode: Int) {
        val value = mode.coerceIn(0, 1)
        repo.notificationMode = value
        _uiState.update { it.copy(notificationMode = value) }
        runCatching { io.github.haperwu.modernqq.xposed.QqBridge.onNotificationModeChanged() }
    }

    private fun notifyOptionsChanged() {
        runCatching { io.github.haperwu.modernqq.xposed.QqBridge.onNotificationSettingsChanged() }
    }

    fun setNotificationHistoryLimit(limit: Int) {
        val value = if (limit in io.github.haperwu.modernqq.data.repository.NOTIFICATION_HISTORY_LIMITS) {
            limit
        } else {
            io.github.haperwu.modernqq.data.repository.DEFAULT_NOTIFICATION_HISTORY_LIMIT
        }
        repo.notificationHistoryLimit = value
        _uiState.update { it.copy(notificationHistoryLimit = value) }
        notifyOptionsChanged()
    }

    fun setNotificationQuickReply(enabled: Boolean) {
        repo.notificationQuickReply = enabled
        _uiState.update { it.copy(notificationQuickReply = enabled) }
        notifyOptionsChanged()
    }

    fun setNotificationBubbles(enabled: Boolean) {
        repo.notificationBubbles = enabled
        _uiState.update { it.copy(notificationBubbles = enabled) }
        notifyOptionsChanged()
    }

    fun setNotificationSenderAvatars(enabled: Boolean) {
        repo.notificationSenderAvatars = enabled
        _uiState.update { it.copy(notificationSenderAvatars = enabled) }
        notifyOptionsChanged()
    }

    fun setNotificationClearHistory(enabled: Boolean) {
        repo.notificationClearHistory = enabled
        _uiState.update { it.copy(notificationClearHistory = enabled) }
        notifyOptionsChanged()
    }

    fun setNotificationSuppressAtAll(enabled: Boolean) {
        repo.notificationSuppressAtAll = enabled
        _uiState.update { it.copy(notificationSuppressAtAll = enabled) }
        notifyOptionsChanged()
    }

    fun setNotificationAtAllException(chatId: String, enabled: Boolean) {
        if (chatId.isBlank()) return
        val current = repo.notificationAtAllExceptions
        val next = if (enabled) current + chatId else current - chatId
        repo.notificationAtAllExceptions = next
        _uiState.update { it.copy(notificationAtAllExceptions = next) }
        notifyOptionsChanged()
    }

    fun setEnableExternalStickers(enabled: Boolean) {
        repo.enableExternalStickers = enabled
        _uiState.update { it.copy(enableExternalStickers = enabled) }
    }

    fun setEnableCardAppJump(enabled: Boolean) {
        repo.enableCardAppJump = enabled
        _uiState.update { it.copy(enableCardAppJump = enabled) }
    }

    fun setCardJumpPackages(packages: String) {
        repo.cardJumpPackages = packages
        _uiState.update { it.copy(cardJumpPackages = packages) }
    }

    fun setAntiRecall(enabled: Boolean) {
        repo.enableAntiRecall = enabled
        _uiState.update { it.copy(enableAntiRecall = enabled) }
    }

    fun setViewSystemRaw(enabled: Boolean) {
        repo.enableViewSystemRaw = enabled
        _uiState.update { it.copy(enableViewSystemRaw = enabled) }
    }

    fun setNativeAlbumPicker(enabled: Boolean) {
        repo.enableNativeAlbumPicker = enabled
        _uiState.update { it.copy(enableNativeAlbumPicker = enabled) }
    }

    fun setShowGroupMemberMeta(enabled: Boolean) {
        repo.showGroupMemberMeta = enabled
        _uiState.update { it.copy(showGroupMemberMeta = enabled) }
    }

    fun setDoubleTapPlusOne(enabled: Boolean) {
        repo.enableDoubleTapPlusOne = enabled
        _uiState.update { it.copy(enableDoubleTapPlusOne = enabled) }
    }

    fun setEnablePokeAvatar(enabled: Boolean) {
        repo.enablePokeAvatar = enabled
        _uiState.update { it.copy(enablePokeAvatar = enabled) }
    }

    fun setAutoDeleteCameraPhoto(enabled: Boolean) {
        repo.autoDeleteCameraPhoto = enabled
        _uiState.update { it.copy(autoDeleteCameraPhoto = enabled) }
    }

    /**
     * 隐藏/显示桌面图标。独立 App 进程里直接生效；宿主（QQ）进程里写入走设置同步广播，
     * 由模块 App 进程的 [io.github.haperwu.modernqq.sync.SettingsSyncReceiver] 落盘后应用。
     */
    fun setHideDesktopIcon(enabled: Boolean) {
        repo.hideDesktopIcon = enabled
        _uiState.update { it.copy(hideDesktopIcon = enabled) }
        val ctx = runCatching { io.github.haperwu.modernqq.AppEnvironment.context }.getOrNull() ?: return
        if (ctx.packageName == io.github.haperwu.modernqq.BuildConfig.APPLICATION_ID) {
            io.github.haperwu.modernqq.sync.LauncherIconController.apply(ctx)
        }
    }

    fun setUiMode(mode: String) {
        val oldMode = repo.uiMode
        val currentThemeMode = repo.themeMode

        val newThemeMode = when (oldMode) {
            "material" if mode == "miuix" -> {
                val colorMode = ColorMode.fromValue(currentThemeMode)
                val baseMode = if (colorMode == ColorMode.DARK_AMOLED) 2 else currentThemeMode
                if (repo.miuixMonet && !colorMode.isMonet) {
                    ColorMode.fromValue(baseMode).toMonetMode()
                } else if (!repo.miuixMonet && colorMode.isMonet) {
                    ColorMode.fromValue(baseMode).toNonMonetMode()
                } else baseMode
            }

            "miuix" if mode == "material" -> {
                val colorMode = ColorMode.fromValue(currentThemeMode)
                if (colorMode.isMonet) colorMode.toNonMonetMode() else currentThemeMode
            }

            else -> currentThemeMode
        }

        repo.uiMode = mode
        repo.themeMode = newThemeMode
        _uiState.update { it.copy(uiMode = mode, themeMode = newThemeMode) }
    }

    fun setThemeMode(mode: Int) {
        val currentUiMode = repo.uiMode
        val effectiveMode = if (currentUiMode == "miuix" && _uiState.value.miuixMonet) {
            mode + 3
        } else {
            mode
        }
        repo.themeMode = effectiveMode
        _uiState.update { it.copy(themeMode = effectiveMode) }
    }

    fun setColorMode(mode: ColorMode) {
        repo.themeMode = mode.value
        _uiState.update { it.copy(themeMode = mode.value) }
    }

    fun setMiuixMonet(enabled: Boolean) {
        val currentThemeMode = repo.themeMode
        val colorMode = ColorMode.fromValue(currentThemeMode)
        val newThemeMode = if (enabled) {
            if (!colorMode.isMonet) colorMode.toMonetMode() else currentThemeMode
        } else {
            if (colorMode.isMonet) colorMode.toNonMonetMode() else currentThemeMode
        }
        repo.miuixMonet = enabled
        repo.themeMode = newThemeMode
        _uiState.update { it.copy(miuixMonet = enabled, themeMode = newThemeMode) }
    }

    fun setKeyColor(color: Int) {
        repo.keyColor = color
        _uiState.update { it.copy(keyColor = color) }
    }

    fun setColorStyle(style: String) {
        repo.colorStyle = style
        _uiState.update { it.copy(colorStyle = style) }
    }

    fun setColorSpec(spec: String) {
        repo.colorSpec = spec
        _uiState.update { it.copy(colorSpec = spec) }
    }

    fun setEnablePredictiveBack(enabled: Boolean) {
        repo.enablePredictiveBack = enabled
        _uiState.update { it.copy(enablePredictiveBack = enabled) }
    }

    fun setEnableSwipeDismiss(enabled: Boolean) {
        repo.enableSwipeDismiss = enabled
        _uiState.update { it.copy(enableSwipeDismiss = enabled) }
    }

    fun setEnableDoubleBackExit(enabled: Boolean) {
        repo.enableDoubleBackExit = enabled
        _uiState.update { it.copy(enableDoubleBackExit = enabled) }
    }

    fun setPagerInterceptionMode(mode: Int) {
        repo.pagerInterceptionMode = mode
        _uiState.update { it.copy(pagerInterceptionMode = mode.coerceIn(0, 2)) }
    }

    fun setEnableBlur(enabled: Boolean) {
        repo.enableBlur = enabled
        _uiState.update { it.copy(enableBlur = enabled) }
    }

    fun setEnableGaussianBlur(enabled: Boolean) {
        repo.enableGaussianBlur = enabled
        _uiState.update { it.copy(enableGaussianBlur = enabled) }
    }

    fun setGaussianBlurRadius(radius: Float) {
        val v = radius.coerceIn(5f, 60f)
        repo.gaussianBlurRadius = v
        _uiState.update { it.copy(gaussianBlurRadius = v) }
    }

    fun setGaussianBlurAlpha(alpha: Float) {
        val v = alpha.coerceIn(0.2f, 1f)
        repo.gaussianBlurAlpha = v
        _uiState.update { it.copy(gaussianBlurAlpha = v) }
    }

    fun setEnableLauncherFloatingToolbar(enabled: Boolean) {
        repo.enableLauncherFloatingToolbar = enabled
        _uiState.update { it.copy(enableLauncherFloatingToolbar = enabled) }
    }

    fun setEnableFloatingBottomBar(enabled: Boolean) {
        repo.enableFloatingBottomBar = enabled
        _uiState.update { it.copy(enableFloatingBottomBar = enabled) }
    }

    fun setEnableFloatingBottomBarBlur(enabled: Boolean) {
        repo.enableFloatingBottomBarBlur = enabled
        _uiState.update { it.copy(enableFloatingBottomBarBlur = enabled) }
    }

    fun setEnableNavigationBadge(enabled: Boolean) {
        repo.enableNavigationBadge = enabled
        _uiState.update { it.copy(enableNavigationBadge = enabled) }
    }

    fun setShowTopAppBar(show: Boolean) {
        repo.showTopAppBar = show
        _uiState.update { it.copy(showTopAppBar = show) }
    }

    fun setTopAppBarStyle(style: Int) {
        val value = style.coerceIn(0, 1)
        repo.topAppBarStyle = value
        _uiState.update { it.copy(topAppBarStyle = value) }
    }

    fun setShowNavigationBar(show: Boolean) {
        repo.showNavigationBar = show
        _uiState.update { it.copy(showNavigationBar = show) }
    }

    fun setNavigationBarMode(mode: Int) {
        val value = mode.coerceIn(0, 2)
        repo.navigationBarMode = value
        _uiState.update { it.copy(navigationBarMode = value) }
    }

    fun setFloatingNavigationBarStyle(style: Int) {
        val value = style.coerceIn(0, 2)
        repo.floatingNavigationBarStyle = value
        _uiState.update { it.copy(floatingNavigationBarStyle = value) }
    }

    fun setNavTransitionStyle(style: Int) {
        val value = style.coerceIn(0, 1)
        repo.navTransitionStyle = value
        _uiState.update { it.copy(navTransitionStyle = value) }
    }

    fun setNavigationRailStyle(style: Int) {
        val value = style.coerceIn(0, 1)
        repo.navigationRailStyle = value
        _uiState.update { it.copy(navigationRailStyle = value) }
    }

    fun setFloatingNavigationBarPosition(position: Int) {
        val value = position.coerceIn(0, 2)
        repo.floatingNavigationBarPosition = value
        _uiState.update { it.copy(floatingNavigationBarPosition = value) }
    }

    fun setPageScale(scale: Float) {
        repo.pageScale = scale
        _uiState.update { it.copy(pageScale = scale) }
    }
}

/** 供 SettingPager 使用：把下拉索引转换成 UiMode 字符串。 */
fun uiModeFromIndex(index: Int): String =
    if (index == 0) UiMode.Miuix.value else UiMode.Material.value
