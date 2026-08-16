package com.example.media

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.domain.MediaItemModel
import com.example.repository.MediaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class MediaStoreScanner(private val context: Context) : MediaRepository {

    override fun getAllMedia(): Flow<List<MediaItemModel>> = flow {
        val videos = getMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, isVideo = true)
        val audio = getMedia(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, isVideo = false)
        emit((videos + audio).sortedByDescending { it.dateAdded })
    }.flowOn(Dispatchers.IO)

    override fun getVideos(): Flow<List<MediaItemModel>> = flow {
        emit(getMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, isVideo = true))
    }.flowOn(Dispatchers.IO)

    override fun getAudio(): Flow<List<MediaItemModel>> = flow {
        emit(getMedia(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, isVideo = false))
    }.flowOn(Dispatchers.IO)

    override fun getFolders(): Flow<List<String>> = flow {
        val videos = getMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, isVideo = true)
        val audio = getMedia(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, isVideo = false)
        val folders = (videos + audio).map { it.folderName }.distinct().sorted()
        emit(folders)
    }.flowOn(Dispatchers.IO)

    override fun getMediaByFolder(folderName: String): Flow<List<MediaItemModel>> = flow {
        val videos = getMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, isVideo = true)
        val audio = getMedia(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, isVideo = false)
        val all = (videos + audio).filter { it.folderName == folderName }.sortedBy { it.title }
        emit(all)
    }.flowOn(Dispatchers.IO)

    private fun getMedia(uri: android.net.Uri, isVideo: Boolean): List<MediaItemModel> {
        val mediaList = mutableListOf<MediaItemModel>()
        
        val projection = mutableListOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.TITLE,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.BUCKET_DISPLAY_NAME
        )
        
        if (isVideo) {
            projection.add(MediaStore.Video.Media.RESOLUTION)
        }

        val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC"

        context.contentResolver.query(
            uri,
            projection.toTypedArray(),
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.TITLE)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val mimeTypeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
            val resolutionCol = if (isVideo) cursor.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION) else -1

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val contentUri = ContentUris.withAppendedId(uri, id)
                val title = cursor.getString(titleCol) ?: "Unknown"
                val duration = cursor.getLong(durationCol)
                val size = cursor.getLong(sizeCol)
                val mimeType = cursor.getString(mimeTypeCol) ?: ""
                val dateAdded = cursor.getLong(dateAddedCol)
                val folder = cursor.getString(bucketCol) ?: "Unknown Folder"
                val resolution = if (isVideo && resolutionCol != -1) cursor.getString(resolutionCol) else null

                mediaList.add(
                    MediaItemModel(
                        id = id,
                        uri = contentUri,
                        title = title,
                        duration = duration,
                        size = size,
                        mimeType = mimeType,
                        dateAdded = dateAdded,
                        resolution = resolution,
                        folderName = folder
                    )
                )
            }
        }
        return mediaList
    }
}
