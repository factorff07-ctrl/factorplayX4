package com.example.repository

import com.example.domain.MediaItemModel
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun getAllMedia(): Flow<List<MediaItemModel>>
    fun getVideos(): Flow<List<MediaItemModel>>
    fun getAudio(): Flow<List<MediaItemModel>>
    fun getFolders(): Flow<List<String>>
    fun getMediaByFolder(folderName: String): Flow<List<MediaItemModel>>
}
