package io.github.haperwu.modernqq.ui.screen.samples

import androidx.compose.runtime.Composable
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.navigation3.LocalNavigator
import io.github.haperwu.modernqq.ui.navigation3.Route

/**
 * 一条示例入口：标题文案 + 目标路由。
 *
 * 这里只放「在示例数据下也能打开」的页面，避免出现点进去空白的死入口。
 */
internal data class SampleEntry(
    val labelRes: Int,
    val route: Route,
)

/** 示例页面清单（顺序即展示顺序）。 */
internal val sampleEntries: List<SampleEntry> = listOf(
    SampleEntry(R.string.samples_chat, Route.ChatDetail("chat_project")),
    SampleEntry(R.string.samples_chat_info, Route.ChatInfo("chat_project")),
    SampleEntry(R.string.samples_contact, Route.ContactDetail("c_baba")),
    SampleEntry(R.string.profile_files, Route.Files),
    SampleEntry(R.string.profile_wallet, Route.Wallet),
    SampleEntry(R.string.profile_services, Route.Services),
    SampleEntry(R.string.tags_title, Route.Tags),
    SampleEntry(R.string.official_accounts_title, Route.OfficialAccounts),
    SampleEntry(R.string.samples_my_guilds, Route.MyGuilds),
    SampleEntry(R.string.samples_edit_profile, Route.EditProfile),
    SampleEntry(R.string.new_friends_title, Route.NewFriends),
    SampleEntry(R.string.group_chats_title, Route.GroupChats),
    SampleEntry(R.string.samples_color_palette, Route.ColorPalette),
    SampleEntry(R.string.profile_settings, Route.Settings),
    SampleEntry(R.string.profile_about, Route.About),
)

/**
 * 示例页面索引：把散落的「演示/样例」入口收拢成一个子菜单。
 *
 * 主界面固定从「消息」开始，示例页面只在这里按需进入。
 */
@Composable
fun SamplesScreen() {
    val navigator = LocalNavigator.current
    when (LocalUiMode.current) {
        UiMode.Miuix -> SamplesMiuix(onBack = { navigator.pop() }, onOpen = { navigator.push(it) })
        UiMode.Material -> SamplesMaterial(onBack = { navigator.pop() }, onOpen = { navigator.push(it) })
    }
}
