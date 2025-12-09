package com.quantumthrone.chat.server.handlers

import com.quantumthrone.chat.server.external_api_clients.anthropic_api.AnthropicApiClient
import com.quantumthrone.chat.server.external_api_clients.anthropic_api.AnthropicApiRequest
import com.quantumthrone.chat.shared.server_api.ServerApi
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingHandler

class SendMessagesApiHandler(
    val anthropicApiClient: AnthropicApiClient,
) {

    fun handle(): RoutingHandler = {
        try {
            val serverApiRequest = call.receive<ServerApi.Send.Request>()

            val systemPrompt = serverApiRequest.systemPrompt
            val systemMessages = if (systemPrompt == null) {
                emptyList()
            } else {
                listOf(AnthropicApiRequest.SystemMessage(type = "text", text = systemPrompt))
            }

            val messages = serverApiRequest.messages.map { chatMessage ->
                AnthropicApiRequest.Message(
                    role = when (chatMessage.role) {
                        ServerApi.MessageRole.USER -> "user"
                        ServerApi.MessageRole.ASSISTANT -> "assistant"
                    },
                    content = chatMessage.content
                )
            }

            val request = AnthropicApiRequest(
                model = "claude-3-haiku-20240307",
                system = systemMessages,
                temperature = serverApiRequest.temperature,
                messages = messages,
                maxTokens = 1024
            )

            // Отправляем всю историю сообщений в Anthropic API
            val claudeResponse = anthropicApiClient.messages(request)

            val response = ServerApi.Send.Response(
                response = claudeResponse,
            )

            call.respond(response)
        } catch (e: Exception) {
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = ServerApi.Send.Response(
                    response = "Error: ${e.message}",
                )
            )
        }
    }
}
