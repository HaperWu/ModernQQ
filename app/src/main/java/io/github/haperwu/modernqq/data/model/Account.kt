package io.github.haperwu.modernqq.data.model

import androidx.compose.runtime.Immutable

/** 当前已登录的 QQ 账号（多账号切换菜单用）。 */
@Immutable
data class AccountEntry(
    val name: String,
    /** QQ 号（uin）。 */
    val uin: String,
    val isCurrent: Boolean = false,
) {
    /** 菜单显示文案：用户名称(QQ号)。 */
    val displayName: String
        get() = "${name.ifBlank { uin }}($uin)"
}
