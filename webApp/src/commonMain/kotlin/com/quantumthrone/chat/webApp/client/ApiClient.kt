package com.quantumthrone.chat.webApp.client

import com.quantumthrone.chat.shared.SERVER_PORT
import com.quantumthrone.chat.shared.server_api.ServerApi
import com.quantumthrone.chat.webApp.client.ktor.ktorHttpClient
import com.quantumthrone.chat.webApp.client.ktor.ktorPostRequest
import io.ktor.client.HttpClient

class ApiClient {
    private val ktorHttpClient: HttpClient = ktorHttpClient()
    private val baseUrl = "http://localhost:$SERVER_PORT"

    suspend fun sendMessage(
        request: ServerApi.Send.Request,
    ): Result<ServerApi.Send.Response> {
        return ktorPostRequest<ServerApi.Send.Request, ServerApi.Send.Response>(
            urlString = "$baseUrl/api/sendMessages",
            ktorHttpClient = ktorHttpClient,
            request = request,
        )
    }

    fun close() {
        ktorHttpClient.close()
    }
}
