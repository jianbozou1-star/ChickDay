package com.example.oneclient.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.oneclient.core.model.LocalLoginPolicy
import kotlinx.browser.window

private class BrowserLoginStateStore : LoginStateStore {
    override fun readPhoneNumber(): String? = window.localStorage.getItem(LocalLoginPolicy.phoneNumberKey)

    override fun savePhoneNumber(phoneNumber: String) {
        window.localStorage.setItem(LocalLoginPolicy.phoneNumberKey, phoneNumber)
    }

    override fun clear() {
        window.localStorage.removeItem(LocalLoginPolicy.phoneNumberKey)
    }
}

@Composable
actual fun rememberLoginStateStore(): LoginStateStore = remember { BrowserLoginStateStore() }
