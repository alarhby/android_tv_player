package com.videocast.phone.server

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.videocast.phone.R
import com.videocast.shared.models.TVDevice
import com.videocast.shared.models.VideoMetadata
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Foreground service that manages video streaming to TV
 */
class StreamingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var streamingServer: StreamingServer? = null
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_STREAMING -> {
                val videoUrl = intent.getStringExtra(EXTRA_VIDEO_URL) ?: return START_NOT_STICKY
                val metadata = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_METADATA, VideoMetadata::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_METADATA)
                } ?: return START_NOT_STICKY
                
                val tvDevice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_TV_DEVICE, TVDevice::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_TV_DEVICE)
                } ?: return START_NOT_STICKY

                startForeground(NOTIFICATION_ID, createNotification(metadata.title))
                startStreaming(videoUrl, metadata, tvDevice)
            }
            ACTION_STOP_STREAMING -> {
                stopStreaming()
                stopSelf()
            }
        }

        return START_STICKY
    }

    private fun startStreaming(videoUrl: String, metadata: VideoMetadata, tvDevice: TVDevice) {
        serviceScope.launch {
            try {
                // Start HTTP server
                streamingServer = StreamingServer(this@StreamingService, videoUrl, metadata)
                streamingServer?.start()
                
                val serverPort = streamingServer?.listeningPort ?: return@launch
                Log.d(TAG, "Streaming server started on port $serverPort")

                // Get local IP address
                val localIp = getLocalIpAddress()
                val streamUrl = "http://$localIp:$serverPort/stream"

                // Notify TV to start playback
                notifyTVToPlay(tvDevice, streamUrl, metadata)

            } catch (e: Exception) {
                Log.e(TAG, "Failed to start streaming", e)
                stopSelf()
            }
        }
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is java.net.Inet4Address) {
                        return address.hostAddress ?: ""
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get IP address", e)
        }
        return "127.0.0.1"
    }

    private fun notifyTVToPlay(tvDevice: TVDevice, streamUrl: String, metadata: VideoMetadata) {
        serviceScope.launch {
            try {
                val url = "${tvDevice.getBaseUrl()}/control/play"
                
                val requestBody = okhttp3.FormBody.Builder()
                    .add("streamUrl", streamUrl)
                    .add("title", metadata.title)
                    .add("duration", metadata.duration.toString())
                    .add("videoId", metadata.id)
                    .build()

                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Log.d(TAG, "TV notified successfully")
                    } else {
                        Log.e(TAG, "Failed to notify TV: ${response.code}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error notifying TV", e)
            }
        }
    }

    private fun stopStreaming() {
        streamingServer?.stop()
        streamingServer = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Streaming",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Streaming video to TV"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(videoTitle: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Casting to TV")
            .setContentText("Playing: $videoTitle")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopStreaming()
        serviceScope.cancel()
    }

    companion object {
        private const val TAG = "StreamingService"
        private const val CHANNEL_ID = "streaming_channel"
        private const val NOTIFICATION_ID = 1

        const val ACTION_START_STREAMING = "com.videocast.phone.START_STREAMING"
        const val ACTION_STOP_STREAMING = "com.videocast.phone.STOP_STREAMING"
        
        const val EXTRA_VIDEO_URL = "video_url"
        const val EXTRA_METADATA = "metadata"
        const val EXTRA_TV_DEVICE = "tv_device"
    }
}
