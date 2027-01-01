package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.sticker.StickerDisplayPrefs
import io.github.haperwu.modernqq.data.sticker.StickerDisplaySettings
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
import io.github.haperwu.modernqq.ui.component.material.SegmentedColumn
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
import io.github.haperwu.modernqq.ui.theme.LocalEnableBlur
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

/**
 * 自定义表情包「显示与排序」二级设置页：
 * - 每行显示列数：3 / 4 / 5 / 6 列（列数越多单格越小）；
 * - 按使用次数排序：常用表情自动排前面，可关闭；
 * - 置顶表情：在表情包内长按表情置顶/取消置顶，可关闭。
 */
@Composable
fun CustomStickerDisplayScreen() {
    val initial = remember { StickerDisplayPrefs.load() }
    var columns by remember { mutableIntStateOf(initial.gridColumns) }
    var sortByUsage by remember { mutableStateOf(initial.sortByUsage) }
    var pinEmojis by remember { mutableStateOf(initial.pinEmojis) }

    val onColumnsChange: (Int) -> Unit = { value ->
        columns = value
        StickerDisplayPrefs.setGridColumns(value)
    }
    val onSortByUsageChange: (Boolean) -> Unit = { enabled ->
        sortByUsage = enabled
        StickerDisplayPrefs.setSortByUsage(enabled)
    }
    val onPinEmojisChange: (Boolean) -> Unit = { enabled ->
        pinEmojis = enabled
        StickerDisplayPrefs.setPinEmojis(enabled)
    }

    when (LocalUiMode.current) {
        UiMode.Miuix -> CustomStickerDisplayMiuix(
            columns = columns,
            sortByUsage = sortByUsage,
            pinEmojis = pinEmojis,
            onColumnsChange = onColumnsChange,
            onSortByUsageChange = onSortByUsageChange,
            onPinEmojisChange = onPinEmojisChange,
        )
        UiMode.Material -> CustomStickerDisplayMaterial(
            columns = columns,
            sortByUsage = sortByUsage,
            pinEmojis = pinEmojis,
            onColumnsChange = onColumnsChange,
            onSortByUsageChange = onSortByUsageChange,
            onPinEmojisChange = onPinEmojisChange,
        )
    }
}

@Composable
private fun CustomStickerDisplayMaterial(
    columns: Int,
    sortByUsage: Boolean,
    pinEmojis: Boolean,
    onColumnsChange: (Int) -> Unit,
    onSortByUsageChange: (Boolean) -> Unit,
    onPinEmojisChange: (Boolean) -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.sticker_display_title)) },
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
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.sticker_display_columns),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(R.string.sticker_display_columns_summary),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StickerDisplaySettings.COLUMN_OPTIONS.forEach { option ->
                                    FilterChip(
                                        selected = columns == option,
                                        onClick = { onColumnsChange(option) },
                                        label = {
                                            Text(
                                                stringResource(
                                                    R.string.sticker_display_columns_option,
                                                    option,
                                                )
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.VerticalAlignTop,
                            title = stringResource(R.string.sticker_display_sort_usage),
                            summary = stringResource(R.string.sticker_display_sort_usage_summary),
                            checked = sortByUsage,
                            onCheckedChange = onSortByUsageChange,
                        )
                    },
                    {
                        SegmentedSwitchItem(
                            icon = Icons.Filled.PushPin,
                            title = stringResource(R.string.sticker_display_pin),
                            summary = stringResource(R.string.sticker_display_pin_summary),
                            checked = pinEmojis,
                            onCheckedChange = onPinEmojisChange,
                        )
                    },
                    {
                        Text(
                            text = stringResource(R.string.sticker_display_footer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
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
private fun CustomStickerDisplayMiuix(
    columns: Int,
    sortByUsage: Boolean,
    pinEmojis: Boolean,
    onColumnsChange: (Int) -> Unit,
    onSortByUsageChange: (Boolean) -> Unit,
    onPinEmojisChange: (Boolean) -> Unit,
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
                    title = stringResource(R.string.sticker_display_title),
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
                    keyPrefix = "stickerDisplay",
                    outerTopPadding = 12.dp,
                    outerBottomPadding = 6.dp,
                    outerHorizontalPadding = 0.dp,
                    items = listOf(
                        CardItem("columns") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    MiuixIcon(
                                        imageVector = Icons.Filled.GridView,
                                        contentDescription = null,
                                        tint = colorScheme.onSurface,
                                    )
                                    MiuixText(
                                        text = stringResource(R.string.sticker_display_columns),
                                        fontSize = 15.sp,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                                MiuixText(
                                    text = stringResource(R.string.sticker_display_columns_summary),
                                    fontSize = 12.sp,
                                    color = colorScheme.onSurfaceVariantSummary,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StickerDisplaySettings.COLUMN_OPTIONS.forEach { option ->
                                        val selected = columns == option
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (selected) colorScheme.primary
                                                    else colorScheme.surfaceContainerHigh
                                                )
                                                .clickable { onColumnsChange(option) }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            MiuixText(
                                                text = stringResource(
                                                    R.string.sticker_display_columns_option,
                                                    option,
                                                ),
                                                fontSize = 13.sp,
                                                color = if (selected) colorScheme.onPrimary
                                                else colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        CardItem("sortUsage") {
                            SwitchPreference(
                                title = stringResource(R.string.sticker_display_sort_usage),
                                summary = stringResource(R.string.sticker_display_sort_usage_summary),
                                checked = sortByUsage,
                                onCheckedChange = onSortByUsageChange,
                            )
                        },
                        CardItem("pinEmojis") {
                            SwitchPreference(
                                title = stringResource(R.string.sticker_display_pin),
                                summary = stringResource(R.string.sticker_display_pin_summary),
                                checked = pinEmojis,
                                onCheckedChange = onPinEmojisChange,
                            )
                        },
                        CardItem("footer") {
                            MiuixText(
                                text = stringResource(R.string.sticker_display_footer),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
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
