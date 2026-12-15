package com.aura.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistTest {

    @Test
    fun default_trackIds_is_empty() {
        val p = Playlist(id = 1L, name = "Favs")
        assertTrue(p.trackIds.isEmpty())
    }

    @Test
    fun equals_when_all_fields_match() {
        val a = Playlist(id = 1L, name = "Favs", trackIds = listOf(10L, 20L))
        val b = Playlist(id = 1L, name = "Favs", trackIds = listOf(10L, 20L))
        assertEquals(a, b)
    }

    @Test
    fun not_equals_when_trackIds_differ() {
        val a = Playlist(id = 1L, name = "Favs", trackIds = listOf(10L))
        val b = Playlist(id = 1L, name = "Favs", trackIds = listOf(20L))
        assertNotEquals(a, b)
    }

    @Test
    fun copy_preserves_other_fields() {
        val original = Playlist(id = 1L, name = "Favs", trackIds = listOf(10L, 20L))
        val copy = original.copy(name = "Renamed")
        assertEquals("Renamed", copy.name)
        assertEquals(original.id, copy.id)
        assertEquals(original.trackIds, copy.trackIds)
    }
}
