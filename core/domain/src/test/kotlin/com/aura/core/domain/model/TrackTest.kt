package com.aura.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TrackTest {

    private fun sample() = Track(
        id = 1L,
        title = "Sample",
        artist = "Artist",
        album = "Album",
        durationMs = 210_000L,
        uri = "content://media/external/audio/media/1",
        path = "/storage/emulated/0/Music/sample.mp3",
    )

    @Test
    fun equals_when_all_fields_match() {
        assertEquals(sample(), sample())
    }

    @Test
    fun not_equals_when_id_differs() {
        val a = sample()
        val b = a.copy(id = 2L)
        assertNotEquals(a, b)
    }

    @Test
    fun copy_preserves_other_fields() {
        val original = sample()
        val copy = original.copy(title = "Changed")
        assertEquals("Changed", copy.title)
        assertEquals(original.id, copy.id)
        assertEquals(original.artist, copy.artist)
        assertEquals(original.album, copy.album)
        assertEquals(original.durationMs, copy.durationMs)
        assertEquals(original.uri, copy.uri)
    }
}
