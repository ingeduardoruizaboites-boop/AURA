package com.aura.core.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    val trackIds: List<Long> = emptyList(),
)
