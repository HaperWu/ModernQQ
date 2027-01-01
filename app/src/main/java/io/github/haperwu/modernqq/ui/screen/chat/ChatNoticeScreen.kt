package io.github.haperwu.modernqq.ui.screen.chat

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.haperwu.modernqq.data.model.GroupNotice
import io.github.haperwu.modernqq.data.repository.ChatRepository
import io.github.haperwu.modernqq.data.repository.MessageRepository
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.data.source.DataUpdate
import io.github.haperwu.modernqq.data.source.LiveEvents
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 群公告列表页：展示该群的全部历史群公告（按时间倒序），
 * 每条公告卡片可点击进入详情页看完整正文（不截断）。
 */
@Composable
fun ChatNoticeScreen(chatId: String) {
    val navigator = LocalNavigator.current
    var groupName by remember(chatId) { mutableStateOf("") }
    var notices by remember(chatId) { mutableStateOf<List<GroupNotice>>(emptyList()) }
    var loaded by remember(chatId) { mutableStateOf(false) }
    var loading by remember(chatId) { mutableStateOf(AppDataSources.hasLiveDataSource) }
    var canManage by remember(chatId) { mutableStateOf(false) }
    var refreshTick by remember(chatId) { mutableStateOf(0) }
    var isPullRefreshing by remember(chatId) { mutableStateOf(false) }
    val pullScope = rememberCoroutineScope()
    val onPullRefresh: () -> Unit = {
        if (!isPullRefreshing) {
            if (!AppDataSources.hasLiveDataSource) {
                refreshTick += 1
            } else {
                isPullRefreshing = true
                pullScope.launch {
                    val fresh = withTimeoutOrNull(25_000L) {
                        withContext(Dispatchers.IO) {
                            runCatching {
                                AppDataSources.chatSource?.refreshGroupNotices(chatId)
                            }.getOrNull()
                        }
                    }
                    if (fresh != null) notices = fresh
                    isPullRefreshing = false
                    // 同步群名/权限（若 refresh 返回 null 也顺带走一次缓存重读）
                    refreshTick += 1
                }
            }
        }
    }

    // 首屏快路径：公告列表 loadGroupNotices（bridge 现在缓存优先、后台刷新）立即返回，
    // 先渲染列表/空态，不再等成员角色重试 6×1s；角色由 fast 资料 + dataUpdates 稍后补齐。
    LaunchedEffect(chatId, refreshTick) {
        if (refreshTick > 0) kotlinx.coroutines.delay(150L)
        if (notices.isEmpty() && !loaded) loading = true
        var list = withContext(Dispatchers.IO) {
            runCatching { AppDataSources.chatSource?.loadGroupNotices(chatId) }.getOrNull()
        }.orEmpty()
        var name = ""
        var manage = false
        if (AppDataSources.hasLiveDataSource) {
            // fast 群资料（毫秒级）：拿群名 + 若 members 已就绪则先算发布权限。
            val fast = withContext(Dispatchers.IO) {
                runCatching { AppDataSources.chatSource?.loadChatInfoFast(chatId) }.getOrNull()
            }
            if (fast != null) {
                name = fast.chat.name
                val me = fast.members.firstOrNull { it.isMe }
                manage = fast.members.isNotEmpty() && (me?.isOwner == true || me?.isAdmin == true)
            }
            // 先放开首屏（列表/空态立即可见）。
            groupName = name
            notices = list
            canManage = manage
            loaded = true
            loading = false
            // 后台全量资料（缓存优先）：补最新公告 memo 与真实 members 角色。
            val live = withContext(Dispatchers.IO) {
                runCatching { AppDataSources.chatSource?.loadChatInfo(chatId) }.getOrNull()
            }
            if (live != null) {
                name = live.chat.name
                val me = live.members.firstOrNull { it.isMe }
                manage = live.members.isNotEmpty() && (me?.isOwner == true || me?.isAdmin == true)
                if (list.isEmpty() && live.notice.isNotBlank()) {
                    list = listOf(
                        GroupNotice(id = "memo", title = "群公告", content = live.notice, timeMillis = 0L),
                    )
                }
                Log.i(
                    "ModernQQ",
                    "notice page load: chat=$chatId notices=${list.size} members=${live.members.size} " +
                        "me=${me?.name} owner=${me?.isOwner} admin=${me?.isAdmin} canManage=$manage",
                )
            }
        } else {
            ChatRepository.chatById(chatId)?.let { chat ->
                name = chat.name
                val sample = MessageRepository.chatInfoFor(chat)
                if (list.isEmpty() && sample.notice.isNotBlank()) {
                    list = listOf(
                        GroupNotice(
                            id = "memo",
                            title = "群公告",
                            content = sample.notice,
                            timeMillis = 0L,
                        ),
                    )
                }
            }
        }
        groupName = name
        notices = list
        canManage = manage
        loaded = true
        loading = false
    }
    // 后台公告/资料刷新完成：直接重读缓存数据局部更新列表与发布权限，不重试、不整页 loading。
    LaunchedEffect(chatId) {
        if (!AppDataSources.hasLiveDataSource) return@LaunchedEffect
        LiveEvents.dataUpdates.collect { update ->
            if (update.chatId == chatId &&
                (update.kind == DataUpdate.Kind.NOTICES ||
                    update.kind == DataUpdate.Kind.CHAT_INFO ||
                    update.kind == DataUpdate.Kind.MEMBERS)
            ) {
                val freshList = withContext(Dispatchers.IO) {
                    runCatching { AppDataSources.chatSource?.loadGroupNotices(chatId) }.getOrNull()
                }.orEmpty()
                val info = withContext(Dispatchers.IO) {
                    runCatching { AppDataSources.chatSource?.loadChatInfo(chatId) }.getOrNull()
                }
                val memoContent = info?.notice.orEmpty()
                notices = when {
                    freshList.isEmpty() -> if (memoContent.isNotBlank()) {
                        listOf(
                            GroupNotice(
                                id = "memo",
                                title = "群公告",
                                content = memoContent,
                                timeMillis = 0L,
                            ),
                        )
                    } else {
                        emptyList()
                    }
                    else -> freshList.map { item ->
                        if (item.id == "memo" && memoContent.length > item.content.length) {
                            item.copy(content = memoContent)
                        } else {
                            item
                        }
                    }
                }
                if (info != null) {
                    groupName = info.chat.name
                    val me = info.members.firstOrNull { it.isMe }
                    canManage = info.members.isNotEmpty() &&
                        (me?.isOwner == true || me?.isAdmin == true)
                }
                loaded = true
                loading = false
            }
        }
    }

    val onBack: () -> Unit = { navigator.pop() }
    val onOpenNotice: (GroupNotice) -> Unit = { notice ->
        navigator.push(Route.ChatNoticeDetail(chatId, notice.id))
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    var confirmingIds by remember(chatId) { mutableStateOf(emptySet<String>()) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val confirmOkText = stringResource(R.string.chat_notice_confirm_ok)
    val confirmFailText = stringResource(R.string.chat_notice_confirm_fail)
    val onConfirmNotice: (GroupNotice) -> Unit = { target ->
        if (target.id !in confirmingIds) {
            confirmingIds = confirmingIds + target.id
            scope.launch {
                val ok = confirmNoticeById(chatId, target)
                confirmingIds = confirmingIds - target.id
                if (ok) {
                    notices = notices.map { item ->
                        if (item.id == target.id) {
                            item.copy(
                                isConfirmed = true,
                                confirmCount = if (item.isConfirmed) item.confirmCount else item.confirmCount + 1,
                            )
                        } else {
                            item
                        }
                    }
                    android.widget.Toast.makeText(context, confirmOkText, android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(context, confirmFailText, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    when (LocalUiMode.current) {
        UiMode.Miuix -> ChatNoticeMiuix(
            groupName = groupName,
            notices = notices,
            loaded = loaded,
            loading = loading,
            chatId = chatId,
            canManage = canManage,
            onBack = onBack,
            onOpenNotice = onOpenNotice,
            confirmingIds = confirmingIds,
            onConfirmNotice = onConfirmNotice,
            onRefresh = { refreshTick += 1 },
            isRefreshing = isPullRefreshing,
            onPullRefresh = onPullRefresh,
        )
        UiMode.Material -> ChatNoticeMaterial(
            groupName = groupName,
            notices = notices,
            loaded = loaded,
            loading = loading,
            chatId = chatId,
            canManage = canManage,
            onBack = onBack,
            onOpenNotice = onOpenNotice,
            confirmingIds = confirmingIds,
            onConfirmNotice = onConfirmNotice,
            onRefresh = { refreshTick += 1 },
            isRefreshing = isPullRefreshing,
            onPullRefresh = onPullRefresh,
        )
    }
}

/** 群公告时间显示：yyyy-MM-dd HH:mm；0 表示没有时间（兜底公告）。 */
internal fun formatNoticeTime(timeMillis: Long): String {
    if (timeMillis <= 0L) return ""
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timeMillis))
}


/** 公告确认状态文案（两套 UI 共用，避免文案分叉）。 */
@Composable
internal fun noticeConfirmStatusLabel(notice: GroupNotice): String = when {
    !notice.confirmRequired -> ""
    notice.isConfirmed -> {
        val count = stringResource(R.string.chat_notice_confirm_count, notice.confirmCount.coerceAtLeast(1))
        stringResource(R.string.chat_notice_confirmed_by_you) + " · " + count
    }
    else -> stringResource(R.string.chat_notice_confirm_count, notice.confirmCount)
}

internal fun canConfirmNotice(notice: GroupNotice): Boolean =
    notice.confirmRequired && !notice.isConfirmed && !notice.isMine

internal suspend fun confirmNoticeById(chatId: String, notice: GroupNotice): Boolean {
    if (AppDataSources.hasLiveDataSource) {
        return withContext(Dispatchers.IO) {
            runCatching {
                AppDataSources.chatSource?.confirmGroupNotice(
                    chatId,
                    notice.fid.ifBlank { notice.id },
                ) ?: false
            }.getOrDefault(false)
        }
    }
    kotlinx.coroutines.delay(200L)
    return true
}
