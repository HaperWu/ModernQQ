package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.Navigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import io.github.haperwu.modernqq.ui.viewmodel.SettingsViewModel
import io.github.haperwu.modernqq.ui.viewmodel.uiModeFromIndex

/**
 * 设置页入口（以独立路由打开，属于「我的」页的下级页面）。
 * 只保留 KernelSU Manager 中与 UI 有关的设置：界面风格、主题、关于。
 */
@Composable
fun SettingPager(navigator: Navigator) {
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val actions = SettingsScreenActions(
        onOpenTheme = { navigator.push(Route.ColorPalette) },
        onSetUiModeIndex = { index -> viewModel.setUiMode(uiModeFromIndex(index)) },
        onSetDoubleTapPlusOne = { enabled -> viewModel.setDoubleTapPlusOne(enabled) },
        onSetEnablePokeAvatar = { enabled -> viewModel.setEnablePokeAvatar(enabled) },
        onSetAutoDeleteCameraPhoto = { enabled -> viewModel.setAutoDeleteCameraPhoto(enabled) },
        onSetShowChatTopBarAvatar = { enabled -> viewModel.setShowChatTopBarAvatar(enabled) },
        onOpenNotificationOptions = { navigator.push(Route.NotificationOptions) },
        onSetNotificationMode = { mode -> viewModel.setNotificationMode(mode) },
        onSetNotificationHistoryLimit = { limit -> viewModel.setNotificationHistoryLimit(limit) },
        onSetNotificationQuickReply = { enabled -> viewModel.setNotificationQuickReply(enabled) },
        onSetNotificationBubbles = { enabled -> viewModel.setNotificationBubbles(enabled) },
        onSetNotificationSenderAvatars = { enabled -> viewModel.setNotificationSenderAvatars(enabled) },
        onSetNotificationClearHistory = { enabled -> viewModel.setNotificationClearHistory(enabled) },
        onSetNotificationSuppressAtAll = { enabled -> viewModel.setNotificationSuppressAtAll(enabled) },
        onOpenNotificationAtAllExceptions = { navigator.push(Route.NotificationAtAllExceptions) },
        onOpenCardJumpOptions = { navigator.push(Route.CardJumpOptions) },
        onOpenExternalStickers = { navigator.push(Route.ExternalStickerOptions) },
        onOpenLinkCards = { navigator.push(Route.LinkCardOptions) },
        onSetEnableExternalStickers = { enabled -> viewModel.setEnableExternalStickers(enabled) },
        onSetEnableCardAppJump = { enabled -> viewModel.setEnableCardAppJump(enabled) },
        onSetCardJumpPackages = { packages -> viewModel.setCardJumpPackages(packages) },
        onSetAntiRecall = { enabled -> viewModel.setAntiRecall(enabled) },
        onSetViewSystemRaw = { enabled -> viewModel.setViewSystemRaw(enabled) },
        onSetNativeAlbumPicker = { enabled -> viewModel.setNativeAlbumPicker(enabled) },
        onSetShowGroupMemberMeta = { enabled -> viewModel.setShowGroupMemberMeta(enabled) },
    )

    when (LocalUiMode.current) {
        UiMode.Miuix -> SettingPagerMiuix(uiState, actions)
        UiMode.Material -> SettingPagerMaterial(uiState, actions)
    }
}
