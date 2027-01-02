package io.github.haperwu.modernqq.ui.screen.chat

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haperwu.modernqq.data.model.ChatMember
import io.github.haperwu.modernqq.data.model.ChatMessage
import io.github.haperwu.modernqq.ui.component.rememberLocalImage
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val MEMBER_META_SETTINGS_FILE = "settings"

/**
 * 群成员等级/头衔/铭牌「显示在用户名旁」开关。
 * 监听 `settings` prefs（宿主下是全局单例 HostSettingsPrefs，写入时同步 notifyChanged），
 * 所以从设置页 pop 回群成员页或聊天页会立即重组，不依赖 Activity ON_RESUME。
 */
@Composable
internal fun rememberShowGroupMemberMeta(): Boolean {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(MEMBER_META_SETTINGS_FILE, Context.MODE_PRIVATE)
    }
    var enabled by remember(prefs) {
        mutableStateOf(runCatching { prefs.getBoolean("show_group_member_meta", true) }.getOrDefault(true))
    }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == null || key == "show_group_member_meta") {
                enabled = runCatching { prefs.getBoolean("show_group_member_meta", true) }.getOrDefault(true)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return enabled
}

/** 默认等级称号（无专属头衔时参考 QQ 原版灰色等级胶囊展示）。 */
internal fun groupLevelDefaultTitle(level: Int): String = when {
    level in 1..10 -> "青铜"
    level in 11..20 -> "白银"
    level in 21..30 -> "黄金"
    level in 31..40 -> "铂金"
    level in 41..50 -> "钻石"
    level > 50 -> "王者"
    else -> ""
}

private val SPECIAL_TITLE_PALETTE = listOf(
    Color(0xFF4FD6C8), // QQ 青绿
    Color(0xFFCE8AF2), // QQ 专属头衔紫
    Color(0xFF5B9BF8), // 蓝
    Color(0xFFF2A356), // 橙
    Color(0xFFF17EB5), // 粉
    Color(0xFF4ECB8D), // 绿
)

private fun specialTitleCapsuleColor(title: String): Color =
    SPECIAL_TITLE_PALETTE[Math.floorMod(title.hashCode(), SPECIAL_TITLE_PALETTE.size)]

private val DEFAULT_LEVEL_PILL_BG = Color(0xFFA3A5AC)

internal fun memberMetaCapsuleText(member: ChatMember): String {
    val lv = if (member.memberLevel > 0) "LV${member.memberLevel}" else ""
    val title = member.specialTitle.ifBlank { groupLevelDefaultTitle(member.memberLevel) }
    return listOf(lv, title).filter { it.isNotBlank() }.joinToString(" ")
}

private fun memberMetaCapsuleColor(member: ChatMember): Color =
    if (member.specialTitle.isNotBlank()) specialTitleCapsuleColor(member.specialTitle) else DEFAULT_LEVEL_PILL_BG

internal fun memberHasInlineMeta(member: ChatMember): Boolean =
    memberMetaCapsuleText(member).isNotBlank() || member.honorBadges.isNotEmpty()

/** 与 [toGroupRoleMap] 同一套 key 规则：uid / uin / "name:显示名"（名称仅兜底）。 */
internal fun List<ChatMember>.toGroupMemberMetaMap(): Map<String, ChatMember> = buildMap {
    for (member in this@toGroupMemberMetaMap) {
        if (member.uid.isNotBlank()) put(member.uid, member)
        if (member.uin.isNotBlank()) put(member.uin, member)
        if (member.name.isNotBlank()) putIfAbsent("name:${member.name}", member)
    }
}

internal fun ChatMessage.groupMemberMetaOf(metaMap: Map<String, ChatMember>): ChatMember? {
    if (metaMap.isEmpty()) return null
    senderUid.takeIf { it.isNotBlank() }?.let { metaMap[it]?.let { m -> return m } }
    senderUin.takeIf { it.isNotBlank() }?.let { metaMap[it]?.let { m -> return m } }
    metaMap["name:$senderName"]?.let { return it }
    return null
}

/** 参考 QQ 原版：等级 + 专属头衔合并在一个白字彩色圆角胶囊里（无专属头衔为灰底）。 */
@Composable
internal fun GroupMemberLevelCapsuleMaterial(member: ChatMember) {
    val label = memberMetaCapsuleText(member)
    if (label.isBlank()) return
    Surface(
        color = memberMetaCapsuleColor(member),
        contentColor = Color.White,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.widthIn(max = 110.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
        )
    }
}

@Composable
internal fun GroupMemberLevelCapsuleMiuix(member: ChatMember) {
    val label = memberMetaCapsuleText(member)
    if (label.isBlank()) return
    Box(
        modifier = Modifier
            .widthIn(max = 110.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(memberMetaCapsuleColor(member))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        top.yukonga.miuix.kmp.basic.Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MemberHonorIconsRow(
    member: ChatMember,
    iconSize: Dp,
    fallbackColor: Color,
    miuixText: Boolean,
) {
    val badges = member.honorBadges.take(3)
    if (badges.isEmpty()) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        badges.forEach { badge ->
            val bmp = rememberLocalImage(badge.iconPath, maxDimension = 64, retryWhileMissing = true)
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = badge.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(iconSize),
                )
            } else if (badge.name.isNotBlank()) {
                if (miuixText) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = badge.name,
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        color = fallbackColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 32.dp),
                    )
                } else {
                    Text(
                        text = badge.name,
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        color = fallbackColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 32.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun GroupMemberHonorIconsMaterial(member: ChatMember, iconSize: Dp = 14.dp) {
    MemberHonorIconsRow(member, iconSize, MaterialTheme.colorScheme.primary, miuixText = false)
}

@Composable
internal fun GroupMemberHonorIconsMiuix(member: ChatMember, iconSize: Dp = 14.dp) {
    MemberHonorIconsRow(member, iconSize, MiuixTheme.colorScheme.primary, miuixText = true)
}
