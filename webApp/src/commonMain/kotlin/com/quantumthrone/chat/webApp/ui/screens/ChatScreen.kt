package com.quantumthrone.chat.webApp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quantumthrone.chat.webApp.ui.components.MessageInput
import com.quantumthrone.chat.webApp.ui.components.MessageList
import com.quantumthrone.chat.webApp.ui.components.SettingsPanel
import com.quantumthrone.chat.webApp.viewmodel.ChatScreenViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
fun Preview() {
    MaterialTheme {
        ChatScreen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatScreenViewModel = viewModel { ChatScreenViewModel() }
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Показываем ошибки через Snackbar
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(message = error, withDismissAction = true)
            viewModel.clearError()
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Чат с ИИ") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    actions = {
                        Button(onClick = viewModel::clearHistory) {
                            Text("Очистить")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(onClick = viewModel::toggleSettingsPanel) {
                            Text("Настройки")
                        }
                    }
                )
            },
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            },
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Левая половина - чат
                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxSize()
                ) {
                    MessageList(
                        messages = state.messages,
                        isLoading = state.isLoading,
                        dialogSeparatorIndices = state.dialogSeparatorIndices,
                        onRepeatMessage = viewModel::onRepeatMessage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    MessageInput(
                        modifier = Modifier.fillMaxWidth(),
                        value = state.currentInput,
                        onValueChange = viewModel::onMessageChange,
                        onSend = viewModel::sendMessage,
                        enabled = !state.isLoading
                    )
                }
                if (state.isSettingsPanelOpen) {
                    // Правая половина - панель настроек
                    SettingsPanel(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        settings = state.setting,
                        availableModels = state.availableModels,
                        selectedModel = state.selectedModel,
                        onSystemPromptChange = viewModel::onSystemPromptChange,
                        onTemperatureChange = viewModel::onTemperatureChange,
                        onTopKChange = viewModel::onTopKChange,
                        onTopPChange = viewModel::onTopPChange,
                        onMaxTokensChange = viewModel::onMaxTokensChange,
                        onModelChange = viewModel::onModelChange,
                    )
                }
            }
        }
    }
}
