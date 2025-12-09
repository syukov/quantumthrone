package com.quantumthrone.chat.shared.server_api.models

import kotlinx.serialization.Serializable

@Serializable
data class ModelInfo(
    val vendor: Vendor,
    val name: String
)
