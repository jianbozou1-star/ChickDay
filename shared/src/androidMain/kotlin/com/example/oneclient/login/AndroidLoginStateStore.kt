package com.example.oneclient.login

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.oneclient.core.model.LocalLoginPolicy

private class AndroidLoginStateStore(private val preferences: SharedPreferences) : LoginStateStore {
    override fun readPhoneNumber(): String? = preferences.getString(LocalLoginPolicy.phoneNumberKey, null)

    override fun savePhoneNumber(phoneNumber: String) {
        check(preferences.edit().putString(LocalLoginPolicy.phoneNumberKey, phoneNumber).commit())
    }

    override fun clear() {
        check(preferences.edit().remove(LocalLoginPolicy.phoneNumberKey).commit())
    }
}

@Composable
actual fun rememberLoginStateStore(): LoginStateStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        AndroidLoginStateStore(context.getSharedPreferences(LocalLoginPolicy.preferencesName, Context.MODE_PRIVATE))
    }
}
