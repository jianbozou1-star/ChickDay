package com.example.oneclient.core.data

/** 每次请求前读取当前会话，不缓存或记录凭据。 */
fun interface LoginSessionProvider {
    suspend fun currentSession(): LoginSession?
}

class LoginSession(
    val userId: String,
    val accessToken: String,
)
