package com.aura.core.domain.contract

import com.aura.core.domain.model.Track

interface LibraryRepository {

    suspend fun getAllTracks(): List<Track>

    suspend fun getTrackById(id: Long): Track?

    suspend fun searchTracks(query: String): List<Track>

    suspend fun getTracksByAlbum(album: String): List<Track>

    suspend fun getTracksByArtist(artist: String): List<Track>

    suspend fun saveTracks(tracks: List<Track>)

    suspend fun clearAll()
}
