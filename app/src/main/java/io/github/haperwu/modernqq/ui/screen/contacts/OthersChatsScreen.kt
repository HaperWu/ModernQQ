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

/** 公众号（chatType=30，旧称订阅号）会话判定，用于从服务号聚合页排除并在「其他」页单独展示。 */
internal fun isPublicAccountChatItem(chat: ChatItem): Boolean =
    chat.id == QqBridge.SUBSCRIPTION_CHAT_ID ||
        chat.id.removePrefix("tim_").substringBefore('_') == "30" ||
        chat.avatarIcon == "public_account"

/**
 * 联系人「其他」页：平铺展示「服务号」聚合入口、「公众号」和「频道」。
 * - 服务号：进入服务号聚合页（ServiceFolderScreen，含 QQ提醒 与普通服务号）；
 * - 公众号：chatType=30，点击直接打开宿主原生公众号页；
 * - 频道：原联系人首页「频道」快捷入口移到这里，点击行为与原入口一致。
 */
@Composable
fun OthersChatsScreen() {
    val liveChats by LiveChats.liveFlow.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        if (AppDataSources.hasLiveDataSource && LiveChats.peek() == null) {
            withContext(Dispatchers.IO) { LiveChats.refresh() }
        }
    }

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
    // 公众号优先用 liveChats 里的真实会话，找不到时用固定 id tim_30_0 兜底（原生跳转按 chatType=30 识别）。
    val publicAccountEntry = remember(liveChats) {
        val real = liveChats.orEmpty().firstOrNull { isPublicAccountChatItem(it) }
        if (real != null) {
            real.copy(name = "公众号", avatarIcon = "public_account")
        } else {
            ChatItem(
                id = QqBridge.SUBSCRIPTION_CHAT_ID,
                name = "公众号",
                lastMessage = "",
                timeLabel = "",
                avatarSeed = 30,
                avatarIcon = "public_account",
            )
        }
    }
    val guildTitle = stringResource(R.string.contacts_guild)
    val guildEntry = remember(guildTitle) {
        ChatItem(
            id = "guild_entry",
            name = guildTitle,
            lastMessage = "",
            timeLabel = "",
            avatarSeed = 16,
            avatarIcon = "guild_entry",
        )
    }

    // 「频道」= 查看我加入的频道：先拉宿主 GPS 的频道列表，进模块列表页；
    // 列表拿不到时退回切到原生频道 tab（与联系人首页原入口完全一致）。
    val onOpenGuild: () -> Unit = {
        val guilds = AppDataSources.hostPageSource?.loadJoinedGuilds()
        if (!guilds.isNullOrEmpty()) {
            navigator.push(Route.MyGuilds)
        } else {
            AppDataSources.nativeUiSource?.switchToNativeUi()
            val launched = AppDataSources.hostPageSource?.openNativeGuildHome() == true
            if (!launched) {
                android.widget.Toast.makeText(
                    context,
                    R.string.feature_coming_soon,
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    val onOpenRow: (ChatItem) -> Unit = { item ->
        when {
            item.id == "guild_entry" -> onOpenGuild()
            item.isServiceFolder || item.id == QqBridge.SERVICE_FOLDER_CHAT_ID ->
                navigator.push(Route.ServiceFolder)
            isPublicAccountChatItem(item) -> {
                val opened = QqBridge.openNativeServiceEntry(item.id) ||
                    QqBridge.openNativeChatById(item.id, item.name) ||
                    QqBridge.openNativeRecent(item.id, item.name)
                if (!opened) navigator.push(Route.ChatDetail(item.id))
            }
            else -> navigator.push(Route.ChatDetail(item.id))
        }
    }

    when (LocalUiMode.current) {
        UiMode.Material -> OthersChatsMaterial(listOf(folderEntry, publicAccountEntry, guildEntry), onOpenRow)
        UiMode.Miuix -> OthersChatsMiuix(listOf(folderEntry, publicAccountEntry, guildEntry), onOpenRow)
    }
}

@Composable
private fun OthersChatsMaterial(rows: List<ChatItem>, onOpenRow: (ChatItem) -> Unit) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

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
            items(rows, key = { it.id }) { item ->
                OthersChatRowMaterial(
                    chat = item,
                    onClick = { onOpenRow(item) },
                )
            }
        }
    }
}

@Composable
private fun OthersChatRowMaterial(
    chat: ChatItem,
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
            if (chat.isServiceFolder || chat.id == QqBridge.SERVICE_FOLDER_CHAT_ID) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MiuixIcons.Promotions,
                        contentDescription = chat.name,
                        tint = androidx.compose.ui.graphics.Color(0xFF1677FF),
                        modifier = Modifier.size(36.dp),
                    )
                }
            } else {
                ChatAvatar(
                    name = chat.name,
                    seed = chat.avatarSeed,
                    size = 48.dp,
                    isGroup = false,
                    avatarPath = chat.avatarPath,
                    avatarIcon = chat.avatarIcon,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chat.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (chat.lastMessage.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = chat.lastMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
private fun OthersChatsMiuix(rows: List<ChatItem>, onOpenRow: (ChatItem) -> Unit) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)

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
                groupedCardItems(
                    keyPrefix = "othersFlat",
                    outerTopPadding = 12.dp,
                    outerBottomPadding = 6.dp,
                    items = rows.map { item ->
                        othersCardItemMiuix(chat = item) { onOpenRow(item) }
                    },
                )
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

private fun othersCardItemMiuix(
    chat: ChatItem,
    onClick: () -> Unit,
): CardItem = CardItem(chat.id) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (chat.isServiceFolder || chat.id == QqBridge.SERVICE_FOLDER_CHAT_ID) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                MiuixIcon(
                    imageVector = MiuixIcons.Promotions,
                    contentDescription = chat.name,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
            }
        } else {
            ChatAvatar(
                name = chat.name,
                seed = chat.avatarSeed,
                size = 48.dp,
                isGroup = false,
                avatarPath = chat.avatarPath,
                avatarIcon = chat.avatarIcon,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            MiuixText(
                text = chat.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (chat.lastMessage.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                MiuixText(
                    text = chat.lastMessage,
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        MiuixIcon(
            imageVector = MiuixIcons.ChevronForward,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariantSummary,
        )
    }
}
