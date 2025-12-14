package com.quantumthrone.chat.webApp.storage

import kotlinx.browser.localStorage

/**
 * Web-специфичная реализация Storage через browser localStorage API
 */
actual class Storage {
    actual fun getItem(key: String): String? {
        return localStorage.getItem(key)
    }

    actual fun setItem(key: String, value: String) {
        localStorage.setItem(key, value)
    }

    actual fun removeItem(key: String) {
        localStorage.removeItem(key)
    }
}
