package com.quantumthrone.chat.webApp.storage

import com.quantumthrone.chat.shared.server_api.models.ModelInfo
import com.quantumthrone.chat.webApp.viewmodel.ChatItem
import com.quantumthrone.chat.webApp.viewmodel.ChatScreenSetting
import kotlinx.serialization.json.Json

/**
 * Репозиторий для работы с localStorage браузера
 */
class LocalStorageRepository(
    private val storage: Storage
) {
    companion object {
        private const val STORAGE_KEY = "quantumthrone_chat_state"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    /**
     * Сохранить текущее состояние чата
     */
    fun saveState(
        chatItems: List<ChatItem>,
        currentInput: String,
        setting: ChatScreenSetting
    ): Result<Unit> = try {
        val storedState = StoredChatState(
            chatItems = chatItems.map { it.toSerializable() },
            currentInput = currentInput,
            setting = setting.toSerializable()
        )

        val jsonString = json.encodeToString(StoredChatState.serializer(), storedState)
        storage.setItem(STORAGE_KEY, jsonString)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Загрузить сохраненное состояние
     */
    fun loadState(): Result<StoredChatState?> = try {
        val jsonString = storage.getItem(STORAGE_KEY)
        if (jsonString == null) {
            Result.success(null)
        } else {
            val storedState = json.decodeFromString(StoredChatState.serializer(), jsonString)
            Result.success(storedState)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Проверить наличие сохраненного состояния
     */
    fun hasStoredState(): Boolean = try {
        storage.getItem(STORAGE_KEY) != null
    } catch (e: Exception) {
        false
    }

    /**
     * Очистить сохраненное состояние
     */
    fun clearState(): Result<Unit> = try {
        storage.removeItem(STORAGE_KEY)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Восстановить ChatItem из сохраненного состояния
     */
    fun restoreChatItems(storedState: StoredChatState): List<ChatItem> =
        storedState.chatItems.map { it.toChatItem() }

    /**
     * Восстановить настройки из сохраненного состояния
     */
    fun restoreSetting(
        storedState: StoredChatState,
        availableModels: List<ModelInfo>
    ): ChatScreenSetting =
        storedState.setting.toChatScreenSetting(availableModels)
}

/**
 * Интерфейс для работы с хранилищем
 * Использует expect/actual для platform-specific реализации
 */
expect class Storage() {
    fun getItem(key: String): String?
    fun setItem(key: String, value: String)
    fun removeItem(key: String)
}
