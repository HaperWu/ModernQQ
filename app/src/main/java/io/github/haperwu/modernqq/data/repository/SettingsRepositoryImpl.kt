package io.github.haperwu.modernqq.data.repository

import android.content.Context
import androidx.core.content.edit
import io.github.haperwu.modernqq.appContext
import io.github.haperwu.modernqq.ui.UiMode
import io.github.haperwu.modernqq.ui.theme.PaletteStyle
import io.github.haperwu.modernqq.ui.theme.ColorSpecVersion

private const val SETTINGS_PREFS = "settings"

/** 通知方式：0=ModernQQ 接管通知（默认），1=QQ 原生通知（设置页与 QqBridge 共享）。 */
const val KEY_NOTIFICATION_MODE = "notification_mode"
/** ModernQQ 通知历史消息条数（1-10，默认 5）。 */
const val KEY_NOTIFICATION_HISTORY_LIMIT = "notification_history_limit"
/** ModernQQ 通知是否带内联「回复」按钮/输入框（默认开）。 */
const val KEY_NOTIFICATION_QUICK_REPLY = "notification_quick_reply"
/** ModernQQ 通知是否显示为系统气泡（默认开，仍受系统气泡偏好约束）。 */
const val KEY_NOTIFICATION_BUBBLES = "notification_bubbles"
/** 群聊通知显示发送者 QQ 头像（默认开）。 */
const val KEY_NOTIFICATION_SENDER_AVATARS = "notification_sender_avatars"
/** 通知内回复后清除收到的历史消息（默认关）。 */
const val KEY_NOTIFICATION_CLEAR_HISTORY = "notification_clear_history"
/** 群聊 @全体成员 不推送通知（默认关）。 */
const val KEY_NOTIFICATION_SUPPRESS_AT_ALL = "notification_suppress_at_all"
/** 「不推送 @全体成员」的例外群聊 chatId（竖线分隔，默认空）。 */
const val KEY_NOTIFICATION_AT_ALL_EXCEPTIONS = "notification_at_all_exceptions"
/** 外部贴纸目录（TGStickersExported）开关（默认开）。 */
const val KEY_ENABLE_EXTERNAL_STICKERS = "enable_external_stickers"
/** 卡片消息点击后优先用指定包名 App 打开（默认关）。 */
const val KEY_CARD_APP_JUMP = "enable_card_app_jump"
/** 卡片跳转目标应用包名列表。 */
const val KEY_CARD_JUMP_PACKAGES = "card_jump_packages"
const val DEFAULT_CARD_JUMP_PACKAGES = "tv.danmaku.bili, com.bilibili.app.in, com.xingin.xhs"
/** 防撤回（在 ModernQQ 内保留被撤回的原消息）开关（默认关）。 */
const val KEY_ENABLE_ANTI_RECALL = "enable_anti_recall"
/** 查看系统消息原文开关（默认关）。 */
const val KEY_ENABLE_VIEW_SYSTEM_RAW = "enable_view_system_raw"
/** 聊天「相册」优先使用 QQ 原版半屏选图页开关（默认开）。 */
const val KEY_ENABLE_NATIVE_ALBUM_PICKER = "enable_native_album_picker"
/** 群成员等级、头衔与铭牌显示在用户名旁开关（默认开）。 */
const val KEY_SHOW_GROUP_MEMBER_META = "show_group_member_meta"
val NOTIFICATION_HISTORY_LIMITS = 1..10
const val NOTIFICATION_HISTORY_LIMIT_MIN = 1
const val NOTIFICATION_HISTORY_LIMIT_MAX = 10
const val DEFAULT_NOTIFICATION_HISTORY_LIMIT = 5

class SettingsRepositoryImpl : SettingsRepository {

    private val prefs by lazy {
        appContext().getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
    }

    override var uiMode: String
        get() = prefs.getString("ui_mode", UiMode.DEFAULT_VALUE) ?: UiMode.DEFAULT_VALUE
        set(value) = prefs.edit { putString("ui_mode", value) }

    override var themeMode: Int
        get() = prefs.getInt("color_mode", 0)
        set(value) = prefs.edit { putInt("color_mode", value) }

    override var miuixMonet: Boolean
        get() = prefs.getBoolean("miuix_monet", false)
        set(value) = prefs.edit { putBoolean("miuix_monet", value) }

    override var keyColor: Int
        get() = prefs.getInt("key_color", 0)
        set(value) = prefs.edit { putInt("key_color", value) }

    override var colorStyle: String
        get() = prefs.getString("color_style", PaletteStyle.TonalSpot.name) ?: PaletteStyle.TonalSpot.name
        set(value) = prefs.edit { putString("color_style", value) }

    override var colorSpec: String
        get() = prefs.getString("color_spec", ColorSpecVersion.SPEC_2025.name)
            ?: ColorSpecVersion.SPEC_2025.name
        set(value) = prefs.edit { putString("color_spec", value) }

    override var enablePredictiveBack: Boolean
        get() = prefs.getBoolean("enable_predictive_back", true)
        set(value) = prefs.edit { putBoolean("enable_predictive_back", value) }

    override var enableSwipeDismiss: Boolean
        get() = prefs.getBoolean("enable_swipe_dismiss", true)
        set(value) = prefs.edit { putBoolean("enable_swipe_dismiss", value) }

    override var enableDoubleBackExit: Boolean
        get() = prefs.getBoolean("enable_double_back_exit", false)
        set(value) = prefs.edit { putBoolean("enable_double_back_exit", value) }

    override var pagerInterceptionMode: Int
        get() = if (UiAppearanceRecovery.shouldUseSafeAppearance(appContext(), prefs)) {
            0
        } else {
            prefs.getInt("pager_interception_mode", 1)
        }
        set(value) {
            prefs.edit { putInt("pager_interception_mode", value.coerceIn(0, 2)) }
            UiAppearanceRecovery.onRiskySettingEdited(appContext(), prefs)
        }

    override var enableBlur: Boolean
        get() = prefs.getBoolean("enable_blur", false)
        set(value) = prefs.edit { putBoolean("enable_blur", value) }

    override var enableGaussianBlur: Boolean
        get() = prefs.getBoolean("enable_gaussian_blur", false)
        set(value) = prefs.edit { putBoolean("enable_gaussian_blur", value) }

    override var gaussianBlurRadius: Float
        get() = prefs.getFloat("gaussian_blur_radius", 25f).coerceIn(5f, 60f)
        set(value) = prefs.edit { putFloat("gaussian_blur_radius", value.coerceIn(5f, 60f)) }

    override var gaussianBlurAlpha: Float
        get() = prefs.getFloat("gaussian_blur_alpha", 0.87f).coerceIn(0.2f, 1f)
        set(value) = prefs.edit { putFloat("gaussian_blur_alpha", value.coerceIn(0.2f, 1f)) }

    override var enableFloatingBottomBar: Boolean
        get() = prefs.getBoolean("enable_floating_bottom_bar", false)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar", value) }

    override var enableFloatingBottomBarBlur: Boolean
        get() = !UiAppearanceRecovery.shouldUseSafeAppearance(appContext(), prefs) &&
            prefs.getBoolean("enable_floating_bottom_bar_blur", false)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar_blur", value) }

    override var enableLauncherFloatingToolbar: Boolean
        get() = prefs.getBoolean("enable_launcher_floating_toolbar", false)
        set(value) = prefs.edit { putBoolean("enable_launcher_floating_toolbar", value) }

    override var enableNavigationBadge: Boolean
        get() = prefs.getBoolean("enable_navigation_badge", true)
        set(value) = prefs.edit { putBoolean("enable_navigation_badge", value) }

    override var enableDoubleTapPlusOne: Boolean
        get() = prefs.getBoolean("enable_double_tap_plus_one", false)
        set(value) = prefs.edit { putBoolean("enable_double_tap_plus_one", value) }

    override var enablePokeAvatar: Boolean
        get() = prefs.getBoolean("enable_poke_avatar", false)
        set(value) = prefs.edit { putBoolean("enable_poke_avatar", value) }

    override var autoDeleteCameraPhoto: Boolean
        get() = prefs.getBoolean("auto_delete_camera_photo", true)
        set(value) = prefs.edit { putBoolean("auto_delete_camera_photo", value) }

    override var showChatTopBarAvatar: Boolean
        get() = prefs.getBoolean("show_chat_top_bar_avatar", true)
        set(value) = prefs.edit { putBoolean("show_chat_top_bar_avatar", value) }

    override var showTopAppBar: Boolean
        get() = prefs.getBoolean("show_top_app_bar", true)
        set(value) = prefs.edit { putBoolean("show_top_app_bar", value) }

    override var topAppBarStyle: Int
        get() = prefs.getInt("top_app_bar_style", 1)
        set(value) = prefs.edit { putInt("top_app_bar_style", value.coerceIn(0, 1)) }

    override var showNavigationBar: Boolean
        get() = prefs.getBoolean("show_navigation_bar", true)
        set(value) = prefs.edit { putBoolean("show_navigation_bar", value) }

    override var navigationBarMode: Int
        get() = prefs.getInt("navigation_bar_mode", 0)
        set(value) = prefs.edit { putInt("navigation_bar_mode", value.coerceIn(0, 2)) }

    override var floatingNavigationBarStyle: Int
        get() = if (UiAppearanceRecovery.shouldUseSafeAppearance(appContext(), prefs)) {
            0
        } else {
            prefs.getInt("floating_navigation_bar_style", 1)
        }
        set(value) {
            prefs.edit { putInt("floating_navigation_bar_style", value.coerceIn(0, 2)) }
            UiAppearanceRecovery.onRiskySettingEdited(appContext(), prefs)
        }

    override var floatingNavigationBarPosition: Int
        get() = prefs.getInt("floating_navigation_bar_position", 0)
        set(value) = prefs.edit { putInt("floating_navigation_bar_position", value.coerceIn(0, 2)) }

    override var navTransitionStyle: Int
        get() = prefs.getInt("nav_transition_style", 0)
        set(value) = prefs.edit { putInt("nav_transition_style", value.coerceIn(0, 1)) }

    override var navigationRailStyle: Int
        get() = prefs.getInt("navigation_rail_style", 0)
        set(value) = prefs.edit { putInt("navigation_rail_style", value.coerceIn(0, 1)) }

    override var navigationRailExpanded: Boolean
        get() = prefs.getBoolean("nav_rail_expanded", false)
        set(value) = prefs.edit { putBoolean("nav_rail_expanded", value) }

    override var pageScale: Float
        get() = prefs.getFloat("page_scale", 1.0f)
        set(value) = prefs.edit { putFloat("page_scale", value) }

    override var hideDesktopIcon: Boolean
        get() = prefs.getBoolean("hide_desktop_icon", false)
        set(value) = prefs.edit { putBoolean("hide_desktop_icon", value) }

    override var notificationMode: Int
        get() = prefs.getInt(KEY_NOTIFICATION_MODE, 0).coerceIn(0, 1)
        set(value) = prefs.edit { putInt(KEY_NOTIFICATION_MODE, value.coerceIn(0, 1)) }

    override var notificationHistoryLimit: Int
        get() = prefs.getInt(KEY_NOTIFICATION_HISTORY_LIMIT, DEFAULT_NOTIFICATION_HISTORY_LIMIT).let {
            if (it in NOTIFICATION_HISTORY_LIMITS) it else DEFAULT_NOTIFICATION_HISTORY_LIMIT
        }
        set(value) = prefs.edit {
            putInt(
                KEY_NOTIFICATION_HISTORY_LIMIT,
                if (value in NOTIFICATION_HISTORY_LIMITS) value else DEFAULT_NOTIFICATION_HISTORY_LIMIT,
            )
        }

    override var notificationQuickReply: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_QUICK_REPLY, true)
        set(value) = prefs.edit { putBoolean(KEY_NOTIFICATION_QUICK_REPLY, value) }

    override var notificationBubbles: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_BUBBLES, true)
        set(value) = prefs.edit { putBoolean(KEY_NOTIFICATION_BUBBLES, value) }

    override var notificationSenderAvatars: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_SENDER_AVATARS, true)
        set(value) = prefs.edit { putBoolean(KEY_NOTIFICATION_SENDER_AVATARS, value) }

    override var notificationClearHistory: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_CLEAR_HISTORY, false)
        set(value) = prefs.edit { putBoolean(KEY_NOTIFICATION_CLEAR_HISTORY, value) }

    override var notificationSuppressAtAll: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_SUPPRESS_AT_ALL, false)
        set(value) = prefs.edit { putBoolean(KEY_NOTIFICATION_SUPPRESS_AT_ALL, value) }

    override var notificationAtAllExceptions: Set<String>
        get() = prefs.getString(KEY_NOTIFICATION_AT_ALL_EXCEPTIONS, null)
            ?.split('|')
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
        set(value) = prefs.edit {
            putString(KEY_NOTIFICATION_AT_ALL_EXCEPTIONS, value.filter { it.isNotBlank() }.joinToString("|"))
        }

    override var enableExternalStickers: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_EXTERNAL_STICKERS, true)
        set(value) = prefs.edit { putBoolean(KEY_ENABLE_EXTERNAL_STICKERS, value) }

    override var enableCardAppJump: Boolean
        get() = prefs.getBoolean(KEY_CARD_APP_JUMP, false)
        set(value) = prefs.edit { putBoolean(KEY_CARD_APP_JUMP, value) }

    override var cardJumpPackages: String
        get() = prefs.getString(KEY_CARD_JUMP_PACKAGES, DEFAULT_CARD_JUMP_PACKAGES)
            ?: DEFAULT_CARD_JUMP_PACKAGES
        set(value) = prefs.edit { putString(KEY_CARD_JUMP_PACKAGES, value) }

    override var enableAntiRecall: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_ANTI_RECALL, false)
        set(value) = prefs.edit { putBoolean(KEY_ENABLE_ANTI_RECALL, value) }

    override var enableViewSystemRaw: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_VIEW_SYSTEM_RAW, false)
        set(value) = prefs.edit { putBoolean(KEY_ENABLE_VIEW_SYSTEM_RAW, value) }

    override var enableNativeAlbumPicker: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_NATIVE_ALBUM_PICKER, true)
        set(value) = prefs.edit { putBoolean(KEY_ENABLE_NATIVE_ALBUM_PICKER, value) }

    override var showGroupMemberMeta: Boolean
        get() = prefs.getBoolean(KEY_SHOW_GROUP_MEMBER_META, true)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_GROUP_MEMBER_META, value) }
}

/** 监听 UI 相关设置项的变化。 */
val UI_SETTINGS_KEYS = setOf(
    "color_mode",
    "key_color",
    "color_style",
    "color_spec",
    "page_scale",
    "enable_blur",
    "enable_gaussian_blur",
    "gaussian_blur_radius",
    "gaussian_blur_alpha",
    "enable_floating_bottom_bar",
    "enable_floating_bottom_bar_blur",
    "enable_launcher_floating_toolbar",
    "enable_navigation_badge",
    "show_top_app_bar",
    "top_app_bar_style",
    "show_navigation_bar",
    "navigation_bar_mode",
    "floating_navigation_bar_style",
    "floating_navigation_bar_position",
    "nav_transition_style",
    "navigation_rail_style",
    "enable_swipe_dismiss",
    "enable_double_back_exit",
    "pager_interception_mode",
    "ui_mode",
    "hide_desktop_icon",
)
