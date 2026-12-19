package com.aura.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.aura.core.data.database.AuraDatabase
import com.aura.core.data.repository.LibraryRepositoryImpl
import com.aura.core.domain.model.Track
import com.aura.core.media.scanner.MediaStoreScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(hasPermission) {
        if (!hasPermission) return@LaunchedEffect
        isLoading = true
        error = null
        try {
            val result = withContext(Dispatchers.IO) {
                val repo = LibraryRepositoryImpl(
                    AuraDatabase.getInstance(context.applicationContext).trackDao()
                )
                val scanner = MediaStoreScanner(context.applicationContext.contentResolver)
                val scanned = scanner.scan()
                repo.saveTracks(scanned)
                repo.getAllTracks()
            }
            tracks = result
        } catch (e: Exception) {
            error = "Error: ${e.message ?: e::class.simpleName}"
        } finally {
            isLoading = false
        }
    }

    LibraryScreen(
        hasPermission = hasPermission,
        isLoading = isLoading,
        error = error,
        tracks = tracks,
        onRequestPermission = { launcher.launch(permission) },
        onRescan = {
            scope.launch {
                if (!hasPermission) {
                    launcher.launch(permission)
                    return@launch
                }
                isLoading = true
                error = null
                try {
                    val result = withContext(Dispatchers.IO) {
                        val repo = LibraryRepositoryImpl(
                            AuraDatabase.getInstance(context.applicationContext).trackDao()
                        )
                        val scanner = MediaStoreScanner(context.applicationContext.contentResolver)
                        val scanned = scanner.scan()
                        repo.saveTracks(scanned)
                        repo.getAllTracks()
                    }
                    tracks = result
                } catch (e: Exception) {
                    error = "Error: ${e.message ?: e::class.simpleName}"
                } finally {
                    isLoading = false
                }
            }
        },
    )
}

@Composable
private fun LibraryScreen(
    hasPermission: Boolean,
    isLoading: Boolean,
    error: String?,
    tracks: List<Track>,
    onRequestPermission: () -> Unit,
    onRescan: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "AURA", style = MaterialTheme.typography.headlineMedium)
        Button(
            onClick = onRescan,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        ) { Text("Escanear de nuevo") }
        when {
            !hasPermission -> {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Se necesita permiso para leer la musica.")
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { Text("Conceder permiso") }
                }
            }
            isLoading -> CircularProgressIndicator()
            error != null -> Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error,
            )
            tracks.isEmpty() -> Text("No hay musica en el dispositivo.")
            else -> LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                items(tracks) { track -> TrackRow(track) }
            }
        }
    }
}

@Composable
private fun TrackRow(track: Track) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = track.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${track.artist} - ${track.album}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
