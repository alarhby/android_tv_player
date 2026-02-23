package com.videocast.shared.protocol

/**
 * Defines the communication protocol between phone and TV
 */
object StreamProtocol {
    
    // Network Service Discovery
    const val SERVICE_TYPE = "_videocast._tcp."
    const val SERVICE_NAME = "TV Video Cast"
    
    // HTTP Server
    const val DEFAULT_PORT = 8888
    const val STREAM_PATH = "/stream"
    const val CONTROL_PATH = "/control"
    const val STATUS_PATH = "/status"
    
    // Headers
    const val HEADER_VIDEO_ID = "X-Video-ID"
    const val HEADER_VIDEO_TITLE = "X-Video-Title"
    const val HEADER_VIDEO_DURATION = "X-Video-Duration"
    const val HEADER_SOURCE_TYPE = "X-Source-Type"
    
    // WebSocket messages for real-time control
    const val WS_CONTROL_PATH = "/ws/control"
    
    // Timeout configurations
    const val CONNECTION_TIMEOUT = 10_000L // 10 seconds
    const val READ_TIMEOUT = 30_000L // 30 seconds
    const val DISCOVERY_TIMEOUT = 5_000L // 5 seconds
    
    // Streaming configurations
    const val CHUNK_SIZE = 8192 // 8KB chunks
    const val BUFFER_SIZE = 1024 * 1024 * 5 // 5MB buffer
}
