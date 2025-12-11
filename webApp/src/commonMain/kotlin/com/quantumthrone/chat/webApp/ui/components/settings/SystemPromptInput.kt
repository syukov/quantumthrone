package com.quantumthrone.chat.webApp.ui.components.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SystemPromptInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        modifier = modifier.fillMaxWidth()
            .sizeIn(maxHeight = 300.dp),
        onValueChange = onValueChange,
        placeholder = { Text("No system prompt") },
        enabled = true,
    )
}
