package com.example.oneclient.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.oneclient.core.model.LocalLoginPolicy
import java.util.prefs.Preferences

private class DesktopLoginStateStore : LoginStateStore {
    private fun preferences(): Preferences = Preferences.userRoot().node(LocalLoginPolicy.preferencesName)

    override fun readPhoneNumber(): String? = preferences().get(LocalLoginPolicy.phoneNumberKey, null)

    override fun savePhoneNumber(phoneNumber: String) {
        preferences().apply {
            put(LocalLoginPolicy.phoneNumberKey, phoneNumber)
            flush()
        }
    }

    override fun clear() {
        preferences().apply {
            remove(LocalLoginPolicy.phoneNumberKey)
            flush()
        }
    }
}

@Composable
actual fun rememberLoginStateStore(): LoginStateStore = remember { DesktopLoginStateStore() }
