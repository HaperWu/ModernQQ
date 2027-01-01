package io.github.haperwu.modernqq.ui.component.ime

import android.graphics.Rect
import android.util.Log
import android.view.ViewTreeObserver
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 可靠的键盘高度（dp），用于聊天页内容底部 padding。
 *
 * 统一单位：窗口底边到键盘顶部的距离（包含导航栏高度，未扣除 navigationBarBottom）。
 * 调用方若已有导航栏 padding，用 `(height - navigationBarBottom).coerceAtLeast(0.dp)`。
 * 三个候选源：RootWindowInsets(Type.ime)（不受 decor 消费影响）+ Compose WindowInsets.ime + displayFrame 兜底。
 * 在 OnPreDraw 与 OnGlobalLayout 里都立即刷新，覆盖宿主 `ADJUST_NOTHING` 与 ViewTreeInsets 被消费的机型。
 */
@Composable
fun rememberKeyboardHeightDp(): State<Dp> {
    val view = LocalView.current
    val density = LocalDensity.current
    val composeImePx = WindowInsets.ime.getBottom(density)
    var rootImePx by remember(view) { mutableIntStateOf(0) }
    var frameImePx by remember(view) { mutableIntStateOf(0) }

    DisposableEffect(view) {
        val root = view.rootView
        var lastRootPx = -1
        var lastFramePx = -1
        val refresh: () -> Unit = {
            runCatching {
                val insets = ViewCompat.getRootWindowInsets(root)
                val rPx = if (insets != null && insets.isVisible(WindowInsetsCompat.Type.ime())) {
                    insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                } else {
                    0
                }
                val rect = Rect()
                root.getWindowVisibleDisplayFrame(rect)
                val fPx = if (root.height > 0) (root.height - rect.bottom).coerceAtLeast(0) else 0
                if (rPx != lastRootPx) {
                    lastRootPx = rPx
                    rootImePx = rPx
                }
                if (fPx != lastFramePx) {
                    lastFramePx = fPx
                    frameImePx = fPx
                }
            }
            Unit
        }
        val preDraw = ViewTreeObserver.OnPreDrawListener {
            refresh()
            true
        }
        val globalLayout = ViewTreeObserver.OnGlobalLayoutListener {
            refresh()
        }
        refresh()
        root.viewTreeObserver.addOnPreDrawListener(preDraw)
        root.viewTreeObserver.addOnGlobalLayoutListener(globalLayout)
        onDispose {
            root.viewTreeObserver.removeOnPreDrawListener(preDraw)
            root.viewTreeObserver.removeOnGlobalLayoutListener(globalLayout)
        }
    }

    val effectivePx = maxOf(rootImePx, composeImePx, frameImePx)
    val keyboardHeightDp = with(density) { effectivePx.toDp() }
    val state = remember(view) { mutableStateOfZeroDp() }
    // 仅在变化时更新返回的 State（不会取消 LaunchedEffect(Unit) 里的收集协程）。
    androidx.compose.runtime.SideEffect {
        if (state.value != keyboardHeightDp) state.value = keyboardHeightDp
    }
    LaunchedEffect(effectivePx) {
        Log.d(
            "ModernQQ",
            "ime height: composeInsets=${composeImePx}px rootIme=${rootImePx}px frame=${frameImePx}px dp=${keyboardHeightDp.value}",
        )
    }
    return state
}

private fun mutableStateOfZeroDp(): androidx.compose.runtime.MutableState<Dp> =
    androidx.compose.runtime.mutableStateOf(0.dp)
