package com.example.myapplication.ui.screens

import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.data.model.DiaryEntry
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
fun DiaryFeedScreen(
    viewModel: DiaryViewModel,
    onNavigateToAdd: () -> Unit
) {
    val entries by viewModel.filteredEntries.collectAsState()
    val allEntries by viewModel.allEntries.collectAsState(initial = emptyList())
    val feedSearchQuery by viewModel.feedSearchQuery.collectAsState()
    val selectedFeedMood by viewModel.selectedFeedMood.collectAsState()
    val playingAudioUrl by viewModel.playingAudioUrl.collectAsState()
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()

    val context = LocalContext.current
    var showSpotifyConfigDialog by remember { mutableStateOf(false) }
    var entryToEdit by remember { mutableStateOf<DiaryEntry?>(null) }
    var entryToDelete by remember { mutableStateOf<DiaryEntry?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopAudioPreview()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = GreenPrimary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Music Diary",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSpotifyConfigDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = "Spotify Setup",
                            tint = GreenPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.stopAudioPreview()
                    onNavigateToAdd()
                },
                containerColor = GreenPrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Entry")
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Insights Stats Banner Card
            if (allEntries.isNotEmpty()) {
                val topMood = remember(allEntries) {
                    allEntries.groupBy { it.mood }
                        .maxByOrNull { it.value.size }?.key ?: "✨ Happy"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Your Music Memories",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "${allEntries.size} Track Memories",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextLight
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Top Mood:",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(
                                text = topMood,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GreenPrimary,
                                modifier = Modifier
                                    .background(DarkSurfaceVariant, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Search & Filter Controls
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                OutlinedTextField(
                    value = feedSearchQuery,
                    onValueChange = { viewModel.onFeedSearchQueryChanged(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search song, artist, or memory note...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GreenPrimary) },
                    trailingIcon = {
                        if (feedSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onFeedSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextMuted)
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

                Spacer(modifier = Modifier.height(8.dp))

                // Mood Filters Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.feedMoodFilters) { mood ->
                        val isSelected = selectedFeedMood == mood
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onFeedMoodSelected(mood) },
                            label = { Text(mood, fontFamily = FontFamily.SansSerif, fontSize = 12.sp) },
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

            Spacer(modifier = Modifier.height(4.dp))

            // Main Feed List
            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (allEntries.isEmpty()) "Your music diary is empty." else "No memories match your filter.",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 15.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (allEntries.isEmpty()) {
                            Button(
                                onClick = onNavigateToAdd,
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add First Song Entry", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            TextButton(onClick = {
                                viewModel.onFeedSearchQueryChanged("")
                                viewModel.onFeedMoodSelected("All")
                            }) {
                                Text("Clear Filters", color = GreenPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        EnhancedDiaryCard(
                            entry = entry,
                            isPlayingAudio = playingAudioUrl == entry.previewUrl && isAudioPlaying,
                            onToggleAudio = { viewModel.toggleAudioPreview(entry.previewUrl) },
                            onShare = { viewModel.shareEntry(context, entry) },
                            onEdit = { entryToEdit = entry },
                            onDelete = { entryToDelete = entry },
                            onOpenSpotify = {
                                val url = entry.effectiveSpotifyUrl
                                if (url.isNotBlank()) {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSpotifyConfigDialog) {
        SpotifyConfigDialog(
            viewModel = viewModel,
            onDismiss = { showSpotifyConfigDialog = false }
        )
    }

    entryToEdit?.let { entry ->
        EditEntryDialog(
            entry = entry,
            availableMoods = viewModel.availableMoods,
            onDismiss = { entryToEdit = null },
            onSave = { updatedEntry ->
                viewModel.updateEntry(updatedEntry)
                entryToEdit = null
            },
            onDelete = {
                entryToEdit = null
                entryToDelete = entry
            }
        )
    }

    entryToDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            containerColor = DarkSurface,
            title = {
                Text(
                    text = "Delete Memory?",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextLight
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${entry.songTitle}\" by ${entry.artistName} from your diary?",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEntry(entry)
                        entryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Delete", fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text("Cancel", fontFamily = FontFamily.SansSerif, color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun EnhancedDiaryCard(
    entry: DiaryEntry,
    isPlayingAudio: Boolean,
    onToggleAudio: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenSpotify: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, if (isPlayingAudio) GreenPrimary else BorderDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: Album Cover + Track Details + Audio Preview Button + Mood Tag
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    if (!entry.albumArtUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = entry.albumArtUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GreenPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = GreenPrimary)
                        }
                    }

                    // Audio Play Overlay if previewUrl available
                    if (!entry.previewUrl.isNullOrEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.45f))
                                .clickable { onToggleAudio() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play Preview",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.songTitle,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.artistName,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = entry.mood,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    color = GreenPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // User Memory Note
            Text(
                text = entry.note,
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                color = TextLight,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Row: Formatted Date + Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val formattedDate = DateFormat.format("dd MMM yyyy • hh:mm a", entry.timestamp).toString()
                Text(
                    text = formattedDate,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onOpenSpotify) {
                        Text("Spotify", color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = GreenPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EditEntryDialog(
    entry: DiaryEntry,
    availableMoods: List<String>,
    onDismiss: () -> Unit,
    onSave: (DiaryEntry) -> Unit,
    onDelete: () -> Unit
) {
    var editedNote by remember { mutableStateOf(entry.note) }
    var editedMood by remember { mutableStateOf(entry.mood) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text(
                text = "Edit Memory",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextLight
            )
        },
        text = {
            Column {
                Text(
                    text = "${entry.songTitle} by ${entry.artistName}",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Mood", fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableMoods) { mood ->
                        val isSelected = editedMood == mood
                        FilterChip(
                            selected = isSelected,
                            onClick = { editedMood = mood },
                            label = { Text(mood, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextMuted
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Memory Note", fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = editedNote,
                    onValueChange = { editedNote = it },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (editedNote.isNotBlank()) {
                        onSave(entry.copy(note = editedNote.trim(), mood = editedMood))
                    }
                },
                enabled = editedNote.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                Text("Save Changes", fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onDelete()
                    }
                ) {
                    Text("Delete", fontFamily = FontFamily.SansSerif, color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", fontFamily = FontFamily.SansSerif, color = TextMuted)
                }
            }
        }
    )
}