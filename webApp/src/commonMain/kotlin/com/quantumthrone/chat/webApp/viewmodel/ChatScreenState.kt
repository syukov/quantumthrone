package com.quantumthrone.chat.webApp.viewmodel

import com.quantumthrone.chat.shared.server_api.ServerApi.MessageRole

data class ChatScreenState(
    val messages: List<ChatScreenMessage> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSettingsPanelOpen: Boolean = false,
    val setting: ChatScreenSetting = ChatScreenSetting()
)

data class ChatScreenSetting(
    val systemPrompt: String = "",
    val temperature: String = "",
)

data class ChatScreenMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
)
