package com.aura.core.media.filter

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackFilterTest {

    // --- Duración extrema ---

    @Test
    fun short_duration_under_30s_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/song.mp3", 29_999L))
    }

    @Test
    fun boundary_30s_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/song.mp3", 30_000L))
    }

    @Test
    fun normal_duration_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/song.mp3", 210_000L))
    }

    @Test
    fun boundary_2h_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/long.flac", 7_200_000L))
    }

    @Test
    fun duration_over_2h_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/audiobook.m4b", 7_200_001L))
    }

    // --- Extensiones excluidas ---

    @Test
    fun amr_extension_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/recording.amr", 210_000L))
    }

    @Test
    fun threegp_extension_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/clip.3gp", 210_000L))
    }

    @Test
    fun m4b_extension_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/book.m4b", 210_000L))
    }

    @Test
    fun opus_extension_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/voice.opus", 210_000L))
    }

    @Test
    fun uppercase_amr_extension_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Music/RECORDING.AMR", 210_000L))
    }

    @Test
    fun mp3_extension_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/song.mp3", 210_000L))
    }

    @Test
    fun flac_extension_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/song.flac", 210_000L))
    }

    // --- Paths de mensajería ---

    @Test
    fun whatsapp_audio_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/WhatsApp/Media/WhatsApp Audio/PTT-1.mp3", 210_000L))
    }

    @Test
    fun whatsapp_voice_note_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/WhatsApp/Media/WhatsApp Voice/rec.mp3", 210_000L))
    }

    @Test
    fun telegram_audio_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Telegram/Telegram Audio/song.mp3", 210_000L))
    }

    @Test
    fun telegram_voice_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Telegram/Telegram Voice/message.ogg", 210_000L))
    }

    @Test
    fun messenger_audio_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Messenger/Messenger Audio/note.mp3", 210_000L))
    }

    @Test
    fun signal_audio_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Signal/Signal Audio/voice.mp3", 210_000L))
    }

    // --- Paths de grabadoras y sistema ---

    @Test
    fun voice_recorder_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Voice Recorder/rec_2026_01.mp3", 210_000L))
    }

    @Test
    fun voice_memo_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Voice Memo/memo.mp3", 210_000L))
    }

    @Test
    fun recordings_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Recordings/note.m4a", 210_000L))
    }

    @Test
    fun sound_recorder_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Sound Recorder/rec.mp3", 210_000L))
    }

    @Test
    fun ringtones_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Ringtones/ring.mp3", 210_000L))
    }

    @Test
    fun alarms_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Alarms/alarm.mp3", 210_000L))
    }

    @Test
    fun notifications_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Notifications/notif.mp3", 210_000L))
    }

    @Test
    fun podcasts_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Podcasts/episode.mp3", 210_000L))
    }

    @Test
    fun audiobooks_path_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/Audiobooks/chapter.mp3", 210_000L))
    }

    // --- Case-insensitive ---

    @Test
    fun whatsapp_uppercase_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/WHATSAPP/Audio/voice.mp3", 210_000L))
    }

    @Test
    fun voice_recorder_mixed_case_excluded() {
        assertTrue(TrackFilter.shouldExclude("/storage/emulated/0/voice recorder/x.mp3", 210_000L))
    }

    // --- Casos límite defensivos ---

    @Test
    fun empty_path_with_normal_duration_included() {
        assertFalse(TrackFilter.shouldExclude("", 210_000L))
    }

    @Test
    fun path_without_extension_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/noext", 210_000L))
    }

    @Test
    fun normal_music_folder_included() {
        assertFalse(TrackFilter.shouldExclude("/storage/emulated/0/Music/Artist/Album/song.mp3", 210_000L))
    }
}
