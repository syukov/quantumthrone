package com.quantumthrone.chat.webApp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quantumthrone.chat.shared.server_api.ServerApi
import com.quantumthrone.chat.webApp.client.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ChatScreenViewModel : ViewModel() {

    private val apiClient = ApiClient()

    private val _state = MutableStateFlow(ChatScreenState())
    val state: StateFlow<ChatScreenState> = _state.asStateFlow()

    fun onSystemPromptChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(systemPrompt = text)) }
    }

    fun onTemperatureChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(temperature = text)) }
    }

    fun onMessageChange(text: String) {
        _state.update { it.copy(currentInput = text) }
    }

    fun toggleSettingsPanel() {
        _state.update { it.copy(isSettingsPanelOpen = !it.isSettingsPanelOpen) }
    }

    fun sendMessage() {
        val messageText = _state.value.currentInput.trim()
        if (messageText.isEmpty() || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true, error = null) }

                // Добавляем сообщение пользователя
                val userMessage = ChatScreenMessage(
                    id = generateMessageId(),
                    role = ServerApi.MessageRole.USER,
                    text = messageText,
                )
                _state.update {
                    it.copy(
                        messages = it.messages + userMessage,
                        currentInput = ""
                    )
                }

                val request = _state.value.run {
                    ServerApi.Send.Request(
                        systemPrompt = setting.systemPrompt.takeIf { it.isNotBlank() },
                        temperature = setting.temperature.toFloatOrNull()
                            ?.takeIf { it in 0.0..1.0 },
                        messages = messages.map {
                            ServerApi.ChatMessage(
                                role = it.role,
                                content = it.text,
                            )
                        },
                    )
                }

                // Отправляем запрос к API с полной историей сообщений
                val result = apiClient.sendMessage(request)

                result.fold(
                    onSuccess = { response ->
                        // Добавляем ответ ассистента
                        val assistantMessage = ChatScreenMessage(
                            id = generateMessageId(),
                            role = ServerApi.MessageRole.ASSISTANT,
                            text = response.response,
                        )
                        _state.update {
                            it.copy(messages = it.messages + assistantMessage)
                        }
                    },
                    onFailure = { exception ->
                        println("ERROR: Failed to send message to API: ${exception.message}")
                        exception.printStackTrace()
                        _state.update {
                            it.copy(
                                error = exception.message
                                    ?: "Произошла ошибка при отправке сообщения"
                            )
                        }
                    }
                )
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun generateMessageId(): String {
        return Uuid.random().toHexString()
    }

    override fun onCleared() {
        super.onCleared()
        apiClient.close()
    }
}
