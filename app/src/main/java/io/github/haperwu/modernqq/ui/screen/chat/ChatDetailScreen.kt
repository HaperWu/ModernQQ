package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.content.ContentValues
import android.content.Intent
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import io.github.haperwu.modernqq.ui.util.ExternalLink
import io.github.haperwu.modernqq.xposed.DiagLog
import io.github.haperwu.modernqq.xposed.QqBridge
import io.github.haperwu.modernqq.ui.util.CardAppJump
import android.provider.MediaStore
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.model.ChatInfoData
import io.github.haperwu.modernqq.data.model.ChatItem
import io.github.haperwu.modernqq.data.model.ChatMessage
import io.github.haperwu.modernqq.data.model.DataLine
import io.github.haperwu.modernqq.data.model.ChatMember
import io.github.haperwu.modernqq.data.model.GroupMemberRole
import io.github.haperwu.modernqq.data.model.toGroupRoleMap
import io.github.haperwu.modernqq.data.model.CustomEmoji
import io.github.haperwu.modernqq.data.model.SuperEmojiItem
import io.github.haperwu.modernqq.data.model.SystemFaceItem
import io.github.haperwu.modernqq.data.model.ChatMessageType
import io.github.haperwu.modernqq.data.model.ChatSendState
import io.github.haperwu.modernqq.data.model.ChatPartKind
import io.github.haperwu.modernqq.data.repository.ChatRepository
import io.github.haperwu.modernqq.data.linkcard.LinkCardEngine
import io.github.haperwu.modernqq.data.linkcard.LinkCardSendResult
import io.github.haperwu.modernqq.data.linkcard.LinkCardTemplates
import io.github.haperwu.modernqq.data.repository.LiveChats
import io.github.haperwu.modernqq.data.repository.SettingsRepositoryImpl
import io.github.haperwu.modernqq.data.repository.MessageRepository
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.data.source.AtTarget
import io.github.haperwu.modernqq.data.source.DataUpdate
import io.github.haperwu.modernqq.data.source.LiveEvents
import io.github.haperwu.modernqq.ui.component.ime.ChatImeController
import io.github.haperwu.modernqq.ui.component.VoicePlaybackController
import io.github.haperwu.modernqq.ui.screen.chat.ChatAttachAction
import java.io.File
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 聊天详情页入口：先解析会话（最近会话命中 → 直接渲染；否则异步 loadChatInfoFast/loadChatInfo
 * 构造临时 ChatItem，覆盖群助手二级页里不在最近会话列表的群），再交给 [ChatDetailContent]。
 *
 * 导航约定：MainActivity 通过 `Route.ChatDetail(chatId)` 调用，签名保持不变。
 */
/** 撤回后「重新编辑」：灰条消息 id + 原消息文本。 */
internal data class RecallReedit(val tipMessageId: String, val text: String)

@Composable
fun ChatDetailScreen(
    chatId: String,
    jumpToSeq: Long = 0L,
    jumpToMsgId: Long = 0L,
) {
    // 「服务号」聚合目录 / 「QQ提醒」通知伪会话没有真实聊天消息：
    // 任何路径（消息列表、联系人「其他」、搜索、通知跳转）点进来都直接展示对应聚合页，
    // 避免打开一个空白聊天页（「啥也看不见」）。
    if (chatId == QqBridge.SERVICE_FOLDER_CHAT_ID) {
        io.github.haperwu.modernqq.ui.screen.contacts.ServiceFolderScreen()
        return
    }
    if (chatId.startsWith("tim_132_")) {
        io.github.haperwu.modernqq.ui.screen.contacts.ReminderListScreen()
        return
    }
    val navigator = LocalNavigator.current
    var chat by remember(chatId) { mutableStateOf(ChatRepository.chatById(chatId)) }
    var loading by remember(chatId) { mutableStateOf(chat == null) }
    var failed by remember(chatId) { mutableStateOf(false) }
    var retryTick by remember(chatId) { mutableIntStateOf(0) }

    LaunchedEffect(chatId, retryTick) {
        if (chat != null) return@LaunchedEffect
        loading = true
        failed = false
        val source = AppDataSources.chatSource
        if (source == null) {
            failed = true
            loading = false
            return@LaunchedEffect
        }
        // 先快路径（毫秒级缓存），再全量兜底；群助手群可能只在这条路径可见。
        var info = withContext(Dispatchers.IO) {
            runCatching { source.loadChatInfoFast(chatId) }.getOrNull()
        }
        if (info == null) {
            info = withContext(Dispatchers.IO) {
                runCatching { source.loadChatInfo(chatId) }.getOrNull()
            }
        }
        val resolved = info?.toTemporaryChatItem(chatId)
        if (resolved != null) {
            chat = resolved
            failed = false
        } else {
            failed = true
        }
        loading = false
    }

    val resolvedChat = chat
    if (resolvedChat == null) {
        ChatDetailPlaceholder(
            loading = loading,
            failed = failed,
            onBack = { navigator.pop() },
            onRetry = { retryTick += 1 },
        )
        return
    }
    ChatDetailContent(
        chat = resolvedChat,
        chatId = chatId,
        jumpToSeq = jumpToSeq,
        jumpToMsgId = jumpToMsgId,
    )
}

/** 临时 ChatItem：chat 不在最近会话列表（如群助手页的群）时，用 loadChatInfo 结果构造。 */
private fun ChatInfoData.toTemporaryChatItem(chatId: String): ChatItem = ChatItem(
    id = chatId,
    name = chat.name,
    lastMessage = "",
    timeLabel = "",
    unreadCount = 0,
    isPinned = false,
    isMuted = chat.isMuted,
    isGroup = chat.isGroup,
    avatarSeed = chat.avatarSeed,
    memberCount = effectiveMemberCount(this),
    isOnline = chat.isOnline,
    avatarPath = chat.avatarPath,
)

/** 聊天详情页正文（会话已解析）。 */
@Composable
private fun ChatDetailContent(
    chat: ChatItem,
    chatId: String,
    jumpToSeq: Long,
    jumpToMsgId: Long,
) {
    val navigator = LocalNavigator.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val focusManager = LocalFocusManager.current
    val view = LocalView.current
    // IME 补丁统一收敛到 ChatImeController（行为基线 v0.5.188），页面只做 attach/clearFocus/通知。
    val imeController = remember { ChatImeController(context) }
    androidx.compose.runtime.SideEffect { imeController.attach(view) }
    fun clearInputFocus() {
        focusManager.clearFocus(force = true)
    }
    // 标题返回：清焦点 + 收起 IME 后 pop（系统返回手势由系统先收键盘，不特殊处理）。
    val onBack: () -> Unit = {
        clearInputFocus()
        imeController.hideIme("title-back")
        navigator.pop()
    }

    val meName = stringResource(R.string.chat_sender_me)
    // w3：乐观气泡首帧即用本机真实头像。
    val selfCustomAvatar by io.github.haperwu.modernqq.data.repository.SelfAvatar.flow
        .collectAsState(initial = io.github.haperwu.modernqq.data.repository.SelfAvatar.resolve(context, null))
    val liveMessages = AppDataSources.hasLiveMessages
    val scope = rememberCoroutineScope()
    // 进入聊天页/切换会话：先清掉上一个页面或会话残留的输入焦点与输入连接，
    // 避免「A 聊天输入后退出→进 B 点输入框无法输入」。进入不自动弹键盘（show 逻辑只在点击/焦点时触发）。
    LaunchedEffect(chat.id) {
        // 进入/切换会话：清焦点 + 通知 controller 切到新会话（重置首次焦点重绑标志）；
        // 进入页面不主动 show，用户点输入框才由 controller 走 show 阶梯。
        clearInputFocus()
        imeController.noteChatChanged(chat.id)
    }
    // 横滑退出/任何 pop：本页不再是返回栈栈顶时立即收键盘（早于 dispose，覆盖横滑 dismiss 过渡动画），
    // 标题返回/系统返回同样经过此路径；再次压栈（如打开聊天信息页）时也会收起键盘，行为符合预期。
    val currentTopRoute = navigator.current()
    val isTopChatRoute = currentTopRoute is Route.ChatDetail && currentTopRoute.chatId == chatId
    LaunchedEffect(isTopChatRoute) {
        if (!isTopChatRoute) {
            clearInputFocus()
            imeController.onRouteLeaving()
        }
    }
    // 页面被压入返回栈/后台（ON_PAUSE）时也清焦点收 IME，避免回到旧聊天时残留焦点/输入连接。
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, chat.id) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                clearInputFocus()
                imeController.hideIme("on-pause")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // 记录当前会话（后台提醒用它判断：正在看的会话不再发通知）；离开/切会话时停止语音播放并收 IME。
    DisposableEffect(chat.id) {
        io.github.haperwu.modernqq.data.source.AppUiState.currentChatId = chat.id
        onDispose {
            if (io.github.haperwu.modernqq.data.source.AppUiState.currentChatId == chat.id) {
                io.github.haperwu.modernqq.data.source.AppUiState.currentChatId = null
            }
            VoicePlaybackController.stop()
            // 离开页面/切换会话：取消应用内录音并删除临时文件（不发送）。
            runCatching { AppDataSources.messageSource?.cancelVoiceRecord() }
            // 兜底退出路径：页面销毁时清焦点并取消 controller 内部协程。
            clearInputFocus()
            imeController.onScreenDisposed()
        }
    }
    var baseMessages by remember(chat.id) {
        // 同步读内存预览缓存（零 IO）：导航转场第一帧就能渲染上次的消息气泡。
        mutableStateOf(
            if (liveMessages) {
                ChatMessagePreviewCache.get(chat.id)
            } else {
                MessageRepository.messagesFor(chat)
            },
        )
    }
    var localMessages by remember(chat.id) { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var localSeq by remember(chat.id) { mutableIntStateOf(0) }
    // 乐观消息发送失败：保留气泡并在 +1 位置显示感叹号（点击可重发）。
    var failedLocalMessageIds by remember(chat.id) { mutableStateOf<Set<String>>(emptySet()) }
    /** 点击失败感叹号后待确认重发的消息。 */
    var retryMessage by remember(chat.id) { mutableStateOf<ChatMessage?>(null) }

    // 「加载更早消息」：olderMessages 为已加载的历史（升序），与最新一页合并去重。
    var olderMessages by remember(chat.id) { mutableStateOf<List<ChatMessage>>(emptyList()) }
    // 「查找聊天记录」跳转要等首屏消息加载完再定位，否则会被首屏「滚到底部」覆盖。
    var initialMessagesLoaded by remember(chat.id) { mutableStateOf(false) }
    var isLoadingOlder by remember(chat.id) { mutableStateOf(false) }
    var hasMoreOlder by remember(chat.id) { mutableStateOf(true) }
    // 「跳转到旧消息」后，olderMessages 与最新一页之间可能存在一段未加载的中间历史：
    // 用户向下滚动到已加载区域末尾时，按 seq 向后补页，避免直接跳到最近几条。
    var hasNewerGap by remember(chat.id) { mutableStateOf(false) }
    var newerCursorSeq by remember(chat.id) { mutableStateOf(0L) }
    var loadingNewerPage by remember(chat.id) { mutableStateOf(false) }
    val messages = remember(baseMessages, localMessages, olderMessages) {
        mergeHistoryMessages(olderMessages, baseMessages + localMessages)
    }

    var resolvedFilePaths by remember(chat.id) { mutableStateOf<Map<Long, String>>(emptyMap()) }
    LaunchedEffect(chat.id, messages) {
        val pendingFiles = messages.filter {
            it.type == ChatMessageType.FILE && it.elementId != 0L &&
                !resolvedFilePaths.containsKey(it.chatRecordMsgId) &&
                (it.mediaPath.isNullOrBlank() || !java.io.File(it.mediaPath).isFile)
        }
        if (pendingFiles.isEmpty()) return@LaunchedEffect
        val source = AppDataSources.messageSource ?: return@LaunchedEffect
        val found = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val outMap = HashMap<Long, String>()
            pendingFiles.forEach { m ->
                runCatching {
                    source.downloadedFilePath(chat.id, m.chatRecordMsgId, m.elementId)
                }.getOrNull()?.takeIf { java.io.File(it).isFile }?.let { outMap[m.chatRecordMsgId] = it }
            }
            outMap
        }
        if (found.isNotEmpty()) resolvedFilePaths = resolvedFilePaths + found
    }
    val resolvedMessages = androidx.compose.runtime.remember(messages, resolvedFilePaths) {
        messages.map { m ->
            val path = resolvedFilePaths[m.chatRecordMsgId]
            if (m.type == ChatMessageType.FILE && !path.isNullOrBlank() && path != m.mediaPath) {
                m.copy(mediaPath = path)
            } else {
                m
            }
        }
    }
    val selfBubbleAvatarPath: String? = remember(
        selfCustomAvatar,
        ChatRepository.profile.avatarPath,
        baseMessages.lastOrNull { it.isMe && !it.senderAvatarPath.isNullOrBlank() }?.senderAvatarPath,
    ) {
        val recent = baseMessages.lastOrNull { it.isMe && !it.senderAvatarPath.isNullOrBlank() }?.senderAvatarPath
        io.github.haperwu.modernqq.data.repository.SelfAvatar.resolve(
            context,
            selfCustomAvatar ?: recent ?: ChatRepository.profile.avatarPath,
        )
    }

    // 文件本地路径回填：下载/扫描完成后直接更新三份消息副本，气泡立刻从「下载」变「打开」，
    // 不依赖下一次整页 reload（olderMessages 里也可能是同一条文件的旧副本）。
    fun markFileDownloaded(path: String, msgId: Long) {
        fun List<ChatMessage>.patched(): List<ChatMessage> = map { item ->
            if (item.chatRecordMsgId == msgId && item.type == ChatMessageType.FILE) {
                item.copy(mediaPath = path)
            } else {
                item
            }
        }
        if (baseMessages.any { it.chatRecordMsgId == msgId && it.mediaPath != path }) {
            baseMessages = baseMessages.patched()
        }
        if (olderMessages.any { it.chatRecordMsgId == msgId && it.mediaPath != path }) {
            olderMessages = olderMessages.patched()
        }
        if (localMessages.any { it.chatRecordMsgId == msgId && it.mediaPath != path }) {
            localMessages = localMessages.patched()
        }
    }

    fun refreshNewerGap(older: List<ChatMessage>) {
        val oldMaxSeq = older.mapNotNull { it.seq.takeIf { seq -> seq > 0L } }.maxOrNull() ?: 0L
        val baseMinSeq = baseMessages.mapNotNull { it.seq.takeIf { seq -> seq > 0L } }.minOrNull() ?: 0L
        if (oldMaxSeq > 0L && baseMinSeq > 0L) {
            newerCursorSeq = oldMaxSeq
            hasNewerGap = oldMaxSeq < baseMinSeq
        } else {
            hasNewerGap = false
        }
    }

    suspend fun loadNewerPage() {
        if (!hasNewerGap || loadingNewerPage) return
        loadingNewerPage = true
        try {
            val page = withContext(Dispatchers.IO) {
                AppDataSources.messageSource?.loadNewerMessages(chat.id, newerCursorSeq, 60)
            }.orEmpty()
            if (page.isEmpty()) {
                hasNewerGap = false
                return
            }
            olderMessages = (olderMessages + page)
                .distinctBy { it.chatRecordMsgId }
                .sortedBy { it.timestampMs }
            val pageMaxSeq = page.mapNotNull { it.seq.takeIf { seq -> seq > 0L } }.maxOrNull() ?: 0L
            val baseMinSeq = baseMessages.mapNotNull { it.seq.takeIf { seq -> seq > 0L } }.minOrNull() ?: 0L
            newerCursorSeq = pageMaxSeq
            hasNewerGap = page.size >= 60 && pageMaxSeq > 0L && baseMinSeq > 0L && pageMaxSeq < baseMinSeq
        } finally {
            loadingNewerPage = false
        }
    }
    val onRequestNewerMessages: () -> Unit = { scope.launch { loadNewerPage() } }

    // 最新一页刷新（新消息到达 / 防撤回轮询 reload）后，已加载的更早历史与最新一页之间
    // 可能出现缺口：例如上翻加载过更早消息，之后会话又来了新消息，baseMessages 被换成
    // 新的一页（最近 40 条），olderMessages 末尾还停在旧位置，中间那一段就"凭空消失"，
    // 只有大退重进（olderMessages 清空）重新分页才会回来。
    // 这里在后台按 seq 把缺口一页页补回 olderMessages；「跳转到旧消息」的场景由
    // hasNewerGap + 用户下滑触发补页，不走这里，避免一次拉完整段长历史。
    LaunchedEffect(chat.id, baseMessages, olderMessages, hasNewerGap) {
        if (!liveMessages || hasNewerGap || olderMessages.isEmpty()) return@LaunchedEffect
        var guard = 0
        while (guard < 40) {
            val olderMaxSeq = olderMessages
                .mapNotNull { it.seq.takeIf { seq -> seq > 0L } }
                .maxOrNull() ?: return@LaunchedEffect
            val baseMinSeq = baseMessages
                .mapNotNull { it.seq.takeIf { seq -> seq > 0L } }
                .minOrNull() ?: return@LaunchedEffect
            if (olderMaxSeq >= baseMinSeq) return@LaunchedEffect
            if (guard == 0) {
                DiagLog.record(
                    null,
                    "historyGap: fill chat=${chat.id} from=$olderMaxSeq to=$baseMinSeq",
                )
            }
            val page = withContext(Dispatchers.IO) {
                runCatching {
                    AppDataSources.messageSource?.loadNewerMessages(chat.id, olderMaxSeq, 60)
                }.getOrNull()
            }.orEmpty().filter { it.seq > olderMaxSeq }
            if (page.isEmpty()) return@LaunchedEffect
            olderMessages = (olderMessages + page)
                .distinctBy { it.chatRecordMsgId }
                .sortedBy { it.timestampMs }
            guard++
        }
    }

    // 同步当前会话所有可见图片到查看器相册（供左右滑动切换 + 九宫格列表）。
    LaunchedEffect(chat.id, messages) {
        val items = ArrayList<ChatGalleryImage>()
        val seen = HashSet<String>()
        fun addImage(path: String?, msgId: Long, elementId: Long, width: Int, height: Int) {
            if (path.isNullOrBlank()) return
            val key = "i:$msgId:$elementId"
            if (!seen.add(key)) return
            items.add(
                ChatGalleryImage(
                    imagePath = path,
                    chatId = chat.id,
                    msgId = msgId,
                    elementId = elementId,
                    width = width,
                    height = height,
                ),
            )
        }
        fun addVideo(message: ChatMessage) {
            if (message.msgId == 0L) return
            val key = "v:${message.msgId}:${message.elementId}"
            if (!seen.add(key)) return
            items.add(
                ChatGalleryImage(
                    imagePath = message.videoThumbPath.orEmpty(),
                    chatId = chat.id,
                    msgId = message.msgId,
                    elementId = message.elementId,
                    width = message.imageWidth,
                    height = message.imageHeight,
                    isVideo = true,
                    videoPath = message.videoPath.orEmpty(),
                ),
            )
        }
        messages.forEach { message ->
            when (message.type) {
                ChatMessageType.IMAGE -> if (!message.isEmojiImage) {
                    addImage(message.imagePath, message.msgId, message.elementId, message.imageWidth, message.imageHeight)
                }
                ChatMessageType.VIDEO -> addVideo(message)
                else -> Unit
            }
            message.parts.forEach { part ->
                if (part.kind == ChatPartKind.IMAGE && !part.emojiImage) {
                    addImage(part.imagePath, message.msgId, part.elementId, part.imageWidth, part.imageHeight)
                }
            }
        }
        if (items.isNotEmpty()) ChatImageGallery.update(chat.id, items)
    }

    // bridge 侧已取回的更早消息条数：olderMessages 还会并入补缺口/跳转的 chunk，
    // 不能直接拿它的 size 判断「是否还有更多」。
    var olderBridgeSize by remember(chat.id) { mutableIntStateOf(0) }
    // 静默加载一页更早历史（不经过下拉刷新 UI，不产生下拉动画）。
    suspend fun loadOlderPage(quiet: Boolean): Boolean {
        if (!liveMessages || isLoadingOlder || !hasMoreOlder) return false
        isLoadingOlder = true
        try {
            val older = withContext(Dispatchers.IO) {
                AppDataSources.messageSource?.loadOlderMessages(chat.id)
            }
            val prevBridgeSize = olderBridgeSize
            // 契约：null = 失败/超时（保留 hasMoreOlder 允许重试）；空列表 = 真正没有更早消息。
            when {
                older == null -> {
                    if (!quiet) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.group_files_load_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                    return false
                }
                older.isEmpty() || older.size <= prevBridgeSize -> {
                    hasMoreOlder = false
                    if (!quiet && olderMessages.isNotEmpty()) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.chat_load_older_empty),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                    return false
                }
                else -> {
                    olderBridgeSize = older.size
                    // 与现有 olderMessages 合并：其中可能已有「补缺口 / 跳转」并入的消息，直接覆盖会丢。
                    olderMessages = (older + olderMessages)
                        .distinctBy { it.chatRecordMsgId }
                        .sortedBy { it.timestampMs }
                    refreshNewerGap(older)
                    return true
                }
            }
        } finally {
            isLoadingOlder = false
        }
    }

    val onLoadOlder: () -> Unit = {
        if (liveMessages && !isLoadingOlder && hasMoreOlder) {
            scope.launch { loadOlderPage(quiet = false) }
        }
    }

    // 更早消息里的图片/视频缩略图是内核异步下载的：首次映射时路径为空，
    // 下载完成后需要重新 map 才能显示。这里在 olderMessages 里仍有缺失媒体时轮询刷新
    // （只重新映射已缓存 record，不会继续向上加载新分页）。
    var olderMediaReloadAttempts by remember(chat.id) { mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(chat.id, olderMessages) {
        if (!liveMessages || olderMessages.isEmpty()) return@LaunchedEffect
        fun missingMedia(message: ChatMessage): Boolean =
            message.parts.any { it.kind == ChatPartKind.IMAGE && it.imagePath.isNullOrBlank() } ||
                (message.type == ChatMessageType.IMAGE && message.imagePath.isNullOrBlank()) ||
                (message.type == ChatMessageType.VIDEO && message.videoThumbPath.isNullOrBlank())
        val hasMissing = olderMessages.any(::missingMedia)
        if (!hasMissing) {
            olderMediaReloadAttempts = 0
            return@LaunchedEffect
        }
        if (olderMediaReloadAttempts >= 15) return@LaunchedEffect
        delay(1200)
        olderMediaReloadAttempts += 1
        val refreshed = withContext(Dispatchers.IO) {
            AppDataSources.messageSource?.reloadOlderMessages(chat.id)
        }
        if (refreshed != null && refreshed.isNotEmpty()) {
            // 保留 loadHistoryAround/事件跳转额外并入的 chunk，按 msgId 合并。
            val merged = (refreshed + olderMessages)
                .distinctBy { it.chatRecordMsgId }
                .sortedBy { it.timestampMs }
            if (merged != olderMessages) olderMessages = merged
        }
    }

    // 点击引用条：静默加载历史直到找到被引用消息，再让聊天页滚动定位。
    var pendingJumpMessage by remember(chat.id) { mutableStateOf<ChatMessage?>(null) }

    // 从「查找聊天记录」点进来：按 seq/msgId 直接取目标附近一段历史并定位。
    androidx.compose.runtime.LaunchedEffect(chat.id, jumpToSeq, jumpToMsgId, initialMessagesLoaded) {
        if ((jumpToSeq <= 0L && jumpToMsgId <= 0L) || !liveMessages) return@LaunchedEffect
        // 等首屏消息先加载完，避免跳转后被「进入聊天滚到底部」覆盖。
        if (!initialMessagesLoaded) return@LaunchedEffect
        val chunk = withContext(Dispatchers.IO) {
            if (jumpToSeq > 0L) {
                AppDataSources.messageSource?.loadHistoryAround(chat.id, jumpToSeq, 80)
            } else {
                null
            }
        }.orEmpty()
        val target = chunk.firstOrNull {
            (jumpToSeq > 0L && it.seq == jumpToSeq) ||
                (jumpToMsgId > 0L && it.chatRecordMsgId == jumpToMsgId)
        } ?: (baseMessages + olderMessages).firstOrNull {
            (jumpToSeq > 0L && it.seq == jumpToSeq) ||
                (jumpToMsgId > 0L && it.chatRecordMsgId == jumpToMsgId)
        }
        if (target != null) {
            if (chunk.isNotEmpty()) {
                olderMessages = (olderMessages + chunk)
                    .distinctBy { it.chatRecordMsgId }
                    .sortedBy { it.timestampMs }
            }
            pendingJumpMessage = target
        } else {
            android.widget.Toast.makeText(
                context,
                "没有找到该聊天记录",
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }

    // ---------- 多选 / 转发 ----------
    var selectionMode by remember(chat.id) { mutableStateOf(false) }
    var selectedMessageIds by remember(chat.id) { mutableStateOf<Set<Long>>(emptySet()) }
    val onToggleSelectMessage: (ChatMessage) -> Unit = { message ->
        val id = message.chatRecordMsgId
        if (id != 0L) {
            selectedMessageIds = if (id in selectedMessageIds) {
                selectedMessageIds - id
            } else {
                selectedMessageIds + id
            }
        }
    }
    val onExitSelection: () -> Unit = {
        selectionMode = false
        selectedMessageIds = emptySet()
    }
    val onEnterSelection: (ChatMessage) -> Unit = { message ->
        selectionMode = true
        val id = message.chatRecordMsgId
        if (id != 0L) selectedMessageIds = selectedMessageIds + id
    }
    val onForwardSelected: (merged: Boolean) -> Unit = { merged ->
        val ids = selectedMessageIds.toList()
        if (ids.isNotEmpty()) {
            onExitSelection()
            navigator.push(Route.Forward(chat.id, ids, merged = merged))
        }
    }

    // ---------- 长按菜单：单条转发 / +1 ----------
    // 单条消息转发：携带来源摘要进入转发页，顶部预览卡展示「转发 1 条消息 + 摘要首行」。
    val forwardImageLabel = stringResource(R.string.chat_image_message)
    val forwardVideoLabel = "[" + stringResource(R.string.chat_video_title) + "]"
    val forwardVoiceLabel = "[" + stringResource(R.string.chat_voice) + "]"
    val forwardFileLabel = stringResource(R.string.chat_file_message)
    val forwardRedPacketLabel = "[" + stringResource(R.string.chat_red_packet) + "]"
    val forwardLinkLabel = stringResource(R.string.chat_link_message)
    val forwardRecordLabel = "[" + stringResource(R.string.chat_record_title) + "]"
    val forwardUnsupportedLabel = stringResource(R.string.chat_forward_unsupported)
    val forwardPreviewOf: (ChatMessage) -> String = { message ->
        message.content.trim().ifEmpty {
            when (message.type) {
                ChatMessageType.IMAGE -> forwardImageLabel
                ChatMessageType.VIDEO -> forwardVideoLabel
                ChatMessageType.VOICE -> forwardVoiceLabel
                ChatMessageType.FILE -> forwardFileLabel
                ChatMessageType.RED_PACKET -> forwardRedPacketLabel
                ChatMessageType.LINK -> forwardLinkLabel
                ChatMessageType.CHAT_RECORD -> forwardRecordLabel
                else -> ""
            }
        }.take(200)
    }
    val onForwardMessage: (ChatMessage) -> Unit = { message ->
        val id = message.chatRecordMsgId
        if (id != 0L) {
            navigator.push(Route.Forward(chat.id, listOf(id), preview = forwardPreviewOf(message)))
        } else {
            android.widget.Toast.makeText(
                context,
                forwardUnsupportedLabel,
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }

    // +1（表情回应）本地反馈：记录"自己成功 +1 过的消息 id"，用于气泡旁的小「+1」标记。
    // 记录落在 [io.github.haperwu.modernqq.data.repository.PlusOneMarks]（按会话持久化），
    // 所以离开聊天页再进来标记还在，同一条消息也不会被重复 +1。
    // 内核调用是阻塞的，统一放 IO，成功后才点亮标记，避免假反馈。
    var plusOneMessageIds by remember(chat.id) {
        mutableStateOf(
            runCatching {
                io.github.haperwu.modernqq.data.repository.PlusOneMarks.marks(chat.id)
            }.getOrDefault(emptySet()),
        )
    }
    var plusOneInFlight by remember(chat.id) { mutableStateOf<Set<Long>>(emptySet()) }
    val plusOneDoneLabel = stringResource(R.string.chat_plus_one_done)
    val plusOneAlreadyLabel = stringResource(R.string.chat_plus_one_already)
    val plusOneUnsupportedLabel = stringResource(R.string.chat_plus_one_unsupported)
    // 「双击加一」设置：气泡右侧显示 +1 / 双击复读。设置页切换后回到聊天页（ON_RESUME）重新读取。
    var showDoubleTapPlusOne by remember {
        mutableStateOf(runCatching { SettingsRepositoryImpl().enableDoubleTapPlusOne }.getOrDefault(false))
    }
    // 顶栏名称左侧头像开关（默认开；从设置页切回时 ON_RESUME 重新读取）。
    var showChatTopBarAvatar by remember {
        mutableStateOf(runCatching { SettingsRepositoryImpl().showChatTopBarAvatar }.getOrDefault(true))
    }
    var enablePokeAvatar by remember {
        mutableStateOf(runCatching { SettingsRepositoryImpl().enablePokeAvatar }.getOrDefault(false))
    }
    val plusOneSettingsLifecycle = LocalLifecycleOwner.current
    DisposableEffect(plusOneSettingsLifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                showDoubleTapPlusOne = runCatching {
                    SettingsRepositoryImpl().enableDoubleTapPlusOne
                }.getOrDefault(false)
                showChatTopBarAvatar = runCatching {
                    SettingsRepositoryImpl().showChatTopBarAvatar
                }.getOrDefault(true)
                enablePokeAvatar = runCatching {
                    SettingsRepositoryImpl().enablePokeAvatar
                }.getOrDefault(false)
                // 回到聊天页时补推 outbox 里没同步成功的 +1（不可用时会在 PlusOneSync 里保留）。
                scope.launch {
                    runCatching {
                        io.github.haperwu.modernqq.data.repository.PlusOneSync.flush()
                    }
                }
            }
        }
        plusOneSettingsLifecycle.lifecycle.addObserver(observer)
        onDispose { plusOneSettingsLifecycle.lifecycle.removeObserver(observer) }
    }
    val plusOneUnavailableLabel = stringResource(R.string.chat_plus_one_unavailable)
    val plusOneFailedLabel = stringResource(R.string.chat_plus_one_failed)
    val plusOneForwardFailedLabel = stringResource(R.string.chat_plus_one_forward_failed)
    val showToast: (String) -> Unit = { text ->
        android.widget.Toast.makeText(context, text, android.widget.Toast.LENGTH_SHORT).show()
    }
    val onPlusOne: (ChatMessage) -> Unit = { message ->
        val msgId = message.chatRecordMsgId
        val source = AppDataSources.messageSource
        when {
            msgId == 0L -> showToast(plusOneUnsupportedLabel)
            msgId in plusOneMessageIds -> showToast(plusOneAlreadyLabel)
            // 同一消息的请求还在飞：忽略重复点击，避免并发重复 +1。
            msgId in plusOneInFlight -> Unit
            source == null -> showToast(plusOneUnavailableLabel)
            else -> {
                plusOneInFlight = plusOneInFlight + msgId
                scope.launch {
                    // 桥接里已经把「非文本消息」的复读做成「转发到当前会话」：
                    // 纯文本重发一次，图片/视频/语音/文件/红包等走 forwardMessages(chat, [msgId], [chat])。
                    // 这里只负责调用与结果反馈，不再重复一次同样的转发（那只会多等一轮 10s 超时）。
                    val ok = withContext(Dispatchers.IO) {
                        runCatching { source.sendPlusOne(chat.id, msgId) }.getOrDefault(false)
                    }
                    plusOneInFlight = plusOneInFlight - msgId
                    if (ok) {
                        runCatching {
                            // 本地立即生效；同时进 outbox 等推送（服务端抽象见 PlusOneSync）。
                            io.github.haperwu.modernqq.data.repository.PlusOneSync
                                .record(chat.id, msgId)
                        }
                        plusOneMessageIds = plusOneMessageIds + msgId
                        showToast(plusOneDoneLabel)
                    } else {
                        // 两条路都没成：明确说是「没法转发到当前会话」，不要只说一句「+1 失败」。
                        showToast(
                            if (message.type == ChatMessageType.TEXT) plusOneFailedLabel
                            else plusOneForwardFailedLabel,
                        )
                    }
                }
            }
        }
    }
    var jumpInProgress by remember(chat.id) { mutableStateOf(false) }
    val onReplyQuoteClick: (ChatMessage) -> Unit = { source ->
        val targetId = source.replyToMsgId
        val targetSeq = source.replyToSeq
        if (targetId == 0L && targetSeq == 0L) {
            android.widget.Toast.makeText(context, "无法定位原消息", android.widget.Toast.LENGTH_SHORT).show()
        } else if (jumpInProgress) {
            // 已有跳转在进行中，忽略重复点击。
        } else {
            jumpInProgress = true
            scope.launch {
                fun List<ChatMessage>.containsTarget(): Boolean = any {
                    (targetId != 0L && it.chatRecordMsgId == targetId) ||
                        (targetSeq > 0L && it.seq == targetSeq)
                }
                // 先看已加载的
                var allOlder = olderMessages
                var found = baseMessages.containsTarget() || allOlder.containsTarget()
                if (!found && targetSeq > 0L) {
                    // 按引用里的 seq 直接取目标附近一段历史（快，不用逐页翻）。
                    val chunk = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.loadHistoryAround(chat.id, targetSeq, 80)
                    }.orEmpty()
                    if (chunk.isNotEmpty() && chunk.containsTarget()) {
                        found = true
                        allOlder = (allOlder + chunk)
                            .distinctBy { it.chatRecordMsgId }
                            .sortedBy { it.timestampMs }
                    }
                }
                if (!found) {
                    android.widget.Toast.makeText(
                        context,
                        "正在定位原消息…",
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                    // 兜底：静默逐页向上取历史（中间不更新 UI，避免列表反复跳动/下拉动画）。
                    var exhausted = false
                    var guard = 0
                    val deadline = System.currentTimeMillis() + 8000L
                    while (!found && !exhausted && guard < 200 &&
                        System.currentTimeMillis() < deadline
                    ) {
                        val next = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadOlderMessages(chat.id, count = 100)
                        }
                        when {
                            next == null || next.isEmpty() || next.size == allOlder.size -> exhausted = true
                            else -> allOlder = next
                        }
                        found = allOlder.containsTarget() || baseMessages.containsTarget()
                        guard++
                    }
                    if (!found && exhausted) hasMoreOlder = false
                }
                if (found) {
                    // 只有找到目标时才更新列表并跳转，避免找不到时把列表顶上去。
                    if (allOlder.isNotEmpty()) {
                        olderMessages = allOlder
                        refreshNewerGap(allOlder)
                    }
                    pendingJumpMessage = source
                } else {
                    android.widget.Toast.makeText(
                        context,
                        "没有找到这条引用消息（可能已被删除）",
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
                jumpInProgress = false
            }
        }
    }

    // 「有新文件 / 有人回复我 / 群公告」等事件消息可能不在首屏 40 条里：
    // 按最近会话给出的事件 seq 拉取附近历史，否则聊天页无法出现 ↑ 跳转按钮。
    androidx.compose.runtime.LaunchedEffect(chat.id, chat.previewEventSeqs, initialMessagesLoaded) {
        if (!liveMessages || !initialMessagesLoaded) return@LaunchedEffect
        val seqs = chat.previewEventSeqs
        if (seqs.isEmpty()) return@LaunchedEffect
        val source = AppDataSources.messageSource ?: return@LaunchedEffect
        val loadedSeqs = (baseMessages + olderMessages + localMessages)
            .asSequence().mapNotNull { it.seq.takeIf { s -> s > 0L } }.toHashSet()
        val missing = seqs.filter { it > 0L && it !in loadedSeqs }.take(3)
        if (missing.isEmpty()) return@LaunchedEffect
        val chunks = withContext(Dispatchers.IO) {
            missing.mapNotNull { seq ->
                runCatching { source.loadHistoryAround(chat.id, seq, 80) }.getOrNull()
            }
        }
        if (chunks.isNotEmpty()) {
            olderMessages = (olderMessages + chunks.flatten())
                .distinctBy { it.chatRecordMsgId }
                .sortedBy { it.timestampMs }
            refreshNewerGap(olderMessages)
        }
    }

    // 进入聊天即把该会话标记为已读（QQ 原生行为）：内核置已读，同时刷新会话列表角标。
    androidx.compose.runtime.LaunchedEffect(chat.id, liveMessages) {
        if (!liveMessages) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            AppDataSources.chatSettingSource?.setChatUnread(chat.id, false)
        }
        withContext(Dispatchers.IO) { LiveChats.refresh() }
    }

    // 宿主(QQ)里异步拉取真实消息；历史图片需要内核下载缩略图，下载后轮询刷新。
    androidx.compose.runtime.LaunchedEffect(chat.id) {
        if (!liveMessages) return@LaunchedEffect
        val loaded = ChatMessagePreviewCache.awaitOrLoad(chat.id)
        if (loaded != null) {
            // 与缓存预览内容相同则不重复替换，避免同一列表刷新造成滚动跳动。
            if (loaded != baseMessages) baseMessages = loaded
        }
        initialMessagesLoaded = true
        // 图片/头像若还在下载，后台会陆续写入本地路径：最多轮询约 14 秒。
        var attempt = 0
        while (attempt < 12) {
            val missingImages = baseMessages.any { message ->
                // 多元素消息里的图片元素也可能后回填路径（bridge 下载完成后触发刷新）。
                message.parts.any { part ->
                    part.kind == ChatPartKind.IMAGE && part.imagePath.isNullOrBlank()
                } ||
                    (message.type == ChatMessageType.IMAGE && message.imagePath.isNullOrBlank()) ||
                    (message.type == ChatMessageType.VIDEO && message.videoThumbPath.isNullOrBlank()) ||
                    (message.type == ChatMessageType.VOICE && message.mediaPath.isNullOrBlank()) ||
                    // ARK 卡片预览图由 bridge 后台下载，下载完成后 reload 刷新。
                    (
                        message.type == ChatMessageType.ARK &&
                            message.arkPreviewUrl.isNotBlank() &&
                            message.arkPreviewPath.isNullOrBlank()
                        )
            }
            val missingAvatars = baseMessages.any {
                !it.isMe && it.senderAvatarPath.isNullOrBlank()
            }
            if (!missingImages && !missingAvatars) break
            delay(1200)
            val refreshed = withContext(Dispatchers.IO) {
                AppDataSources.messageSource?.loadMessages(chat.id)
            }
            if (refreshed != null && refreshed.isNotEmpty()) {
                ChatMessagePreviewCache.save(chat.id, refreshed)
                if (refreshed != baseMessages) baseMessages = refreshed
            }
            attempt += 1
        }
    }

    // 宿主(QQ)实时推送：会话有新消息 / 更新 / 删除 / 撤回时重新拉取最新一页。
    // 内核回调由 [QqBridge] 转成 [LiveEvents.messageEvents]；chatId 为 null 表示未能解析出会话，
    // 保守起见也刷新当前页。消息列表的自动跟随由 ChatDetailMaterial/Miuix 里
    // 「消息数量增长且原本在底部时自动滚动」的逻辑处理。
    androidx.compose.runtime.LaunchedEffect(chat.id, liveMessages) {
        if (!liveMessages) return@LaunchedEffect
        LiveEvents.messageEvents
            .filter { it.chatId == null || it.chatId == chat.id }
            .conflate()
            .collect {
                val latest = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (latest != null && latest.isNotEmpty()) {
                    ChatMessagePreviewCache.save(chat.id, latest)
                    if (latest != baseMessages) baseMessages = latest
                }
                // 正在查看该会话时收到新消息：同步标记已读，避免退出去列表还显示未读。
                withContext(Dispatchers.IO) {
                    AppDataSources.chatSettingSource?.setChatUnread(chat.id, false)
                }
            }
    }

    // 防撤回兜底：部分 QQ 版本撤回不会推 onMsgRecall（包装层里是空实现），只把消息列表改成
    // 撤回灰条；开启防撤回且页面在前台时静默轮询最新一页，让 QqBridge 的快照/灰条恢复有机会执行。
    androidx.compose.runtime.LaunchedEffect(chat.id, liveMessages) {
        if (!liveMessages) return@LaunchedEffect
        while (true) {
            delay(1500)
            if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) continue
            val latest = withContext(Dispatchers.IO) {
                runCatching { QqBridge.pollMessagesForAntiRecall(chat.id) }.getOrNull()
            }
            if (latest != null && latest.isNotEmpty()) {
                ChatMessagePreviewCache.save(chat.id, latest)
                if (latest != baseMessages) baseMessages = latest
            }
        }
    }

    // 输入文字 / 当前展开的面板 / 待发送图片 / 待发送 @ 在两种 UI 模式之间共享。
    // 提前创建：选图入队、图片编辑器与相机回调都需要写入 composer.pendingImages。
    val composer = rememberChatComposerState()

    // ---------- 加号菜单：照片 / 拍照 / 文件（调用系统原生选择器与相机） ----------
    var pendingCameraUri by remember(chat.id) { mutableStateOf<Uri?>(null) }
    var pendingCameraVideoUri by remember(chat.id) { mutableStateOf<Uri?>(null) }
    // 相册选中的图片：先放进待发送列表，用户可选择用 QQ 自带图片编辑器编辑后再发送。
    var pendingImageDrafts by remember(chat.id) { mutableStateOf<List<PickedImageDraft>>(emptyList()) }

    fun appendLocalMessage(message: ChatMessage) {
        // 乐观气泡一出现就要带头像：否则 isMe 消息 senderAvatarPath 为空，界面会先闪
        // 一下「主题色 + 首字」的默认头像，等真实消息回显才变成真头像。
        val withAvatar = if (message.isMe && message.senderAvatarPath.isNullOrBlank()) {
            val path = io.github.haperwu.modernqq.data.repository.LiveProfile.peek()?.avatarPath
                ?: ChatRepository.profile.avatarPath
            if (path.isNullOrBlank()) message else message.copy(senderAvatarPath = path)
        } else {
            message
        }
        localMessages = localMessages + withAvatar
    }

    /** 把某条乐观消息标记为发送失败（保留气泡，在 +1 位置显示感叹号）。 */
    fun markLocalSendFailed(localId: String) {
        localMessages = localMessages.map {
            if (it.id == localId) it.copy(sendState = ChatSendState.FAILED) else it
        }
        failedLocalMessageIds = failedLocalMessageIds + localId
    }

    /** 优先走内核 resendMsg（保留原元素/引用/@）；拿不到真实 msgId 时按内容重发。 */
    fun redeliverLocalMessage(message: ChatMessage): Boolean {
        val source = AppDataSources.messageSource ?: return false
        val partsWithImage = message.parts.any {
            it.kind == ChatPartKind.IMAGE && !it.imagePath.isNullOrBlank()
        }
        return when {
            message.parts.any { it.kind == ChatPartKind.IMAGE && !it.imagePath.isNullOrBlank() } -> {
                val text = message.parts.firstOrNull { it.kind == ChatPartKind.TEXT }?.text.orEmpty()
                val images = message.parts.mapNotNull { part ->
                    val path = part.imagePath
                    if (part.kind == ChatPartKind.IMAGE && !path.isNullOrBlank()) {
                        io.github.haperwu.modernqq.data.model.PendingImage(
                            path = path,
                            width = part.imageWidth,
                            height = part.imageHeight,
                        )
                    } else {
                        null
                    }
                }
                source.sendImagesWithText(
                    chatId = chat.id,
                    text = text,
                    images = images,
                    replyToMsgId = message.replyToMsgId,
                    replySenderUid = message.replyToSenderUid,
                    replySourceText = message.replyToContent,
                )
            }
            message.type == ChatMessageType.IMAGE && !message.imagePath.isNullOrBlank() -> {
                if (message.isEmojiImage) {
                    source.sendCustomEmoji(chat.id, message.imagePath) == true
                } else {
                    source.sendImage(chat.id, message.imagePath, message.imageWidth, message.imageHeight) == true
                }
            }
            message.type == ChatMessageType.VIDEO && !message.videoPath.isNullOrBlank() -> {
                source.sendVideo(
                    chatId = chat.id,
                    filePath = message.videoPath,
                    thumbPath = message.videoThumbPath,
                    durationMs = message.videoSeconds * 1000L,
                    width = message.imageWidth,
                    height = message.imageHeight,
                ) == true
            }
            message.type == ChatMessageType.FILE && !message.mediaPath.isNullOrBlank() -> {
                source.sendFile(
                    chatId = chat.id,
                    filePath = message.mediaPath,
                    fileName = message.content,
                    fileSize = runCatching { File(message.mediaPath).length() }.getOrDefault(0L),
                ) == true
            }
            message.type == ChatMessageType.SUPER_EMOJI ||
                message.type == ChatMessageType.SYS_FACE ||
                message.type == ChatMessageType.VOICE -> false
            message.replyToMsgId != 0L ->
                source.sendTextWithReply(
                    chatId = chat.id,
                    text = message.content,
                    replyToMsgId = message.replyToMsgId,
                    replySenderUid = message.replyToSenderUid,
                    replySourceText = message.replyToContent,
                ) == true
            else -> source.sendText(chat.id, message.content) == true
        }
    }

    fun sendPickedMedia(kind: String, file: File, imageWidth: Int = 0, imageHeight: Int = 0) {
        val localId = "local_media_${System.currentTimeMillis()}"
        val isImage = imageWidth > 0 || imageHeight > 0 || kind == "image"
        appendLocalMessage(
            ChatMessage(
                id = localId,
                chatId = chat.id,
                senderName = meName,
                senderSeed = ChatRepository.profile.avatarSeed,
                senderAvatarPath = selfBubbleAvatarPath,
                isMe = true,
                type = if (isImage) ChatMessageType.IMAGE else ChatMessageType.FILE,
                content = if (isImage) "[图片]" else file.name,
                timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                timestampMs = System.currentTimeMillis(),
                isRead = true,
                fileSize = if (isImage) "" else formatMediaSize(file.length()),
                imagePath = if (isImage) file.absolutePath else null,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                mediaPath = file.absolutePath,
            ),
        )
        if (!liveMessages) return
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                val source = AppDataSources.messageSource
                if (isImage) {
                    source?.sendImage(chat.id, file.absolutePath, imageWidth, imageHeight) ?: false
                } else {
                    source?.sendFile(chat.id, file.absolutePath, file.name, file.length()) ?: false
                }
            }
            if (ok) {
                // 乐观气泡已显示：服务端回显通常 <1s，600ms 后 reload 替换（原 1500ms 纯等待）。
                delay(600)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) {
                    // 真实回显可能暂时缺图片路径：先合并本地预览再清掉乐观气泡。
                    baseMessages = reloaded.adoptLocalMedia(localMessages)
                    localMessages = emptyList()
                }
                withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                }
            } else {
                markLocalSendFailed(localId)
            }
        }
    }

    /**
     * 相册/拍照选中的图片：复制到缓存并解码尺寸后，先放进输入框下方预览条，等用户按发送。
     * copyUriToCache / decodeImageSize 是阻塞 IO/CPU，放 IO 线程；
     * withContext 返回后回到 Compose scope 的 Main，再改写 Compose 状态。
     */
    suspend fun copyAndStagePickedImage(
        uri: Uri,
        fallbackName: String = "image_${System.currentTimeMillis()}.jpg",
        deleteSource: Boolean = false,
    ) {
        val file = withContext(Dispatchers.IO) {
            val copied = copyUriToCache(context, uri, fallbackName)
            // 相机临时照片：复制进缓存后立刻从 MediaStore 删除，避免留在系统相册里（复制失败则保留原图）。
            if (deleteSource && copied != null) deleteTemporaryMediaUri(context, uri, "image")
            copied
        } ?: return
        val size = withContext(Dispatchers.IO) { decodeImageSize(file) }
        composer.addPendingImages(
            listOf(
                io.github.haperwu.modernqq.data.model.PendingImage(
                    path = file.absolutePath,
                    width = size.first,
                    height = size.second,
                ),
            ),
        )
        // 收起附件面板，让输入框下方的待发送图片预览可见。
        composer.closePanels()
    }

    /**
     * 相册里选到视频：
     * 1) 按 MIME/显示名推断扩展名复制到 cache；
     * 2) IO 用 MediaMetadataRetriever 读时长/宽高（处理旋转）并抽首帧 jpg；
     * 3) 先插入一条乐观 VIDEO 气泡（本地文件路径直接可预览/播放）；
     * 4) 后台 messageSource.sendVideo(...)，成功 delay + reload 换成服务端消息；
     * 失败 Toast 并移除乐观消息。
     * 元数据读取失败时跳过该项（Toast），仅首帧失败仍照常发送（thumbPath=null）。
     */
    suspend fun copyAndSendPickedVideo(
        uri: Uri,
        index: Int,
        mime: String,
        deleteSource: Boolean = false,
    ) {
        val file = withContext(Dispatchers.IO) {
            val copied = copyPickedVideoToCache(context, uri, index, mime)
            // 相机录制的临时视频：复制进缓存后从 MediaStore 删除，不留在系统相册/视频列表。
            if (deleteSource && copied != null) deleteTemporaryMediaUri(context, uri, "video")
            copied
        }
        if (file == null) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.chat_attach_send_failed),
                android.widget.Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val thumbFileName = "pickedVideo_${System.currentTimeMillis()}_$index.jpg"
        val probe = withContext(Dispatchers.IO) {
            probePickedVideo(context, file.absolutePath, thumbFileName)
        }
        if (probe == null) {
            // 探测完全失败也 best-effort 发送：duration/宽高给 0、thumbPath=null，由 bridge 再兜底探测。
            Log.w(
                MediaLogTag,
                "video probe returned null, send best-effort: path=${file.absolutePath} " +
                    "size=${file.length()}",
            )
        } else {
            Log.i(
                MediaLogTag,
                "video probe: path=${file.absolutePath} durMs=${probe.durationMs} " +
                    "${probe.width}x${probe.height} thumb=${probe.thumbnailPath}",
            )
        }
        val durationMs = probe?.durationMs ?: 0L
        val videoWidth = probe?.width ?: 0
        val videoHeight = probe?.height ?: 0
        val thumbPath = probe?.thumbnailPath
        val localId = "local_video_${System.currentTimeMillis()}"
        appendLocalMessage(
            ChatMessage(
                id = localId,
                chatId = chat.id,
                senderName = meName,
                senderSeed = ChatRepository.profile.avatarSeed,
                senderAvatarPath = selfBubbleAvatarPath,
                isMe = true,
                type = ChatMessageType.VIDEO,
                content = "[" + context.getString(R.string.chat_video_title) + "]",
                timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                timestampMs = System.currentTimeMillis(),
                isRead = true,
                fileSize = formatMediaSize(file.length()),
                mediaPath = file.absolutePath,
                videoPath = file.absolutePath,
                videoThumbPath = thumbPath,
                videoSeconds = (durationMs / 1000L).toInt(),
                imageWidth = videoWidth,
                imageHeight = videoHeight,
            ),
        )
        if (!liveMessages) return
        Log.i(
            MediaLogTag,
            "sendVideo request: chat=${chat.id} path=${file.absolutePath} size=${file.length()} " +
                "durMs=$durationMs ${videoWidth}x$videoHeight thumb=$thumbPath",
        )
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                AppDataSources.messageSource?.sendVideo(
                    chatId = chat.id,
                    filePath = file.absolutePath,
                    thumbPath = thumbPath,
                    durationMs = durationMs,
                    width = videoWidth,
                    height = videoHeight,
                ) ?: false
            }
            Log.i(MediaLogTag, "sendVideo result=$ok chat=${chat.id}")
            if (ok) {
                // 乐观视频气泡已显示：600ms 后 reload 替换（原 1500ms）。
                delay(600)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) {
                    // 真实回显可能暂时缺视频缩略图/路径：先合并本地预览再清掉乐观气泡。
                    baseMessages = reloaded.adoptLocalMedia(localMessages)
                    localMessages = emptyList()
                }
                withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                }
            } else {
                markLocalSendFailed(localId)
            }
        }
    }

    /** 单张图片入口（拍照回调等）：内部切后台复制/解码，主线程调用点无需改动。 */
    fun handlePickedImage(uri: Uri, deleteSource: Boolean = false) {
        scope.launch {
            copyAndStagePickedImage(uri, deleteSource = deleteSource)
        }
    }

    fun handlePickedFile(uri: Uri) {
        val file = copyUriToCache(context, uri, "file_${System.currentTimeMillis()}") ?: return
        sendPickedMedia("file", file)
    }
    // QQ 图片编辑器返回：聊天页在前台时替换待发送列表里的原图；编辑器把 Activity 重建导致事件丢失时，
    // 用 LiveEvents 暂存的结果在重新进入会话后直接发送。
    LaunchedEffect(chat.id) {
        suspend fun handleEditedResult(result: io.github.haperwu.modernqq.data.source.ImageEditResult) {
            if (result.chatId != chat.id) return
            val editedFile = File(result.editedPath)
            if (!editedFile.isFile) return
            val drafts = pendingImageDrafts
            val index = drafts.indexOfFirst { it.path == result.originalPath }
            if (index >= 0) {
                val size = withContext(Dispatchers.IO) { decodeImageSize(editedFile) }
                pendingImageDrafts = drafts.toMutableList().also {
                    it[index] = PickedImageDraft(
                        path = editedFile.absolutePath,
                        width = size.first,
                        height = size.second,
                        edited = true,
                    )
                }
                android.widget.Toast.makeText(
                    context,
                    context.getString(R.string.chat_image_edit_dialog_edited),
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            } else if (drafts.isEmpty()) {
                // 待发送列表已不在（Activity 重建等）：把编辑后的文件放回待发送预览条。
                val size = withContext(Dispatchers.IO) { decodeImageSize(editedFile) }
                composer.addPendingImages(
                    listOf(
                        io.github.haperwu.modernqq.data.model.PendingImage(
                            path = editedFile.absolutePath,
                            width = size.first,
                            height = size.second,
                        ),
                    ),
                )
                composer.closePanels()
            }
        }
        LiveEvents.takePendingImageEditResult(chat.id)?.let { handleEditedResult(it) }
        LiveEvents.imageEditResults.collect { result -> handleEditedResult(result) }
    }
    /** 点击收藏表情：先本地回显一条表情图片消息，再通过宿主内核以「表情」形态发送。 */
    fun sendCustomEmoji(emoji: CustomEmoji) {
        val path = emoji.imagePath
        if (path.isNullOrBlank() || !File(path).isFile) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.chat_attach_send_failed),
                android.widget.Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val size = decodeImageSize(File(path))
        val localId = "local_emoji_${System.currentTimeMillis()}"
        appendLocalMessage(
            ChatMessage(
                id = localId,
                chatId = chat.id,
                senderName = meName,
                senderSeed = ChatRepository.profile.avatarSeed,
                senderAvatarPath = selfBubbleAvatarPath,
                isMe = true,
                type = ChatMessageType.IMAGE,
                content = "[表情]",
                timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                timestampMs = System.currentTimeMillis(),
                isRead = true,
                fileSize = "",
                imagePath = path,
                imageWidth = size.first,
                imageHeight = size.second,
                isEmojiImage = true,
                mediaPath = path,
            ),
        )
        if (!liveMessages) return
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                AppDataSources.messageSource?.sendCustomEmoji(chat.id, path) ?: false
            }
            if (ok) {
                // 本地表情气泡已显示：600ms 后 reload 替换（原 1200ms）。
                delay(600)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) {
                    baseMessages = reloaded.adoptLocalMedia(localMessages)
                    localMessages = emptyList()
                }
                withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                }
            } else {
                markLocalSendFailed(localId)
            }
        }
    }

    // 「相册」用系统媒体选择器多选（最多 9 项，图片 + 视频）：
    // 图片复制到缓存后放进待发送确认层（可选择调用 QQ 自带图片编辑器）；视频直接发送。
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_PICK_IMAGES),
    ) { uris ->
        // 多选：协程内按选择顺序逐项处理（每项 await 完再下一项，本地回显顺序=选择顺序）；
        // 复制/解码在 IO 线程，避免选多张云端图/大视频时主线程卡顿/ANR。
        scope.launch {
            val drafts = ArrayList<PickedImageDraft>()
            uris.forEachIndexed { index, uri ->
                // MIME 优先；部分 provider 拿不到 MIME 时用显示名扩展名兜底判断视频。
                val (mime, displayName) = withContext(Dispatchers.IO) {
                    val type = runCatching { context.contentResolver.getType(uri) }
                        .getOrNull()
                        .orEmpty()
                    type to queryDisplayName(context, uri)
                }
                val isVideo = mime.lowercase().startsWith("video/") ||
                    isVideoDisplayName(displayName)
                if (isVideo) {
                    copyAndSendPickedVideo(uri, index, mime)
                } else {
                    // 文件名带 nanoTime + 索引，避免多张图同一毫秒被覆盖
                    //（fallbackName 仅在没有显示名时生效）。
                    val file = withContext(Dispatchers.IO) {
                        copyUriToCache(context, uri, "image_${System.nanoTime()}_$index.jpg")
                    } ?: return@forEachIndexed
                    val size = withContext(Dispatchers.IO) { decodeImageSize(file) }
                    drafts.add(
                        PickedImageDraft(
                            path = file.absolutePath,
                            width = size.first,
                            height = size.second,
                        ),
                    )
                }
            }
            if (drafts.isEmpty()) return@launch
            val canEdit = runCatching {
                io.github.haperwu.modernqq.xposed.QqBridge.canStartNativeImageEdit()
            }.getOrDefault(false)
            if (canEdit) {
                pendingImageDrafts = drafts
            } else {
                // 独立 App / 宿主编辑器不可用：直接进入输入框下方待发送预览条。
                composer.addPendingImages(
                    drafts.map {
                        io.github.haperwu.modernqq.data.model.PendingImage(
                            path = it.path,
                            width = it.width,
                            height = it.height,
                        )
                    },
                )
                composer.closePanels()
            }
        }
    }

    val onEditPickedImage: (Int) -> Unit = { index ->
        val draft = pendingImageDrafts.getOrNull(index)
        if (draft != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        io.github.haperwu.modernqq.xposed.QqBridge.startNativeImageEdit(chat.id, draft.path)
                    }.getOrDefault(false)
                }
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.chat_image_edit_launch_failed),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }
    val onSendPickedImages: () -> Unit = {
        val drafts = pendingImageDrafts
        pendingImageDrafts = emptyList()
        composer.addPendingImages(
            drafts.map {
                io.github.haperwu.modernqq.data.model.PendingImage(
                    path = it.path,
                    width = it.width,
                    height = it.height,
                )
            },
        )
        composer.closePanels()
    }
    val onCancelPickedImages: () -> Unit = { pendingImageDrafts = emptyList() }

    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { handlePickedFile(it) } }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            // 拍照成功：按设置项决定复制进缓存后是否删除系统相册原图（取消/失败始终清理空条目）。
            handlePickedImage(
                uri,
                deleteSource = runCatching {
                    io.github.haperwu.modernqq.data.repository.SettingsRepositoryImpl().autoDeleteCameraPhoto
                }.getOrDefault(true),
            )
        } else if (uri != null) {
            // 取消/失败：清理预创建的空条目。
            scope.launch(Dispatchers.IO) { deleteTemporaryMediaUri(context, uri, "image") }
        }
    }

    // 录像：MediaStore 预创建输出 uri → CaptureVideo；成功复制进缓存后自动删除临时视频。
    val cameraVideoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CaptureVideo(),
    ) { success ->
        val uri = pendingCameraVideoUri
        pendingCameraVideoUri = null
        if (success && uri != null) {
            scope.launch { copyAndSendPickedVideo(uri, 0, "video/mp4", deleteSource = true) }
        } else if (uri != null) {
            // 取消/失败：清理 MediaStore 里预创建的条目，避免留下空文件。
            scope.launch(Dispatchers.IO) { deleteTemporaryMediaUri(context, uri, "video") }
        }
    }

    // 附件面板相机项：false=拍照（原流程），true=录像。
    val onCameraAction: (Boolean) -> Unit = { isVideo ->
        if (isVideo) {
            val uri = createCameraVideoUri(context)
            if (uri != null) {
                pendingCameraVideoUri = uri
                cameraVideoLauncher.launch(uri)
            } else {
                android.widget.Toast.makeText(
                    context,
                    context.getString(R.string.chat_attach_send_failed),
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        } else {
            val uri = createCameraImageUri(context)
            if (uri != null) {
                pendingCameraUri = uri
                cameraLauncher.launch(uri)
            } else {
                android.widget.Toast.makeText(
                    context,
                    context.getString(R.string.chat_attach_send_failed),
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    // 语音/视频通话：直接拉起 QQ 原版通话界面（bridge CallSource），不自写通话页/权限逻辑。
    // 独立 App（无 callSource）提示仅宿主可用；拉起失败 Toast「无法发起通话」。
    val startTimCall: (Boolean) -> Unit = { voice ->
        scope.launch {
            val source = AppDataSources.callSource
            if (source == null) {
                android.widget.Toast.makeText(
                    context,
                    context.getString(R.string.chat_call_host_only),
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            } else {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        if (voice) source.startVoiceCall(chat.id) else source.startVideoCall(chat.id)
                    }.getOrDefault(false)
                }
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.chat_call_failed),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }

    // 「名片」：选好友/群聊，把对应名片（Ark）发到当前会话。布局对齐原生「选择联系人」页。
    var cardShareVisible by remember { mutableStateOf(false) }
    var cardShareFriends by remember {
        mutableStateOf<List<io.github.haperwu.modernqq.data.model.ContactItem>?>(null)
    }
    var cardShareChats by remember {
        mutableStateOf<List<io.github.haperwu.modernqq.data.model.ChatItem>?>(null)
    }
    /** 打开名片选择器：先把好友与会话列表读出来再显示，避免弹层里先闪一帧「正在读取」。 */
    fun openContactCardPicker() {
        scope.launch {
            if (cardShareFriends == null || cardShareChats == null) {
                val loaded = withContext(Dispatchers.IO) {
                    val contacts = AppDataSources.contactSource?.loadContacts()
                    val chats = AppDataSources.chatSource?.loadChats()
                    contacts to chats
                }
                cardShareFriends = loaded.first.orEmpty()
                cardShareChats = loaded.second.orEmpty()
            }
            cardShareVisible = true
        }
    }

    val onAttachAction: (ChatAttachAction) -> Unit = { action ->
        when (action) {
            ChatAttachAction.Photo -> {
                val nativeAlbumEnabled = context.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
                    .getBoolean("enable_native_album_picker", true)
                if (nativeAlbumEnabled) {
                    // 打开参考 h1.jpg 原版样式的内置半屏相册面板（底部横向照片条 + 相册/编辑/原图/发送）。
                    composer.showPanel(ChatPanel.HalfAlbum)
                } else {
                    // 用户关闭开关时回退系统媒体选择器多选（图片 + 视频）。
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                    )
                }
            }

            ChatAttachAction.Camera -> {
                val uri = createCameraImageUri(context)
                if (uri != null) {
                    pendingCameraUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.chat_attach_send_failed),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }

            ChatAttachAction.Files -> filePickerLauncher.launch(arrayOf("*/*"))
            ChatAttachAction.VoiceCall -> startTimCall(true)
            ChatAttachAction.VideoCall -> startTimCall(false)
            ChatAttachAction.Transfer -> {
                val ok = AppDataSources.hostPageSource?.openNativeTransfer(chat.id) == true
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.feature_coming_soon),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            ChatAttachAction.RedPacket -> scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    AppDataSources.hostPageSource?.openNativeRedPacket(chat.id) == true
                }
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.chat_call_failed),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            ChatAttachAction.ScreenShare -> scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.xposed.QqBridge.startScreenShare(chat.id)
                }
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.chat_call_failed),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            ChatAttachAction.Contact -> openContactCardPicker()
            ChatAttachAction.Location -> scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.xposed.QqBridge.openNativeLocationPicker(chat.id)
                }
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        context.getString(R.string.feature_coming_soon),
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            else -> android.widget.Toast.makeText(
                context,
                context.getString(R.string.feature_coming_soon),
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }

    // 左滑引用：当前正在回复的消息（null 表示普通发送）
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }

    val onOpenInfo: () -> Unit = { navigator.push(Route.ChatInfo(chat.id)) }
    // 群公告类型 ARK 卡片：进入当前会话的群公告页（不按外部链接打开）。
    val onArkGroupNoticeClick: (ChatMessage) -> Unit = { message ->
        navigator.push(Route.ChatNotice(message.chatId.ifBlank { chat.id }))
    }
    // 点消息头像进入统一「用户资料」页；系统消息/无发送者 uid 的消息不响应。
    // DataLine 设备会话（我的手机/电脑/平板）里消息的 senderUid 可能指向别的设备，
    // 资料页必须按「当前会话的设备类型」显示，否则会出现点我的电脑却显示我的手机。
    var pendingPokeAvatarJob by remember(chat.id) { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var pendingPokeAvatarUid by remember(chat.id) { mutableStateOf<String?>(null) }
    var lastPokeAt by remember(chat.id) { mutableStateOf(0L) }
    DisposableEffect(chat.id) {
        onDispose { pendingPokeAvatarJob?.cancel() }
    }
    val onAvatarClick: (ChatMessage) -> Unit = { message ->
        val openProfile = {
            navigator.push(
                Route.ContactDetail(
                    contactId = "",
                    chatId = chat.id,
                    uid = if (chat.dataLineKind != 0) DataLine.uid(chat.dataLineKind) else message.senderUid,
                    uin = message.senderUin,
                ),
            )
            Unit
        }
        if (chat.dataLineKind != 0) {
            pendingPokeAvatarJob?.cancel()
            pendingPokeAvatarJob = null
            openProfile()
        } else if (message.type != ChatMessageType.SYSTEM && message.senderUid.isNotBlank()) {
            val uid = message.senderUid
            val now = android.os.SystemClock.elapsedRealtime()
            val pendingJob = pendingPokeAvatarJob
            if (enablePokeAvatar && pendingJob?.isActive == true && pendingPokeAvatarUid == uid && now - lastPokeAt > 1_200L) {
                // 500ms 窗口内第二次点击同一发送者头像：取消打开资料页并触发戳一戳。
                pendingJob.cancel()
                pendingPokeAvatarJob = null
                pendingPokeAvatarUid = null
                lastPokeAt = now
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        runCatching { AppDataSources.messageSource?.sendPoke(chat.id, uid, message.senderUin.toLongOrNull() ?: 0L) == true }
                            .getOrDefault(false)
                    }
                    showToast(context.getString(if (ok) R.string.chat_poke_sent else R.string.chat_poke_failed))
                }
            } else {
                pendingPokeAvatarJob?.cancel()
                pendingPokeAvatarUid = uid
                pendingPokeAvatarJob = scope.launch {
                    kotlinx.coroutines.delay(500L)
                    pendingPokeAvatarJob = null
                    pendingPokeAvatarUid = null
                    openProfile()
                }
            }
        }
    }

    // 双击消息头像 → 拍一拍（宿主模式下走 QQ 官方 IPaiYiPaiApi.sendDoubleClickReq；独立 App 不提供）。
    val onAvatarDoubleClick: (ChatMessage) -> Unit = { message ->
        if (QqBridge.isHost && message.type != ChatMessageType.SYSTEM &&
            (message.senderUid.isNotBlank() || message.senderUin.isNotBlank())
        ) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        QqBridge.sendNudge(chat.id, message.chatRecordMsgId, message.senderUin)
                    }.getOrDefault(false)
                }
                if (!ok) {
                    DiagLog.record(
                        null,
                        "nudge: ui failed chat=${chat.id} msgId=${message.chatRecordMsgId} " +
                            "uin=${message.senderUin} type=${message.type}",
                    )
                    android.widget.Toast.makeText(
                        context,
                        R.string.chat_poke_failed,
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        } else {
            // 双击已经进入回调但被前置条件拦下：记录下来，避免出现「双击无事发生且没有日志」。
            DiagLog.record(
                null,
                "nudge: ui skipped host=${QqBridge.isHost} type=${message.type} " +
                    "uin=${message.senderUin} uid=${message.senderUid}",
            )
        }
    }

    // 长按菜单 - 删除消息
    val onDeleteMessage: (ChatMessage) -> Unit = { message ->
        val msgId = message.chatRecordMsgId
        if (msgId == 0L) {
            android.widget.Toast.makeText(context, "无法删除这条消息", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.deleteMessage(chat.id, msgId) ?: false
                }
                android.widget.Toast.makeText(
                    context,
                    if (ok) "已删除" else "删除失败（可能已超时或没有权限）",
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
                if (ok) {
                    localMessages = localMessages.filterNot { it.chatRecordMsgId == msgId }
                    // 内核删除后只需极短补偿：200ms 后 reload（原 400ms）。
                    delay(200)
                    val reloaded = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.loadMessages(chat.id)
                    }
                    if (reloaded != null) baseMessages = reloaded
                }
            }
        }
    }
    // 撤回后灰条旁的「重新编辑」入口（QQ 同款）；按灰条消息 id → 原文保存，多条撤回互不覆盖。
    var recallReedits by remember(chat.id) {
        mutableStateOf(RecallReeditStore.load(context, chat.id))
    }
    // 长按菜单 - 撤回消息（菜单只在自己发送且 2 分钟内的消息上显示该项）
    val onRecallMessage: (ChatMessage) -> Unit = { message ->
        val msgId = message.chatRecordMsgId
        val reeditText = if (message.type == ChatMessageType.TEXT && message.content.isNotBlank()) {
            message.content
        } else {
            null
        }
        val oldIds = baseMessages.map { it.id }.toSet()
        if (msgId == 0L) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.chat_recall_unsupported),
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        } else {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.recallMessage(chat.id, msgId) ?: false
                }
                android.widget.Toast.makeText(
                    context,
                    context.getString(
                        if (ok) R.string.chat_recall_success else R.string.chat_recall_failed,
                    ),
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
                if (ok) {
                    // 内核撤回后稍等再刷新，确保消息列表反映「已撤回」状态（500→250ms）。
                    delay(250)
                    val reloaded = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.loadMessages(chat.id)
                    }
                    if (reloaded != null) {
                        baseMessages = reloaded
                        localMessages = emptyList()
                        if (reeditText != null) {
                            val tip = reloaded.lastOrNull {
                                it.type == ChatMessageType.SYSTEM &&
                                    it.content.contains("撤回") &&
                                    (it.id !in oldIds || it.id == message.id)
                            }
                            if (tip != null) {
                                recallReedits = recallReedits + (tip.id to reeditText)
                                RecallReeditStore.save(context, chat.id, tip.id, reeditText)
                            }
                        }
                    }
                    withContext(Dispatchers.IO) {
                        io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                    }
                }
            }
        }
    }
    // 文件下载进度：同一时间只跟踪一个下载中的文件（按 msgId 匹配 FILE 气泡显示进度条）。
    var downloadingFileMsgId by remember { mutableStateOf(0L) }
    var fileDownloadProgress by remember { mutableIntStateOf(-1) }
    var fileDownloadRunning by remember { mutableStateOf(false) }

    // 点击文件消息：
    // - 本地已有文件（本地发送 / 之前下载好的 / 其它入口下载完的）→ 直接外部打开，
    //   不播下载动画、不重放进度；
    // - 未下载 → 发起下载后气泡才显示进度动画，完成后先回填本地路径（打开图标就位），
    //   再清下载态播放「补满 → 对勾」完成动画，最后打开外部应用。
    val onFileClick: (ChatMessage) -> Unit = { message ->
        val msgId = message.chatRecordMsgId
        val elementId = message.elementId
        if (msgId == 0L) {
            val path = message.mediaPath
            if (!path.isNullOrBlank() && File(path).isFile) {
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.openLocalFile(path) ?: false
                    }
                    if (!ok) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.chat_file_open_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        } else {
            scope.launch {
                // 同一时间只允许一个文件处于下载流程；重复点击直接忽略。
                if (fileDownloadRunning) return@launch
                // 先确认本地是否已有文件：已下载则直接打开，不进入下载动画（避免每次点击都重播进度条）。
                val existingPath = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource
                        ?.downloadedFilePath(chat.id, msgId, elementId)
                        ?.takeIf { File(it).isFile }
                        ?: message.mediaPath?.takeIf { it.isNotBlank() && File(it).isFile }
                }
                if (existingPath != null) {
                    markFileDownloaded(existingPath, msgId)
                    val opened = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.openLocalFile(existingPath) ?: false
                    }
                    if (!opened) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.chat_file_open_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                    return@launch
                }
                val mode = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.openChatFile(
                        chat.id,
                        msgId,
                        elementId,
                        message.mediaPath,
                    ) ?: 0
                }
                when (mode) {
                    1 -> {
                        // 本地已有文件并已打开：不显示下载动画，回填路径后把气泡切到「打开」图标。
                        val path = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource
                                ?.downloadedFilePath(chat.id, msgId, elementId)
                                ?.takeIf { File(it).isFile }
                        }
                        if (path != null) markFileDownloaded(path, msgId)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) baseMessages = reloaded
                        if (path != null) markFileDownloaded(path, msgId)
                    }
                    2 -> {
                        // 已进 QQ 原生预览页：后台低频确认本地文件，下载完成后回填路径（不播下载动画）。
                        var detectedPath: String? = null
                        var attempts = 0
                        while (attempts < 20 && detectedPath == null) {
                            delay(1200)
                            detectedPath = withContext(Dispatchers.IO) {
                                AppDataSources.messageSource
                                    ?.downloadedFilePath(chat.id, msgId, elementId)
                                    ?.takeIf { File(it).isFile }
                            }
                            attempts += 1
                        }
                        AppDataSources.messageSource?.recordDiag(
                            "fileClick: msg=$msgId mode=2 detected=${detectedPath != null} attempts=$attempts",
                        )
                        if (detectedPath != null) markFileDownloaded(detectedPath, msgId)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) baseMessages = reloaded
                        if (detectedPath != null) markFileDownloaded(detectedPath, msgId)
                    }
                    3 -> {
                        // 真正发起了内核文件下载：气泡才显示进度条，下载完成后先播完动画再打开。
                        fileDownloadRunning = true
                        var completedPath: String? = null
                        var fallbackPreview = false
                        try {
                            android.widget.Toast.makeText(
                                context,
                                context.getString(R.string.chat_file_downloading),
                                android.widget.Toast.LENGTH_SHORT,
                            ).show()
                            downloadingFileMsgId = msgId
                            // 进度未知时 bridge 返回 -1 → UI 显示不确定态进度条（不要固定 0%）。
                            fileDownloadProgress = -1
                            val startedAt = System.currentTimeMillis()
                            var sawProgress = false
                            // 轮询下载进度：最多 180s，每 300ms 一次。
                            val deadline = startedAt + 180_000L
                            while (System.currentTimeMillis() < deadline) {
                                delay(300)
                                val snapshot = withContext(Dispatchers.IO) {
                                    val progress = AppDataSources.messageSource
                                        ?.fileDownloadProgress(chat.id, msgId, elementId) ?: -1
                                    val downloadedPath = AppDataSources.messageSource
                                        ?.downloadedFilePath(chat.id, msgId, elementId)
                                    progress to downloadedPath
                                }
                                val (progress, downloadedPath) = snapshot
                                // -1 表示进度未知 → 气泡显示不确定态进度条（null）。
                                fileDownloadProgress = progress
                                if (progress >= 0) sawProgress = true
                                if (!downloadedPath.isNullOrBlank()) {
                                    completedPath = downloadedPath
                                    break
                                }
                                // 内核文件下载 12 秒还没有任何进度/完成：回退 QQ 原生预览页，
                                // 避免气泡一直转不确定态进度条。
                                if (!sawProgress &&
                                    System.currentTimeMillis() - startedAt > 12_000L
                                ) {
                                    fallbackPreview = true
                                    break
                                }
                            }
                            AppDataSources.messageSource?.recordDiag(
                                "fileClick: msg=$msgId mode=3 completed=${completedPath != null} fallback=$fallbackPreview",
                            )
                            // 先回填 mediaPath（此时气泡已按「已下载」渲染，完成动画的对勾才会出现），
                            // 再清下载状态播放「补满 → 对勾」动画；最后刷新消息列表并打开。
                            if (completedPath != null) {
                                markFileDownloaded(completedPath, msgId)
                            }
                            if (downloadingFileMsgId == msgId) {
                                downloadingFileMsgId = 0L
                                fileDownloadProgress = -1
                            }
                            val reloaded = withContext(Dispatchers.IO) {
                                AppDataSources.messageSource?.loadMessages(chat.id)
                            }
                            if (reloaded != null) baseMessages = reloaded
                            if (completedPath != null) markFileDownloaded(completedPath, msgId)
                            if (fallbackPreview) {
                                val opened = withContext(Dispatchers.IO) {
                                    AppDataSources.messageSource
                                        ?.openNativeFilePreview(chat.id, msgId, elementId) ?: false
                                }
                                AppDataSources.messageSource?.recordDiag(
                                    "fileClick: msg=$msgId fallback preview opened=$opened",
                                )
                                if (!opened) {
                                    android.widget.Toast.makeText(
                                        context,
                                        context.getString(R.string.chat_file_open_failed),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            } else if (completedPath != null) {
                                // 等完成动画播完再打开；否则查看器会立刻盖住聊天页，
                                // 用户永远看不到下载完成动画（返回时进度条已经消失）。
                                delay(1250)
                                val opened = withContext(Dispatchers.IO) {
                                    AppDataSources.messageSource?.openDownloadedFile(
                                        chat.id,
                                        msgId,
                                        elementId,
                                        completedPath,
                                    ) ?: false
                                }
                                AppDataSources.messageSource?.recordDiag(
                                    "fileClick: msg=$msgId open after animation ok=$opened",
                                )
                                if (!opened) {
                                    android.widget.Toast.makeText(
                                        context,
                                        context.getString(R.string.chat_file_open_failed),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            } else {
                                android.widget.Toast.makeText(
                                    context,
                                    context.getString(R.string.chat_file_download_failed),
                                    android.widget.Toast.LENGTH_SHORT,
                                ).show()
                            }
                        } finally {
                            fileDownloadRunning = false
                            // 异常退出也要清掉进度条状态，避免气泡卡在下载中。
                            if (downloadingFileMsgId == msgId) {
                                downloadingFileMsgId = 0L
                                fileDownloadProgress = -1
                            }
                        }
                    }
                    else -> {
                        AppDataSources.messageSource?.recordDiag(
                            "fileClick: msg=$msgId mode=0 open failed",
                        )
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.chat_file_open_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }
    }

    // 文件下载状态主动刷新：从 QQ 原生预览/文件管理器/其他入口下载完成后，气泡自动变为「打开」图标。
    // 只检查最近少量尚无本地路径的 FILE 消息，页面在前台时才跑，降低目录扫描开销。
    val latestMessagesForFilePoll by rememberUpdatedState(messages)
    val filePollLifecycle = LocalLifecycleOwner.current
    LaunchedEffect(chat.id, liveMessages) {
        if (!liveMessages) return@LaunchedEffect
        while (true) {
            delay(2500)
            if (!filePollLifecycle.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                continue
            }
            val pending = latestMessagesForFilePoll
                .filter {
                    it.type == ChatMessageType.FILE &&
                        it.chatRecordMsgId != 0L &&
                        (it.mediaPath.isNullOrBlank() || !File(it.mediaPath).isFile)
                }
                .takeLast(2)
            if (pending.isNotEmpty()) {
                val found = ArrayList<Pair<Long, String>>()
                for (item in pending) {
                    val path = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource
                            ?.downloadedFilePath(chat.id, item.chatRecordMsgId, item.elementId)
                            ?.takeIf { File(it).isFile }
                    }
                    if (path != null) {
                        markFileDownloaded(path, item.chatRecordMsgId)
                        found += item.chatRecordMsgId to path
                    }
                }
                if (found.isNotEmpty()) {
                    val reloaded = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.loadMessages(chat.id)
                    }
                    if (reloaded != null) baseMessages = reloaded
                    found.forEach { (id, path) -> markFileDownloaded(path, id) }
                }
            }
        }
    }

    // 群聊 @ 成员面板数据 + 群主/管理员撤回他人消息权限（宿主里动态加载；独立 App 为空/false）。
    var atMembers by remember(chat.id) { mutableStateOf<List<ChatMember>>(emptyList()) }
    var atMembersLoading by remember(chat.id) { mutableStateOf(false) }
    var atMembersFailed by remember(chat.id) { mutableStateOf(false) }
    var canRecallOthers by remember(chat.id) { mutableStateOf(false) }
    // 群成员角色：消息发送者昵称前的「群主 / 管理员」徽标（进入群聊时加载一次，成员事件时刷新）。
    var memberRoles by remember(chat.id) {
        mutableStateOf<Map<String, GroupMemberRole>>(emptyMap())
    }
    // 群成员等级/头衔/铭牌：开关开启时读取缓存成员映射（非阻塞），MEMBERS 事件或开关变化时更新。
    val showGroupMemberMeta = rememberShowGroupMemberMeta()
    var memberMetaMap by remember(chat.id) { mutableStateOf<Map<String, ChatMember>>(emptyMap()) }
    LaunchedEffect(chat.id, chat.isGroup, showGroupMemberMeta) {
        if (!chat.isGroup || !showGroupMemberMeta) {
            memberMetaMap = emptyMap()
            return@LaunchedEffect
        }
        suspend fun reloadMemberMeta() {
            val list = withContext(Dispatchers.IO) {
                runCatching { AppDataSources.chatSource?.loadGroupMembersCached(chat.id) }.getOrNull()
            }.orEmpty()
            memberMetaMap = list.toGroupMemberMetaMap()
        }
        reloadMemberMeta()
        if (!AppDataSources.hasLiveDataSource) return@LaunchedEffect
        LiveEvents.dataUpdates.collect { update ->
            if (update.chatId == chat.id && update.kind == DataUpdate.Kind.MEMBERS) {
                reloadMemberMeta()
            }
        }
    }
    // @ 面板按需强制拉全量成员（loadGroupMembers），避免必须先打开群成员页。
    val onRequestAtMembers: () -> Unit = {
        if (chat.isGroup && !atMembersLoading) {
            atMembersLoading = true
            atMembersFailed = false
            scope.launch {
                val loaded = withContext(Dispatchers.IO) {
                    runCatching {
                        AppDataSources.chatSource?.loadGroupMembers(chat.id)
                    }.getOrNull()
                }
                if (loaded != null) {
                    atMembers = loaded
                    atMembersFailed = false
                } else {
                    atMembersFailed = true
                }
                atMembersLoading = false
            }
        }
    }
    // @ 成员改为**按需加载**：进入聊天不预取（避免与首屏消息渲染抢 IO/主线程）；
    // 用户打开 @ 面板时由 onRequestAtMembers 加载全量成员并显示 loading。
    // 撤回权限查询较轻量，仍进入即查（长按菜单需要，内核缓存命中时毫秒级）。
    LaunchedEffect(chat.id) {
        if (!chat.isGroup) return@LaunchedEffect
        canRecallOthers = withContext(Dispatchers.IO) {
            AppDataSources.messageSource?.canRecallOthers(chat.id) ?: false
        }
        // canRecallOthers 已经触发过一次成员查询（并写入缓存），这里直接复用缓存取角色映射。
        memberRoles = withContext(Dispatchers.IO) {
            runCatching {
                AppDataSources.chatSource?.loadGroupMemberRoles(chat.id)
            }.getOrNull()
        }.orEmpty()
    }
    // 群成员缓存刷新（LiveEvents MEMBERS）时同步 @ 面板成员。
    LaunchedEffect(chat.id) {
        if (!chat.isGroup || !AppDataSources.hasLiveDataSource) return@LaunchedEffect
        LiveEvents.dataUpdates.collect { update ->
            if (update.chatId == chat.id && update.kind == DataUpdate.Kind.MEMBERS) {
                val refreshed = withContext(Dispatchers.IO) {
                    runCatching {
                        AppDataSources.chatSource?.loadGroupMembers(chat.id)
                    }.getOrNull()
                }
                if (!refreshed.isNullOrEmpty()) {
                    atMembers = refreshed
                    atMembersFailed = false
                    memberRoles = refreshed.toGroupRoleMap()
                }
            }
        }
    }
    // 长按「at对方」：把 @昵称 追加到输入框（不清空草稿），走现有 @ 元素发送逻辑。
    val onAtSender: (ChatMessage) -> Unit = { message ->
        val name = message.senderName.ifBlank {
            message.senderUin.ifBlank { "对方" }
        }
        composer.selectAts(
            listOf(AtTarget(display = "@$name", uid = message.senderUid)),
        )
    }
    // 语音：应用内 MediaRecorder，交互对齐 QQ「按住说话」：
    // 按下开始录音并显示波形浮层，拖动到「取消」并震动提示，松手发送/取消。
    var voiceRecordRequesting by remember(chat.id) { mutableStateOf(false) }
    var voiceRecording by remember(chat.id) { mutableStateOf(false) }
    var voicePressHeld by remember(chat.id) { mutableStateOf(false) }
    var voicePressCancelled by remember(chat.id) { mutableStateOf(false) }
    var voiceOverlayVisible by remember(chat.id) { mutableStateOf(false) }
    var voiceZone by remember(chat.id) { mutableStateOf(VoiceHoldZone.Send) }
    val onStartVoiceRecord: () -> Unit = {
        if (!voiceRecordRequesting && !voiceRecording) {
            voicePressHeld = true
            voicePressCancelled = false
            voiceOverlayVisible = true
            voiceZone = VoiceHoldZone.Send
            voiceRecordRequesting = true
            scope.launch {
                val source = AppDataSources.messageSource
                val ok = if (source == null) {
                    false
                } else {
                    withContext(Dispatchers.IO) {
                        runCatching { source.startVoiceRecord(chat.id) }.getOrNull() ?: false
                    }
                }
                voiceRecordRequesting = false
                if (ok) {
                    voiceRecording = true
                    if (!voicePressHeld) {
                        // 录音启动还没返回用户就松手了：按松手结果立即结束（发送 / 取消）。
                        voiceRecording = false
                        voiceOverlayVisible = false
                        val cancelled = voicePressCancelled
                        if (cancelled) {
                            withContext(Dispatchers.IO) {
                                runCatching { source?.cancelVoiceRecord() }
                            }
                        } else {
                            val sent = if (source == null) {
                                false
                            } else {
                                withContext(Dispatchers.IO) {
                                    runCatching { source.stopVoiceRecord() }.getOrNull() ?: false
                                }
                            }
                            android.widget.Toast.makeText(
                                context,
                                if (sent) R.string.chat_voice_record_sending else R.string.chat_voice_record_failed,
                                android.widget.Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                } else {
                    voiceOverlayVisible = false
                    android.widget.Toast.makeText(
                        context,
                        R.string.chat_voice_record_unavailable,
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }
    val onEndVoiceRecord: () -> Unit = {
        voicePressHeld = false
        voiceOverlayVisible = false
        voiceZone = VoiceHoldZone.Send
        if (voiceRecording && !voiceRecordRequesting) {
            voiceRecording = false
            val source = AppDataSources.messageSource
            scope.launch {
                val ok = if (source == null) {
                    false
                } else {
                    withContext(Dispatchers.IO) {
                        runCatching { source.stopVoiceRecord() }.getOrNull() ?: false
                    }
                }
                android.widget.Toast.makeText(
                    context,
                    if (ok) R.string.chat_voice_record_sending else R.string.chat_voice_record_failed,
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
    val onCancelVoiceRecord: () -> Unit = {
        voicePressHeld = false
        voiceOverlayVisible = false
        voiceZone = VoiceHoldZone.Send
        voicePressCancelled = true
        if (voiceRecording && !voiceRecordRequesting) {
            voiceRecording = false
            val source = AppDataSources.messageSource
            scope.launch {
                withContext(Dispatchers.IO) {
                    runCatching { source?.cancelVoiceRecord() }
                }
            }
        }
    }
    val onVoiceZoneChange: (VoiceHoldZone) -> Unit = { zone ->
        voiceZone = zone
    }
    // 表情包详情发送：先本地回显一条表情图片消息（否则要等 reload 才出现，像没发出去），
    // 再走宿主图片表情接口；成功后 reload 替换，失败标记感叹号。
    val onSendStickerPackEmoji: (packId: String, eId: String) -> Unit = { packId, eId ->
        val path = runCatching {
            io.github.haperwu.modernqq.xposed.StickerPacks.localFilePath(packId, eId)
        }.getOrNull()
        var localId: String? = null
        if (!path.isNullOrBlank() && File(path).isFile) {
            val size = decodeImageSize(File(path))
            val id = "local_sticker_${System.currentTimeMillis()}"
            localId = id
            appendLocalMessage(
                ChatMessage(
                    id = id,
                    chatId = chat.id,
                    senderName = meName,
                    senderSeed = ChatRepository.profile.avatarSeed,
                    isMe = true,
                    type = ChatMessageType.IMAGE,
                    content = "[表情]",
                    timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    timestampMs = System.currentTimeMillis(),
                    isRead = true,
                    fileSize = "",
                    imagePath = path,
                    imageWidth = size.first,
                    imageHeight = size.second,
                    isEmojiImage = true,
                    mediaPath = path,
                ),
            )
        }
        scope.launch {
            val source = AppDataSources.emojiSource
            val ok = if (source == null) {
                false
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        source.sendStickerPackEmoji(chat.id, packId, eId)
                    }.getOrDefault(false)
                }
            }
            if (ok && liveMessages) {
                delay(600)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) {
                    baseMessages = reloaded.adoptLocalMedia(localMessages)
                    localMessages = emptyList()
                }
                withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                }
            } else if (!ok && localId != null) {
                markLocalSendFailed(localId)
            }
            android.widget.Toast.makeText(
                context,
                if (ok) R.string.emoji_sticker_sent else R.string.emoji_sticker_send_failed,
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }
    // 超级表情：发送 FaceElement（bridge 构造 sticker 字段）；失败 Toast 反馈。
    val onSendSuperEmoji: (SuperEmojiItem) -> Unit = { item ->
        scope.launch {
            val source = AppDataSources.messageSource
            val ok = if (source == null) {
                false
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        source.sendSuperEmoji(
                            chat.id,
                            item.serverId,
                            item.desc,
                            item.packId,
                            item.stickerId,
                            item.stickerType,
                        )
                    }.getOrDefault(false)
                }
            }
            android.widget.Toast.makeText(
                context,
                if (ok) R.string.emoji_super_sent else R.string.emoji_super_send_failed,
                android.widget.Toast.LENGTH_SHORT,
            ).show()
            if (ok) {
                delay(300)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) baseMessages = reloaded
            }
        }
    }

    // 小黄脸：发送 FaceElement 普通表情（faceType 1/2）。
    val onSendSystemFace: (SystemFaceItem) -> Unit = { item ->
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    AppDataSources.messageSource?.sendSystemFace(
                        chat.id,
                        item.serverId,
                        item.desc,
                    )
                }.getOrNull() ?: false
            }
            android.widget.Toast.makeText(
                context,
                if (ok) R.string.emoji_system_face_sent else R.string.emoji_system_face_send_failed,
                android.widget.Toast.LENGTH_SHORT,
            ).show()
            if (ok) {
                delay(300)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) baseMessages = reloaded
            }
        }
    }

    // 长按图片/表情「添加到表情」：IO 调 emojiSource，Toast 反馈。
    val onAddToFavorite: (ChatMessage) -> Unit = { message ->
        scope.launch {
            val source = AppDataSources.emojiSource
            val elementId = message.elementId.takeIf { it != 0L }
                ?: message.parts.firstOrNull {
                    it.kind == io.github.haperwu.modernqq.data.model.ChatPartKind.IMAGE
                }?.elementId ?: 0L
            val ok = if (source == null) {
                false
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        source.addMessageToFavorites(chat.id, message.msgId, elementId)
                    }.getOrDefault(false)
                }
            }
            android.widget.Toast.makeText(
                context,
                if (ok) R.string.emoji_added_to_favorites else R.string.emoji_add_to_favorites_failed,
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }
    // 链接 → 小程序卡片：输入框里出现模板链接时，输入栏上方弹出可点击横条；
    // 点击后联网解析内容并交给 QQ 小程序分享接口签名后发出。
    val linkCardTemplates = remember { LinkCardTemplates.load() }
    val linkCardCandidate = remember(composer.text, linkCardTemplates) {
        LinkCardTemplates.detect(composer.text, linkCardTemplates)
    }
    var linkCardDismissedUrl by remember { mutableStateOf<String?>(null) }
    var linkCardSending by remember { mutableStateOf(false) }
    // 链接被删掉或换成别的链接后，之前的「关闭」状态自动失效。
    LaunchedEffect(linkCardCandidate?.rawUrl) {
        if (linkCardCandidate?.rawUrl == null ||
            linkCardCandidate.rawUrl != linkCardDismissedUrl
        ) {
            linkCardDismissedUrl = null
        }
    }
    val visibleLinkCardCandidate =
        linkCardCandidate?.takeIf { it.rawUrl != linkCardDismissedUrl }
    val onSendLinkCard: () -> Unit = {
        val candidate = visibleLinkCardCandidate
        if (candidate != null && !linkCardSending) {
            linkCardSending = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { LinkCardEngine.resolveAndSend(chat.id, candidate) }
                        .getOrElse { error ->
                            io.github.haperwu.modernqq.xposed.DiagLog.record(
                                null,
                                "linkCard: engine error ${error.javaClass.simpleName} ${error.message}",
                            )
                            LinkCardSendResult.Failure("error")
                        }
                }
                linkCardSending = false
                when (result) {
                    is LinkCardSendResult.Success -> {
                        // 发送成功后把输入框里的这一条链接移走，保留同条消息里的其它文字。
                        val text = composer.text
                        val index = text.indexOf(candidate.matchedText)
                        if (index >= 0) {
                            val remaining = (
                                text.substring(0, index) +
                                    text.substring(index + candidate.matchedText.length)
                                ).trim()
                            composer.onTextChange(remaining)
                            if (remaining.isBlank()) composer.clearAtTargets()
                        }
                        linkCardDismissedUrl = null
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.link_card_sent, result.templateName),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                        delay(300)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) baseMessages = reloaded
                    }
                    is LinkCardSendResult.Failure -> {
                        android.widget.Toast.makeText(
                            context,
                            R.string.link_card_send_failed,
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }
    }
    val onDismissLinkCard: () -> Unit = {
        linkCardDismissedUrl = linkCardCandidate?.rawUrl
    }
    var pendingSendOriginal by remember { mutableStateOf(false) }
    val onSend: (String) -> Unit = send@{ raw ->
        // 图片 + 文字复合消息：待发送图片优先，输入框文字作为同一个 MsgRecord 的 TextElement。
        val pendingImages = composer.pendingImages
        if (pendingImages.isNotEmpty()) {
            val originalForThisSend = pendingSendOriginal
            pendingSendOriginal = false
            val text = raw.trim()
            val target = replyTarget
            replyTarget = null
            localSeq += 1
            val localMessageId = "local_${localSeq}"
            val selfProfile = ChatRepository.profile
            val previousSelf = baseMessages.asReversed().firstOrNull {
                it.isMe && !it.senderAvatarPath.isNullOrBlank()
            }
            val imageOnlySingle = text.isEmpty() && pendingImages.size == 1
            val parts = buildList {
                if (text.isNotEmpty()) {
                    add(
                        io.github.haperwu.modernqq.data.model.ChatPart(
                            kind = ChatPartKind.TEXT,
                            text = text,
                        ),
                    )
                }
                pendingImages.forEach { image ->
                    add(
                        io.github.haperwu.modernqq.data.model.ChatPart(
                            kind = ChatPartKind.IMAGE,
                            imagePath = image.path,
                            imageWidth = image.width,
                            imageHeight = image.height,
                        ),
                    )
                }
            }
            val firstImage = pendingImages.first()
            localMessages = localMessages + ChatMessage(
                id = localMessageId,
                chatId = chat.id,
                senderName = meName,
                senderSeed = previousSelf?.senderSeed ?: selfProfile.avatarSeed,
                senderAvatarPath = selfBubbleAvatarPath,
                isMe = true,
                type = ChatMessageType.IMAGE,
                content = text.ifBlank { "[图片]" },
                timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                isRead = true,
                imagePath = if (imageOnlySingle) firstImage.path else null,
                imageWidth = if (imageOnlySingle) firstImage.width else 0,
                imageHeight = if (imageOnlySingle) firstImage.height else 0,
                mediaPath = if (imageOnlySingle) firstImage.path else null,
                parts = if (imageOnlySingle) emptyList() else parts,
                replyToName = target?.senderName.orEmpty(),
                replyToContent = target?.content.orEmpty(),
                replyToMsgId = target?.chatRecordMsgId ?: 0L,
                replyToSenderUid = target?.senderUid.orEmpty(),
                timestampMs = System.currentTimeMillis(),
            )
            composer.clearPendingImages()
            composer.clearAtTargets()
            composer.clearText()
            composer.closePanels()
            if (liveMessages) {
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.sendImagesWithText(
                            chatId = chat.id,
                            text = text,
                            images = pendingImages,
                            replyToMsgId = target?.chatRecordMsgId ?: 0L,
                            replySenderUid = target?.senderUid.orEmpty(),
                            replySourceText = (target?.content ?: "").take(200),
                            original = originalForThisSend,
                        ) ?: false
                    }
                    if (ok) {
                        delay(600)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) {
                            baseMessages = reloaded.adoptLocalMedia(localMessages)
                            localMessages = localMessages.filterNot { it.id == localMessageId }
                        }
                        withContext(Dispatchers.IO) {
                            io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                        }
                    } else {
                        markLocalSendFailed(localMessageId)
                    }
                }
            }
            return@send
        }
        val text = raw.trim()
        if (text.isNotEmpty()) {
            val target = replyTarget
            // 只发仍出现在文本里的 @ 片段（用户手动删掉 @昵称 后不再发送 at 元素）。
            val atTargets = composer.atTargets.filter { text.contains(it.display) }
            // 一按下发送就收起引用条（不等网络真正发出去），UI 无延迟
            replyTarget = null
            localSeq += 1
            val textLocalId = "local_${localSeq}"
            localMessages = localMessages + ChatMessage(
                id = textLocalId,
                chatId = chat.id,
                senderName = meName,
                senderSeed = ChatRepository.profile.avatarSeed,
                senderAvatarPath = selfBubbleAvatarPath,
                isMe = true,
                type = ChatMessageType.TEXT,
                content = text,
                timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                isRead = true,
                replyToName = target?.senderName.orEmpty(),
                replyToContent = target?.content.orEmpty(),
                replyToMsgId = target?.chatRecordMsgId ?: 0L,
                replyToSenderUid = target?.senderUid.orEmpty(),
                timestampMs = System.currentTimeMillis(),
            )
            if (liveMessages) {
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        val source = AppDataSources.messageSource
                        when {
                            // 带 @：一次把 at 元素 + 引用一起发出去；没有 @ 时走原逻辑。
                            atTargets.isNotEmpty() -> source?.sendTextWithAt(
                                chatId = chat.id,
                                text = text,
                                atTargets = atTargets,
                                replyToMsgId = target?.chatRecordMsgId ?: 0L,
                                replySenderUid = target?.senderUid.orEmpty(),
                                replySourceText = (target?.content ?: "").take(200),
                            ) ?: false
                            target != null && target.chatRecordMsgId != 0L -> {
                                source?.sendTextWithReply(
                                    chatId = chat.id,
                                    text = text,
                                    replyToMsgId = target.chatRecordMsgId,
                                    replySenderUid = target.senderUid,
                                    replySourceText = target.content.take(200),
                                ) ?: false
                            }
                            else -> source?.sendText(chat.id, text) ?: false
                        }
                    }
                    if (ok) {
                        // 乐观文本气泡已显示：300ms 后 reload 替换（原 600ms）。
                        delay(300)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) {
                            baseMessages = reloaded
                            localMessages = emptyList()
                        }
                        withContext(Dispatchers.IO) {
                            io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                        }
                    } else {
                        markLocalSendFailed(textLocalId)
                    }
                }
            }
            // 发送已提交：清空 @ 目标，避免下一条消息重复带 at 元素。
            composer.clearAtTargets()
        }
    }

    // 重发失败消息：有真实 msgId 时走内核 resendMsg（保留原元素/引用/@），否则按内容重建发送。
    val onRetryFailedMessage: (ChatMessage) -> Unit = { message ->
        retryMessage = null
        val localId = message.id
        failedLocalMessageIds = failedLocalMessageIds - localId
        localMessages = localMessages.map {
            if (it.id == localId) it.copy(sendState = ChatSendState.SENDING) else it
        }
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                when {
                    message.chatRecordMsgId != 0L ->
                        AppDataSources.messageSource?.resendMessage(chat.id, message.chatRecordMsgId) == true
                    else -> redeliverLocalMessage(message)
                }
            }
            if (!ok) {
                failedLocalMessageIds = failedLocalMessageIds + localId
                localMessages = localMessages.map {
                    if (it.id == localId) it.copy(sendState = ChatSendState.FAILED) else it
                }
            } else {
                delay(400)
                val reloaded = withContext(Dispatchers.IO) {
                    AppDataSources.messageSource?.loadMessages(chat.id)
                }
                if (reloaded != null) {
                    baseMessages = reloaded
                    localMessages = localMessages.filterNot { it.id == localId }
                }
                withContext(Dispatchers.IO) {
                    io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                }
            }
        }
    }

    // 失败消息重发确认：Material 用 ExpressiveConfirmDialog，Miuix 用 GlassConfirmDialog。
    when (LocalUiMode.current) {
        UiMode.Material -> io.github.haperwu.modernqq.ui.component.material.ExpressiveConfirmDialog(
            show = retryMessage != null,
            title = stringResource(R.string.chat_resend_title),
            message = stringResource(R.string.chat_resend_message),
            confirmText = stringResource(R.string.chat_resend_confirm),
            onConfirm = { retryMessage?.let(onRetryFailedMessage) },
            onDismissRequest = { retryMessage = null },
        )
        UiMode.Miuix -> io.github.haperwu.modernqq.ui.component.miuix.glass.GlassConfirmDialog(
            show = retryMessage != null,
            title = stringResource(R.string.chat_resend_title),
            summary = stringResource(R.string.chat_resend_message),
            confirmText = stringResource(R.string.chat_resend_confirm),
            cancelText = stringResource(R.string.cancel),
            onConfirm = { retryMessage?.let(onRetryFailedMessage) },
            onDismissRequest = { retryMessage = null },
        )
    }

    // 切换会话时强制销毁旧页面子树、重建 Composition（remember/focus/输入状态全部重置），
    // 避免旧 BasicTextField 的焦点目标/IME 输入连接被复用；key 只包裹页面内容，不影响转场与返回栈。
    key(chat.id) {
        LaunchedEffect(Unit) {
            Log.d("ModernQQ", "ime: chat detail keyed chat=${chat.id}")
        }
        val chatListScrollState = remember { ChatListScrollState() }
        // 按 chatId 复用 LazyListState：从聊天记录/图片等子页面返回时滚动位置天然保持，
        // 不再依赖 index/offset 恢复（对齐 Material3TIM 3a2a678）。
        val chatScrollHolder = remember(chat.id) { ChatScrollStateStore.holder(chat.id) }
        val chatListLazyState = chatScrollHolder.listState
        // 离开聊天页时记录去向：前往子页面则返回时保留位置；直接回会话列表则下次重新进入视为新打开。
        val navForScroll = LocalNavigator.current
        DisposableEffect(chat.id) {
            onDispose {
                val top = runCatching { navForScroll.current() }.getOrNull()
                val toChild = top is Route.ChatRecord ||
                    top is Route.ChatImage ||
                    top is Route.ChatVideo ||
                    top is Route.Forward ||
                    top is Route.ChatInfo ||
                    top is Route.ChatSearch
                chatScrollHolder.leftToChild = toChild
                if (!toChild) chatScrollHolder.initialScrollDone = false
            }
        }
        // bot markdown 内联命令（官方 QQ 语义）：enter=false 填入输入框，enter=true 填入并
        // 自动发送。群聊自动前置 @bot（at 元素带真实 uid 才能唤醒）；填入即聚焦拉起 IME。
        val onInlineCmd: (String, Boolean, ChatMessage) -> Unit = { command, autoSend, msg ->
            val botAt = if (chat.isGroup && msg.senderUid.isNotBlank()) {
                AtTarget(
                    display = "@" + msg.senderName.ifBlank { msg.senderUin.ifBlank { "机器人" } },
                    uid = msg.senderUid,
                )
            } else {
                null
            }
            composer.setInlineCommand(botAt, command)
            if (autoSend) {
                onSend(composer.text)
                composer.clearText()
            }
        }
        val onHalfAlbumSendPhotos: (List<HalfAlbumPhoto>, Boolean, Boolean) -> Unit = { items, original, flashPic ->
            if (items.isNotEmpty()) {
                composer.closePanels()
                scope.launch {
                    val photoItems = items.filterNot { it.isVideo }
                    val videoItems = items.filter { it.isVideo }
                    if (flashPic) {
                        // 闪照按独立纯图片消息直接发送，不混入输入框草稿文字；发完重新拉取消息。
                        val staged = photoItems.mapNotNull { stageHalfAlbumPhoto(context, it) }
                        val ok = withContext(Dispatchers.IO) {
                            if (staged.isEmpty()) false
                            else AppDataSources.messageSource?.sendImagesWithText(
                                chatId = chat.id,
                                text = "",
                                images = staged,
                                original = original,
                                isFlashPic = true,
                            ) ?: false
                        }
                        android.util.Log.i(
                            "ModernQQ",
                            "sendFlashPic: chat=${chat.id} count=${staged.size} original=$original ok=$ok",
                        )
                        if (!ok) {
                            android.widget.Toast.makeText(
                                context,
                                context.getString(R.string.chat_attach_send_failed),
                                android.widget.Toast.LENGTH_SHORT,
                            ).show()
                        } else {
                            delay(800)
                            val reloaded = withContext(Dispatchers.IO) {
                                AppDataSources.messageSource?.loadMessages(chat.id)
                            }
                            if (reloaded != null) {
                                baseMessages = reloaded.adoptLocalMedia(localMessages)
                                localMessages = emptyList()
                            }
                        }
                    } else {
                        val staged = photoItems.mapNotNull { stageHalfAlbumPhoto(context, it) }
                        if (photoItems.isNotEmpty()) {
                            if (staged.isNotEmpty()) {
                                composer.clearPendingImages()
                                composer.addPendingImages(staged)
                                pendingSendOriginal = original
                                onSend("")
                            } else {
                                android.widget.Toast.makeText(
                                    context,
                                    context.getString(R.string.chat_attach_send_failed),
                                    android.widget.Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                        videoItems.forEachIndexed { index, video ->
                            copyAndSendPickedVideo(
                                Uri.parse(video.contentUri),
                                index,
                                video.mimeType.ifBlank { "video/mp4" },
                            )
                        }
                    }
                }
            }
        }

        val onEditHalfAlbumPhoto: (HalfAlbumPhoto) -> Unit = { photo ->
            if (!photo.isVideo) {
                scope.launch {
                    val staged = stageHalfAlbumPhoto(context, photo)
                    if (staged != null) {
                        composer.closePanels()
                        val ok = withContext(Dispatchers.IO) {
                            runCatching {
                                io.github.haperwu.modernqq.xposed.QqBridge.startNativeImageEdit(chat.id, staged.path)
                            }.getOrDefault(false)
                        }
                    if (!ok) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.chat_image_edit_launch_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }
    }

        CompositionLocalProvider(
            LocalChatListScrollState provides chatListScrollState,
            LocalChatDataLineKind provides chat.dataLineKind,
            // 通话记录气泡点击回拨：直接复用顶部那套 startTimCall（失败会 Toast）。
            LocalCallRedial provides startTimCall,
            LocalChatAvatarDoubleClick provides onAvatarDoubleClick,
            io.github.haperwu.modernqq.ui.component.markdown.LocalMarkdownInlineCmd provides onInlineCmd,
        ) {
        when (LocalUiMode.current) {
            UiMode.Miuix -> ChatDetailMiuix(
            onSendHalfAlbumPhotos = onHalfAlbumSendPhotos,
            onEditHalfAlbumPhoto = onEditHalfAlbumPhoto,
            chat = chat,
            messages = resolvedMessages,
            composer = composer,
            onBack = onBack,
            onOpenInfo = onOpenInfo,
            onSend = onSend,
            onAvatarClick = onAvatarClick,
            onArkGroupNoticeClick = onArkGroupNoticeClick,
            onAtSender = onAtSender,
            onAddToFavorite = onAddToFavorite,
            onStartVoiceRecord = onStartVoiceRecord,
            onEndVoiceRecord = onEndVoiceRecord,
            onCancelVoiceRecord = onCancelVoiceRecord,
            onVoiceZoneChange = onVoiceZoneChange,
            voiceOverlayVisible = voiceOverlayVisible,
            voiceZone = voiceZone,
            initialMessagesLoaded = initialMessagesLoaded,
            replyTarget = replyTarget,
            onReplyRequest = { replyTarget = it },
            onClearReply = { replyTarget = null },
            linkCardCandidate = visibleLinkCardCandidate,
            linkCardSending = linkCardSending,
            onSendLinkCard = onSendLinkCard,
            onDismissLinkCard = onDismissLinkCard,
            onReplyQuoteClick = onReplyQuoteClick,
            jumpTarget = pendingJumpMessage,
            onJumpConsumed = { pendingJumpMessage = null },
            memberRoles = memberRoles,
            memberMetaMap = memberMetaMap,
            newerGapActive = hasNewerGap,
            newerGapBoundary = olderMessages.size,
            onRequestNewerMessages = onRequestNewerMessages,
            selectionMode = selectionMode,
            selectedMessageIds = selectedMessageIds,
            onToggleSelectMessage = onToggleSelectMessage,
            onEnterSelection = onEnterSelection,
            onExitSelection = onExitSelection,
            onForwardSelected = onForwardSelected,
            onForwardMessage = onForwardMessage,
            onPlusOne = onPlusOne,
            failedMessageIds = failedLocalMessageIds,
            onRetryFailedMessage = { message -> retryMessage = message },
            plusOneMessageIds = plusOneMessageIds,
            showPlusOne = showDoubleTapPlusOne,
            showTopBarAvatar = showChatTopBarAvatar,
            onDeleteMessage = onDeleteMessage,
            onRecallMessage = onRecallMessage,
            recallReedits = recallReedits,
            onFileClick = onFileClick,
            downloadingFileMsgId = downloadingFileMsgId,
            fileDownloadProgress = fileDownloadProgress,
            atMembers = atMembers,
            atMembersLoading = atMembersLoading,
            atMembersFailed = atMembersFailed,
            onAtMembersRequested = onRequestAtMembers,
            atSheetVisible = composer.atPickerOpen,
            onAtConfirm = { targets -> composer.selectAts(targets) },
            onAtDismiss = composer::dismissAtPicker,
            canRecallOthers = canRecallOthers,
            onLoadOlder = onLoadOlder,
            isLoadingOlder = isLoadingOlder,
            hasMoreOlder = hasMoreOlder,
            onAttachAction = onAttachAction,
            onCameraAction = onCameraAction,
            onSendCustomEmoji = ::sendCustomEmoji,
            onSendStickerPackEmoji = onSendStickerPackEmoji,
            onSendSuperEmoji = onSendSuperEmoji,
            onSendSystemFace = onSendSystemFace,
            imeController = imeController,
            listState = chatListLazyState,
        )

        UiMode.Material -> ChatDetailMaterial(
            onSendHalfAlbumPhotos = onHalfAlbumSendPhotos,
            onEditHalfAlbumPhoto = onEditHalfAlbumPhoto,
            chat = chat,
            messages = resolvedMessages,
            composer = composer,
            onBack = onBack,
            onOpenInfo = onOpenInfo,
            onSend = onSend,
            onAvatarClick = onAvatarClick,
            onArkGroupNoticeClick = onArkGroupNoticeClick,
            onAtSender = onAtSender,
            onAddToFavorite = onAddToFavorite,
            onStartVoiceRecord = onStartVoiceRecord,
            onEndVoiceRecord = onEndVoiceRecord,
            onCancelVoiceRecord = onCancelVoiceRecord,
            onVoiceZoneChange = onVoiceZoneChange,
            voiceOverlayVisible = voiceOverlayVisible,
            voiceZone = voiceZone,
            initialMessagesLoaded = initialMessagesLoaded,
            replyTarget = replyTarget,
            onReplyRequest = { replyTarget = it },
            onClearReply = { replyTarget = null },
            linkCardCandidate = visibleLinkCardCandidate,
            linkCardSending = linkCardSending,
            onSendLinkCard = onSendLinkCard,
            onDismissLinkCard = onDismissLinkCard,
            onReplyQuoteClick = onReplyQuoteClick,
            jumpTarget = pendingJumpMessage,
            onJumpConsumed = { pendingJumpMessage = null },
            memberRoles = memberRoles,
            memberMetaMap = memberMetaMap,
            newerGapActive = hasNewerGap,
            newerGapBoundary = olderMessages.size,
            onRequestNewerMessages = onRequestNewerMessages,
            selectionMode = selectionMode,
            selectedMessageIds = selectedMessageIds,
            onToggleSelectMessage = onToggleSelectMessage,
            onEnterSelection = onEnterSelection,
            onExitSelection = onExitSelection,
            onForwardSelected = onForwardSelected,
            onForwardMessage = onForwardMessage,
            onPlusOne = onPlusOne,
            failedMessageIds = failedLocalMessageIds,
            onRetryFailedMessage = { message -> retryMessage = message },
            plusOneMessageIds = plusOneMessageIds,
            showPlusOne = showDoubleTapPlusOne,
            showTopBarAvatar = showChatTopBarAvatar,
            onDeleteMessage = onDeleteMessage,
            onRecallMessage = onRecallMessage,
            recallReedits = recallReedits,
            onFileClick = onFileClick,
            downloadingFileMsgId = downloadingFileMsgId,
            fileDownloadProgress = fileDownloadProgress,
            atMembers = atMembers,
            atMembersLoading = atMembersLoading,
            atMembersFailed = atMembersFailed,
            onAtMembersRequested = onRequestAtMembers,
            atSheetVisible = composer.atPickerOpen,
            onAtConfirm = { targets -> composer.selectAts(targets) },
            onAtDismiss = composer::dismissAtPicker,
            canRecallOthers = canRecallOthers,
            onLoadOlder = onLoadOlder,
            isLoadingOlder = isLoadingOlder,
            hasMoreOlder = hasMoreOlder,
            onAttachAction = onAttachAction,
            onCameraAction = onCameraAction,
            onSendCustomEmoji = ::sendCustomEmoji,
            onSendStickerPackEmoji = onSendStickerPackEmoji,
            onSendSuperEmoji = onSendSuperEmoji,
            onSendSystemFace = onSendSystemFace,
            imeController = imeController,
            listState = chatListLazyState,
        )
        }

        if (pendingImageDrafts.isNotEmpty()) {
            PickedImagesEditDialog(
                images = pendingImageDrafts,
                onEdit = onEditPickedImage,
                onConfirm = onSendPickedImages,
                onDismiss = onCancelPickedImages,
            )
        }

        CardSharePicker(
            show = cardShareVisible,
            recentChats = cardShareChats,
            friends = cardShareFriends,
            onDismiss = { cardShareVisible = false },
            onPickFriend = { contact ->
                cardShareVisible = false
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.sendContactCard(
                            chatId = chat.id,
                            contactUid = contact.id.removePrefix("tim_friend_"),
                            name = contact.name,
                        ) ?: false
                    }
                    if (ok) {
                        delay(300)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) {
                            baseMessages = reloaded
                            localMessages = emptyList()
                        }
                        withContext(Dispatchers.IO) {
                            io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                        }
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.chat_attach_send_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            },
            onPickGroup = { _, groupUin, groupName ->
                cardShareVisible = false
                // 群名片靠服务端 0x9409 签发的整段 JSON（含 authSig），QqBridge 会先取签名再发；
                // 取不到签名时它内部会退回自造 JSON（对方可能收不到），所以这里仍保留原生兜底。
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        AppDataSources.messageSource?.sendGroupCard(
                            chatId = chat.id,
                            groupUin = groupUin,
                            groupName = groupName,
                        ) ?: false
                    }
                    if (ok) {
                        delay(300)
                        val reloaded = withContext(Dispatchers.IO) {
                            AppDataSources.messageSource?.loadMessages(chat.id)
                        }
                        if (reloaded != null) {
                            baseMessages = reloaded
                            localMessages = emptyList()
                        }
                        withContext(Dispatchers.IO) {
                            io.github.haperwu.modernqq.data.repository.LiveChats.refresh()
                        }
                    } else {
                        // 兜底：把用户带到 QQ 群资料卡，让宿主自己生成并分享。
                        val openedNative = AppDataSources.hostPageSource?.openNativeTroopInfo(groupUin.toString()) == true
                        if (openedNative) {
                            android.widget.Toast.makeText(
                                context,
                                "名片发送失败，已在 QQ 群资料卡打开，点右上角分享发送即可",
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                context.getString(R.string.chat_attach_send_failed),
                                android.widget.Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                }
            },
        )
        }
        }
    }

/**
 * 聊天消息列表滚动状态（CompositionLocal 下发）：
 * 滚动中暂停动图/延迟新图解码，降低 fling 期间的解码与绘制压力。
 * 由 ChatDetailMaterial/Miuix 用 snapshotFlow(listState.isScrollInProgress) 写入，气泡读取。
 */
internal class ChatListScrollState {
    var isScrolling: Boolean by androidx.compose.runtime.mutableStateOf(false)
}

internal val LocalChatListScrollState = compositionLocalOf<ChatListScrollState?> { null }

/** 当前聊天是否是 DataLine 设备会话（0=普通；1/2/3/4 见 DataLine）。聊天消息头像据此渲染设备图标。 */
internal val LocalChatDataLineKind = androidx.compose.runtime.staticCompositionLocalOf { 0 }

/** 聊天列表滚动锚点（用于加载更早消息时保持视口）。 */
internal data class ChatScrollAnchor(
    val count: Int,
    val lastId: String?,
    val atBottom: Boolean,
)

/**
 * 合并「已加载的更早消息」与「最新一页 + 本地发送」：按 id 去重并保持升序，
 * 然后用 timestampMs 重新计算时间分隔条（跨批次衔接正确）。
 */
internal fun mergeHistoryMessages(
    older: List<ChatMessage>,
    latest: List<ChatMessage>,
): List<ChatMessage> {
    if (older.isEmpty() && latest.none { it.id.startsWith("local_") }) return latest
    val realMessages = latest.filterNot { it.id.startsWith("local_") }
    val pendingLocal = latest.filter { it.id.startsWith("local_") }
    // 真实消息（含引用）已经出现在服务端列表里后，同内容的本地区气泡要去掉，避免双气泡。
    // 但真实媒体消息可能暂时缺路径（bridge 异步下载）：先把本地预览合并进真实消息，再隐藏本地气泡，避免图片/视频闪没。
    val adoptedReal = HashMap<String, ChatMessage>()
    val activeLocal = pendingLocal.filter { local ->
        val matched = realMessages
            .filter { isOptimisticEcho(local, it, windowMs = 15_000L) }
            .minByOrNull {
                if (local.timestampMs > 0L) {
                    kotlin.math.abs(it.timestampMs - local.timestampMs)
                } else {
                    -it.timestampMs
                }
            }
        if (matched != null) {
            adoptedReal[matched.id] = matched.withLocalMediaFallback(local)
            false
        } else {
            true
        }
    }
    val all = realMessages.map { adoptedReal[it.id] ?: it } + activeLocal
    val seen = HashSet<String>(older.size + all.size)
    val merged = ArrayList<ChatMessage>(older.size + all.size)
    // 同一 id 以最新一页（all）为准：加载过更早历史后，older 里的旧副本（如 mediaPath 为空）
    // 不能盖住刷新后的新副本，否则文件下载完成后气泡图标永远不更新。
    val latestIds = all.mapTo(HashSet(all.size)) { it.id }
    older.forEach { if (it.id !in latestIds && seen.add(it.id)) merged.add(it) }
    all.forEach { if (seen.add(it.id)) merged.add(it) }
    // w11：先按时间/seq 稳定排序再算分隔条，避免 older 页与 latest 页交叉时倒序。
    val sorted = merged.sortedWith(
        compareBy<ChatMessage>(
            { it.timestampMs.takeIf { t -> t > 0L } ?: Long.MAX_VALUE },
            { if (it.seq > 0L) it.seq else Long.MAX_VALUE },
            { it.chatRecordMsgId },
        ),
    )

    var previousTime = 0L
    return sorted.map { message ->
        val time = message.timestampMs
        if (time <= 0L) {
            message
        } else {
            val needSeparator = previousTime == 0L || time - previousTime >= 5 * 60 * 1000L
            previousTime = time
            if (needSeparator) {
                message.copy(timeSeparator = formatHistorySeparator(time))
            } else {
                message.copy(timeSeparator = null)
            }
        }
    }
}

/**
 * 服务端回显的媒体消息可能暂时还没有 imagePath / videoThumbPath / videoPath（bridge 异步下载），
 * 这时不能直接用真实消息覆盖乐观消息，否则本地预览/缩略图会瞬间丢失，气泡变成灰底播放占位。
 * 用真实消息的 msgId/seq/sendState 等，但媒体字段优先真实值（且文件真实存在）、缺失时回退本地值。
 */
private fun String?.existingFileOr(fallback: String?): String? =
    this?.takeIf { it.isNotBlank() && java.io.File(it).isFile } ?: fallback

internal fun ChatMessage.withLocalMediaFallback(local: ChatMessage): ChatMessage {
    if (this === local) return this
    val mergedParts = when {
        parts.isEmpty() -> local.parts
        local.parts.isEmpty() -> parts
        else -> parts.mapIndexed { index, part ->
            val localPart = local.parts.getOrNull(index)
            if (part.kind == ChatPartKind.IMAGE && localPart?.kind == ChatPartKind.IMAGE &&
                part.imagePath.existingFileOr(null) == null
            ) {
                part.copy(imagePath = localPart.imagePath.existingFileOr(part.imagePath) ?: localPart.imagePath)
            } else {
                part
            }
        }
    }
    return copy(
        imagePath = imagePath.existingFileOr(local.imagePath),
        mediaPath = mediaPath.existingFileOr(local.mediaPath),
        videoPath = videoPath.existingFileOr(local.videoPath),
        videoThumbPath = videoThumbPath.existingFileOr(local.videoThumbPath),
        imageWidth = imageWidth.takeIf { it > 0 } ?: local.imageWidth,
        imageHeight = imageHeight.takeIf { it > 0 } ?: local.imageHeight,
        videoSeconds = videoSeconds.takeIf { it > 0 } ?: local.videoSeconds,
        fileSize = fileSize.ifBlank { local.fileSize },
        isEmojiImage = isEmojiImage || local.isEmojiImage,
        parts = mergedParts,
    )
}

/** 乐观消息与真实消息是否同一条（媒体消息允许 content 被服务端改写，按 type+时间兜底）。 */
private fun isOptimisticEcho(local: ChatMessage, real: ChatMessage, windowMs: Long): Boolean {
    if (local.isMe != real.isMe) return false
    if (local.timestampMs > 0L && real.timestampMs > 0L &&
        kotlin.math.abs(real.timestampMs - local.timestampMs) > windowMs
    ) {
        return false
    }
    if (real.type == local.type && real.content == local.content) return true
    // 图文复合消息：服务端回显的 content 可能与本地乐观消息不同，但双方都含图片片段时视为同一条。
    val localHasImagePart = local.parts.any { it.kind == ChatPartKind.IMAGE }
    if (localHasImagePart && real.parts.any { it.kind == ChatPartKind.IMAGE }) return true
    return real.type == local.type &&
        (local.type == ChatMessageType.IMAGE || local.type == ChatMessageType.VIDEO)
}

/** 发送成功后 reload：真实回显可能暂时缺媒体路径，先合并本地预览再清掉本地乐观气泡。 */
private fun List<ChatMessage>.adoptLocalMedia(locals: List<ChatMessage>): List<ChatMessage> {
    if (locals.isEmpty()) return this
    val fallbackById = HashMap<String, ChatMessage>(size)
    forEach { real ->
        val local = locals.firstOrNull { isOptimisticEcho(it, real, windowMs = 15_000L) }
        if (local != null) fallbackById[real.id] = real.withLocalMediaFallback(local)
    }
    return if (fallbackById.isEmpty()) this else map { fallbackById[it.id] ?: it }
}

/** 历史消息时间分隔条文案（今天/昨天/M月d日 + HH:mm）。 */
internal fun formatHistorySeparator(timeMillis: Long): String {
    val now = java.util.Calendar.getInstance()
    val target = java.util.Calendar.getInstance().apply { this.timeInMillis = timeMillis }
    val sameYear = now.get(java.util.Calendar.YEAR) == target.get(java.util.Calendar.YEAR)
    val sameDay = sameYear &&
        now.get(java.util.Calendar.DAY_OF_YEAR) == target.get(java.util.Calendar.DAY_OF_YEAR)
    val yesterday = run {
        val y = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
        sameYear && y.get(java.util.Calendar.DAY_OF_YEAR) == target.get(java.util.Calendar.DAY_OF_YEAR)
    }
    val clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeMillis))
    return when {
        sameDay -> "今天 $clock"
        yesterday -> "昨天 $clock"
        sameYear -> "${target.get(java.util.Calendar.MONTH) + 1}月${target.get(java.util.Calendar.DAY_OF_MONTH)}日 $clock"
        else -> SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.getDefault()).format(Date(timeMillis))
    }
}

/** 聊天详情加载占位：标题「群聊」+ 骨架/失败重试（群助手群解析期间不显示「聊天」空页）。 */
@Composable
private fun ChatDetailPlaceholder(
    loading: Boolean,
    failed: Boolean,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    val color: Color
    val container: Color
    when (LocalUiMode.current) {
        UiMode.Material -> {
            color = MaterialTheme.colorScheme.onSurface
            container = MaterialTheme.colorScheme.surfaceContainer
        }

        UiMode.Miuix -> {
            color = MiuixTheme.colorScheme.onSurface
            container = MiuixTheme.colorScheme.background
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(container)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.chat_detail_back),
                tint = color,
            )
        }
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.chat_group),
                color = color,
            )
            Spacer(Modifier.height(12.dp))
            if (failed) {
                Text(
                    text = stringResource(R.string.group_files_load_failed),
                    color = color,
                )
                TextButton(onClick = onRetry) {
                    Text(stringResource(R.string.group_files_retry))
                }
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = color,
                )
            }
        }
    }
}

/** 会话不存在时的兜底页（正常导航链路不会走到这里）。 */
@Composable
internal fun MissingPage(title: String, onBack: () -> Unit) {
    val color: Color
    val container: Color
    when (LocalUiMode.current) {
        UiMode.Material -> {
            color = MaterialTheme.colorScheme.onSurface
            container = MaterialTheme.colorScheme.surfaceContainer
        }

        UiMode.Miuix -> {
            color = MiuixTheme.colorScheme.onSurface
            container = MiuixTheme.colorScheme.background
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(container)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.chat_detail_back),
                tint = color,
            )
        }
        Text(
            text = title,
            color = color,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

/** 单聊资料页里展示的示例 QQ 号。 */
internal fun sampleTimId(avatarSeed: Int): String =
    (avatarSeed.toLong() * 1111L + 31415926L).toString()

/** 群聊/单聊顶栏副标题。 */
@Composable
internal fun chatSubtitle(chat: ChatItem): String? = when {
    chat.dataLineKind != 0 -> stringResource(R.string.chat_dataline_subtitle)
    chat.isGroup && chat.memberCount > 0 -> stringResource(R.string.chat_member_count, chat.memberCount)
    chat.isOnline -> stringResource(R.string.chat_online)
    else -> null
}

/** 聊天页通用视觉常量（两种 UI 模式共用）。 */

/** 分组末尾头像下移量：让头像底边对齐气泡底边（跳过气泡下方的时间 / 已读行）。 */
internal val ChatAvatarMetaLift = 18.dp

/** 聊天加号「照片」多选上限（系统 Photo Picker 单次最多可选张数）。 */
private const val MAX_PICK_IMAGES = 9

/** 与 bridge 一致的日志 tag：视频/图片选择与发送链路。 */
private const val MediaLogTag = "ModernQQ"

/** 创建系统相机拍照输出用的 MediaStore Uri（无需 FileProvider）。 */
/**
 * ARK 卡片点击跳转（M3E/Miuix 共用）：
 * - QQ 自家链接（*.qq.com，空间/群相册/资料卡/群/文档等）：先交给宿主原生 JumpAction，
 *   和原生聊天里点卡片一致；宿主未处理再走 [ExternalLink]（Custom Tabs / QQ 浏览器）；
 * - 腾讯文档（docs.qq.com，收集表/文档卡片）：宿主 JumpAction 对它无操作，直接用浏览器容器；
 * - 普通第三方 http(s) 链接：直接走 [ExternalLink]；
 * - mqqapi://、mqzone:// 等 QQ 私有 scheme：交给 QQ 自己的 JumpAction / JumpActivity 分发。
 */
internal fun openArkCard(
    context: Context,
    url: String,
    forceExternal: Boolean = false,
    candidateUrls: List<String> = emptyList(),
) {
    // 1) 用户开启了「卡片消息跳转应用」：优先用配置的包名打开卡片里的候选链接。
    //    找不到能处理的应用（或短链解析失败）时回调 fallback，按原来的方式继续打开。
    val fallback: () -> Unit = { openArkCardFallback(context, url, forceExternal, candidateUrls) }
    if (CardAppJump.tryOpenConfigured(context, candidateUrls + url, fallback)) return
    fallback()
}

internal fun openArkCardFallback(
    context: Context,
    url: String,
    forceExternal: Boolean = false,
    candidateUrls: List<String> = emptyList(),
) {
    // 有些卡片（收集表/文档/小程序/订阅号）jumpUrl 是 mqqapi:// 等 QQ 私有 scheme：
    // 交给宿主 JumpAction 只会跳到原生 QQ 页面（模块覆盖层之外，看起来像空白/原来的界面）。
    // 因此先把 mqqapi 里携带的 http(s) 参数、以及 meta 里的候选 http 链接展开出来，
    // 优先用浏览器容器打开 http(s) 链接；只有确实没有可用的 http 链接时才走宿主跳转。
    val expanded = ArrayList<String>()
    fun addExpanded(raw: String) {
        val t = raw.trim()
        if (t.isEmpty()) return
        expanded += t
        runCatching { Uri.parse(t) }.getOrNull()?.let { uri ->
            for (key in listOf("url", "jumpUrl", "targetUrl", "openUrl", "h5Url", "link")) {
                val v = uri.getQueryParameter(key)?.let { runCatching { Uri.decode(it) }.getOrNull() }
                if (!v.isNullOrBlank() && (v.startsWith("http://", true) || v.startsWith("https://", true))) {
                    expanded += v
                }
            }
        }
    }
    listOf(url) + candidateUrls.forEach { addExpanded(it) }
    val urls = expanded
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
    if (urls.isEmpty()) {
        Log.w(MediaLogTag, "openArkCard: no url")
        DiagLog.record(null, "arkCard: no url to open")
        return
    }
    DiagLog.record(null, "arkCard: click url=${url.take(140)} cands=${urls.size}")
    for (candidate in urls) {
        if (tryOpenArkUrl(context, candidate, forceExternal)) {
            DiagLog.record(null, "arkCard: opened url=${candidate.take(160)}")
            return
        }
    }
    Log.w(MediaLogTag, "openArkCard: all urls failed urls=${urls.map { it.take(80) }}")
    DiagLog.record(null, "arkCard: all failed urls=${urls.map { it.take(120) }}")
}

/**
 * QQ 空间动态豆腐块（TofuRecordElement）点击：镜像 QQ 9.3.90 原生 QZoneFeedResponder
 * （busiid 2/20，反编译试验确认）：`busiExtra.jump_schema` 非空时
 * `Intent(context, JumpActivity).setData(Uri.parse(schema))` 拉起空间动态详情；
 * 原生注释/通用兜底还有 `jump_h5`（QQ 内置浏览器）。
 * mqzone:// 先走已实测可用的 IQZoneRouteApi.launchQZoneScheme（与群相册同一条 QZone 原生路由），
 * 再走 JumpActivity；http(s)（jump_h5）返回 false 交回 openArkCard 按原流程打开。
 */
internal fun openTofuFeedCard(context: Context, url: String, candidateUrls: List<String>): Boolean {
    val urls = (listOf(url) + candidateUrls)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
    if (urls.isEmpty()) return false
    DiagLog.record(null, "arkCard: tofu click url=${urls.first().take(160)} cands=${urls.size}")
    for (u in urls) {
        val lower = u.lowercase(Locale.ROOT)
        if (lower.startsWith("http://") || lower.startsWith("https://")) continue
        if (lower.startsWith("mqzone://") || lower.startsWith("mqqzone://")) {
            if (AppDataSources.messageSource?.openQZoneScheme(u) == true) {
                DiagLog.record(null, "arkCard: opened tofu url=${u.take(160)} via=QZoneScheme")
                return true
            }
        }
        if (AppDataSources.hostPageSource?.openArkJumpUrl(u) == true) {
            DiagLog.record(null, "arkCard: opened tofu url=${u.take(160)} via=JumpActivity")
            return true
        }
    }
    return false
}

private fun tryOpenArkUrl(
    context: Context,
    url: String,
    forceExternal: Boolean,
): Boolean {
    val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
    // 群相册卡片（md/lua）：原生点击走 QZone 的 IQZoneGroupAlbumArkUtil / IQZoneRouteApi，
    // 不是普通 JumpAction/浏览器；这两类链接先试原生路由。
    val lowerUrl = url.lowercase(Locale.ROOT)
    val groupAlbumLink = lowerUrl.contains("h5.qzone.qq.com/groupphoto/inqq/") ||
        lowerUrl.startsWith("mqzone://arouse/groupalbum/") ||
        lowerUrl.startsWith("mqqzone://arouse/groupalbum/")
    if (AppDataSources.messageSource?.openNativeGroupAlbum(url) == true) return true
    if (groupAlbumLink) {
        // 原生路由失败也不要再丢给浏览器/JumpAction：h5 会被 QQ 内置浏览器一直转圈，
        // mqzone scheme 的 JumpAction 无返回值会被误判成功；直接判失败换下一个候选链接。
        DiagLog.record(null, "native groupAlbum: unresolved url=${url.take(140)}")
        return false
    }
    val scheme = uri.scheme?.lowercase(Locale.ROOT).orEmpty()
    val isHttp = scheme == "http" || scheme == "https"
    if (isHttp) {
        // 恢复 1.3.21 的宿主优先路由：QQ 自家链接（空间/群相册/资料卡/群/文档等）先交给宿主
        // 原生 JumpAction，和原生聊天点卡片一致；失败或普通第三方链接再走 Custom Tabs/浏览器。
        // 1.3.22 修收集表时把所有 http(s) 都改成浏览器优先，连 h5.qzone 群相册卡片也进了浏览器
        // （一直加载），这里只对宿主 JumpAction 明确无操作的腾讯文档（docs.qq.com）直接用浏览器。
        val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
        val isQqDocs = host == "docs.qq.com" || host.endsWith(".docs.qq.com")
        // 群作业/群公告/群投票等 qun.qq.com 业务 H5：宿主 JumpAction 对 http(s) 链接只是静默
        // no-op（IJumpApi.doJumpAction 不抛异常，日志会假阳性记 opened），实际不会打开任何页面；
        // 直接交给 ExternalLink 用 QQ 内置浏览器 QQBrowserActivity 打开（共享 QQ Cookie，
        // _wv/_bid 业务参数 URL 自带，能拿到 qun.qq.com 域登录态）。
        val isQqGroupH5 = host == "qun.qq.com" || host.endsWith(".qun.qq.com")
        val directBrowser = isQqDocs || isQqGroupH5
        val hostNative = AppDataSources.messageSource != null &&
            (isQqNativeHost(uri) || forceExternal)
        if (!directBrowser && hostNative && AppDataSources.messageSource?.openArkUrl(url) == true) {
            return true
        }
        // 宿主内不再对 lua 卡片强制外部浏览器：模块就在 QQ 里，QQ 浏览器带有 QQ 登录态，
        // 腾讯文档收集表等 QQ 域名页面直接在 QQ 浏览器里就能打开。
        val hostAvailable = AppDataSources.messageSource != null
        if (ExternalLink.open(context, url, forceExternal && !hostAvailable)) return true
        return AppDataSources.messageSource?.openArkUrl(url) == true
    }
    return AppDataSources.messageSource?.openArkUrl(url) == true ||
        AppDataSources.hostPageSource?.openArkJumpUrl(url) == true
}

/** 是否是 QQ 自家域名（*.qq.com）：这类链接优先交给 QQ 原生 JumpAction 路由（空间/资料卡/群等）。 */
private fun isQqNativeHost(uri: Uri?): Boolean {
    val host = uri?.host?.lowercase(Locale.ROOT).orEmpty()
    if (host.isEmpty()) return false
    return host == "qq.com" || host.endsWith(".qq.com")
}


/**
 * ARK 卡片点击跳转（旧入口，保留供兼容）：
 * 1) 宿主要求优先走 QQ 的 JumpActivity（classLoader + 显式组件名两种方式）；
 * 2) 失败回退系统 ACTION_VIEW；
 * 3) 都失败 Toast 提示，不影响其它消息。
 */
internal fun openArkJump(context: Context, url: String) {
    if (url.isBlank()) return
    val uri = Uri.parse(url)
    // 普通 http(s) 链接直接交给系统浏览器/对应 App；QQ JumpActivity 对 m.q.qq.com
    // 之类的小程序通用链接会立刻销毁、什么都不打开，所以 http(s) 不走它。
    if (uri.scheme?.startsWith("http", ignoreCase = true) == true) {
        val opened = runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.isSuccess
        if (opened) return
    }
    val jumpActivityName = "com.tencent.mobileqq.activity.JumpActivity"
    val byClassLoader = runCatching {
        val clazz = context.classLoader.loadClass(jumpActivityName)
        context.startActivity(
            Intent(context, clazz).apply {
                data = uri
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }.isSuccess
    if (byClassLoader) return
    val byComponent = runCatching {
        context.startActivity(
            Intent().apply {
                setClassName(context.packageName, jumpActivityName)
                data = uri
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }.isSuccess
    if (byComponent) return
    val byActionView = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }.isSuccess
    if (!byActionView) {
        android.widget.Toast.makeText(
            context,
            context.getString(R.string.feature_coming_soon),
            android.widget.Toast.LENGTH_SHORT,
        ).show()
    }
}

/** 红包已领取状态在 bridge 里的 grabState 值（暂定 1，构建后按实测调整）。 */
private const val RedPacketGrabStateGrabbed = 1

/** 红包是否带可领取数据（billNo + authkey 都由 bridge 解析出来时才能点击打开原生领取）。 */
internal fun ChatMessage.canOpenRedPacket(): Boolean =
    redPacketBillNo.isNotBlank() && redPacketAuthkey.isNotBlank()

/** 红包是否已领取：已领取金额 > 0 或 grabState 表示已领取。 */
internal fun ChatMessage.isRedPacketGrabbed(): Boolean =
    redPacketGrabbedAmount > 0L || redPacketGrabState == RedPacketGrabStateGrabbed

/** 录像输出 uri：MediaStore.Video 预创建 M3TIM_<ts>.mp4（video/mp4），供 CaptureVideo 写入。 */
private fun createCameraVideoUri(context: Context): Uri? = runCatching {
    val values = ContentValues().apply {
        put(
            MediaStore.Video.Media.DISPLAY_NAME,
            "M3TIM_${System.currentTimeMillis()}.mp4",
        )
        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
    }
    context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
}.getOrNull()

private fun createCameraImageUri(context: Context): Uri? = runCatching {
    val values = ContentValues().apply {
        put(
            MediaStore.Images.Media.DISPLAY_NAME,
            "M3TIM_${System.currentTimeMillis()}.jpg",
        )
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
    }
    context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
}.getOrNull()

/** 把选择器返回的 Uri 复制到 cacheDir，返回本地文件（QQ 内核发送需要本地路径）。 */
private fun copyUriToCache(context: Context, uri: Uri, fallbackName: String): File? = runCatching {
    val displayName = queryDisplayName(context, uri)?.takeIf { it.isNotBlank() } ?: fallbackName
    val safeName = displayName.replace('/', '_').replace('\\', '_')
    // 每个文件单独一个子目录，文件名保持原始名字：
    // QQ 的 createFileElement(path) 会直接用文件名当消息里的文件名，前缀会显示到对方/PC 上。
    // 目录带 nanoTime：多选同一毫秒拷贝多张图时也不会互相覆盖（文件名仍保留原显示名）。
    val dir = File(
        context.cacheDir,
        "chat_media/${System.currentTimeMillis()}_${System.nanoTime()}",
    ).apply { mkdirs() }
    val target = File(dir, safeName)
    context.contentResolver.openInputStream(uri)?.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    } ?: return@runCatching null
    target
}.getOrNull()

/**
 * 相册选中的视频复制到缓存：文件名保留原显示名的 base + 按 MIME 推断的正确扩展名，
 * 绝不把视频写成 .jpg（copyAndSendPickedImage 的命名只用于图片）。
 */
private fun copyPickedVideoToCache(context: Context, uri: Uri, index: Int, mime: String): File? {
    val displayName = queryDisplayName(context, uri)
    val extension = videoExtensionFor(mime, displayName)
    val baseName = displayName
        ?.substringBeforeLast('.')
        ?.replace('/', '_')
        ?.replace('\\', '_')
        ?.takeIf { it.isNotBlank() }
        ?: "video_${System.nanoTime()}_$index"
    val dir = File(
        context.cacheDir,
        "chat_media/${System.currentTimeMillis()}_${System.nanoTime()}",
    ).apply { mkdirs() }
    val target = File(dir, baseName + extension)
    Log.i(
        MediaLogTag,
        "copyVideo start: uri=$uri mime=$mime displayName=$displayName ext=$extension " +
            "target=${target.absolutePath}",
    )
    val copied = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        target
    }.onFailure {
        Log.w(MediaLogTag, "copyVideo failed: uri=$uri target=${target.absolutePath}", it)
    }.getOrNull()
    Log.i(
        MediaLogTag,
        "copyVideo done: path=${copied?.absolutePath} size=${copied?.length() ?: -1L}",
    )
    return copied
}

/** 删除相机写入 MediaStore 的临时条目（只用于我们自己 insert 的 Uri；失败只打日志不抛）。 */
private fun deleteTemporaryMediaUri(context: Context, uri: Uri, kind: String) {
    runCatching {
        val deleted = context.contentResolver.delete(uri, null, null)
        Log.i(MediaLogTag, "camera temp $kind delete: uri=$uri rows=$deleted")
    }.onFailure { t ->
        Log.w(MediaLogTag, "camera temp $kind delete failed: uri=$uri ${t.javaClass.simpleName} ${t.message}")
    }
}


/** 视频常见扩展名（MIME 为空时的兜底判断）。 */
private val VideoFileExtensions = setOf("mp4", "mov", "3gp", "3gpp", "webm", "mkv", "avi", "m4v")

/** 显示名是否像视频文件（扩展名判断）。 */
private fun isVideoDisplayName(displayName: String?): Boolean {
    val ext = displayName?.substringAfterLast('.', "")?.lowercase().orEmpty()
    return ext in VideoFileExtensions
}

/** 视频缓存文件扩展名：优先 MIME，其次显示名自带扩展名，兜底 .mp4。 */
private fun videoExtensionFor(mime: String, displayName: String?): String {
    val lower = mime.lowercase()
    when {
        lower.contains("mp4") -> return ".mp4"
        lower.contains("quicktime") || lower.contains("mov") -> return ".mov"
        lower.contains("3gpp") -> return ".3gp"
        lower.contains("webm") -> return ".webm"
        lower.contains("matroska") || lower.contains("mkv") -> return ".mkv"
        lower.contains("avi") -> return ".avi"
    }
    val nameExt = displayName
        ?.substringAfterLast('.', "")
        ?.takeIf { ext -> ext.length in 2..5 && ext.all { ch -> ch.isLetterOrDigit() } }
    return if (nameExt != null) ".$nameExt" else ".mp4"
}

private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
    }
}.getOrNull()

private fun decodeImageSize(file: File): Pair<Int, Int> = runCatching {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, options)
    options.outWidth to options.outHeight
}.getOrDefault(0 to 0)

internal fun formatMediaSize(bytes: Long): String = when {
    bytes <= 0L -> ""
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024.0)
    bytes < 1024L * 1024L * 1024L ->
        String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
    else -> String.format(Locale.getDefault(), "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}
