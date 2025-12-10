package com.quantumthrone.chat.webApp.viewmodel

import com.quantumthrone.chat.shared.server_api.models.MessageRole
import com.quantumthrone.chat.shared.server_api.models.ModelInfo

data class ChatScreenState(
    val messages: List<ChatScreenMessage> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSettingsPanelOpen: Boolean = true,
    val setting: ChatScreenSetting = ChatScreenSetting(),
    val availableModels: List<ModelInfo> = emptyList(),
    val selectedModel: ModelInfo? = null,
    val dialogSeparatorIndices: List<Int> = emptyList() // Список индексов, после которых показывать разделители
)

data class ChatScreenSetting(
    val systemPrompt: String = "",
    val temperature: String = "",
    val topK: String = "",
    val topP: String = "",
    val maxTokens: String = "",
)

data class ChatScreenMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
    val inputTokens: Int? = null,
    val outputTokens: Int? = null,
)
