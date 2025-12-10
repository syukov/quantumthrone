package com.quantumthrone.chat.server.external_api_clients.openai_api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiApiRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Float?,
    @SerialName("top_p")
    val topP: Float?,
    @SerialName("max_tokens")
    val maxTokens: Int
) {
    @Serializable
    data class Message(
        val role: String,
        val content: String
    )
}

@Serializable
data class OpenAiApiResponse(
    val id: String,
    val model: String,
    val choices: List<Choice>,
    val usage: Usage? = null
) {
    @Serializable
    data class Choice(
        val index: Int,
        val message: Message,
        @SerialName("finish_reason")
        val finishReason: String? = null
    )

    @Serializable
    data class Message(
        val role: String,
        val content: String
    )

    @Serializable
    data class Usage(
        @SerialName("prompt_tokens")
        val promptTokens: Int,
        @SerialName("completion_tokens")
        val completionTokens: Int,
        @SerialName("total_tokens")
        val totalTokens: Int
    )
}
