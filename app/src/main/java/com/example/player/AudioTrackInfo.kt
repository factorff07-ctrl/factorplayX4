package com.example.player

data class AudioTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val name: String,
    val language: String?,
    val isSelected: Boolean
)
