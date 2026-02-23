package com.videocast.shared.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents a discovered TV device on the network
 */
@Parcelize
data class TVDevice(
    val name: String,
    val host: String,
    val port: Int,
    val id: String
) : Parcelable {
    
    fun getBaseUrl(): String = "http://$host:$port"
    
    override fun toString(): String = "$name ($host:$port)"
}
