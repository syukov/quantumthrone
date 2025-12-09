plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinSerialization)
    application
}

group = "com.quantumthrone.chat.server"
version = "1.0.0"
application {
    mainClass.set("com.quantumthrone.chat.server.QuantumThroneServerAppKt")

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

dependencies {
    implementation(projects.shared)
    implementation(libs.logback)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.contentNegotiation)
    implementation(libs.ktor.serializationKotlinxJson)


    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.contentNegotiation)
    implementation(libs.ktor.client.logging)

    implementation(libs.kotlinx.serialization)


    testImplementation(libs.ktor.server.testHost)
    testImplementation(libs.kotlin.testJunit)
}


// Настройка run task для передачи API ключей
tasks.named<JavaExec>("run") {
    val envVars = loadEnvFile()

    // Приоритет: системная переменная окружения -> .env файл
    val anthropicApiKey = System.getenv("ANTHROPIC_API_KEY")
        ?: envVars["ANTHROPIC_API_KEY"]
        ?: ""

    val openaiApiKey = System.getenv("OPENAI_API_KEY")
        ?: envVars["OPENAI_API_KEY"]
        ?: ""

    environment("ANTHROPIC_API_KEY", anthropicApiKey)
    environment("OPENAI_API_KEY", openaiApiKey)

    if (anthropicApiKey.isEmpty()) {
        project.logger.error("⚠️  ANTHROPIC_API_KEY не найден ни в переменных окружения, ни в .env файле")
    } else {
        project.logger.info("✓ ANTHROPIC_API_KEY загружен")
    }

    if (openaiApiKey.isEmpty()) {
        project.logger.error("⚠️  OPENAI_API_KEY не найден ни в переменных окружения, ни в .env файле")
    } else {
        project.logger.info("✓ OPENAI_API_KEY загружен")
    }
}


// Функция для чтения .env файла
fun loadEnvFile(): Map<String, String> {
    val envFile = file("${project.rootDir}/.env")
    if (!envFile.exists()) {
        return emptyMap()
    }
    return envFile.readLines()
        .filter { it.isNotBlank() && !it.startsWith("#") && it.contains("=") }
        .associate {
            val (key, value) = it.split("=", limit = 2)
            key.trim() to value.trim()
        }
}
