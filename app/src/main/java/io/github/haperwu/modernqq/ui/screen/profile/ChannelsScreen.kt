package io.github.haperwu.modernqq.ui.screen.profile

import androidx.compose.runtime.Composable
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator

/** 「频道」页：按 [LocalUiMode] 分发 Material / Miuix，共用内置 WebView 内容。 */
@Composable
fun ChannelsScreen() {
    val navigator = LocalNavigator.current
    when (LocalUiMode.current) {
        UiMode.Miuix -> ChannelsMiuix(onBack = { navigator.pop() })
        UiMode.Material -> ChannelsMaterial(onBack = { navigator.pop() })
    }
}
