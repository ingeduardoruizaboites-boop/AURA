package com.aura.feature.library.screens.library

import com.aura.core.domain.contract.LibraryRepository
import com.aura.core.domain.model.Track
import com.aura.feature.library.state.LibraryUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeLibraryRepository(
    var tracks: List<Track> = emptyList(),
    var error: Exception? = null,
) : LibraryRepository {

    override suspend fun getAllTracks(): List<Track> {
        error?.let { throw it }
        return tracks
    }

    override suspend fun getTrackById(id: Long): Track? =
        tracks.firstOrNull { it.id == id }

    override suspend fun searchTracks(query: String): List<Track> =
        tracks.filter { it.title.contains(query, ignoreCase = true) }

    override suspend fun getTracksByAlbum(album: String): List<Track> =
        tracks.filter { it.album == album }

    override suspend fun getTracksByArtist(artist: String): List<Track> =
        tracks.filter { it.artist == artist }

    override suspend fun saveTracks(tracks: List<Track>) {
        this.tracks = this.tracks + tracks
    }

    override suspend fun clearAll() {
        tracks = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleTrack(id: Long = 1L, title: String = "Sample") = Track(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = 210_000L,
        uri = "content://media/external/audio/media/$id",
        path = "/storage/emulated/0/Music/$title.mp3",
    )

    @Test
    fun init_loads_success_when_tracks_exist() = runTest(testDispatcher) {
        val tracks = listOf(sampleTrack(1L, "Song A"), sampleTrack(2L, "Song B"))
        val repo = FakeLibraryRepository(tracks = tracks)
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is LibraryUiState.Success)
        assertEquals(2, (state as LibraryUiState.Success).tracks.size)
    }

    @Test
    fun init_sets_empty_when_no_tracks() = runTest(testDispatcher) {
        val repo = FakeLibraryRepository(tracks = emptyList())
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()
        assertEquals(LibraryUiState.Empty, vm.uiState.value)
    }

    @Test
    fun init_sets_error_when_repo_throws() = runTest(testDispatcher) {
        val repo = FakeLibraryRepository(error = RuntimeException("DB error"))
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is LibraryUiState.Error)
        assertEquals("DB error", (state as LibraryUiState.Error).message)
    }

    @Test
    fun loadTracks_refreshes_state() = runTest(testDispatcher) {
        val repo = FakeLibraryRepository(tracks = listOf(sampleTrack(1L, "Song A")))
        val vm = LibraryViewModel(repo)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is LibraryUiState.Success)
        assertEquals(1, (vm.uiState.value as LibraryUiState.Success).tracks.size)

        repo.tracks = listOf(sampleTrack(1L, "Song A"), sampleTrack(2L, "Song B"))
        vm.loadTracks()
        advanceUntilIdle()

        assertTrue(vm.uiState.value is LibraryUiState.Success)
        assertEquals(2, (vm.uiState.value as LibraryUiState.Success).tracks.size)
    }
}
