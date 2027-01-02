package io.github.haperwu.modernqq.ui.viewmodel

import androidx.compose.runtime.Immutable
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.theme.AppSettings

@Immutable
data class MainActivityUiState(
    val appSettings: AppSettings,
    val pageScale: Float,
    val enableBlur: Boolean,
    val enableGaussianBlur: Boolean,
    val gaussianBlurRadius: Float,
    val gaussianBlurAlpha: Float,
    val enableFloatingBottomBar: Boolean,
    val enableFloatingBottomBarBlur: Boolean,
    val enableLauncherFloatingToolbar: Boolean,
    val enableNavigationBadge: Boolean,
    val showTopAppBar: Boolean,
    val topAppBarStyle: Int,
    val showNavigationBar: Boolean,
    val navigationBarMode: Int,
    val floatingNavigationBarStyle: Int,
    val floatingNavigationBarPosition: Int,
    val navTransitionStyle: Int,
    val navigationRailStyle: Int,
    val enableSwipeDismiss: Boolean,
    val enableDoubleBackExit: Boolean,
    val pagerInterceptionMode: Int,
    val uiMode: UiMode,
)
