package com.quantumthrone.chat.webApp.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.quantumthrone.chat.webApp.storage.StoredChatState

@Composable
fun RestoreSessionDialog(
    storedState: StoredChatState,
    onRestore: () -> Unit,
    onStartNew: () -> Unit,
) {
    val messagesCount = storedState.chatItems.size

    AlertDialog(
        onDismissRequest = { /* Не закрывать по клику вне диалога */ },
        title = {
            Text(
                text = "Восстановить сессию?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = buildString {
                    append("Найдена сохраненная сессия:\n\n")
                    append("• Сообщений: $messagesCount\n")
                    if (storedState.currentInput.isNotEmpty()) {
                        append("• Есть незавершенное сообщение\n")
                    }
                    append("\nВосстановить предыдущую сессию или начать новую?")
                },
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onRestore) {
                Text(
                    text = "Восстановить",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onStartNew) {
                Text(text = "Начать заново")
            }
        }
    )
}
