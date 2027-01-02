package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.SegmentedColumn
import io.github.haperwu.modernqq.ui.component.material.SegmentedDropdownItem
import io.github.haperwu.modernqq.ui.component.material.SegmentedListItem
import io.github.haperwu.modernqq.ui.component.material.SegmentedSwitchItem
import io.github.haperwu.modernqq.ui.component.material.TopBarBackButton
import io.github.haperwu.modernqq.ui.component.material.expressiveTopAppBarColors
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route

/**
 * 设置页（Material 3 Expressive 风格）。
 * 只保留与 UI 有关的设置：界面风格、主题、关于。
 */
@Composable
fun SettingPagerMaterial(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.settings)) },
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
                        SegmentedDropdownItem(
                            icon = Icons.Filled.DisplaySettings,
                            title = stringResource(id = R.string.settings_ui_mode),
                            summary = stringResource(id = R.string.settings_ui_mode_summary),
                            items = UiMode.entries.map { it.name },
                            selectedIndex = if (uiState.uiMode == UiMode.Material.value) 1 else 0,
                            onItemSelected = actions.onSetUiModeIndex,
                        )
                    },
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenTheme,
                            headlineContent = { Text(stringResource(id = R.string.settings_theme)) },
                            supportingContent = {
                                Text(stringResource(id = R.string.settings_theme_summary))
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = stringResource(id = R.string.settings_theme),
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                )
                            },
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.TouchApp,
                            title = stringResource(id = R.string.settings_double_tap_plus_one),
                            summary = stringResource(id = R.string.settings_double_tap_plus_one_summary),
                            checked = uiState.enableDoubleTapPlusOne,
                            onCheckedChange = actions.onSetDoubleTapPlusOne,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.AccountCircle,
                            title = stringResource(id = R.string.settings_enable_poke_avatar),
                            summary = stringResource(id = R.string.settings_enable_poke_avatar_summary),
                            checked = uiState.enablePokeAvatar,
                            onCheckedChange = actions.onSetEnablePokeAvatar,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.AccountCircle,
                            title = stringResource(id = R.string.settings_chat_top_bar_avatar),
                            summary = stringResource(id = R.string.settings_chat_top_bar_avatar_summary),
                            checked = uiState.showChatTopBarAvatar,
                            onCheckedChange = actions.onSetShowChatTopBarAvatar,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Delete,
                            title = stringResource(id = R.string.settings_auto_delete_camera_photo),
                            summary = stringResource(id = R.string.settings_auto_delete_camera_photo_summary),
                            checked = uiState.autoDeleteCameraPhoto,
                            onCheckedChange = actions.onSetAutoDeleteCameraPhoto,
                        )
                    },
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenExternalStickers,
                            headlineContent = {
                                Text(stringResource(id = R.string.settings_external_stickers))
                            },
                            supportingContent = {
                                Text(stringResource(id = R.string.settings_external_stickers_summary))
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Extension,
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
                    },
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenLinkCards,
                            headlineContent = {
                                Text(stringResource(id = R.string.settings_link_cards))
                            },
                            supportingContent = {
                                Text(stringResource(id = R.string.settings_link_cards_summary))
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.Link,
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
                    },
                    {
                        SegmentedListItem(
                            onClick = actions.onOpenCardJumpOptions,
                            headlineContent = {
                                Text(stringResource(id = R.string.settings_card_app_jump))
                            },
                            supportingContent = {
                                Text(stringResource(id = R.string.settings_card_app_jump_summary))
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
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
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Shield,
                            title = stringResource(id = R.string.settings_anti_recall),
                            summary = stringResource(id = R.string.settings_anti_recall_summary),
                            checked = uiState.enableAntiRecall,
                            onCheckedChange = actions.onSetAntiRecall,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Description,
                            title = stringResource(id = R.string.settings_view_system_raw),
                            summary = stringResource(id = R.string.settings_view_system_raw_summary),
                            checked = uiState.enableViewSystemRaw,
                            onCheckedChange = actions.onSetViewSystemRaw,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Image,
                            title = stringResource(id = R.string.settings_native_album_picker),
                            summary = stringResource(id = R.string.settings_native_album_picker_summary),
                            checked = uiState.enableNativeAlbumPicker,
                            onCheckedChange = actions.onSetNativeAlbumPicker,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.AccountCircle,
                            title = stringResource(id = R.string.settings_group_member_meta),
                            summary = stringResource(id = R.string.settings_group_member_meta_summary),
                            checked = uiState.showGroupMemberMeta,
                            onCheckedChange = actions.onSetShowGroupMemberMeta,
                        )
                    },
                    {
                        SegmentedDropdownItem(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(id = R.string.settings_notification_mode),
                            summary = stringResource(id = R.string.settings_notification_mode_summary),
                            items = listOf(
                                stringResource(R.string.settings_notification_mode_modernqq),
                                stringResource(R.string.settings_notification_mode_native),
                            ),
                            selectedIndex = uiState.notificationMode,
                            onItemSelected = { index ->
                                actions.onSetNotificationMode(index)
                                if (index == 0) actions.onOpenNotificationOptions()
                            },
                        )
                    },
                    {
                        if (uiState.notificationMode == 0) {
                            SegmentedListItem(
                                onClick = actions.onOpenNotificationOptions,
                                headlineContent = {
                                    Text(stringResource(id = R.string.settings_notification_options))
                                },
                                supportingContent = {
                                    Text(stringResource(id = R.string.settings_notification_options_summary))
                                },
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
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
                text = stringResource(R.string.settings_coming_soon),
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

