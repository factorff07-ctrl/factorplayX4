package com.example.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import com.example.player.AudioTrackInfo
import com.example.ui.PlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onBackClick: () -> Unit
) {
    val volumeBoost by viewModel.volumeBoost.collectAsState()
    val audioTracks by viewModel.availableAudioTracks.collectAsState()
    var showAudioTracksBottomSheet by remember { mutableStateOf(false) }
    
    // We don't want a Scaffold to restrict the player
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    player = viewModel.mediaEngine.player
                    useController = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        
        // Custom Overlay for Audio Boost
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(8.dp)
        ) {
            Text("Volume Boost: ${(volumeBoost * 100).toInt()}%", color = Color.White)
            Slider(
                value = volumeBoost,
                onValueChange = { viewModel.setVolumeBoost(it) },
                valueRange = 0f..2f,
                modifier = Modifier.width(150.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            var audioDelay by remember { mutableStateOf(0f) }
            Text("Audio Delay: ${audioDelay.toInt()} ms", color = Color.White)
            Slider(
                value = audioDelay,
                onValueChange = { audioDelay = it },
                valueRange = -1000f..1000f,
                modifier = Modifier.width(150.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { showAudioTracksBottomSheet = true }) {
                Icon(Icons.Default.Audiotrack, contentDescription = "Audio Tracks")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Audio Tracks")
            }
        }
        
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        
        if (showAudioTracksBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAudioTracksBottomSheet = false }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Audio Tracks",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    if (audioTracks.isEmpty()) {
                        Text("No multiple audio tracks found.")
                    } else {
                        LazyColumn {
                            items(audioTracks) { track ->
                                AudioTrackItem(track = track) {
                                    viewModel.selectAudioTrack(track.groupIndex, track.trackIndex)
                                    showAudioTracksBottomSheet = false
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun AudioTrackItem(track: AudioTrackInfo, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (track.isSelected) {
            Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
        } else {
            Spacer(modifier = Modifier.width(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = track.name,
                style = MaterialTheme.typography.bodyLarge,
                color = if (track.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (track.language != null) {
                Text(
                    text = "Language: ${track.language}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

