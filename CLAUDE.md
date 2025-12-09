# CLAUDE.md - Руководство для разработки проекта

## Описание проекта

Это Kotlin Multiplatform приложение, представляющее собой универсальный веб-чат для взаимодействия с
различными AI моделями.
Проект состоит из клиентской части на Compose Multiplatform (компилируется в WebAssembly/JS) и
серверной части на Ktor, которая проксирует запросы к Anthropic Claude API и OpenAI API.

**Поддерживаемые модели**:

- Anthropic Claude: `claude-3-haiku-20240307`
- OpenAI: `gpt-4o`, `gpt-4o-mini`, `o1`, `o1-mini`

## Архитектура проекта

### Структура модулей

```
quantumthrone_chat/
├── webApp/          # Веб-клиент (Compose Multiplatform)
│   └── src/
│       ├── commonMain/  # Общий код для всех платформ
│       └── webMain/     # Специфичный код для Web (WASM/JS)
├── server/              # Ktor сервер
│   └── src/main/kotlin/
├── shared/              # Общий код между клиентом и сервером
│   └── src/commonMain/
└── build.gradle.kts     # Конфигурация сборки
```

### Основные компоненты

#### 1. Клиент (webApp)

**Расположение**: `webApp/src/commonMain/kotlin/com/quantumthrone/chat/webApp/`

**Структура UI**:

- `ui/App.kt` - точка входа приложения
- `ui/screens/ChatScreen.kt` - основной экран чата
- `ui/components/` - переиспользуемые компоненты UI:
    - `MessageList.kt` - список сообщений
    - `MessageItem.kt` - отдельное сообщение
    - `MessageInput.kt` - поле ввода сообщения
    - `SettingsPanel.kt` - панель настроек
    - `SystemPromptInput.kt` - ввод системного промпта

**ViewModel**:

- `viewmodel/ChatScreenViewModel.kt` - бизнес-логика чата
- `viewmodel/ChatScreenState.kt` - состояние экрана чата

**Сетевой слой**:

- `client/ApiClient.kt` - клиент для общения с сервером
- `client/ktor/KtorHttpClient.kt` - HTTP клиент на Ktor
- `client/ktor/KtorPostRequest.kt` - POST запросы

**Технологии**:

- Compose Multiplatform для UI
- Ktor Client для HTTP запросов
- Lifecycle ViewModel для управления состоянием
- Kotlin/Wasm и Kotlin/JS таргеты

#### 2. Сервер (server)

**Расположение**: `server/src/main/kotlin/com/quantumthrone/chat/server/`

**Основные файлы**:

- `QuantumThroneServerApp.kt` - точка входа сервера, настройка Ktor
- `handlers/SendMessagesApiHandler.kt` - обработчик API запросов отправки сообщений
- `handlers/GetModelsApiHandler.kt` - обработчик получения списка доступных моделей
- `constants/AvailableModels.kt` - список поддерживаемых моделей

**Клиенты внешних API**:

- `external_api_clients/anthropic_api/AnthropicApiClient.kt` - клиент для Anthropic Claude API
- `external_api_clients/anthropic_api/AnthropicApiModels.kt` - модели данных Claude API
- `external_api_clients/openai_api/OpenAiApiClient.kt` - клиент для OpenAI Chat Completions API
- `external_api_clients/openai_api/OpenAiApiModels.kt` - модели данных OpenAI API

**API Endpoints**:

- `GET /` - проверка работоспособности сервера
- `GET /models` - получение списка доступных моделей
- `POST /api/sendMessages` - отправка сообщений в AI API (Claude или OpenAI)

**Технологии**:

- Ktor Server (Netty engine)
- Ktor Client (CIO engine) для запросов к внешним API
- kotlinx.serialization для JSON
- CORS настроен для любых хостов

**Конфигурация**:

- Порт сервера: определен в
  `shared/src/commonMain/kotlin/com/quantumthrone/chat/shared/Constants.kt`
- API ключи загружаются из переменных окружения или `.env` файла:
    - `ANTHROPIC_API_KEY` - для Claude API (обязательно)
    - `OPENAI_API_KEY` - для OpenAI API (обязательно)

#### 3. Shared модуль

**Расположение**: `shared/src/commonMain/kotlin/com/quantumthrone/chat/shared/`

**Содержимое**:

- `server_api/send_messages/RequestSendMessages.kt` - запрос с историей сообщений, системным
  промптом, температурой и выбранной моделью
- `server_api/send_messages/ResponseSendMessages.kt` - ответ от сервера
- `server_api/models/ChatMessage.kt` - модель сообщения (role + content)
- `server_api/models/MessageRole.kt` - роли сообщений (USER, ASSISTANT)
- `server_api/models/ModelInfo.kt` - информация о модели (vendor + name)
- `server_api/models/Vendor.kt` - вендоры AI моделей (ANTHROPIC, OPENAI)
- `Constants.kt` - общие константы (порт сервера и т.д.)

## Команды для работы с проектом

### Запуск сервера

```bash
./gradlew :server:run
```

Сервер запускается на порту, указанном в `Constants.kt` (обычно 8080).

**Требования**:

- Необходимо установить переменные окружения или создать файл `.env` в корне проекта с содержимым:
  ```env
  ANTHROPIC_API_KEY=sk-ant-...
  OPENAI_API_KEY=sk-proj-...
  ```
  Оба ключа являются обязательными для запуска сервера.

### Запуск веб-приложения

```bash
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

Приложение откроется в браузере. Webpack dev server будет автоматически перезагружать приложение при
изменениях.

### Сборка проектов

```bash
# Сборка всего проекта
./gradlew build

# Сборка только веб-приложения
./gradlew :webApp:build

# Сборка только сервера
./gradlew :server:build

# Компиляция WebAssembly
./gradlew :webApp:compileKotlinWasmJs
```

### Тестирование

```bash
# Запуск всех тестов
./gradlew test

# Тесты для конкретного модуля
./gradlew :webApp:test
./gradlew :server:test
```

## Важные особенности разработки

### Модификация UI

При изменении UI компонентов в `webApp/src/commonMain/kotlin/com/quantumthrone/chat/webApp/ui/`:

- Используйте Material3 компоненты
- Следуйте паттерну MVVM (ViewModel + State)
- Все UI компоненты должны быть в `@Composable` функциях

### Добавление новых API эндпоинтов

1. Добавьте контракт (запрос и ответ) в новую директорию в
   `shared/src/commonMain/kotlin/com/quantumthrone/chat/shared/server_api/`
2. Создайте handler в `server/src/main/kotlin/com/quantumthrone/chat/server/handlers/`
3. Зарегистрируйте роут в
   `server/src/main/kotlin/com/quantumthrone/chat/server/QuantumThroneServerApp.kt`
4. Добавьте метод в `webApp/src/commonMain/kotlin/com/quantumthrone/chat/webApp/client/ApiClient.kt`

### Работа с общим кодом

Код в модуле `shared` доступен как на клиенте, так и на сервере. Используйте его для:

- API контрактов
- Общих моделей данных
- Констант
- Утилит, которые нужны и клиенту, и серверу

### CORS

CORS настроен на сервере для разработки (`anyHost()`). При деплое в продакшн рекомендуется
ограничить список разрешенных хостов в `QuantumThroneServerApp.kt` (функция `configureServer`).

### Добавление поддержки нового AI вендора

Для добавления поддержки нового AI провайдера (например, Google Gemini, Mistral и т.д.):

1. **Добавьте новый вендор** в
   `shared/src/commonMain/kotlin/com/quantumthrone/chat/shared/server_api/models/Vendor.kt`
2. **Создайте директорию** для клиента API:
   `server/src/main/kotlin/com/quantumthrone/chat/server/external_api_clients/<vendor>_api/`
3. **Создайте модели данных** (Request и Response) для API вендора
4. **Создайте клиент API** по аналогии с `AnthropicApiClient` или `OpenAiApiClient`
5. **Добавьте модели** в
   `server/src/main/kotlin/com/quantumthrone/chat/server/constants/AvailableModels.kt`
6. **Реализуйте handler** в `SendMessagesApiHandler.kt` - добавьте новый case в `when (vendor)`
7. **Инициализируйте клиент** в `QuantumThroneServerApp.kt` и передайте в хендлер
8. **Добавьте переменную окружения** для API ключа нового вендора

**Ключевые различия между вендорами**:

- Anthropic: системный промпт передается в отдельном поле `system` как массив `SystemMessage`
- OpenAI: системный промпт передается как обычное сообщение с ролью `"system"` в начале массива
  сообщений
- Каждый вендор может иметь свою структуру аутентификации (заголовки, формат ключа)

## Технологический стек

### Клиент

- Kotlin 2.1.0+
- Compose Multiplatform
- Ktor Client
- kotlinx.serialization
- kotlinx-datetime
- Lifecycle ViewModel

### Сервер

- Kotlin JVM
- Ktor Server (Netty)
- Ktor Client (CIO engine)
- kotlinx.serialization
- Logback для логирования

### Общее

- Gradle 8.10+
- Kotlin Multiplatform

## Настройки окружения

### Переменные окружения

- `ANTHROPIC_API_KEY` - API ключ для доступа к Claude API (обязательно)
- `OPENAI_API_KEY` - API ключ для доступа к OpenAI API (обязательно)

### .env файл

Создайте `.env` файл в корне проекта:

```env
ANTHROPIC_API_KEY=sk-ant-...
OPENAI_API_KEY=sk-proj-...
```

## Текущие возможности

- Отправка сообщений в различные AI модели (Claude и OpenAI)
- Выбор модели из доступных вариантов через API `/models`
- Настраиваемый системный промпт
- Настройка температуры ответов (0.0-1.0)
- История всех сообщений в чате
- Прокси-сервер для безопасной работы с внешними API
- Поддержка моделей:
    - Anthropic Claude: `claude-3-haiku-20240307`
    - OpenAI: `gpt-4o`, `gpt-4o-mini`, `o1`, `o1-mini`

## Известные ограничения

- Сервер использует синхронные запросы к AI API (без стриминга)
- История чата хранится только в памяти клиента (не персистентна)
- CORS настроен для всех хостов (нужно изменить для продакшна)
- max_tokens для всех моделей установлен в 1024

## Полезные ссылки

- [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/)
- [Kotlin/Wasm](https://kotl.in/wasm/)
- [Ktor Documentation](https://ktor.io/docs/)
- [Anthropic Claude API](https://docs.anthropic.com/claude/reference/)
- [OpenAI API Documentation](https://platform.openai.com/docs/api-reference/chat)

## Инструкции по взаимодействию с Claude

### Обязательные шаги перед выполнением задач

1. **Составление плана действий**: Перед началом любой нетривиальной задачи использовать TodoWrite
   для создания детального плана с конкретными шагами

2. **Уточняющие вопросы**: При получении задачи сначала задать уточняющие вопросы через
   AskUserQuestion, если:
    - Требования неоднозначны или могут быть интерпретированы по-разному
    - Есть несколько подходов к решению с разными компромиссами
    - Нужны дополнительные детали для полного понимания задачи
    - Неясны приоритеты или предпочтения пользователя

3. **Структура работы**:
    - Задать вопросы → Составить план → Получить подтверждение → Выполнить
    - Использовать AskUserQuestion для выбора между вариантами реализации
    - Отмечать прогресс в todo листе по мере выполнения
    - Отмечать задачи как completed сразу после завершения

4. **Когда план обязателен**:
    - Задачи, затрагивающие несколько файлов
    - Добавление новой функциональности
    - Рефакторинг кода
    - Интеграция новых API или библиотек
    - Исправление сложных багов, требующих исследования

5. **Когда план НЕ нужен**:
    - Простые односложные изменения (исправление опечатки, изменение одной строки)
    - Очевидные задачи без альтернативных подходов
    - Чисто информационные запросы
