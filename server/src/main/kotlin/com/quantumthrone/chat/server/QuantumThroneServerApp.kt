package com.quantumthrone.chat.server

import com.quantumthrone.chat.server.external_api_clients.anthropic_api.AnthropicApiClient
import com.quantumthrone.chat.server.external_api_clients.openai_api.OpenAiApiClient
import com.quantumthrone.chat.server.handlers.GetModelsApiHandler
import com.quantumthrone.chat.server.handlers.SendMessagesApiHandler
import com.quantumthrone.chat.shared.SERVER_PORT
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing

fun main() {
    val anthropicApiKey = System.getenv("ANTHROPIC_API_KEY")
        ?: throw IllegalStateException("ANTHROPIC_API_KEY environment variable is not set")

    val openaiApiKey = System.getenv("OPENAI_API_KEY")
        ?: throw IllegalStateException("OPENAI_API_KEY environment variable is not set")

    embeddedServer(
        factory = Netty,
        port = SERVER_PORT,
        host = "0.0.0.0",
        module = { configureServer(anthropicApiKey, openaiApiKey) },
    ).start(wait = true)
}

fun Application.configureServer(anthropicApiKey: String, openaiApiKey: String) {

    // Настройка CORS
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Get)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }

    // Настройка JSON сериализации
    install(ContentNegotiation) {
        json()
    }

    val anthropicApiClient = AnthropicApiClient(anthropicApiKey)
    val openAiApiClient = OpenAiApiClient(openaiApiKey)
    val sendMessagesApiHandler = SendMessagesApiHandler(anthropicApiClient, openAiApiClient)
    val getModelsApiHandler = GetModelsApiHandler()

    routing {
        get("/") { call.respondText("Ktor: Hello from Ktor") }

        get("/models", getModelsApiHandler.handle())

        post("/api/sendMessages", sendMessagesApiHandler.handle())
    }
}
