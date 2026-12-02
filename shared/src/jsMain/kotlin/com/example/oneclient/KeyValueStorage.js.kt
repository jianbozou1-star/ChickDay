package com.example.oneclient

import com.example.oneclient.core.data.KeyValueStorage
import kotlinx.browser.window

/** 浏览器本地键值存储，刷新或重新打开页面后保留。 */
class LocalStorageKeyValueStorage : KeyValueStorage {
    override fun get(key: String): String? = window.localStorage.getItem(key)

    override fun put(key: String, value: String) {
        window.localStorage.setItem(key, value)
    }

    override fun remove(key: String) {
        window.localStorage.removeItem(key)
    }
}

actual fun createKeyValueStorage(): KeyValueStorage = LocalStorageKeyValueStorage()
