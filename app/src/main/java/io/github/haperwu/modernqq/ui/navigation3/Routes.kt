package io.github.haperwu.modernqq.ui.navigation3

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavKey

/**
 * Type-safe navigation keys for miuix-nav.
 * Each destination is a NavKey (data object/data class) and can be saved/restored in the back stack.
 */
@Serializable
sealed interface Route : NavKey, Parcelable {
    @Parcelize
    @Serializable
    data object Main : Route

    // ===================== 消息 =====================
    @Parcelize
    @Serializable
    data class ChatDetail(
        val chatId: String,
        /** 从聊天记录搜索点进来时：要定位的消息 seq / msgId（0 表示普通打开）。 */
        val jumpToSeq: Long = 0L,
        val jumpToMsgId: Long = 0L,
    ) : Route

    @Parcelize
    @Serializable
    data class ChatSearch(val chatId: String) : Route

    /** 全局搜索页（消息 / 联系人 / 群聊）；[keyword] 用于从数字菜单「找人/群」带词进入。 */
    @Parcelize
    @Serializable
    data class GlobalSearch(val keyword: String = "") : Route

    @Parcelize
    @Serializable
    data object AddFriend : Route

    /** 加好友验证页（从搜索结果点进来，填验证消息后发送请求）。 */
    @Parcelize
    @Serializable
    data class AddFriendVerify(
        val uid: String = "",
        val uin: Long = 0L,
        val name: String = "",
        val detail: String = "",
        val phone: String = "",
        val token: String = "",
    ) : Route

    /** 扫一扫：调系统相机拍照后识别二维码并跳转。 */
    @Parcelize
    @Serializable
    data object ScanQr : Route

    @Parcelize
    @Serializable
    data object CreateGroup : Route

    @Parcelize
    @Serializable
    data class ChatInfo(val chatId: String) : Route

    @Parcelize
    @Serializable
    data class ChatMembers(val chatId: String) : Route

    /** 群文件页（文件/文件夹列表、下载、管理）。 */
    @Parcelize
    @Serializable
    data class ChatFiles(
        val chatId: String,
        /** 当前打开的文件夹 id（空=根目录）。每个文件夹是一层独立页面，返回手势自然回到上一级。 */
        val folderId: String = "",
        val folderName: String = "",
    ) : Route

    @Parcelize
    @Serializable
    data class ChatNotice(val chatId: String) : Route

    @Parcelize
    @Serializable
    data class ChatNoticeDetail(val chatId: String, val noticeId: String) : Route

    /** 群助手二级页（消息列表群助手卡片进入，展示收进群助手的群列表）。 */
    @Parcelize
    @Serializable
    data object GroupAssistant : Route

    /** 转发流程里的群助手：先选收进群助手的群，再把消息转发到所选群。 */
    @Parcelize
    @Serializable
    data class ForwardGroupAssistant(
        val srcChatId: String,
        val msgIds: List<Long>,
        val preview: String = "",
    ) : Route

    @Parcelize
    @Serializable
    data class ChatImage(
        val imagePath: String,
        /** 会话 id（宿主取原图用；空=示例/无原图回退）。 */
        val chatId: String = "",
        /** 消息内核 msgId（0=未知/示例数据）。 */
        val msgId: Long = 0L,
        /** 图片元素 elementId（0=未知/示例数据）。 */
        val elementId: Long = 0L,
        /** true=从视频气泡直接进入混合查看器并定位到该视频页（仍可左右滑动切换图片/视频）。 */
        val isVideo: Boolean = false,
        /** 视频本地路径（为空时由播放页按 chatId/msgId/elementId 拉在线 URL）。 */
        val videoPath: String = "",
        val videoWidth: Int = 0,
        val videoHeight: Int = 0,
    ) : Route

    @Parcelize
    @Serializable
    data class ChatVideo(
        val videoPath: String,
        val thumbnailPath: String = "",
        val chatId: String = "",
        val msgId: Long = 0L,
        val elementId: Long = 0L,
        val videoWidth: Int = 0,
        val videoHeight: Int = 0,
    ) : Route

    @Parcelize
    @Serializable
    data class Forward(
        val srcChatId: String,
        val msgIds: List<Long>,
        /** 来源消息摘要（单条转发时展示在转发页顶部预览卡）；多选转发为空，仅显示条数。 */
        val preview: String = "",
        /** true=合并转发成一张聊天记录卡片；false=逐条转发。 */
        val merged: Boolean = false,
    ) : Route

    @Parcelize
    @Serializable
    data class ChatRecord(
        val chatId: String,
        val msgId: Long,
        val elementId: Long,
        /** 嵌套记录的父记录 msgId（0=未知/顶层记录）。 */
        val parentMsgId: Long = 0L,
        /** 最外层根记录 msgId（0=未知/顶层记录；嵌套时用于内核 getMultiMsg 组合）。 */
        val rootMsgId: Long = 0L,
    ) : Route

    // ===================== 联系人 =====================
    @Parcelize
    @Serializable
    data class ContactDetail(
        val contactId: String,
        val chatId: String = "",
        val uid: String = "",
        val uin: String = "",
    ) : Route

    @Parcelize
    @Serializable
    data object NewFriends : Route

    @Parcelize
    @Serializable
    data object GroupChats : Route

    /** 「其他」：服务号 + 机器人会话，对应原生联系人里的「其他」分类。 */
    @Parcelize
    @Serializable
    data object Others : Route

    /** 「服务号」聚合页：服务号目录（tim_60_0）进入，展示 QQ提醒等通知入口 + 服务号会话。 */
    @Parcelize
    @Serializable
    data object ServiceFolder : Route

    /** QQ提醒列表页：展示宿主提醒记录（好友生日等），替换原来点进去空白的会话页。 */
    @Parcelize
    @Serializable
    data object ReminderList : Route

    @Parcelize
    @Serializable
    data object Tags : Route

    /** 我加入的频道（数据来自宿主 GPS 服务）。 */
    @Parcelize
    @Serializable
    data object MyGuilds : Route

    /** 频道页（内嵌官方频道 H5，复用 QQ 内置浏览器登录态）。 */
    @Parcelize
    @Serializable
    data object Channels : Route

    @Parcelize
    @Serializable
    data object OfficialAccounts : Route

    // ===================== 我的 =====================
    @Parcelize
    @Serializable
    data object EditProfile : Route

    @Parcelize
    @Serializable
    data object Files : Route

    @Parcelize
    @Serializable
    data object Wallet : Route

    @Parcelize
    @Serializable
    data object Services : Route

    // ===================== 设置 =====================
    @Parcelize
    @Serializable
    data object Settings : Route

    /** 通知设置子页（「通知方式」选 ModernQQ 通知后进入；设置页「通知选项」常驻入口也进入）。 */
    @Parcelize
    @Serializable
    data object NotificationOptions : Route

    /** 「不推送 @全体成员」的例外群聊选择页。 */
    @Parcelize
    @Serializable
    data object NotificationAtAllExceptions : Route

    /** 卡片消息跳转外部应用设置页（开关 + 目标包名）。 */
    @Parcelize
    @Serializable
    data object CardJumpOptions : Route

    /** 链接转小程序卡片：模板管理（内置哔哩哔哩模板 + 自定义模板）。 */
    @Parcelize
    @Serializable
    data object LinkCardOptions : Route

    /** 自定义表情包设置页（开关、目录预建、显示与排序入口）。 */
    @Parcelize
    @Serializable
    data object ExternalStickerOptions : Route

    /** 自定义表情包「显示与排序」二级设置页（列数、使用次数排序、置顶表情）。 */
    @Parcelize
    @Serializable
    data object CustomStickerDisplay : Route

    @Parcelize
    @Serializable
    data object ColorPalette : Route

    @Parcelize
    @Serializable
    data object About : Route

    /** 示例页面索引：把各处「样例/演示」入口收拢成一个子菜单，避免首页直接落到某一页。 */
    @Parcelize
    @Serializable
    data object Samples : Route
}
