package com.example.pompelup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.model.User
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.LoginViewModel
import com.example.pompelup.viewmodel.ProfileUiState
import com.example.pompelup.viewmodel.ProfileViewModel
import com.example.pompelup.viewmodel.SignInViewModel
import com.example.pompelup.ui.theme.PrimaryBlue
import com.example.pompelup.ui.theme.SuccessGreen

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    loginViewModel: LoginViewModel,
    signInViewModel: SignInViewModel,
    backendViewModel: BackendViewModel,
    authDestination: AuthDestination?,
    onAuthDestinationChange: (AuthDestination?) -> Unit,
    withLocalNetwork: (action: () -> Unit) -> Unit
) {

    val state by profileViewModel.uiState
        .collectAsStateWithLifecycle()

    val loginState by loginViewModel.uiState
        .collectAsStateWithLifecycle()

    val signInState by signInViewModel.uiState
        .collectAsStateWithLifecycle()

    fun navigate(destination: AuthDestination?) {
        backendViewModel.clearError()
        loginViewModel.clearForm()
        signInViewModel.clearForm()
        onAuthDestinationChange(destination)
    }

    val user = state.user

    when {

        user != null -> ProfileContent(
            user = user,
            state = state,
            profileViewModel = profileViewModel,
            backendViewModel = backendViewModel
        )

        authDestination == AuthDestination.LOGIN -> LoginScreen(
            state = loginState,
            onMailChange = loginViewModel::updateMail,
            onPasswordChange = loginViewModel::updatePassword,
            onLogin = {
                withLocalNetwork {
                    backendViewModel.login(
                        loginState.mail.trim(),
                        loginState.password
                    )
                }
            },
            onGoToSignIn = { navigate(AuthDestination.SIGN_IN) },
            onBack = { navigate(null) }
        )

        authDestination == AuthDestination.SIGN_IN -> SignInScreen(
            state = signInState,
            onUsernameChange = signInViewModel::updateUsername,
            onMailChange = signInViewModel::updateMail,
            onPasswordChange = signInViewModel::updatePassword,
            onConfirmationChange = signInViewModel::updateConfirmation,
            onSignIn = {
                withLocalNetwork {
                    backendViewModel.register(
                        signInState.username.trim(),
                        signInState.mail.trim(),
                        signInState.password
                    )
                }
            },
            onGoToLogin = { navigate(AuthDestination.LOGIN) },
            onBack = { navigate(null) }
        )

        // Session d'un lancement précédent en cours de rechargement
        state.loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryBlue)
        }

        else -> Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {

            Column {

                if (state.error != null) {
                    Box(Modifier.padding(horizontal = 24.dp)) {
                        ErrorBanner(state.error.orEmpty())
                    }

                    // Session enregistrée mais serveur injoignable au lancement
                    if (backendViewModel.hasSavedSession) {
                        TextButton(
                            onClick = {
                                withLocalNetwork {
                                    backendViewModel.refreshUser()
                                }
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = stringResource(R.string.common_retry),
                                color = PrimaryBlue
                            )
                        }
                    }
                }

                AuthRequiredPrompt(
                    title = stringResource(R.string.profile_title),
                    message = stringResource(R.string.profile_login_required),
                    onLoginClick = { navigate(AuthDestination.LOGIN) },
                    onSignInClick = { navigate(AuthDestination.SIGN_IN) }
                )
            }
        }
    }
}

@Composable
private fun ProfileContent(
    user: User,
    state: ProfileUiState,
    profileViewModel: ProfileViewModel,
    backendViewModel: BackendViewModel
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = stringResource(R.string.profile_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        ProfileHeader(user)

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            ProfileStat(
                value = state.favoritesCount,
                label = stringResource(R.string.profile_stat_favorites),
                modifier = Modifier.weight(1f)
            )

            ProfileStat(
                value = state.reviewsCount,
                label = stringResource(R.string.profile_stat_reviews),
                modifier = Modifier.weight(1f)
            )
        }

        if (state.error != null) {
            ErrorBanner(state.error)
        }

        UsernameSection(
            state = state,
            onUsernameChange = profileViewModel::updateUsername,
            onSave = {
                backendViewModel.updateUser(username = state.username.trim())
            }
        )

        PasswordSection(
            state = state,
            onCurrentPasswordChange = profileViewModel::updateCurrentPassword,
            onNewPasswordChange = profileViewModel::updateNewPassword,
            onSave = {
                profileViewModel.onPasswordSubmitted()
                backendViewModel.updateUser(
                    password = state.newPassword,
                    currentPassword = state.currentPassword
                )
            }
        )

        OutlinedButton(
            onClick = { backendViewModel.logout() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_logout),
                color = PrimaryBlue,
                fontWeight = FontWeight.SemiBold
            )
        }

        TextButton(
            onClick = { profileViewModel.showDeleteDialog(true) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text(
                text = stringResource(R.string.profile_delete_account),
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (state.showDeleteDialog) {

        AlertDialog(
            onDismissRequest = { profileViewModel.showDeleteDialog(false) },
            title = { Text(stringResource(R.string.profile_delete_title)) },
            text = { Text(stringResource(R.string.profile_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        profileViewModel.showDeleteDialog(false)
                        backendViewModel.deleteAccount()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_delete_confirm),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { profileViewModel.showDeleteDialog(false) }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun ProfileHeader(user: User) {

    ProfileCard {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(PrimaryBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.username.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {

                Text(
                    text = user.username,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = user.mail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )

                formatDate(user.createdAt)?.let { date ->
                    Text(
                        text = stringResource(R.string.profile_member_since, date),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(
    value: Int,
    label: String,
    modifier: Modifier = Modifier
) {

    ProfileCard(modifier = modifier) {

        Text(
            text = value.toString(),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )

        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun UsernameSection(
    state: ProfileUiState,
    onUsernameChange: (String) -> Unit,
    onSave: () -> Unit
) {

    ProfileCard {

        SectionTitle(stringResource(R.string.profile_section_username))

        AuthTextField(
            value = state.username,
            onValueChange = onUsernameChange,
            label = stringResource(R.string.auth_username),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
            onDone = { if (state.canSaveUsername) onSave() }
        )

        Spacer(Modifier.height(8.dp))

        AuthSubmitButton(
            text = stringResource(R.string.common_save),
            enabled = state.canSaveUsername,
            loading = state.loading && state.usernameChanged,
            onClick = onSave
        )
    }
}

@Composable
private fun PasswordSection(
    state: ProfileUiState,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onSave: () -> Unit
) {

    ProfileCard {

        SectionTitle(stringResource(R.string.profile_section_password))

        AuthTextField(
            value = state.currentPassword,
            onValueChange = onCurrentPasswordChange,
            label = stringResource(R.string.profile_current_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            isPassword = true
        )

        AuthTextField(
            value = state.newPassword,
            onValueChange = onNewPasswordChange,
            label = stringResource(R.string.profile_new_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
            onDone = { if (state.canSavePassword) onSave() }
        )

        if (state.passwordUpdated) {
            Text(
                text = stringResource(R.string.profile_password_updated),
                color = SuccessGreen,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        AuthSubmitButton(
            text = stringResource(R.string.common_save),
            enabled = state.canSavePassword,
            loading = state.loading && state.passwordSubmitted,
            onClick = onSave
        )
    }
}

@Composable
private fun SectionTitle(text: String) {

    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun ProfileCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

// "2026-03-12T10:00:00.000Z" -> "12/03/2026"
private fun formatDate(isoDate: String): String? {

    val parts = isoDate.take(10).split("-")

    if (parts.size != 3) return null

    return "${parts[2]}/${parts[1]}/${parts[0]}"
}
