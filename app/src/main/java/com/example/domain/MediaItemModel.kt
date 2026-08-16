package com.example.domain

import android.net.Uri

data class MediaItemModel(
    val id: Long,
    val uri: Uri,
    val title: String,
    val duration: Long,
    val size: Long,
    val mimeType: String,
    val dateAdded: Long,
    val resolution: String? = null,
    val folderName: String = ""
)
