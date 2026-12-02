package com.example.oneclient.feature.home.ui.carUi

import androidx.lifecycle.ViewModel
import com.example.oneclient.core.model.DiagnosticsMessage
import com.example.oneclient.core.model.RemoteDiagnosticsArgs
import com.example.oneclient.core.model.RemoteDiagnosticsDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CarUiState(
    val draft: String = "",
    val messages: List<DiagnosticsMessage> = RemoteDiagnosticsDemo.messages,
    val showConnectionLogs: Boolean = true,
)

/** 本地 UI 演示，不建立远程会话，也不向真实设备发送聊天消息。 */
class CarUiViewModel(val args: RemoteDiagnosticsArgs) : ViewModel() {
    private val _state = MutableStateFlow(CarUiState())
    val state = _state.asStateFlow()

    fun updateDraft(value: String) {
        _state.value = _state.value.copy(draft = value.take(RemoteDiagnosticsDemo.maxMessageLength))
    }

    fun sendMessage() {
        val current = _state.value
        val text = current.draft.trim()
        if (text.isEmpty()) return
        val message = DiagnosticsMessage(
            id = (current.messages.lastOrNull()?.id ?: -1) + 1,
            outgoing = true,
            text = text,
        )
        _state.value = current.copy(draft = "", messages = current.messages + message)
    }

    fun toggleConnectionLogs() {
        _state.value = _state.value.copy(showConnectionLogs = !_state.value.showConnectionLogs)
    }
}
