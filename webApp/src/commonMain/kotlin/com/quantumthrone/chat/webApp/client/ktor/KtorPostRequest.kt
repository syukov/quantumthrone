package com.quantumthrone.chat.webApp.client.ktor

import io.ktor.client.HttpClient

expect suspend inline fun <reified REQ, reified RES> ktorPostRequest(
    urlString: String,
    ktorHttpClient: HttpClient,
    request: REQ,
): Result<RES>
