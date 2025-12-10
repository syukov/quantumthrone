package com.quantumthrone.chat.server.handlers

import com.quantumthrone.chat.server.external_api_clients.anthropic_api.AnthropicApiClient
import com.quantumthrone.chat.server.external_api_clients.anthropic_api.AnthropicApiRequest
import com.quantumthrone.chat.server.external_api_clients.openai_api.OpenAiApiClient
import com.quantumthrone.chat.server.external_api_clients.openai_api.OpenAiApiRequest
import com.quantumthrone.chat.shared.server_api.models.MessageRole
import com.quantumthrone.chat.shared.server_api.models.Vendor
import com.quantumthrone.chat.shared.server_api.send_messages.RequestSendMessages
import com.quantumthrone.chat.shared.server_api.send_messages.ResponseSendMessages
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingHandler

class SendMessagesApiHandler(
    val anthropicApiClient: AnthropicApiClient,
    val openAiApiClient: OpenAiApiClient,
) {

    fun handle(): RoutingHandler = {
        try {
            val serverApiRequest = call.receive<RequestSendMessages>()

            when (serverApiRequest.modelInfo.vendor) {
                Vendor.ANTHROPIC -> handleAnthropicRequest(call, serverApiRequest)
                Vendor.OPENAI -> handleOpenAiRequest(call, serverApiRequest)
            }
        } catch (e: Exception) {
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = ResponseSendMessages(
                    response = "Error: ${e.message}",
                )
            )
        }
    }

    private suspend fun handleAnthropicRequest(
        call: ApplicationCall,
        serverApiRequest: RequestSendMessages
    ) {
        val systemPrompt = serverApiRequest.systemPrompt
        val systemMessages = if (systemPrompt == null) {
            emptyList()
        } else {
            listOf(AnthropicApiRequest.SystemMessage(type = "text", text = systemPrompt))
        }

        val messages = serverApiRequest.messages.map { chatMessage ->
            AnthropicApiRequest.Message(
                role = when (chatMessage.role) {
                    MessageRole.USER -> "user"
                    MessageRole.ASSISTANT -> "assistant"
                },
                content = chatMessage.content
            )
        }

        val request = AnthropicApiRequest(
            model = serverApiRequest.modelInfo.name,
            system = systemMessages,
            temperature = serverApiRequest.temperature,
            topK = serverApiRequest.topK,
            topP = serverApiRequest.topP,
            messages = messages,
            maxTokens = serverApiRequest.maxTokens ?: 1024
        )

        // Отправляем всю историю сообщений в Anthropic API
        val claudeApiResponse = anthropicApiClient.messages(request)

        val response = ResponseSendMessages(
            response = claudeApiResponse.content.firstOrNull()?.text
                ?: "No response from Anthropic server",
            inputTokens = claudeApiResponse.usage?.inputTokens,
            outputTokens = claudeApiResponse.usage?.outputTokens,
        )

        call.respond(response)
    }

    private suspend fun handleOpenAiRequest(
        call: ApplicationCall,
        serverApiRequest: RequestSendMessages
    ) {
        val messages = mutableListOf<OpenAiApiRequest.Message>()

        // Добавляем системное сообщение, если оно есть
        val systemPrompt = serverApiRequest.systemPrompt
        if (systemPrompt != null) {
            messages.add(
                OpenAiApiRequest.Message(
                    role = "system",
                    content = systemPrompt
                )
            )
        }

        // Добавляем остальные сообщения
        messages.addAll(
            serverApiRequest.messages.map { chatMessage ->
                OpenAiApiRequest.Message(
                    role = when (chatMessage.role) {
                        MessageRole.USER -> "user"
                        MessageRole.ASSISTANT -> "assistant"
                    },
                    content = chatMessage.content
                )
            }
        )

        val request = OpenAiApiRequest(
            model = serverApiRequest.modelInfo.name,
            messages = messages,
            temperature = serverApiRequest.temperature,
            topP = serverApiRequest.topP,
            maxTokens = serverApiRequest.maxTokens ?: 1024
        )

        val openAiApiResponse = openAiApiClient.chatCompletions(request)

        val response = ResponseSendMessages(
            response = openAiApiResponse.choices.firstOrNull()?.message?.content
                ?: "No response from OpenAI",
            inputTokens = openAiApiResponse.usage?.promptTokens,
            outputTokens = openAiApiResponse.usage?.completionTokens,
        )

        call.respond(response)
    }
}
