package com.aura.feature.library.state

import com.aura.core.domain.model.Track

sealed class LibraryUiState {
    data object Loading : LibraryUiState()
    data object Empty : LibraryUiState()
    data class Success(val tracks: List<Track>) : LibraryUiState()
    data class Error(val message: String) : LibraryUiState()
}
