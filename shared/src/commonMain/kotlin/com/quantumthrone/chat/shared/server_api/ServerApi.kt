package com.quantumthrone.chat.shared.server_api

import kotlinx.serialization.Serializable

interface ServerApi {
    interface Send {
        @Serializable
        data class Request(
            val systemPrompt: String?,
            val temperature: Float?,
            val messages: List<ChatMessage>
        )

        @Serializable
        data class Response(
            val response: String,
        )
    }

    // MODELS: =====================================================================================

    @Serializable
    data class ChatMessage(
        val role: MessageRole,
        val content: String,
    )

    @Serializable
    enum class MessageRole {
        USER,
        ASSISTANT
    }
}
