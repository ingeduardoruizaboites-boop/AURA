package com.aura.core.data.dao

import com.aura.core.data.entity.TrackEntity

class FakeTrackDao : TrackDao {

    private val store = mutableListOf<TrackEntity>()

    override suspend fun getAll(): List<TrackEntity> =
        store.sortedBy { it.title }

    override suspend fun getById(id: Long): TrackEntity? =
        store.firstOrNull { it.id == id }

    override suspend fun search(query: String): List<TrackEntity> =
        store.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
        }.sortedBy { it.title }

    override suspend fun getByAlbum(album: String): List<TrackEntity> =
        store.filter { it.album == album }.sortedBy { it.title }

    override suspend fun getByArtist(artist: String): List<TrackEntity> =
        store.filter { it.artist == artist }.sortedBy { it.title }

    override suspend fun insertAll(tracks: List<TrackEntity>) {
        tracks.forEach { newTrack ->
            store.removeAll { it.id == newTrack.id }
            store.add(newTrack)
        }
    }

    override suspend fun deleteAll() {
        store.clear()
    }
}
