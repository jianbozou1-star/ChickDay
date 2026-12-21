package com.example.oneclient.login

import androidx.lifecycle.ViewModel
import com.example.oneclient.core.model.LocalLoginPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LoginError {
    InvalidPhoneNumber,
    EmptyPassword,
    StorageUnavailable,
}

data class LoginUiState(
    val loggedInPhoneNumber: String? = null,
    val phoneNumber: String = "",
    val password: String = "",
    val error: LoginError? = null,
)

class LoginViewModel(private val store: LoginStateStore) : ViewModel() {
    private val initialSession = runCatching { store.readPhoneNumber() }
    private val mutableState = MutableStateFlow(
        LoginUiState(
            loggedInPhoneNumber = initialSession.getOrNull()?.takeIf(LocalLoginPolicy::isAllowed),
            error = if (initialSession.isFailure) LoginError.StorageUnavailable else null,
        ),
    )
    val state: StateFlow<LoginUiState> = mutableState.asStateFlow()

    fun updatePhoneNumber(value: String) {
        mutableState.value = mutableState.value.copy(
            phoneNumber = value.filter(Char::isDigit).take(LocalLoginPolicy.phoneNumberLength),
            error = null,
        )
    }

    fun updatePassword(value: String) {
        mutableState.value = mutableState.value.copy(password = value, error = null)
    }

    fun login() {
        val current = state.value
        val error = when {
            !LocalLoginPolicy.isAllowed(current.phoneNumber) -> LoginError.InvalidPhoneNumber
            current.password.isBlank() -> LoginError.EmptyPassword
            else -> null
        }
        if (error != null) {
            mutableState.value = current.copy(error = error)
            return
        }
        // 持久化成功后才进入首页，避免下次启动丢失登录状态。
        mutableState.value = if (runCatching { store.savePhoneNumber(current.phoneNumber) }.isSuccess) {
            LoginUiState(loggedInPhoneNumber = current.phoneNumber)
        } else {
            current.copy(error = LoginError.StorageUnavailable)
        }
    }

    fun logout() {
        mutableState.value = if (runCatching { store.clear() }.isSuccess) {
            LoginUiState()
        } else {
            state.value.copy(error = LoginError.StorageUnavailable)
        }
    }
}
