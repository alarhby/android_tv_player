package com.videocast.shared.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Messages exchanged between phone and TV for casting control
 */
@Parcelize
sealed class CastMessage : Parcelable {
    
    @Parcelize
    data class StartCast(
        val streamUrl: String,
        val metadata: VideoMetadata
    ) : CastMessage()
    
    @Parcelize
    data class PlaybackControl(
        val command: PlaybackCommand,
        val position: Long = 0L
    ) : CastMessage()
    
    @Parcelize
    data class PlaybackStatus(
        val isPlaying: Boolean,
        val position: Long,
        val duration: Long,
        val bufferPercentage: Int
    ) : CastMessage()
    
    @Parcelize
    data class Error(
        val code: Int,
        val message: String
    ) : CastMessage()
    
    @Parcelize
    object StopCast : CastMessage()
}

enum class PlaybackCommand {
    PLAY,
    PAUSE,
    SEEK,
    STOP,
    FORWARD,
    REWIND,
    VOLUME_UP,
    VOLUME_DOWN
}
