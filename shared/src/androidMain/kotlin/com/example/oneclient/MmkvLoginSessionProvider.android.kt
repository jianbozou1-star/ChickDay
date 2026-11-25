package com.example.oneclient

import com.example.oneclient.core.data.LoginSession
import com.example.oneclient.core.data.LoginSessionProvider
import com.tencent.mmkv.MMKV
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 宿主提供已经初始化且有权访问的 MMKV 实例；此适配器只读。 */
class MmkvLoginSessionProvider(
    private val mmkv: MMKV,
    userIdKey: String,
    accessTokenKey: String,
    lowercaseKeys: Boolean = true,
) : LoginSessionProvider {
    private val userIdField = normalizeKey(userIdKey, lowercaseKeys)
    private val tokenField = normalizeKey(accessTokenKey, lowercaseKeys)

    init {
        require(userIdField != tokenField)
    }

    override suspend fun currentSession(): LoginSession? = withContext(Dispatchers.IO) {
        val userId = mmkv.decodeString(userIdField)?.takeIf { it.isNotBlank() && it != INVALID_USER_ID }
            ?: return@withContext null
        val token = mmkv.decodeString(tokenField)?.takeIf { it.isNotBlank() }
            ?: return@withContext null
        LoginSession(userId, token)
    }

    private fun normalizeKey(key: String, lowercaseKeys: Boolean): String {
        require(key.isNotBlank())
        return if (lowercaseKeys) key.lowercase(Locale.ENGLISH) else key
    }

    private companion object {
        const val INVALID_USER_ID = "0"
    }
}
