package com.example.myapplication.data.model

import com.google.gson.annotations.SerializedName
import java.net.URLEncoder

data class ITunesSearchResponse(
    @SerializedName("resultCount") val resultCount: Int,
    @SerializedName("results") val results: List<ITunesTrackDto>?
)

data class ITunesTrackDto(
    @SerializedName("trackId") val trackId: Long?,
    @SerializedName("trackName") val trackName: String?,
    @SerializedName("artistName") val artistName: String?,
    @SerializedName("collectionName") val collectionName: String?,
    @SerializedName("artworkUrl100") val artworkUrl100: String?,
    @SerializedName("previewUrl") val previewUrl: String?,
    @SerializedName("trackViewUrl") val trackViewUrl: String?
) {
    fun toDomainModel(): SpotifyTrack {
        val name = trackName ?: "Unknown Song"
        val artist = artistName ?: "Unknown Artist"
        val album = collectionName ?: "Single"
        val highResArt = artworkUrl100?.replace("100x100bb", "600x600bb")
        val searchQuery = try {
            URLEncoder.encode("$name $artist", "UTF-8")
        } catch (_: Exception) {
            "$name $artist".replace(" ", "%20")
        }
        val spotifySearchUrl = "https://open.spotify.com/search/$searchQuery"

        return SpotifyTrack(
            id = "itunes_${trackId ?: System.currentTimeMillis()}",
            name = name,
            artistName = artist,
            albumName = album,
            albumArtUrl = highResArt,
            previewUrl = previewUrl,
            spotifyUrl = spotifySearchUrl
        )
    }
}
