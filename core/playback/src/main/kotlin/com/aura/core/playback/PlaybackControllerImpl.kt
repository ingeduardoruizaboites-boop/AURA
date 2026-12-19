package com.aura.core.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.aura.core.domain.contract.PlaybackController
import com.aura.core.domain.model.RepeatMode
import com.aura.core.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PlaybackControllerImpl(
    private val player: Player,
) : PlaybackController {

    override suspend fun setQueue(tracks: List<Track>, startIndex: Int) {
        withContext(Dispatchers.Main.immediate) {
            val items = tracks.map { it.toMediaItem() }
            player.setMediaItems(items, startIndex, 0L)
            player.prepare()
        }
    }

    override suspend fun play() {
        withContext(Dispatchers.Main.immediate) {
            player.play()
        }
    }

    override suspend fun pause() {
        withContext(Dispatchers.Main.immediate) {
            player.pause()
        }
    }

    override suspend fun seekTo(positionMs: Long) {
        withContext(Dispatchers.Main.immediate) {
            player.seekTo(positionMs)
        }
    }

    override suspend fun setRepeatMode(mode: RepeatMode) {
        withContext(Dispatchers.Main.immediate) {
            player.repeatMode = when (mode) {
                RepeatMode.OFF -> Player.REPEAT_MODE_OFF
                RepeatMode.ALL -> Player.REPEAT_MODE_ALL
                RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            }
        }
    }

    override suspend fun setShuffle(enabled: Boolean) {
        withContext(Dispatchers.Main.immediate) {
            player.shuffleModeEnabled = enabled
        }
    }

    private fun Track.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .build()
            )
            .build()
}
