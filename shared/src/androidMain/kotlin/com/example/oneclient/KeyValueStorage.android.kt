package com.example.oneclient

import android.content.Context
import com.example.oneclient.core.data.KeyValueStorage

/** SharedPreferences 实现的键值存储（Android）。 */
class PrefsKeyValueStorage(context: Context) : KeyValueStorage {
    private val prefs = context.getSharedPreferences("one_client", Context.MODE_PRIVATE)

    override fun get(key: String): String? = prefs.getString(key, null)

    override fun put(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}

actual fun createKeyValueStorage(): KeyValueStorage =
    PrefsKeyValueStorage(AndroidPlatformContext.appContext)
