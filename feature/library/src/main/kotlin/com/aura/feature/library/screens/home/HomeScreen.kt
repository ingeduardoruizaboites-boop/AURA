package com.aura.feature.library.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.aura.core.domain.contract.LibraryRepository
import com.aura.core.domain.model.Track
import com.aura.feature.library.components.SectionHeader
import com.aura.feature.library.design.AuraSpacing
import com.aura.feature.library.design.GlassCard

@Composable
fun HomeScreen(libraryRepository: LibraryRepository) {
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(libraryRepository) {
        try {
            tracks = libraryRepository.getAllTracks()
        } catch (e: Exception) {
            error = e.message ?: "Unknown error"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(AuraSpacing.md)) {
        Text(
            text = "Home",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = AuraSpacing.md),
        )

        SectionHeader(title = "Tu biblioteca")

        GlassCard {
            Column(modifier = Modifier.padding(AuraSpacing.md)) {
                if (error != null) {
                    Text(
                        text = "Error: $error",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    Text(
                        text = "${tracks.size} canciones en tu biblioteca",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        SectionHeader(title = "Proximamente")

        GlassCard {
            Text(
                text = "Recientes, Favoritos, Playlists y Carpetas (sesion 13).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(AuraSpacing.md),
            )
        }
    }
}
