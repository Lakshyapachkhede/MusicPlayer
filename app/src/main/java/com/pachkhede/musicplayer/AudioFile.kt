package com.pachkhede.musicplayer

data class AudioFile(
    val title: String,
    val path: String,
    val artist: String,
    val duration: Long,
    val albumId: Long
)
