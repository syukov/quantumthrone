package com.quantumthrone.chat.server.external_api_clients.anthropic_api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnthropicApiRequest(
    val model: String,
    val system: List<SystemMessage>,
    val messages: List<Message>,
    val temperature: Float?,
    @SerialName("top_k")
    val topK: Int?,
    @SerialName("top_p")
    val topP: Float?,
    @SerialName("max_tokens")
    val maxTokens: Int
) {
    @Serializable
    data class SystemMessage(
        val type: String,
        val text: String
    )

    @Serializable
    data class Message(
        val role: String,
        val content: String
    )
}


@Serializable
data class AnthropicApiResponse(
    val id: String,
    val type: String,
    val role: String,
    val content: List<ContentBlock>,
    val model: String,
    @SerialName("stop_reason")
    val stopReason: String? = null,
    val usage: Usage? = null
) {
    @Serializable
    data class ContentBlock(
        val type: String,
        val text: String
    )

    @Serializable
    data class Usage(
        @SerialName("input_tokens")
        val inputTokens: Int,
        @SerialName("output_tokens")
        val outputTokens: Int
    )
}
