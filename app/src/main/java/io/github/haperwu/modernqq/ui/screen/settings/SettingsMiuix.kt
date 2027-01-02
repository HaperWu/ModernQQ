package io.github.haperwu.modernqq.ui.screen.settings

import io.github.haperwu.modernqq.ui.component.miuix.hyper.CardItem
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopAppBar
import io.github.haperwu.modernqq.ui.component.miuix.hyper.groupedCardItems
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.rememberLazyListState
import io.github.haperwu.modernqq.ui.component.miuix.glass.LocalPageBackdrop
import io.github.haperwu.modernqq.ui.component.miuix.glass.rememberPageBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import io.github.haperwu.modernqq.ui.component.miuix.hyper.HyperTopBarGlassButton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route
import io.github.haperwu.modernqq.ui.theme.LocalEnableBlur
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 设置页（Miuix 风格）。
 * 只保留与 UI 有关的设置：界面风格、主题、关于。
 */
@Composable
fun SettingPagerMiuix(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    // Phase 2a：页面级 Glass 采样 backdrop；关闭模糊/设备不支持时为 null → 玻璃控件自动纯色回退。
    val backdrop = rememberPageBackdrop(enableBlur)

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.settings),
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        // 顶栏按钮跟随顶栏风格：HyperTopBarGlassButton 自动选择玻璃圆钮 / 普通 IconButton。
                        HyperTopBarGlassButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = MiuixIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.onSurface,
                            )
                        }
                    },
                )
            },
            // popupHost 使用 Scaffold 默认 MiuixPopupHost：GlassDropdownPreference 的玻璃下拉需要它。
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
                    // 采样层要早于 inset/padding：记录不透明底 + 列表内容（不含玻璃顶栏自身）。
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
                // HyperOS4 分组卡片（CardSegment/groupedCardItems）：圆角分段 + 黑缝防透出。
                groupedCardItems(
                    keyPrefix = "settingsAppearance",
                    outerTopPadding = 12.dp,
                    outerBottomPadding = 6.dp,
                    // 列表本身已有 12dp 水平 padding；这里再叠加默认 12dp 会变成 24dp 边距（偏大）。
                    outerHorizontalPadding = 0.dp,
                    items = listOfNotNull(
                        CardItem("uiMode") {
                            // Phase 2f：backdrop 可用时用 miuix-glass 玻璃下拉，否则回退旧 Overlay 弹层。
                            MiuixDropdownPreference(
                                title = stringResource(id = R.string.settings_ui_mode),
                                summary = stringResource(id = R.string.settings_ui_mode_summary),
                                items = UiMode.entries.map { it.name },
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.DisplaySettings,
                                        contentDescription = stringResource(id = R.string.settings_ui_mode),
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                selectedIndex = if (uiState.uiMode == UiMode.Material.value) 1 else 0,
                                backdrop = backdrop,
                                onSelectedIndexChange = actions.onSetUiModeIndex,
                            )
                        },
                        CardItem("theme") {
                            ArrowPreference(
                                title = stringResource(id = R.string.settings_theme),
                                summary = stringResource(id = R.string.settings_theme_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Palette,
                                        contentDescription = stringResource(id = R.string.settings_theme),
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                onClick = actions.onOpenTheme,
                            )
                        },
                        CardItem("doubleTapPlusOne") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_double_tap_plus_one),
                                summary = stringResource(R.string.settings_double_tap_plus_one_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.TouchApp,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.enableDoubleTapPlusOne,
                                onCheckedChange = actions.onSetDoubleTapPlusOne,
                            )
                        },
                        CardItem("chatTopBarAvatar") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_chat_top_bar_avatar),
                                summary = stringResource(R.string.settings_chat_top_bar_avatar_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.showChatTopBarAvatar,
                                onCheckedChange = actions.onSetShowChatTopBarAvatar,
                            )
                        },
                        CardItem("enablePokeAvatar") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_enable_poke_avatar),
                                summary = stringResource(R.string.settings_enable_poke_avatar_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.enablePokeAvatar,
                                onCheckedChange = actions.onSetEnablePokeAvatar,
                            )
                        },
                        CardItem("autoDeleteCameraPhoto") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_auto_delete_camera_photo),
                                summary = stringResource(R.string.settings_auto_delete_camera_photo_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.autoDeleteCameraPhoto,
                                onCheckedChange = actions.onSetAutoDeleteCameraPhoto,
                            )
                        },
                        CardItem("externalStickers") {
                            ArrowPreference(
                                title = stringResource(R.string.settings_external_stickers),
                                summary = stringResource(R.string.settings_external_stickers_summary),
                                onClick = actions.onOpenExternalStickers,
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Extension,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                            )
                        },
                        CardItem("linkCards") {
                            ArrowPreference(
                                title = stringResource(R.string.settings_link_cards),
                                summary = stringResource(R.string.settings_link_cards_summary),
                                onClick = actions.onOpenLinkCards,
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Link,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                            )
                        },
                        CardItem("cardAppJump") {
                            ArrowPreference(
                                title = stringResource(R.string.settings_card_app_jump),
                                summary = stringResource(R.string.settings_card_app_jump_summary),
                                onClick = actions.onOpenCardJumpOptions,
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                            )
                        },
                        CardItem("antiRecall") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_anti_recall),
                                summary = stringResource(R.string.settings_anti_recall_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.enableAntiRecall,
                                onCheckedChange = actions.onSetAntiRecall,
                            )
                        },
                        CardItem("viewSystemRaw") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_view_system_raw),
                                summary = stringResource(R.string.settings_view_system_raw_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Description,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.enableViewSystemRaw,
                                onCheckedChange = actions.onSetViewSystemRaw,
                            )
                        },
                        CardItem("nativeAlbumPicker") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_native_album_picker),
                                summary = stringResource(R.string.settings_native_album_picker_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Image,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.enableNativeAlbumPicker,
                                onCheckedChange = actions.onSetNativeAlbumPicker,
                            )
                        },
                        CardItem("showGroupMemberMeta") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_group_member_meta),
                                summary = stringResource(R.string.settings_group_member_meta_summary),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                checked = uiState.showGroupMemberMeta,
                                onCheckedChange = actions.onSetShowGroupMemberMeta,
                            )
                        },
                        CardItem("notificationMode") {
                            MiuixDropdownPreference(
                                title = stringResource(R.string.settings_notification_mode),
                                summary = stringResource(R.string.settings_notification_mode_summary),
                                items = listOf(
                                    stringResource(R.string.settings_notification_mode_modernqq),
                                    stringResource(R.string.settings_notification_mode_native),
                                ),
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 6.dp),
                                        tint = colorScheme.onBackground,
                                    )
                                },
                                selectedIndex = uiState.notificationMode,
                                backdrop = backdrop,
                                onSelectedIndexChange = { index ->
                                    actions.onSetNotificationMode(index)
                                    if (index == 0) actions.onOpenNotificationOptions()
                                },
                            )
                        },
                        if (uiState.notificationMode == 0) {
                            CardItem("notificationOptions") {
                                ArrowPreference(
                                    title = stringResource(R.string.settings_notification_options),
                                    summary = stringResource(R.string.settings_notification_options_summary),
                                    onClick = actions.onOpenNotificationOptions,
                                    startAction = {
                                        Icon(
                                            imageVector = Icons.Filled.Tune,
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
                    Text(
                        text = stringResource(R.string.settings_coming_soon),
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

/**
 * 设置页下拉设置项（Phase 2f）：
 * - backdrop 可用（模糊开启 + 设备支持 runtime shader）→ miuix-glass [GlassDropdownPreference]；
 * - 否则回退旧 [OverlayDropdownPreference]（Overlay 窗口弹层，兼容关闭模糊/低端机）。
 * 两者共用同一份 items/selectedIndex/回调，弹层行为与选中逻辑不变。
 */
@Composable
private fun MiuixDropdownPreference(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    backdrop: Backdrop?,
    startAction: @Composable (() -> Unit)? = null,
    summary: String? = null,
    onSelectedIndexChange: (Int) -> Unit,
) {
    if (backdrop != null && isRuntimeShaderSupported()) {
        GlassDropdownPreference(
            title = title,
            summary = summary,
            items = items,
            selectedIndex = selectedIndex,
            startAction = startAction,
            backdrop = backdrop,
            onSelectedIndexChange = onSelectedIndexChange,
        )
    } else {
        OverlayDropdownPreference(
            title = title,
            summary = summary,
            items = items,
            selectedIndex = selectedIndex,
            startAction = startAction,
            onSelectedIndexChange = onSelectedIndexChange,
        )
    }
}
