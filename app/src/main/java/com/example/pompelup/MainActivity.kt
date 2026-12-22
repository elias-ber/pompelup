package com.example.pompelup

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pompelup.data.AuthRepository
import com.example.pompelup.data.StationRepository
import com.example.pompelup.data.UserRepository
import com.example.pompelup.ui.theme.PompelupTheme
import com.example.pompelup.viewmodel.AddressViewModel
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.viewmodel.LoginViewModel
import com.example.pompelup.viewmodel.MapViewModel
import com.example.pompelup.viewmodel.ProfileViewModel
import com.example.pompelup.viewmodel.RankingViewModel
import com.example.pompelup.viewmodel.SignInViewModel

class MainActivity : ComponentActivity() {

    private val authRepository by lazy {
        AuthRepository(
            applicationContext.getSharedPreferences(
                AuthRepository.PREFERENCES_NAME,
                Context.MODE_PRIVATE
            )
        )
    }

    private val userRepository by lazy {
        UserRepository(authRepository)
    }

    private val stationRepository by lazy {
        StationRepository(authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            PompelupTheme {

                val mapViewModel: MapViewModel = viewModel(
                    factory = MapViewModel.factory(stationRepository)
                )

                // Partagé : la même recherche est affichée sur la Carte et le Classement
                val addressViewModel: AddressViewModel = viewModel()

                val backendViewModel: BackendViewModel = viewModel(
                    factory = BackendViewModel.factory(
                        authRepository,
                        userRepository,
                        stationRepository
                    )
                )

                val favoritesViewModel: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModel.factory(
                        stationRepository
                    )
                )

                val rankingViewModel: RankingViewModel = viewModel(
                    factory = RankingViewModel.factory(
                        mapViewModel.uiState,
                        backendViewModel.uiState
                    )
                )

                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.factory(backendViewModel.uiState)
                )

                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.factory(backendViewModel.uiState)
                )

                val signInViewModel: SignInViewModel = viewModel(
                    factory = SignInViewModel.factory(backendViewModel.uiState)
                )

                MainScreen(
                    mapViewModel = mapViewModel,
                    addressViewModel = addressViewModel,
                    backendViewModel = backendViewModel,
                    favoritesViewModel = favoritesViewModel,
                    rankingViewModel = rankingViewModel,
                    profileViewModel = profileViewModel,
                    loginViewModel = loginViewModel,
                    signInViewModel = signInViewModel
                )
            }
        }
    }
}