package io.github.haperwu.modernqq.ui.screen.chat
import io.github.haperwu.modernqq.ui.component.material.trackPressPosition
import io.github.haperwu.modernqq.ui.component.material.OffsetAnchoredExpressiveMenu
import androidx.compose.ui.unit.round
import androidx.compose.material3.DropdownMenuItem

import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.DisposableEffect
import io.github.haperwu.modernqq.ui.component.rememberCachedLocalImage
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.State
import android.content.Context
import android.util.Log
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.scaleIn
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.layout.offset
import java.io.File

import io.github.haperwu.modernqq.ui.component.AnimatedOrStaticImage
import io.github.haperwu.modernqq.ui.component.rememberLocalImage
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.asPaddingValues
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import io.github.haperwu.modernqq.ui.component.markdown.MarkdownColors
import io.github.haperwu.modernqq.ui.component.markdown.MarkdownText
import io.github.haperwu.modernqq.ui.component.markdown.inlineCmdSender
import io.github.haperwu.modernqq.ui.util.ExternalLink
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import io.github.haperwu.modernqq.data.repository.ContactAvatar
import io.github.haperwu.modernqq.data.model.ChatItem
import io.github.haperwu.modernqq.data.model.ChatMessage
import io.github.haperwu.modernqq.data.linkcard.LinkCardCandidate
import io.github.haperwu.modernqq.data.model.GroupMemberRole
import io.github.haperwu.modernqq.data.model.groupRoleOf
import io.github.haperwu.modernqq.data.model.RobotButtonItem
import io.github.haperwu.modernqq.data.model.ChatPart
import io.github.haperwu.modernqq.data.repository.LiveProfile
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.data.model.ChatMember
import io.github.haperwu.modernqq.data.model.CustomEmoji
import io.github.haperwu.modernqq.data.model.SuperEmojiItem
import io.github.haperwu.modernqq.data.model.SystemFaceItem
import io.github.haperwu.modernqq.data.source.AtTarget
import io.github.haperwu.modernqq.data.model.ChatMessageType
import io.github.haperwu.modernqq.data.model.ChatSendState
import io.github.haperwu.modernqq.data.model.ChatPartKind
import io.github.haperwu.modernqq.ui.component.ChatAvatar
import io.github.haperwu.modernqq.ui.component.SuperEmojiAnimation
import io.github.haperwu.modernqq.ui.component.SystemFaceAnimation
import io.github.haperwu.modernqq.ui.component.DataLineAvatar
import io.github.haperwu.modernqq.ui.component.ime.ChatImeController
import io.github.haperwu.modernqq.ui.component.ime.rememberKeyboardHeightDp
import io.github.haperwu.modernqq.ui.component.DraggableWavyProgressBar
import io.github.haperwu.modernqq.ui.component.VoicePlaybackController
import io.github.haperwu.modernqq.ui.component.FileDownloadProgressBar
import io.github.haperwu.modernqq.ui.component.WavyProgressBar
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.TopBarBackButton
import io.github.haperwu.modernqq.ui.component.material.ExpressiveToggleButton
import io.github.haperwu.modernqq.ui.component.material.expressiveToggleButtonColors
import io.github.haperwu.modernqq.ui.component.material.expressiveTopAppBarColors
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog

/**
 * 聊天详情页（Material 3 Expressive 风格）。
 *
 * 结构：紧凑顶栏（返回 / 会话名 + 副标题 / 更多 + 单聊通话入口）
 * + 底部锚定的反向消息列表（时间分隔、系统消息、六种气泡，同一发送者连续消息按
 *   M3 Expressive 分段圆角成组）
 * + 输入栏（表情面板在输入栏上方、附件面板在输入栏下方，二者互斥）
 * + 输入法 / 导航栏 insets 由外层 Column 统一处理。
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
@Suppress("UNUSED_PARAMETER")
internal fun ChatDetailMaterial(
    chat: ChatItem,
    messages: List<ChatMessage>,
    showTopBarAvatar: Boolean = true,
    composer: ChatComposerState,
    onBack: () -> Unit,
    onOpenInfo: () -> Unit,
    onSend: (String) -> Unit,
    replyTarget: ChatMessage? = null,
    onReplyRequest: (ChatMessage) -> Unit = {},
    onClearReply: () -> Unit = {},
    linkCardCandidate: LinkCardCandidate? = null,
    linkCardSending: Boolean = false,
    onSendLinkCard: () -> Unit = {},
    onDismissLinkCard: () -> Unit = {},
    onDeleteMessage: (ChatMessage) -> Unit = {},
    onRecallMessage: (ChatMessage) -> Unit = {},
    recallReedits: Map<String, String> = emptyMap(),
    onFileClick: (ChatMessage) -> Unit = {},
    downloadingFileMsgId: Long = 0L,
    fileDownloadProgress: Int = -1,
    atMembers: List<ChatMember> = emptyList(),
    atMembersLoading: Boolean = false,
    atMembersFailed: Boolean = false,
    onAtMembersRequested: () -> Unit = {},
    atSheetVisible: Boolean = false,
    onAtConfirm: (List<AtTarget>) -> Unit = {},
    onAtDismiss: () -> Unit = {},
    canRecallOthers: Boolean = false,
    onReplyQuoteClick: (ChatMessage) -> Unit = {},
    selectionMode: Boolean = false,
    selectedMessageIds: Set<Long> = emptySet(),
    onToggleSelectMessage: (ChatMessage) -> Unit = {},
    onEnterSelection: (ChatMessage) -> Unit = {},
    onExitSelection: () -> Unit = {},
    onForwardSelected: (merged: Boolean) -> Unit = {},
    onForwardMessage: (ChatMessage) -> Unit = {},
    onPlusOne: (ChatMessage) -> Unit = {},
    plusOneMessageIds: Set<Long> = emptySet(),
    showPlusOne: Boolean = false,
    failedMessageIds: Set<String> = emptySet(),
    onRetryFailedMessage: (ChatMessage) -> Unit = {},
    jumpTarget: ChatMessage? = null,
    onJumpConsumed: () -> Unit = {},
    /** 群成员角色映射：用于发送者昵称前的群主/管理员徽标。 */
    memberRoles: Map<String, GroupMemberRole> = emptyMap(),
    /** 群成员完整元数据映射：开关开启时供发送者昵称旁显示等级/头衔/铭牌。 */
    memberMetaMap: Map<String, ChatMember> = emptyMap(),
    onLoadOlder: () -> Unit = {},
    isLoadingOlder: Boolean = false,
    hasMoreOlder: Boolean = true,
    newerGapActive: Boolean = false,
    newerGapBoundary: Int = -1,
    onRequestNewerMessages: () -> Unit = {},
    onAttachAction: (ChatAttachAction) -> Unit = {},
    onSendHalfAlbumPhotos: (List<HalfAlbumPhoto>, Boolean, Boolean) -> Unit = { _, _, _ -> },
    onEditHalfAlbumPhoto: (HalfAlbumPhoto) -> Unit = {},
    onCameraAction: (Boolean) -> Unit = {},
    onSendCustomEmoji: (CustomEmoji) -> Unit = {},
    onSendStickerPackEmoji: (packId: String, eId: String) -> Unit = { _, _ -> },
    onSendSuperEmoji: (SuperEmojiItem) -> Unit = {},
    onSendSystemFace: (SystemFaceItem) -> Unit = {},
    onAvatarClick: (ChatMessage) -> Unit = {},
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
    onAtSender: (ChatMessage) -> Unit = {},
    onAddToFavorite: (ChatMessage) -> Unit = {},
    onStartVoiceRecord: () -> Unit = {},
    onEndVoiceRecord: () -> Unit = {},
    onCancelVoiceRecord: () -> Unit = {},
    onVoiceZoneChange: (VoiceHoldZone) -> Unit = {},
    voiceOverlayVisible: Boolean = false,
    voiceZone: VoiceHoldZone = VoiceHoldZone.Send,
    initialMessagesLoaded: Boolean = true,
    imeController: ChatImeController,
    listState: LazyListState,
) {
    val context = LocalContext.current
    val groupedMessages = remember(messages) { groupChatMessages(messages) }
    // 聊天页是否处于导航栈顶层：不在顶层（聊天记录/图片/资料页）时禁止新消息自动滚动，
    // 否则隐藏期间的位置漂移会污染返回后的状态。
    val chatNavigator = LocalNavigator.current
    val isChatPageTop by remember(chatNavigator) {
        androidx.compose.runtime.derivedStateOf {
            chatNavigator.current() is Route.ChatDetail
        }
    }
    // 群聊里自己消息上方也要显示昵称：优先群成员列表里的「我」的群名片。
    val selfGroupName = remember(atMembers) {
        atMembers.firstOrNull { it.isMe }?.name?.takeIf { it.isNotBlank() }
    }
    val hasEmojiSource = remember { AppDataSources.emojiSource != null }
    // 右下角浮动按钮（@我 / 回到最底部）：输入栏 + 面板整体高度（用于让按钮贴输入栏上方）。
    var composerBarHeightPx by remember { mutableIntStateOf(0) }
    // 新消息自动到底部：共享状态机（M3E/Miuix 共用），动画曲线由各自 UI 传入。
    // 「回到底部」按钮显示时机由状态机统一决定（距底 > 2 个气泡高度才显示，跟随动画期间抑制）。
    val backToBottomSpring = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val autoFollow = rememberChatAutoFollow(
        chatId = chat.id,
        listState = listState,
        messages = messages,
        isChatPageTop = isChatPageTop,
        followSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
    )
    // 右上角「向上箭头」跳转：把未读 @我 消息与最近会话 msgBox 事件消息
    // （有新文件 / 有人回复我 / 群公告 / 红包等，来自 chat.previewEventSeqs）合并，
    // 按列表位置从新到旧逐条跳转；全部跳完后按钮隐藏。
    // 进入时快照未读数（进入聊天后会被内核标记已读，之后 chat.unreadCount 不可靠）。
    val unreadCountSnapshot = remember(chat.id) { chat.unreadCount }
    val unreadAtMeIndices = remember(groupedMessages, unreadCountSnapshot) {
        val unreadWindow = unreadCountSnapshot.coerceIn(0, groupedMessages.size)
        val start = (groupedMessages.size - unreadWindow).coerceAtLeast(0)
        (start until groupedMessages.size).filter { groupedMessages[it].message.atMe }
    }
    // msgBox 事件消息：按 seq 匹配已加载消息（事件 seq 可能有多条，按在列表里的位置排序）。
    val eventJumpIndices = remember(groupedMessages, chat.previewEventSeqs) {
        if (chat.previewEventSeqs.isEmpty()) {
            emptyList()
        } else {
            val seqs = chat.previewEventSeqs.toHashSet()
            groupedMessages.indices.filter { idx ->
                groupedMessages[idx].message.seq in seqs
            }
        }
    }
    val jumpTargets = remember(unreadAtMeIndices, eventJumpIndices) {
        (unreadAtMeIndices + eventJumpIndices).distinct().sortedDescending()
    }
    // jumpCursor：下一次跳转距列表末尾的偏移（0 = 最新一条）；每次跳转 +1。
    var jumpCursor by remember(chat.id) { mutableIntStateOf(0) }
    val hasJumpTargets = jumpTargets.isNotEmpty() && jumpCursor < jumpTargets.size
    // 回到最底部按钮：只要列表还能向前滚动（不在底部）就显示，回到底部自动隐藏。
    // 不再按手势方向即时收起：正常滑动/停顿/惯性回弹时按钮不会闪来闪去。
    val fabScope = rememberCoroutineScope()

    // 加载更早消息时的视口保持由下面的 pendingOlderAnchor 逻辑处理。
    val latestMessagesForRefresh = androidx.compose.runtime.rememberUpdatedState(messages)
    val latestLoadingForRefresh = androidx.compose.runtime.rememberUpdatedState(isLoadingOlder)

    // 下拉加载更早消息前记录的视口锚点（第一条可见消息 id + offset）；加载完成后
    // 延迟按 id 找回位置，避免被 PullToRefresh 收回下拉动画时的滚动抵消。
    var pendingOlderAnchorId by remember(chat.id) { mutableStateOf<String?>(null) }
    var pendingOlderOffset by remember(chat.id) { mutableStateOf(0) }
    var pendingOlderCount by remember(chat.id) { mutableStateOf(0) }
    // 需要延迟兜底校正的目标（index + offset）
    var olderCorrectionTarget by remember(chat.id) { mutableStateOf<Pair<Int, Int>?>(null) }

    // 在组合阶段就算出恢复目标，并用 SideEffect 在「布局之前」请求滚动（requestScrollToItem），
    // 这样不会出现「先闪到列表顶部、再被拉回原位」的中间帧（Miuix 下拉刷新尤其明显）。
    val olderRestoreTarget = remember(messages, pendingOlderAnchorId) {
        val anchorId = pendingOlderAnchorId
        if (anchorId.isNullOrBlank() || messages.size <= pendingOlderCount) {
            null
        } else {
            messages.indexOfFirst { it.id == anchorId }
                .takeIf { it >= 0 }
                ?.let { it to pendingOlderOffset }
        }
    }
    LaunchedEffect(pendingOlderAnchorId) {
        if (pendingOlderAnchorId != null) {
            kotlinx.coroutines.delay(4_000)
            pendingOlderAnchorId = null
        }
    }
    // 首次进入滚到底部的标记按 chatId 存在 holder 里；LazyListState 由 ChatScrollStateStore 复用，
    // 页面返回时位置天然保持，无需索引/偏移恢复（对齐 Material3TIM 3a2a678）。
    val scrollHolder = remember(chat.id) { ChatScrollStateStore.holder(chat.id) }
    var initialScrollRequested by remember(chat.id) {
        mutableStateOf(scrollHolder.initialScrollDone)
    }
    androidx.compose.runtime.SideEffect {
        if (initialScrollRequested) return@SideEffect
        if (groupedMessages.isEmpty()) return@SideEffect
        // 真正新进入会话时才在布局前定位到底部；最后一条可能是高于视口的聊天记录卡片，
        // 用最大 offset 让 LazyColumn 自己 clamp 到内容真正的末尾。
        if (!scrollHolder.leftToChild) {
            listState.requestScrollToItem(groupedMessages.lastIndex, Int.MAX_VALUE)
        }
        initialScrollRequested = true
        scrollHolder.initialScrollDone = true
    }
    androidx.compose.runtime.SideEffect {
        val target = olderRestoreTarget ?: return@SideEffect
        listState.requestScrollToItem(
            target.first.coerceIn(0, messages.lastIndex.coerceAtLeast(0)),
            target.second,
        )
        pendingOlderAnchorId = null
        olderCorrectionTarget = target
    }
    LaunchedEffect(olderCorrectionTarget) {
        val target = olderCorrectionTarget ?: return@LaunchedEffect
        // 下拉刷新头部收回动画可能持续 1s 以上：每 100ms 检查一次位置，
        // 一旦发生漂移就拉回目标，连续 4 次稳定后结束（最多 2.5s）。
        var stable = 0
        repeat(25) {
            kotlinx.coroutines.delay(100)
            if (messages.isEmpty()) return@repeat
            val index = target.first.coerceIn(0, messages.lastIndex)
            val matched = listState.firstVisibleItemIndex == index &&
                listState.firstVisibleItemScrollOffset == target.second
            if (matched) {
                stable += 1
                if (stable >= 4) return@LaunchedEffect
            } else {
                stable = 0
                listState.scrollToItem(index, target.second)
            }
        }
        olderCorrectionTarget = null
    }
    // 键盘高度：宿主窗口 Compose ime insets 可能为 0，由 View 层检测兜底；仅用于布局平移，不影响 IME show/hide。
    val keyboardHeightState = rememberKeyboardHeightDp()
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 附件面板高度首次展开时测量（附件面板与表情面板高度不同）。
    var attachPanelHeightPx by remember { mutableIntStateOf(0) }
    val attachPanelHeight = with(LocalDensity.current) { attachPanelHeightPx.toDp() }
    // 键盘 / 表情面板 / 附件面板共用同一套「底部占位高度」：
    // 只平移整页内容、不压缩消息列表高度——否则列表会重新布局，当前阅读位置（尤其底部最新消息）会丢失。
    val panelOpen = composer.panel != ChatPanel.None
    val panelHeight = when (composer.panel) {
        ChatPanel.Emoji -> ChatEmojiPanelHeight + 8.dp
        ChatPanel.Attach -> attachPanelHeight
        ChatPanel.HalfAlbum -> HalfAlbumPanelHeight + navigationBarBottom
        ChatPanel.None -> 0.dp
    }
    val dockShift by animateDpAsState(
        targetValue = if (panelOpen) {
            panelHeight
        } else {
            (keyboardHeightState.value - navigationBarBottom).coerceAtLeast(0.dp)
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "dockShiftMaterial",
    )
    // 结构性优化：内容保持完整高度测量，键盘弹出时不再逐帧缩减测量高度，也不再逐帧 scrollBy/scrollToItem。
    // 键盘高度只在下方 Modifier.offset{}（placement 阶段）读取，整块内容（消息列表/输入栏/面板）随之上移，
    // 底部由平移跟随键盘；低端机键盘动画不再触发 LazyColumn 每帧重排。
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    // 引用跳转：目标已在列表里时滚动过去（msgId 或 seq 任一匹配）。
    LaunchedEffect(jumpTarget, groupedMessages) {
        val target = jumpTarget ?: return@LaunchedEffect
        val index = groupedMessages.indexOfFirst { item ->
            // 引用跳转：找「引用了目标消息」的那条；聊天记录搜索跳转：直接找目标消息本身。
            item.message.id == target.id ||
                (target.seq > 0L && item.message.seq == target.seq) ||
                (target.replyToMsgId != 0L && item.message.chatRecordMsgId == target.replyToMsgId) ||
                (target.replyToSeq > 0L && item.message.seq == target.replyToSeq)
        }
        if (index >= 0) {
            listState.animateScrollToItem(index)
            onJumpConsumed()
        }
    }

    // 跳转到旧消息后，滚动到「已加载历史」末尾附近时向后补页，避免直接跳到最新几条聊天记录。
    LaunchedEffect(listState, newerGapActive, newerGapBoundary, groupedMessages.size) {
        if (!newerGapActive || newerGapBoundary <= 0) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .collect { lastIndex ->
                if (lastIndex >= newerGapBoundary - 3) {
                    onRequestNewerMessages()
                }
            }
    }

    val chatInputFocusRequester = remember { FocusRequester() }
    val onRecallReedit: (String) -> Unit = { text ->
        composer.onTextChange(text)
        composer.clearAtTargets()
        composer.closePanels()
        runCatching { chatInputFocusRequester.requestFocus() }
        imeController.requestShow("recall-reedit")
    }
    // 打开面板前记录键盘是否展开：关闭面板时若之前是展开状态则恢复键盘，否则保持收起不动 IME。
    var imeWasVisibleBeforePanel by remember { mutableStateOf(false) }
    // 展开任一面板时收起键盘，保证面板是“键盘位”的替代品。
    val onTogglePanel: (ChatPanel) -> Unit = { target ->
        val imeWasVisible = imeController.isImeVisibleNow()
        composer.dismissAtPicker()
        composer.togglePanel(target)
        if (composer.isPanelOpen) {
            imeWasVisibleBeforePanel = imeWasVisible
            focusManager.clearFocus()
            keyboardController?.hide()
            // keyboardController.hide() 在宿主窗口里可能不生效，显式走 IMM 收起键盘。
            imeController.hideIme("panel")
        } else if (imeWasVisibleBeforePanel) {
            // 关闭面板且打开前键盘是展开的：重新聚焦输入框并弹回键盘。
            imeWasVisibleBeforePanel = false
            runCatching { chatInputFocusRequester.requestFocus() }
            imeController.requestShow("panel-closed")
        }
    }
    val onPanelAction: (ChatPanel) -> Unit = { target ->
        imeWasVisibleBeforePanel = imeController.isImeVisibleNow()
        composer.dismissAtPicker()
        composer.showPanel(target)
        focusManager.clearFocus()
        keyboardController?.hide()
        imeController.hideIme("panel")
    }
    val onInputFocused: () -> Unit = {
        imeWasVisibleBeforePanel = false
        composer.closePanels()
        composer.dismissAtPicker()
    }
    // 系统返回键/返回手势：有内联面板打开时先关闭面板（不 pop 导航）；无面板时 enabled=false
    // 交给系统/导航默认返回。@ 成员 Sheet 是最上层（ModalBottomSheet/Overlay 自身也会消费返回），
    // 若事件到达页面则优先关闭它，再关表情/附件面板。
    val hasBackDismissablePanel = atSheetVisible || composer.isPanelOpen
    BackHandler(enabled = hasBackDismissablePanel) {
        when {
            atSheetVisible -> composer.dismissAtPicker()
            composer.isPanelOpen -> composer.closePanels()
            else -> Unit
        }
    }

    val selectionState = MessageSelectionState(
        active = selectionMode,
        selectedIds = selectedMessageIds,
        onToggle = onToggleSelectMessage,
    )
    // @ 成员选择底部 Sheet：标准 material3 ModalBottomSheet（Dialog 自带 scrim/inset/大屏限宽）。
    // 输入 @ 时我们已请求收起 IME；再等 IME 完全收起后才挂载 Dialog，避免 Dialog 抢焦点
    // 与 IME 收起动画叠加造成键盘/Sheet 快速闪动（Miuix 是内嵌 overlay，不存在此问题）。
    val imeVisibleNow = WindowInsets.isImeVisible
    val imeVisibleState = rememberUpdatedState(imeVisibleNow)
    var atSheetReady by remember(atSheetVisible) { mutableStateOf(!atSheetVisible) }
    LaunchedEffect(atSheetVisible) {
        if (atSheetVisible) {
            // 最多等 400ms，避免键盘异常时面板永远打不开。
            withTimeoutOrNull(400) {
                snapshotFlow { imeVisibleState.value }.first { !it }
            }
            // IME 完全收起后立即挂 Dialog；不加额外延迟，缩短“键盘消失→Sheet 弹出”的空白感。
            atSheetReady = true
        }
    }
    LaunchedEffect(atSheetVisible) {
        // 面板打开且成员为空：按需强制加载群成员（带 loading 态，避免空列表）。
        if (atSheetVisible && atMembers.isEmpty() && !atMembersLoading) {
            onAtMembersRequested()
        }
    }
    ChatAtSheetMaterial(
        visible = atSheetVisible && atSheetReady,
        members = atMembers,
        onDismiss = onAtDismiss,
        onConfirm = onAtConfirm,
        loading = atMembersLoading,
        failed = atMembersFailed,
        onRetry = onAtMembersRequested,
    )

    CompositionLocalProvider(
        LocalMessageMenuAction provides { action, menuMessage ->
            if (action == MessageMenuAction.ADD_TO_FAVORITE) {
                // 添加到表情：IO 由页面处理并 Toast 反馈。
                onAddToFavorite(menuMessage)
            } else if (action == MessageMenuAction.AT_SENDER) {
                // at对方：插入 @ 文本后聚焦输入框并弹出键盘。
                onAtSender(menuMessage)
                runCatching { chatInputFocusRequester.requestFocus() }
                imeController.requestShow("at-sender")
            } else {
            handleMessageMenuActionMaterial(
                context = context,
                action = action,
                message = menuMessage,
                onReply = onReplyRequest,
                onDelete = onDeleteMessage,
                onRecall = onRecallMessage,
                onMultiSelect = onEnterSelection,
                onForward = onForwardMessage,
                onPlusOne = onPlusOne,
            )
            }
        },
        LocalMessageSelection provides selectionState,
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
    ExpressiveScaffold(
        topBar = {
            if (selectionMode) {
                TopAppBar(
                    title = { Text("已选 ${selectedMessageIds.size} 条") },
                    navigationIcon = {
                        IconButton(onClick = onExitSelection) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "退出多选",
                            )
                        }
                    },
                    actions = {
                        var forwardMenuExpanded by remember { mutableStateOf(false) }
                        var forwardMenuAnchor by remember {
                            mutableStateOf(androidx.compose.ui.unit.IntOffset.Zero)
                        }
                        Box(
                            modifier = Modifier.trackPressPosition { offset ->
                                forwardMenuAnchor = offset.round()
                            },
                        ) {
                            TextButton(
                                onClick = {
                                    if (selectedMessageIds.isNotEmpty()) {
                                        forwardMenuExpanded = true
                                    }
                                },
                                enabled = selectedMessageIds.isNotEmpty(),
                            ) { Text("转发") }
                            if (forwardMenuExpanded) {
                                OffsetAnchoredExpressiveMenu(
                                    expanded = true,
                                    onDismissRequest = { forwardMenuExpanded = false },
                                    anchorOffset = forwardMenuAnchor,
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.forward_mode_one_by_one)) },
                                        onClick = {
                                            forwardMenuExpanded = false
                                            onForwardSelected(false)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.forward_mode_merged)) },
                                        onClick = {
                                            forwardMenuExpanded = false
                                            onForwardSelected(true)
                                        },
                                    )
                                }
                            }
                        }
                    },
                    colors = expressiveTopAppBarColors(),
                )
            } else {
            // 居中顶栏：与 Miuix 的 ChatTopBarTitleWithAvatarMiuix 同策略——
            // 顶栏标题槽留空，自己铺一层「全宽 + 水平居中」的 overlay 画「头像 + 标题」。
            // 不能直接用 CenterAlignedTopAppBar：它把 title 放在扣除返回键后的剩余区域里居中，
            // 实测整组会右偏 30px（群名「PenOSCrack 交流群」中心 570 ≠ 540）。
            Box {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        TopBarBackButton(
                            onClick = onBack,
                            contentDescription = stringResource(R.string.chat_detail_back),
                        )
                    },
                    actions = {
                        IconButton(onClick = onOpenInfo) {
                            Icon(
                                imageVector = Icons.Filled.MoreHoriz,
                                contentDescription = stringResource(R.string.chat_more_actions),
                            )
                        }
                    },
                    colors = expressiveTopAppBarColors(),
                    windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                )
                ChatTopBarTitleOverlayMaterial(chat = chat, showAvatar = showTopBarAvatar)
            }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // 键盘收起时保留导航栏 padding；键盘弹出由 offset 整体上移（placement 阶段读取，不重组/不重测）。
                .padding(bottom = navigationBarBottom)
                .offset {
                    if (dockShift > 0.dp) IntOffset(0, -dockShift.roundToPx()) else IntOffset.Zero
                },
        ) {
            // 下拉加载更早消息：M3E 的 PullToRefreshBox（与消息列表页同一套加载动画）。
                        var lastAutoOlderAt by remember(chat.id) { androidx.compose.runtime.mutableLongStateOf(0L) }
                        LaunchedEffect(listState, hasMoreOlder, isLoadingOlder, initialMessagesLoaded) {
                            if (!hasMoreOlder || isLoadingOlder || !initialMessagesLoaded) return@LaunchedEffect
                            snapshotFlow { listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: Int.MAX_VALUE }
                                .collect { firstIdx ->
                                    if (firstIdx <= 2) {
                                        val now = android.os.SystemClock.uptimeMillis()
                                        if (now - lastAutoOlderAt >= 1_200L) {
                                            lastAutoOlderAt = now
                                            onLoadOlder()
                                        }
                                    }
                                }
                        }
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                isRefreshing = isLoadingOlder,
                onRefresh = {
                    if (!latestLoadingForRefresh.value) {
                        pendingOlderAnchorId =
                            listState.layoutInfo.visibleItemsInfo.firstOrNull()?.key as? String
                        pendingOlderOffset = listState.firstVisibleItemScrollOffset
                        pendingOlderCount = latestMessagesForRefresh.value.size
                        onLoadOlder()
                    }
                },
                state = pullToRefreshState,
                indicator = {
                    PullToRefreshDefaults.LoadingIndicator(
                        modifier = Modifier.align(Alignment.TopCenter),
                        isRefreshing = isLoadingOlder,
                        state = pullToRefreshState,
                    )
                },
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    if (groupedMessages.isEmpty() && !initialMessagesLoaded) {
                        items(count = 3, key = { "chat_preview_skeleton_$it" }) { index ->
                            ChatPreviewSkeletonMaterial(isMe = index % 2 == 1)
                        }
                    }
                    items(groupedMessages, key = { it.message.id }, contentType = { it.message.type }) { item ->
                        SwipeToReplyRow(
                            messageId = item.message.id,
                            onReply = { onReplyRequest(item.message) },
                            enabled = !selectionMode,
                        ) {
                            ChatMessageItemMaterial(
                                item = item,
                                onReplyQuoteClick = onReplyQuoteClick,
                                plusOneMessageIds = plusOneMessageIds,
                                showPlusOne = showPlusOne,
                                failedMessageIds = failedMessageIds,
                                onRetryFailedMessage = onRetryFailedMessage,
                                onPlusOne = onPlusOne,
                                onFileClick = onFileClick,
                                downloadingFileMsgId = downloadingFileMsgId,
                                fileDownloadProgress = fileDownloadProgress,
                                canRecallOthers = canRecallOthers,
                                canGroupAtSender = chat.isGroup,
                                canAddToFavorite = hasEmojiSource,
                                onAvatarClick = onAvatarClick,
                                isGroupChat = chat.isGroup,
                                selfGroupName = selfGroupName,
                                senderRole = item.message.groupRoleOf(memberRoles),
                                senderMemberMeta = item.message.groupMemberMetaOf(memberMetaMap),
                                onArkGroupNoticeClick = onArkGroupNoticeClick,
                                recallReeditText = recallReedits[item.message.id],
                                onRecallReedit = onRecallReedit,
                            )
                        }
                    }
                }
            }
            AnimatedReplyBar(target = replyTarget) { target ->
                ReplyComposerBarMaterial(target = target, onClear = onClearReply)
            }
            AnimatedLinkCardBar(
                candidate = linkCardCandidate,
                sending = linkCardSending,
                onSend = onSendLinkCard,
                onDismiss = onDismissLinkCard,
            )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { composerBarHeightPx = it.height },
        ) {
            ChatInputBarMaterial(
                composer = composer,
                onSend = onSend,
                onEmojiClick = { onTogglePanel(ChatPanel.Emoji) },
                onAttachClick = { onTogglePanel(ChatPanel.Attach) },
                onInputFocused = onInputFocused,
                isGroup = chat.isGroup,
                imeController = imeController,
                inputFocusRequester = chatInputFocusRequester,
                onStartVoiceRecord = onStartVoiceRecord,
                onEndVoiceRecord = onEndVoiceRecord,
                onCancelVoiceRecord = onCancelVoiceRecord,
                onVoiceZoneChange = onVoiceZoneChange,
            )
            ChatPendingImageStrip(
                images = composer.pendingImages,
                onRemove = { composer.removePendingImage(it) },
            )
            }
        }
        // 面板改为外层底部弹层：不参与列布局，消息列表高度不变、整页随 dockShift 上移，
        // 与键盘抬起完全一致，当前消息位置不会丢失。
        AnimatedVisibility(
            visible = composer.panel == ChatPanel.Emoji,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navigationBarBottom),
            enter = slideInVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            ) { it } + fadeIn(tween(durationMillis = 160)),
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            ) { it } + fadeOut(tween(durationMillis = 140)),
        ) {
            ChatEmojiPanelMaterial(
                composer = composer,
                onSendCustomEmoji = onSendCustomEmoji,
                onSendStickerPackEmoji = onSendStickerPackEmoji,
                // 与点击 Unicode emoji 一致：把表情作为 `[描述]` 文本插入输入框，
                // 发送时由 bridge 解析成 FaceElement（不直接发出）。
                onSendSuperEmoji = { item -> composer.appendEmoji("[超级:${item.desc}]") },
                onSendSystemFace = { item -> composer.appendEmoji("[${item.desc}]") },
            )
        }
        AnimatedVisibility(
            visible = composer.panel == ChatPanel.Attach,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navigationBarBottom),
            enter = slideInVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            ) { it } + fadeIn(tween(durationMillis = 160)),
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            ) { it } + fadeOut(tween(durationMillis = 140)),
        ) {
            Box(modifier = Modifier.onSizeChanged { attachPanelHeightPx = it.height }) {
                ChatAttachPanelMaterial(
                    hintVisible = composer.attachHintVisible,
                    onDismissHint = composer::dismissAttachHint,
                    onAction = { action ->
                        composer.closePanels()
                        onAttachAction(action)
                    },
                    onCameraAction = { isVideo ->
                        composer.closePanels()
                        onCameraAction(isVideo)
                    },
                )
            }
        }

        AnimatedVisibility(
            visible = composer.panel == ChatPanel.HalfAlbum,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navigationBarBottom),
            enter = slideInVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            ) { it } + fadeIn(tween(durationMillis = 160)),
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            ) { it } + fadeOut(tween(durationMillis = 140)),
        ) {
            ChatHalfAlbumPanelMaterial(
                maxCount = 9, // 与 MAX_PICK_IMAGES 一致
                onClose = composer::closePanels,
                onSendPhotos = onSendHalfAlbumPhotos,
                onEditPhoto = onEditHalfAlbumPhoto,
            )
        }
        // 右下角浮动按钮层：底部距离 = 输入栏高度 + margin（与右侧 margin 相同）。
        ChatFloatingActionsMaterial(
            bottomButtonVisible = autoFollow.bottomButtonVisible,
            jumpVisible = hasJumpTargets,
            newMessageCount = autoFollow.newMessagesBelowCount,
            bottomOffsetPx = composerBarHeightPx,
            keyboardBottomInset = keyboardHeightState,
            onJumpEvent = {
                // 从最新一条（@我 或 msgBox 事件）开始，逐条向更早遍历。
                val target = jumpTargets.getOrNull(jumpTargets.lastIndex - jumpCursor)
                if (target != null) {
                    jumpCursor += 1
                    fabScope.launch { listState.animateScrollToItem(target) }
                }
            },
            onBackToBottom = {
                fabScope.launch {
                    listState.animateToBottomWithSpring(
                        backToBottomSpring,
                        groupedMessages.lastIndex,
                    )
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        // 表情 / 附件面板展开时，把面板底色延伸进系统导航栏（小白条）区域：
        // 面板本身在导航栏 inset 之上结束，若不补这条底色，导航栏区域会露出页面背景色，视觉上"不沉浸"。
        if (composer.panel != ChatPanel.None) {
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            if (navBottom > 0.dp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(navBottom)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                )
            }
        }
        }
    }
    VoiceRecordOverlay(visible = voiceOverlayVisible, zone = voiceZone)
    }
    }
}

@Composable
private fun ChatTopBarTitleMaterial(chat: ChatItem, modifier: Modifier = Modifier) {
    val subtitle = chatSubtitle(chat)
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = chat.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            // 机器人会话：顶栏名称后机器头像标
            if (chat.isRobot) {
                Spacer(Modifier.width(5.dp))
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.SmartToy,
                    contentDescription = stringResource(R.string.robot_badge),
                    modifier = Modifier.size(19.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 聊天页顶栏「头像 + 标题」居中 overlay（Material 版，与 Miuix 的 ChatTopBarTitleWithAvatarMiuix 同策略）：
 * 铺满顶栏宽度，用 Box 的 contentAlignment=Center 把整组水平居中。
 * 放在 TopAppBar 之后叠放，不参与 TopAppBar 的 title 槽测量，因此不受返回键/更多键宽度影响。
 * 水平留白按两侧按钮宽度预留（56dp = 48dp 按钮 + 少量间隙），避免长标题/头像压到按钮上。
 */
@Composable
private fun ChatTopBarTitleOverlayMaterial(chat: ChatItem, showAvatar: Boolean) {
    // 聊天信息页长按对方头像改的本机头像，这里也要跟着变。
    val barContext = LocalContext.current
    val contactAvatars by ContactAvatar.flow.collectAsState()
    LaunchedEffect(Unit) { ContactAvatar.ensureLoaded(barContext) }
    val barAvatarPath = contactAvatars[chat.id] ?: chat.avatarPath
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = statusBarTop)
            .height(64.dp)
            .padding(horizontal = 56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (showAvatar) {
                if (chat.dataLineKind != 0) {
                    DataLineAvatar(kind = chat.dataLineKind, size = 40.dp)
                } else {
                    ChatAvatar(
                        name = chat.name,
                        seed = chat.avatarSeed,
                        size = 40.dp,
                        isOnline = chat.isOnline,
                        isGroup = chat.isGroup,
                        avatarPath = barAvatarPath,
                    )
                }
                Spacer(Modifier.width(8.dp))
            }
            // 标题最多占「剩余宽度」，超长走 TextOverflow.Ellipsis（ChatTopBarTitleMaterial 内已设 maxLines=1）。
            // weight(fill = false) 让短名按内容宽度收缩，长名才吃满剩余空间被截断。
            ChatTopBarTitleMaterial(
                chat = chat,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/** 一条消息：时间分隔 + （系统消息 | 分组气泡行）。 */
@Composable
internal fun ChatMessageItemMaterial(
    item: GroupedChatMessage,
    onReplyQuoteClick: (ChatMessage) -> Unit = {},
    plusOneMessageIds: Set<Long> = emptySet(),
    showPlusOne: Boolean = false,
    failedMessageIds: Set<String> = emptySet(),
    onRetryFailedMessage: (ChatMessage) -> Unit = {},
    onPlusOne: (ChatMessage) -> Unit = {},
    onFileClick: (ChatMessage) -> Unit = {},
    downloadingFileMsgId: Long = 0L,
    fileDownloadProgress: Int = -1,
    canRecallOthers: Boolean = false,
    canGroupAtSender: Boolean = false,
    canAddToFavorite: Boolean = false,
    onAvatarClick: (ChatMessage) -> Unit = {},
    isGroupChat: Boolean = false,
    selfGroupName: String? = null,
    senderRole: GroupMemberRole? = null,
    senderMemberMeta: ChatMember? = null,
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
    recallReeditText: String? = null,
    onRecallReedit: ((String) -> Unit)? = null,
) {
    val message = item.message
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = item.group.spacingBefore),
    ) {
        message.timeSeparator?.let { separator ->
            TimeSeparatorMaterial(separator)
        }
        if (message.type == ChatMessageType.SYSTEM) {
            // 系统灰条也挂长按菜单宿主：当前只配置「复制」文本动作，避免长按无反应。
            BubbleActionMenuHost(message = message) {
                SystemMessageMaterial(
                    text = message.content,
                    raw = message.systemRaw,
                    unknown = message.systemUnknown,
                    plain = message.systemPlain,
                    onReedit = recallReeditText?.let { text -> onRecallReedit?.let { cb -> { cb(text) } } },
                )
            }
        } else {
            MessageRowMaterial(
                message = message,
                group = item.group,
                onReplyQuoteClick = onReplyQuoteClick,
                plusOne = message.chatRecordMsgId in plusOneMessageIds,
                showPlusOne = showPlusOne,
                failed = message.id in failedMessageIds ||
                    message.sendState == ChatSendState.FAILED,
                onRetryFailed = if (message.id in failedMessageIds ||
                    message.sendState == ChatSendState.FAILED
                ) {
                    { onRetryFailedMessage(message) }
                } else {
                    null
                },
                onPlusOne = onPlusOne,
                onFileClick = onFileClick,
                downloadingFileMsgId = downloadingFileMsgId,
                fileDownloadProgress = fileDownloadProgress,
                canRecallOthers = canRecallOthers,
                canGroupAtSender = canGroupAtSender,
                canAddToFavorite = canAddToFavorite,
                onAvatarClick = onAvatarClick,
                isGroupChat = isGroupChat,
                selfGroupName = selfGroupName,
                senderRole = senderRole,
                senderMemberMeta = senderMemberMeta,
                onArkGroupNoticeClick = onArkGroupNoticeClick,
            )
        }
    }
}

@Composable
private fun MessageRowMaterial(
    message: ChatMessage,
    group: ChatBubbleGroup,
    onReplyQuoteClick: (ChatMessage) -> Unit = {},
    plusOne: Boolean = false,
    showPlusOne: Boolean = false,
    failed: Boolean = false,
    onRetryFailed: (() -> Unit)? = null,
    onPlusOne: (ChatMessage) -> Unit = {},
    onFileClick: (ChatMessage) -> Unit = {},
    downloadingFileMsgId: Long = 0L,
    fileDownloadProgress: Int = -1,
    canRecallOthers: Boolean = false,
    canGroupAtSender: Boolean = false,
    canAddToFavorite: Boolean = false,
    onAvatarClick: (ChatMessage) -> Unit = {},
    isGroupChat: Boolean = false,
    selfGroupName: String? = null,
    senderRole: GroupMemberRole? = null,
    senderMemberMeta: ChatMember? = null,
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val isMe = message.isMe
    val selection = LocalMessageSelection.current
    val selectionActive = selection?.active == true
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // 多选：点击整行任意位置切换选中；同时消费抬起事件，阻止图片/视频/链接等子组件点击。
            .selectMessageRow(
                active = selectionActive,
                messageId = message.id,
                onToggle = { selection?.onToggle(message) },
            ),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!isMe) {
            ChatAvatarSlotMaterial(
                message = message,
                group = group,
                trailing = false,
                onAvatarClick = onAvatarClick,
            )
        }
        // 多选：自己的消息 checkbox 放整行最左侧，气泡仍贴右（用 weight 占位推开）。
        if (isMe && selection?.active == true) {
            MaterialSelectionCheckbox(
                checked = message.chatRecordMsgId in selection.selectedIds,
                onToggle = { selection.onToggle(message) },
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            Spacer(Modifier.weight(1f))
        }
        Column(
            // 284dp 是气泡最大宽度；开启双击加一时右侧/左侧额外放 34dp 的 +1 圆钮。
            modifier = Modifier.widthIn(max = 284.dp + 34.dp),
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
        ) {
            // 群聊：别人消息按 showSenderName 显示；自己消息（bridge showSenderName=false）在群聊里同样显示昵称。
            val showSenderLabel = group.isGroupStart && if (isMe) isGroupChat else message.showSenderName
            if (showSenderLabel) {
                val senderText = if (isMe) {
                    // bridge 对自己消息的 senderName 通常是「我」：优先真实群名片，其次 LiveProfile 昵称，最后「我」。
                    message.senderName
                        .takeIf { it.isNotBlank() && it != stringResource(R.string.chat_sender_me) }
                        ?: selfGroupName
                        ?: LiveProfile.peek()?.name?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.chat_sender_me)
                } else {
                    message.senderName
                }
                Row(
                    modifier = if (isMe) {
                        Modifier.padding(end = 4.dp, bottom = 2.dp)
                    } else {
                        Modifier.padding(start = 4.dp, bottom = 2.dp)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (senderRole == GroupMemberRole.OWNER || senderRole == GroupMemberRole.ADMIN) {
                        SenderRoleBadgeMaterial(senderRole)
                    }
                    senderMemberMeta?.let { GroupMemberLevelCapsuleMaterial(it) }
                    Text(
                        text = senderText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    senderMemberMeta?.let { GroupMemberHonorIconsMaterial(it, iconSize = 14.dp) }
                    // 机器人：昵称后机器头像标（官方同款位置）
                    if (message.isRobot) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Rounded.SmartToy,
                            contentDescription = stringResource(R.string.robot_badge),
                            modifier = Modifier.size(14.dp),
                            tint = colorScheme.primary,
                        )
                    }
                }
            }
            if (message.hasReply || message.replyToContent.isNotBlank() || message.replyToName.isNotBlank()) {
                ReplyQuoteMaterial(message, onClick = { onReplyQuoteClick(message) })
            }
            val bubbleContent: @Composable () -> Unit = {
                // 多选模式下不挂长按菜单（点击整行只用于选择），直接渲染气泡。
                if (selectionActive) {
                    ChatBubbleMaterial(
                        message = message,
                        position = group.position,
                        onFileClick = onFileClick,
                        downloadingFileMsgId = downloadingFileMsgId,
                        fileDownloadProgress = fileDownloadProgress,
                        onArkGroupNoticeClick = onArkGroupNoticeClick,
                    )
                } else {
                    BubbleActionMenuHost(
                        message = message,
                        canRecallOthers = canRecallOthers,
                        canAtSender = canGroupAtSender,
                        canAddToFavorite = canAddToFavorite,
                    ) {
                        ChatBubbleMaterial(
                            message = message,
                            position = group.position,
                            onFileClick = onFileClick,
                            downloadingFileMsgId = downloadingFileMsgId,
                            fileDownloadProgress = fileDownloadProgress,
                            onArkGroupNoticeClick = onArkGroupNoticeClick,
                        )
                    }
                }
            }
            if (isMe && (failed || (showPlusOne && !selectionActive))) {
                // 自己的气泡 +1 在左；发送失败时同位置显示红色感叹号替代 +1。
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (failed) {
                        SendFailedBadgeMaterial(onClick = onRetryFailed)
                    } else {
                        PlusOneCircleMaterial(plusOne = plusOne, onClick = { onPlusOne(message) })
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.widthIn(max = 284.dp)) { bubbleContent() }
                }
            } else if (!isMe && showPlusOne && !selectionActive) {
                // 对方气泡 +1 在右。
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.widthIn(max = 284.dp)) { bubbleContent() }
                    Spacer(Modifier.width(8.dp))
                    PlusOneCircleMaterial(plusOne = plusOne, onClick = { onPlusOne(message) })
                }
            } else {
                Box(modifier = Modifier.widthIn(max = 284.dp)) { bubbleContent() }
            }
            if (group.isGroupEnd) {
                // 不再显示 +1 成功后的「+1」badge（按需求移除）。
                MessageMetaMaterial(message = message)
            }
        }
        // 多选：对方的消息 checkbox 放整行最右侧，头像+气泡仍贴左。
        if (!isMe && selection?.active == true) {
            Spacer(Modifier.weight(1f))
            MaterialSelectionCheckbox(
                checked = message.chatRecordMsgId in selection.selectedIds,
                onToggle = { selection.onToggle(message) },
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        if (isMe) {
            ChatAvatarSlotMaterial(
                message = message,
                group = group,
                trailing = true,
                onAvatarClick = onAvatarClick,
            )
        }
    }
}

/** 发送失败徽标：位置与自己的 +1 圆钮一致（气泡左侧）。 */
@Composable
private fun SendFailedBadgeMaterial(onClick: (() -> Unit)? = null) {
    Surface(
        onClick = { onClick?.invoke() },
        modifier = Modifier.size(26.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.PriorityHigh,
                contentDescription = stringResource(R.string.chat_send_failed),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/** 气泡右侧的「+1」圆钮（双击加一开关开启时显示）。 */
@Composable
private fun PlusOneCircleMaterial(plusOne: Boolean, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        // 双击 +1 圆钮才复读（单击不触发）。
        modifier = Modifier
            .size(26.dp)
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onClick() })
            },
        shape = CircleShape,
        color = colorScheme.primaryContainer,
        contentColor = colorScheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "+1",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun MaterialSelectionCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.Checkbox(
        checked = checked,
        onCheckedChange = { onToggle() },
        modifier = modifier,
    )
}

/** 头像只出现在分组最后一条；其余消息保留同宽占位，保证同组气泡左/右对齐。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatAvatarSlotMaterial(
    message: ChatMessage,
    group: ChatBubbleGroup,
    trailing: Boolean,
    onAvatarClick: (ChatMessage) -> Unit = {},
) {
    val sidePadding = if (trailing) Modifier.padding(start = 8.dp) else Modifier.padding(end = 8.dp)
    if (group.isGroupEnd) {
        // 分组末尾的气泡下方还有时间 / 已读行，头像下移让底边对齐气泡底边。
        val hasMeta = message.isMe || message.timeLabel.isNotEmpty()
        // 系统消息/无发送者 uid 的消息不响应点击。
        val avatarClickable = message.type != ChatMessageType.SYSTEM && (message.senderUid.isNotBlank() || message.senderUin.isNotBlank())
        val dataLineKind = LocalChatDataLineKind.current
        val onAvatarDoubleClick = LocalChatAvatarDoubleClick.current
        val avatarModifier = sidePadding
            .padding(bottom = if (hasMeta) ChatAvatarMetaLift else 0.dp)
            .then(
                if (avatarClickable) {
                    Modifier.combinedClickable(
                        onClick = { onAvatarClick(message) },
                        onDoubleClick = if (onAvatarDoubleClick != null) {
                            { onAvatarDoubleClick(message) }
                        } else {
                            null
                        },
                    )
                } else {
                    Modifier
                },
            )
        // 设备会话里对方（我的手机/电脑/平板）发来的消息：头像用固定设备图标，而不是首字渐变。
        if (dataLineKind != 0 && !message.isMe) {
            DataLineAvatar(
                kind = dataLineKind,
                modifier = avatarModifier,
                size = 36.dp,
            )
        } else {
            ChatAvatar(
                name = message.senderName,
                seed = message.senderSeed,
                size = 36.dp,
                avatarPath = message.senderAvatarPath,
                modifier = avatarModifier,
            )
        }
    } else {
        Spacer(modifier = sidePadding.then(Modifier.size(36.dp)))
    }
}

/** 分组最后一条下方的时间（+1 本地反馈标记并排显示）。 */
@Composable
private fun MessageMetaMaterial(message: ChatMessage, plusOne: Boolean = false) {
    val colorScheme = MaterialTheme.colorScheme
    val timeLabel = message.timeLabel
    if (timeLabel.isEmpty() && !plusOne) return
    Row(
        modifier = Modifier.padding(
            top = 2.dp,
            end = if (message.isMe) 4.dp else 0.dp,
            start = if (message.isMe) 0.dp else 4.dp,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (timeLabel.isNotEmpty()) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
        if (plusOne) {
            PlusOneTagMaterial()
        }
    }
}

/**
 * 「+1」本地反馈标记：只表示本次会话里自己成功 +1 过该消息（不落库），
 * 样式小巧，贴在时间/已读旁边，不影响气泡分组布局。
 */
@Composable
private fun PlusOneTagMaterial(modifier: Modifier = Modifier) {
    Text(
        text = "+1",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

@Composable
private fun ChatBubbleMaterial(
    message: ChatMessage,
    position: ChatBubblePosition,
    onFileClick: (ChatMessage) -> Unit = {},
    downloadingFileMsgId: Long = 0L,
    fileDownloadProgress: Int = -1,
    canRecallOthers: Boolean = false,
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val isMe = message.isMe
    val container = if (isMe) colorScheme.primary else colorScheme.surfaceContainerHighest
    val content = if (isMe) colorScheme.onPrimary else colorScheme.onSurface
    if (message.parts.isNotEmpty()) {
        // 多元素消息（文本+表情+图片混排）：按 parts 顺序渲染，避免只显示第一个元素丢图。
        MultiPartBubbleMaterial(message, container, content, position)
    } else when (message.type) {
        ChatMessageType.TEXT -> TextBubbleMaterial(message, container, content, position)
        ChatMessageType.IMAGE -> ImageBubbleMaterial(message, position)
        ChatMessageType.FILE -> FileBubbleMaterial(
            message = message,
            container = container,
            content = content,
            position = position,
            onClick = { onFileClick(message) },
            downloading = message.chatRecordMsgId != 0L &&
                message.chatRecordMsgId == downloadingFileMsgId,
            downloadProgress = fileDownloadProgress,
        )
        ChatMessageType.VOICE -> VoiceBubbleMaterial(message, container, content, position)
        ChatMessageType.CALL -> CallBubbleMaterial(message, container, content, position)
        ChatMessageType.SUPER_EMOJI -> SuperEmojiBubbleMaterial(message, container, content, position)
        ChatMessageType.SYS_FACE -> SystemFaceBubbleMaterial(message, container, content, position)
        ChatMessageType.RED_PACKET -> RedPacketBubbleMaterial(message, position)
        ChatMessageType.LINK -> LinkBubbleMaterial(message, container, content, position)
        ChatMessageType.CHAT_RECORD -> ChatRecordBubbleMaterial(message, container, content, position)
        ChatMessageType.VIDEO -> VideoBubbleMaterial(message, position)
        ChatMessageType.ARK -> ArkCardBubbleMaterial(
            message = message,
            container = container,
            content = content,
            position = position,
            onArkGroupNoticeClick = onArkGroupNoticeClick,
        )
        ChatMessageType.SYSTEM -> Unit
    }
}

@Composable
private fun RobotInlineKeyboardMaterial(
    rows: List<List<RobotButtonItem>>,
    busy: Boolean,
    onClick: (RobotButtonItem) -> Unit,
) {
    if (rows.isEmpty()) return
    Column(
        modifier = Modifier.padding(horizontal = 14.dp).padding(bottom = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        rows.forEach { row ->
            val fullWidthRow = row.size == 1 || row.any { it.anchor != 0 }
            if (fullWidthRow) {
                row.forEach { button ->
                    RobotExpressiveButton(
                        button = button,
                        enabled = !busy,
                        shapes = androidx.compose.material3.ButtonGroupDefaults.connectedLeadingButtonShapes(),
                        onClick = { onClick(button) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        androidx.compose.material3.ButtonGroupDefaults.ConnectedSpaceBetween,
                    ),
                ) {
                    row.forEachIndexed { index, button ->
                        RobotExpressiveButton(
                            button = button,
                            enabled = !busy,
                            shapes = when (index) {
                                0 -> androidx.compose.material3.ButtonGroupDefaults.connectedLeadingButtonShapes()
                                row.lastIndex -> androidx.compose.material3.ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> androidx.compose.material3.ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            onClick = { onClick(button) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RobotExpressiveButton(
    button: RobotButtonItem,
    enabled: Boolean,
    shapes: androidx.compose.material3.ToggleButtonShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveToggleButton(
        checked = false,
        onCheckedChange = { checked -> if (checked) onClick() },
        shapes = shapes,
        modifier = modifier,
        enabled = enabled,
        colors = expressiveToggleButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Text(
            text = button.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun TextBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    Surface(
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        // 位置消息的坐标以 \u0000 分隔附在文本尾部：只显示前半段，点击整条气泡打开宿主原生地图。
        val locationCoords = message.content.substringAfter('\u0000', "")
        val displayText = message.content.substringBefore('\u0000')
        val locationClick = if (locationCoords.isBlank()) null else Modifier.clickable {
            runCatching {
                io.github.haperwu.modernqq.xposed.QqBridge.openNativeLocationView(locationCoords)
            }
        }
        val uriHandler = remember(context) { openLinkHandler(context) }
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalUriHandler provides uriHandler,
        ) {
            val navigator = LocalNavigator.current
            val mentionScope = rememberCoroutineScope()
            val mentionFailed = stringResource(R.string.chat_mention_open_failed)
            var numberAction by remember { mutableStateOf<Pair<String, LinkSpanKind>?>(null) }
            var robotButtonBusy by remember(message.id) { mutableStateOf(false) }
            fun runRobotButton(button: RobotButtonItem) {
                if (robotButtonBusy) return
                robotButtonBusy = true
                mentionScope.launch {
                    val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching {
                            io.github.haperwu.modernqq.data.source.AppDataSources.messageSource
                                ?.clickRobotButton(message.chatId, button) == true
                        }.getOrDefault(false)
                    }
                    robotButtonBusy = false
                    if (!ok) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.robot_button_failed),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
            if (message.markdown.isNotBlank()) {
                Column {
                MarkdownText(
                    markdown = message.markdown,
                    colors = MarkdownColors(
                        link = if (message.isMe) content else MaterialTheme.colorScheme.primary,
                        codeText = content,
                        codeBackground = MaterialTheme.colorScheme.surfaceContainerHighest,
                        codeString = Color(0xFF4E9A51),
                        codeNumber = Color(0xFF0B8A8B),
                        codeComment = MaterialTheme.colorScheme.onSurfaceVariant,
                        quoteBar = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        divider = content.copy(alpha = 0.25f),
                        heading = content,
                    ),
                    bodyStyle = MaterialTheme.typography.bodyLarge.copy(color = content),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    onText = { text, style, modifier ->
                        Text(text = text, style = style, modifier = modifier)
                    },
                    onButton = { label, onInvoke ->
                        // bot 内联命令：只保留蓝色可点击文字，不加浅色按钮底。
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable(onClick = onInvoke)
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                        )
                    },
                    onInlineCommand = inlineCmdSender(message),
                    onImage = { bitmap, widthDp, heightDp, _, localPathNow ->
                        if (bitmap != null) {
                            val localPath = localPathNow?.invoke()
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .width(if (widthDp > 0) widthDp.dp else 200.dp)
                                    .aspectRatio(bitmap.width.toFloat() / bitmap.height)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = localPath != null) {
                                        localPath?.let {
                                            navigator.push(
                                                Route.ChatImage(
                                                    imagePath = it,
                                                    chatId = message.chatId,
                                                    msgId = message.msgId,
                                                    elementId = 0L,
                                                ),
                                            )
                                        }
                                    },
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(if (widthDp > 0) widthDp.dp else 200.dp)
                                    .height(if (heightDp > 0) heightDp.dp else 120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
                                    ),
                            )
                        }
                    },
                )
                // 内联键盘（type 17）：按服务端 rows 分行、行内均分撑满；点击经内核 clickInlineKeyboardButton。
                RobotInlineKeyboardMaterial(rows = message.robotButtons, busy = robotButtonBusy, onClick = ::runRobotButton)
                }
            } else {
                Text(
                    text = linkifyContent(
                        displayText,
                        if (message.isMe) content else MaterialTheme.colorScheme.primary,
                        // 自己的气泡是 primary 底，@ 用 inversePrimary 才看得清。
                        mentionColor = if (message.isMe) {
                            MaterialTheme.colorScheme.inversePrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        mentionDisplays = message.atList.map { it.display },
                        // 疑似 QQ 号 / 电话号码同样着色，点击弹「复制 / 呼叫 / 加通讯录 / 找人」。
                        numberColor = if (message.isMe) {
                            MaterialTheme.colorScheme.inversePrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        onNumber = { value, kind -> numberAction = value to kind },
                        onMention = { name ->
                            openMentionProfile(
                                context = context,
                                navigator = navigator,
                                scope = mentionScope,
                                chatId = message.chatId,
                                name = name,
                                failedMessage = mentionFailed,
                                uid = message.atList
                                    .firstOrNull { it.display.removePrefix("@").trim() == name }
                                    ?.uid
                                    .orEmpty(),
                            )
                        },
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = (locationClick ?: Modifier).padding(horizontal = 14.dp, vertical = 9.dp),
                )
            }
            numberAction?.let { (value, kind) ->
                NumberActionSheet(number = value, kind = kind) { numberAction = null }
            }
        }
    }
}

/** 「文字 + QQ 小黄脸」行内气泡：表情用 InlineTextContent 与文字同样的行高显示。 */
@Composable
private fun InlinePartsBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
    uriHandler: androidx.compose.ui.platform.UriHandler,
    parts: List<ChatPart> = message.parts,
    facePlayToken: Int = 0,
) {
    val annotated = remember(parts) {
        buildAnnotatedString {
            parts.forEachIndexed { index, part ->
                when (part.kind) {
                    ChatPartKind.TEXT -> append(part.text)
                    ChatPartKind.IMAGE ->
                        if ((part.isSystemFace && part.imagePath != null) ||
                            part.isSuperEmoji
                        ) {
                            appendInlineContent(
                                id = "face_$index",
                                alternateText = part.faceDescription.ifBlank { "[表情]" },
                            )
                        } else {
                            append("[图片]")
                        }
                }
            }
        }
    }
    val inlineContent = remember(parts, facePlayToken) {
        parts.mapIndexedNotNull { index, part ->
            if (part.kind != ChatPartKind.IMAGE) return@mapIndexedNotNull null
            val content: (@Composable () -> Unit)? = when {
                part.isSystemFace && part.imagePath != null -> {
                    {
                        SystemFaceAnimation(
                            imagePath = part.imagePath,
                            serverId = part.faceServerId,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            playToken = facePlayToken,
                        )
                    }
                }
                part.isSuperEmoji -> {
                    {
                        SuperEmojiAnimation(
                            lottiePath = part.superEmojiLottiePath,
                            imagePath = part.superEmojiImagePath,
                            contentDescription = part.faceDescription,
                            fallbackText = io.github.haperwu.modernqq.data.model.QqFaceEmoji.display(part.faceDescription).ifBlank { part.faceDescription.ifBlank { "🙂" } },
                            modifier = Modifier.fillMaxSize(),
                            animate = true,
                        )
                    }
                }
                else -> null
            }
            if (content == null) {
                null
            } else {
                val faceSize = if (part.isSuperEmoji) 26.sp else 20.sp
                "face_$index" to InlineTextContent(
                    Placeholder(
                        width = faceSize,
                        height = faceSize,
                        placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
                    ),
                ) { content() }
            }
        }.toMap()
    }
    Surface(
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalUriHandler provides uriHandler,
        ) {
            Text(
                text = annotated,
                inlineContent = inlineContent,
                style = MaterialTheme.typography.bodyLarge,
                color = content,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
        }
    }
}

/**
 * 多元素消息气泡：外层沿用普通气泡形状/颜色，内部按 [ChatMessage.parts] 顺序竖排。
 * 文本走 linkifyContent（链接可点），图片宽 ≤200dp / 表情图约 110dp（无气泡底），无路径时显示占位。
 */
@Composable
private fun MultiPartBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val navigator = LocalNavigator.current
    val colorScheme = MaterialTheme.colorScheme
    val imageLabel = stringResource(R.string.chat_image_message)
    val gradient = remember(colorScheme.secondaryContainer, colorScheme.tertiaryContainer) {
        Brush.linearGradient(listOf(colorScheme.secondaryContainer, colorScheme.tertiaryContainer))
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = remember(context) { openLinkHandler(context) }
    // 只有「文字 + 小黄脸」时走行内渲染：表情和文字同高，不单独占一行/放大。
    if (message.parts.none {
            it.kind == ChatPartKind.IMAGE && !it.isSystemFace && !it.isSuperEmoji
        }
    ) {
        InlinePartsBubbleMaterial(message, container, content, position, uriHandler)
        return
    }
    Surface(
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalUriHandler provides uriHandler,
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                message.parts.forEach { part ->
                    when (part.kind) {
                        ChatPartKind.TEXT -> Text(
                            text = linkifyContent(
                                part.text,
                                if (message.isMe) content else colorScheme.primary,
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = content,
                        )
                        ChatPartKind.IMAGE -> {
                            val emojiPart = part.emojiImage
                            val ratio = remember(
                                part.imagePath,
                                part.imageWidth,
                                part.imageHeight,
                            ) {
                                val raw = if (part.imageWidth > 0 && part.imageHeight > 0) {
                                    part.imageWidth.toFloat() / part.imageHeight
                                } else {
                                    1.4f
                                }
                                if (emojiPart) raw.coerceIn(0.5f, 2f) else raw.coerceIn(0.6f, 1.8f)
                            }
                            val imageModifier = if (emojiPart) {
                                Modifier.width(110.dp).aspectRatio(ratio)
                            } else {
                                Modifier.widthIn(max = 200.dp).aspectRatio(ratio)
                            }
                            Box(
                                modifier = imageModifier
                                    .clip(RoundedCornerShape(if (emojiPart) 6.dp else 10.dp))
                                    .then(
                                        if (emojiPart) {
                                            Modifier
                                        } else {
                                            Modifier.background(gradient)
                                        },
                                    )
                                    .clickable {
                                        part.imagePath?.let {
                                        navigator.push(
                                            Route.ChatImage(
                                                imagePath = it,
                                                chatId = message.chatId,
                                                msgId = message.msgId,
                                                elementId = part.elementId,
                                            ),
                                        )
                                    }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (part.imagePath != null) {
                                    AnimatedOrStaticImage(
                                        path = part.imagePath,
                                        contentDescription = imageLabel,
                                        contentScale = if (emojiPart) {
                                            ContentScale.Fit
                                        } else {
                                            ContentScale.Crop
                                        },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Image,
                                        contentDescription = imageLabel,
                                        tint = if (emojiPart) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                                        },
                                        modifier = Modifier.size(if (emojiPart) 26.dp else 38.dp),
                                    )
                                    if (!emojiPart) {
                                        Text(
                                            text = part.text.ifBlank { imageLabel },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(colorScheme.surface.copy(alpha = 0.72f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageBubbleMaterial(message: ChatMessage, position: ChatBubblePosition) {
    // 收藏表情 / 表情包图片：不套图片气泡，按表情尺寸小图渲染（QQ 里的「表情」形态）。
    if (message.isEmojiImage) {
        EmojiImageBubbleMaterial(message)
        return
    }
    val navigator = LocalNavigator.current
    val colorScheme = MaterialTheme.colorScheme
    val gradient = remember(colorScheme.secondaryContainer, colorScheme.tertiaryContainer) {
        Brush.linearGradient(listOf(colorScheme.secondaryContainer, colorScheme.tertiaryContainer))
    }
    val ratio = remember(message.imagePath, message.imageWidth, message.imageHeight) {
        when {
            message.imageWidth > 0 && message.imageHeight > 0 ->
                message.imageWidth.toFloat() / message.imageHeight
            else -> 1.4f
        }.coerceIn(0.6f, 1.8f)
    }
    Box(
        modifier = Modifier
            .width(220.dp)
            .height((220f / ratio).dp)
            .clip(chatBubbleShape(position, message.isMe))
            .background(gradient)
            .clickable {
                message.imagePath?.let {
                navigator.push(
                    Route.ChatImage(
                        imagePath = it,
                        chatId = message.chatId,
                        msgId = message.msgId,
                        elementId = message.elementId,
                    ),
                )
            }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (message.imagePath != null) {
            AnimatedOrStaticImage(
                path = message.imagePath,
                contentDescription = stringResource(R.string.chat_image_message),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Image,
                contentDescription = stringResource(R.string.chat_image_message),
                tint = colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                modifier = Modifier.size(38.dp),
            )
            Text(
                text = message.content,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorScheme.surface.copy(alpha = 0.72f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        if (message.isFlashPic) {
            // 闪照标记：固定显示在预览缩略图右下角，不影响点击进入大图。
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.chat_flash_pic_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = androidx.compose.ui.graphics.Color.White,
                )
            }
        }
    }
}

/** 表情图片：无气泡框、无背景，限制最大尺寸类似 QQ 的表情展示。 */
@Composable
private fun EmojiImageBubbleMaterial(message: ChatMessage) {
    val navigator = LocalNavigator.current
    val ratio = remember(message.imagePath, message.imageWidth, message.imageHeight) {
        when {
            message.imageWidth > 0 && message.imageHeight > 0 ->
                message.imageWidth.toFloat() / message.imageHeight
            else -> 1f
        }.coerceIn(0.5f, 2f)
    }
    val widthDp = 132f
    val heightDp = (widthDp / ratio).coerceIn(72f, 190f)
    Box(
        modifier = Modifier
            .width(widthDp.dp)
            .height(heightDp.dp)
            .clickable {
                message.imagePath?.let {
                navigator.push(
                    Route.ChatImage(
                        imagePath = it,
                        chatId = message.chatId,
                        msgId = message.msgId,
                        elementId = message.elementId,
                    ),
                )
            }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (message.imagePath != null) {
            AnimatedOrStaticImage(
                path = message.imagePath,
                contentDescription = stringResource(R.string.chat_image_message),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = message.content,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FileBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
    onClick: () -> Unit = {},
    downloading: Boolean = false,
    downloadProgress: Int = -1,
) {
    val colorScheme = MaterialTheme.colorScheme
    val iconBackground = if (message.isMe) {
        colorScheme.onPrimary.copy(alpha = 0.18f)
    } else {
        colorScheme.secondaryContainer
    }
    val iconTint = if (message.isMe) colorScheme.onPrimary else colorScheme.onSecondaryContainer
    // 已下载（本地文件存在）→ 打开图标；未下载/文件缺失 → 下载图标。
    val downloaded = !message.mediaPath.isNullOrBlank() && File(message.mediaPath).isFile
    // 下载完成动画阶段：0 常态 / 1 进度条补满（隐藏图标） / 2 显示对勾。
    var downloadPhase by remember(message.id) { mutableIntStateOf(0) }
    Surface(
        onClick = onClick,
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.widthIn(max = 190.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (message.fileSize.isNotEmpty()) {
                    Text(
                        text = message.fileSize,
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.72f),
                    )
                }
                // 下载中显示进度条；下载结束后由组件内部补满到 100% 再淡出收起。
                FileDownloadProgressBar(
                    downloading = downloading,
                    progress = downloadProgress,
                    color = content,
                    trackColor = content.copy(alpha = 0.24f),
                    wavy = true,
                    modifier = Modifier.padding(top = 6.dp),
                    onPhaseChange = { downloadPhase = it },
                )
            }
            // 下载中隐藏右侧状态图标；结束动画时弹出对勾（阶段 2），结束后恢复为打开/下载图标。
            if (!downloading && downloadPhase != 1) {
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = downloadPhase == 2 && downloaded,
                        enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.4f),
                        exit = fadeOut(tween(120)),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = content.copy(alpha = 0.95f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = downloadPhase == 0,
                        enter = fadeIn(tween(140)),
                        exit = fadeOut(tween(100)),
                    ) {
                        Icon(
                            imageVector = if (downloaded) {
                                Icons.AutoMirrored.Filled.OpenInNew
                            } else {
                                Icons.Filled.Download
                            },
                            contentDescription = null,
                            tint = content.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/** QQ 系统小黄脸：与「文字+表情」混排完全一致的行内渲染（单独一个表情也同高）。 */
@Composable
private fun SystemFaceBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    var facePlayToken by remember(message.id) { mutableIntStateOf(0) }
    Box(
        modifier = Modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
        ) { facePlayToken += 1 },
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        InlinePartsBubbleMaterial(
            message = message,
            container = container,
            content = content,
            position = position,
            uriHandler = remember(context) { openLinkHandler(context) },
            facePlayToken = facePlayToken,
            parts = listOf(
                ChatPart(
                    kind = ChatPartKind.IMAGE,
                    imagePath = message.imagePath,
                    imageWidth = 1,
                    imageHeight = 1,
                    emojiImage = true,
                    isSystemFace = true,
                    faceServerId = message.faceServerId,
                ),
            ),
        )
    }
}

/** 超级表情：独立大表情，无气泡背景，有 Lottie 时自动循环播放（同原生 QQ）。 */
@Composable
private fun SuperEmojiBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val widthDp = 150.dp
    val heightDp = if (message.superEmojiWidth > 0 && message.superEmojiHeight > 0) {
        (150f * message.superEmojiHeight / message.superEmojiWidth).dp.coerceIn(100.dp, 200.dp)
    } else {
        150.dp
    }
    Box(
        modifier = Modifier.size(width = widthDp, height = heightDp),
        contentAlignment = Alignment.Center,
    ) {
        SuperEmojiAnimation(
            lottiePath = message.superEmojiLottiePath,
            imagePath = message.superEmojiImagePath,
            contentDescription = message.content,
            fallbackText = message.content.ifBlank { "超级表情" },
            modifier = Modifier.fillMaxSize(),
            animate = true,
        )
    }
}

/** 通话记录气泡：语音/视频通话图标 + QQ 原生文案（如「通话时长 01:23」「对方已取消」）。 */
@Composable
private fun CallBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    // 通话记录气泡点一下就能回拨（QQ 原生行为）；无 callSource 的独立形态不响应。
    val redial = LocalCallRedial.current
    Surface(
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
        modifier = if (redial != null) {
            Modifier.clickable { redial.invoke(!message.callVideo) }
        } else {
            Modifier
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (message.callVideo) Icons.Filled.Videocam else Icons.Filled.Call,
                contentDescription = null,
                tint = content.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = message.content.ifBlank { if (message.callVideo) "视频通话" else "语音通话" },
                style = MaterialTheme.typography.bodyLarge,
                color = content,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 语音条：播放圆钮 + 可拖动进度条 + 时长；点击播放/暂停（全局同一时间只播一条）。 */
@Composable
private fun VoiceBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val context = LocalContext.current
    val playing = VoicePlaybackController.isPlaying(message.id)
    val unavailableText = stringResource(R.string.chat_voice_unavailable)
    val playFailedText = stringResource(R.string.chat_voice_play_failed)
    // 听筒/扬声器路由：状态来自宿主播放器，点击只切换路由、不触发气泡播放/暂停。
    val voiceSource = AppDataSources.voicePlaybackSource
    var speakerEnabled by remember { mutableStateOf(voiceSource?.isSpeakerEnabled() == true) }
    // 常驻进度条：未播放 0%，播放中实时进度，暂停后停在暂停位置。
    val progress = VoicePlaybackController.progressFor(message.id)
    val transcribe = rememberVoiceTranscriptState(message)
    Surface(
        onClick = {
            // 宿主播放是异步的：参数/文件问题同步返回 false；播放失败走回调 Toast。
            if (!VoicePlaybackController.toggle(message) {
                    Toast.makeText(context, playFailedText, Toast.LENGTH_SHORT).show()
                }
            ) {
                Toast.makeText(context, unavailableText, Toast.LENGTH_SHORT).show()
            }
        },
        modifier = Modifier.widthIn(min = 160.dp),
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (voiceSource != null) {
                    Icon(
                        imageVector = if (speakerEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.Filled.Call,
                        contentDescription = stringResource(
                            if (speakerEnabled) R.string.chat_voice_speaker else R.string.chat_voice_earpiece,
                        ),
                        tint = content,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickable {
                                val next = !speakerEnabled
                                val ok = runCatching { voiceSource.setSpeakerEnabled(next) }
                                    .getOrDefault(false)
                                if (ok) speakerEnabled = next
                            },
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Icon(
                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.chat_voice),
                    tint = content,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(8.dp))
                // 中间常驻进度条：可拖动 seek（命中高度 24dp，视觉 10dp 大波浪）。
                DraggableWavyProgressBar(
                    progress = progress,
                    onSeekFinished = { fraction -> VoicePlaybackController.seekTo(message, fraction) },
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp),
                    color = content,
                    trackColor = content.copy(alpha = 0.24f),
                    amplitude = 4.dp,
                    barHeight = 10.dp,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.chat_voice_message, message.voiceSeconds),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
                Spacer(Modifier.width(6.dp))
                // 「文」：语音转文字（宿主内调内核 translatePtt2Text）。
                Text(
                    text = stringResource(R.string.chat_voice_to_text),
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.78f),
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { transcribe.start() }
                        .padding(horizontal = 5.dp, vertical = 3.dp),
                )
            }
            when {
                transcribe.loading -> Text(
                    text = stringResource(R.string.chat_voice_transcribing),
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.72f),
                    modifier = Modifier.padding(top = 2.dp),
                )
                transcribe.error -> Text(
                    text = stringResource(R.string.chat_voice_transcribe_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.72f),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { transcribe.start() },
                )
                transcribe.text.isNotBlank() -> Text(
                    text = transcribe.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = content,
                    modifier = Modifier
                        .widthIn(max = 240.dp)
                        .padding(top = 4.dp),
                )
            }
        }
    }
}

/**
 * 红包气泡：暖色卡片 + 真实祝福语/副标题/领取状态。
 * 有 bridge 数据（billNo + authkey）时可点击打开 QQ 原生领取；无数据保持旧样式且不可点。
 */
@Composable
private fun RedPacketBubbleMaterial(message: ChatMessage, position: ChatBubblePosition) {
    val context = LocalContext.current
    val canOpen = message.canOpenRedPacket()
    val grabbed = message.isRedPacketGrabbed()
    val subtitle = message.redPacketSubtitle
    // 旧样式（示例数据/无桥接字段）固定显示「红包」副标题，保持原视觉。
    val subtitleLine = when {
        subtitle.isNotBlank() -> subtitle
        !canOpen -> stringResource(R.string.chat_red_packet)
        else -> ""
    }
    val stateText = message.redPacketStateText
    val claimed = grabbed || stateText.contains("已")
    val statusRes = when {
        !canOpen -> R.string.chat_detail_red_packet_open
        claimed -> R.string.chat_red_packet_grabbed
        else -> R.string.chat_red_packet_open
    }
    // QQ 本地有更准确的状态文案（已领取/已领完/…）时直接显示它。
    val statusText = stateText.ifBlank { stringResource(statusRes) }
    Row(
        modifier = Modifier
            .widthIn(min = 210.dp)
            .clip(chatBubbleShape(position, message.isMe))
            .background(MaterialTheme.colorScheme.primary)
            .then(
                if (canOpen) {
                    Modifier.clickable {
                        val ok = runCatching {
                            val source = AppDataSources.messageSource
                            // 已领取/已领完：打开 QQ 红包详情页（redgiftDetail PayBridge）；
                            // 未领取：优先 QQ 自己的 GrabHbViewModel（含 hb_pre_grap 预领取），
                            // 和原生 AIO 点击路径一致；失败再退回手拼 PayBridge 参数。
                            if (claimed) {
                                source?.openRedPacket(
                                    chatId = message.chatId,
                                    billNo = message.redPacketBillNo,
                                    authkey = message.redPacketAuthkey,
                                    channel = message.redPacketChannel,
                                    senderUin = message.redPacketSenderUin,
                                    grabState = message.redPacketGrabState,
                                ) ?: false
                            } else {
                                (source?.openRedPacketMsg(message.chatId, message.chatRecordMsgId) ?: false) ||
                                    (source?.openRedPacket(
                                        chatId = message.chatId,
                                        billNo = message.redPacketBillNo,
                                        authkey = message.redPacketAuthkey,
                                        channel = message.redPacketChannel,
                                        senderUin = message.redPacketSenderUin,
                                        grabState = message.redPacketGrabState,
                                    ) ?: false)
                            }
                        }.getOrDefault(false)
                        if (!ok) {
                            Toast.makeText(
                                context,
                                R.string.feature_coming_soon,
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Redeem,
            contentDescription = stringResource(R.string.chat_red_packet),
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = message.content.ifBlank { stringResource(R.string.chat_red_packet) },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitleLine.isNotEmpty()) {
                Text(
                    text = subtitleLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun LinkBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    Surface(
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Link,
                contentDescription = stringResource(R.string.chat_link_message),
                tint = content,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.widthIn(max = 200.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.chat_link_message),
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@Composable
private fun TimeSeparatorMaterial(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun SystemMessageMaterial(
    text: String,
    raw: String = "",
    unknown: Boolean = false,
    onReedit: (() -> Unit)? = null,
    plain: Boolean = false,
) {
    var showRaw by remember { mutableStateOf(false) }
    // 「查看系统消息原文」设置：开启后任意系统消息都可点击查看原文；回到页面时（ON_RESUME）重新读取。
    var allowViewRaw by remember {
        mutableStateOf(
            runCatching { io.github.haperwu.modernqq.data.repository.SettingsRepositoryImpl().enableViewSystemRaw }
                .getOrDefault(false),
        )
    }
    val rawLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(rawLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                allowViewRaw = runCatching {
                    io.github.haperwu.modernqq.data.repository.SettingsRepositoryImpl().enableViewSystemRaw
                }.getOrDefault(false)
            }
        }
        rawLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { rawLifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // 默认仍只给未识别灰条提供入口；开启「查看系统消息原文」后所有灰条均可点击（无载荷快照时展示原始文本）。
    val effectiveRaw = if (allowViewRaw) raw.ifBlank { text } else raw
    val hasRaw = if (allowViewRaw) effectiveRaw.isNotBlank() else (unknown && raw.isNotBlank())

    val hint = stringResource(R.string.chat_system_raw_hint)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (plain) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = if (hasRaw) {
                Modifier.clickable { showRaw = true }
            } else {
                Modifier
            },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = if (plain) Modifier.padding(vertical = 4.dp) else Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    // 认不出来的灰条：正文是兜底文案，后面明确提示可以看原文。
                    text = if (unknown && hasRaw) "$text · $hint" else text,
                    style = if (plain) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelSmall,
                    color = if (plain) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (onReedit != null) {
                    Text(
                        text = stringResource(R.string.chat_recall_reedit),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clickable { onReedit() },
                    )
                }
            }
        }
    }
    if (hasRaw) {
        SystemMessageRawDialogMaterial(
            show = showRaw,
            raw = effectiveRaw,
            onDismiss = { showRaw = false },
        )
    }
}

/** 「系统消息原文」弹层：灰条没能解析成一句话时，把 XML/JSON 原样给人看。 */
@Composable
private fun SystemMessageRawDialogMaterial(
    show: Boolean,
    raw: String,
    onDismiss: () -> Unit,
) {
    if (!show) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chat_system_raw_title)) },
        text = {
            SelectionContainer {
                Text(
                    text = raw,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.chat_system_raw_close))
            }
        },
    )
}

/** 输入栏：+ / 关闭附件面板、圆角输入框、表情、空态麦克风 / 非空发送按钮。 */
@Composable
private fun ChatInputBarMaterial(
    composer: ChatComposerState,
    onSend: (String) -> Unit,
    onEmojiClick: () -> Unit,
    onAttachClick: () -> Unit,
    onInputFocused: () -> Unit,
    isGroup: Boolean = false,
    imeController: ChatImeController,
    inputFocusRequester: FocusRequester? = null,
    onStartVoiceRecord: () -> Unit = {},
    onEndVoiceRecord: () -> Unit = {},
    onCancelVoiceRecord: () -> Unit = {},
    onVoiceZoneChange: (VoiceHoldZone) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    // @/面板打开时收键盘 + 清焦点（标准做法），其余 IME 逻辑交给 ChatImeController。
    // bot 内联命令填入（pendingImeWake）：聚焦拉起 IME 进入编辑态；已聚焦时
    // requestFocus 不触发 focus 事件，350ms 后键盘仍未起则显式 requestShow 兜底。
    LaunchedEffect(composer.pendingImeWake) {
        if (composer.pendingImeWake) {
            composer.consumePendingImeWake()
            inputFocusRequester?.let { req -> runCatching { req.requestFocus() } }
            delay(350)
            if (!imeController.isImeVisibleNow()) {
                imeController.requestShow("inlineCmd")
            }
        }
    }
    val attachOpen = composer.panel == ChatPanel.Attach
    val emojiOpen = composer.panel == ChatPanel.Emoji
    var voicePressed by remember { mutableStateOf(false) }
    val voiceHoldModifier = rememberVoiceHoldModifier(
        onStart = {
            voicePressed = true
            onStartVoiceRecord()
        },
        onZoneChange = onVoiceZoneChange,
        onRelease = { zone ->
            voicePressed = false
            when (zone) {
                VoiceHoldZone.Cancel -> onCancelVoiceRecord()
                VoiceHoldZone.Send -> onEndVoiceRecord()
            }
        },
        onCancelled = {
            voicePressed = false
            onCancelVoiceRecord()
        },
    )
    val onToggleVoiceMode = {
        if (composer.voiceMode) {
            composer.setVoiceInputMode(false)
            runCatching { inputFocusRequester?.requestFocus() }
            imeController.requestShow("voice-mode-exit")
        } else {
            composer.setVoiceInputMode(true)
            focusManager.clearFocus()
            keyboardController?.hide()
            imeController.hideIme("voice-mode")
        }
    }
    // 固定行高：按布局行数决定输入框高度（1/2/3/4 行各自固定），不随中英文字形高度变化。
    var lineCount by remember { mutableStateOf(1) }
    val submit: () -> Unit = {
        val text = composer.text.trim()
        if (text.isNotEmpty() || composer.pendingImages.isNotEmpty()) {
            onSend(text)
            composer.clearText()
            composer.closePanels()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // 左侧按钮：QQ 风格语音输入切换（普通模式显示麦克风，点击切到「按住 说话」；语音模式显示键盘切回）。
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleVoiceMode),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (composer.voiceMode) Icons.Filled.Keyboard else Icons.Filled.Mic,
                contentDescription = stringResource(
                    if (composer.voiceMode) R.string.chat_voice_switch_keyboard else R.string.chat_voice_switch,
                ),
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
        Surface(
            // 固定最小高度：空态占位符与有文本时输入框高度一致（多行时正常增高）。
            modifier = Modifier
                .weight(1f)
                .height(44.dp + ((lineCount.coerceIn(1, 4) - 1) * 24).dp)
                // 点击输入框区域（即使已聚焦但键盘被系统收起）重新请求键盘：不消费事件，不影响光标/长按。
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        if (!imeController.isImeVisibleNow()) {
                            imeController.requestShow("click")
                        }
                    }
                },
            shape = RoundedCornerShape(22.dp),
            color = colorScheme.surfaceContainerHighest,
            contentColor = colorScheme.onSurface,
        ) {
            Row(
                modifier = Modifier.padding(start = if (composer.voiceMode) 0.dp else 14.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (composer.voiceMode) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(voiceHoldModifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(
                                if (voicePressed) R.string.chat_voice_release_to_send
                                else R.string.chat_voice_hold_to_talk,
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                            color = if (voicePressed) colorScheme.primary else colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                } else BasicTextField(
                    value = composer.text,
                    onValueChange = { newValue ->
                        // 输入 @ 唤起成员面板前先收起键盘：避免 ModalBottomSheet Dialog
                        // 抢焦点时 IME 闪烁（M3E），同时修复 Miuix overlay 不关键盘的问题。
                        val willOpenAt = isGroup &&
                            (newValue.endsWith("@") || newValue.endsWith("＠")) &&
                            newValue.length > composer.text.length
                        if (willOpenAt) {
                            // 保留 hide；同时清焦点——只 hide 不清焦点会进入
                            // 「focused 但 IME 已关」坏状态（系统 HIDE_SAME_WINDOW_FOCUSED_WITHOUT_EDITOR），
                            // 之后点击输入框无 focus 变化就不会重新请求 IME。
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            imeController.hideIme("panel")
                        }
                        composer.onAtTextChanged(composer.text, newValue, isGroup)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp)
                        .then(
                            if (inputFocusRequester != null) {
                                Modifier.focusRequester(inputFocusRequester)
                            } else {
                                Modifier
                            },
                        )
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            onInputFocused()
                            imeController.onInputFocusGained()
                        } else {
                            imeController.onInputFocusLost()
                        }
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colorScheme.onSurface),
                    onTextLayout = { lineCount = it.lineCount },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submit() }),
                    maxLines = 4,
                    cursorBrush = SolidColor(colorScheme.primary),
                    decorationBox = { innerTextField ->
                        if (composer.text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.chat_input_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    },
                )
                IconButton(
                    onClick = onEmojiClick,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEmotions,
                        contentDescription = stringResource(
                            if (emojiOpen) R.string.chat_input_close else R.string.chat_emoji,
                        ),
                        tint = if (emojiOpen) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        // 右侧操作位固定占位（空态加号菜单 / 附件面板关闭 / 有文本发送），
        // 保证输入框宽度和输入栏高度不随文本变化。
        when {
            attachOpen -> IconButton(
                onClick = onAttachClick,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.chat_input_close),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            (composer.text.isEmpty() && composer.pendingImages.isEmpty()) || composer.voiceMode -> IconButton(
                onClick = onAttachClick,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.chat_more_actions),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
            else -> FilledIconButton(
                onClick = submit,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.chat_send),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatRecordBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val navigator = LocalNavigator.current
    // 共用点击逻辑：读取当前页 parent/root、打日志并构造 Route（聊天页 parent/root=0）。
    val onRecordClick = onChatRecordBubbleClick(message) { route -> navigator.push(route) }
    val count = message.chatRecordCount.coerceAtLeast(message.chatRecordSummary.size)
    Surface(
        shape = chatBubbleShape(position, message.isMe),
        color = container,
        contentColor = content,
        modifier = Modifier
            .widthIn(max = 252.dp)
            .clickable(onClick = onRecordClick),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = message.chatRecordTitle.ifBlank { stringResource(R.string.chat_record_title) },
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            message.chatRecordSummary.take(4).forEach { line ->
                Spacer(Modifier.height(2.dp))
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = stringResource(R.string.chat_record_view, count),
                style = MaterialTheme.typography.labelSmall,
                color = content.copy(alpha = 0.6f),
                maxLines = 1,
            )
        }
    }
}

/**
 * 位置卡片气泡（与宿主原生一致）：白底卡片，上面是地点名 + 地址，下面是地图缩略图，
 * 整卡点击打开宿主原生地图页。缩略图来自宿主 QQMapActivity 的截图缓存，没有缓存时只显示文字。
 */
@Composable
private fun LocationCardBubbleMaterial(message: ChatMessage) {
    val colorScheme = MaterialTheme.colorScheme
    val coords = message.content.substringAfter('\u0000', "")
    val previewBitmap = rememberLocalImage(message.arkPreviewPath, maxDimension = 720)
    Surface(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .then(
                if (coords.isBlank()) {
                    Modifier
                } else {
                    Modifier.clickable {
                        runCatching {
                            io.github.haperwu.modernqq.xposed.QqBridge.openNativeLocationView(
                                coords,
                                name = message.arkTitle,
                                address = message.arkDesc,
                            )
                        }
                    }
                },
            ),
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surface,
        contentColor = colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = message.arkTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (message.arkDesc.isNotBlank()) {
                    Text(
                        text = message.arkDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = message.arkTitle.ifBlank { null },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                )
            }
        }
    }
}

/**
 * 「推荐联系人 / 名片」气泡（M3E）。
 *
 * 结构：圆形头像 + 姓名（一行省略）+ 副标题（名片标签或「个人名片」）+ 右侧箭头。
 * 点击优先进我们自己的资料页（只有 uin 也能查，`loadUserProfile` 内部会 uidByUin）；
 * uin 解析不出来时退回 arkJumpUrl，再不行给明确 Toast。
 */
/**
 * 「群名片」气泡（M3E）：群图标 + 群名 + 「群名片」，点击打开该群的会话。
 */
@Composable
private fun GroupCardBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
) {
    val navigator = LocalNavigator.current
    val groupUin = message.groupCardUin
    val name = message.arkTitle.ifBlank { "群名片 $groupUin" }
    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .clickable {
                // 群名片的 jumpUrl 指向「加群/群资料」页，交给宿主解析（我们拼不出其中的 authSig）；
                // 宿主不可用（独立 App）时才退回本地会话。
                // 点群名片 = 打开宿主「群资料页」，而不是进会话。
                // 用名片自带的 jumpUrl 交给 QQ 的 JumpActivity 解析（我们自己拼不出来其中的 authSig）；
                // 没有宿主（独立 App）时退回本地会话。
                val jump = message.arkJumpUrl
                val opened = jump.isNotBlank() &&
                    AppDataSources.hostPageSource?.openArkJumpUrl(jump) == true
                if (!opened) {
                    navigator.push(Route.ChatDetail(chatId = "tim_2_$groupUin"))
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(content.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "群", style = MaterialTheme.typography.bodyMedium, color = content)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "群名片",
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.75f),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = content.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ContactCardBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val uin = message.contactCardUin
    val fallbackName = stringResource(R.string.chat_contact_card_subtitle)
    val name = message.arkTitle.ifBlank { message.arkSource }.ifBlank {
        if (uin != 0L) uin.toString() else fallbackName
    }
    val subtitle = message.arkTag.ifBlank { fallbackName }
    val failedText = stringResource(R.string.chat_contact_card_open_failed)
    var avatarPath by remember(message.arkJumpUrl, uin) { mutableStateOf<String?>(null) }
    LaunchedEffect(uin, name) {
        if (uin == 0L) return@LaunchedEffect
        avatarPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                AppDataSources.contactSource?.avatarPathForUin(uin.toString())
            }.getOrNull()
        }
    }
    Surface(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clickable {
                when {
                    uin != 0L -> navigator.push(
                        Route.ContactDetail(
                            contactId = "",
                            chatId = message.chatId,
                            uid = "",
                            uin = uin.toString(),
                        ),
                    )
                    message.arkJumpUrl.isNotBlank() ->
                        openArkCard(context, message.arkJumpUrl, candidateUrls = message.arkCandidateUrls)
                    else -> android.widget.Toast
                        .makeText(context, failedText, android.widget.Toast.LENGTH_SHORT)
                        .show()
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChatAvatar(
                name = name,
                seed = (uin xor (uin ushr 32)).toInt() and 0x7fffffff,
                size = 44.dp,
                avatarPath = avatarPath,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = content.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * ARK 卡片气泡（小程序 / 结构化消息 / 分享卡片）：
 * 预览图 + 来源/标签行 + 标题 + 描述 + 页脚（prompt + 箭头）；点击跳转 arkJumpUrl。
 * 所有 ARK 字段都为空时退回普通文本气泡。
 */
@Composable
private fun ArkCardBubbleMaterial(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    // 群名片：标题是群名、副标题固定「群名片」，头像用群图标（个人名片才有真实头像）。
    if (message.isGroupCard) {
        GroupCardBubbleMaterial(message = message, container = container, content = content)
        return
    }
    if (message.arkApp == "com.tencent.map") {
        LocationCardBubbleMaterial(message)
        return
    }
    // 「推荐联系人 / 名片」：QQ 的名片是 structmsg Ark，单独画成头像+姓名+副标题的卡片，
    // 点击进我们自己的资料页（而不是把 mqqapi:// 交给宿主 JumpActivity）。
    if (message.isContactCard) {
        ContactCardBubbleMaterial(message, container, content, position)
        return
    }
    val hasCardContent = message.arkSource.isNotBlank() ||
        message.arkTitle.isNotBlank() ||
        message.arkDesc.isNotBlank() ||
        message.arkTag.isNotBlank() ||
        message.arkPrompt.isNotBlank() ||
        message.arkJumpUrl.isNotBlank() ||
        !message.arkPreviewPath.isNullOrBlank()
    if (!hasCardContent) {
        TextBubbleMaterial(message, container, content, position)
        return
    }
    val isFeedTofu = message.arkApp == "com.tencent.qzone.tofu"
    val previewBitmap = rememberLocalImage(message.arkPreviewPath, maxDimension = 720)
    val jumpUrl = message.arkJumpUrl
    val clickable = message.arkGroupNotice || jumpUrl.isNotBlank() || message.arkCandidateUrls.isNotEmpty()
    Surface(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .then(
                if (clickable) {
                    Modifier.clickable {
                        if (message.arkGroupNotice) {
                            // 群公告 ARK 卡片：进入本群群公告页，不按外部链接打开。
                            onArkGroupNoticeClick(message)
                        } else if (isFeedTofu &&
                            openTofuFeedCard(context, jumpUrl, message.arkCandidateUrls)
                        ) {
                            // QQ 空间动态豆腐块：已按原生 QZoneFeedResponder 路由打开。
                        } else if (jumpUrl.isNotBlank() && message.arkApp == "com.tencent.miniapp.lua" &&
                            ExternalLink.openInQq(context, jumpUrl)
                        ) {
                            // 微信互通小程序（lua）：交给完整版 QQ 打开（本机装了 QQ 时用它的 runtime 拉起）。
                        } else {
                            openArkCard(context, jumpUrl, forceExternal = message.arkApp == "com.tencent.miniapp.lua", candidateUrls = message.arkCandidateUrls)
                        }
                    }
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(16.dp),
        // 与普通气泡同色：自己=primary/onPrimary，别人=surfaceContainerHighest/onSurface。
        color = container,
        contentColor = content,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 预览图（有本地缓存才显示，不占位空白）
            if (!isFeedTofu && previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = message.arkTitle.ifBlank { null },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // 来源 + 右上角标签（QQ空间动态卡片按原生样式不显示来源行）
                if (!isFeedTofu && (message.arkSource.isNotBlank() || message.arkTag.isNotBlank())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = message.arkSource,
                            style = MaterialTheme.typography.labelMedium,
                            color = content.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (message.arkTag.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = message.arkTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = content.copy(alpha = 0.9f),
                                maxLines = 1,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(content.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                if (message.arkTitle.isNotBlank()) {
                    Text(
                        text = message.arkTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (message.arkDesc.isNotBlank()) {
                    Text(
                        text = message.arkDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = content.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                // QQ空间动态卡片：正文下方展示封面大图（与原生卡片一致），不显示页脚
                if (isFeedTofu && previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = message.arkTitle.ifBlank { null },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
                // 页脚：prompt（与 source 重复时用 source/app 短名）+ 箭头
                val footer = if (isFeedTofu) "" else when {
                    message.arkPrompt.isNotBlank() &&
                        message.arkPrompt != message.arkSource -> message.arkPrompt
                    message.arkSource.isNotBlank() -> message.arkSource
                    else -> message.arkApp
                }
                if (footer.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = footer,
                            style = MaterialTheme.typography.labelSmall,
                            color = content.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = content.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 视频气泡点击统一分支（M3E / Miuix 共用）：
 * 直接进入当前会话的图片/视频混合查看器并定位到该视频页（与从图片滑到视频同一套 Pager，
 * 支持左右滑动切换上一张/下一张图片或视频；点视频页播放按钮再进 [Route.ChatVideo] 播放）：
 * 1) 本地 videoPath 是可读文件 → 携带本地视频路径进入；
 * 2) 无本地文件但 msgId/elementId 可查询内核 → 进查看器，播放时由 videoPlayUrl 拉在线 URL；
 * 3) 两者都没有 → Toast「视频暂无法播放」。
 */
internal fun openVideoMessage(
    context: Context,
    message: ChatMessage,
    thumbnailPath: String,
    onOpenMedia: (Route.ChatImage) -> Unit,
) {
    val localPath = message.videoPath
    val localPlayable = !localPath.isNullOrBlank() &&
        runCatching { File(localPath).isFile }.getOrDefault(false)
    // 记录页消息用 chatRecordMsgId 查内核；聊天页普通视频退回 msgId。
    val queryMsgId = message.chatRecordMsgId.takeIf { it != 0L } ?: message.msgId
    fun openGallery(videoPath: String) {
        onOpenMedia(
            Route.ChatImage(
                imagePath = thumbnailPath,
                chatId = message.chatId,
                msgId = queryMsgId,
                elementId = message.elementId,
                isVideo = true,
                videoPath = videoPath,
                videoWidth = message.imageWidth,
                videoHeight = message.imageHeight,
            ),
        )
    }
    when {
        localPlayable -> openGallery(localPath.orEmpty())
        queryMsgId != 0L && message.elementId != 0L -> openGallery("")
        else -> Toast.makeText(
            context,
            R.string.chat_video_cannot_play,
            Toast.LENGTH_SHORT,
        ).show()
    }
}

@Composable
private fun VideoBubbleMaterial(message: ChatMessage, position: ChatBubblePosition) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    // 视频宽高由 bridge 放在 imageWidth/imageHeight 上；无元数据时退回 16:9。
    val width = message.imageWidth
    val height = message.imageHeight
    val ratio = when {
        width > 0 && height > 0 -> width.toFloat() / height
        else -> 16f / 9f
    }.coerceIn(0.6f, 2.4f)
    val hasMetadata = message.videoSeconds > 0 ||
        width > 0 ||
        height > 0 ||
        message.fileSize.isNotBlank()
    // 缩略图兜底：videoThumbPath 缺失时从本地 videoPath 抽首帧（异步、缓存）。
    val thumbPath = rememberVideoThumbnailPath(message)
    val bitmap = rememberLocalImage(thumbPath, maxDimension = 512)
    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val placeholderContent = MaterialTheme.colorScheme.onSurfaceVariant
    // 点击统一走共享分支：进入可左右滑动的图片/视频混合查看器并定位到该视频页。
    val onVideoClick: () -> Unit = {
        openVideoMessage(
            context = context,
            message = message,
            thumbnailPath = thumbPath.orEmpty(),
        ) { route -> navigator.push(route) }
    }
    Box(
        modifier = Modifier
            .width(if (hasMetadata) 220.dp else 120.dp)
            .height(
                if (hasMetadata) {
                    (220f / ratio).dp.coerceAtMost(300.dp)
                } else {
                    80.dp
                },
            )
            .clip(chatBubbleShape(position, message.isMe))
            .background(if (bitmap != null) Color.Black else placeholderColor)
            .clickable(onClick = onVideoClick),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.chat_video_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // 播放图标：有缩略图时叠在图上（黑底白图标），无缩略图时作为占位主体。
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(if (hasMetadata) 46.dp else 32.dp)
                    .clip(CircleShape)
                    .background(
                        if (bitmap != null) {
                            Color.Black.copy(alpha = 0.45f)
                        } else {
                            placeholderContent.copy(alpha = 0.16f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.chat_video_title),
                    tint = if (bitmap != null) Color.White else placeholderContent,
                    modifier = Modifier.size(if (hasMetadata) 28.dp else 20.dp),
                )
            }
            if (!hasMetadata) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.chat_video_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = placeholderContent,
                )
            }
        }
        if (message.videoSeconds > 0) {
            Text(
                text = formatVideoDuration(message.videoSeconds),
                style = MaterialTheme.typography.labelSmall,
                color = if (bitmap != null) Color.White else placeholderContent,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
            )
        }
        if (bitmap == null && hasMetadata && message.fileSize.isNotBlank()) {
            Text(
                text = message.fileSize,
                style = MaterialTheme.typography.labelSmall,
                color = placeholderContent,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            )
        }
    }
}

/** 引用预览（气泡上方）。 */
@Composable
private fun ReplyQuoteMaterial(message: ChatMessage, onClick: () -> Unit = {}) {
    val colorScheme = MaterialTheme.colorScheme
    val name = message.replyToName.ifBlank { "对方" }
    val content = message.replyToContent.ifBlank { "[消息]" }
    Row(
        modifier = Modifier
            .widthIn(max = 284.dp)
            .padding(bottom = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .background(colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .heightIn(min = 28.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(colorScheme.primary),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = "回复 $name",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 输入栏上方的「正在回复」条。 */
@Composable
private fun ReplyComposerBarMaterial(target: ChatMessage, onClear: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceContainerHigh)
            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "回复 ${target.senderName}",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = target.content.ifBlank { "[消息]" },
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onClear) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 长按菜单动作处理：复制/引用/删除/转发/+1 由页面实现，未识别动作保留兜底提示。 */
private fun handleMessageMenuActionMaterial(
    context: android.content.Context,
    action: MessageMenuAction,
    message: ChatMessage,
    onReply: (ChatMessage) -> Unit,
    onDelete: (ChatMessage) -> Unit,
    onRecall: (ChatMessage) -> Unit = {},
    onMultiSelect: (ChatMessage) -> Unit = {},
    onForward: (ChatMessage) -> Unit = {},
    onPlusOne: (ChatMessage) -> Unit = {},
) {
    when (action) {
        MessageMenuAction.COPY -> {
            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager
            clipboard.setPrimaryClip(
                android.content.ClipData.newPlainText("ModernQQ", message.content),
            )
            android.widget.Toast.makeText(context, "已复制", android.widget.Toast.LENGTH_SHORT).show()
        }
        MessageMenuAction.REPLY -> onReply(message)
        MessageMenuAction.RECALL -> onRecall(message)
        MessageMenuAction.DELETE -> onDelete(message)
        MessageMenuAction.MULTI_SELECT -> onMultiSelect(message)
        MessageMenuAction.FORWARD -> onForward(message)
        MessageMenuAction.PLUS_ONE -> onPlusOne(message)
        // at对方在 LocalMessageMenuAction provider 中单独处理（需聚焦输入框 + 弹键盘）。
        MessageMenuAction.AT_SENDER -> Unit
        MessageMenuAction.ADD_TO_FAVORITE -> Unit
    }
}


/** 首次打开聊天且无缓存时的轻量骨架预览：转场期间避免列表空白。 */
@Composable
private fun ChatPreviewSkeletonMaterial(isMe: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .width(if (isMe) 200.dp else 240.dp)
                .height(if (isMe) 40.dp else 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
    }
}

/** 聊天页右下角浮动按钮层：向上箭头（@我 + 事件消息，逐条向更早跳）/ 回到最底部。 */
@Composable
private fun ChatFloatingActionsMaterial(
    bottomButtonVisible: Boolean,
    jumpVisible: Boolean,
    newMessageCount: Int = 0,
    bottomOffsetPx: Int,
    keyboardBottomInset: State<Dp>,
    onJumpEvent: () -> Unit,
    onBackToBottom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val margin = 16.dp
    val fabSize = 40.dp
    val gap = 16.dp
    val density = LocalDensity.current
    val marginPx = with(density) { margin.roundToPx() }
    val navBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 回到底部按钮出现时，向上箭头平滑上移一个「FAB + 间距」，而不是整列布局瞬移。
    val jumpOffset by animateDpAsState(
        targetValue = if (bottomButtonVisible) -(fabSize + gap) else 0.dp,
        // M3E 的空间弹性曲线（与左滑引用气泡同一套 MotionScheme）。
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "jumpFabOffset",
    )
    Box(
        modifier = modifier
            .padding(end = margin)
            .offset {
                // 底部 inset 取「导航栏高度 / 键盘高度」的较大值，保证按钮到输入框上边缘
                // 与到屏幕右侧的间距一致（16dp）。
                val bottomInset = maxOf(keyboardBottomInset.value, navBottomDp)
                IntOffset(0, -(bottomOffsetPx + bottomInset.roundToPx() + marginPx))
            }
            // 固定预留两个 FAB 的高度：显隐只改变透明度/位置，不触发整列布局跳动。
            .size(width = fabSize, height = fabSize * 2 + gap),
        contentAlignment = Alignment.BottomEnd,
    ) {
        AnimatedVisibility(
            visible = bottomButtonVisible,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
        ) {
            Box {
                SmallFloatingActionButton(onClick = onBackToBottom, shape = CircleShape) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.chat_back_to_bottom),
                    )
                }
                if (newMessageCount > 0) {
                    Badge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp),
                    ) {
                        Text(
                            text = if (newMessageCount > 99) "99+" else newMessageCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = jumpVisible,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(y = jumpOffset),
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
        ) {
            SmallFloatingActionButton(onClick = onJumpEvent, shape = CircleShape) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.chat_jump_to_event),
                )
            }
        }
    }
}

@Composable
private fun SenderRoleBadgeMaterial(role: GroupMemberRole) {
    val owner = role == GroupMemberRole.OWNER
    // 参考 QQ 原生徽标：群主金黄 #FFC62E、管理员青绿 #4FD6C8，均白字
    val container = if (owner) Color(0xFFFFC62E) else Color(0xFF4FD6C8)
    val content = Color.White
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(5.dp),
    ) {
        Text(
            text = stringResource(if (owner) R.string.chat_role_owner else R.string.chat_role_admin),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
        )
    }
}
