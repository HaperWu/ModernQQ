package io.github.haperwu.modernqq.data.model

import androidx.compose.runtime.Immutable

/**
 * 宿主「QQ提醒」记录（好友生日等由 QQ 提醒服务写入的记录）。
 *
 * 数据来自 QQ 宿主 `IQQReminderRecordFacadeApi.getMsgList(ACTIVATE_FRIENDS_UIN, uinType)`，
 * 由 `QqBridge.loadReminders()` 反射读取后映射成这个模型，供服务号聚合页 / 提醒列表页展示。
 */
@Immutable
data class ReminderItem(
    /** 提醒正文（如「近期有1位好友生日，祝福已为你备好!」）。 */
    val msg: String,
    /** 提醒时间（毫秒时间戳；QQ 原始值若为秒已换算成毫秒）。 */
    val timeMs: Long,
    /** 宿主记录的唯一序号（同一提醒去重用）。 */
    val uniseq: Long = 0L,
    /** 是否已读（宿主未提供已读状态时按已读处理，避免误报未读角标）。 */
    val read: Boolean = true,
)
