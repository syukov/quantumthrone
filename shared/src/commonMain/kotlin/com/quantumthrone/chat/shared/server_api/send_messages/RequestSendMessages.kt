package com.quantumthrone.chat.shared.server_api.send_messages

import com.quantumthrone.chat.shared.server_api.models.ChatMessage
import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import kotlinx.serialization.Serializable

@Serializable
data class RequestSendMessages(
    val systemPrompt: String?,
    val temperature: Float?,
    val messages: List<ChatMessage>,
    val modelInfo: ModelInfo
)