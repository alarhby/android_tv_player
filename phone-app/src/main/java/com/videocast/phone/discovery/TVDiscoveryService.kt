package com.videocast.phone.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import com.videocast.shared.models.TVDevice
import com.videocast.shared.protocol.StreamProtocol

/**
 * Discovers Android TV devices on the same network using NSD
 */
class TVDiscoveryService(context: Context) {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private val resolveListeners = mutableMapOf<String, NsdManager.ResolveListener>()
    
    private var onTVDiscoveredListener: ((TVDevice) -> Unit)? = null
    private var onTVLostListener: ((TVDevice) -> Unit)? = null

    fun setOnTVDiscoveredListener(listener: (TVDevice) -> Unit) {
        onTVDiscoveredListener = listener
    }

    fun setOnTVLostListener(listener: (TVDevice) -> Unit) {
        onTVLostListener = listener
    }

    fun startDiscovery() {
        stopDiscovery() // Stop any existing discovery
        
        discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(serviceType: String) {
                Log.d(TAG, "Service discovery started: $serviceType")
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                Log.d(TAG, "Service found: ${serviceInfo.serviceName}")
                
                when {
                    serviceInfo.serviceType != StreamProtocol.SERVICE_TYPE -> {
                        Log.d(TAG, "Unknown service type: ${serviceInfo.serviceType}")
                    }
                    serviceInfo.serviceName.contains("phone", ignoreCase = true) -> {
                        Log.d(TAG, "Ignoring phone service")
                    }
                    else -> {
                        resolveService(serviceInfo)
                    }
                }
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                Log.d(TAG, "Service lost: ${serviceInfo.serviceName}")
                
                val tvDevice = TVDevice(
                    name = serviceInfo.serviceName,
                    host = "",
                    port = 0,
                    id = serviceInfo.serviceName
                )
                
                onTVLostListener?.invoke(tvDevice)
            }

            override fun onDiscoveryStopped(serviceType: String) {
                Log.d(TAG, "Discovery stopped: $serviceType")
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.e(TAG, "Discovery failed: Error code: $errorCode")
                stopDiscovery()
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.e(TAG, "Stop discovery failed: Error code: $errorCode")
            }
        }

        try {
            nsdManager.discoverServices(
                StreamProtocol.SERVICE_TYPE,
                NsdManager.PROTOCOL_DNS_SD,
                discoveryListener
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start discovery", e)
        }
    }

    private fun resolveService(serviceInfo: NsdServiceInfo) {
        val resolveListener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                Log.e(TAG, "Resolve failed: ${serviceInfo.serviceName}, Error: $errorCode")
            }

            override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                Log.d(TAG, "Service resolved: ${serviceInfo.serviceName}")
                
                val tvDevice = TVDevice(
                    name = serviceInfo.serviceName,
                    host = serviceInfo.host?.hostAddress ?: "",
                    port = serviceInfo.port,
                    id = "${serviceInfo.serviceName}_${serviceInfo.host?.hostAddress}"
                )
                
                Log.d(TAG, "TV Device: $tvDevice")
                onTVDiscoveredListener?.invoke(tvDevice)
                
                resolveListeners.remove(serviceInfo.serviceName)
            }
        }

        resolveListeners[serviceInfo.serviceName] = resolveListener
        
        try {
            nsdManager.resolveService(serviceInfo, resolveListener)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve service", e)
        }
    }

    fun stopDiscovery() {
        try {
            discoveryListener?.let {
                nsdManager.stopServiceDiscovery(it)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop discovery", e)
        }
        
        discoveryListener = null
        resolveListeners.clear()
    }

    companion object {
        private const val TAG = "TVDiscoveryService"
    }
}
