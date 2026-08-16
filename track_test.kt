package com.example

import androidx.media3.common.Tracks
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.exoplayer.ExoPlayer

fun test(player: ExoPlayer) {
    val tracks = player.currentTracks
    val groups = tracks.groups
    val audioGroups = groups.filter { it.type == androidx.media3.common.C.TRACK_TYPE_AUDIO }
    
    // Select track
    val trackGroup = audioGroups[0].mediaTrackGroup
    val params = player.trackSelectionParameters
        .buildUpon()
        .setOverrideForType(
            TrackSelectionOverride(trackGroup, 0)
        )
        .build()
    player.trackSelectionParameters = params
}
