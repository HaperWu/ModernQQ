package io.github.haperwu.modernqq.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.linkcard.LinkCardTemplate
import io.github.haperwu.modernqq.data.linkcard.LinkCardTemplates
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.component.material.ExpressiveScaffold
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
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 链接转卡片设置页：
 * - 模板列表：内置哔哩哔哩模板 + 用户自定义模板（启用开关 / 点击编辑 / 删除）；
 * - 添加模板：名称、链接正则、小程序 AppID、页面路径，以及可选的标题/描述/封面/图标/网页链接模板；
 * - 恢复内置模板：误删内置模板后可一键加回。
 */
@Composable
fun LinkCardOptionsScreen() {
    var templates by remember { mutableStateOf(LinkCardTemplates.load()) }
    var editing by remember { mutableStateOf<LinkCardTemplate?>(null) }

    val onAdd: () -> Unit = { editing = LinkCardTemplates.newTemplate() }
    val onEdit: (LinkCardTemplate) -> Unit = { editing = it }
    val onToggle: (LinkCardTemplate, Boolean) -> Unit = { tpl, enabled ->
        LinkCardTemplates.upsert(tpl.copy(enabled = enabled))
        templates = LinkCardTemplates.load()
    }
    val onDelete: (LinkCardTemplate) -> Unit = { tpl ->
        LinkCardTemplates.delete(tpl.id)
        templates = LinkCardTemplates.load()
    }
    val onRestore: () -> Unit = {
        val current = LinkCardTemplates.load().toMutableList()
        if (current.none { it.id == LinkCardTemplates.BILIBILI_ID }) {
            current.add(0, LinkCardTemplates.bilibiliTemplate())
            LinkCardTemplates.save(current)
            templates = LinkCardTemplates.load()
        }
    }

    when (LocalUiMode.current) {
        UiMode.Miuix -> LinkCardOptionsMiuix(templates, onAdd, onEdit, onToggle, onDelete, onRestore)
        UiMode.Material -> LinkCardOptionsMaterial(templates, onAdd, onEdit, onToggle, onDelete, onRestore)
    }

    editing?.let { draft ->
        LinkCardTemplateDialog(
            initial = draft,
            onDismiss = { editing = null },
            onSave = { saved ->
                LinkCardTemplates.upsert(saved)
                templates = LinkCardTemplates.load()
                editing = null
            },
        )
    }
}

@Composable
private fun LinkCardOptionsMaterial(
    templates: List<LinkCardTemplate>,
    onAdd: () -> Unit,
    onEdit: (LinkCardTemplate) -> Unit,
    onToggle: (LinkCardTemplate, Boolean) -> Unit,
    onDelete: (LinkCardTemplate) -> Unit,
    onRestore: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.link_card_tpl_title)) },
                navigationIcon = { TopBarBackButton(onClick = { navigator.pop() }) },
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
            Text(
                text = stringResource(R.string.link_card_tpl_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            if (templates.isEmpty()) {
                Text(
                    text = stringResource(R.string.link_card_tpl_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
            templates.forEach { tpl ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { onEdit(tpl) }
                        .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tpl.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "AppID ${tpl.appId} · ${tpl.pagePath}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Switch(
                            checked = tpl.enabled,
                            onCheckedChange = { onToggle(tpl, it) },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { onDelete(tpl) }) {
                            Text(stringResource(R.string.link_card_tpl_delete))
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onAdd) {
                    Text(stringResource(R.string.link_card_tpl_add))
                }
                TextButton(onClick = onRestore) {
                    Text(stringResource(R.string.link_card_tpl_restore))
                }
            }
            Text(
                text = stringResource(R.string.link_card_tpl_builtin_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun LinkCardOptionsMiuix(
    templates: List<LinkCardTemplate>,
    onAdd: () -> Unit,
    onEdit: (LinkCardTemplate) -> Unit,
    onToggle: (LinkCardTemplate, Boolean) -> Unit,
    onDelete: (LinkCardTemplate) -> Unit,
    onRestore: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberPageBackdrop(enableBlur)

    val items = buildList {
        add(CardItem("summary") {
            MiuixText(
                text = stringResource(R.string.link_card_tpl_summary),
                fontSize = 12.sp,
                color = colorScheme.onSurfaceVariantSummary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        })
        if (templates.isEmpty()) {
            add(CardItem("empty") {
                MiuixText(
                    text = stringResource(R.string.link_card_tpl_empty),
                    fontSize = 13.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            })
        }
        templates.forEach { tpl ->
            add(CardItem("tpl_${tpl.id}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEdit(tpl) }
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        MiuixText(
                            text = tpl.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        MiuixText(
                            text = "AppID ${tpl.appId} · ${tpl.pagePath}",
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    MiuixSwitch(
                        checked = tpl.enabled,
                        onCheckedChange = { onToggle(tpl, it) },
                    )
                    MiuixText(
                        text = stringResource(R.string.link_card_tpl_delete),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .clickable { onDelete(tpl) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            })
        }
        add(CardItem("actions") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                MiuixText(
                    text = stringResource(R.string.link_card_tpl_add),
                    fontSize = 14.sp,
                    color = colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAdd() }
                        .padding(vertical = 8.dp),
                )
                MiuixText(
                    text = stringResource(R.string.link_card_tpl_restore),
                    fontSize = 14.sp,
                    color = colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRestore() }
                        .padding(vertical = 8.dp),
                )
                MiuixText(
                    text = stringResource(R.string.link_card_tpl_builtin_hint),
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariantSummary,
                )
            }
        })
    }

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            topBar = {
                HyperTopAppBar(
                    title = stringResource(R.string.link_card_tpl_title),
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
            androidx.compose.foundation.lazy.LazyColumn(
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
                    keyPrefix = "linkCardTpl",
                    outerTopPadding = 12.dp,
                    outerBottomPadding = 6.dp,
                    outerHorizontalPadding = 0.dp,
                    items = items,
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
private fun LinkCardTemplateDialog(
    initial: LinkCardTemplate,
    onDismiss: () -> Unit,
    onSave: (LinkCardTemplate) -> Unit,
) {
    var name by remember(initial.id) { mutableStateOf(initial.name) }
    var urlRegex by remember(initial.id) { mutableStateOf(initial.urlRegex) }
    var appId by remember(initial.id) { mutableStateOf(initial.appId) }
    var pagePath by remember(initial.id) { mutableStateOf(initial.pagePath) }
    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var desc by remember(initial.id) { mutableStateOf(initial.desc) }
    var picUrl by remember(initial.id) { mutableStateOf(initial.picUrl) }
    var iconUrl by remember(initial.id) { mutableStateOf(initial.iconUrl) }
    var webUrl by remember(initial.id) { mutableStateOf(initial.webUrl) }
    var enabled by remember(initial.id) { mutableStateOf(initial.enabled) }
    var error by remember(initial.id) { mutableStateOf<String?>(null) }

    val requiredMessage = stringResource(R.string.link_card_tpl_required)
    val badRegexMessage = stringResource(R.string.link_card_tpl_bad_regex)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial.name.isBlank()) R.string.link_card_tpl_new_title
                    else R.string.link_card_tpl_edit_title,
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_name),
                    hint = stringResource(R.string.link_card_tpl_name_hint),
                    value = name,
                    onChange = { name = it },
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_url_regex),
                    hint = stringResource(R.string.link_card_tpl_url_regex_hint),
                    value = urlRegex,
                    onChange = { urlRegex = it },
                    singleLine = false,
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_app_id),
                    hint = stringResource(R.string.link_card_tpl_app_id_hint),
                    value = appId,
                    onChange = { appId = it },
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_page_path),
                    hint = stringResource(R.string.link_card_tpl_page_path_hint),
                    value = pagePath,
                    onChange = { pagePath = it },
                )
                Text(
                    text = stringResource(R.string.link_card_tpl_fields_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = stringResource(R.string.link_card_tpl_fields_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_title_field),
                    hint = "",
                    value = title,
                    onChange = { title = it },
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_desc_field),
                    hint = "",
                    value = desc,
                    onChange = { desc = it },
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_pic_field),
                    hint = "",
                    value = picUrl,
                    onChange = { picUrl = it },
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_icon_field),
                    hint = "",
                    value = iconUrl,
                    onChange = { iconUrl = it },
                )
                TemplateField(
                    label = stringResource(R.string.link_card_tpl_web_field),
                    hint = "",
                    value = webUrl,
                    onChange = { webUrl = it },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.link_card_tpl_enabled),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                if (error != null) {
                    Text(
                        text = error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val candidate = initial.copy(
                    name = name.trim(),
                    urlRegex = urlRegex.trim(),
                    appId = appId.trim(),
                    pagePath = pagePath.trim(),
                    title = title.trim(),
                    desc = desc.trim(),
                    picUrl = picUrl.trim(),
                    iconUrl = iconUrl.trim(),
                    webUrl = webUrl.trim(),
                    enabled = enabled,
                )
                error = when {
                    candidate.name.isBlank() || candidate.urlRegex.isBlank() ||
                        candidate.appId.isBlank() || candidate.pagePath.isBlank() -> requiredMessage
                    runCatching { Regex(candidate.urlRegex) }.isFailure -> badRegexMessage
                    else -> null
                }
                if (error == null) onSave(candidate)
            }) {
                Text(stringResource(R.string.link_card_tpl_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.link_card_tpl_cancel))
            }
        },
    )
}

@Composable
private fun TemplateField(
    label: String,
    hint: String,
    value: String,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        supportingText = if (hint.isNotBlank()) {
            { Text(hint, style = MaterialTheme.typography.bodySmall) }
        } else {
            null
        },
        singleLine = singleLine,
        modifier = Modifier.fillMaxWidth(),
    )
}
