package com.quantumthrone.chat.shared.server_api.send_messages

import kotlinx.serialization.Serializable

@Serializable
data class ResponseSendMessages(
    val response: String,
    val inputTokens: Int? = null,
    val outputTokens: Int? = null,
)