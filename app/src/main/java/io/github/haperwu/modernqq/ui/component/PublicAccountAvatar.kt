package io.github.haperwu.modernqq.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val PublicAccountBlue = Color(0xFF0088FE)

/**
 * 公众号文件夹图标：按用户提供的 QQ 原生参考截图 `/sdcard/gzh.jpg`（`#0088FE` 蓝色圆形底 +
 * 白色圆角方形内页 + 两条 `#0088FE` 长短横线）绘制，Material / Miuix 共用。
 */
@Composable
fun PublicAccountAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val d = this.size.minDimension
        drawCircle(color = PublicAccountBlue, radius = d * 0.5f)

        val sqW = d * 0.48f
        val sqH = d * 0.46f
        val sqLeft = (d - sqW) * 0.5f + d * 0.012f
        val sqTop = (d - sqH) * 0.5f + d * 0.01f
        val corner = CornerRadius(sqW * 0.13f, sqW * 0.13f)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(sqLeft, sqTop),
            size = Size(sqW, sqH),
            cornerRadius = corner,
        )

        val barH = sqH * 0.072f
        val barR = CornerRadius(barH * 0.5f, barH * 0.5f)
        drawRoundRect(
            color = PublicAccountBlue,
            topLeft = Offset(sqLeft + sqW * 0.133f, sqTop + sqH * 0.18f),
            size = Size(sqW * 0.48f, barH),
            cornerRadius = barR,
        )
        drawRoundRect(
            color = PublicAccountBlue,
            topLeft = Offset(sqLeft + sqW * 0.133f, sqTop + sqH * 0.42f),
            size = Size(sqW * 0.32f, barH),
            cornerRadius = barR,
        )
    }
}
