package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.SettingsRepository
import com.example.player.MediaEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlayerViewModel(val mediaEngine: MediaEngine, private val settingsRepository: SettingsRepository) : ViewModel() {

    private val _volumeBoost = MutableStateFlow(1.0f)
    val volumeBoost = _volumeBoost.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed = _playbackSpeed.asStateFlow()

    init {
        // Start a loop to poll current position
        viewModelScope.launch {
            while (true) {
                // Not ideal, better to expose a StateFlow from MediaEngine, but ExoPlayer position is polled anyway
                delay(500)
            }
        }
        
        viewModelScope.launch {
            mediaEngine.availableAudioTracks.collect { tracks ->
                val preferredLang = settingsRepository.preferredAudioLanguage.first()
                if (preferredLang != "System Default" && preferredLang != "Original") {
                    val targetTrack = tracks.find { it.language?.equals(preferredLang, ignoreCase = true) == true }
                    if (targetTrack != null && !targetTrack.isSelected) {
                        mediaEngine.selectAudioTrack(targetTrack.groupIndex, targetTrack.trackIndex)
                    }
                }
            }
        }
    }

    fun playMedia(uri: String) {
        mediaEngine.playUri(uri)
    }

    fun togglePlayPause() {
        mediaEngine.togglePlayPause()
    }

    fun setVolumeBoost(boost: Float) {
        _volumeBoost.value = boost
        mediaEngine.setVolumeBoost(boost)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        mediaEngine.setPlaybackSpeed(speed)
    }
    
    val availableAudioTracks = mediaEngine.availableAudioTracks

    fun selectAudioTrack(groupIndex: Int, trackIndex: Int) {
        mediaEngine.selectAudioTrack(groupIndex, trackIndex)
    }
    
    fun seekTo(position: Long) {
        mediaEngine.seekTo(position)
    }

    override fun onCleared() {
        super.onCleared()
        // DO NOT release mediaEngine here if it's an app-level singleton and we want background play
        // However, if we don't implement a Service yet, we might want to release.
    }
}
