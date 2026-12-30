package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.haperwu.modernqq.data.model.ChatMessage

/**
 * 聊天消息头像双击回调（拍一拍）。
 * 由 ChatDetailScreen 在宿主模式下提供；独立 App 预览等场景为 null（双击不做事）。
 */
val LocalChatAvatarDoubleClick = staticCompositionLocalOf<((ChatMessage) -> Unit)?> { null }
