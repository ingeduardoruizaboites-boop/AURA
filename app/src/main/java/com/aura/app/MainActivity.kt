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
import androidx.compose.foundation.lazy.itemsIndexed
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
import android.content.ComponentName
import androidx.compose.foundation.clickable
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.aura.core.playback.AuraMediaSessionService
import com.aura.core.playback.PlaybackControllerImpl
import com.google.common.util.concurrent.MoreExecutors
import androidx.compose.runtime.DisposableEffect
import androidx.media3.common.Player

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Diagnostics.init(applicationContext)
        Diagnostics.logSessionStart(applicationContext)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainAppRoot()
                }
            }
        }
    }

    override fun onDestroy() {
        Diagnostics.log("SESSION_END")
        super.onDestroy()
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
    var isPlaying by remember { mutableStateOf(false) }
    var mediaController by remember { mutableStateOf<MediaController?>(null) }
    var playbackController by remember { mutableStateOf<PlaybackControllerImpl?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Diagnostics.log("PERMISSION_RESULT", "granted" to granted)
        hasPermission = granted
    }

    LaunchedEffect(hasPermission) {
        if (!hasPermission) return@LaunchedEffect
        Diagnostics.log("SCAN_START")
        isLoading = true
        error = null
        try {
            val result = withContext(Dispatchers.IO) {
                val repo = LibraryRepositoryImpl(
                    AuraDatabase.getInstance(context.applicationContext).trackDao()
                )
                val scanner = MediaStoreScanner(context.applicationContext.contentResolver)
                val scanned = scanner.scan()
                Diagnostics.log("SCAN_DONE", "count" to scanned.size)
                Diagnostics.log("SAVE_START", "count" to scanned.size)
                repo.saveTracks(scanned)
                Diagnostics.log("SAVE_DONE")
                Diagnostics.log("LOAD_START")
                val all = repo.getAllTracks()
                Diagnostics.log("LOAD_DONE", "count" to all.size)
                all
            }
            tracks = result
        } catch (e: Exception) {
            Diagnostics.log("ERROR", "phase" to "scan_save_load", "msg" to (e.message ?: e::class.simpleName))
            error = "Error: ${e.message ?: e::class.simpleName}"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        Diagnostics.log("MEDIA_CONTROLLER_BUILD_START")
        val sessionToken = SessionToken(
            context.applicationContext,
            ComponentName(context.applicationContext, AuraMediaSessionService::class.java)
        )
        val future = MediaController.Builder(context.applicationContext, sessionToken).buildAsync()
        future.addListener({
            try {
                val controller = future.get()
                mediaController = controller
                playbackController = PlaybackControllerImpl(controller)
                Diagnostics.log("MEDIA_CONTROLLER_CONNECTED")
                controller.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        isPlaying = playing
                    }
                })
            } catch (t: Throwable) {
                Diagnostics.log("MEDIA_CONTROLLER_ERROR", "msg" to (t.message ?: t::class.simpleName))
            }
        }, MoreExecutors.directExecutor())
    }

    DisposableEffect(Unit) {
        onDispose {
            Diagnostics.log("MEDIA_CONTROLLER_RELEASE")
            mediaController?.release()
        }
    }

    LibraryScreen(
        hasPermission = hasPermission,
        isLoading = isLoading,
        error = error,
        tracks = tracks,
        isPlaying = isPlaying,
        onRequestPermission = {
            Diagnostics.log("PERMISSION_REQUEST", "permission" to permission)
            launcher.launch(permission)
        },
        onRescan = {
            Diagnostics.log("RESCAN_CLICK")
            scope.launch {
                if (!hasPermission) {
                    Diagnostics.log("PERMISSION_REQUEST", "permission" to permission)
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
                    Diagnostics.log("ERROR", "phase" to "rescan", "msg" to (e.message ?: e::class.simpleName))
                    error = "Error: ${e.message ?: e::class.simpleName}"
                } finally {
                    isLoading = false
                }
            }
        },
        onPlayPause = {
            scope.launch {
                val pc = playbackController
                if (pc == null) {
                    Diagnostics.log("PLAYBACK_ERROR", "msg" to "no_controller")
                    return@launch
                }
                try {
                    if (isPlaying) {
                        pc.pause()
                        Diagnostics.log("PLAYBACK_PAUSE")
                    } else {
                        pc.play()
                        Diagnostics.log("PLAYBACK_PLAY")
                    }
                } catch (e: Exception) {
                    Diagnostics.log("PLAYBACK_ERROR", "msg" to (e.message ?: e::class.simpleName))
                }
            }
        },
        onTrackClick = { index ->
            val track = tracks.getOrNull(index)
            Diagnostics.log("TRACK_CLICK", "index" to index, "title" to (track?.title ?: "?"))
            scope.launch {
                val pc = playbackController
                if (pc == null) {
                    Diagnostics.log("PLAYBACK_ERROR", "msg" to "no_controller")
                    return@launch
                }
                try {
                    Diagnostics.log("PLAYBACK_SET_QUEUE", "startIndex" to index, "count" to tracks.size)
                    pc.setQueue(tracks, index)
                    pc.play()
                    Diagnostics.log("PLAYBACK_PLAY")
                } catch (e: Exception) {
                    Diagnostics.log("PLAYBACK_ERROR", "msg" to (e.message ?: e::class.simpleName))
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
    isPlaying: Boolean,
    onRequestPermission: () -> Unit,
    onRescan: () -> Unit,
    onPlayPause: () -> Unit,
    onTrackClick: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "AURA", style = MaterialTheme.typography.headlineMedium)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onRescan,
                modifier = Modifier.weight(1f),
            ) { Text("Escanear") }
            Button(
                onClick = onPlayPause,
                modifier = Modifier.weight(1f),
            ) { Text(if (isPlaying) "Pausa" else "Play") }
        }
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
                itemsIndexed(tracks) { index, track ->
                    TrackRow(track = track, onClick = { onTrackClick(index) })
                }
            }
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
    ) {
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
