package io.github.haperwu.modernqq.data.sticker

import android.content.Context
import io.github.haperwu.modernqq.AppEnvironment

/**
 * 自定义表情包显示偏好：
 *
 * - [gridColumns]：表情网格每行显示列数（3~6，默认 4；列数越多单格越小）；
 * - [sortByUsage]：是否按使用次数从高到低排序；
 * - [pinEmojis]：是否启用置顶表情（长按表情置顶/取消置顶，置顶排在最前）。
 *
 * 存储在模块统一的 `settings` 偏好里：宿主进程拿到的是 [io.github.haperwu.modernqq.xposed.HostSettingsPrefs]，
 * 修改会自动同步回模块 App；独立 App 进程里直接读写自己的偏好。
 */
data class StickerDisplaySettings(
    val gridColumns: Int = DEFAULT_COLUMNS,
    val sortByUsage: Boolean = true,
    val pinEmojis: Boolean = true,
) {
    companion object {
        const val KEY_GRID_COLUMNS = "sticker_grid_columns"
        const val KEY_SORT_BY_USAGE = "sticker_sort_by_usage"
        const val KEY_PIN_EMOJIS = "sticker_pin_emojis"

        const val MIN_COLUMNS = 3
        const val MAX_COLUMNS = 6
        const val DEFAULT_COLUMNS = 4

        val COLUMN_OPTIONS = listOf(3, 4, 5, 6)
    }
}

object StickerDisplayPrefs {

    private const val SETTINGS_PREFS = "settings"

    private fun prefs() =
        AppEnvironment.context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)

    fun load(): StickerDisplaySettings = runCatching {
        val p = prefs()
        StickerDisplaySettings(
            gridColumns = p.getInt(
                StickerDisplaySettings.KEY_GRID_COLUMNS,
                StickerDisplaySettings.DEFAULT_COLUMNS,
            ).coerceIn(
                StickerDisplaySettings.MIN_COLUMNS,
                StickerDisplaySettings.MAX_COLUMNS,
            ),
            sortByUsage = p.getBoolean(StickerDisplaySettings.KEY_SORT_BY_USAGE, true),
            pinEmojis = p.getBoolean(StickerDisplaySettings.KEY_PIN_EMOJIS, true),
        )
    }.getOrDefault(StickerDisplaySettings())

    fun setGridColumns(columns: Int) {
        val value = columns.coerceIn(
            StickerDisplaySettings.MIN_COLUMNS,
            StickerDisplaySettings.MAX_COLUMNS,
        )
        runCatching {
            prefs().edit().putInt(StickerDisplaySettings.KEY_GRID_COLUMNS, value).apply()
        }
    }

    fun setSortByUsage(enabled: Boolean) {
        runCatching {
            prefs().edit().putBoolean(StickerDisplaySettings.KEY_SORT_BY_USAGE, enabled).apply()
        }
    }

    fun setPinEmojis(enabled: Boolean) {
        runCatching {
            prefs().edit().putBoolean(StickerDisplaySettings.KEY_PIN_EMOJIS, enabled).apply()
        }
    }
}
