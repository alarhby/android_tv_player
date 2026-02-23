package com.videocast.phone.server

import android.content.Context
import android.util.Log
import com.videocast.shared.models.VideoMetadata
import com.videocast.shared.protocol.StreamProtocol
import fi.iki.elonen.NanoHTTPD
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.net.URL

/**
 * HTTP server that streams video content to Android TV
 */
class StreamingServer(
    private val context: Context,
    private val videoUrl: String,
    private val metadata: VideoMetadata
) : NanoHTTPD(StreamProtocol.DEFAULT_PORT) {

    override fun serve(session: IHTTPSession): Response {
        Log.d(TAG, "Request: ${session.method} ${session.uri}")

        return when (session.uri) {
            "/stream" -> handleStreamRequest(session)
            "/info" -> handleInfoRequest()
            else -> newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not found")
        }
    }

    private fun handleStreamRequest(session: IHTTPSession): Response {
        try {
            val inputStream: InputStream
            val contentLength: Long
            val mimeType = metadata.mimeType

            when {
                videoUrl.startsWith("http://") || videoUrl.startsWith("https://") -> {
                    // Stream from web URL
                    val connection = URL(videoUrl).openConnection()
                    inputStream = connection.getInputStream()
                    contentLength = connection.contentLengthLong
                }
                videoUrl.startsWith("file://") || File(videoUrl).exists() -> {
                    // Stream from local file
                    val file = if (videoUrl.startsWith("file://")) {
                        File(videoUrl.substring(7))
                    } else {
                        File(videoUrl)
                    }
                    inputStream = FileInputStream(file)
                    contentLength = file.length()
                }
                else -> {
                    return newFixedLengthResponse(
                        Response.Status.BAD_REQUEST,
                        MIME_PLAINTEXT,
                        "Unsupported video source"
                    )
                }
            }

            // Handle range requests for seeking
            val rangeHeader = session.headers["range"]
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                return handleRangeRequest(rangeHeader, inputStream, contentLength, mimeType)
            }

            // Full content response
            val response = newFixedLengthResponse(
                Response.Status.OK,
                mimeType,
                inputStream,
                contentLength
            )

            addStreamHeaders(response, contentLength)
            return response

        } catch (e: Exception) {
            Log.e(TAG, "Error streaming video", e)
            return newFixedLengthResponse(
                Response.Status.INTERNAL_ERROR,
                MIME_PLAINTEXT,
                "Error: ${e.message}"
            )
        }
    }

    private fun handleRangeRequest(
        rangeHeader: String,
        inputStream: InputStream,
        totalSize: Long,
        mimeType: String
    ): Response {
        try {
            val range = rangeHeader.substring("bytes=".length).split("-")
            val start = range[0].toLongOrNull() ?: 0
            val end = if (range.size > 1 && range[1].isNotEmpty()) {
                range[1].toLong()
            } else {
                totalSize - 1
            }

            val rangeLength = end - start + 1

            // Skip to start position
            inputStream.skip(start)

            val response = newFixedLengthResponse(
                Response.Status.PARTIAL_CONTENT,
                mimeType,
                inputStream,
                rangeLength
            )

            response.addHeader("Content-Range", "bytes $start-$end/$totalSize")
            response.addHeader("Accept-Ranges", "bytes")
            response.addHeader("Content-Length", rangeLength.toString())

            return response

        } catch (e: Exception) {
            Log.e(TAG, "Error handling range request", e)
            return newFixedLengthResponse(
                Response.Status.REQUESTED_RANGE_NOT_SATISFIABLE,
                MIME_PLAINTEXT,
                "Invalid range"
            )
        }
    }

    private fun handleInfoRequest(): Response {
        val json = """
            {
                "id": "${metadata.id}",
                "title": "${metadata.title}",
                "duration": ${metadata.duration},
                "size": ${metadata.size},
                "mimeType": "${metadata.mimeType}"
            }
        """.trimIndent()

        return newFixedLengthResponse(Response.Status.OK, "application/json", json)
    }

    private fun addStreamHeaders(response: Response, contentLength: Long) {
        response.addHeader("Accept-Ranges", "bytes")
        response.addHeader("Content-Length", contentLength.toString())
        response.addHeader("Access-Control-Allow-Origin", "*")
        response.addHeader(StreamProtocol.HEADER_VIDEO_ID, metadata.id)
        response.addHeader(StreamProtocol.HEADER_VIDEO_TITLE, metadata.title)
        response.addHeader(StreamProtocol.HEADER_VIDEO_DURATION, metadata.duration.toString())
    }

    companion object {
        private const val TAG = "StreamingServer"
    }
}
