package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.haperwu.modernqq.data.model.GroupNotice
import io.github.haperwu.modernqq.data.repository.ChatRepository
import io.github.haperwu.modernqq.data.repository.MessageRepository
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.data.source.DataUpdate
import io.github.haperwu.modernqq.data.source.LiveEvents
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import android.widget.Toast
import io.github.haperwu.modernqq.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 单条群公告详情页：展示完整公告正文（不截断）。 */
@Composable
fun ChatNoticeDetailScreen(chatId: String, noticeId: String) {
    val navigator = LocalNavigator.current
    var notice by remember(chatId, noticeId) { mutableStateOf<GroupNotice?>(null) }
    var loaded by remember(chatId, noticeId) { mutableStateOf(false) }

    LaunchedEffect(chatId, noticeId) {
        // 兜底逻辑必须保证 loaded 一定置 true，避免异常/无数据时永久停留在加载态。
        notice = runCatching { loadGroupNotice(chatId, noticeId) }.getOrNull()
        loaded = true
    }
    // 后台公告/资料刷新完成后自动重读详情：首屏可能只拿到被 groupMemo 截断的兜底公告。
    LaunchedEffect(chatId, noticeId) {
        if (!AppDataSources.hasLiveDataSource) return@LaunchedEffect
        LiveEvents.dataUpdates.collect { update ->
            if (update.chatId == chatId &&
                (update.kind == DataUpdate.Kind.NOTICES ||
                    update.kind == DataUpdate.Kind.CHAT_INFO ||
                    update.kind == DataUpdate.Kind.MEMBERS)
            ) {
                val fresh = runCatching { loadGroupNotice(chatId, noticeId) }.getOrNull()
                if (fresh != null) {
                    notice = fresh
                    loaded = true
                }
            }
        }
    }

    val onBack: () -> Unit = { navigator.pop() }
    val context = androidx.compose.ui.platform.LocalContext.current
    var confirming by remember(chatId, noticeId) { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val confirmOkText = androidx.compose.ui.res.stringResource(R.string.chat_notice_confirm_ok)
    val confirmFailText = androidx.compose.ui.res.stringResource(R.string.chat_notice_confirm_fail)
    val onConfirm: () -> Unit = {
        val target = notice
        if (target != null && !confirming) {
            confirming = true
            scope.launch {
                val ok = confirmNoticeById(chatId, target)
                confirming = false
                if (ok) {
                    notice = target.copy(
                        isConfirmed = true,
                        confirmCount = if (target.isConfirmed) target.confirmCount else target.confirmCount + 1,
                    )
                    android.widget.Toast.makeText(context, confirmOkText, Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(context, confirmFailText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    when (LocalUiMode.current) {
        UiMode.Miuix -> ChatNoticeDetailMiuix(
            notice = notice,
            loaded = loaded,
            confirming = confirming,
            onConfirm = onConfirm,
            onBack = onBack,
        )
        UiMode.Material -> ChatNoticeDetailMaterial(
            notice = notice,
            loaded = loaded,
            confirming = confirming,
            onConfirm = onConfirm,
            onBack = onBack,
        )
    }
}

/**
 * 读取目标群公告（与群公告列表页 [ChatNoticeScreen] 的数据分支保持一致）：
 * - 宿主(QQ 进程)：优先真实群公告列表；列表为空时用群资料里的公告合成 id="memo" 兜底；
 * - 独立 App(无数据源)：用示例会话 + [MessageRepository.chatInfoFor] 合成群公告，
 *   避免从列表页点进详情后永久空白。
 * 最后按 noticeId 匹配；匹配不到时退回第一条。
 */
private suspend fun loadGroupNotice(chatId: String, noticeId: String): GroupNotice? {
    val source = AppDataSources.chatSource
    val list: List<GroupNotice> = if (source != null) {
        val liveNotices = withContext(Dispatchers.IO) { source.loadGroupNotices(chatId) }.orEmpty()
        val memoNotice = withContext(Dispatchers.IO) { source.loadChatInfo(chatId) }
            ?.notice
            .orEmpty()
        when {
            liveNotices.isEmpty() -> {
                if (memoNotice.isNotBlank()) {
                    listOf(GroupNotice(id = "memo", title = "群公告", content = memoNotice, timeMillis = 0L))
                } else {
                    emptyList()
                }
            }
            else -> liveNotices.map { item ->
                if (item.id == "memo" && memoNotice.length > item.content.length) {
                    item.copy(content = memoNotice)
                } else {
                    item
                }
            }
        }
    } else {
        ChatRepository.chatById(chatId)?.let { chat ->
            val sampleNotice = MessageRepository.chatInfoFor(chat).notice
            if (sampleNotice.isNotBlank()) {
                listOf(GroupNotice(id = "memo", title = "群公告", content = sampleNotice, timeMillis = 0L))
            } else {
                emptyList()
            }
        }.orEmpty()
    }
    return list.firstOrNull { it.id == noticeId } ?: list.firstOrNull()
}
