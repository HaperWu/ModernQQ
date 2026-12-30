package io.github.haperwu.modernqq.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressIndicatorDefaults

/**
 * 消息气泡里的进度条组件（文件下载 / 语音播放共用）。
 *
 * Material 3 Expressive 用波浪进度条（[LinearWavyProgressIndicator]），Miuix 用标准直线进度条；
 * `progress == null` 表示不确定态（下载/播放进度未知）。
 * 语音气泡额外提供可拖动 seek 版本（[DraggableWavyProgressBar] / [DraggableMiuixProgressBar]）。
 */

/** Material3 Expressive 波浪进度条：null → 不确定态；[amplitude] 控制波浪幅度（越大越"飘"）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WavyProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
    amplitude: Dp = 4.dp,
) {
    val density = LocalDensity.current
    val amplitudePx = with(density) { amplitude.toPx() }
    if (progress == null) {
        LinearWavyProgressIndicator(
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            amplitude = amplitudePx,
        )
    } else {
        LinearWavyProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            amplitude = { amplitudePx },
        )
    }
}

/** Miuix 标准进度条：null → 不确定态（Miuix 不跟随 M3E 大波浪，保持 4dp 标准样式）。 */
@Composable
fun MiuixProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
) {
    MiuixLinearProgressIndicator(
        modifier = modifier,
        progress = progress?.coerceIn(0f, 1f),
        colors = MiuixProgressIndicatorDefaults.progressIndicatorColors(
            foregroundColor = color,
            backgroundColor = trackColor,
        ),
        height = 4.dp,
    )
}

/**
 * 文件下载进度条（带结束动画）。
 *
 * - 下载中：`progress < 0` 显示不确定态；`>= 0` 显示确定进度并平滑追随；
 * - 下载结束（[downloading] 由 true 变 false）：先把进度条补满到 100%，然后通过
 *   [onPhaseChange] 通知气泡把右侧图标切成「对勾」，停留片刻后进度条淡出收起，
 *   最后恢复为「已下载」打开图标，避免下载完成时进度条瞬间消失。
 *
 * [onPhaseChange] 取值：0 = 常态；1 = 进度条正在补满（隐藏右侧图标）；2 = 下载完成（显示对勾）。
 */
@Composable
fun FileDownloadProgressBar(
    downloading: Boolean,
    progress: Int,
    color: Color,
    trackColor: Color,
    wavy: Boolean,
    modifier: Modifier = Modifier,
    onPhaseChange: (Int) -> Unit = {},
) {
    val currentOnPhaseChange by rememberUpdatedState(onPhaseChange)
    val fill = remember { Animatable(0f) }
    var active by remember { mutableStateOf(downloading) }
    var indeterminate by remember { mutableStateOf(downloading && progress < 0) }

    LaunchedEffect(downloading, progress) {
        if (downloading) {
            active = true
            currentOnPhaseChange(0)
            if (progress >= 0) {
                indeterminate = false
                fill.animateTo(
                    (progress / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(240, easing = LinearOutSlowInEasing),
                )
            } else {
                indeterminate = true
            }
        }
    }
    LaunchedEffect(downloading) {
        if (!downloading && active) {
            indeterminate = false
            // 结束动画：从当前进度补满 → 对勾弹出并停留 → 进度条淡出收起 → 恢复打开图标。
            currentOnPhaseChange(1)
            fill.animateTo(
                1f,
                animationSpec = tween(360, easing = LinearOutSlowInEasing),
            )
            currentOnPhaseChange(2)
            delay(650)
            active = false
            delay(200)
            fill.snapTo(0f)
            currentOnPhaseChange(0)
        }
    }
    AnimatedVisibility(
        visible = active,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(180)) + shrinkVertically(tween(200)),
        modifier = modifier,
    ) {
        if (wavy) {
            WavyProgressBar(
                progress = if (indeterminate) null else fill.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = color,
                trackColor = trackColor,
                amplitude = 4.dp,
            )
        } else {
            MiuixProgressBar(
                progress = if (indeterminate) null else fill.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = color,
                trackColor = trackColor,
            )
        }
    }
}

/**
 * 可拖动 seek 的 Material3 波浪进度条。
 *
 * - [modifier] 决定命中区域（调用方给约 24dp 高，方便手指拖动），进度条视觉高度由 [barHeight] 决定、垂直居中；
 * - 拖动中 [progress] 变化不生效（本地 [dragFraction] 优先），松手回调 [onSeekFinished] 并恢复外部 progress；
 * - 未拖动时显示外部 [progress]。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DraggableWavyProgressBar(
    progress: Float,
    onSeekFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
    amplitude: Dp = 4.dp,
    barHeight: Dp = 10.dp,
) {
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    var barWidthPx by remember { mutableIntStateOf(0) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        WavyProgressBar(
            progress = dragFraction ?: progress.coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight),
            color = color,
            trackColor = trackColor,
            amplitude = amplitude,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .onSizeChanged { barWidthPx = it.width }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragFraction = fractionAt(offset.x, barWidthPx)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = fractionAt(change.position.x, barWidthPx)
                        },
                        onDragEnd = {
                            val fraction = dragFraction
                            dragFraction = null
                            if (fraction != null) onSeekFinished(fraction)
                        },
                        onDragCancel = { dragFraction = null },
                    )
                },
        )
    }
}

/** 可拖动 seek 的 Miuix 标准进度条（结构与 [DraggableWavyProgressBar] 一致）。 */
@Composable
fun DraggableMiuixProgressBar(
    progress: Float,
    onSeekFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
) {
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    var barWidthPx by remember { mutableIntStateOf(0) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        MiuixProgressBar(
            progress = dragFraction ?: progress.coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = color,
            trackColor = trackColor,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .onSizeChanged { barWidthPx = it.width }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragFraction = fractionAt(offset.x, barWidthPx)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = fractionAt(change.position.x, barWidthPx)
                        },
                        onDragEnd = {
                            val fraction = dragFraction
                            dragFraction = null
                            if (fraction != null) onSeekFinished(fraction)
                        },
                        onDragCancel = { dragFraction = null },
                    )
                },
        )
    }
}

/** 手指 x 坐标（相对进度条）→ 0..1 的比例。 */
private fun fractionAt(x: Float, widthPx: Int): Float =
    if (widthPx <= 0) 0f else (x / widthPx).coerceIn(0f, 1f)
