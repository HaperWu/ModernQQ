package io.github.haperwu.modernqq.ui.screen.profile

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.ui.component.material.TopBarBackButton
import io.github.haperwu.modernqq.ui.component.material.expressiveTopAppBarColors

/** 「频道」页（Material 3 Expressive）：页面内嵌官方频道 H5，不再跳内置浏览器。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChannelsMaterial(
    onBack: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    val controller = remember { ChannelWebController() }
    val onBackAction: () -> Unit = {
        if (controller.canGoBack) controller.goBack() else onBack?.invoke()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_channels)) },
                navigationIcon = {
                    if (onBack != null) TopBarBackButton(
                        onClick = onBackAction,
                        contentDescription = stringResource(R.string.back),
                    )
                },
                actions = {
                    // Cookie 登录态异常时，用户可随时切到 QQ 内置浏览器（原生 TBS 登录态）。
                    IconButton(
                        onClick = {
                            AppDataSources.messageSource?.openInTimBrowser(CHANNELS_URL)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = stringResource(R.string.channel_open_in_tim_browser),
                        )
                    }
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                ),
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        ChannelWebContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = bottomPadding),
            controller = controller,
        )
    }
}
