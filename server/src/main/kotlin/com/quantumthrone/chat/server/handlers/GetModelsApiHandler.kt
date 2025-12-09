package com.quantumthrone.chat.server.handlers

import com.quantumthrone.chat.server.constants.AvailableModels
import com.quantumthrone.chat.shared.server_api.get_models.ResponseGetModels
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingHandler

class GetModelsApiHandler {

    fun handle(): RoutingHandler = {
        try {
            val response = ResponseGetModels(
                models = AvailableModels.LIST
            )
            call.respond(response)
        } catch (e: Exception) {
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = mapOf("error" to "Failed to fetch models: ${e.message}")
            )
        }
    }
}
