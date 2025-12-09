package com.quantumthrone.chat.webApp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.quantumthrone.chat.webApp.ui.screens.ChatScreen
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun App() {
    MaterialTheme {
        ChatScreen()
    }
}

@Preview
@Composable
fun Preview() {
    App()
}
