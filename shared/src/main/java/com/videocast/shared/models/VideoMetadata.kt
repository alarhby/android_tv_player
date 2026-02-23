package com.videocast.shared.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents metadata about a video to be streamed
 */
@Parcelize
data class VideoMetadata(
    val id: String,
    val title: String,
    val duration: Long = 0L, // in milliseconds
    val size: Long = 0L, // in bytes
    val mimeType: String = "video/mp4",
    val thumbnailUrl: String? = null,
    val sourceType: VideoSourceType
) : Parcelable

enum class VideoSourceType {
    LOCAL_FILE,
    WEB_URL,
    TELEGRAM
}
