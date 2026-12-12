package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.haperwu.modernqq.R
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.Download

/**
 * 图片详情页 — Miuix 渲染。
 *
 * 页面是全屏黑底工具页（没有 Scaffold、没有页面 backdrop），所以不套 `HyperTopAppBar`；
 * 结构与 Material 版完全一致（黑底 + 悬浮自绘顶栏 + 3 秒自动隐藏），只把控件换成 Miuix：
 * `IconButton` + `MiuixIcons.Back/Download` + `InfiniteProgressIndicator`（Miuix 的 loading）。
 */
@Composable
internal fun ChatImageMiuix(
    imagePath: String,
    originalBitmap: ImageBitmap?,
    animatedOriginalPath: String?,
    originalLoading: Boolean,
    chromeVisible: Boolean,
    saving: Boolean,
    imageModifier: Modifier,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        ViewerImageBody(
            imagePath = imagePath,
            originalBitmap = originalBitmap,
            animatedOriginalPath = animatedOriginalPath,
            imageModifier = imageModifier,
        )
        if (originalLoading) {
            InfiniteProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                color = Color.White,
                strokeWidth = 2.dp,
                size = 28.dp,
                orbitingDotSize = 6.dp,
            )
        }
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.62f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(44.dp),
                    backgroundColor = Color.Black.copy(alpha = 0.35f),
                    cornerRadius = 22.dp,
                ) {
                    MiuixIcon(
                        imageVector = MiuixIcons.Back,
                        contentDescription = stringResource(R.string.chat_detail_back),
                        tint = Color.White,
                    )
                }
                IconButton(
                    onClick = onSave,
                    modifier = Modifier.size(44.dp),
                    backgroundColor = Color.Black.copy(alpha = 0.35f),
                    cornerRadius = 22.dp,
                ) {
                    if (saving) {
                        InfiniteProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                            size = 20.dp,
                            orbitingDotSize = 4.dp,
                        )
                    } else {
                        MiuixIcon(
                            imageVector = MiuixIcons.Download,
                            contentDescription = stringResource(R.string.chat_image_save),
                            tint = Color.White,
                        )
                    }
                }
            }
        }
    }
}
