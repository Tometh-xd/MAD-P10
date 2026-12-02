package com.example.myapplication.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.DiaryStorage
import com.example.myapplication.data.model.DiaryEntry
import com.example.myapplication.data.model.SpotifyTrack
import com.example.myapplication.data.repository.DiaryRepository
import com.example.myapplication.data.repository.SpotifyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiaryViewModel(
    private val diaryRepository: DiaryRepository,
    private val storage: DiaryStorage,
    private val spotifyRepository: SpotifyRepository = SpotifyRepository()
) : ViewModel() {

    // Audio Preview Player State
    private var mediaPlayer: MediaPlayer? = null
    private val _playingAudioUrl = MutableStateFlow<String?>(null)
    val playingAudioUrl: StateFlow<String?> = _playingAudioUrl.asStateFlow()

    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying.asStateFlow()

    // Room Database Flow
    val allEntries: FlowState = diaryRepository.allEntries

    // Feed Search & Mood Filter
    private val _feedSearchQuery = MutableStateFlow("")
    val feedSearchQuery: StateFlow<String> = _feedSearchQuery.asStateFlow()

    private val _selectedFeedMood = MutableStateFlow("All")
    val selectedFeedMood: StateFlow<String> = _selectedFeedMood.asStateFlow()

    // Reactive Filtered Feed Entries
    val filteredEntries: StateFlow<List<DiaryEntry>> = combine(
        diaryRepository.allEntries,
        _feedSearchQuery,
        _selectedFeedMood
    ) { entries, query, moodFilter ->
        entries.filter { entry ->
            val matchesMood = moodFilter == "All" || entry.mood.contains(moodFilter, ignoreCase = true) || moodFilter.contains(entry.mood, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    entry.songTitle.contains(query, ignoreCase = true) ||
                    entry.artistName.contains(query, ignoreCase = true) ||
                    entry.note.contains(query, ignoreCase = true)
            matchesMood && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Spotify Source Tab: "search", "recently_played", "liked", "custom"
    private val _songSourceTab = MutableStateFlow("search")
    val songSourceTab: StateFlow<String> = _songSourceTab.asStateFlow()

    // Spotify Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SpotifyTrack>>(emptyList())
    val searchResults: StateFlow<List<SpotifyTrack>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _apiErrorMessage = MutableStateFlow<String?>(null)
    val apiErrorMessage: StateFlow<String?> = _apiErrorMessage.asStateFlow()

    private var searchJob: Job? = null

    // New Entry Form State
    private val _selectedTrack = MutableStateFlow<SpotifyTrack?>(null)
    val selectedTrack: StateFlow<SpotifyTrack?> = _selectedTrack.asStateFlow()

    private val _noteText = MutableStateFlow("")
    val noteText: StateFlow<String> = _noteText.asStateFlow()

    private val _selectedMood = MutableStateFlow("✨ Happy")
    val selectedMood: StateFlow<String> = _selectedMood.asStateFlow()

    val availableMoods = listOf(
        "✨ Happy",
        "🌧️ Nostalgic",
        "🔥 Energetic",
        "😌 Chill",
        "💔 Heartbreak",
        "🌙 Night Vibes",
        "🚗 Roadtrip"
    )

    val feedMoodFilters = listOf("All") + availableMoods

    init {
        val savedId = storage.getSpotifyClientId()
        val savedSecret = storage.getSpotifyClientSecret()
        val savedToken = storage.getSpotifyUserToken()
        if (savedId.isNotBlank() && savedSecret.isNotBlank()) {
            spotifyRepository.setCredentials(savedId, savedSecret)
        }
        if (savedToken.isNotBlank()) {
            spotifyRepository.setUserAccessToken(savedToken)
        }

        viewModelScope.launch {
            diaryRepository.loadEntries()
        }
    }

    fun onFeedSearchQueryChanged(query: String) {
        _feedSearchQuery.value = query
    }

    fun onFeedMoodSelected(mood: String) {
        _selectedFeedMood.value = mood
    }

    fun setSongSourceTab(tab: String) {
        _songSourceTab.value = tab
        searchJob?.cancel()
        viewModelScope.launch {
            _isSearching.value = true
            _apiErrorMessage.value = null
            when (tab) {
                "recently_played" -> {
                    val result = spotifyRepository.getRecentlyPlayed()
                    _searchResults.value = result.getOrDefault(emptyList())
                    _apiErrorMessage.value = spotifyRepository.lastErrorMessage
                }
                "liked" -> {
                    val result = spotifyRepository.getLikedSongs()
                    _searchResults.value = result.getOrDefault(emptyList())
                    _apiErrorMessage.value = spotifyRepository.lastErrorMessage
                }
                "search" -> {
                    onSearchQueryChanged(_searchQuery.value)
                }
                else -> {
                    _searchResults.value = emptyList()
                }
            }
            _isSearching.value = false
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (query.isBlank()) {
                _searchResults.value = emptyList()
                _apiErrorMessage.value = null
                _isSearching.value = false
                return@launch
            }
            _isSearching.value = true
            // Lightning-fast 100ms debounce for immediate response while typing
            delay(100L)
            _apiErrorMessage.value = null
            val result = spotifyRepository.searchTracks(query)
            _searchResults.value = result.getOrDefault(emptyList())
            _apiErrorMessage.value = spotifyRepository.lastErrorMessage
            _isSearching.value = false
        }
    }

    fun selectTrack(track: SpotifyTrack?) {
        _selectedTrack.value = track
    }

    fun selectCustomTrack(title: String, artist: String) {
        val cleanTitle = title.trim().ifBlank { "Custom Song" }
        val cleanArtist = artist.trim().ifBlank { "Unknown Artist" }
        val query = "$cleanTitle $cleanArtist"
        val searchQuery = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (_: Exception) {
            query.replace(" ", "%20")
        }
        val customTrack = SpotifyTrack(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanTitle,
            artistName = cleanArtist,
            albumName = "Custom Entry",
            albumArtUrl = null,
            previewUrl = null,
            spotifyUrl = "https://open.spotify.com/search/$searchQuery"
        )
        _selectedTrack.value = customTrack
    }

    fun setSpotifyCredentials(clientId: String, clientSecret: String) {
        storage.saveSpotifyCredentials(clientId, clientSecret)
        spotifyRepository.setCredentials(clientId, clientSecret)
        if (_searchQuery.value.isNotBlank()) {
            onSearchQueryChanged(_searchQuery.value)
        }
    }

    fun setUserToken(token: String) {
        storage.saveSpotifyUserToken(token)
        spotifyRepository.setUserAccessToken(token)
        setSongSourceTab(_songSourceTab.value)
    }

    fun onNoteTextChanged(note: String) {
        _noteText.value = note
    }

    fun onMoodSelected(mood: String) {
        _selectedMood.value = mood
    }

    fun saveDiaryEntry(onSuccess: () -> Unit) {
        val track = _selectedTrack.value ?: return
        val note = _noteText.value.trim()
        if (note.isBlank()) return

        val finalSpotifyUrl = if (track.spotifyUrl.contains("spotify.com") || track.spotifyUrl.contains("spotify:")) {
            track.spotifyUrl
        } else {
            val query = "${track.name} ${track.artistName}".trim()
            val encodedQuery = try {
                java.net.URLEncoder.encode(query, "UTF-8")
            } catch (_: Exception) {
                query.replace(" ", "%20")
            }
            "https://open.spotify.com/search/$encodedQuery"
        }

        val entry = DiaryEntry(
            songTitle = track.name,
            artistName = track.artistName,
            albumName = track.albumName,
            albumArtUrl = track.albumArtUrl,
            previewUrl = track.previewUrl,
            spotifyUrl = finalSpotifyUrl,
            note = note,
            mood = _selectedMood.value,
            timestamp = System.currentTimeMillis()
        )

        viewModelScope.launch(Dispatchers.IO) {
            diaryRepository.addEntry(entry)
            withContext(Dispatchers.Main) {
                resetAddForm()
                onSuccess()
            }
        }
    }

    fun updateEntry(entry: DiaryEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            diaryRepository.updateEntry(entry)
        }
    }

    fun deleteEntry(entry: DiaryEntry) {
        if (_playingAudioUrl.value == entry.previewUrl) {
            stopAudioPreview()
        }
        viewModelScope.launch(Dispatchers.IO) {
            diaryRepository.deleteEntry(entry)
        }
    }

    // Audio Preview Player Control
    fun toggleAudioPreview(previewUrl: String?) {
        if (previewUrl.isNullOrBlank()) return

        if (_playingAudioUrl.value == previewUrl && _isAudioPlaying.value) {
            pauseAudioPreview()
            return
        }

        stopAudioPreview()
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(previewUrl)
                setOnPreparedListener { mp ->
                    mp.start()
                    _playingAudioUrl.value = previewUrl
                    _isAudioPlaying.value = true
                }
                setOnCompletionListener {
                    _isAudioPlaying.value = false
                    _playingAudioUrl.value = null
                }
                setOnErrorListener { _, _, _ ->
                    _isAudioPlaying.value = false
                    _playingAudioUrl.value = null
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("DiaryViewModel", "Failed to play audio preview", e)
            _isAudioPlaying.value = false
            _playingAudioUrl.value = null
        }
    }

    private fun pauseAudioPreview() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _isAudioPlaying.value = false
            }
        }
    }

    fun stopAudioPreview() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            } catch (e: Exception) {
                Log.e("DiaryViewModel", "Error stopping MediaPlayer", e)
            }
        }
        mediaPlayer = null
        _isAudioPlaying.value = false
        _playingAudioUrl.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopAudioPreview()
    }

    private fun resetAddForm() {
        _selectedTrack.value = null
        _noteText.value = ""
        _selectedMood.value = "✨ Happy"
        _searchQuery.value = ""
        _songSourceTab.value = "search"
        _searchResults.value = emptyList()
        _apiErrorMessage.value = null
    }

    fun shareEntry(context: Context, entry: DiaryEntry) {
        val shareText = """
            🎵 Music Diary:
            "${entry.songTitle}" by ${entry.artistName}
            Mood: ${entry.mood}
            
            Memory: "${entry.note}"
            
            Spotify Link: ${entry.effectiveSpotifyUrl}
        """.trimIndent()

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, "Share Music Diary")
        context.startActivity(shareIntent)
    }
}

private typealias FlowState = kotlinx.coroutines.flow.Flow<List<DiaryEntry>>

class DiaryViewModelFactory(
    private val diaryRepository: DiaryRepository,
    private val storage: DiaryStorage
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DiaryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DiaryViewModel(diaryRepository, storage) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}