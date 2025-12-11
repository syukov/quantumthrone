package com.quantumthrone.chat.webApp.ui.components.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.webApp.viewmodel.ChatScreenSetting

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPanel(
    settings: ChatScreenSetting,
    modifier: Modifier = Modifier,
    onSystemPromptChange: (String) -> Unit,
    onTemperatureChange: (String) -> Unit,
    onTopKChange: (String) -> Unit,
    onTopPChange: (String) -> Unit,
    onMaxTokensChange: (String) -> Unit,
    onUserMessagesCountToSummarizeChange: (String) -> Unit,
    onModelChange: (ModelInfo) -> Unit,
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
                    text = "Temperature:"
                )
                OutlinedTextField(
                    modifier = Modifier.weight(2f).padding(start = 16.dp),
                    value = settings.temperature,
                    onValueChange = onTemperatureChange,
                    placeholder = { Text("0.0 ... 1.0") },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Top K:"
                )
                OutlinedTextField(
                    modifier = Modifier.weight(2f).padding(start = 16.dp),
                    value = settings.topK,
                    onValueChange = onTopKChange,
                    placeholder = { Text("0.0 ... 1.0") },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Top P:"
                )
                OutlinedTextField(
                    modifier = Modifier.weight(2f).padding(start = 16.dp),
                    value = settings.topP,
                    onValueChange = onTopPChange,
                    placeholder = { Text(">0") },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Max Tokens:"
                )
                OutlinedTextField(
                    modifier = Modifier.weight(2f).padding(start = 16.dp),
                    value = settings.maxTokens,
                    onValueChange = onMaxTokensChange,
                    placeholder = { Text("Default (1024)") },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Messages to Summarize:"
                )
                OutlinedTextField(
                    modifier = Modifier.weight(2f).padding(start = 16.dp),
                    value = settings.userMessagesCountToSummarize,
                    onValueChange = onUserMessagesCountToSummarizeChange,
                    placeholder = { Text("Default (2)") },
                )
            }

            // Model selector
            var expanded by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Model:"
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    modifier = Modifier.weight(1f).padding(start = 16.dp)
                ) {
                    OutlinedTextField(
                        value = settings.selectedModel?.let { "${it.vendor.name} / ${it.name}" }
                            ?: "",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        placeholder = { Text("Select model") },
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        settings.availableModels.forEach { model ->
                            DropdownMenuItem(
                                text = { Text("${model.vendor.name} / ${model.name}") },
                                onClick = {
                                    onModelChange(model)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
