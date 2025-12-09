# CLAUDE.md - Руководство для разработки проекта

## Описание проекта

Это Kotlin Multiplatform приложение, представляющее собой веб-чат для взаимодействия с Claude AI.
Проект состоит из клиентской части на Compose Multiplatform (компилируется в WebAssembly/JS) и
серверной части на Ktor, которая проксирует запросы к Anthropic Claude API.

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

- `Application.kt` - точка входа сервера, настройка Ktor
- `handler/MessagesApiHandler.kt` - обработчик API запросов
- `client/ClaudeClient.kt` - клиент для Anthropic Claude API
- `client/ClaudeModels.kt` - модели данных Claude API

**API Endpoints**:

- `GET /` - проверка работоспособности сервера
- `POST /api/sendMessages` - отправка сообщений в Claude API

**Технологии**:

- Ktor Server (Netty engine)
- Ktor Client для запросов к Claude API
- kotlinx.serialization для JSON
- CORS настроен для любых хостов

**Конфигурация**:

- Порт сервера: определен в константах
- API ключ: загружается из переменной окружения `ANTHROPIC_API_KEY` или `.env` файла

#### 3. Shared модуль

**Расположение**: `shared/src/commonMain/kotlin/com/quantumthrone/chat/shared/`

**Содержимое**:

- `server_api/ServerApi.kt` - контракт API между клиентом и сервером:
    - `Send.Request` - запрос с историей сообщений, системным промптом и температурой
    - `Send.Response` - ответ от сервера
    - `ChatMessage` - модель сообщения (role + content)
    - `MessageRole` - роли сообщений (USER, ASSISTANT)
- `Constants.kt` - общие константы (порт сервера и т.д.)

## Команды для работы с проектом

### Запуск сервера

```bash
./gradlew :server:run
```

Сервер запускается на порту, указанном в `Constants.kt` (обычно 8080).

**Требования**:

- Необходимо установить переменную окружения `ANTHROPIC_API_KEY` или создать файл `.env` в корне
  проекта с содержимым:
  ```
  ANTHROPIC_API_KEY=your_api_key_here
  ```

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

1. Добавьте контракт в
   `shared/src/commonMain/kotlin/com/quantumthrone/chat/shared/server_api/ServerApi.kt`
2. Создайте handler в `server/src/main/kotlin/com/quantumthrone/chat/handler/`
3. Зарегистрируйте роут в `server/src/main/kotlin/com/quantumthrone/chat/Application.kt`
4. Добавьте метод в `webApp/.../client/ApiClient.kt`

### Работа с общим кодом

Код в модуле `shared` доступен как на клиенте, так и на сервере. Используйте его для:

- API контрактов
- Общих моделей данных
- Констант
- Утилит, которые нужны и клиенту, и серверу

### CORS

CORS настроен на сервере для разработки (`anyHost()`). При деплое в продакшн рекомендуется
ограничить список разрешенных хостов в `Application.kt:34-40`.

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

### .env файл

Создайте `.env` файл в корне проекта:

```env
ANTHROPIC_API_KEY=sk-ant-...
```

## Текущие возможности

- Отправка сообщений в Claude AI
- Настраиваемый системный промпт
- Настройка температуры ответов (0.0-1.0)
- История всех сообщений в чате
- Прокси-сервер для безопасной работы с Claude API

## Известные ограничения

- Сервер использует синхронные запросы к Claude API (без стриминга)
- История чата хранится только в памяти клиента (не персистентна)
- CORS настроен для всех хостов (нужно изменить для продакшна)

## Полезные ссылки

- [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/)
- [Kotlin/Wasm](https://kotl.in/wasm/)
- [Ktor Documentation](https://ktor.io/docs/)
- [Anthropic Claude API](https://docs.anthropic.com/claude/reference/)
