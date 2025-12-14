package com.quantumthrone.chat.webApp.storage

import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.webApp.viewmodel.ChatItem
import com.quantumthrone.chat.webApp.viewmodel.ChatScreenSetting
import kotlinx.serialization.Serializable

/**
 * Сериализуемая версия ChatItem для сохранения в localStorage
 * Использует wrapper class вместо sealed interface для совместимости с Kotlin/WASM
 */
@Serializable
data class SerializableChatItem(
    val id: String,
    val type: ChatItemType,
    val text: String,
    val inputTokens: Int? = null,
    val outputTokens: Int? = null,
)

@Serializable
enum class ChatItemType {
    USER_MESSAGE,
    ASSISTANT_MESSAGE,
    DIALOG_SUMMARY,
    DIALOG_FINISH
}

/**
 * Сериализуемая версия настроек для сохранения в localStorage
 */
@Serializable
data class SerializableChatScreenSetting(
    val systemPrompt: String,
    val temperature: String,
    val topK: String,
    val topP: String,
    val maxTokens: String,
    val userMessagesCountToSummarize: String,
    val selectedModel: ModelInfo? = null,
)

/**
 * Сохраняемое состояние чата
 */
@Serializable
data class StoredChatState(
    val chatItems: List<SerializableChatItem>,
    val currentInput: String,
    val setting: SerializableChatScreenSetting,
)

/**
 * Конвертация ChatItem в SerializableChatItem
 */
fun ChatItem.toSerializable(): SerializableChatItem = when (this) {
    is ChatItem.UserMessage -> SerializableChatItem(
        id = id,
        type = ChatItemType.USER_MESSAGE,
        text = text,
    )

    is ChatItem.AssistantMessage -> SerializableChatItem(
        id = id,
        type = ChatItemType.ASSISTANT_MESSAGE,
        text = text,
        inputTokens = inputTokens,
        outputTokens = outputTokens,
    )

    is ChatItem.DialogSummary -> SerializableChatItem(
        id = id,
        type = ChatItemType.DIALOG_SUMMARY,
        text = text,
        inputTokens = inputTokens,
        outputTokens = outputTokens,
    )

    is ChatItem.DialogFinish -> SerializableChatItem(
        id = id,
        type = ChatItemType.DIALOG_FINISH,
        text = "", // DialogFinish не имеет текста
    )
}

/**
 * Конвертация SerializableChatItem в ChatItem
 */
fun SerializableChatItem.toChatItem(): ChatItem = when (type) {
    ChatItemType.USER_MESSAGE -> ChatItem.UserMessage(
        id = id,
        text = text,
    )

    ChatItemType.ASSISTANT_MESSAGE -> ChatItem.AssistantMessage(
        id = id,
        text = text,
        inputTokens = inputTokens,
        outputTokens = outputTokens,
    )

    ChatItemType.DIALOG_SUMMARY -> ChatItem.DialogSummary(
        id = id,
        text = text,
        inputTokens = inputTokens,
        outputTokens = outputTokens,
    )

    ChatItemType.DIALOG_FINISH -> ChatItem.DialogFinish(
        id = id,
    )
}

/**
 * Конвертация ChatScreenSetting в SerializableChatScreenSetting
 */
fun ChatScreenSetting.toSerializable(): SerializableChatScreenSetting =
    SerializableChatScreenSetting(
        systemPrompt = systemPrompt,
        temperature = temperature,
        topK = topK,
        topP = topP,
        maxTokens = maxTokens,
        userMessagesCountToSummarize = userMessagesCountToSummarize,
        selectedModel = selectedModel,
    )

/**
 * Конвертация SerializableChatScreenSetting в ChatScreenSetting
 * availableModels не сохраняется, т.к. загружается с сервера при инициализации
 */
fun SerializableChatScreenSetting.toChatScreenSetting(availableModels: List<ModelInfo>): ChatScreenSetting =
    ChatScreenSetting(
        systemPrompt = systemPrompt,
        temperature = temperature,
        topK = topK,
        topP = topP,
        maxTokens = maxTokens,
        userMessagesCountToSummarize = userMessagesCountToSummarize,
        availableModels = availableModels,
        selectedModel = selectedModel,
    )
