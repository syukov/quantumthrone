package com.quantumthrone.chat.webApp.viewmodel

import com.quantumthrone.chat.shared.server_api.models.ModelInfo

data class ChatScreenState(
    val chatItems: List<ChatItem> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSettingsPanelOpen: Boolean = true,
    val setting: ChatScreenSetting = ChatScreenSetting(),
)

data class ChatScreenSetting(
    val systemPrompt: String = "Ты дружелюбный ассистент",
    val temperature: String = "",
    val topK: String = "",
    val topP: String = "",
    val maxTokens: String = "",
    val userMessagesCountToSummarize: String = "",
    val availableModels: List<ModelInfo> = emptyList(),
    val selectedModel: ModelInfo? = null,
)


sealed interface ChatItem {
    val id: String

    data class UserMessage(
        override val id: String,
        val text: String,
    ) : ChatItem

    data class AssistantMessage(
        override val id: String,
        val text: String,
        val inputTokens: Int? = null,
        val outputTokens: Int? = null,
    ) : ChatItem

    data class DialogSummary(
        override val id: String,
        val text: String,
        val inputTokens: Int? = null,
        val outputTokens: Int? = null,
    ) : ChatItem

    data class DialogFinish(
        override val id: String,
    ) : ChatItem
}

