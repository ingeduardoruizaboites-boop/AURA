package com.aura.core.media.filter

object TrackFilter {

    private const val MIN_DURATION_MS = 30_000L
    private const val MAX_DURATION_MS = 7_200_000L

    private val EXCLUDED_EXTENSIONS = setOf("amr", "3gp", "m4b", "opus")

    private val EXCLUDED_PATH_SEGMENTS = listOf(
        "/WhatsApp/",
        "/WhatsApp Audio/",
        "/Telegram/",
        "/Telegram Audio/",
        "/Telegram Voice/",
        "/Messenger/",
        "/Messenger Audio/",
        "/Signal/",
        "/Signal Audio/",
        "/Voice Recorder/",
        "/Voice Memo/",
        "/Recordings/",
        "/Sound Recorder/",
        "/Ringtones/",
        "/Alarms/",
        "/Notifications/",
        "/Podcasts/",
        "/Audiobooks/",
    )

    fun shouldExclude(path: String, durationMs: Long): Boolean {
        if (durationMs < MIN_DURATION_MS || durationMs > MAX_DURATION_MS) return true
        val extension = path.substringAfterLast('.', "").lowercase()
        if (extension in EXCLUDED_EXTENSIONS) return true
        val lowerPath = path.lowercase()
        return EXCLUDED_PATH_SEGMENTS.any { lowerPath.contains(it.lowercase()) }
    }
}
