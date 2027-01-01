package io.github.haperwu.modernqq.ui.screen.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.haperwu.modernqq.data.model.ChatMessage
import io.github.haperwu.modernqq.xposed.DiagLog
import io.github.haperwu.modernqq.xposed.QqBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 语音消息转文字的 UI 状态：点击「文」触发内核转写，结果显示在气泡内。 */
internal class VoiceTranscriptState(
    val text: String,
    val loading: Boolean,
    val error: Boolean,
    val start: () -> Unit,
)

@Composable
internal fun rememberVoiceTranscriptState(message: ChatMessage): VoiceTranscriptState {
    val scope = rememberCoroutineScope()
    var text by remember(message.id) { mutableStateOf(message.voiceText) }
    var loading by remember(message.id) { mutableStateOf(false) }
    var error by remember(message.id) { mutableStateOf(false) }
    LaunchedEffect(message.id, message.voiceText) {
        if (message.voiceText.isNotBlank()) {
            text = message.voiceText
            error = false
        }
    }
    val start: () -> Unit = {
        if (!loading && text.isBlank()) {
            val msgId = message.chatRecordMsgId
            val elementId = message.chatRecordElementId
            if (QqBridge.isHost && msgId != 0L) {
                loading = true
                error = false
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        runCatching {
                            QqBridge.translateVoiceToText(message.chatId, msgId, elementId)
                        }.getOrNull()
                    }
                    loading = false
                    if (result.isNullOrBlank()) {
                        error = true
                    } else {
                        text = result
                    }
                }
            } else {
                DiagLog.record(
                    null,
                    "voice2text: skip host=${QqBridge.isHost} chat=${message.chatId} msgId=$msgId",
                )
                error = true
            }
        }
    }
    return VoiceTranscriptState(text, loading, error, start)
}
