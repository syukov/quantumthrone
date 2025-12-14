package com.quantumthrone.chat.webApp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quantumthrone.chat.shared.server_api.models.ChatMessage
import com.quantumthrone.chat.shared.server_api.models.MessageRole
import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.shared.server_api.send_messages.RequestSendMessages
import com.quantumthrone.chat.webApp.client.ApiClient
import com.quantumthrone.chat.webApp.storage.LocalStorageRepository
import com.quantumthrone.chat.webApp.storage.Storage
import com.quantumthrone.chat.webApp.storage.StoredChatState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ChatScreenViewModel : ViewModel() {

    private val apiClient = ApiClient()
    private val storageRepository = LocalStorageRepository(Storage())

    private val _state = MutableStateFlow(ChatScreenState())
    val state: StateFlow<ChatScreenState> = _state.asStateFlow()

    private val _pendingRestoreState = MutableStateFlow<StoredChatState?>(null)
    val pendingRestoreState: StateFlow<StoredChatState?> = _pendingRestoreState.asStateFlow()

    init {
        println("ChatScreenViewModel: init")
        checkForStoredState()
        loadModels()
    }

    private fun checkForStoredState() {
        viewModelScope.launch {
            try {
                val result = storageRepository.loadState()
                result.fold(
                    onSuccess = { storedState ->
                        println("storedState=$storedState")
                        if (storedState != null) {
                            _pendingRestoreState.value = storedState
                        }
                    },
                    onFailure = { exception ->
                        println("ERROR: Failed to load stored state: ${exception.message}")
                        exception.printStackTrace()
                        // Очищаем поврежденное состояние
                        storageRepository.clearState()
                    }
                )
            } catch (e: Exception) {
                println("ERROR: Exception while checking stored state: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun restoreSession() {
        val storedState = _pendingRestoreState.value ?: return

        viewModelScope.launch {
            try {
                val restoredChatItems = storageRepository.restoreChatItems(storedState)
                val restoredSetting = storageRepository.restoreSetting(
                    storedState,
                    _state.value.setting.availableModels
                )

                _state.update {
                    it.copy(
                        chatItems = restoredChatItems,
                        currentInput = storedState.currentInput,
                        setting = restoredSetting
                    )
                }

                _pendingRestoreState.value = null
            } catch (e: Exception) {
                println("ERROR: Failed to restore session: ${e.message}")
                e.printStackTrace()
                _state.update {
                    it.copy(error = "Не удалось восстановить сессию: ${e.message}")
                }
                startNewSession()
            }
        }
    }

    fun startNewSession() {
        viewModelScope.launch {
            storageRepository.clearState()
            _pendingRestoreState.value = null
        }
    }

    private fun saveCurrentState() {
        viewModelScope.launch {
            try {
                val currentState = _state.value
                val res = storageRepository.saveState(
                    chatItems = currentState.chatItems,
                    currentInput = currentState.currentInput,
                    setting = currentState.setting
                )
                println("saveCurrentState res=$res")
            } catch (e: Exception) {
                println("ERROR: Failed to save state: ${e.message}")
                e.printStackTrace()
            }
        }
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
                                setting = it.setting.copy(
                                    availableModels = models,
                                    selectedModel = models.firstOrNull()
                                )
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
        saveCurrentState()
    }

    fun onTemperatureChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(temperature = text)) }
        saveCurrentState()
    }

    fun onTopKChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(topK = text)) }
        saveCurrentState()
    }

    fun onTopPChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(topP = text)) }
        saveCurrentState()
    }

    fun onMaxTokensChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(maxTokens = text)) }
        saveCurrentState()
    }

    fun onUserMessagesCountToSummarizeChange(text: String) {
        _state.update { it.copy(setting = it.setting.copy(userMessagesCountToSummarize = text)) }
        saveCurrentState()
    }

    fun onModelChange(model: ModelInfo) {
        _state.update { it.copy(setting = it.setting.copy(selectedModel = model)) }
        saveCurrentState()
    }

    fun onMessageChange(text: String) {
        _state.update { it.copy(currentInput = text) }
        saveCurrentState()
    }

    fun onRepeatMessage(messageText: String) {
        _state.update { it.copy(currentInput = messageText) }
    }

    fun toggleSettingsPanel() {
        _state.update { it.copy(isSettingsPanelOpen = !it.isSettingsPanelOpen) }
    }

    fun onSendMessageClick() {
        val messageText = _state.value.currentInput.trim()
        val selectedModel = _state.value.setting.selectedModel

        if (messageText.isEmpty() || _state.value.isLoading) {
            return
        }

        if (selectedModel == null) {
            _state.update { it.copy(error = "Модель не выбрана") }
            return
        }

        viewModelScope.launch {
            try {
                val userMessageCountFromLastSummarizing =
                    _state.value.currentDialogItemsFromLastSummarizing()
                        .filterIsInstance<ChatItem.UserMessage>()

                val countToSummarize =
                    _state.value.setting.userMessagesCountToSummarize.toIntOrNull() ?: Int.MAX_VALUE
                if (userMessageCountFromLastSummarizing.size >= countToSummarize) {
                    sendMessage(messageText, selectedModel, isSummarizing = true)
                }

                sendMessage(messageText, selectedModel, isSummarizing = false)
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }


    private suspend fun sendMessage(
        messageText: String,
        selectedModel: ModelInfo,
        isSummarizing: Boolean
    ) {
        val userMessage = ChatItem.UserMessage(
            id = randomId(),
            text = messageText,
        )

        _state.update {
            // Добавляем айтем с сообщением пользователя если это не summarizing сообщение
            val chatItems = if (isSummarizing) it.chatItems else it.chatItems + userMessage
            it.copy(
                chatItems = chatItems,
                currentInput = "", // Очищаем input
                isLoading = true, // Отображаем загрузку
                error = null // Очищаем ошибку
            )
        }

        val request = _state.value.run {
            // Фильтруем сообщения: берем только те, что после последнего разделителя
            val itemsToSend = currentDialogItemsFromLastSummarizing().let {
                if (isSummarizing) {
                    it + ChatItem.UserMessage(randomId(), SUMMARIZING_PROMPT)
                } else {
                    it
                }
            }

            val messagesToSend = itemsToSend.mapNotNull {
                when (it) {
                    is ChatItem.AssistantMessage -> ChatMessage(
                        role = MessageRole.ASSISTANT,
                        content = it.text,
                    )

                    is ChatItem.UserMessage -> ChatMessage(
                        role = MessageRole.USER,
                        content = it.text,
                    )

                    is ChatItem.DialogSummary -> ChatMessage(
                        role = MessageRole.ASSISTANT,
                        content = it.text,
                    )

                    is ChatItem.DialogFinish -> {
                        null
                    }
                }
            }

            RequestSendMessages(
                systemPrompt = if (isSummarizing) {
                    SUMMARIZING_SYSTEM_PROMPT
                } else {
                    setting.systemPrompt.takeIf { it.isNotBlank() }
                },
                temperature = setting.temperature.toFloatOrNull()
                    ?.takeIf { it in 0.0..1.0 },
                topK = setting.topK.toIntOrNull()
                    ?.takeIf { it > 0 },
                topP = setting.topP.toFloatOrNull()
                    ?.takeIf { it in 0.0..1.0 },
                maxTokens = setting.maxTokens.toIntOrNull()
                    ?.takeIf { it > 0 },
                messages = messagesToSend,
                modelInfo = selectedModel
            )
        }

        // Отправляем запрос к API с полной историей сообщений
        val result = apiClient.sendMessages(request)

        result.fold(
            onSuccess = { response ->
                // Добавляем ответ ассистента
                val responseMessage = if (isSummarizing) {
                    ChatItem.DialogSummary(
                        id = randomId(),
                        text = response.response,
                        inputTokens = response.inputTokens,
                        outputTokens = response.outputTokens,
                    )
                } else {
                    ChatItem.AssistantMessage(
                        id = randomId(),
                        text = response.response,
                        inputTokens = response.inputTokens,
                        outputTokens = response.outputTokens,
                    )
                }
                _state.update {
                    it.copy(chatItems = it.chatItems + responseMessage)
                }
                saveCurrentState()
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
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun finishDialog() {
        _state.update {
            it.copy(chatItems = it.chatItems + ChatItem.DialogFinish(randomId()))
        }
        saveCurrentState()
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun randomId(): String {
        return Uuid.random().toHexString()
    }

    override fun onCleared() {
        super.onCleared()
        apiClient.close()
    }
}


private fun ChatScreenState.currentDialogItems(): List<ChatItem> {
    val lastDialogFinishIndex =
        chatItems.indexOfLast { it is ChatItem.DialogFinish }.takeIf { it > 0 }

    return if (lastDialogFinishIndex != null) {
        chatItems.drop(lastDialogFinishIndex + 1)
    } else {
        chatItems
    }
}

private fun ChatScreenState.currentDialogItemsFromLastSummarizing(): List<ChatItem> {
    val currentDialogItems = currentDialogItems()

    val lastDialogSummaryIndex =
        currentDialogItems.indexOfLast { it is ChatItem.DialogFinish }.takeIf { it > 0 }

    return if (lastDialogSummaryIndex != null) {
        currentDialogItems.drop(lastDialogSummaryIndex)
    } else {
        currentDialogItems
    }
}
