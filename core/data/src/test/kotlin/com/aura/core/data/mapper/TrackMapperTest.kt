package com.aura.core.data.mapper

import com.aura.core.data.entity.TrackEntity
import com.aura.core.domain.model.Track
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackMapperTest {

    private fun sampleEntity() = TrackEntity(
        id = 1L,
        title = "Sample",
        artist = "Artist",
        album = "Album",
        durationMs = 210_000L,
        uri = "content://media/external/audio/media/1",
        path = "/storage/emulated/0/Music/sample.mp3",
    )

    private fun sampleDomain() = Track(
        id = 1L,
        title = "Sample",
        artist = "Artist",
        album = "Album",
        durationMs = 210_000L,
        uri = "content://media/external/audio/media/1",
        path = "/storage/emulated/0/Music/sample.mp3",
    )

    @Test
    fun entity_toDomain_toEntity_roundTrip() {
        val original = sampleEntity()
        val roundTripped = original.toDomain().toEntity()
        assertEquals(original, roundTripped)
    }

    @Test
    fun domain_toEntity_toDomain_roundTrip() {
        val original = sampleDomain()
        val roundTripped = original.toEntity().toDomain()
        assertEquals(original, roundTripped)
    }

    @Test
    fun toDomain_maps_all_fields() {
        val entity = sampleEntity()
        val domain = entity.toDomain()
        assertEquals(entity.id, domain.id)
        assertEquals(entity.title, domain.title)
        assertEquals(entity.artist, domain.artist)
        assertEquals(entity.album, domain.album)
        assertEquals(entity.durationMs, domain.durationMs)
        assertEquals(entity.uri, domain.uri)
        assertEquals(entity.path, domain.path)
    }

    @Test
    fun toEntity_maps_all_fields() {
        val domain = sampleDomain()
        val entity = domain.toEntity()
        assertEquals(domain.id, entity.id)
        assertEquals(domain.title, entity.title)
        assertEquals(domain.artist, entity.artist)
        assertEquals(domain.album, entity.album)
        assertEquals(domain.durationMs, entity.durationMs)
        assertEquals(domain.uri, entity.uri)
        assertEquals(domain.path, entity.path)
    }

    @Test
    fun toDomain_empty_strings_preserved() {
        val entity = TrackEntity(
            id = 1L,
            title = "",
            artist = "",
            album = "",
            durationMs = 210_000L,
            uri = "",
            path = "",
        )
        val domain = entity.toDomain()
        assertEquals("", domain.title)
        assertEquals("", domain.artist)
        assertEquals("", domain.album)
        assertEquals("", domain.uri)
        assertEquals("", domain.path)
    }

    @Test
    fun toDomain_zero_duration_preserved() {
        val entity = sampleEntity().copy(durationMs = 0L)
        val domain = entity.toDomain()
        assertEquals(0L, domain.durationMs)
    }

    @Test
    fun toDomain_max_duration_preserved() {
        val entity = sampleEntity().copy(durationMs = Long.MAX_VALUE)
        val domain = entity.toDomain()
        assertEquals(Long.MAX_VALUE, domain.durationMs)
    }

    @Test
    fun toDomain_zero_id_preserved() {
        val entity = sampleEntity().copy(id = 0L)
        val domain = entity.toDomain()
        assertEquals(0L, domain.id)
    }

    @Test
    fun toDomain_unicode_title_preserved() {
        val entity = sampleEntity().copy(title = "Cancion nona -- 日本語")
        val domain = entity.toDomain()
        assertEquals("Cancion nona -- 日本語", domain.title)
    }

    @Test
    fun toDomain_long_path_preserved() {
        val longPath = "/storage/emulated/0/" + "a/".repeat(100) + "song.mp3"
        val entity = sampleEntity().copy(path = longPath)
        val domain = entity.toDomain()
        assertEquals(longPath, domain.path)
    }

    @Test
    fun toEntity_empty_strings_preserved() {
        val domain = Track(
            id = 1L,
            title = "",
            artist = "",
            album = "",
            durationMs = 0L,
            uri = "",
            path = "",
        )
        val entity = domain.toEntity()
        assertEquals("", entity.title)
        assertEquals("", entity.artist)
        assertEquals("", entity.album)
        assertEquals("", entity.uri)
        assertEquals("", entity.path)
        assertEquals(0L, entity.durationMs)
    }

    @Test
    fun toEntity_unicode_title_preserved() {
        val domain = sampleDomain().copy(title = "Cancion nona -- 日本語")
        val entity = domain.toEntity()
        assertEquals("Cancion nona -- 日本語", entity.title)
    }
}
