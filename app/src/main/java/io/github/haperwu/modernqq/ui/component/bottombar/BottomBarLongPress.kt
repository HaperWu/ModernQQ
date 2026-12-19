package io.github.haperwu.modernqq.ui.component.bottombar

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 底栏 tab 长按检测（不拦截短按点击）：
 * - 只监听 Initial pass，避免被底栏自身的 clickable 消费 down 后误判成长按；
 * - 按住超过系统 longPressTimeout 才触发；短按/滑动不消费事件，交给底栏自己的 clickable；
 * - 长按触发后消费后续事件，防止松手时底栏再切一次页。
 */
internal fun Modifier.longPressTab(onLongPress: () -> Unit): Modifier = pointerInput(onLongPress) {
    awaitEachGesture {
        val down = awaitFirstDown(
            requireUnconsumed = false,
            pass = PointerEventPass.Initial,
        )
        val releasedBeforeLongPress = withTimeoutOrNull(
            viewConfiguration.longPressTimeoutMillis,
        ) {
            var finished = false
            while (!finished) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed) {
                    finished = true
                } else if ((change.position - down.position).getDistance() >
                    viewConfiguration.touchSlop
                ) {
                    finished = true
                }
            }
            true
        } != null
        if (!releasedBeforeLongPress) {
            onLongPress()
            // 长按已触发：消费后续事件，避免松手时触发底栏切页。
            var pressed = true
            while (pressed) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
                pressed = event.changes.any { it.pressed }
            }
        }
    }
}
