package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.haperwu.modernqq.R
import io.github.haperwu.modernqq.data.linkcard.LinkCardCandidate
import io.github.haperwu.modernqq.ui.LocalUiMode
import io.github.haperwu.modernqq.ui.UiMode
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme as miuixColorScheme

/**
 * 输入栏上方的「发送小程序卡片」横条（与引用条同样的位置与展开动画）。
 * 识别到模板链接时弹出，点击整条即生成并发送卡片；右侧 × 可暂时收起当前链接的提示。
 */
@Composable
internal fun AnimatedLinkCardBar(
    candidate: LinkCardCandidate?,
    sending: Boolean,
    onSend: () -> Unit,
    onDismiss: () -> Unit,
) {
    // 退出动画期间 candidate 已置空，需要保留最后一条用于渲染内容。
    var lastCandidate by remember { mutableStateOf<LinkCardCandidate?>(null) }
    if (candidate != null) lastCandidate = candidate

    val motionScheme = MaterialTheme.motionScheme
    val sizeSpec: FiniteAnimationSpec<IntSize> = when (LocalUiMode.current) {
        UiMode.Miuix -> folmeSpring<IntSize>(damping = 1f, response = 0.35f)
        UiMode.Material -> motionScheme.fastSpatialSpec<IntSize>()
    }
    val offsetSpec: FiniteAnimationSpec<IntOffset> = when (LocalUiMode.current) {
        UiMode.Miuix -> folmeSpring<IntOffset>(damping = 1f, response = 0.35f)
        UiMode.Material -> motionScheme.fastSpatialSpec<IntOffset>()
    }

    AnimatedVisibility(
        visible = candidate != null,
        enter = expandVertically(animationSpec = sizeSpec, expandFrom = Alignment.Bottom) +
            slideInVertically(animationSpec = offsetSpec) { fullHeight -> fullHeight } +
            fadeIn(animationSpec = tween(durationMillis = 120)),
        exit = shrinkVertically(animationSpec = sizeSpec, shrinkTowards = Alignment.Bottom) +
            slideOutVertically(animationSpec = offsetSpec) { fullHeight -> fullHeight } +
            fadeOut(animationSpec = tween(durationMillis = 100)),
    ) {
        lastCandidate?.let { item ->
            when (LocalUiMode.current) {
                UiMode.Miuix -> LinkCardSuggestionBarMiuix(item, sending, onSend, onDismiss)
                UiMode.Material -> LinkCardSuggestionBarMaterial(item, sending, onSend, onDismiss)
            }
        }
    }
}

@Composable
private fun LinkCardSuggestionBarMiuix(
    candidate: LinkCardCandidate,
    sending: Boolean,
    onSend: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = miuixColorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceContainerHigh)
            .clickable(enabled = !sending) { onSend() }
            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixIcon(
            imageVector = Icons.Filled.Link,
            contentDescription = null,
            tint = cs.primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            MiuixText(
                text = if (sending) {
                    stringResource(R.string.link_card_sending)
                } else {
                    stringResource(R.string.link_card_bar_title, candidate.template.name)
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            MiuixText(
                text = candidate.rawUrl,
                fontSize = 11.sp,
                color = cs.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        MiuixIconButton(onClick = onDismiss) {
            MiuixIcon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = cs.onSurfaceVariantSummary,
            )
        }
    }
}

@Composable
private fun LinkCardSuggestionBarMaterial(
    candidate: LinkCardCandidate,
    sending: Boolean,
    onSend: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceContainerHigh)
            .clickable(enabled = !sending) { onSend() }
            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Link,
            contentDescription = null,
            tint = cs.primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (sending) {
                    stringResource(R.string.link_card_sending)
                } else {
                    stringResource(R.string.link_card_bar_title, candidate.template.name)
                },
                style = MaterialTheme.typography.labelMedium,
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = candidate.rawUrl,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
            )
        }
    }
}
