package io.github.haperwu.modernqq.ui.screen.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.model.ChatItem
import io.github.haperwu.modernqq.data.model.ReminderItem
import io.github.haperwu.modernqq.data.repository.LiveChats
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.component.ChatAvatar
import io.github.haperwu.modernqq.ui.component.rememberContactAvatarPath
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.TonalCard
import io.github.haperwu.modernqq.ui.component.material.TopBarBackButton
import io.github.haperwu.modernqq.ui.component.material.expressiveTopAppBarColors
import io.github.haperwu.modernqq.ui.component.miuix.glass.LocalPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.glass.rememberPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.hyper.CardItem
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopAppBar
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopBarGlassButton
import io.github.haperwu.modernqq.ui.component.miuix.hyper.groupedCardItems
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import io.github.haperwu.modernqq.ui.theme.LocalEnableBlur
import io.github.haperwu.modernqq.xposed.QqBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.ChevronForward
import top.yukonga.miuix.kmp.icon.extended.Messages
import top.yukonga.miuix.kmp.icon.extended.Promotions
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 服务号聚合页里的统一行模型（通知入口 / 服务号会话共用）。 */
private data class FolderRow(
    val key: String,
    val title: String,
    val summary: String,
    val timeLabel: String,
    val avatarName: String,
    val avatarSeed: Int,
    val avatarPath: String?,
    val isReminder: Boolean,
    val isRobot: Boolean = false,
    val onClick: () -> Unit,
)

private fun formatReminderTime(timeMs: Long): String {
    if (timeMs <= 0L) return ""
    return runCatching {
        SimpleDateFormat("M月d日 HH:mm", Locale.CHINA).format(Date(timeMs))
    }.getOrDefault("")
}

/**
 * 「服务号」聚合页：对应宿主 chatType=60（tim_60_0）目录。
 *
 * 宿主把「QQ提醒」等系统通知以会话形式（chatType=132）注入最近会话，点进聊天页没有消息可渲染；
 * 这里统一收进服务号聚合页：
 * - 通知区：QQ提醒（好友生日等）入口，点击进入 [ReminderListScreen] 查看提醒正文；
 * - 服务号区：其余真实服务号会话（chatType=30/103/116/118/131/201/1008/1030）；其中 30 订阅号点击直接进宿主原生公众号页面；
 * - 机器人区：私聊机器人会话（IRobotServiceApi.isRobotUin）也收进本页，点击进模块内聊天页。
 */
@Composable
fun ServiceFolderScreen() {
    val navigator = LocalNavigator.current
    val liveChats by LiveChats.liveFlow.collectAsStateWithLifecycle()
    var reminders by remember { mutableStateOf<List<ReminderItem>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (AppDataSources.hasLiveDataSource && LiveChats.peek() == null) {
            withContext(Dispatchers.IO) { LiveChats.refresh() }
        }
        reminders = withContext(Dispatchers.IO) {
            runCatching { QqBridge.loadReminders(force = true) }.getOrDefault(emptyList())
        }
        loaded = true
    }

    val serviceChats = remember(liveChats) {
        liveChats.orEmpty()
            .filter { it.isServiceAccount && !it.isGroup && !it.isServiceFolder && !it.isNotification }
            .sortedByDescending { it.timeLabel }
    }
    // 私聊机器人会话（IRobotServiceApi.isRobotUin）同样收进服务号二级页，不再在首页/「其他」页单独出现。
    val robotChats = remember(liveChats) {
        liveChats.orEmpty()
            .filter { it.isRobot && !it.isGroup && !it.isServiceAccount && !it.isServiceFolder && !it.isNotification }
            .sortedByDescending { it.timeLabel }
    }
    val notifChats = remember(liveChats) {
        liveChats.orEmpty().filter { it.isNotification }
    }
    val latestReminder = remember(reminders) { reminders.maxByOrNull { it.timeMs } }
    val notifFallbackSummary = notifChats.firstNotNullOfOrNull { chat ->
        chat.lastMessage.takeIf { it.isNotBlank() && it != "[无消息]" && it != "暂无新提醒" }
    }
    val reminderSummary = latestReminder?.msg
        ?: notifFallbackSummary
        ?: stringResource(R.string.reminder_no_new)
    val reminderTime = latestReminder?.let { formatReminderTime(it.timeMs) }
        ?: notifChats.firstOrNull()?.timeLabel.orEmpty()
    val reminderAvatar = notifChats.firstOrNull()?.avatarPath
    val reminderTitle = stringResource(R.string.reminder_title)

    val rows = buildList {
        add(
            FolderRow(
                key = QqBridge.QQ_REMINDER_CHAT_ID,
                title = reminderTitle,
                summary = reminderSummary,
                timeLabel = reminderTime,
                avatarName = reminderTitle,
                avatarSeed = 132,
                avatarPath = reminderAvatar,
                isReminder = true,
                // 原生最近会话点击 QQ提醒 走 ActivateFriendActivity（不是聊天页）：
                // chatType=132 在 AIO 里没有消息，进聊天页只会空白。失败回退纯文本提醒列表。
                onClick = {
                    val opened = QqBridge.openNativeQQReminder()
                    if (!opened) navigator.push(Route.ReminderList)
                },
            ),
        )
    }
    val serviceRows = remember(serviceChats, robotChats) {
        val serviceItems = serviceChats.map { chat ->
            // chatType=30 在 QQ 里旧称「订阅号」，现已弃用并更名为「公众号」；
            // 列表仍沿用宿主返回的名字「订阅号」，这里统一显示为「公众号」。
            val displayTitle = if (chat.id == QqBridge.SUBSCRIPTION_CHAT_ID) "公众号" else chat.name
            FolderRow(
                key = chat.id,
                title = displayTitle,
                summary = chat.displaySummary,
                timeLabel = chat.timeLabel,
                avatarName = displayTitle,
                avatarSeed = chat.avatarSeed,
                avatarPath = chat.avatarPath,
                isReminder = false,
                // 「QQ邮箱提醒」保留模块内聊天页（邮件卡片渲染和点击正常）；其余入口直接打开
                // 宿主对应的原生页面：30=公众号（QPublicFragmentActivity +
                // ServiceAccountFolderListFragment，新版公众号页）、116=游戏消息
                // （IGameMsgBoxApi.openGameMsgBox）、131=关联QQ账号
                // （AssociatedAccountActivity）；其他服务号走原生会话跳转；全失败才回退模块聊天页。
                onClick = {
                    val mailReminder = chat.id.startsWith("tim_103_") && chat.name.contains("邮箱")
                    val openedNative = !mailReminder && (
                        QqBridge.openNativeServiceEntry(chat.id) ||
                            QqBridge.openNativeChatById(chat.id, chat.name) ||
                            QqBridge.openNativeRecent(chat.id, chat.name)
                        )
                    if (!openedNative) navigator.push(Route.ChatDetail(chat.id))
                },
            )
        }
        val robotItems = robotChats.map { chat ->
            FolderRow(
                key = chat.id,
                title = chat.name,
                summary = chat.displaySummary,
                timeLabel = chat.timeLabel,
                avatarName = chat.name,
                avatarSeed = chat.avatarSeed,
                avatarPath = chat.avatarPath,
                isReminder = false,
                isRobot = true,
                // 机器人会话有完整消息，直接用模块内聊天页（Markdown / 内联键盘均已支持）。
                onClick = { navigator.push(Route.ChatDetail(chat.id)) },
            )
        }
        serviceItems + robotItems
    }

    when (LocalUiMode.current) {
        UiMode.Material -> ServiceFolderMaterial(rows + serviceRows, loaded && serviceRows.isEmpty())
        UiMode.Miuix -> ServiceFolderMiuix(rows + serviceRows, loaded && serviceRows.isEmpty())
    }
}

@Composable
private fun ServiceFolderMaterial(rows: List<FolderRow>, accountsEmpty: Boolean) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.service_folder_title)) },
                navigationIcon = {
                    TopBarBackButton(
                        onClick = { navigator.pop() },
                        contentDescription = stringResource(R.string.back),
                    )
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "header_notifications") {
                FolderSectionHeaderMaterial(stringResource(R.string.service_folder_notifications))
            }
            item(key = "row_reminder") {
                FolderRowMaterial(rows.first(), badgeReminder = true)
            }
            if (rows.size > 1) {
                item(key = "header_accounts") {
                    FolderSectionHeaderMaterial(stringResource(R.string.others_service_accounts))
                }
                itemsIndexed(rows.drop(1)) { _, row ->
                    FolderRowMaterial(row, badgeReminder = false)
                }
            } else if (accountsEmpty) {
                item(key = "accounts_empty") {
                    Text(
                        text = stringResource(R.string.service_folder_empty_accounts),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderSectionHeaderMaterial(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun FolderRowMaterial(row: FolderRow, badgeReminder: Boolean) {
    TonalCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = row.onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChatAvatar(
                name = row.avatarName,
                seed = row.avatarSeed,
                size = 48.dp,
                isGroup = false,
                avatarPath = rememberContactAvatarPath(row.key, row.avatarPath),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = when {
                            badgeReminder -> Icons.Filled.Notifications
                            row.isRobot -> Icons.Filled.SmartToy
                            else -> Icons.Filled.Campaign
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = row.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (row.timeLabel.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = row.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ServiceFolderMiuix(rows: List<FolderRow>, accountsEmpty: Boolean) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.service_folder_title),
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        HyperTopBarGlassButton(onClick = { navigator.pop() }) {
                            MiuixIcon(
                                imageVector = MiuixIcons.Back,
                                contentDescription = stringResource(R.string.back),
                                tint = colorScheme.onSurface,
                            )
                        }
                    },
                )
            },
            popupHost = { },
            contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Horizontal),
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .then(
                        if (backdrop != null) {
                            Modifier
                                .layerBackdrop(backdrop)
                                .background(colorScheme.surface)
                        } else {
                            Modifier
                        },
                    ),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                item(key = "header_notifications") {
                    FolderSectionHeaderMiuix(stringResource(R.string.service_folder_notifications))
                }
                groupedCardItems(
                    keyPrefix = "folderReminder",
                    outerTopPadding = 0.dp,
                    outerBottomPadding = 6.dp,
                    items = listOf(folderRowCardMiuix(rows.first(), badgeReminder = true)),
                )
                if (rows.size > 1) {
                    item(key = "header_accounts") {
                        FolderSectionHeaderMiuix(stringResource(R.string.others_service_accounts))
                    }
                    groupedCardItems(
                        keyPrefix = "folderService",
                        outerTopPadding = 0.dp,
                        outerBottomPadding = 6.dp,
                        items = rows.drop(1).map { row -> folderRowCardMiuix(row, badgeReminder = false) },
                    )
                } else if (accountsEmpty) {
                    item(key = "accounts_empty") {
                        MiuixText(
                            text = stringResource(R.string.service_folder_empty_accounts),
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(start = 20.dp, top = 8.dp, end = 20.dp),
                        )
                    }
                }
                item(key = "bottom_padding") {
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderSectionHeaderMiuix(title: String) {
    MiuixText(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 6.dp),
    )
}

private fun folderRowCardMiuix(row: FolderRow, badgeReminder: Boolean): CardItem =
    CardItem(row.key) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = row.onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChatAvatar(
                name = row.avatarName,
                seed = row.avatarSeed,
                size = 48.dp,
                isGroup = false,
                avatarPath = rememberContactAvatarPath(row.key, row.avatarPath),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiuixText(
                        text = row.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(4.dp))
                    MiuixIcon(
                        imageVector = when {
                            badgeReminder -> MiuixIcons.Promotions
                            row.isRobot -> MiuixIcons.Messages
                            else -> MiuixIcons.Promotions
                        },
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Spacer(Modifier.height(3.dp))
                MiuixText(
                    text = row.summary,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (row.timeLabel.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                MiuixText(
                    text = row.timeLabel,
                    fontSize = 11.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
            Spacer(Modifier.width(4.dp))
            MiuixIcon(
                imageVector = MiuixIcons.ChevronForward,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariantSummary,
            )
        }
    }

// ---------------------------------------------------------------------
// QQ提醒列表页
// ---------------------------------------------------------------------

/**
 * QQ提醒列表：把宿主 `IQQReminderRecordFacadeApi.getMsgList("9973", uinType)` 里的提醒记录
 * （好友生日等）以可读列表展示，替代原来点击「QQ提醒」会话进入空白聊天页的体验。
 * 进入后顺手把提醒标为已读并清掉 QQ提醒 伪会话的未读。
 */
@Composable
fun ReminderListScreen() {
    var reminders by remember { mutableStateOf<List<ReminderItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        reminders = withContext(Dispatchers.IO) {
            val list = runCatching { QqBridge.loadReminders(force = true) }.getOrDefault(emptyList())
            runCatching { QqBridge.markRemindersRead() }
            list
        }
        loading = false
    }

    when (LocalUiMode.current) {
        UiMode.Material -> ReminderListMaterial(reminders, loading)
        UiMode.Miuix -> ReminderListMiuix(reminders, loading)
    }
}

@Composable
private fun ReminderListMaterial(reminders: List<ReminderItem>, loading: Boolean) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.reminder_title)) },
                navigationIcon = {
                    TopBarBackButton(
                        onClick = { navigator.pop() },
                        contentDescription = stringResource(R.string.back),
                    )
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (reminders.isEmpty()) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 72.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(
                                if (loading) R.string.reminder_loading else R.string.reminder_empty
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                itemsIndexed(reminders) { _, item ->
                    TonalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.reminder_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.weight(1f))
                                val time = formatReminderTime(item.timeMs)
                                if (time.isNotBlank()) {
                                    Text(
                                        text = time,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderListMiuix(reminders: List<ReminderItem>, loading: Boolean) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.reminder_title),
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        HyperTopBarGlassButton(onClick = { navigator.pop() }) {
                            MiuixIcon(
                                imageVector = MiuixIcons.Back,
                                contentDescription = stringResource(R.string.back),
                                tint = colorScheme.onSurface,
                            )
                        }
                    },
                )
            },
            popupHost = { },
            contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Horizontal),
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .then(
                        if (backdrop != null) {
                            Modifier
                                .layerBackdrop(backdrop)
                                .background(colorScheme.surface)
                        } else {
                            Modifier
                        },
                    ),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                if (reminders.isEmpty()) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 72.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            MiuixText(
                                text = stringResource(
                                    if (loading) R.string.reminder_loading else R.string.reminder_empty
                                ),
                                fontSize = 14.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                } else {
                    groupedCardItems(
                        keyPrefix = "reminderList",
                        outerTopPadding = 8.dp,
                        outerBottomPadding = 6.dp,
                        items = reminders.mapIndexed { index, item ->
                            CardItem("reminder_${item.uniseq}_$index") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        MiuixIcon(
                                            imageVector = MiuixIcons.Promotions,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        MiuixText(
                                            text = stringResource(R.string.reminder_title),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colorScheme.primary,
                                        )
                                        Spacer(Modifier.weight(1f))
                                        val time = formatReminderTime(item.timeMs)
                                        if (time.isNotBlank()) {
                                            MiuixText(
                                                text = time,
                                                fontSize = 11.sp,
                                                color = colorScheme.onSurfaceVariantSummary,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    MiuixText(
                                        text = item.msg,
                                        fontSize = 14.sp,
                                        color = colorScheme.onSurface,
                                    )
                                }
                            }
                        },
                    )
                }
                item(key = "bottom_padding") {
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
                        )
                    )
                }
            }
        }
    }
}
