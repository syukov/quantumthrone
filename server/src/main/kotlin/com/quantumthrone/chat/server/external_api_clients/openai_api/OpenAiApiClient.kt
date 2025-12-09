package com.quantumthrone.chat.server.external_api_clients.openai_api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class OpenAiApiClient(private val openaiApiKey: String) {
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

    suspend fun chatCompletions(request: OpenAiApiRequest): OpenAiApiResponse {
        try {
            val httpResponse = client.post("https://api.openai.com/v1/chat/completions") {
                bearerAuth(openaiApiKey)
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            if (!httpResponse.status.isSuccess()) {
                val errorBody = httpResponse.body<String>()
                throw Exception("OpenAI API error (${httpResponse.status.value}): $errorBody")
            }

            return httpResponse.body()
        } catch (e: Exception) {
            throw Exception("Failed to communicate with OpenAI API: ${e.message}", e)
        }
    }

    fun close() {
        client.close()
    }
}
