package com.example.oneclient.login

import androidx.compose.runtime.Composable

/** 平台适配器只保存手机号，公共层负责判断登录资格。 */
interface LoginStateStore {
    fun readPhoneNumber(): String?
    fun savePhoneNumber(phoneNumber: String)
    fun clear()
}

@Composable
expect fun rememberLoginStateStore(): LoginStateStore
