package com.aura.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aura.core.data.database.AuraDatabase
import com.aura.core.data.repository.LibraryRepositoryImpl
import com.aura.core.domain.contract.LibraryRepository
import com.aura.feature.library.navigation.AuraBottomNav
import com.aura.feature.library.navigation.AuraNavHost
import com.aura.feature.library.navigation.Screen

@Composable
fun MainAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val context = LocalContext.current
    val libraryRepository: LibraryRepository = remember {
        LibraryRepositoryImpl(AuraDatabase.getInstance(context.applicationContext).trackDao())
    }

    val onNavigate: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                AuraBottomNav(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                )
            },
        ) { innerPadding ->
            AuraNavHost(
                navController = navController,
                libraryRepository = libraryRepository,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
