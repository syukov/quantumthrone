package com.quantumthrone.chat.server.constants

import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.shared.server_api.models.Vendor

object AvailableModels {
    val LIST = listOf(
        ModelInfo(vendor = Vendor.ANTHROPIC, name = "claude-3-haiku-20240307"),
        ModelInfo(vendor = Vendor.OPENAI, name = "chatgpt-4o"),
        ModelInfo(vendor = Vendor.OPENAI, name = "chatgpt-4o-mini"),
        ModelInfo(vendor = Vendor.OPENAI, name = "chatgpt-o1"),
        ModelInfo(vendor = Vendor.OPENAI, name = "chatgpt-o1-mini")
    )
}