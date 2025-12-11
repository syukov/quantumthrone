package com.quantumthrone.chat.webApp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.quantumthrone.chat.webApp.ui.screens.ChatScreenUI
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun App() {
    MaterialTheme {
        ChatScreenUI()
    }
}

@Preview
@Composable
fun Preview() {
    App()
}
