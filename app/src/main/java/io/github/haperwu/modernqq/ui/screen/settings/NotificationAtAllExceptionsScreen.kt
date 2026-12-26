package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.repository.LiveChats
import io.github.haperwu.modernqq.data.source.AppDataSources
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.component.ChatAvatar
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.ExpressiveSwitch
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
import io.github.haperwu.modernqq.ui.theme.LocalEnableBlur
import io.github.haperwu.modernqq.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private data class AtAllExceptionRow(
    val id: String,
    val name: String,
    val summary: String,
)

/**
 * 「不推送 @全体成员」的例外群聊选择页：打开开关的群聊仍会推送 @全体成员。
 * 数据来自 [LiveChats]（宿主真实会话里的群聊），外加名单里已不存在于当前会话列表的残留 id。
 */
@Composable
fun NotificationAtAllExceptionsScreen() {
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val liveChats by LiveChats.liveFlow.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (AppDataSources.hasLiveDataSource && LiveChats.peek() == null) {
            withContext(Dispatchers.IO) { LiveChats.refresh() }
        }
    }
    val rows = remember(liveChats, uiState.notificationAtAllExceptions) {
        val groups = liveChats.orEmpty().filter { it.isGroup }.sortedBy { it.name }
        val known = groups.map { it.id }.toSet()
        val extras = uiState.notificationAtAllExceptions.filter { it !in known }.sorted()
        groups.map { AtAllExceptionRow(it.id, it.name, it.lastMessage) } +
            extras.map { AtAllExceptionRow(it, it, "") }
    }
    val onToggle: (String, Boolean) -> Unit = { id, enabled ->
        viewModel.setNotificationAtAllException(id, enabled)
    }
    when (LocalUiMode.current) {
        UiMode.Material -> NotificationAtAllExceptionsMaterial(
            rows = rows,
            exceptions = uiState.notificationAtAllExceptions,
            onToggle = onToggle,
        )
        UiMode.Miuix -> NotificationAtAllExceptionsMiuix(
            rows = rows,
            exceptions = uiState.notificationAtAllExceptions,
            onToggle = onToggle,
        )
    }
}

@Composable
private fun NotificationAtAllExceptionsMaterial(
    rows: List<AtAllExceptionRow>,
    exceptions: Set<String>,
    onToggle: (String, Boolean) -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.settings_notification_at_all_exceptions)) },
                navigationIcon = {
                    TopBarBackButton(onClick = { navigator.pop() })
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "note") {
                Text(
                    text = stringResource(R.string.settings_notification_at_all_exceptions_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            if (rows.isEmpty()) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_notification_at_all_exceptions_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(rows.size, key = { rows[it].id }) { index ->
                    val row = rows[index]
                    TonalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ChatAvatar(
                                name = row.name,
                                seed = row.id.hashCode(),
                                size = 40.dp,
                                isGroup = true,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (row.summary.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = row.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            ExpressiveSwitch(
                                checked = row.id in exceptions,
                                onCheckedChange = { onToggle(row.id, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationAtAllExceptionsMiuix(
    rows: List<AtAllExceptionRow>,
    exceptions: Set<String>,
    onToggle: (String, Boolean) -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.settings_notification_at_all_exceptions),
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        HyperTopBarGlassButton(onClick = { navigator.pop() }) {
                            MiuixIcon(
                                imageVector = MiuixIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.onSurface,
                            )
                        }
                    },
                )
            },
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
                    )
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                if (rows.isEmpty()) {
                    item(key = "empty") {
                        MiuixText(
                            text = stringResource(R.string.settings_notification_at_all_exceptions_empty),
                            fontSize = 15.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 36.dp),
                        )
                    }
                } else {
                    groupedCardItems(
                        keyPrefix = "atAllExceptions",
                        outerTopPadding = 12.dp,
                        outerBottomPadding = 6.dp,
                        outerHorizontalPadding = 0.dp,
                        items = rows.map { row ->
                            CardItem("exception:${row.id}") {
                                SwitchPreference(
                                    title = row.name,
                                    summary = row.summary.takeIf { it.isNotBlank() },
                                    checked = row.id in exceptions,
                                    onCheckedChange = { enabled -> onToggle(row.id, enabled) },
                                )
                            }
                        },
                    )
                }
                item(key = "note") {
                    MiuixText(
                        text = stringResource(R.string.settings_notification_at_all_exceptions_note),
                        fontSize = 13.sp,
                        color = colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                    )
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
