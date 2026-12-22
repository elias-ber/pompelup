package com.example.pompelup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.viewmodel.LoginViewModel
import com.example.pompelup.viewmodel.MapViewModel
import com.example.pompelup.viewmodel.ProfileViewModel
import com.example.pompelup.viewmodel.RankingViewModel
import com.example.pompelup.viewmodel.SignInViewModel
import kotlinx.coroutines.launch
import com.example.pompelup.ui.theme.PrimaryBlue
import com.example.pompelup.ui.theme.TextSecondary

@Composable
fun MainScreen(
    mapViewModel: MapViewModel,
    backendViewModel: BackendViewModel,
    favoritesViewModel: FavoritesViewModel,
    rankingViewModel: RankingViewModel,
    profileViewModel: ProfileViewModel,
    loginViewModel: LoginViewModel,
    signInViewModel: SignInViewModel
) {

    val pagerState = rememberPagerState(
        initialPage = 1,
        pageCount = { 3 }
    )

    val scope = rememberCoroutineScope()

    val backendState by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    // Formulaire Connexion / Inscription ouvert dans l'onglet Profil
    var authDestination by rememberSaveable {
        mutableStateOf<AuthDestination?>(null)
    }

    // Une fois connecté, le profil remplace le formulaire
    LaunchedEffect(backendState.isLoggedIn) {
        if (backendState.isLoggedIn) {
            authDestination = null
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

    val pages = listOf(
        R.string.nav_ranking,
        R.string.nav_map,
        R.string.nav_profile
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {

            NavigationBar(
                containerColor = Color.White
            ) {

                pages.forEachIndexed { index, page ->

                    val selected = pagerState.currentPage == index

                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    ) {

                        Text(
                            text = stringResource(page),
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
    ) { paddingValues ->

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            userScrollEnabled = pagerState.currentPage != 1
        ) { page ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {

                when (page) {

                    0 -> RankingScreen(
                        rankingViewModel = rankingViewModel,
                        mapViewModel = mapViewModel,
                        backendViewModel = backendViewModel,
                        favoritesViewModel = favoritesViewModel,
                        onStationSelected = { station ->
                            scope.launch {
                                pagerState.animateScrollToPage(1)
                                mapViewModel.selectStation(station)
                            }
                        },
                        onAuthRequested = { destination ->
                            backendViewModel.clearError()
                            authDestination = destination
                            scope.launch {
                                pagerState.animateScrollToPage(2)
                            }
                        }
                    )

                    1 -> MapScreen(
                        mapViewModel = mapViewModel
                    )

                    2 -> ProfileScreen(
                        profileViewModel = profileViewModel,
                        loginViewModel = loginViewModel,
                        signInViewModel = signInViewModel,
                        backendViewModel = backendViewModel,
                        authDestination = authDestination,
                        withLocalNetwork = ::withLocalNetwork,
                        onAuthDestinationChange = {
                            authDestination = it
                        }
                    )
                }
            }
        }
    }
}