package com.aura.core.domain.contract

import com.aura.core.domain.model.RepeatMode

interface PlaybackController {

    suspend fun setQueue(trackIds: List<Long>, startIndex: Int = 0)

    suspend fun play()

    suspend fun pause()

    suspend fun seekTo(positionMs: Long)

    suspend fun setRepeatMode(mode: RepeatMode)

    suspend fun setShuffle(enabled: Boolean)
}
