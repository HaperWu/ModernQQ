package io.github.haperwu.modernqq.ui.component.ime

import android.util.Log
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/**
 * 宿主 decorView 上分发的 IME insets 底部高度（px）。
 *
 * 由 `UiHost` 的 `setOnApplyWindowInsetsListener` 写入：宿主窗口被改成
 * `SOFT_INPUT_ADJUST_NOTHING`，不同系统版本上 Compose 的 `WindowInsets.ime` 和
 * `getWindowVisibleDisplayFrame` 都可能拿不到键盘高度；decor 直接收到的 insets 最可靠。
 */
internal object HostImeInsets {
    var bottomPx by mutableIntStateOf(0)
        private set

    fun update(px: Int) {
        if (bottomPx != px) bottomPx = px
    }
}

/**
 * 键盘高度（dp），用于聊天页内容整体上移。
 *
 * 统一单位：窗口底边到键盘顶部的距离（包含导航栏高度，未扣除 navigationBarBottom）；
 * 调用方若已有导航栏 padding，用 `(height - navigationBarBottom).coerceAtLeast(0.dp)`。
 *
 * 数据源优先级：
 * 1. [HostImeInsets]（decorView insets 回调写入，最可靠）；
 * 2. 宿主未分发时的回退：Compose `WindowInsets.ime`。
 *
 * 不再用 `getWindowVisibleDisplayFrame` 兜底：列表新增消息触发 layout 时该值会瞬时抖动，
 * 导致键盘展开期间收到多条消息时整页上下跳。
 * 只做布局高度，不做 IME show/hide（那部分在 ChatImeController）。
 */
@Composable
fun rememberKeyboardHeightDp(): State<Dp> {
    val density = LocalDensity.current
    // Compose insets 轨道（仅在宿主 insets 未写入时使用）。
    val composeImePx = WindowInsets.ime.getBottom(density)
    val hostImePx = HostImeInsets.bottomPx
    val effectivePx = if (hostImePx > 0) hostImePx else composeImePx
    val keyboardHeightDp = with(density) { effectivePx.toDp() }
    // 用 State 暴露高度：调用方 LaunchedEffect(Unit) / placement lambda 读取 State.value。
    val state = remember { mutableStateOf(keyboardHeightDp) }
    SideEffect {
        if (state.value != keyboardHeightDp) state.value = keyboardHeightDp
    }
    LaunchedEffect(effectivePx) {
        Log.d(
            "ModernQQ",
            "ime height: host=${hostImePx}px compose=${composeImePx}px dp=${keyboardHeightDp.value}",
        )
    }
    return state
}
