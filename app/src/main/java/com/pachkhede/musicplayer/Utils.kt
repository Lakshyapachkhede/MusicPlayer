package com.pachkhede.musicplayer

import android.net.Uri
import androidx.core.net.toUri

fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

fun getAlbumArtUri(albumId: Long): Uri {
    return "content://media/external/audio/albumart/$albumId".toUri()
}