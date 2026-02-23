package com.videocast.phone.sources

import com.videocast.shared.models.VideoMetadata
import com.videocast.shared.models.VideoSourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Handles web-based video sources (direct URLs, streaming sites)
 */
class WebVideoSource {

    /**
     * Extract video metadata from web URL
     */
    suspend fun getVideoFromUrl(url: String): VideoMetadata = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connect()

            val contentLength = connection.contentLengthLong
            val contentType = connection.contentType ?: "video/mp4"
            
            connection.disconnect()

            VideoMetadata(
                id = url.hashCode().toString(),
                title = extractTitleFromUrl(url),
                duration = 0L, // Unknown for web videos without parsing
                size = if (contentLength > 0) contentLength else 0L,
                mimeType = contentType,
                sourceType = VideoSourceType.WEB_URL
            )
        } catch (e: Exception) {
            // If HEAD request fails, create basic metadata
            VideoMetadata(
                id = url.hashCode().toString(),
                title = extractTitleFromUrl(url),
                duration = 0L,
                size = 0L,
                mimeType = "video/mp4",
                sourceType = VideoSourceType.WEB_URL
            )
        }
    }

    /**
     * Check if URL is a valid video URL
     */
    suspend fun isValidVideoUrl(url: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connectTimeout = 5000
            connection.connect()

            val contentType = connection.contentType ?: ""
            val isVideo = contentType.startsWith("video/") || 
                         hasVideoExtension(url)
            
            connection.disconnect()
            isVideo
        } catch (e: Exception) {
            hasVideoExtension(url)
        }
    }

    private fun extractTitleFromUrl(url: String): String {
        return try {
            val fileName = url.substringAfterLast('/').substringBefore('?')
            if (fileName.isNotBlank()) {
                fileName.replace(Regex("[_-]"), " ")
                    .replace(Regex("\\.\\w+$"), "") // Remove extension
            } else {
                "Web Video"
            }
        } catch (e: Exception) {
            "Web Video"
        }
    }

    private fun hasVideoExtension(url: String): Boolean {
        val videoExtensions = listOf("mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "m3u8", "mpd")
        val extension = url.substringAfterLast('.').substringBefore('?').lowercase()
        return extension in videoExtensions
    }

    /**
     * Support for YouTube and other platforms can be added here
     * You would need to use youtube-dl or similar libraries
     */
    fun isYouTubeUrl(url: String): Boolean {
        return url.contains("youtube.com") || url.contains("youtu.be")
    }

    fun isVimeoUrl(url: String): Boolean {
        return url.contains("vimeo.com")
    }
}
