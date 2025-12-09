package com.quantumthrone.chat.server.constants

import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.shared.server_api.models.Vendor

object AvailableModels {
    val LIST = listOf(
        ModelInfo(vendor = Vendor.ANTHROPIC, name = "claude-3-haiku-20240307"),
        ModelInfo(vendor = Vendor.OPENAI, name = "gpt-4o"),
        ModelInfo(vendor = Vendor.OPENAI, name = "gpt-4o-mini"),
        ModelInfo(vendor = Vendor.OPENAI, name = "o1"),
        ModelInfo(vendor = Vendor.OPENAI, name = "o1-mini")
    )
}