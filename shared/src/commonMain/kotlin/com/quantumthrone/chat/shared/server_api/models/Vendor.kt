package com.quantumthrone.chat.shared.server_api.models

import kotlinx.serialization.Serializable

@Serializable
enum class Vendor {
    ANTHROPIC,
    OPENAI
}