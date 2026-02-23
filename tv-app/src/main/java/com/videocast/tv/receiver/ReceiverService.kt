package com.videocast.tv.receiver

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.videocast.shared.models.VideoMetadata
import com.videocast.shared.models.VideoSourceType
import com.videocast.shared.protocol.StreamProtocol
import fi.iki.elonen.NanoHTTPD

/**
 * Background service that receives casting commands from phone
 */
class ReceiverService : Service() {

    private var httpServer: ControlServer? = null

    override fun onCreate() {
        super.onCreate()
        startControlServer()
    }

    private fun startControlServer() {
        try {
            httpServer = ControlServer()
            httpServer?.start()
            Log.d(TAG, "Control server started on port ${StreamProtocol.DEFAULT_PORT}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start control server", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        httpServer?.stop()
        httpServer = null
    }

    /**
     * HTTP server to receive control commands
     */
    private inner class ControlServer : NanoHTTPD(StreamProtocol.DEFAULT_PORT) {

        override fun serve(session: IHTTPSession): Response {
            Log.d(TAG, "Request: ${session.method} ${session.uri}")

            return when {
                session.uri == "/control/play" && session.method == Method.POST -> {
                    handlePlayCommand(session)
                }
                session.uri == "/control/pause" && session.method == Method.POST -> {
                    handlePauseCommand()
                }
                session.uri == "/control/stop" && session.method == Method.POST -> {
                    handleStopCommand()
                }
                session.uri == "/status" && session.method == Method.GET -> {
                    handleStatusRequest()
                }
                else -> {
                    newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not found")
                }
            }
        }

        private fun handlePlayCommand(session: IHTTPSession): Response {
            try {
                val params = mutableMapOf<String, String>()
                session.parseBody(params)

                val streamUrl = params["streamUrl"] ?: return errorResponse("Missing streamUrl")
                val title = params["title"] ?: "Unknown Video"
                val duration = params["duration"]?.toLongOrNull() ?: 0L
                val videoId = params["videoId"] ?: ""

                Log.d(TAG, "Received play command: $streamUrl")

                val metadata = VideoMetadata(
                    id = videoId,
                    title = title,
                    duration = duration,
                    sourceType = VideoSourceType.WEB_URL
                )

                // Notify main activity to play video
                onVideoCastReceived?.invoke(streamUrl, metadata)

                return newFixedLengthResponse(
                    Response.Status.OK,
                    "application/json",
                    """{"status": "success", "message": "Playing video"}"""
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error handling play command", e)
                return errorResponse("Error: ${e.message}")
            }
        }

        private fun handlePauseCommand(): Response {
            // TODO: Implement playback control
            return newFixedLengthResponse(
                Response.Status.OK,
                "application/json",
                """{"status": "success", "message": "Paused"}"""
            )
        }

        private fun handleStopCommand(): Response {
            // TODO: Implement playback control
            return newFixedLengthResponse(
                Response.Status.OK,
                "application/json",
                """{"status": "success", "message": "Stopped"}"""
            )
        }

        private fun handleStatusRequest(): Response {
            val status = """
                {
                    "status": "ready",
                    "isPlaying": false,
                    "deviceName": "${android.os.Build.MODEL}"
                }
            """.trimIndent()

            return newFixedLengthResponse(Response.Status.OK, "application/json", status)
        }

        private fun errorResponse(message: String): Response {
            return newFixedLengthResponse(
                Response.Status.BAD_REQUEST,
                "application/json",
                """{"status": "error", "message": "$message"}"""
            )
        }
    }

    companion object {
        private const val TAG = "ReceiverService"
        
        // Callback for video cast events
        var onVideoCastReceived: ((streamUrl: String, metadata: VideoMetadata) -> Unit)? = null
    }
}
