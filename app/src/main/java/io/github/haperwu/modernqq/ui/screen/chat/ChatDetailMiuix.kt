package io.github.haperwu.modernqq.ui.screen.chat
import io.github.haperwu.modernqq.ui.component.miuix.glass.GlassMenuEntry
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor

import kotlin.math.roundToInt

import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.DisposableEffect
import io.github.haperwu.modernqq.ui.component.rememberCachedLocalImage
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.State
import android.util.Log
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.foundation.layout.offset
import java.io.File

import io.github.haperwu.modernqq.ui.component.AnimatedOrStaticImage
import io.github.haperwu.modernqq.ui.component.rememberLocalImage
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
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
import io.github.haperwu.modernqq.ui.theme.LocalShowTopAppBar
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalConfiguration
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.text.TextStyle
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
import io.github.haperwu.modernqq.ui.component.FileDownloadProgressBar
import io.github.haperwu.modernqq.ui.component.MiuixProgressBar
import io.github.haperwu.modernqq.ui.component.DraggableMiuixProgressBar
import io.github.haperwu.modernqq.ui.component.VoicePlaybackController
import io.github.haperwu.modernqq.ui.theme.LocalEnableBlur
import io.github.haperwu.modernqq.ui.component.miuix.glass.LocalPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.glass.GlassMenuHost
import io.github.haperwu.modernqq.ui.component.miuix.glass.GlassMenuState
import io.github.haperwu.modernqq.ui.component.miuix.glass.LocalGlassMenu
import io.github.haperwu.modernqq.ui.component.miuix.glass.rememberPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopAppBar
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopBarIconButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.AddCircle
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.ChevronForward
import top.yukonga.miuix.kmp.icon.extended.Close
import top.yukonga.miuix.kmp.icon.extended.Download
import top.yukonga.miuix.kmp.icon.extended.File
import top.yukonga.miuix.kmp.icon.extended.Image
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.icon.extended.Mic
import top.yukonga.miuix.kmp.icon.extended.More
import top.yukonga.miuix.kmp.icon.extended.Phone
import top.yukonga.miuix.kmp.icon.extended.Pause
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.icon.extended.Promotions
import top.yukonga.miuix.kmp.icon.extended.Send
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 聊天详情页（Miuix 风格）。
 *
 * 与 Material 版本结构一致：Miuix Scaffold + HyperTopAppBar（玻璃顶栏，标题 + 副标题），
 * 底部锚定的反向消息列表（时间分隔 / 系统消息 / 六种气泡，分组圆角与 Material 版一致），
 * 输入栏 + 上方表情面板 / 下方附件面板（加号面板不加额外背景容器）；输入法弹出时整体上移。
 */
@Composable
@Suppress("UNUSED_PARAMETER")
internal fun ChatDetailMiuix(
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
    val enableBlur = LocalEnableBlur.current
    // Phase 2b：页面级 Glass 采样 backdrop（关闭模糊/无 runtime shader 时为 null → 纯色回退）。
    val backdrop = rememberPageBackdrop(enableBlur)
    // 页面内容层长按菜单宿主状态：host 在 NavDisplay 子树内，返回手势优先关菜单。
    val glassMenu = remember { GlassMenuState() }
    // 聊天页顶栏始终是钉住的小标题（不展开大标题），scrollBehavior 只用于玻璃栏的滚动态样式。
    val scrollBehavior = MiuixScrollBehavior()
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
    val backToBottomSpring = folmeSpring<Float>(damping = 1f, response = 0.35f)
    val autoFollow = rememberChatAutoFollow(
        chatId = chat.id,
        listState = listState,
        messages = messages,
        isChatPageTop = isChatPageTop,
        followSpec = folmeSpring<Float>(damping = 1f, response = 0.35f),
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
        label = "dockShiftMiuix",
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
    // @ 成员选择底部 Sheet：自带 overlay，不占聊天页布局。
    LaunchedEffect(atSheetVisible) {
        // 面板打开且成员为空：按需强制加载群成员（带 loading 态，避免空列表）。
        if (atSheetVisible && atMembers.isEmpty() && !atMembersLoading) {
            onAtMembersRequested()
        }
    }
    ChatAtSheetMiuix(
        visible = atSheetVisible,
        members = atMembers,
        onDismiss = onAtDismiss,
        onConfirm = onAtConfirm,
        loading = atMembersLoading,
        failed = atMembersFailed,
        onRetry = onAtMembersRequested,
    )

    // 气泡/表情/附件长按菜单：LocalGlassMenu 下发给页面内触发方；host 放在页面 Box 末尾，
    // 位于 NavDisplay 内容层（返回处理器注册在页面处理器之后 → 返回先关菜单再退出页面）。
    CompositionLocalProvider(LocalGlassMenu provides glassMenu) {
    Box(modifier = Modifier.fillMaxSize()) {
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
            handleMessageMenuAction(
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
    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
    Scaffold(
        topBar = {
            // 聊天页与 M3E 对齐：顶栏始终是钉住的小标题（expandable = false），
            // 不存在「大标题展开到下方」的形态，也不随消息列表滚动展开/收起。
            if (selectionMode) {
                // 多选态：标题「已选 N 条」+ 退出多选 + 转发（交互/计数/全选语义保持不变）。
                HyperTopAppBar(
                    title = "已选 ${selectedMessageIds.size} 条",
                    scrollBehavior = scrollBehavior,
                    backdrop = backdrop,
                    expandable = false,
                    isContentScrolled = listState.canScrollBackward,
                    navigationIcon = {
                        HyperTopBarIconButton(
                            onClick = onExitSelection,
                            contentDescription = "退出多选",
                            icon = MiuixIcons.Close,
                        )
                    },
                    actions = {
                        var forwardMenuVisible by remember { mutableStateOf(false) }
                        val forwardAnchor = rememberGlassPopupAnchor()
                        Box {
                            // 中心点 1dp 锚点：菜单从「转发」按钮中心展开/收缩。
                            Box(
                                modifier = Modifier
                                    .align(androidx.compose.ui.Alignment.Center)
                                    .size(1.dp)
                                    .glassPopupAnchor(
                                        anchor = forwardAnchor,
                                        cornerRadius = 24.dp,
                                        floating = true,
                                    ),
                            )
                            TextButton(
                                text = "转发",
                                onClick = {
                                    if (selectedMessageIds.isNotEmpty()) {
                                        forwardMenuVisible = true
                                    }
                                },
                                enabled = selectedMessageIds.isNotEmpty(),
                            )
                            if (forwardMenuVisible) {
                                ForwardMenuMiuix(
                                    anchor = forwardAnchor,
                                    onDismiss = { forwardMenuVisible = false },
                                    onSelect = { merged ->
                                        forwardMenuVisible = false
                                        onForwardSelected(merged)
                                    },
                                )
                            }
                        }
                    },
                )
            } else {
                // 顶栏实际几何测量：顶栏高度随 Glass/Original 模式变化，头像 overlay 不能写死 64dp。
                var topBarTopRoot by remember { mutableFloatStateOf(0f) }
                var topBarLeftRoot by remember { mutableFloatStateOf(0f) }
                var backButtonTopRoot by remember { mutableFloatStateOf(0f) }
                var backButtonLeftRoot by remember { mutableFloatStateOf(0f) }
                var backButtonRightRoot by remember { mutableFloatStateOf(0f) }
                var backButtonHeightPx by remember { mutableFloatStateOf(0f) }
                var actionsLeftRoot by remember { mutableFloatStateOf(0f) }
                Box(
                    modifier = Modifier.onGloballyPositioned { coords ->
                        topBarTopRoot = coords.positionInRoot().y
                        topBarLeftRoot = coords.positionInRoot().x
                    },
                ) {
                    HyperTopAppBar(
                        // 头像开启时标题由下方 overlay 绘制（标题仍居中、头像贴在标题左侧）；
                        // 关闭时保持 Miuix 原生标题渲染。
                        title = if (showTopBarAvatar) "" else chat.name,
                        subtitle = if (showTopBarAvatar) "" else chatSubtitle(chat).orEmpty(),
                        scrollBehavior = scrollBehavior,
                        backdrop = backdrop,
                        expandable = false,
                        isContentScrolled = listState.canScrollBackward,
                        navigationIcon = {
                            Box(
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    backButtonTopRoot = coords.positionInRoot().y
                                    backButtonLeftRoot = coords.positionInRoot().x
                                    backButtonRightRoot = coords.positionInRoot().x + coords.size.width
                                    backButtonHeightPx = coords.size.height.toFloat()
                                },
                            ) {
                                HyperTopBarIconButton(
                                    onClick = onBack,
                                    contentDescription = stringResource(R.string.chat_detail_back),
                                    icon = MiuixIcons.Back,
                                )
                            }
                        },
                        actions = {
                            Box(
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    actionsLeftRoot = coords.positionInRoot().x
                                },
                            ) {
                                HyperTopBarIconButton(
                                    onClick = onOpenInfo,
                                    contentDescription = stringResource(R.string.chat_more_actions),
                                    icon = MiuixIcons.More,
                                )
                            }
                        },
                    )
                    if (showTopBarAvatar && LocalShowTopAppBar.current) {
                        ChatTopBarTitleWithAvatarMiuix(
                            chat = chat,
                            subtitle = chatSubtitle(chat).orEmpty(),
                            topBarTopRoot = topBarTopRoot,
                            topBarLeftRoot = topBarLeftRoot,
                            backButtonLeftRoot = backButtonLeftRoot,
                            backButtonRightRoot = backButtonRightRoot,
                            backButtonTopRoot = backButtonTopRoot,
                            backButtonHeightPx = backButtonHeightPx,
                            actionsLeftRoot = actionsLeftRoot,
                            // matchParentSize：只按顶栏 Box 的实际高度测量，不能 fillMaxSize
                            // 把 Scaffold topBar 高度撑成整屏（否则 innerPadding.top 巨大，
                            // 消息列表顶部出现整屏空白，加载更早消息后只看到最底部几条）。
                            modifier = Modifier.matchParentSize(),
                        )
                    }
                }
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        // 内容容器只保留 start/end/bottom inset：top 交给消息列表 contentPadding，
        // 让列表视口延伸到 Glass 顶栏下方——否则内容永远被压在栏下，玻璃只能采到 surface 色。
        val contentStartPadding = innerPadding.calculateStartPadding(layoutDirection)
        val contentEndPadding = innerPadding.calculateEndPadding(layoutDirection)
        val contentBottomPadding = innerPadding.calculateBottomPadding()
        val contentTopPadding = innerPadding.calculateTopPadding()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                // 采样层要早于 inset/padding：记录不透明底 + 页面内容（不含玻璃顶栏自身；
                // 输入栏/面板是普通不透明内容，保留在采样层里，玻璃菜单叠加时几何位置才正确）。
                .then(
                    if (backdrop != null) {
                        Modifier
                            .layerBackdrop(backdrop)
                            .background(colorScheme.surface)
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    // 只吃 start/end/bottom inset；top 由消息列表 contentPadding 承担（内容可滚到顶栏下方）。
                    .padding(
                        start = contentStartPadding,
                        end = contentEndPadding,
                        bottom = contentBottomPadding,
                    )
                    // 键盘收起时保留导航栏 padding；键盘弹出由 offset 整体上移（placement 阶段读取，不重组/不重测）。
                    .padding(bottom = navigationBarBottom)
                    .offset {
                        if (dockShift > 0.dp) IntOffset(0, -dockShift.roundToPx()) else IntOffset.Zero
                    },
            ) {
                // 下拉加载更早消息：Miuix 的 PullToRefresh（与消息列表页/KSU 超级用户列表一致的样式）。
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
                val loadOlderTexts = listOf(
                    stringResource(R.string.chat_load_older_pulling),
                    stringResource(R.string.chat_load_older_release),
                    stringResource(R.string.chat_load_older_loading),
                    stringResource(R.string.chat_load_older_complete),
                )
                Box(modifier = Modifier.weight(1f)) {
                    PullToRefresh(
                        isRefreshing = isLoadingOlder,
                        pullToRefreshState = pullToRefreshState,
                        onRefresh = {
                            if (!latestLoadingForRefresh.value) {
                                pendingOlderAnchorId =
                                    listState.layoutInfo.visibleItemsInfo.firstOrNull()?.key as? String
                                pendingOlderOffset = listState.firstVisibleItemScrollOffset
                                pendingOlderCount = latestMessagesForRefresh.value.size
                                onLoadOlder()
                            }
                        },
                        refreshTexts = loadOlderTexts,
                        // 下拉指示器放到顶栏下方（内容可穿过顶栏滚动）。
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = contentTopPadding + 10.dp,
                            bottom = 10.dp,
                        ),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                        .scrollEndHaptic(),
                            // 首帧消息不被顶栏遮住；滚动时消息从顶栏下方穿过（玻璃顶栏可采样到内容）。
                            contentPadding = PaddingValues(
                                start = 12.dp,
                                end = 12.dp,
                                top = contentTopPadding + 10.dp,
                                bottom = 10.dp,
                            ),
                            overscrollEffect = null,
                        ) {
                            if (groupedMessages.isEmpty() && !initialMessagesLoaded) {
                                items(count = 3, key = { "chat_preview_skeleton_$it" }) { index ->
                                    ChatPreviewSkeletonMiuix(isMe = index % 2 == 1)
                                }
                            }
                            items(groupedMessages, key = { it.message.id }, contentType = { it.message.type }) { item ->
                                SwipeToReplyRow(
                                    messageId = item.message.id,
                                    onReply = { onReplyRequest(item.message) },
                                    enabled = !selectionMode,
                                ) {
                                    ChatMessageItemMiuix(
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
                }
                AnimatedReplyBar(target = replyTarget) { target ->
                    ReplyComposerBarMiuix(target = target, onClear = onClearReply)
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
                ChatInputBarMiuix(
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
            ChatEmojiPanelMiuix(
                composer = composer,
                onSendCustomEmoji = onSendCustomEmoji,
                onSendStickerPackEmoji = onSendStickerPackEmoji,
                // 与点击 Unicode emoji 一致：表情文字插入输入框，发送时按普通文本发出。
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
                ChatAttachPanelMiuix(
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
            ChatHalfAlbumPanelMiuix(
                maxCount = 9, // 与 MAX_PICK_IMAGES 一致
                onClose = composer::closePanels,
                onSendPhotos = onSendHalfAlbumPhotos,
                onEditPhoto = onEditHalfAlbumPhoto,
            )
        }
        // 表情/附件面板展开时补齐系统导航栏区域底色（面板本身停在导航栏 inset 之上）。
        if (composer.panel != ChatPanel.None) {
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            if (navBottom > 0.dp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(navBottom)
                        .background(colorScheme.surface),
                )
            }
        }
        ChatFloatingActionsMiuix(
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
        }
    }
    }
    }
    // 按住说话录音浮层：覆盖页面内容（位于长按菜单宿主之下，不抢指针手势）。
    VoiceRecordOverlay(visible = voiceOverlayVisible, zone = voiceZone)
    // 长按菜单宿主：页面内容层最后渲染（不被顶栏/输入栏裁剪，返回优先级在页面处理器之后）。
    GlassMenuHost(glassMenu)
    }
    }
}

@Composable
internal fun ChatMessageItemMiuix(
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
            TimeSeparatorMiuix(separator)
        }
        if (message.type == ChatMessageType.SYSTEM) {
            // 系统灰条也挂长按菜单宿主：当前只配置「复制」文本动作，避免长按无反应。
            BubbleActionMenuHost(message = message) {
                SystemMessageMiuix(
                    text = message.content,
                    raw = message.systemRaw,
                    unknown = message.systemUnknown,
                    plain = message.systemPlain,
                    onReedit = recallReeditText?.let { text -> onRecallReedit?.let { cb -> { cb(text) } } },
                )
            }
        } else {
            MessageRowMiuix(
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
private fun MessageRowMiuix(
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
            ChatAvatarSlotMiuix(
                message = message,
                group = group,
                trailing = false,
                onAvatarClick = onAvatarClick,
            )
        }
        // 多选：自己的消息 checkbox 放整行最左侧，气泡仍贴右（用 weight 占位推开）。
        if (isMe && selection?.active == true) {
            MiuixSelectionCheckbox(
                checked = message.chatRecordMsgId in selection.selectedIds,
                onToggle = { selection.onToggle(message) },
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            Spacer(Modifier.weight(1f))
        }
        Column(
            // 284dp 是气泡最大宽度；开启双击加一时额外容纳 34dp 的 +1 圆钮。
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
                        SenderRoleBadgeMiuix(senderRole)
                    }
                    senderMemberMeta?.let { GroupMemberLevelCapsuleMiuix(it) }
                    Text(
                        text = senderText,
                        fontSize = 11.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    senderMemberMeta?.let { GroupMemberHonorIconsMiuix(it, iconSize = 14.dp) }
                    // 机器人：昵称后机器头像标（与 M3E 同款位置；Miuix 用 compose Image + vector painter）
                    if (message.isRobot) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.graphics.vector.rememberVectorPainter(
                                androidx.compose.material.icons.Icons.Rounded.SmartToy,
                            ),
                            contentDescription = stringResource(R.string.robot_badge),
                            modifier = Modifier.size(14.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(colorScheme.primary),
                        )
                    }
                }
            }
            if (message.hasReply || message.replyToContent.isNotBlank() || message.replyToName.isNotBlank()) {
                ReplyQuoteMiuix(message, onClick = { onReplyQuoteClick(message) })
            }
            val bubbleContentMiuix: @Composable () -> Unit = {
                if (selectionActive) {
                    ChatBubbleMiuix(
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
                        ChatBubbleMiuix(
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
                        SendFailedBadgeMiuix(onClick = onRetryFailed)
                    } else {
                        PlusOneCircleMiuix(plusOne = plusOne, onClick = { onPlusOne(message) })
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.widthIn(max = 284.dp)) { bubbleContentMiuix() }
                }
            } else if (!isMe && showPlusOne && !selectionActive) {
                // 对方气泡 +1 在右。
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.widthIn(max = 284.dp)) { bubbleContentMiuix() }
                    Spacer(Modifier.width(8.dp))
                    PlusOneCircleMiuix(plusOne = plusOne, onClick = { onPlusOne(message) })
                }
            } else {
                Box(modifier = Modifier.widthIn(max = 284.dp)) { bubbleContentMiuix() }
            }
            if (group.isGroupEnd) {
                // 不再显示 +1 成功后的「+1」badge（按需求移除）。
                MessageMetaMiuix(message = message)
            }
        }
        // 多选：对方的消息 checkbox 放整行最右侧，头像+气泡仍贴左。
        if (!isMe && selection?.active == true) {
            Spacer(Modifier.weight(1f))
            MiuixSelectionCheckbox(
                checked = message.chatRecordMsgId in selection.selectedIds,
                onToggle = { selection.onToggle(message) },
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        if (isMe) {
            ChatAvatarSlotMiuix(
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
private fun SendFailedBadgeMiuix(onClick: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(colorScheme.errorContainer)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        MiuixText(
            text = "!",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onErrorContainer,
        )
    }
}

/** 气泡右侧的「+1」圆钮（双击加一开关开启时显示，Miuix 官方 Surface 样式）。 */
@Composable
private fun PlusOneCircleMiuix(plusOne: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(colorScheme.primaryContainer)
            // 双击 +1 圆钮才复读（单击不触发）。
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onClick() })
            },
        contentAlignment = Alignment.Center,
    ) {
        MiuixText(
            text = "+1",
            fontSize = 11.sp,
            color = colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun MiuixSelectionCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    top.yukonga.miuix.kmp.basic.Checkbox(
        state = if (checked) {
            androidx.compose.ui.state.ToggleableState.On
        } else {
            androidx.compose.ui.state.ToggleableState.Off
        },
        onClick = onToggle,
        modifier = modifier,
    )
}

/** 头像只出现在分组最后一条；其余消息保留同宽占位，保证同组气泡左/右对齐。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatAvatarSlotMiuix(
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
private fun MessageMetaMiuix(message: ChatMessage, plusOne: Boolean = false) {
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
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
            )
        }
        if (plusOne) {
            PlusOneTagMiuix()
        }
    }
}

/**
 * 「+1」本地反馈标记：只表示本次会话里自己成功 +1 过该消息（不落库），
 * 样式小巧，贴在时间/已读旁边，不影响气泡分组布局。
 */
@Composable
private fun PlusOneTagMiuix(modifier: Modifier = Modifier) {
    Text(
        text = "+1",
        fontSize = 11.sp,
        color = colorScheme.onPrimaryContainer,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colorScheme.primaryContainer)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

@Composable
private fun ChatBubbleMiuix(
    message: ChatMessage,
    position: ChatBubblePosition,
    onFileClick: (ChatMessage) -> Unit = {},
    downloadingFileMsgId: Long = 0L,
    fileDownloadProgress: Int = -1,
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
) {
    val isMe = message.isMe
    val container = if (isMe) colorScheme.primary else colorScheme.surfaceContainerHigh
    val content = if (isMe) colorScheme.onPrimary else colorScheme.onSurface
    if (message.parts.isNotEmpty()) {
        // 多元素消息（文本+表情+图片混排）：按 parts 顺序渲染，避免只显示第一个元素丢图。
        MultiPartBubbleMiuix(message, container, content, position)
    } else when (message.type) {
        ChatMessageType.TEXT -> TextBubbleMiuix(message, container, content, position)
        ChatMessageType.IMAGE -> ImageBubbleMiuix(message, position)
        ChatMessageType.FILE -> FileBubbleMiuix(
            message = message,
            container = container,
            content = content,
            position = position,
            onClick = { onFileClick(message) },
            downloading = message.chatRecordMsgId != 0L &&
                message.chatRecordMsgId == downloadingFileMsgId,
            downloadProgress = fileDownloadProgress,
        )
        ChatMessageType.VOICE -> VoiceBubbleMiuix(message, container, content, position)
        ChatMessageType.CALL -> CallBubbleMiuix(message, container, content, position)
        ChatMessageType.SUPER_EMOJI -> SuperEmojiBubbleMiuix(message, container, content, position)
        ChatMessageType.SYS_FACE -> SystemFaceBubbleMiuix(message, container, content, position)
        ChatMessageType.RED_PACKET -> RedPacketBubbleMiuix(message, position)
        ChatMessageType.LINK -> LinkBubbleMiuix(message, container, content, position)
        ChatMessageType.CHAT_RECORD -> ChatRecordBubbleMiuix(message, container, content, position)
        ChatMessageType.VIDEO -> VideoBubbleMiuix(message, position)
        ChatMessageType.ARK -> ArkCardBubbleMiuix(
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
private fun RobotInlineKeyboardMiuix(
    rows: List<List<RobotButtonItem>>,
    busy: Boolean,
    onClick: (RobotButtonItem) -> Unit,
) {
    if (rows.isEmpty()) return
    Column(
        modifier = Modifier.padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        rows.forEach { row ->
            if (row.size == 1 || row.any { it.anchor != 0 }) {
                row.forEach { button ->
                    RobotButtonMiuix(
                        button = button,
                        enabled = !busy,
                        onClick = { onClick(button) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { button ->
                        RobotButtonMiuix(
                            button = button,
                            enabled = !busy,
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
private fun RobotButtonMiuix(
    button: RobotButtonItem,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.primary.copy(alpha = 0.10f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 7.dp),
    ) {
        Text(
            text = button.label,
            fontSize = 13.sp,
            color = colorScheme.primary,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TextBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    Box(
        modifier = Modifier
            .clip(chatBubbleShape(position, message.isMe))
            .background(container)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        // 位置消息：坐标以 \u0000 分隔藏在文本尾部，点击气泡打开宿主原生地图。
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
                        // 自己气泡背景是 primary，链接再用 primary 会看不见：改用内容色。
                        link = if (message.isMe) content else colorScheme.primary,
                        codeText = content,
                        codeBackground = colorScheme.surface,
                        codeString = Color(0xFF4E9A51),
                        codeNumber = Color(0xFF0B8A8B),
                        codeComment = colorScheme.onSurfaceVariantSummary,
                        quoteBar = colorScheme.primary.copy(alpha = 0.45f),
                        divider = content.copy(alpha = 0.25f),
                        heading = content,
                    ),
                    bodyStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 15.sp,
                        color = content,
                    ),
                    onText = { text, style, modifier ->
                        Text(text = text, style = style, modifier = modifier)
                    },
                    onButton = { label, onInvoke ->
                        // bot 内联命令：只保留蓝色可点击文字，不加浅色按钮底。
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            color = colorScheme.primary,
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
                                    .background(colorScheme.surface.copy(alpha = 0.6f)),
                            )
                        }
                    },
                )
                // 内联键盘（type 17）：按服务端 rows 分行、行内均分撑满；点击经内核 clickInlineKeyboardButton。
                RobotInlineKeyboardMiuix(rows = message.robotButtons, busy = robotButtonBusy, onClick = ::runRobotButton)
                }
            } else {
                Text(
                    // 自己气泡背景是 primary，链接再用 primary 会看不见：改用内容色 + 下划线。
                    modifier = locationClick ?: Modifier,
                    text = linkifyContent(
                        displayText,
                        if (message.isMe) content else colorScheme.primary,
                        // 自己的气泡是 primary 底，@ 用 onPrimary 之外的浅蓝才看得清。
                        mentionColor = if (message.isMe) {
                            androidx.compose.ui.graphics.Color(0xFFBBDEFB)
                        } else {
                            colorScheme.primary
                        },
                        mentionDisplays = message.atList.map { it.display },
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
                        numberColor = if (message.isMe) Color(0xFFBBDEFB) else MiuixTheme.colorScheme.primary,
                        onNumber = { value, kind -> numberAction = value to kind },
                    ),
                    fontSize = 15.sp,
                    color = content,
                )
            }
            numberAction?.let { (value, kind) ->
                NumberActionSheet(number = value, kind = kind) { numberAction = null }
            }
        }
    }
}

/** 「文字 + QQ 小黄脸」行内气泡（Miuix）：InlineTextContent 与文字同高。 */
@Composable
private fun InlinePartsBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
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
    Row(
        modifier = Modifier
            .clip(chatBubbleShape(position, message.isMe))
            .background(container)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        androidx.compose.material3.Text(
            text = annotated,
            inlineContent = inlineContent,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = content,
        )
    }
}

/**
 * 多元素消息气泡（Miuix）：外层沿用气泡形状/背景，内部按 [ChatMessage.parts] 顺序竖排。
 * 文本可点链接，图片宽 ≤200dp / 表情图约 110dp（无气泡底），无路径时显示占位。
 */
@Composable
private fun MultiPartBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val navigator = LocalNavigator.current
    val imageLabel = stringResource(R.string.chat_image_message)
    // 只有「文字 + 小黄脸」时走行内渲染：表情和文字同高。
    if (message.parts.none {
            it.kind == ChatPartKind.IMAGE && !it.isSystemFace && !it.isSuperEmoji
        }
    ) {
        InlinePartsBubbleMiuix(message, container, content, position)
        return
    }
    val secondaryContainer = colorScheme.secondaryContainer
    val tertiaryContainer = colorScheme.tertiaryContainer
    val gradient = remember(secondaryContainer, tertiaryContainer) {
        Brush.linearGradient(listOf(secondaryContainer, tertiaryContainer))
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = remember(context) { openLinkHandler(context) }
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalUriHandler provides uriHandler,
    ) {
        Column(
            modifier = Modifier
                .clip(chatBubbleShape(position, message.isMe))
                .background(container)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            message.parts.forEach { part ->
                when (part.kind) {
                    ChatPartKind.TEXT -> Text(
                        text = linkifyContent(
                            part.text,
                            if (message.isMe) content else colorScheme.primary,
                        ),
                        fontSize = 15.sp,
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
                                    imageVector = MiuixIcons.Image,
                                    contentDescription = imageLabel,
                                    tint = if (emojiPart) {
                                        colorScheme.onSurfaceVariantSummary
                                    } else {
                                        colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                                    },
                                    modifier = Modifier.size(if (emojiPart) 26.dp else 38.dp),
                                )
                                if (!emojiPart) {
                                    Text(
                                        text = part.text.ifBlank { imageLabel },
                                        fontSize = 12.sp,
                                        color = colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                colorScheme.surface.copy(alpha = 0.72f),
                                            )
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

@Composable
private fun ImageBubbleMiuix(message: ChatMessage, position: ChatBubblePosition) {
    // 收藏表情 / 表情包图片：不套图片气泡，按表情尺寸小图渲染（QQ 里的「表情」形态）。
    if (message.isEmojiImage) {
        EmojiImageBubbleMiuix(message)
        return
    }
    val navigator = LocalNavigator.current
    val secondaryContainer = colorScheme.secondaryContainer
    val tertiaryContainer = colorScheme.tertiaryContainer
    val gradient = remember(secondaryContainer, tertiaryContainer) {
        Brush.linearGradient(listOf(secondaryContainer, tertiaryContainer))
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
                imageVector = MiuixIcons.Image,
                contentDescription = stringResource(R.string.chat_image_message),
                tint = colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                modifier = Modifier.size(38.dp),
            )
            Text(
                text = message.content,
                fontSize = 12.sp,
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
            // 闪照标记：固定显示在预览缩略图右下角。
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
                    fontSize = 10.sp,
                    color = androidx.compose.ui.graphics.Color.White,
                )
            }
        }
    }
}

/** 表情图片：无气泡框、无背景，限制最大尺寸类似 QQ 的表情展示。 */
@Composable
private fun EmojiImageBubbleMiuix(message: ChatMessage) {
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
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}

@Composable
private fun FileBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
    onClick: () -> Unit = {},
    downloading: Boolean = false,
    downloadProgress: Int = -1,
) {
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
    Row(
        modifier = Modifier
            .clip(chatBubbleShape(position, message.isMe))
            .clickable(onClick = onClick)
            .background(container)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                imageVector = MiuixIcons.File,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.widthIn(max = 190.dp)) {
            Text(
                text = message.content,
                fontSize = 14.sp,
                color = content,
                maxLines = 1,
                softWrap = false,
            )
            if (message.fileSize.isNotEmpty()) {
                Text(
                    text = message.fileSize,
                    fontSize = 11.sp,
                    color = content.copy(alpha = 0.72f),
                    maxLines = 1,
                )
            }
            // 下载中显示进度条；下载结束后先补满，再弹出对勾，最后淡出收起。
            FileDownloadProgressBar(
                downloading = downloading,
                progress = downloadProgress,
                color = content,
                trackColor = content.copy(alpha = 0.24f),
                wavy = false,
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
                            MiuixIcons.Download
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

/** QQ 系统小黄脸（Miuix）：与混排一致的行内渲染。 */
@Composable
private fun SystemFaceBubbleMiuix(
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
        InlinePartsBubbleMiuix(
            message = message,
            container = container,
            content = content,
            position = position,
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

/** 超级表情（Miuix）：独立大表情，无气泡背景，有 Lottie 时自动循环播放（同原生 QQ）。 */
@Composable
private fun SuperEmojiBubbleMiuix(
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

/** 通话记录气泡：语音/视频通话图标 + QQ 原生文案（Miuix 版）。 */
@Composable
private fun CallBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    // 通话记录气泡点一下回拨（QQ 原生行为）；独立形态（无 callSource）不响应。
    val redial = LocalCallRedial.current
    Row(
        modifier = Modifier
            .clip(chatBubbleShape(position, message.isMe))
            .background(container)
            .then(if (redial != null) Modifier.clickable { redial.invoke(!message.callVideo) } else Modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
            fontSize = 15.sp,
            color = content,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VoiceBubbleMiuix(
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
    Column(
        modifier = Modifier
            .clip(chatBubbleShape(position, message.isMe))
            .clickable {
                // 宿主播放是异步的：参数/文件问题同步返回 false；播放失败走回调 Toast。
                if (!VoicePlaybackController.toggle(message) {
                        Toast.makeText(context, playFailedText, Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Toast.makeText(context, unavailableText, Toast.LENGTH_SHORT).show()
                }
            }
            .background(container)
            .widthIn(min = 160.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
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
                imageVector = if (playing) MiuixIcons.Pause else MiuixIcons.Play,
                contentDescription = stringResource(R.string.chat_voice),
                tint = content,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            // 中间常驻进度条：可拖动 seek（命中高度 24dp，Miuix 标准 4dp 直线）。
            DraggableMiuixProgressBar(
                progress = progress,
                onSeekFinished = { fraction -> VoicePlaybackController.seekTo(message, fraction) },
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp),
                color = content,
                trackColor = content.copy(alpha = 0.24f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.chat_voice_message, message.voiceSeconds),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = content,
                maxLines = 1,
            )
            Spacer(Modifier.width(6.dp))
            // 「文」：语音转文字（宿主内调内核 translatePtt2Text）。
            Text(
                text = stringResource(R.string.chat_voice_to_text),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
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
                fontSize = 12.sp,
                color = content.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 2.dp),
            )
            transcribe.error -> Text(
                text = stringResource(R.string.chat_voice_transcribe_failed),
                fontSize = 12.sp,
                color = content.copy(alpha = 0.72f),
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { transcribe.start() },
            )
            transcribe.text.isNotBlank() -> Text(
                text = transcribe.text,
                fontSize = 13.sp,
                color = content,
                modifier = Modifier
                    .widthIn(max = 240.dp)
                    .padding(top = 4.dp),
            )
        }
    }
}

/**
 * 红包气泡（Miuix）：结构与 M3E 一致（暖色卡片 + 祝福语/副标题/领取状态），
 * 有 bridge 数据时可点击打开 QQ 原生领取；无数据保持旧样式且不可点。
 */
@Composable
private fun RedPacketBubbleMiuix(message: ChatMessage, position: ChatBubblePosition) {
    val context = LocalContext.current
    val canOpen = message.canOpenRedPacket()
    val grabbed = message.isRedPacketGrabbed()
    val subtitle = message.redPacketSubtitle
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
            .background(colorScheme.primary)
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
            imageVector = MiuixIcons.Promotions,
            contentDescription = stringResource(R.string.chat_red_packet),
            tint = colorScheme.onPrimary,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = message.content.ifBlank { stringResource(R.string.chat_red_packet) },
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onPrimary,
                maxLines = 1,
                softWrap = false,
            )
            if (subtitleLine.isNotEmpty()) {
                Text(
                    text = subtitleLine,
                    fontSize = 11.sp,
                    color = colorScheme.onPrimary.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = statusText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun LinkBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    Row(
        modifier = Modifier
            .clip(chatBubbleShape(position, message.isMe))
            .background(container)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MiuixIcons.Link,
            contentDescription = stringResource(R.string.chat_link_message),
            tint = content,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.widthIn(max = 200.dp)) {
            Text(
                text = message.content,
                fontSize = 14.sp,
                color = content,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.chat_link_message),
                fontSize = 11.sp,
                color = content.copy(alpha = 0.72f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TimeSeparatorMiuix(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colorScheme.surfaceContainer),
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun SystemMessageMiuix(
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
        Box(
            modifier = Modifier
                .then(if (plain) Modifier else Modifier.clip(RoundedCornerShape(50)).background(colorScheme.surfaceContainerHigh))
                .then(if (hasRaw) Modifier.clickable { showRaw = true } else Modifier),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = if (plain) Modifier.padding(vertical = 4.dp) else Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    // 认不出来的灰条：正文是兜底文案，后面明确提示可以看原文。
                    text = if (unknown && hasRaw) "$text · $hint" else text,
                    fontSize = if (plain) 13.sp else 11.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 2,
                )
                if (onReedit != null) {
                    Text(
                        text = stringResource(R.string.chat_recall_reedit),
                        fontSize = 11.sp,
                        color = colorScheme.primary,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clickable { onReedit() },
                    )
                }
            }
        }
    }
    if (hasRaw) {
        io.github.haperwu.modernqq.ui.component.miuix.glass.GlassRawTextDialog(
            show = showRaw,
            onDismissRequest = { showRaw = false },
            title = stringResource(R.string.chat_system_raw_title),
            text = effectiveRaw,
            closeText = stringResource(R.string.chat_system_raw_close),
        )
    }
}

/** 输入栏：+ / 关闭附件面板、圆角输入框、表情、空态麦克风 / 非空发送按钮。 */
@Composable
private fun ChatInputBarMiuix(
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
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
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
            .padding(horizontal = 10.dp, vertical = 8.dp),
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
                tint = colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.size(24.dp),
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(42.dp + ((lineCount.coerceIn(1, 4) - 1) * 20).dp)
                // 点击输入框区域（即使已聚焦但键盘被系统收起）重新请求键盘：不消费事件。
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        if (!imeController.isImeVisibleNow()) {
                            imeController.requestShow("click")
                        }
                    }
                }
                .clip(RoundedCornerShape(22.dp))
                .background(colorScheme.surfaceContainerHigh)
                .padding(start = if (composer.voiceMode) 0.dp else 14.dp, end = 2.dp),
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
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (voicePressed) colorScheme.primary else colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            } else BasicTextField(
                value = composer.text,
                onValueChange = { newValue ->
                    // 输入 @ 唤起成员面板前先收起键盘（同 Material 版本）。
                    val willOpenAt = isGroup &&
                        (newValue.endsWith("@") || newValue.endsWith("＠")) &&
                        newValue.length > composer.text.length
                    if (willOpenAt) {
                        // 保留 hide；同时清焦点，避免「focused 但 IME 已关」的坏状态
                        // （系统 HIDE_SAME_WINDOW_FOCUSED_WITHOUT_EDITOR 后不再有 onRequestShow）。
                        keyboardController?.hide()
                        focusManager.clearFocus()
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
                // 显式 lineHeight：保证空态占位符与有文本时的输入框高度一致。
                textStyle = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, color = colorScheme.onSurface),
                onTextLayout = { lineCount = it.lineCount },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submit() }),
                maxLines = 4,
                cursorBrush = SolidColor(colorScheme.primary),
                decorationBox = { innerTextField ->
                    if (composer.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.chat_input_hint),
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = colorScheme.onSurfaceVariantSummary,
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
                    tint = if (emojiOpen) colorScheme.primary else colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        // 右侧操作位固定占位（空态加号菜单 / 附件面板关闭 / 有文本发送），
        // 保证输入框宽度和输入栏高度不随文本变化。
        when {
            attachOpen -> Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAttachClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MiuixIcons.Close,
                    contentDescription = stringResource(R.string.chat_input_close),
                    tint = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.size(24.dp),
                )
            }
            (composer.text.isEmpty() && composer.pendingImages.isEmpty()) || composer.voiceMode -> Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAttachClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MiuixIcons.AddCircle,
                    contentDescription = stringResource(R.string.chat_more_actions),
                    tint = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.size(26.dp),
                )
            }
            else -> Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary)
                    .clickable(onClick = submit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MiuixIcons.Send,
                    contentDescription = stringResource(R.string.chat_send),
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatRecordBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val navigator = LocalNavigator.current
    // 共用点击逻辑：读取当前页 parent/root、打日志并构造 Route（聊天页 parent/root=0）。
    val onRecordClick = onChatRecordBubbleClick(message) { route -> navigator.push(route) }
    val count = message.chatRecordCount.coerceAtLeast(message.chatRecordSummary.size)
    Column(
        modifier = Modifier
            .widthIn(max = 252.dp)
            .clip(chatBubbleShape(position, message.isMe))
            .background(container)
            .clickable(onClick = onRecordClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = message.chatRecordTitle.ifBlank { stringResource(R.string.chat_record_title) },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        message.chatRecordSummary.take(4).forEach { line ->
            Spacer(Modifier.height(2.dp))
            Text(
                text = line,
                fontSize = 12.sp,
                color = content.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = stringResource(R.string.chat_record_view, count),
            fontSize = 11.sp,
            color = content.copy(alpha = 0.6f),
            maxLines = 1,
        )
    }
}

/**
 * 位置卡片气泡（Miuix）：与宿主原生一致的白底卡片（地点名 + 地址 + 地图缩略图），
 * 整卡点击打开宿主原生地图页。
 */
@Composable
private fun LocationCardBubbleMiuix(message: ChatMessage) {
    val coords = message.content.substringAfter('\u0000', "")
    val previewBitmap = rememberLocalImage(message.arkPreviewPath, maxDimension = 720)
    Card(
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
        showIndication = coords.isNotBlank(),
        insideMargin = PaddingValues(0.dp),
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.surface,
            contentColor = MiuixTheme.colorScheme.onSurface,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MiuixText(
                    text = message.arkTitle,
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (message.arkDesc.isNotBlank()) {
                    MiuixText(
                        text = message.arkDesc,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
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
 * 「推荐联系人 / 名片」气泡（Miuix）：与 M3E 版同结构（头像 + 姓名 + 副标题 + 箭头），
 * 用 Miuix 的圆角块与 `MiuixTheme.textStyles` 呈现。点击优先进我们自己的资料页。
 */
@Composable
private fun ContactCardBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    // 群名片：标题是群名、副标题固定「群名片」，头像用群图标（个人名片才有真实头像）。
    val groupUin = message.groupCardUin
    if (groupUin != 0L) {
        GroupCardBubbleMiuix(message = message, container = container, content = content, groupUin = groupUin)
        return
    }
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
    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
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
                    style = MiuixTheme.textStyles.title4,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MiuixTheme.textStyles.footnote2,
                    color = content.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = MiuixIcons.ChevronForward,
                contentDescription = null,
                tint = content.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * 「群名片」气泡（Miuix）：群图标 + 群名 + 「群名片」，点击打开该群的会话。
 */
@Composable
private fun GroupCardBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    groupUin: Long,
) {
    val navigator = LocalNavigator.current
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
                Text(
                    text = "群",
                    style = MiuixTheme.textStyles.body2,
                    color = content,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = name,
                    style = MiuixTheme.textStyles.body1,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "群名片",
                    style = MiuixTheme.textStyles.footnote2,
                    color = content.copy(alpha = 0.75f),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = MiuixIcons.ChevronForward,
                contentDescription = null,
                tint = content.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * ARK 卡片气泡（Miuix）：结构同 M3E（预览图 + 来源/标签 + 标题 + 描述 + 页脚箭头），
 * 用 Miuix Card/MiuixText 呈现；所有 ARK 字段为空时退回普通文本气泡。
 */
@Composable
private fun ArkCardBubbleMiuix(
    message: ChatMessage,
    container: Color,
    content: Color,
    position: ChatBubblePosition,
    onArkGroupNoticeClick: (ChatMessage) -> Unit = {},
) {
    // 「推荐联系人 / 名片」：单独画成头像+姓名+副标题的卡片，点击进我们自己的资料页。
    if (message.isContactCard) {
        ContactCardBubbleMiuix(message, container, content, position)
        return
    }
    if (message.arkApp == "com.tencent.map") {
        LocationCardBubbleMiuix(message)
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
        TextBubbleMiuix(message, container, content, position)
        return
    }
    val context = LocalContext.current
    val isFeedTofu = message.arkApp == "com.tencent.qzone.tofu"
    val previewBitmap = rememberLocalImage(message.arkPreviewPath, maxDimension = 720)
    val jumpUrl = message.arkJumpUrl
    val clickable = message.arkGroupNotice || jumpUrl.isNotBlank() || message.arkCandidateUrls.isNotEmpty()
    Card(
        modifier = Modifier.widthIn(max = 280.dp),
        onClick = {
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
            } else if (jumpUrl.isNotBlank() || message.arkCandidateUrls.isNotEmpty()) {
                openArkCard(context, jumpUrl, forceExternal = message.arkApp == "com.tencent.miniapp.lua", candidateUrls = message.arkCandidateUrls)
            }
        },
        showIndication = clickable,
        insideMargin = PaddingValues(0.dp),
        // 与普通气泡同色：自己=primary/onPrimary，别人=surfaceContainerHigh/onSurface。
        colors = CardDefaults.defaultColors(color = container, contentColor = content),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                if (!isFeedTofu && (message.arkSource.isNotBlank() || message.arkTag.isNotBlank())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = message.arkSource,
                            fontSize = 12.sp,
                            color = content.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (message.arkTag.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = message.arkTag,
                                fontSize = 11.sp,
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
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (message.arkDesc.isNotBlank()) {
                    Text(
                        text = message.arkDesc,
                        fontSize = 12.sp,
                        color = content.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
                            fontSize = 11.sp,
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

@Composable
private fun VideoBubbleMiuix(message: ChatMessage, position: ChatBubblePosition) {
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
    val placeholderColor = colorScheme.surfaceContainerHighest
    val placeholderContent = colorScheme.onSurfaceVariantSummary
    // 点击统一走共享分支（本地播放 / 在线 URL / 无法播放 Toast）。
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
                    imageVector = MiuixIcons.Play,
                    contentDescription = stringResource(R.string.chat_video_title),
                    tint = if (bitmap != null) Color.White else placeholderContent,
                    modifier = Modifier.size(if (hasMetadata) 26.dp else 18.dp),
                )
            }
            if (!hasMetadata) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.chat_video_title),
                    fontSize = 12.sp,
                    color = placeholderContent,
                    maxLines = 1,
                )
            }
        }
        if (message.videoSeconds > 0) {
            Text(
                text = formatVideoDuration(message.videoSeconds),
                fontSize = 11.sp,
                color = if (bitmap != null) Color.White else placeholderContent,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
            )
        }
        if (bitmap == null && hasMetadata && message.fileSize.isNotBlank()) {
            Text(
                text = message.fileSize,
                fontSize = 11.sp,
                color = placeholderContent,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            )
        }
    }
}

/** 引用预览（放在气泡上方，点开后不再额外跳转）。 */
@Composable
private fun ReplyQuoteMiuix(message: ChatMessage, onClick: () -> Unit = {}) {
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
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content,
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 输入栏上方的「正在回复」条。 */
@Composable
private fun ReplyComposerBarMiuix(target: ChatMessage, onClear: () -> Unit) {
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
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = target.content.ifBlank { "[消息]" },
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onClear) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}

/** 长按菜单动作处理：复制/引用/删除/转发/+1 由页面实现，未识别动作保留兜底提示。 */
private fun handleMessageMenuAction(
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
private fun ChatPreviewSkeletonMiuix(isMe: Boolean) {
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
                .background(colorScheme.onSurface.copy(alpha = 0.08f)),
        )
    }
}

/** 聊天页右下角浮动按钮层：向上箭头（@我 + 事件消息，逐条向更早跳）/ 回到最底部。 */
@Composable
private fun ChatFloatingActionsMiuix(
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
    val jumpOffset by animateDpAsState(
        targetValue = if (bottomButtonVisible) -(fabSize + gap) else 0.dp,
        // Miuix 自家 folme 弹簧（与左滑引用气泡回弹同一套曲线）。
        animationSpec = folmeSpring<Dp>(damping = 1f, response = 0.35f),
        label = "jumpFabOffsetMiuix",
    )
    Box(
        modifier = modifier
            .padding(end = margin)
            .offset {
                val bottomInset = maxOf(keyboardBottomInset.value, navBottomDp)
                IntOffset(0, -(bottomOffsetPx + bottomInset.roundToPx() + marginPx))
            }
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
                FloatingActionButton(
                    onClick = onBackToBottom,
                    minWidth = fabSize,
                    minHeight = fabSize,
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.chat_back_to_bottom),
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (newMessageCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 8.dp, y = (-4).dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colorScheme.error),
                        contentAlignment = Alignment.Center,
                    ) {
                        MiuixText(
                            text = if (newMessageCount > 99) "99+" else newMessageCount.toString(),
                            fontSize = 9.sp,
                            color = colorScheme.onError,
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
            FloatingActionButton(
                onClick = onJumpEvent,
                minWidth = fabSize,
                minHeight = fabSize,
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.chat_jump_to_event),
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/**
 * Miuix 聊天页顶栏「头像 + 居中标题」overlay：
 * - 标题仍按 Miuix 顶栏样式居中绘制；
 * - 头像通过自定义 Layout 贴在标题左边缘固定 8dp 处（不依赖标题字数，也不会固定在返回键旁）。
 * 这样无论标题多长，头像始终跟随标题左侧。
 */
@Composable
private fun ChatTopBarTitleWithAvatarMiuix(
    chat: ChatItem,
    subtitle: String,
    topBarTopRoot: Float,
    topBarLeftRoot: Float,
    backButtonLeftRoot: Float,
    backButtonRightRoot: Float,
    backButtonTopRoot: Float,
    backButtonHeightPx: Float,
    actionsLeftRoot: Float,
    modifier: Modifier = Modifier,
) {
    // 聊天信息页长按对方头像改的本机头像，这里也要跟着变。
    val barContext = LocalContext.current
    val contactAvatars by ContactAvatar.flow.collectAsState()
    LaunchedEffect(Unit) { ContactAvatar.ensureLoaded(barContext) }
    val barAvatarPath = contactAvatars[chat.id] ?: chat.avatarPath
    val density = LocalDensity.current
    val gapPx = with(density) { 8.dp.toPx() }
    val avatarSizePx = with(density) { 44.dp.toPx() }
    val avatarSizeRoundPx = avatarSizePx.roundToInt()
    Layout(
        contents = listOf(
            {
                // 与返回按钮同直径（Miuix Glass 顶栏按钮 44dp）。
                if (chat.dataLineKind != 0) {
                    DataLineAvatar(kind = chat.dataLineKind, size = 44.dp)
                } else {
                    ChatAvatar(
                        name = chat.name,
                        seed = chat.avatarSeed,
                        size = 44.dp,
                        isOnline = chat.isOnline,
                        isGroup = chat.isGroup,
                        avatarPath = barAvatarPath,
                    )
                }
            },
            {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = chat.name,
                            style = MiuixTheme.textStyles.title3,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        // 机器人会话：顶栏名称后机器头像标（与 M3E 同款位置）
                        if (chat.isRobot) {
                            Spacer(Modifier.width(5.dp))
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.graphics.vector.rememberVectorPainter(
                                    androidx.compose.material.icons.Icons.Rounded.SmartToy,
                                ),
                                contentDescription = stringResource(R.string.robot_badge),
                                modifier = Modifier.size(19.dp),
                                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                    MiuixTheme.colorScheme.onSurface,
                                ),
                            )
                        }
                    }
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
        ),
        modifier = modifier,
        measurePolicy = object : androidx.compose.ui.layout.MultiContentMeasurePolicy {
            override fun androidx.compose.ui.layout.MeasureScope.measure(
                measurables: List<List<androidx.compose.ui.layout.Measurable>>,
                constraints: Constraints,
            ): androidx.compose.ui.layout.MeasureResult {
                val avatar = measurables[0].first()
                    .measure(Constraints.fixed(avatarSizeRoundPx, avatarSizeRoundPx))
                val backGapPx = 6.dp.toPx()
                val actionGapPx = 8.dp.toPx()
                // 头像最小左边界：返回按钮右侧 6dp（绝不能压到返回按钮上）。
                val minAvatarLeft: Float = if (backButtonHeightPx > 0f) {
                    (backButtonRightRoot - topBarLeftRoot + backGapPx).coerceAtLeast(0f)
                } else {
                    avatarSizePx + gapPx
                }
                val minTitleLeft: Float = minAvatarLeft + avatarSizePx + gapPx
                // 标题右边界：actions 左侧再留 8dp（测量失败时退回顶栏右侧安全区）。
                val rightBound: Float = if (actionsLeftRoot > 0f) {
                    actionsLeftRoot - topBarLeftRoot - actionGapPx
                } else {
                    constraints.maxWidth.toFloat() - avatarSizePx - gapPx
                }
                val maxTitleWidth: Int = (rightBound - minTitleLeft)
                    .coerceAtLeast(0f)
                    .toInt()
                val title = measurables[1].first()
                    .measure(Constraints(maxWidth = maxTitleWidth))
                val heightPx = constraints.maxHeight.toFloat()
                return layout(constraints.maxWidth, heightPx.toInt()) {
                    // 以真实返回按钮的垂直中心为基准（顶栏高度随 Glass/Original 模式变化）。
                    val centerY: Float = if (backButtonHeightPx > 0f) {
                        backButtonTopRoot - topBarTopRoot + backButtonHeightPx / 2f
                    } else {
                        heightPx / 2f
                    }
                    // 标题优先居中；标题过长时夹在头像右侧，超出部分由 Text ellipsis 处理。
                    val titleW = title.width.toFloat()
                    val titleH = title.height.toFloat()
                    val naturalLeft: Float = constraints.maxWidth / 2f - titleW / 2f
                    val maxTextLeft: Float = (rightBound - titleW).coerceAtLeast(minTitleLeft)
                    val textLeft: Float = naturalLeft.coerceIn(minTitleLeft, maxTextLeft)
                    val titleY: Float = (centerY - titleH / 2f)
                        .coerceIn(0f, (heightPx - titleH).coerceAtLeast(0f))
                    val avatarY: Float = (centerY - avatarSizePx / 2f)
                        .coerceIn(0f, (heightPx - avatarSizePx).coerceAtLeast(0f))
                    val avatarLeft: Float = (textLeft - gapPx - avatarSizePx)
                        .coerceIn(
                            minAvatarLeft,
                            (constraints.maxWidth.toFloat() - avatarSizePx)
                                .coerceAtLeast(minAvatarLeft),
                        )
                    title.placeRelative(textLeft.toInt(), titleY.toInt())
                    avatar.placeRelative(avatarLeft.toInt(), avatarY.toInt())
                }
            }
        },
    )
}

/** 多选转发方式：逐条转发 / 合并转发（Miuix 使用与相机菜单相同的 GlassPopup 展开方式）。 */
private val ForwardModeOptionsMiuix: List<Pair<Int, Boolean>> = listOf(
    R.string.forward_mode_one_by_one to false,
    R.string.forward_mode_merged to true,
)

@Composable
private fun ForwardMenuMiuix(
    anchor: GlassPopupAnchor,
    onDismiss: () -> Unit,
    onSelect: (Boolean) -> Unit,
) {
    val glassMenu = LocalGlassMenu.current
    val pageBackdrop = LocalPageBackdrop.current
    val menuOwner = remember { Any() }
    DisposableEffect(menuOwner) {
        onDispose { glassMenu?.hideIfOwner(menuOwner) }
    }
    val entries = ForwardModeOptionsMiuix.map { (labelRes, merged) ->
        GlassMenuEntry(
            label = stringResource(labelRes),
            onClick = { onSelect(merged) },
        )
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        glassMenu?.show(
            owner = menuOwner,
            anchor = anchor,
            entries = entries,
            backdrop = pageBackdrop,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun SenderRoleBadgeMiuix(role: GroupMemberRole) {
    val owner = role == GroupMemberRole.OWNER
    // 参考 QQ 原生徽标：群主金黄 #FFC62E、管理员青绿 #4FD6C8，均白字
    val container = if (owner) Color(0xFFFFC62E) else Color(0xFF4FD6C8)
    val content = Color.White
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(container)
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        Text(
            text = stringResource(if (owner) R.string.chat_role_owner else R.string.chat_role_admin),
            color = content,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            maxLines = 1,
        )
    }
}
