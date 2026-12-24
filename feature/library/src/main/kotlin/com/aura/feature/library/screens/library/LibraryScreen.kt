package com.aura.feature.library.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aura.core.domain.contract.LibraryRepository
import com.aura.core.domain.model.Track
import com.aura.feature.library.components.TrackItem
import com.aura.feature.library.design.AuraSpacing
import com.aura.feature.library.state.LibraryUiState

@Composable
fun LibraryScreen(libraryRepository: LibraryRepository) {
    val viewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModelFactory(libraryRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(AuraSpacing.md)) {
        Text(
            text = "Your Library",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = AuraSpacing.md),
        )
        LibraryContent(uiState = uiState)
    }
}

@Composable
private fun LibraryContent(uiState: LibraryUiState) {
    when (uiState) {
        is LibraryUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        is LibraryUiState.Empty -> {
            Text(
                text = "No hay música en tu biblioteca.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        is LibraryUiState.Error -> {
            Text(
                text = "Error: ${uiState.message}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        is LibraryUiState.Success -> {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(AuraSpacing.xs),
            ) {
                itemsIndexed(uiState.tracks) { _, track ->
                    TrackItem(
                        track = track,
                        onClick = { /* TODO 12C: connect to PlayerViewModel */ },
                    )
                }
            }
        }
    }
}
