package io.github.haperwu.modernqq.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieAnimatable
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition

/**
 * 超级表情渲染：
 * - [animate] = true：有 Lottie 资源时自动循环播放（与原生 QQ 一致）；Lottie 加载中或缺失时退回静态图/文字。
 * - [animate] = false（默认）：只画静态 PNG 首帧（表情面板网格里同时几十个 Lottie 会卡）。
 * - [clickToPlay] = true（兼容旧调用）：点一下播放一次 Lottie 动画，播完回到静态图。
 */
@Composable
fun SuperEmojiAnimation(
    lottiePath: String?,
    imagePath: String?,
    contentDescription: String?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    clickToPlay: Boolean = false,
    /** 外部（整个表情气泡）点击时递增，播放一次动画。 */
    playToken: Int = 0,
) {
    if (clickToPlay && !lottiePath.isNullOrBlank()) {
        ClickableSuperEmoji(
            lottiePath = lottiePath,
            imagePath = imagePath,
            contentDescription = contentDescription,
            fallbackText = fallbackText,
            modifier = modifier,
            playToken = playToken,
        )
        return
    }
    // 自动循环播放模式（聊天里的超级表情）：优先 Lottie 循环播放，加载中/失败时退回静态图。
    if (animate && !lottiePath.isNullOrBlank()) {
        val composition by rememberLottieComposition(LottieCompositionSpec.File(lottiePath))
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = modifier,
                contentScale = ContentScale.Fit,
            )
            return
        }
        // Lottie 还没解析好 / 解析失败：继续走静态图和文案兜底，避免整格空白。
    }
    // 静态 PNG：解码一次、绘制成本极低；解码失败时不能直接 return 空白，要继续走 Lottie/文字兜底。
    if (!imagePath.isNullOrBlank()) {
        val bitmap = rememberLocalImage(imagePath, maxDimension = 256)
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = modifier,
            )
            return
        }
    }
    if (!lottiePath.isNullOrBlank()) {
        val composition by rememberLottieComposition(LottieCompositionSpec.File(lottiePath))
        if (composition != null) {
            if (animate) {
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = modifier,
                    contentScale = ContentScale.Fit,
                )
            } else {
                LottieAnimation(
                    composition = composition,
                    progress = { 0f },
                    modifier = modifier,
                    contentScale = ContentScale.Fit,
                )
            }
            return
        }
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(text = fallbackText)
    }
}

@Composable
private fun ClickableSuperEmoji(
    lottiePath: String,
    imagePath: String?,
    contentDescription: String?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    playToken: Int = 0,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.File(lottiePath))
    val animatable = rememberLottieAnimatable()
    var clickToken by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    LaunchedEffect(clickToken, playToken) {
        val comp = composition ?: return@LaunchedEffect
        if (clickToken == 0 && playToken == 0) return@LaunchedEffect
        playing = true
        runCatching {
            animatable.animate(
                composition = comp,
                iterations = 1,
            )
        }
        playing = false
    }
    val clickModifier = modifier.clickable(
        role = Role.Button,
        onClickLabel = "播放表情动画",
        indication = null,
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
    ) {
        clickToken += 1
    }
    Box(modifier = clickModifier, contentAlignment = Alignment.Center) {
        if (playing && composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { animatable.progress },
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } else {
            val bitmap = rememberLocalImage(imagePath, maxDimension = 256)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (composition != null) {
                LottieAnimation(
                    composition = composition,
                    progress = { 0f },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = fallbackText)
                }
            }
        }
    }
}
