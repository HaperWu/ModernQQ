package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.repository.NOTIFICATION_HISTORY_LIMIT_MAX
import io.github.haperwu.modernqq.data.repository.NOTIFICATION_HISTORY_LIMIT_MIN
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.SegmentedColumn
import io.github.haperwu.modernqq.ui.component.material.SegmentedListItem
import io.github.haperwu.modernqq.ui.component.material.SegmentedSwitchItem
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
import io.github.haperwu.modernqq.ui.viewmodel.SettingsViewModel
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 通知设置子页（「通知方式」选择 ModernQQ 通知后弹出/进入；设置页常驻入口也可进入）。
 * 选项：历史条数、快捷回复、气泡、群聊发送者头像、回复后清除历史。
 */
@Composable
fun NotificationOptionsScreen() {
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actions = SettingsScreenActions(
        onOpenTheme = {},
        onSetUiModeIndex = {},
        onSetDoubleTapPlusOne = {},
        onSetShowChatTopBarAvatar = {},
        onOpenNotificationOptions = {},
        onSetNotificationMode = { viewModel.setNotificationMode(it) },
        onSetNotificationHistoryLimit = { limit -> viewModel.setNotificationHistoryLimit(limit) },
        onSetNotificationQuickReply = { enabled -> viewModel.setNotificationQuickReply(enabled) },
        onSetNotificationBubbles = { enabled -> viewModel.setNotificationBubbles(enabled) },
        onSetNotificationSenderAvatars = { enabled -> viewModel.setNotificationSenderAvatars(enabled) },
        onSetNotificationClearHistory = { enabled -> viewModel.setNotificationClearHistory(enabled) },
        onSetNotificationSuppressAtAll = { enabled -> viewModel.setNotificationSuppressAtAll(enabled) },
        onOpenNotificationAtAllExceptions = {},
        onOpenCardJumpOptions = {},
    )
    when (LocalUiMode.current) {
        UiMode.Miuix -> NotificationOptionsMiuix(uiState, actions)
        UiMode.Material -> NotificationOptionsMaterial(uiState, actions)
    }
}

@Composable
private fun NotificationOptionsMaterial(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.settings_notification_options)) },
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            SegmentedColumn(
                modifier = Modifier.padding(bottom = 13.dp),
                content = listOf(
                    {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_notification_history_limit),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(R.string.settings_notification_history_limit_summary),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            var draft by remember(uiState.notificationHistoryLimit) {
                                mutableFloatStateOf(uiState.notificationHistoryLimit.toFloat())
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Slider(
                                    value = draft,
                                    onValueChange = { draft = it },
                                    onValueChangeFinished = {
                                        actions.onSetNotificationHistoryLimit(draft.roundToInt())
                                    },
                                    valueRange = NOTIFICATION_HISTORY_LIMIT_MIN.toFloat()..NOTIFICATION_HISTORY_LIMIT_MAX.toFloat(),
                                    steps = NOTIFICATION_HISTORY_LIMIT_MAX - NOTIFICATION_HISTORY_LIMIT_MIN - 1,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = draft.roundToInt().toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(id = R.string.settings_notification_quick_reply),
                            summary = stringResource(id = R.string.settings_notification_quick_reply_summary),
                            checked = uiState.notificationQuickReply,
                            onCheckedChange = actions.onSetNotificationQuickReply,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(id = R.string.settings_notification_bubbles),
                            summary = stringResource(id = R.string.settings_notification_bubbles_summary),
                            checked = uiState.notificationBubbles,
                            onCheckedChange = actions.onSetNotificationBubbles,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(id = R.string.settings_notification_sender_avatars),
                            summary = stringResource(id = R.string.settings_notification_sender_avatars_summary),
                            checked = uiState.notificationSenderAvatars,
                            onCheckedChange = actions.onSetNotificationSenderAvatars,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(id = R.string.settings_notification_clear_history),
                            summary = stringResource(id = R.string.settings_notification_clear_history_summary),
                            checked = uiState.notificationClearHistory,
                            onCheckedChange = actions.onSetNotificationClearHistory,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(id = R.string.settings_notification_suppress_at_all),
                            summary = stringResource(id = R.string.settings_notification_suppress_at_all_summary),
                            checked = uiState.notificationSuppressAtAll,
                            onCheckedChange = actions.onSetNotificationSuppressAtAll,
                        )
                    },
                    {
                        if (uiState.notificationSuppressAtAll) {
                            SegmentedListItem(
                                onClick = { navigator.push(Route.NotificationAtAllExceptions) },
                                headlineContent = {
                                    Text(stringResource(id = R.string.settings_notification_at_all_exceptions))
                                },
                                supportingContent = {
                                    Text(stringResource(id = R.string.settings_notification_at_all_exceptions_summary))
                                },
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Filled.Group,
                                        contentDescription = null,
                                    )
                                },
                                trailingContent = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                    )
                                },
                            )
                        }
                    },
                ),
            )
            Text(
                text = stringResource(R.string.settings_notification_options_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
            Spacer(
                Modifier.height(
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
                )
            )
        }
    }
}

@Composable
private fun NotificationOptionsMiuix(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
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
                    title = stringResource(R.string.settings_notification_options),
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
                groupedCardItems(
                    keyPrefix = "notificationOptions",
                    outerTopPadding = 12.dp,
                    outerBottomPadding = 6.dp,
                    outerHorizontalPadding = 0.dp,
                    items = listOfNotNull(
                        CardItem("historyLimit") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiuixText(
                                    text = stringResource(R.string.settings_notification_history_limit),
                                    fontSize = 15.sp,
                                    color = colorScheme.onSurface,
                                )
                                MiuixText(
                                    text = stringResource(R.string.settings_notification_history_limit_summary),
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary,
                                )
                                var draft by remember(uiState.notificationHistoryLimit) {
                                    mutableFloatStateOf(uiState.notificationHistoryLimit.toFloat())
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MiuixSlider(
                                        value = draft,
                                        onValueChange = { draft = it },
                                        onValueChangeFinished = {
                                            actions.onSetNotificationHistoryLimit(draft.roundToInt())
                                        },
                                        valueRange = NOTIFICATION_HISTORY_LIMIT_MIN.toFloat()..NOTIFICATION_HISTORY_LIMIT_MAX.toFloat(),
                                        steps = NOTIFICATION_HISTORY_LIMIT_MAX - NOTIFICATION_HISTORY_LIMIT_MIN - 1,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiuixText(
                                        text = draft.roundToInt().toString(),
                                        fontSize = 15.sp,
                                        color = colorScheme.onSurface,
                                    )
                                }
                            }
                        },
                        CardItem("quickReply") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_notification_quick_reply),
                                summary = stringResource(R.string.settings_notification_quick_reply_summary),
                                checked = uiState.notificationQuickReply,
                                onCheckedChange = actions.onSetNotificationQuickReply,
                            )
                        },
                        CardItem("bubbles") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_notification_bubbles),
                                summary = stringResource(R.string.settings_notification_bubbles_summary),
                                checked = uiState.notificationBubbles,
                                onCheckedChange = actions.onSetNotificationBubbles,
                            )
                        },
                        CardItem("senderAvatars") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_notification_sender_avatars),
                                summary = stringResource(R.string.settings_notification_sender_avatars_summary),
                                checked = uiState.notificationSenderAvatars,
                                onCheckedChange = actions.onSetNotificationSenderAvatars,
                            )
                        },
                        CardItem("clearHistory") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_notification_clear_history),
                                summary = stringResource(R.string.settings_notification_clear_history_summary),
                                checked = uiState.notificationClearHistory,
                                onCheckedChange = actions.onSetNotificationClearHistory,
                            )
                        },
                        CardItem("suppressAtAll") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_notification_suppress_at_all),
                                summary = stringResource(R.string.settings_notification_suppress_at_all_summary),
                                checked = uiState.notificationSuppressAtAll,
                                onCheckedChange = actions.onSetNotificationSuppressAtAll,
                            )
                        },
                        if (uiState.notificationSuppressAtAll) {
                            CardItem("atAllExceptions") {
                                ArrowPreference(
                                    title = stringResource(R.string.settings_notification_at_all_exceptions),
                                    summary = stringResource(R.string.settings_notification_at_all_exceptions_summary),
                                    onClick = { navigator.push(Route.NotificationAtAllExceptions) },
                                    startAction = {
                                        Icon(
                                            imageVector = Icons.Filled.Group,
                                            contentDescription = null,
                                            modifier = Modifier.padding(end = 6.dp),
                                            tint = colorScheme.onBackground,
                                        )
                                    },
                                )
                            }
                        } else null,
                    ),
                )
                item(key = "note") {
                    MiuixText(
                        text = stringResource(R.string.settings_notification_options_summary),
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
