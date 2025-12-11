package com.quantumthrone.chat.webApp.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp

@Composable
fun MessageInputUI(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }

    // Запрашиваем фокус когда поле становится enabled
    LaunchedEffect(enabled) {
        if (enabled) {
            focusRequester.requestFocus()
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onKeyEvent { keyEvent ->
                    println("KeyEvent: type=${keyEvent.type}, key=${keyEvent.key}, meta=${keyEvent.isMetaPressed}, ctrl=${keyEvent.isCtrlPressed}")

                    if (keyEvent.type == KeyEventType.KeyDown &&
                        keyEvent.key == Key.Enter &&
                        (keyEvent.isMetaPressed || keyEvent.isCtrlPressed)
                    ) {
                        println("Cmd/Ctrl+Enter detected! enabled=$enabled, isNotBlank=${value.isNotBlank()}")
                        if (enabled && value.isNotBlank()) {
                            onSend()
                        }
                        true
                    } else {
                        false
                    }
                },
            placeholder = { Text("Введите сообщение...") },
            enabled = enabled
        )

        Button(
            shape = MaterialTheme.shapes.extraLarge,
            onClick = onSend,
            enabled = enabled && value.isNotBlank(),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text("Отправить")
        }
    }
}
