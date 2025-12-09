package com.quantumthrone.chat.shared.server_api.models

import kotlinx.serialization.Serializable

@Serializable
enum class MessageRole {
    USER,
    ASSISTANT
}