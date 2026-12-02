package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.data.model.SpotifyTrack
import com.example.myapplication.ui.theme.BorderDark
import com.example.myapplication.ui.theme.DarkBackground
import com.example.myapplication.ui.theme.DarkSurface
import com.example.myapplication.ui.theme.DarkSurfaceVariant
import com.example.myapplication.ui.theme.GreenPrimary
import com.example.myapplication.ui.theme.TextLight
import com.example.myapplication.ui.theme.TextMuted
import com.example.myapplication.ui.viewmodel.DiaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(
    viewModel: DiaryViewModel,
    onNavigateBack: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val songSourceTab by viewModel.songSourceTab.collectAsState()
    val selectedTrack by viewModel.selectedTrack.collectAsState()
    val noteText by viewModel.noteText.collectAsState()
    val selectedMood by viewModel.selectedMood.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val apiErrorMessage by viewModel.apiErrorMessage.collectAsState()
    val playingAudioUrl by viewModel.playingAudioUrl.collectAsState()
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()

    var customSongTitle by remember { mutableStateOf("") }
    var customArtistName by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopAudioPreview()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "New Diary Entry",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.stopAudioPreview()
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step 1: Song Selection Header
            item {
                Column {
                    Text(
                        text = "1. Select or Enter a Song",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedTrack == null) {
                        // Spotify Source Tabs (Search, Recent, Liked, Custom)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = songSourceTab == "search",
                                    onClick = { viewModel.setSongSourceTab("search") },
                                    label = { Text("Search", fontFamily = FontFamily.SansSerif) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GreenPrimary,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = DarkSurfaceVariant,
                                        labelColor = TextMuted,
                                        iconColor = TextMuted
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = songSourceTab == "recently_played",
                                    onClick = { viewModel.setSongSourceTab("recently_played") },
                                    label = { Text("Recent", fontFamily = FontFamily.SansSerif) },
                                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GreenPrimary,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = DarkSurfaceVariant,
                                        labelColor = TextMuted,
                                        iconColor = TextMuted
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = songSourceTab == "liked",
                                    onClick = { viewModel.setSongSourceTab("liked") },
                                    label = { Text("Liked", fontFamily = FontFamily.SansSerif) },
                                    leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GreenPrimary,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = DarkSurfaceVariant,
                                        labelColor = TextMuted,
                                        iconColor = TextMuted
                                    )
                                )
                            }
                            item {
                                FilterChip(
                                    selected = songSourceTab == "custom",
                                    onClick = { viewModel.setSongSourceTab("custom") },
                                    label = { Text("Add Own Song", fontFamily = FontFamily.SansSerif) },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GreenPrimary,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = DarkSurfaceVariant,
                                        labelColor = TextMuted,
                                        iconColor = TextMuted
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (songSourceTab == "search") {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.onSearchQueryChanged(it) },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search track or artist...", color = TextMuted) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GreenPrimary) },
                                trailingIcon = {
                                    if (isSearching) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = GreenPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GreenPrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedTextColor = TextLight,
                                    unfocusedTextColor = TextLight,
                                    focusedContainerColor = DarkSurface,
                                    unfocusedContainerColor = DarkSurface
                                )
                            )
                        }
                    } else {
                        // Selected Song Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.5.dp, GreenPrimary)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!selectedTrack?.albumArtUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = selectedTrack?.albumArtUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GreenPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White)
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        selectedTrack?.name ?: "",
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        selectedTrack?.artistName ?: "",
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 13.sp,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (!selectedTrack?.previewUrl.isNullOrEmpty()) {
                                    val isThisPlaying = playingAudioUrl == selectedTrack?.previewUrl && isAudioPlaying
                                    IconButton(
                                        onClick = { viewModel.toggleAudioPreview(selectedTrack?.previewUrl) },
                                        modifier = Modifier.background(GreenPrimary.copy(alpha = 0.2f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Preview",
                                            tint = GreenPrimary
                                        )
                                    }
                                }

                                IconButton(onClick = { viewModel.selectTrack(null) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Change", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Song Form Item
            if (selectedTrack == null && songSourceTab == "custom") {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "Enter Song Details Manually",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextLight
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = customSongTitle,
                                onValueChange = { customSongTitle = it },
                                label = { Text("Song Title", color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GreenPrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedTextColor = TextLight,
                                    unfocusedTextColor = TextLight,
                                    focusedContainerColor = DarkSurfaceVariant,
                                    unfocusedContainerColor = DarkSurfaceVariant
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = customArtistName,
                                onValueChange = { customArtistName = it },
                                label = { Text("Artist Name", color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GreenPrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedTextColor = TextLight,
                                    unfocusedTextColor = TextLight,
                                    focusedContainerColor = DarkSurfaceVariant,
                                    unfocusedContainerColor = DarkSurfaceVariant
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (customSongTitle.isNotBlank()) {
                                        viewModel.selectCustomTrack(customSongTitle, customArtistName)
                                    }
                                },
                                enabled = customSongTitle.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Use This Song", fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Search Results List Items
            if (selectedTrack == null && songSourceTab != "custom") {
                if (searchResults.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkSurface, RoundedCornerShape(12.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val emptyMessage = apiErrorMessage ?: when (songSourceTab) {
                                "search" -> if (searchQuery.isBlank()) "Type a song or artist name above to search Spotify... Or tap 'Add Own Song' anytime!" else "No Spotify results found for '$searchQuery'. Try another search or use 'Add Own Song'."
                                "recently_played" -> "No Recently Played tracks found. Connect Spotify token in Settings or search above!"
                                "liked" -> "No Liked Songs found. Connect Spotify token in Settings or search above!"
                                else -> "No tracks available."
                            }
                            Text(
                                text = emptyMessage,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                    }
                } else {
                    items(searchResults, key = { it.id }) { track ->
                        TrackSearchResultItem(
                            track = track,
                            isPlayingPreview = playingAudioUrl == track.previewUrl && isAudioPlaying,
                            onSelect = { viewModel.selectTrack(track) },
                            onTogglePreview = { viewModel.toggleAudioPreview(track.previewUrl) }
                        )
                    }
                }
            }

            // Step 2: Select Mood
            item {
                Column {
                    Text(
                        text = "2. Select Mood",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(viewModel.availableMoods) { mood ->
                            val isSelected = selectedMood == mood
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onMoodSelected(mood) },
                                label = { Text(mood, fontFamily = FontFamily.SansSerif, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GreenPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSurfaceVariant,
                                    labelColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }

            // Step 3: Write Memory Note
            item {
                Column {
                    Text(
                        text = "3. Write Your Everyday Memory / Note",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { viewModel.onNoteTextChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        placeholder = { Text("What memory or feeling connects to this song today?", color = TextMuted) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        )
                    )
                }
            }

            // Save Entry Button
            item {
                val canSave = selectedTrack != null && noteText.trim().isNotBlank()

                Button(
                    onClick = {
                        viewModel.stopAudioPreview()
                        viewModel.saveDiaryEntry { onNavigateBack() }
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = DarkSurfaceVariant,
                        disabledContentColor = TextMuted
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Memory to Diary", fontFamily = FontFamily.SansSerif, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TrackSearchResultItem(
    track: SpotifyTrack,
    isPlayingPreview: Boolean,
    onSelect: () -> Unit,
    onTogglePreview: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!track.albumArtUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = track.albumArtUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(GreenPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = GreenPrimary)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.name,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artistName} • ${track.albumName}",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!track.previewUrl.isNullOrEmpty()) {
                IconButton(
                    onClick = onTogglePreview,
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (isPlayingPreview) GreenPrimary else GreenPrimary.copy(alpha = 0.2f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isPlayingPreview) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Preview Audio",
                        tint = if (isPlayingPreview) Color.White else GreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Button(
                onClick = onSelect,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Select", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}