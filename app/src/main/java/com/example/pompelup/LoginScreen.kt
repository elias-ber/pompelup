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
fun LoginScreen(
    loading: Boolean,
    error: String?,
    onLogin: (mail: String, password: String) -> Unit,
    onGoToSignIn: () -> Unit,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    val focusManager = LocalFocusManager.current

    var mail by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val canSubmit = !loading && mail.isNotBlank() && password.isNotBlank()

    fun submit() {
        if (!canSubmit) return
        focusManager.clearFocus()
        onLogin(mail.trim(), password)
    }

    AuthForm(
        title = stringResource(R.string.auth_login_title),
        subtitle = stringResource(R.string.auth_login_subtitle),
        error = error,
        onBack = onBack
    ) {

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
            imeAction = ImeAction.Done,
            isPassword = true,
            onDone = ::submit
        )

        AuthSubmitButton(
            text = stringResource(R.string.auth_login),
            enabled = canSubmit,
            loading = loading,
            onClick = ::submit
        )

        AuthSwitchLink(
            question = stringResource(R.string.auth_no_account),
            action = stringResource(R.string.auth_sign_in),
            onClick = onGoToSignIn
        )
    }
}
