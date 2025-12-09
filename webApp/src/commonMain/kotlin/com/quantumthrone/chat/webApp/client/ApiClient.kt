package com.quantumthrone.chat.webApp.client

import com.quantumthrone.chat.shared.SERVER_PORT
import com.quantumthrone.chat.shared.server_api.get_models.ResponseGetModels
import com.quantumthrone.chat.shared.server_api.send_messages.RequestSendMessages
import com.quantumthrone.chat.shared.server_api.send_messages.ResponseSendMessages
import com.quantumthrone.chat.webApp.client.ktor.ktorGetRequest
import com.quantumthrone.chat.webApp.client.ktor.ktorHttpClient
import com.quantumthrone.chat.webApp.client.ktor.ktorPostRequest
import io.ktor.client.HttpClient

class ApiClient {
    private val ktorHttpClient: HttpClient = ktorHttpClient()
    private val baseUrl = "http://localhost:$SERVER_PORT"

    suspend fun getModels(): Result<ResponseGetModels> {
        return ktorGetRequest<ResponseGetModels>(
            urlString = "$baseUrl/models",
            ktorHttpClient = ktorHttpClient,
        )
    }

    suspend fun sendMessages(
        request: RequestSendMessages,
    ): Result<ResponseSendMessages> {
        return ktorPostRequest<RequestSendMessages, ResponseSendMessages>(
            urlString = "$baseUrl/api/sendMessages",
            ktorHttpClient = ktorHttpClient,
            request = request,
        )
    }

    fun close() {
        ktorHttpClient.close()
    }
}
