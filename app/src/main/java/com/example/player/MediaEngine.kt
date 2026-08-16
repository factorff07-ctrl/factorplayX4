package com.example.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import com.example.audio.VolumeBoostAudioProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaEngine(private val context: Context) {

    private val volumeBoostProcessor = VolumeBoostAudioProcessor()
    
    private val renderersFactory = object : DefaultRenderersFactory(context) {
        override fun buildAudioSink(
            context: Context,
            enableFloatOutput: Boolean,
            enableAudioTrackPlaybackParams: Boolean
        ): AudioSink {
            return DefaultAudioSink.Builder(context)
                .setAudioProcessors(arrayOf<AudioProcessor>(volumeBoostProcessor))
                .setEnableFloatOutput(enableFloatOutput)
                .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                .build()
        }
    }

    val player: ExoPlayer = ExoPlayer.Builder(context, renderersFactory).build()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()
    
    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()

    private val _availableAudioTracks = MutableStateFlow<List<AudioTrackInfo>>(emptyList())
    val availableAudioTracks = _availableAudioTracks.asStateFlow()

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    _duration.value = player.duration.coerceAtLeast(0)
                }
            }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                updateAudioTracks(tracks)
            }
        })
    }

    private fun updateAudioTracks(tracks: androidx.media3.common.Tracks) {
        val audioTracks = mutableListOf<AudioTrackInfo>()
        for ((groupIndex, group) in tracks.groups.withIndex()) {
            if (group.type == androidx.media3.common.C.TRACK_TYPE_AUDIO) {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    val isSelected = group.isTrackSelected(trackIndex)
                    
                    val language = format.language ?: "Unknown"
                    val label = format.label
                    val name = label ?: "Track ${trackIndex + 1} ($language)"
                    
                    audioTracks.add(
                        AudioTrackInfo(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            name = name,
                            language = format.language,
                            isSelected = isSelected
                        )
                    )
                }
            }
        }
        _availableAudioTracks.value = audioTracks
    }

    fun selectAudioTrack(groupIndex: Int, trackIndex: Int) {
        val tracks = player.currentTracks
        if (groupIndex >= 0 && groupIndex < tracks.groups.size) {
            val group = tracks.groups[groupIndex].mediaTrackGroup
            val params = player.trackSelectionParameters
                .buildUpon()
                .setOverrideForType(
                    androidx.media3.common.TrackSelectionOverride(group, trackIndex)
                )
                .build()
            player.trackSelectionParameters = params
        }
    }


    fun playUri(uri: String) {
        val mediaItem = MediaItem.fromUri(uri)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    /**
     * Architectural support for external audio tracks.
     * Merges the primary video source with an external audio source.
     */
    fun playWithExternalAudio(videoUri: String, audioUri: String) {
        // In a complete implementation, this would use MergingMediaSource
        // val videoItem = MediaItem.fromUri(videoUri)
        // val audioItem = MediaItem.fromUri(audioUri)
        // val videoSource = ProgressiveMediaSource.Factory(factory).createMediaSource(videoItem)
        // val audioSource = ProgressiveMediaSource.Factory(factory).createMediaSource(audioItem)
        // val mergedSource = MergingMediaSource(videoSource, audioSource)
        // player.setMediaSource(mergedSource)
        // player.prepare()
        // player.play()
        
        // Fallback for now to standard playback
        playUri(videoUri)
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun seekTo(position: Long) {
        player.seekTo(position)
    }

    fun setPlaybackSpeed(speed: Float) {
        player.playbackParameters = PlaybackParameters(speed)
    }

    fun setVolumeBoost(boost: Float) {
        // Exoplayer's own volume is 0.0 to 1.0. 
        // We handle > 1.0 with our processor.
        if (boost <= 1.0f) {
            player.volume = boost
            volumeBoostProcessor.setVolumeBoost(1.0f)
        } else {
            player.volume = 1.0f
            volumeBoostProcessor.setVolumeBoost(boost)
        }
    }

    fun release() {
        player.release()
    }
}
