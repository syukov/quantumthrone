package com.quantumthrone.chat.webApp.client.ktor

import io.ktor.client.HttpClient

expect suspend inline fun <reified RES> ktorGetRequest(
    urlString: String,
    ktorHttpClient: HttpClient,
): Result<RES>
