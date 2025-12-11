package com.quantumthrone.chat.webApp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quantumthrone.chat.webApp.ui.components.items.AssistantMessageItemUI
import com.quantumthrone.chat.webApp.ui.components.items.DialogFinishItemUI
import com.quantumthrone.chat.webApp.ui.components.items.DialogSummaryItemUI
import com.quantumthrone.chat.webApp.ui.components.items.UserMessageItemUI
import com.quantumthrone.chat.webApp.viewmodel.ChatItem

@Composable
fun ChatItemsListUI(
    items: List<ChatItem>,
    isLoading: Boolean,
    onRepeatMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Автопрокрутка к последнему сообщению
    LaunchedEffect(items.size) {
        if (items.isNotEmpty()) {
            listState.animateScrollToItem(items.size - 1)
        }
    }

    if (items.isEmpty() && !isLoading) {
        // Пустое состояние
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Начните диалог с ИИ ассистентом",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items.size) { index ->

                val item = items[index]

                when (item) {
                    is ChatItem.AssistantMessage -> {
                        AssistantMessageItemUI(item)
                    }

                    is ChatItem.UserMessage -> {
                        UserMessageItemUI(item, onRepeatMessage)
                    }

                    is ChatItem.DialogFinish -> {
                        DialogFinishItemUI()
                    }

                    is ChatItem.DialogSummary -> {
                        DialogSummaryItemUI(item)
                    }
                }
            }

            // Индикатор загрузки
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
