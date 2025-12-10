package com.quantumthrone.chat.webApp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quantumthrone.chat.shared.server_api.models.ChatMessage
import com.quantumthrone.chat.shared.server_api.models.MessageRole
import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.shared.server_api.send_messages.RequestSendMessages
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

    init {
        loadModels()
    }

    private fun loadModels() {
        viewModelScope.launch {
            try {
                val result = apiClient.getModels()
                result.fold(
                    onSuccess = { response ->
                        val models = response.models
                        _state.update {
                            it.copy(
                                availableModels = models,
                                selectedModel = models.firstOrNull()
                            )
                        }
                    },
                    onFailure = { exception ->
                        println("ERROR: Failed to load models: ${exception.message}")
                        exception.printStackTrace()
                        _state.update {
                            it.copy(
                                error = "Не удалось загрузить список моделей: ${exception.message}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                println("ERROR: Exception while loading models: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun onSystemPromptChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(systemPrompt = text)) }
    }

    fun onTemperatureChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(temperature = text)) }
    }

    fun onTopKChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(topK = text)) }
    }

    fun onTopPChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(topP = text)) }
    }

    fun onMaxTokensChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(maxTokens = text)) }
    }

    fun onModelChange(model: ModelInfo) {
        _state.update { it.copy(selectedModel = model) }
    }

    fun onMessageChange(text: String) {
        _state.update { it.copy(currentInput = text) }
    }

    fun onRepeatMessage(messageText: String) {
        _state.update { it.copy(currentInput = messageText) }
    }

    fun toggleSettingsPanel() {
        _state.update { it.copy(isSettingsPanelOpen = !it.isSettingsPanelOpen) }
    }

    fun sendMessage() {
        val messageText = _state.value.currentInput.trim()
        val selectedModel = _state.value.selectedModel

        if (messageText.isEmpty() || _state.value.isLoading) {
            return
        }

        if (selectedModel == null) {
            _state.update { it.copy(error = "Модель не выбрана") }
            return
        }

        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true, error = null) }

                // Добавляем сообщение пользователя
                val userMessage = ChatScreenMessage(
                    id = generateMessageId(),
                    role = MessageRole.USER,
                    text = messageText,
                )
                _state.update {
                    it.copy(
                        messages = it.messages + userMessage,
                        currentInput = ""
                    )
                }

                val request = _state.value.run {
                    // Фильтруем сообщения: берем только те, что после последнего разделителя
                    val lastSeparatorIndex = dialogSeparatorIndices.lastOrNull()
                    val messagesToSend = if (lastSeparatorIndex != null) {
                        messages.drop(lastSeparatorIndex + 1)
                    } else {
                        messages
                    }

                    RequestSendMessages(
                        systemPrompt = setting.systemPrompt.takeIf { it.isNotBlank() },
                        temperature = setting.temperature.toFloatOrNull()
                            ?.takeIf { it in 0.0..1.0 },
                        topK = setting.topK.toIntOrNull()
                            ?.takeIf { it > 0 },
                        topP = setting.topP.toFloatOrNull()
                            ?.takeIf { it in 0.0..1.0 },
                        maxTokens = setting.maxTokens.toIntOrNull()
                            ?.takeIf { it > 0 },
                        messages = messagesToSend.map {
                            ChatMessage(
                                role = it.role,
                                content = it.text,
                            )
                        },
                        modelInfo = selectedModel
                    )
                }

                // Отправляем запрос к API с полной историей сообщений
                val result = apiClient.sendMessages(request)

                result.fold(
                    onSuccess = { response ->
                        // Добавляем ответ ассистента
                        val assistantMessage = ChatScreenMessage(
                            id = generateMessageId(),
                            role = MessageRole.ASSISTANT,
                            text = response.response,
                            inputTokens = response.inputTokens,
                            outputTokens = response.outputTokens,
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

    fun clearHistory() {
        _state.update { currentState ->
            // Добавляем текущий индекс последнего сообщения в список разделителей
            val lastMessageIndex = currentState.messages.size - 1
            if (lastMessageIndex >= 0) {
                currentState.copy(
                    dialogSeparatorIndices = currentState.dialogSeparatorIndices + lastMessageIndex
                )
            } else {
                currentState
            }
        }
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
