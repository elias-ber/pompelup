package com.example.pompelup

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.pompelup.viewmodel.LoginUiState

@Composable
fun LoginScreen(
    state: LoginUiState,
    onMailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onGoToSignIn: () -> Unit,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    val focusManager = LocalFocusManager.current

    fun submit() {
        if (!state.canSubmit) return
        focusManager.clearFocus()
        onLogin()
    }

    AuthForm(
        title = stringResource(R.string.auth_login_title),
        subtitle = stringResource(R.string.auth_login_subtitle),
        error = state.error,
        onBack = onBack
    ) {

        AuthTextField(
            value = state.mail,
            onValueChange = onMailChange,
            label = stringResource(R.string.auth_mail),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )

        AuthTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.auth_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
            onDone = ::submit
        )

        AuthSubmitButton(
            text = stringResource(R.string.auth_login),
            enabled = state.canSubmit,
            loading = state.loading,
            onClick = ::submit
        )

        AuthSwitchLink(
            question = stringResource(R.string.auth_no_account),
            action = stringResource(R.string.auth_sign_in),
            onClick = onGoToSignIn
        )
    }
}
