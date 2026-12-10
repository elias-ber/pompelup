package com.example.pompelup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.viewmodel.MapViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    mapViewModel: MapViewModel,
    backendViewModel: BackendViewModel,
    favoritesViewModel: FavoritesViewModel
) {

    val pagerState = rememberPagerState(
        initialPage = 1,
        pageCount = { 3 }
    )

    val scope = rememberCoroutineScope()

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
                                Color(0xFF2457FF)
                            else
                                Color(0xFF68707C),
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
                        mapViewModel = mapViewModel,
                        backendViewModel = backendViewModel,
                        favoritesViewModel = favoritesViewModel,
                        onStationSelected = { station ->
                            scope.launch {
                                pagerState.animateScrollToPage(1)
                                mapViewModel.selectStation(station)
                            }
                        }
                    )

                    1 -> MapScreen(
                        mapViewModel = mapViewModel
                    )

                    2 -> ProfileScreen(
                        backendViewModel = backendViewModel
                    )
                }
            }
        }
    }
}