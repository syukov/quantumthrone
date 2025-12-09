package com.quantumthrone.chat.webApp.client.ktor

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

actual suspend inline fun <reified REQ, reified RES> ktorPostRequest(
    urlString: String,
    ktorHttpClient: HttpClient,
    request: REQ,
): Result<RES> {
    return try {
        val httpResponse = ktorHttpClient.post(urlString) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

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
            Exception("Failed to make POST request: ${e.message}", e)
        )
    }
}
