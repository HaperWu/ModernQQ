package io.github.haperwu.modernqq.ui.screen.chat

import io.github.haperwu.modernqq.data.model.ChatItem

/**
 * 首页列表与服务号聚合页共享的会话归属与未读口径（issue #24）。
 *
 * 目标不变量：底栏「消息」未读数 = 首页列表（[homeVisibleChats]）上非免打扰未读徽标之和。
 * - 服务号 / 私聊机器人 / QQ提醒 被首页过滤，统一收进服务号聚合目录（tim_60_0）；
 * - 目录行（tim_60_0）未读由 [io.github.haperwu.modernqq.xposed.QqBridge.enrichServiceFolder]
 *   汇总子会话未读，底栏只对首页可见集合求和即可自然计入服务号未读，且不会与子会话重复累加；
 * - 公众号（chatType=30）归在「联系人 → 其他」，不在首页也不在服务号聚合页，不参与底栏「消息」计数。
 */

/** 与 [io.github.haperwu.modernqq.ui.screen.contacts.isPublicAccountChatItem] 同一口径的公众号判定。 */
fun isPublicAccountEntryChat(chat: ChatItem): Boolean =
    chat.id == "tim_30_0" ||
        chat.id.removePrefix("tim_").substringBefore('_') == "30" ||
        chat.avatarIcon == "public_account"

/** 服务号聚合页里的普通服务号行（排除公众号、机器人重复项按 id 去重）。 */
fun serviceFolderAccountChats(chats: List<ChatItem>): List<ChatItem> =
    chats.filter {
        it.isServiceAccount && !it.isGroup && !it.isServiceFolder && !it.isNotification &&
            !isPublicAccountEntryChat(it)
    }.distinctBy { it.id }

/** 服务号聚合页里的私聊机器人行。 */
fun serviceFolderRobotChats(chats: List<ChatItem>): List<ChatItem> =
    chats.filter {
        it.isRobot && !it.isGroup && !it.isServiceAccount && !it.isServiceFolder && !it.isNotification
    }.distinctBy { it.id }

/** 服务号聚合页里的 QQ提醒 伪会话（用于计算 QQ提醒 入口行未读）。 */
fun serviceFolderNotifChats(chats: List<ChatItem>): List<ChatItem> =
    chats.filter { it.isNotification }.distinctBy { it.id }

/** 首页实际显示的会话集合（与 [ChatViewModel] 首页过滤完全一致，供底栏未读计数复用）。 */
fun homeVisibleChats(chats: List<ChatItem>): List<ChatItem> =
    dedupeChatsById(chats).filterNot {
        it.id == ChannelEntryChatId || it.isNotification || it.isRobot ||
            (it.isServiceAccount && !it.isServiceFolder)
    }

/** 非免打扰未读求和。 */
private fun Iterable<ChatItem>.nonMutedUnreadSum(): Int =
    sumOf { chat -> if (chat.unreadCount > 0 && !chat.isMuted) chat.unreadCount else 0 }

/** 服务号聚合页「QQ提醒」入口行的未读数（非免打扰）。 */
fun serviceFolderReminderUnread(chats: List<ChatItem>): Int =
    serviceFolderNotifChats(chats).filter { !it.isMuted }.maxOfOrNull { it.unreadCount } ?: 0

/**
 * 收进服务号聚合目录的全部非免打扰子会话未读汇总：
 * QQ提醒 未读 + 普通服务号未读之和 + 私聊机器人未读之和。
 */
fun serviceFolderChildUnreadTotal(chats: List<ChatItem>): Int =
    serviceFolderReminderUnread(chats) +
        serviceFolderAccountChats(chats).nonMutedUnreadSum() +
        serviceFolderRobotChats(chats).nonMutedUnreadSum()

/** 底栏「消息」未读计数：与首页可见列表的非免打扰未读徽标严格一致。 */
fun bottomBarUnreadCount(chats: List<ChatItem>): Int =
    homeVisibleChats(chats).nonMutedUnreadSum()
