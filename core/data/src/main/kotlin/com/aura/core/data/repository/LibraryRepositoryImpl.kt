package com.aura.core.data.repository

import com.aura.core.data.dao.TrackDao
import com.aura.core.data.mapper.toDomain
import com.aura.core.data.mapper.toEntity
import com.aura.core.domain.contract.LibraryRepository
import com.aura.core.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LibraryRepositoryImpl(
    private val trackDao: TrackDao,
) : LibraryRepository {

    override suspend fun getAllTracks(): List<Track> =
        withContext(Dispatchers.IO) { trackDao.getAll().map { it.toDomain() } }

    override suspend fun getTrackById(id: Long): Track? =
        withContext(Dispatchers.IO) { trackDao.getById(id)?.toDomain() }

    override suspend fun searchTracks(query: String): List<Track> =
        withContext(Dispatchers.IO) { trackDao.search(query).map { it.toDomain() } }

    override suspend fun getTracksByAlbum(album: String): List<Track> =
        withContext(Dispatchers.IO) { trackDao.getByAlbum(album).map { it.toDomain() } }

    override suspend fun getTracksByArtist(artist: String): List<Track> =
        withContext(Dispatchers.IO) { trackDao.getByArtist(artist).map { it.toDomain() } }

    override suspend fun saveTracks(tracks: List<Track>) =
        withContext(Dispatchers.IO) { trackDao.insertAll(tracks.map { it.toEntity() }) }

    override suspend fun clearAll() =
        withContext(Dispatchers.IO) { trackDao.deleteAll() }
}
