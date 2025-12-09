package com.quantumthrone.chat.server.external_api_clients.anthropic_api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class AnthropicApiClient(private val anthropicApiKey: String) {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                explicitNulls = false
            })
        }
        install(Logging) {
            level = LogLevel.BODY
        }
    }

    suspend fun messages(request: AnthropicApiRequest): String {
        try {
            val httpResponse = client.post("https://api.anthropic.com/v1/messages") {
                header("x-api-key", anthropicApiKey)
                header("anthropic-version", "2023-06-01")
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            if (!httpResponse.status.isSuccess()) {
                val errorBody = httpResponse.body<String>()
                throw Exception("Anthropic server api error (${httpResponse.status.value}): $errorBody")
            }

            val response: AnthropicApiResponse = httpResponse.body()
            return response.content.firstOrNull()?.text ?: "No response from Anthropic server"
        } catch (e: Exception) {
            throw Exception("Failed to communicate with Anthropic server API: ${e.message}", e)
        }
    }

    fun close() {
        client.close()
    }
}
