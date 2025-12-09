package com.quantumthrone.chat.webApp.client.ktor

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess

actual suspend inline fun <reified RES> ktorGetRequest(
    urlString: String,
    ktorHttpClient: HttpClient,
): Result<RES> {
    return try {
        val httpResponse = ktorHttpClient.get(urlString)

        if (!httpResponse.status.isSuccess()) {
            val errorBody = httpResponse.body<String>()
            Result.failure(
                Exception("Server error (${httpResponse.status.value}): $errorBody")
            )
        } else {
            val response: RES = httpResponse.body()
            Result.success(response)
        }
    } catch (e: Exception) {
        Result.failure(
            Exception("Failed to make GET request: ${e.message}", e)
        )
    }
}
