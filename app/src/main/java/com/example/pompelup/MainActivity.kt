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
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.MapViewModel

class MainActivity : ComponentActivity() {

    // Les repositories partagent la même session (AuthRepository).
    // "by lazy" : le Context n'est utilisable qu'à partir de onCreate.
    private val authRepository by lazy {
        AuthRepository(
            applicationContext.getSharedPreferences(
                AuthRepository.PREFERENCES_NAME,
                Context.MODE_PRIVATE
            )
        )
    }
    private val userRepository by lazy { UserRepository(authRepository) }
    private val stationRepository by lazy { StationRepository(authRepository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PompelupTheme {

                val mapViewModel: MapViewModel = viewModel(
                    factory = MapViewModel.factory(stationRepository)
                )

                // À passer aux écrans qui utilisent l'API (connexion, likes, avis)
                val backendViewModel: BackendViewModel = viewModel(
                    factory = BackendViewModel.factory(
                        authRepository,
                        userRepository,
                        stationRepository
                    )
                )

                MapScreen(mapViewModel = mapViewModel)
            }
        }
    }
}
