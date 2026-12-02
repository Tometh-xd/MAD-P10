package com.example.myapplication.data.model

import java.net.URLEncoder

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
) {
    val effectiveSpotifyUrl: String
        get() {
            if (spotifyUrl.isNotBlank() && (spotifyUrl.contains("spotify.com") || spotifyUrl.contains("spotify:"))) {
                return spotifyUrl
            }
            val query = "$songTitle $artistName".trim()
            val encodedQuery = try {
                URLEncoder.encode(query, "UTF-8")
            } catch (_: Exception) {
                query.replace(" ", "%20")
            }
            return "https://open.spotify.com/search/$encodedQuery"
        }
}