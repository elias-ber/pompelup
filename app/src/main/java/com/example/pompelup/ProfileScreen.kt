package com.example.pompelup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.pompelup.viewmodel.BackendUiState
import com.example.pompelup.viewmodel.BackendViewModel

@Composable
fun ProfileScreen(
    backendViewModel: BackendViewModel,
    authDestination: AuthDestination?,
    onAuthDestinationChange: (AuthDestination?) -> Unit,
    withLocalNetwork: (action: () -> Unit) -> Unit
) {

    val state by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    fun navigate(destination: AuthDestination?) {
        backendViewModel.clearError()
        onAuthDestinationChange(destination)
    }

    val user = state.user

    when {

        user != null -> ProfileContent(
            user = user,
            state = state,
            backendViewModel = backendViewModel
        )

        authDestination == AuthDestination.LOGIN -> LoginScreen(
            loading = state.loading,
            error = state.error,
            onLogin = { mail, password ->
                withLocalNetwork {
                    backendViewModel.login(mail, password)
                }
            },
            onGoToSignIn = { navigate(AuthDestination.SIGN_IN) },
            onBack = { navigate(null) }
        )

        authDestination == AuthDestination.SIGN_IN -> SignInScreen(
            loading = state.loading,
            error = state.error,
            onSignIn = { username, mail, password ->
                withLocalNetwork {
                    backendViewModel.register(username, mail, password)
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
    state: BackendUiState,
    backendViewModel: BackendViewModel
) {

    var showDeleteDialog by remember { mutableStateOf(false) }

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
                value = state.likedStationIds.size,
                label = stringResource(R.string.profile_stat_favorites),
                modifier = Modifier.weight(1f)
            )

            ProfileStat(
                value = state.reviews.size,
                label = stringResource(R.string.profile_stat_reviews),
                modifier = Modifier.weight(1f)
            )
        }

        if (state.error != null) {
            ErrorBanner(state.error)
        }

        UsernameSection(
            user = user,
            loading = state.loading,
            onSave = { backendViewModel.updateUser(username = it) }
        )

        PasswordSection(
            loading = state.loading,
            error = state.error,
            onSave = { current, new ->
                backendViewModel.updateUser(
                    password = new,
                    currentPassword = current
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
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text(
                text = stringResource(R.string.profile_delete_account),
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.profile_delete_title)) },
            text = { Text(stringResource(R.string.profile_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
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
                TextButton(onClick = { showDeleteDialog = false }) {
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
    user: User,
    loading: Boolean,
    onSave: (String) -> Unit
) {

    var username by rememberSaveable(user.username) {
        mutableStateOf(user.username)
    }

    val canSave = !loading &&
            username.isNotBlank() &&
            username.trim() != user.username

    ProfileCard {

        SectionTitle(stringResource(R.string.profile_section_username))

        AuthTextField(
            value = username,
            onValueChange = { username = it },
            label = stringResource(R.string.auth_username),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
            onDone = { if (canSave) onSave(username.trim()) }
        )

        Spacer(Modifier.height(8.dp))

        AuthSubmitButton(
            text = stringResource(R.string.common_save),
            enabled = canSave,
            loading = loading && username.trim() != user.username,
            onClick = { onSave(username.trim()) }
        )
    }
}

@Composable
private fun PasswordSection(
    loading: Boolean,
    error: String?,
    onSave: (current: String, new: String) -> Unit
) {

    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }

    // Fin de la requête : on vide les champs si elle a réussi
    LaunchedEffect(loading) {
        if (submitted && !loading) {
            submitted = false
            if (error == null) {
                current = ""
                new = ""
                success = true
            }
        }
    }

    val canSave = !loading && current.isNotBlank() && new.isNotBlank()

    fun save() {
        if (!canSave) return
        success = false
        submitted = true
        onSave(current, new)
    }

    ProfileCard {

        SectionTitle(stringResource(R.string.profile_section_password))

        AuthTextField(
            value = current,
            onValueChange = { current = it; success = false },
            label = stringResource(R.string.profile_current_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            isPassword = true
        )

        AuthTextField(
            value = new,
            onValueChange = { new = it; success = false },
            label = stringResource(R.string.profile_new_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
            onDone = ::save
        )

        if (success) {
            Text(
                text = stringResource(R.string.profile_password_updated),
                color = Color(0xFF1E8E3E),
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        AuthSubmitButton(
            text = stringResource(R.string.common_save),
            enabled = canSave,
            loading = loading && submitted,
            onClick = ::save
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
