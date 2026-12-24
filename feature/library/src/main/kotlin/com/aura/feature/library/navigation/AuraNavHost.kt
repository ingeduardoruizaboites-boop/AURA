package com.aura.feature.library.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.aura.core.domain.contract.LibraryRepository
import com.aura.feature.library.screens.home.HomeScreen
import com.aura.feature.library.screens.library.LibraryScreen
import com.aura.feature.library.screens.search.SearchScreen

@Composable
fun AuraNavHost(
    navController: NavHostController,
    libraryRepository: LibraryRepository,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
    ) {
        composable(Screen.Home.route) {
            HomeScreen(libraryRepository = libraryRepository)
        }
        composable(Screen.Search.route) {
            SearchScreen()
        }
        composable(Screen.Library.route) {
            LibraryScreen(libraryRepository = libraryRepository)
        }
    }
}
