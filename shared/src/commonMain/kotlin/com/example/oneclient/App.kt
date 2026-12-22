package com.example.oneclient

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.oneclient.core.ui.theme.OneClientTheme
import com.example.oneclient.home.HomeScreen
import com.example.oneclient.home.rememberCheckInRecordStore
import com.example.oneclient.login.LoginScreen
import com.example.oneclient.login.LoginViewModel
import com.example.oneclient.login.rememberLoginStateStore

@Composable
fun App() {
    val store = rememberLoginStateStore()
    val checkInRecordStore = rememberCheckInRecordStore()
    val viewModel = viewModel { LoginViewModel(store) }
    val state by viewModel.state.collectAsState()

    OneClientTheme {
        var showLoginDialog by rememberSaveable { mutableStateOf(false) }
        HomeScreen(
            phoneNumber = state.loggedInPhoneNumber,
            error = state.error,
            onLogout = viewModel::logout,
            onRequireLogin = { showLoginDialog = true },
            checkInRecordStore = checkInRecordStore,
        )
        if (showLoginDialog && state.loggedInPhoneNumber == null) {
            Dialog(onDismissRequest = { showLoginDialog = false }) {
                LoginScreen(
                    state = state,
                    onPhoneNumberChanged = viewModel::updatePhoneNumber,
                    onPasswordChanged = viewModel::updatePassword,
                    onLogin = viewModel::login,
                )
            }
        }
    }
}
