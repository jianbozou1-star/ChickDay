package com.example.oneclient.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.ChickDayDimens
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoginScreen(
    state: LoginUiState,
    onPhoneNumberChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(Dimens.screenPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = ChickDayDimens.loginMaxWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimens.fieldSpacing),
            ) {
                Text(stringResource(Res.string.chick_day_app_name), color = MaterialTheme.colorScheme.primary)
                Text(stringResource(Res.string.chick_day_login_title), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(Res.string.chick_day_login_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = state.phoneNumber,
                    onValueChange = onPhoneNumberChanged,
                    label = { Text(stringResource(Res.string.chick_day_phone_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    isError = state.error == LoginError.InvalidPhoneNumber,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.password,
                    onValueChange = onPasswordChanged,
                    label = { Text(stringResource(Res.string.chick_day_password_label)) },
                    placeholder = { Text(stringResource(Res.string.chick_day_password_hint)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onLogin() }),
                    isError = state.error == LoginError.EmptyPassword,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.error?.let { error ->
                    Text(
                        text = when (error) {
                            LoginError.InvalidPhoneNumber -> stringResource(Res.string.chick_day_invalid_phone)
                            LoginError.EmptyPassword -> stringResource(Res.string.chick_day_empty_password)
                            LoginError.StorageUnavailable -> stringResource(Res.string.chick_day_storage_error)
                        },
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.primaryButtonHeight)) {
                    Text(stringResource(Res.string.chick_day_login))
                }
            }
        }
    }
}
