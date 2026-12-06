package io.github.haperwu.modernqq.ui.screen.chat

import android.content.Context
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * 附件面板的排序。
 *
 * 顺序按枚举名存进 SharedPreferences（`modernqq_attach_order`，逗号分隔），
 * 读到未知项直接忽略，新增的枚举项自动补到末尾，保证升级后不会丢项。
 */
internal object AttachOrder {
    private const val PREFS = "modernqq_attach_order"
    private const val KEY = "order"

    fun load(context: Context): List<ChatAttachAction> {
        val all = ChatAttachAction.entries
        val raw = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null)
            .orEmpty()
        if (raw.isBlank()) return all.toList()
        val saved = raw.split(',')
            .mapNotNull { name -> all.firstOrNull { it.name == name } }
            .distinct()
        // 补上本次版本新增、但存档里没有的动作。
        return saved + all.filterNot { it in saved }
    }

    fun save(context: Context, order: List<ChatAttachAction>) {
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, order.joinToString(",") { it.name })
            .apply()
    }
}

/** 面板里用：读取顺序 + 移动一项（并落盘）。 */
@Composable
internal fun rememberAttachOrder(): Pair<List<ChatAttachAction>, (Int, Int) -> Unit> {
    val context = LocalContext.current
    var order by remember { mutableStateOf(AttachOrder.load(context)) }
    val move: (Int, Int) -> Unit = { from, to ->
        if (from != to && from in order.indices && to in order.indices) {
            val next = order.toMutableList()
            val item = next.removeAt(from)
            next.add(to, item)
            order = next
            AttachOrder.save(context, next)
        }
    }
    return order to move
}

/**
 * 长按拖动排序：按下后按「跨过多少格」把当前项移动到目标下标。
 *
 * [index] 是这一项在**整个顺序表**里的下标（不是行/列），[columns] 是每行列数，
 * 所以竖直拖动 1 格 = 下标 ±columns、水平拖动 1 格 = ±1。
 */
@Composable
internal fun Modifier.attachReorder(
    index: Int,
    columns: Int,
    total: Int,
    cellWidthPx: Float,
    cellHeightPx: Float,
    onDraggingChange: (Boolean) -> Unit,
    onMove: (Int, Int) -> Unit,
): Modifier {
    val currentIndex by rememberUpdatedState(index)
    val draggingChange by rememberUpdatedState(onDraggingChange)
    val move by rememberUpdatedState(onMove)
    return this.pointerInput(columns, total) {
        var accum = Offset.Zero
        detectDragGesturesAfterLongPress(
            onDragStart = {
                accum = Offset.Zero
                draggingChange(true)
            },
            onDragEnd = { draggingChange(false) },
            onDragCancel = { draggingChange(false) },
            onDrag = { change, dragAmount ->
                change.consume()
                accum += dragAmount
                val colStep = (accum.x / cellWidthPx.coerceAtLeast(1f)).roundToInt()
                val rowStep = (accum.y / cellHeightPx.coerceAtLeast(1f)).roundToInt()
                val target = (currentIndex + rowStep * columns + colStep)
                    .coerceIn(0, (total - 1).coerceAtLeast(0))
                android.util.Log.i("ModernQQ", "attachDrag idx=$currentIndex target=$target accum=$accum col=$colStep row=$rowStep cw=$cellWidthPx ch=$cellHeightPx")
                if (target != currentIndex) {
                    move(currentIndex, target)
                    accum = Offset.Zero
                }
            },
        )
    }
}
