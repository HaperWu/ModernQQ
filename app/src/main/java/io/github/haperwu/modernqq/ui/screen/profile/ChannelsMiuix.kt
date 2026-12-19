package io.github.haperwu.modernqq.ui.screen.profile

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.ui.component.miuix.glass.LocalPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.glass.rememberPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopAppBar
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopBarGlassButton
import io.github.haperwu.modernqq.ui.theme.LocalEnableBlur
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/** 「频道」页（Miuix）：页面内嵌官方频道 H5，不再跳内置浏览器。 */
@Composable
internal fun ChannelsMiuix(
    onBack: (() -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    val controller = remember { ChannelWebController() }
    val onBackAction: () -> Unit = {
        if (controller.canGoBack) controller.goBack() else onBack?.invoke()
    }
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberPageBackdrop(LocalEnableBlur.current)
    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.profile_channels),
                    isContentScrolled = false,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        if (onBack != null) HyperBackIcon(onClick = onBackAction)
                    },
                    actions = {
                        HyperTopBarGlassButton(
                            onClick = {
                                AppDataSources.messageSource?.openInTimBrowser(CHANNELS_URL)
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInBrowser,
                                contentDescription = stringResource(R.string.channel_open_in_tim_browser),
                                tint = colorScheme.onSurface,
                            )
                        }
                    },
                )
            },
            popupHost = { },
            contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Horizontal),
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
}

/** 顶栏返回按钮：跟随顶栏风格（Glass 圆钮 / Original 普通按钮）。 */
@Composable
private fun HyperBackIcon(onClick: () -> Unit) {
    HyperTopBarGlassButton(onClick = onClick) {
        Icon(
            imageVector = MiuixIcons.Back,
            contentDescription = stringResource(R.string.back),
            tint = colorScheme.onSurface,
        )
    }
}
