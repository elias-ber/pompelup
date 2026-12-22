package com.example.pompelup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pompelup.viewmodel.AddressViewModel
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.viewmodel.LoginViewModel
import com.example.pompelup.viewmodel.MapViewModel
import com.example.pompelup.viewmodel.ProfileViewModel
import com.example.pompelup.viewmodel.RankingViewModel
import com.example.pompelup.viewmodel.SignInViewModel
import com.example.pompelup.ui.theme.PrimaryBlue
import com.example.pompelup.ui.theme.TextSecondary

// Routes du NavHost
private object Routes {
    const val RANKING = "ranking"
    const val MAP = "map"
    const val PROFILE = "profile"
    const val LOGIN = "login"
    const val SIGN_IN = "sign_in"
}

// Onglets de la barre du bas : route et nom affiché
private val tabs = listOf(
    Routes.RANKING to R.string.nav_ranking,
    Routes.MAP to R.string.nav_map,
    Routes.PROFILE to R.string.nav_profile
)

@Composable
fun MainScreen(
    mapViewModel: MapViewModel,
    addressViewModel: AddressViewModel,
    backendViewModel: BackendViewModel,
    favoritesViewModel: FavoritesViewModel,
    rankingViewModel: RankingViewModel,
    profileViewModel: ProfileViewModel,
    loginViewModel: LoginViewModel,
    signInViewModel: SignInViewModel
) {

    val navController = rememberNavController()

    // Route affichée, pour colorer le bon onglet et cacher la barre sur les formulaires
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    val backendState by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    fun clearAuthForms() {
        backendViewModel.clearError()
        loginViewModel.clearForm()
        signInViewModel.clearForm()
    }

    fun openTab(route: String) {
        navController.navigate(route) {
            // La Carte reste à la base : Retour y ramène toujours
            popUpTo(Routes.MAP) {
                saveState = true
            }
            launchSingleTop = true
            // Retrouve l'onglet dans l'état où on l'a laissé
            restoreState = true
        }
    }

    // Ouvre un formulaire par-dessus l'onglet actuel
    fun openAuth(route: String) {
        clearAuthForms()
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    // Passe d'un formulaire à l'autre sans les empiler
    fun switchAuth(from: String, to: String) {
        clearAuthForms()
        navController.navigate(to) {
            popUpTo(from) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    // Ferme le formulaire et revient à l'onglet d'où il a été ouvert
    fun closeAuth() {
        val route = navController.currentDestination?.route
        if (route == Routes.LOGIN || route == Routes.SIGN_IN) {
            clearAuthForms()
            navController.popBackStack()
        }
    }

    // Une fois connecté, le formulaire se ferme
    LaunchedEffect(backendState.isLoggedIn) {
        if (backendState.isLoggedIn) {
            closeAuth()
        }
    }

    // Permission réseau local requise pour joindre le backend
    val context = LocalContext.current

    val localNetworkDenied = stringResource(R.string.auth_local_network_denied)

    var pendingNetworkAction by remember {
        mutableStateOf<(() -> Unit)?>(null)
    }

    val localNetworkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->

        val action = pendingNetworkAction
        pendingNetworkAction = null

        if (granted) {
            action?.invoke()
        } else {
            backendViewModel.reportError(localNetworkDenied)
        }
    }

    fun withLocalNetwork(action: () -> Unit) {

        if (hasLocalNetworkPermission(context)) {
            action()
        } else {
            pendingNetworkAction = action
            localNetworkLauncher.launch(LOCAL_NETWORK_PERMISSION)
        }
    }

    // Rechargement de la session d'un lancement précédent (une seule fois)
    var sessionRestoreRequested by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        if (!sessionRestoreRequested && backendViewModel.hasSavedSession) {

            sessionRestoreRequested = true

            withLocalNetwork {
                backendViewModel.refreshUser()
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {

            if (tabs.any { (route, _) -> route == currentRoute }) {

                TabsBar(
                    currentRoute = currentRoute,
                    onTabClick = ::openTab
                )
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Routes.MAP,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {

            composable(Routes.RANKING) {

                RankingScreen(
                    rankingViewModel = rankingViewModel,
                    mapViewModel = mapViewModel,
                    addressViewModel = addressViewModel,
                    backendViewModel = backendViewModel,
                    favoritesViewModel = favoritesViewModel,
                    onStationSelected = { station ->
                        mapViewModel.selectStation(station)
                        openTab(Routes.MAP)
                    },
                    onLoginClick = { openAuth(Routes.LOGIN) },
                    onSignInClick = { openAuth(Routes.SIGN_IN) }
                )
            }

            composable(Routes.MAP) {

                MapScreen(
                    mapViewModel = mapViewModel,
                    addressViewModel = addressViewModel,
                    backendViewModel = backendViewModel
                )
            }

            composable(Routes.PROFILE) {

                ProfileScreen(
                    profileViewModel = profileViewModel,
                    backendViewModel = backendViewModel,
                    withLocalNetwork = ::withLocalNetwork,
                    onLoginClick = { openAuth(Routes.LOGIN) },
                    onSignInClick = { openAuth(Routes.SIGN_IN) }
                )
            }

            composable(Routes.LOGIN) {

                val state by loginViewModel.uiState
                    .collectAsStateWithLifecycle()

                Box(Modifier.navigationBarsPadding()) {

                    LoginScreen(
                        state = state,
                        onMailChange = loginViewModel::updateMail,
                        onPasswordChange = loginViewModel::updatePassword,
                        onLogin = {
                            withLocalNetwork {
                                backendViewModel.login(
                                    state.mail.trim(),
                                    state.password
                                )
                            }
                        },
                        onGoToSignIn = {
                            switchAuth(from = Routes.LOGIN, to = Routes.SIGN_IN)
                        },
                        onBack = ::closeAuth
                    )
                }
            }

            composable(Routes.SIGN_IN) {

                val state by signInViewModel.uiState
                    .collectAsStateWithLifecycle()

                Box(Modifier.navigationBarsPadding()) {

                    SignInScreen(
                        state = state,
                        onUsernameChange = signInViewModel::updateUsername,
                        onMailChange = signInViewModel::updateMail,
                        onPasswordChange = signInViewModel::updatePassword,
                        onConfirmationChange = signInViewModel::updateConfirmation,
                        onSignIn = {
                            withLocalNetwork {
                                backendViewModel.register(
                                    state.username.trim(),
                                    state.mail.trim(),
                                    state.password
                                )
                            }
                        },
                        onGoToLogin = {
                            switchAuth(from = Routes.SIGN_IN, to = Routes.LOGIN)
                        },
                        onBack = ::closeAuth
                    )
                }
            }
        }
    }
}

// Barre du bas avec les 3 onglets
@Composable
private fun TabsBar(
    currentRoute: String?,
    onTabClick: (String) -> Unit
) {

    NavigationBar(
        containerColor = Color.White
    ) {

        tabs.forEach { (route, label) ->

            val selected = route == currentRoute

            TextButton(
                modifier = Modifier.weight(1f),
                onClick = { onTabClick(route) }
            ) {

                Text(
                    text = stringResource(label),
                    color = if (selected)
                        PrimaryBlue
                    else
                        TextSecondary,
                    fontWeight = if (selected)
                        FontWeight.Bold
                    else
                        FontWeight.Medium
                )
            }
        }
    }
}
