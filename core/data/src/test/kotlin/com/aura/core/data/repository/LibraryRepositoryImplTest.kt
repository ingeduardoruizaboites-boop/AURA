package com.aura.core.data.repository

import com.aura.core.data.dao.FakeTrackDao
import com.aura.core.domain.model.Track
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryRepositoryImplTest {

    private fun sampleTrack(
        id: Long = 1L,
        title: String = "Sample",
        artist: String = "Artist",
        album: String = "Album",
        durationMs: Long = 210_000L,
    ) = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        uri = "content://media/external/audio/media/$id",
        path = "/storage/emulated/0/Music/$title.mp3",
    )

    private fun repoWith(dao: FakeTrackDao = FakeTrackDao()): LibraryRepositoryImpl =
        LibraryRepositoryImpl(dao)

    @Test
    fun saveTracks_emptyList_isNoOp() = runBlocking {
        val dao = FakeTrackDao()
        val repo = repoWith(dao)
        repo.saveTracks(emptyList())
        assertTrue(repo.getAllTracks().isEmpty())
    }

    @Test
    fun saveTracks_singleTrack_isPersisted() = runBlocking {
        val repo = repoWith()
        val track = sampleTrack(id = 1L, title = "Song A")
        repo.saveTracks(listOf(track))
        assertEquals(listOf(track), repo.getAllTracks())
    }

    @Test
    fun saveTracks_multipleTracks_allPersisted() = runBlocking {
        val repo = repoWith()
        val tracks = listOf(
            sampleTrack(id = 1L, title = "Song A"),
            sampleTrack(id = 2L, title = "Song B"),
            sampleTrack(id = 3L, title = "Song C"),
        )
        repo.saveTracks(tracks)
        assertEquals(3, repo.getAllTracks().size)
    }

    @Test
    fun saveTracks_withSameId_replacesExisting() = runBlocking {
        val repo = repoWith()
        val original = sampleTrack(id = 1L, title = "Original")
        repo.saveTracks(listOf(original))
        val updated = sampleTrack(id = 1L, title = "Updated")
        repo.saveTracks(listOf(updated))
        val all = repo.getAllTracks()
        assertEquals(1, all.size)
        assertEquals("Updated", all.first().title)
    }

    @Test
    fun saveTracks_preservesAllFields() = runBlocking {
        val repo = repoWith()
        val track = Track(
            id = 42L,
            title = "Full Title",
            artist = "Full Artist",
            album = "Full Album",
            durationMs = 123_456L,
            uri = "content://media/external/audio/media/42",
            path = "/storage/emulated/0/Music/full.mp3",
        )
        repo.saveTracks(listOf(track))
        assertEquals(listOf(track), repo.getAllTracks())
    }

    @Test
    fun clearAll_onEmptyRepo_isNoOp() = runBlocking {
        val repo = repoWith()
        repo.clearAll()
        assertTrue(repo.getAllTracks().isEmpty())
    }

    @Test
    fun clearAll_withData_removesAll() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "A"),
            sampleTrack(id = 2L, title = "B"),
        ))
        repo.clearAll()
        assertTrue(repo.getAllTracks().isEmpty())
    }

    @Test
    fun getTrackById_returnsNullIfMissing() = runBlocking {
        val repo = repoWith()
        assertNull(repo.getTrackById(999L))
    }

    // --- getAllTracks ---

    @Test
    fun getAllTracks_emptyRepo_returnsEmpty() = runBlocking {
        val repo = repoWith()
        assertTrue(repo.getAllTracks().isEmpty())
    }

    @Test
    fun getAllTracks_returnsAllSaved() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "Zebra"),
            sampleTrack(id = 2L, title = "Apple"),
        ))
        assertEquals(2, repo.getAllTracks().size)
    }

    @Test
    fun getAllTracks_sortedByTitleAsc() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "Zebra"),
            sampleTrack(id = 2L, title = "Apple"),
            sampleTrack(id = 3L, title = "Mango"),
        ))
        val titles = repo.getAllTracks().map { it.title }
        assertEquals(listOf("Apple", "Mango", "Zebra"), titles)
    }

    // --- getTrackById ---

    @Test
    fun getTrackById_returnsTrackIfExists() = runBlocking {
        val repo = repoWith()
        val track = sampleTrack(id = 42L, title = "Forty Two")
        repo.saveTracks(listOf(track))
        assertEquals(track, repo.getTrackById(42L))
    }

    // --- searchTracks ---

    @Test
    fun searchTracks_matchesTitle() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "Yellow Submarine", artist = "Beatles", album = "Revolver"),
            sampleTrack(id = 2L, title = "Other", artist = "Other", album = "Other"),
        ))
        val results = repo.searchTracks("Yellow")
        assertEquals(1, results.size)
        assertEquals("Yellow Submarine", results.first().title)
    }

    @Test
    fun searchTracks_matchesArtist() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "Song", artist = "Beatles", album = "Album"),
            sampleTrack(id = 2L, title = "Song2", artist = "Other", album = "Other"),
        ))
        val results = repo.searchTracks("Beatles")
        assertEquals(1, results.size)
    }

    @Test
    fun searchTracks_matchesAlbum() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "Song", artist = "Artist", album = "Revolver"),
            sampleTrack(id = 2L, title = "Song2", artist = "Artist2", album = "Other"),
        ))
        val results = repo.searchTracks("Revolver")
        assertEquals(1, results.size)
    }

    @Test
    fun searchTracks_caseInsensitive() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "Yellow Submarine", artist = "Beatles"),
        ))
        assertEquals(1, repo.searchTracks("yellow").size)
        assertEquals(1, repo.searchTracks("YELLOW").size)
    }

    @Test
    fun searchTracks_noMatch_returnsEmpty() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(sampleTrack(id = 1L, title = "Song")))
        assertTrue(repo.searchTracks("nomatch").isEmpty())
    }

    // --- getTracksByAlbum ---

    @Test
    fun getTracksByAlbum_matchesExactAlbum() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "A", album = "Revolver"),
            sampleTrack(id = 2L, title = "B", album = "Revolver"),
            sampleTrack(id = 3L, title = "C", album = "Other"),
        ))
        val results = repo.getTracksByAlbum("Revolver")
        assertEquals(2, results.size)
        assertTrue(results.all { it.album == "Revolver" })
    }

    @Test
    fun getTracksByAlbum_noMatch_returnsEmpty() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(sampleTrack(id = 1L, album = "Revolver")))
        assertTrue(repo.getTracksByAlbum("Nonexistent").isEmpty())
    }

    // --- getTracksByArtist ---

    @Test
    fun getTracksByArtist_matchesExactArtist() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(
            sampleTrack(id = 1L, title = "A", artist = "Beatles"),
            sampleTrack(id = 2L, title = "B", artist = "Beatles"),
            sampleTrack(id = 3L, title = "C", artist = "Rolling Stones"),
        ))
        val results = repo.getTracksByArtist("Beatles")
        assertEquals(2, results.size)
        assertTrue(results.all { it.artist == "Beatles" })
    }

    @Test
    fun getTracksByArtist_noMatch_returnsEmpty() = runBlocking {
        val repo = repoWith()
        repo.saveTracks(listOf(sampleTrack(id = 1L, artist = "Beatles")))
        assertTrue(repo.getTracksByArtist("Nonexistent").isEmpty())
    }
}
