package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.sticker.LegacyImportResult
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
import io.github.haperwu.modernqq.xposed.StickerPacks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 自定义表情包设置页：
 * - 开关：启用/关闭自定义表情包；
 * - 说明：把表情包文件夹放到指定目录即可，每个子文件夹是一个表情包；
 * - 根目录位于 QQ 的专属目录 `Android/data/com.tencent.mobileqq/files/ModernQQ/表情包`：
 *   宿主（QQ）进程可直接创建，独立 App 进程只展示路径，由 QQ 首次使用时自动创建。
 */
@Composable
fun ExternalStickerOptionsScreen() {
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var dirs by remember { mutableStateOf<List<String>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var importResult by remember { mutableStateOf<LegacyImportResult?>(null) }

    fun ensureDirs() {
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching { StickerPacks.ensureDirs() }.getOrNull()
            }
            failed = res == null || res.isEmpty()
            dirs = res.orEmpty()
        }
    }

    LaunchedEffect(Unit) { ensureDirs() }

    fun importLegacy() {
        if (importing) return
        importing = true
        importResult = null
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching { StickerPacks.importLegacyPacks() }.getOrNull()
            } ?: LegacyImportResult(LegacyImportResult.Status.WRITE_FAILED)
            importing = false
            importResult = res
        }
    }

    val importMessage: String? = when (val r = importResult) {
        null -> null
        else -> when (r.status) {
            LegacyImportResult.Status.NOT_HOST -> stringResource(R.string.sticker_import_not_host)
            LegacyImportResult.Status.NO_SOURCE -> stringResource(R.string.sticker_import_none)
            LegacyImportResult.Status.WRITE_FAILED -> stringResource(R.string.sticker_import_failed)
            LegacyImportResult.Status.DONE -> when {
                r.files == 0 && r.skipped > 0 ->
                    stringResource(R.string.sticker_import_all_skipped, r.skipped)
                r.skipped > 0 -> stringResource(
                    R.string.sticker_import_done_skipped,
                    r.packs,
                    r.files,
                    r.skipped,
                )
                else -> stringResource(R.string.sticker_import_done, r.packs, r.files)
            }
        }
    }

    val actions = SettingsScreenActions(
        onOpenTheme = {},
        onSetUiModeIndex = {},
        onSetDoubleTapPlusOne = {},
        onSetShowChatTopBarAvatar = {},
        onOpenNotificationOptions = {},
        onSetNotificationMode = {},
        onSetNotificationHistoryLimit = {},
        onSetNotificationQuickReply = {},
        onSetNotificationBubbles = {},
        onSetNotificationSenderAvatars = {},
        onSetNotificationClearHistory = {},
        onSetNotificationSuppressAtAll = {},
        onOpenNotificationAtAllExceptions = {},
        onOpenCardJumpOptions = {},
        onSetEnableExternalStickers = { enabled -> viewModel.setEnableExternalStickers(enabled) },
    )
    when (LocalUiMode.current) {
        UiMode.Miuix -> ExternalStickerOptionsMiuix(
            uiState, actions, dirs, failed, ::ensureDirs, importing, importMessage, ::importLegacy,
        )
        UiMode.Material -> ExternalStickerOptionsMaterial(
            uiState, actions, dirs, failed, ::ensureDirs, importing, importMessage, ::importLegacy,
        )
    }
}

@Composable
private fun ExternalStickerOptionsMaterial(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    dirs: List<String>?,
    failed: Boolean,
    onRecreateDirs: () -> Unit,
    importing: Boolean,
    importMessage: String?,
    onImportLegacy: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val targetPath = remember { StickerPacks.rootPath() }

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.external_sticker_title)) },
                navigationIcon = {
                    TopBarBackButton(onClick = { navigator.pop() })
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.systemBars.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.systemBars.only(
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
                        SegmentedSwitchItem(
                            icon = Icons.Filled.Extension,
                            title = stringResource(R.string.external_sticker_enable),
                            summary = stringResource(R.string.external_sticker_enable_summary),
                            checked = uiState.enableExternalStickers,
                            onCheckedChange = actions.onSetEnableExternalStickers,
                        )
                    },
                    {
                        SegmentedListItem(
                            onClick = { navigator.push(Route.CustomStickerDisplay) },
                            headlineContent = {
                                Text(stringResource(R.string.sticker_display_title))
                            },
                            supportingContent = {
                                Text(stringResource(R.string.sticker_display_summary))
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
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
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.sticker_import_title),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(R.string.sticker_import_summary),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onImportLegacy, enabled = !importing) {
                                Text(
                                    stringResource(
                                        if (importing) R.string.sticker_import_running
                                        else R.string.sticker_import_action,
                                    ),
                                )
                            }
                            if (importMessage != null) {
                                Text(
                                    text = importMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    {
                        Text(
                            text = stringResource(R.string.external_sticker_usage_tip),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    },
                    {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.external_sticker_dirs_title),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = targetPath,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            when {
                                dirs == null -> Text(
                                    text = stringResource(R.string.external_sticker_dirs_preparing),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                failed -> Text(
                                    text = stringResource(R.string.external_sticker_dirs_failed),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                else -> Text(
                                    text = stringResource(R.string.external_sticker_dirs_ready),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = onRecreateDirs) {
                                Text(stringResource(R.string.external_sticker_recreate))
                            }
                        }
                    },
                ),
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
private fun ExternalStickerOptionsMiuix(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    dirs: List<String>?,
    failed: Boolean,
    onRecreateDirs: () -> Unit,
    importing: Boolean,
    importMessage: String?,
    onImportLegacy: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)
    val targetPath = remember { StickerPacks.rootPath() }

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.external_sticker_title),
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
                    keyPrefix = "externalStickers",
                    outerTopPadding = 12.dp,
                    outerBottomPadding = 6.dp,
                    outerHorizontalPadding = 0.dp,
                    items = listOf(
                        CardItem("enable") {
                            SwitchPreference(
                                title = stringResource(R.string.external_sticker_enable),
                                summary = stringResource(R.string.external_sticker_enable_summary),
                                checked = uiState.enableExternalStickers,
                                onCheckedChange = actions.onSetEnableExternalStickers,
                            )
                        },
                        CardItem("display") {
                            ArrowPreference(
                                title = stringResource(R.string.sticker_display_title),
                                summary = stringResource(R.string.sticker_display_summary),
                                onClick = { navigator.push(Route.CustomStickerDisplay) },
                                startAction = {
                                    MiuixIcon(
                                        imageVector = Icons.Filled.PushPin,
                                        contentDescription = null,
                                        tint = colorScheme.onSurface,
                                    )
                                },
                            )
                        },
                        CardItem("importLegacy") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                MiuixText(
                                    text = stringResource(R.string.sticker_import_title),
                                    fontSize = 15.sp,
                                    color = colorScheme.onSurface,
                                )
                                MiuixText(
                                    text = stringResource(R.string.sticker_import_summary),
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary,
                                )
                                StickerActionButtonMiuix(
                                    text = stringResource(
                                        if (importing) R.string.sticker_import_running
                                        else R.string.sticker_import_action,
                                    ),
                                    onClick = onImportLegacy,
                                )
                                if (importMessage != null) {
                                    MiuixText(
                                        text = importMessage ?: "",
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                        },
                        CardItem("info") {
                            MiuixText(
                                text = stringResource(R.string.external_sticker_usage_tip),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        },
                        CardItem("dirs") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                MiuixText(
                                    text = stringResource(R.string.external_sticker_dirs_title),
                                    fontSize = 15.sp,
                                    color = colorScheme.onSurface,
                                )
                                MiuixText(
                                    text = targetPath,
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary,
                                )
                                when {
                                    dirs == null -> MiuixText(
                                        text = stringResource(R.string.external_sticker_dirs_preparing),
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariantSummary,
                                    )
                                    failed -> MiuixText(
                                        text = stringResource(R.string.external_sticker_dirs_failed),
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariantSummary,
                                    )
                                    else -> MiuixText(
                                        text = stringResource(R.string.external_sticker_dirs_ready),
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                                StickerActionButtonMiuix(
                                    text = stringResource(R.string.external_sticker_recreate),
                                    onClick = onRecreateDirs,
                                )
                            }
                        },
                    ),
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

@Composable
private fun StickerActionButtonMiuix(text: String, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        MiuixText(text = text, fontSize = 14.sp, color = colorScheme.primary)
    }
}
