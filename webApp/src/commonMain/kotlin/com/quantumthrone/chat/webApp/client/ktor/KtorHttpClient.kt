package com.quantumthrone.chat.webApp.client.ktor

import io.ktor.client.HttpClient

expect fun ktorHttpClient(): HttpClient
