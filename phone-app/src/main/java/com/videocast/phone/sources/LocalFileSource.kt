package com.videocast.phone.sources

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import com.videocast.shared.models.VideoMetadata
import com.videocast.shared.models.VideoSourceType
import java.io.File

/**
 * Handles local video file sources
 */
class LocalFileSource(private val context: Context) {

    /**
     * Get all video files from device storage
     */
    fun getAllVideos(): List<VideoMetadata> {
        val videos = mutableListOf<VideoMetadata>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.DATA
        )

        val cursor: Cursor? = context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val sizeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val mimeTypeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val name = it.getString(nameColumn)
                val duration = it.getLong(durationColumn)
                val size = it.getLong(sizeColumn)
                val mimeType = it.getString(mimeTypeColumn) ?: "video/mp4"
                val filePath = it.getString(dataColumn)

                videos.add(
                    VideoMetadata(
                        id = id.toString(),
                        title = name,
                        duration = duration,
                        size = size,
                        mimeType = mimeType,
                        sourceType = VideoSourceType.LOCAL_FILE
                    ).apply {
                        // Store file path in a way accessible to streaming server
                        // This would typically be stored in a companion object or passed separately
                    }
                )
            }
        }

        return videos
    }

    /**
     * Get video metadata from URI
     */
    fun getVideoFromUri(uri: Uri): VideoMetadata? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.DATA
        )

        val cursor = context.contentResolver.query(uri, projection, null, null, null)

        return cursor?.use {
            if (it.moveToFirst()) {
                val idColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durationColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val mimeTypeColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                val dataColumn = it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)

                VideoMetadata(
                    id = it.getLong(idColumn).toString(),
                    title = it.getString(nameColumn),
                    duration = it.getLong(durationColumn),
                    size = it.getLong(sizeColumn),
                    mimeType = it.getString(mimeTypeColumn) ?: "video/mp4",
                    sourceType = VideoSourceType.LOCAL_FILE
                )
            } else null
        }
    }

    /**
     * Get video metadata from file path
     */
    fun getVideoFromPath(filePath: String): VideoMetadata? {
        val file = File(filePath)
        if (!file.exists() || !file.isFile) return null

        return VideoMetadata(
            id = file.absolutePath.hashCode().toString(),
            title = file.name,
            duration = 0L, // Would need MediaMetadataRetriever for accurate duration
            size = file.length(),
            mimeType = getMimeTypeFromExtension(file.extension),
            sourceType = VideoSourceType.LOCAL_FILE
        )
    }

    private fun getMimeTypeFromExtension(extension: String): String {
        return when (extension.lowercase()) {
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "avi" -> "video/x-msvideo"
            "mov" -> "video/quicktime"
            "wmv" -> "video/x-ms-wmv"
            "flv" -> "video/x-flv"
            "webm" -> "video/webm"
            else -> "video/*"
        }
    }
}
