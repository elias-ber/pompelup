package com.example.pompelup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SignInScreen(
    loading: Boolean,
    error: String?,
    onSignIn: (username: String, mail: String, password: String) -> Unit,
    onGoToLogin: () -> Unit,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    val focusManager = LocalFocusManager.current

    var username by rememberSaveable { mutableStateOf("") }
    var mail by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    val passwordsMismatch = confirmation.isNotEmpty() && password != confirmation

    val canSubmit = !loading &&
            username.isNotBlank() &&
            mail.isNotBlank() &&
            password.isNotBlank() &&
            password == confirmation

    fun submit() {
        if (!canSubmit) return
        focusManager.clearFocus()
        onSignIn(username.trim(), mail.trim(), password)
    }

    AuthForm(
        title = stringResource(R.string.auth_sign_in_title),
        subtitle = stringResource(R.string.auth_sign_in_subtitle),
        error = error,
        onBack = onBack
    ) {

        AuthTextField(
            value = username,
            onValueChange = { username = it },
            label = stringResource(R.string.auth_username),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        )

        AuthTextField(
            value = mail,
            onValueChange = { mail = it },
            label = stringResource(R.string.auth_mail),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.auth_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            isPassword = true
        )

        AuthTextField(
            value = confirmation,
            onValueChange = { confirmation = it },
            label = stringResource(R.string.auth_password_confirmation),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
            isError = passwordsMismatch,
            supportingText = if (passwordsMismatch)
                stringResource(R.string.auth_password_mismatch)
            else
                null,
            onDone = ::submit
        )

        AuthSubmitButton(
            text = stringResource(R.string.auth_sign_in),
            enabled = canSubmit,
            loading = loading,
            onClick = ::submit
        )

        AuthSwitchLink(
            question = stringResource(R.string.auth_has_account),
            action = stringResource(R.string.auth_login),
            onClick = onGoToLogin
        )
    }
}
