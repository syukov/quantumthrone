package com.quantumthrone.chat.shared.server_api.get_models

import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import kotlinx.serialization.Serializable

@Serializable
data class ResponseGetModels(
    val models: List<ModelInfo>
)
