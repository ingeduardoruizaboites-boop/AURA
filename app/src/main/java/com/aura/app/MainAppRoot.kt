package com.aura.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aura.core.data.database.AuraDatabase
import com.aura.core.data.repository.LibraryRepositoryImpl
import com.aura.core.domain.contract.LibraryRepository
import com.aura.core.media.scanner.MediaStoreScanner
import com.aura.feature.library.navigation.AuraBottomNav
import com.aura.feature.library.navigation.AuraNavHost
import com.aura.feature.library.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MainAppRoot() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val libraryRepository: LibraryRepository = remember {
        LibraryRepositoryImpl(AuraDatabase.getInstance(context.applicationContext).trackDao())
    }

    val permission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        )
    }
    var initialScanDone by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Diagnostics.log("PERMISSION_RESULT", "granted" to granted)
        hasPermission = granted
    }

    LaunchedEffect(hasPermission) {
        if (!hasPermission) return@LaunchedEffect
        Diagnostics.log("SCAN_START")
        withContext(Dispatchers.IO) {
            val scanner = MediaStoreScanner(context.applicationContext.contentResolver)
            val scanned = scanner.scan()
            Diagnostics.log("SCAN_DONE", "count" to scanned.size)
            Diagnostics.log("SAVE_START", "count" to scanned.size)
            libraryRepository.saveTracks(scanned)
            Diagnostics.log("SAVE_DONE")
        }
        initialScanDone = true
    }

    val onNavigate: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when {
            !hasPermission -> PermissionRequestScreen(
                onRequest = {
                    Diagnostics.log("PERMISSION_REQUEST", "permission" to permission)
                    launcher.launch(permission)
                }
            )
            !initialScanDone -> LoadingScreen()
            else -> Scaffold(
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
}

@Composable
private fun PermissionRequestScreen(onRequest: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Text(
                text = "AURA necesita permiso para leer tu música",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRequest) {
                Text("Conceder permiso")
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CircularProgressIndicator()
            Text(
                text = "Escaneando tu música...",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
