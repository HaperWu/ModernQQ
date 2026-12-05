package io.github.haperwu.modernqq.ui.screen.about

import androidx.compose.runtime.Composable
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator

@Composable
fun AboutScreen() {
    val navigator = LocalNavigator.current
    when (LocalUiMode.current) {
        UiMode.Miuix -> AboutMiuix(onBack = { navigator.pop() })
        UiMode.Material -> AboutMaterial(onBack = { navigator.pop() })
    }
}
