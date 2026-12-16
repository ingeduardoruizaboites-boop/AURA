package com.aura.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aura.core.data.entity.TrackEntity

@Dao
interface TrackDao {

    @Query("SELECT * FROM tracks ORDER BY title ASC")
    suspend fun getAll(): List<TrackEntity>

    @Query("SELECT * FROM tracks WHERE id = :id")
    suspend fun getById(id: Long): TrackEntity?

    @Query("SELECT * FROM tracks WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' OR album LIKE '%' || :query || '%' ORDER BY title ASC")
    suspend fun search(query: String): List<TrackEntity>

    @Query("SELECT * FROM tracks WHERE album = :album ORDER BY title ASC")
    suspend fun getByAlbum(album: String): List<TrackEntity>

    @Query("SELECT * FROM tracks WHERE artist = :artist ORDER BY title ASC")
    suspend fun getByArtist(artist: String): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<TrackEntity>)

    @Query("DELETE FROM tracks")
    suspend fun deleteAll()
}
