package com.example.oneclient

import com.example.oneclient.core.data.KeyValueStorage
import java.io.File
import java.util.Properties

/** Properties 文件实现的键值存储（Desktop），持久化到 ~/.oneclient/prefs.properties。 */
class FileKeyValueStorage(private val file: File) : KeyValueStorage {
    private val props = Properties().also { props ->
        if (file.exists()) file.inputStream().use(props::load)
    }

    override fun get(key: String): String? = props.getProperty(key)

    override fun put(key: String, value: String) {
        props.setProperty(key, value)
        file.parentFile?.mkdirs()
        file.outputStream().use { props.store(it, "oneClient prefs") }
    }

    override fun remove(key: String) {
        props.remove(key)
        file.parentFile?.mkdirs()
        file.outputStream().use { props.store(it, "oneClient prefs") }
    }
}

actual fun createKeyValueStorage(): KeyValueStorage =
    FileKeyValueStorage(File(File(System.getProperty("user.home"), ".oneclient"), "prefs.properties"))
