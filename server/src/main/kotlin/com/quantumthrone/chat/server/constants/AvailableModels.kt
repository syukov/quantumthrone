package com.quantumthrone.chat.server.constants

import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.shared.server_api.models.Vendor

object AvailableModels {
    val LIST = listOf(
        ModelInfo(vendor = Vendor.ANTHROPIC, name = "claude-3-haiku-20240307"),
        ModelInfo(vendor = Vendor.ANTHROPIC, name = "claude-haiku-4-5"),
        ModelInfo(vendor = Vendor.ANTHROPIC, name = "claude-opus-4-5-20251101"),
        ModelInfo(vendor = Vendor.OPENAI, name = "gpt-3.5-turbo"),
        ModelInfo(vendor = Vendor.OPENAI, name = "gpt-4o-mini"),
        ModelInfo(vendor = Vendor.OPENAI, name = "gpt-5-chat-latest"),
    )
}