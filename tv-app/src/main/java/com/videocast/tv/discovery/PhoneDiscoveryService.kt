package com.videocast.tv.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.util.Log
import com.videocast.shared.protocol.StreamProtocol

/**
 * Broadcasts TV availability on the network for phone discovery
 */
class PhoneDiscoveryService(private val context: Context) {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private var registrationListener: NsdManager.RegistrationListener? = null
    private val deviceName = "${Build.MODEL} TV"

    fun getDeviceName(): String = deviceName

    fun startBroadcast() {
        stopBroadcast() // Stop any existing broadcast
        
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = deviceName
            serviceType = StreamProtocol.SERVICE_TYPE
            port = StreamProtocol.DEFAULT_PORT
        }

        registrationListener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo) {
                Log.d(TAG, "Service registered: ${serviceInfo.serviceName}")
            }

            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                Log.e(TAG, "Registration failed: Error code $errorCode")
            }

            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo) {
                Log.d(TAG, "Service unregistered: ${serviceInfo.serviceName}")
            }

            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                Log.e(TAG, "Unregistration failed: Error code $errorCode")
            }
        }

        try {
            nsdManager.registerService(
                serviceInfo,
                NsdManager.PROTOCOL_DNS_SD,
                registrationListener
            )
            Log.d(TAG, "Started broadcasting as: $deviceName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start broadcast", e)
        }
    }

    fun stopBroadcast() {
        try {
            registrationListener?.let {
                nsdManager.unregisterService(it)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop broadcast", e)
        }
        registrationListener = null
    }

    companion object {
        private const val TAG = "PhoneDiscoveryService"
    }
}
