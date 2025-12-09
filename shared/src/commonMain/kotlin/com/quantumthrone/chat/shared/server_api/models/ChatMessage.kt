package com.quantumthrone.chat.shared.server_api.models

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
    val role: MessageRole,
    val content: String,
)