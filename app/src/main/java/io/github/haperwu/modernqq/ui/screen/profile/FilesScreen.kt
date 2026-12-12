package io.github.haperwu.modernqq.ui.screen.profile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.model.FileItem
import io.github.haperwu.modernqq.data.model.FileKind
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator

/**
 * 「我的文件」页：按 [LocalUiMode] 分发 Material / Miuix 两种界面风格。
 */
@Composable
fun FilesScreen() {
    val navigator = LocalNavigator.current
    when (LocalUiMode.current) {
        UiMode.Miuix -> FilesMiuix(onBack = { navigator.pop() })
        UiMode.Material -> FilesMaterial(onBack = { navigator.pop() })
    }
}

/** 文件行「更多」菜单动作（两套 UI 共用语义，图标各自映射）。 */
internal enum class FileMenuAction {
    Open,
    Forward,
    Locate,
    CopyName,
}

/** 一条「更多」菜单项：文案资源 + 动作。 */
internal data class FileMenuEntry(
    val labelRes: Int,
    val action: FileMenuAction,
)

/**
 * 文件行「更多」菜单项。
 *
 * 转发 / 查看来源聊天依赖消息定位信息（chatId + msgId），缺失时只保留打开与复制文件名。
 */
internal fun fileMenuEntries(file: FileItem): List<FileMenuEntry> = buildList {
    add(FileMenuEntry(R.string.files_menu_open, FileMenuAction.Open))
    if (file.chatId.isNotBlank() && file.msgId > 0L) {
        add(FileMenuEntry(R.string.files_menu_forward, FileMenuAction.Forward))
        add(FileMenuEntry(R.string.files_menu_locate, FileMenuAction.Locate))
    }
    add(FileMenuEntry(R.string.files_menu_copy_name, FileMenuAction.CopyName))
}

/** 文件时间分组：今天 / 昨天 / 更早。 */
internal enum class FileSection(val labelRes: Int) {
    TODAY(R.string.files_today),
    YESTERDAY(R.string.files_yesterday),
    EARLIER(R.string.files_earlier),
}

/** 根据 [FileItem.timeLabel] 前缀判断所属分组。 */
internal fun fileSectionOf(timeLabel: String, todayLabel: String, yesterdayLabel: String): FileSection =
    when {
        timeLabel.startsWith(todayLabel) -> FileSection.TODAY
        timeLabel.startsWith(yesterdayLabel) -> FileSection.YESTERDAY
        else -> FileSection.EARLIER
    }

/** 按「今天 → 昨天 → 更早」分组，保持组内原有顺序并丢弃空分组。 */
internal fun groupFiles(
    files: List<FileItem>,
    todayLabel: String,
    yesterdayLabel: String,
): List<Pair<FileSection, List<FileItem>>> = FileSection.entries.mapNotNull { section ->
    val sectionFiles = files.filter { fileSectionOf(it.timeLabel, todayLabel, yesterdayLabel) == section }
    if (sectionFiles.isEmpty()) null else section to sectionFiles
}

/** 文件类型 → 图标（两种界面风格共用）。 */
internal fun fileKindIcon(kind: FileKind): ImageVector = when (kind) {
    FileKind.DOC -> Icons.Rounded.Description
    FileKind.PDF -> Icons.Rounded.PictureAsPdf
    FileKind.IMAGE -> Icons.Rounded.Image
    FileKind.VIDEO -> Icons.Rounded.VideoFile
    FileKind.ZIP -> Icons.Rounded.FolderZip
    FileKind.APK -> Icons.Rounded.Android
    FileKind.MUSIC -> Icons.Rounded.Audiotrack
    FileKind.OTHER -> Icons.Rounded.InsertDriveFile
}

/** 文件行副标题信息：大小 · 时间 · 来源。 */
internal fun fileMeta(file: FileItem): String = buildList {
    if (file.size.isNotBlank()) add(file.size)
    if (file.timeLabel.isNotBlank()) add(file.timeLabel)
    if (file.from.isNotBlank()) add(file.from)
}.joinToString(" · ")
