package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import io.github.haperwu.modernqq.data.model.ChatMessage
import io.github.haperwu.modernqq.data.model.ChatMessageType

/**
 * 聊天页列表滚动状态的多页面持有者。
 *
 * 聊天页在打开聊天记录/图片查看器/资料页时可能被 NavDisplay 从组合中移除；
 * 如果每次都新建 [LazyListState]，返回时要靠 index/offset 手动恢复，容易因
 * 隐藏期间消息重载、图片加载导致 item 高度变化而出现错位/闪烁。
 *
 * 这里按 chatId 复用一个 [LazyListState]：页面被移除再重建时直接拿回同一个实例，
 * 滚动位置（首条可见消息 + offset、以及进行中的滚动）天然保持，不再需要复杂的恢复逻辑。
 *
 * 用 LRU 限制条目数，避免打开很多会话后常驻过多状态。
 */
internal class ChatScrollStateHolder(chatId: String) {
    val chatId: String = chatId
    val listState: LazyListState = LazyListState()
    /** 是否已经完成「首次进入滚到底部」定位（跨页面重建保持）。 */
    var initialScrollDone: Boolean = false

    /** 上一次离开聊天页是否前往子页面（聊天记录/图片/资料页等）：返回时保留位置，否则视为重新打开。 */
    var leftToChild: Boolean = false
}

internal object ChatScrollStateStore {
    private const val MAX_HOLDERS = 24
    private val holders = object : LinkedHashMap<String, ChatScrollStateHolder>(16, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<String, ChatScrollStateHolder>,
        ): Boolean = size > MAX_HOLDERS
    }

    @Synchronized
    fun holder(chatId: String): ChatScrollStateHolder =
        holders.getOrPut(chatId) { ChatScrollStateHolder(chatId) }
}

/**
 * 距列表底部是否不超过「两个正常一行文本气泡的高度」（对齐 Material3TIM 92a48a1）。
 *
 * 高度不硬编码：从当前可见的 TEXT 消息里取较短文本条目的高度中位数作为「一个气泡」；
 * 没有文本消息时退回可见 item 高度中位数。下方还有未组合的消息时按气泡高度累计估算距离。
 */
internal fun LazyListState.isNearChatBottom(messages: List<ChatMessage>): Boolean {
    if (!canScrollForward) return true
    val info = layoutInfo
    val lastVisible = info.visibleItemsInfo.lastOrNull() ?: return false
    if (messages.isEmpty()) return true
    val bubblePx = estimateBubbleHeightPx(messages)
    val contentBottom = info.viewportEndOffset - info.afterContentPadding
    val gap = (lastVisible.offset + lastVisible.size - contentBottom).coerceAtLeast(0)
    val itemsBelow = (messages.lastIndex - lastVisible.index).coerceAtLeast(0)
    val remainingPx = gap + itemsBelow * bubblePx
    return remainingPx <= bubblePx * 2f
}

private fun LazyListState.estimateBubbleHeightPx(messages: List<ChatMessage>): Float {
    if (messages.isEmpty()) return 1f
    val info = layoutInfo
    val textHeights = info.visibleItemsInfo.mapNotNull { visible ->
        val message = messages.getOrNull(visible.index)
        if (message?.type == ChatMessageType.TEXT && message.content.length <= 30) {
            visible.size
        } else {
            null
        }
    }.sorted()
    val allHeights = info.visibleItemsInfo.map { it.size }.sorted()
    return (textHeights.getOrNull(textHeights.size / 2)
        ?: allHeights.getOrNull(allHeights.size / 2)
        ?: 1).toFloat().coerceAtLeast(1f)
}

/** 观察当前是否处于「距底 ≤ 2 个气泡」区域，供两套 UI 的「回到底部」按钮共用。 */
@Composable
internal fun rememberNearChatBottom(listState: LazyListState, messages: List<ChatMessage>): Boolean {
    val latestMessages = rememberUpdatedState(messages)
    var nearBottom by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isNearChatBottom(latestMessages.value) }
            .collect { nearBottom = it }
    }
    return nearBottom
}
