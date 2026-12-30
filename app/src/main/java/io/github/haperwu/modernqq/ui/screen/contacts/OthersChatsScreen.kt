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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Campaign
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
import androidx.compose.runtime.remember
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

/**
 * 联系人「其他」页：对应 QQ 原生联系人里的「其他」分类，把服务号和机器人会话合并展示。
 * 数据来自 [LiveChats]：
 * - 服务号：chatType=1008 / 1030（见 QqBridge.isServiceAccountChat）
 * - 机器人：IRobotServiceApi.isRobotUin 对 peerUin / peerUid 的判定（见 QqBridge.isRobotChat）
 * 两组按「服务号」「机器人」分组；同一会话只归入其中一组（服务号优先）。
 */
@Composable
fun OthersChatsScreen() {
    val liveChats by LiveChats.liveFlow.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (AppDataSources.hasLiveDataSource && LiveChats.peek() == null) {
            withContext(Dispatchers.IO) { LiveChats.refresh() }
        }
    }

    // 服务号分组固定展示「服务号」聚合入口（对应宿主 chatType=60 目录），QQ提醒等其他通知收在聚合页里，
    // 不再作为单独的空白会话混在列表里；其余真实服务号会话列在入口下面。
    val folderEntry = remember(liveChats) {
        liveChats.orEmpty().firstOrNull { it.isServiceFolder } ?: ChatItem(
            id = QqBridge.SERVICE_FOLDER_CHAT_ID,
            name = "服务号",
            lastMessage = "",
            timeLabel = "",
            avatarSeed = 60,
            isServiceFolder = true,
        )
    }
    val serviceChats = remember(liveChats, folderEntry) {
        listOf(folderEntry) + liveChats.orEmpty()
            .filter { it.isServiceAccount && !it.isGroup && !it.isServiceFolder && !it.isNotification }
            .sortedByDescending { it.timeLabel }
    }
    val robotChats = remember(liveChats) {
        liveChats.orEmpty()
            .filter { it.isRobot && !it.isGroup && !it.isServiceAccount && !it.isNotification }
            .sortedByDescending { it.timeLabel }
    }

    when (LocalUiMode.current) {
        UiMode.Material -> OthersChatsMaterial(serviceChats, robotChats)
        UiMode.Miuix -> OthersChatsMiuix(serviceChats, robotChats)
    }
}

@Composable
private fun OthersChatsMaterial(serviceChats: List<ChatItem>, robotChats: List<ChatItem>) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val empty = serviceChats.isEmpty() && robotChats.isEmpty()

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.robot_chats_title)) },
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
            if (empty) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 72.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.robot_chats_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                if (serviceChats.isNotEmpty()) {
                    item(key = "header_service") {
                        OthersSectionHeaderMaterial(stringResource(R.string.others_service_accounts))
                    }
                    items(serviceChats, key = { "service_${it.id}" }) { chat ->
                        OthersChatRowMaterial(
                            chat = chat,
                            isService = true,
                            onClick = {
                                if (chat.isServiceFolder || chat.id == QqBridge.SERVICE_FOLDER_CHAT_ID) {
                                    navigator.push(Route.ServiceFolder)
                                } else {
                                    navigator.push(Route.ChatDetail(chat.id))
                                }
                            },
                        )
                    }
                }
                if (robotChats.isNotEmpty()) {
                    item(key = "header_robot") {
                        OthersSectionHeaderMaterial(stringResource(R.string.others_robots))
                    }
                    items(robotChats, key = { "robot_${it.id}" }) { chat ->
                        OthersChatRowMaterial(
                            chat = chat,
                            isService = false,
                            onClick = { navigator.push(Route.ChatDetail(chat.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OthersSectionHeaderMaterial(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun OthersChatRowMaterial(
    chat: ChatItem,
    isService: Boolean,
    onClick: () -> Unit,
) {
    TonalCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChatAvatar(
                name = chat.name,
                seed = chat.avatarSeed,
                size = 48.dp,
                isGroup = false,
                avatarPath = rememberContactAvatarPath(chat.id, chat.avatarPath),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chat.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isService) Icons.Filled.Campaign else Icons.Filled.SmartToy,
                        contentDescription = stringResource(
                            if (isService) R.string.others_service_accounts else R.string.robot_badge,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = chat.lastMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OthersChatsMiuix(serviceChats: List<ChatItem>, robotChats: List<ChatItem>) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)
    val empty = serviceChats.isEmpty() && robotChats.isEmpty()

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.robot_chats_title),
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
                if (empty) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 72.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            MiuixText(
                                text = stringResource(R.string.robot_chats_empty),
                                fontSize = 14.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                } else {
                    if (serviceChats.isNotEmpty()) {
                        item(key = "header_service") {
                            OthersSectionHeaderMiuix(stringResource(R.string.others_service_accounts))
                        }
                        groupedCardItems(
                            keyPrefix = "othersService",
                            outerTopPadding = 0.dp,
                            outerBottomPadding = 6.dp,
                            items = serviceChats.map { chat ->
                                othersCardItemMiuix(chat, isService = true) {
                                    if (chat.isServiceFolder || chat.id == QqBridge.SERVICE_FOLDER_CHAT_ID) {
                                        navigator.push(Route.ServiceFolder)
                                    } else {
                                        navigator.push(Route.ChatDetail(chat.id))
                                    }
                                }
                            },
                        )
                    }
                    if (robotChats.isNotEmpty()) {
                        item(key = "header_robot") {
                            OthersSectionHeaderMiuix(stringResource(R.string.others_robots))
                        }
                        groupedCardItems(
                            keyPrefix = "othersRobot",
                            outerTopPadding = 0.dp,
                            outerBottomPadding = 6.dp,
                            items = robotChats.map { chat ->
                                othersCardItemMiuix(chat, isService = false) {
                                    navigator.push(Route.ChatDetail(chat.id))
                                }
                            },
                        )
                    }
                }
                item(key = "bottom_padding") {
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                    24.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun OthersSectionHeaderMiuix(title: String) {
    MiuixText(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 6.dp),
    )
}

private fun othersCardItemMiuix(
    chat: ChatItem,
    isService: Boolean,
    onClick: () -> Unit,
): CardItem = CardItem(chat.id) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChatAvatar(
            name = chat.name,
            seed = chat.avatarSeed,
            size = 48.dp,
            isGroup = false,
            avatarPath = rememberContactAvatarPath(chat.id, chat.avatarPath),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiuixText(
                    text = chat.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(4.dp))
                MiuixIcon(
                    imageVector = if (isService) MiuixIcons.Promotions else MiuixIcons.Messages,
                    contentDescription = stringResource(
                        if (isService) R.string.others_service_accounts else R.string.robot_badge,
                    ),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
            Spacer(Modifier.height(3.dp))
            MiuixText(
                text = chat.lastMessage,
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        MiuixIcon(
            imageVector = MiuixIcons.ChevronForward,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariantSummary,
        )
    }
}
