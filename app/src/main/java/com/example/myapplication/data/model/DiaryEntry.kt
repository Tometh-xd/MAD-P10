package com.example.myapplication.data.model

data class DiaryEntry(
    val id: Long = System.currentTimeMillis(),
    val songTitle: String,
    val artistName: String,
    val albumName: String = "",
    val albumArtUrl: String? = null,
    val previewUrl: String? = null,
    val spotifyUrl: String = "",
    val note: String,
    val mood: String = "🎵 General",
    val timestamp: Long = System.currentTimeMillis()
)