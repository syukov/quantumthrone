package com.quantumthrone.chat.webApp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quantumthrone.chat.webApp.viewmodel.ChatScreenSetting

@Composable
fun SettingsPanel(
    settings: ChatScreenSetting,
    modifier: Modifier = Modifier,
    onSystemPromptChange: (String) -> Unit,
    onTemperatureChange: (String) -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            SystemPromptInput(
                modifier = Modifier.fillMaxWidth(),
                value = settings.systemPrompt,
                onValueChange = onSystemPromptChange,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier = Modifier.weight(2f),
                    text = "Temperature:"
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f).padding(start = 16.dp),
                    value = settings.temperature,
                    onValueChange = onTemperatureChange,
                    placeholder = { Text("Default") },
                )
            }
        }
    }
}
