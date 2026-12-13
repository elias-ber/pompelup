package com.example.pompelup

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.pompelup.viewmodel.SignInUiState

@Composable
fun SignInScreen(
    state: SignInUiState,
    onUsernameChange: (String) -> Unit,
    onMailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmationChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onGoToLogin: () -> Unit,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    val focusManager = LocalFocusManager.current

    fun submit() {
        if (!state.canSubmit) return
        focusManager.clearFocus()
        onSignIn()
    }

    AuthForm(
        title = stringResource(R.string.auth_sign_in_title),
        subtitle = stringResource(R.string.auth_sign_in_subtitle),
        error = state.error,
        onBack = onBack
    ) {

        AuthTextField(
            value = state.username,
            onValueChange = onUsernameChange,
            label = stringResource(R.string.auth_username),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        )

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
            imeAction = ImeAction.Next,
            isPassword = true
        )

        AuthTextField(
            value = state.confirmation,
            onValueChange = onConfirmationChange,
            label = stringResource(R.string.auth_password_confirmation),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
            isError = state.passwordsMismatch,
            supportingText = if (state.passwordsMismatch)
                stringResource(R.string.auth_password_mismatch)
            else
                null,
            onDone = ::submit
        )

        AuthSubmitButton(
            text = stringResource(R.string.auth_sign_in),
            enabled = state.canSubmit,
            loading = state.loading,
            onClick = ::submit
        )

        AuthSwitchLink(
            question = stringResource(R.string.auth_has_account),
            action = stringResource(R.string.auth_login),
            onClick = onGoToLogin
        )
    }
}
