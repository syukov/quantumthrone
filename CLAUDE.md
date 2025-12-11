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

- `ui/App.kt` - точка входа приложения, инициализация MaterialTheme
- `ui/screens/ChatScreen.kt` - основной экран чата с Scaffold, TopAppBar и двухколоночным layout
- `ui/components/` - переиспользуемые компоненты UI:
    - `ChatItemsListUI.kt` - список сообщений с LazyColumn и автопрокруткой
    - `MessageInputUI.kt` - поле ввода сообщения с кнопкой отправки
    - `settings/SettingsPanel.kt` - боковая панель настроек
    - `settings/SystemPromptInput.kt` - текстовое поле для системного промпта
    - `items/UserMessageItemUI.kt` - отображение сообщения пользователя с кнопкой повтора
    - `items/AssistantMessageItemUI.kt` - отображение ответа ассистента с токенами
    - `items/DialogFinishItemUI.kt` - визуальный разделитель диалогов

**ViewModel и State**:

- `viewmodel/ChatScreenViewModel.kt` - бизнес-логика чата:
    - Загрузка списка моделей при инициализации
    - Отправка сообщений с полной историей диалога
    - Управление состоянием (загрузка, ошибки, input)
    - Фильтрация сообщений по последнему разделителю диалога
    - Обработка завершения диалога
- `viewmodel/ChatScreenState.kt` - состояние экрана:
    - `ChatItem` - sealed interface с типами: UserMessage, AssistantMessage, DialogFinish, Summary
    - `ChatScreenSetting` - настройки: systemPrompt, temperature, topK, topP, maxTokens, модели

**Сетевой слой**:

- `client/ApiClient.kt` - клиент для общения с сервером:
    - `getModels()` - получение списка доступных моделей
    - `sendMessages(request)` - отправка сообщений с настройками
- `client/ktor/KtorHttpClient.kt` - настройка HTTP клиента на Ktor
- `client/ktor/KtorPostRequest.kt` - типизированные POST запросы
- `client/ktor/KtorGetRequest.kt` - типизированные GET запросы

**Технологии**:

- Compose Multiplatform для UI (Material3 dark theme)
- Ktor Client для HTTP запросов
- Lifecycle ViewModel для управления состоянием
- kotlinx.coroutines для асинхронности
- kotlin.uuid для генерации ID сообщений
- Kotlin/Wasm и Kotlin/JS таргеты

**Особенности реализации**:

- **История диалогов**: чат хранит все сообщения, но отправляет только те, что после последнего
  `DialogFinish`
- **Управление состоянием**: используется MutableStateFlow с immutable updates через `.update`
- **Выделяемый текст**: текст в сообщениях можно выделять и копировать
- **Настройки моделей**:
    - temperature (0.0-1.0)
    - topK (>0)
    - topP (0.0-1.0)
    - maxTokens (>0, по умолчанию 1024)
- **Отображение токенов**: для ответов ассистента показываются inputTokens и outputTokens
- **Обработка ошибок**: через Snackbar с автоматическим очищением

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

- **Мультимодельный чат**: отправка сообщений в различные AI модели (Claude и OpenAI)
- **Выбор модели**: динамическая загрузка списка доступных моделей через API `/models`
- **Настраиваемые параметры генерации**:
    - Системный промпт (многострочный)
    - Temperature (0.0-1.0) - контроль случайности ответов
    - Top K (>0) - ограничение выборки токенов
    - Top P (0.0-1.0) - nucleus sampling
    - Max Tokens (>0) - максимальная длина ответа
- **Управление диалогами**:
    - История всех сообщений в чате
    - Разделение диалогов через "Закончить диалог" (DialogFinish)
    - Отправка только актуального диалога (после последнего разделителя)
    - Сохранение полной истории в UI
- **Удобный интерфейс**:
    - Dark theme Material3
    - Двухколоночный layout (чат + настройки)
    - Автопрокрутка к новым сообщениям
    - Выделяемый текст в сообщениях
    - Кнопка повтора сообщений пользователя
    - Отображение количества токенов (input/output)
    - Индикатор загрузки при ожидании ответа
    - Snackbar для отображения ошибок
- **Безопасность**: прокси-сервер для безопасной работы с внешними API
- **Поддерживаемые модели**:
    - Anthropic Claude: `claude-3-haiku-20240307`
    - OpenAI: `gpt-4o`, `gpt-4o-mini`, `o1`, `o1-mini`

## Известные ограничения

- Сервер использует синхронные запросы к AI API (без стриминга)
- История чата хранится только в памяти клиента (не персистентна)
- CORS настроен для всех хостов (нужно изменить для продакшна)
- Нет валидации параметров на клиенте (только на сервере)
- Sealed class ChatItem.Summary еще не реализован в UI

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
