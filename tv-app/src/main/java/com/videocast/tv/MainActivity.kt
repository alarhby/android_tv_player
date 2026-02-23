package com.videocast.tv

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.videocast.tv.databinding.ActivityMainBinding
import com.videocast.tv.discovery.PhoneDiscoveryService
import com.videocast.tv.receiver.ReceiverService
import kotlinx.coroutines.launch

/**
 * Main activity for Android TV
 * Displays status and waits for casting from phone
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var discoveryService: PhoneDiscoveryService
    private var isReceiverRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDiscoveryService()
        startReceiverService()
        updateUI()
    }

    private fun setupDiscoveryService() {
        discoveryService = PhoneDiscoveryService(this)
        discoveryService.startBroadcast()
        
        binding.deviceNameText.text = "Device: ${discoveryService.getDeviceName()}"
        binding.ipAddressText.text = "IP: ${getLocalIpAddress()}"
    }

    private fun startReceiverService() {
        val intent = Intent(this, ReceiverService::class.java)
        startService(intent)
        isReceiverRunning = true
        
        // Listen for video cast requests
        ReceiverService.onVideoCastReceived = { streamUrl, metadata ->
            lifecycleScope.launch {
                playVideo(streamUrl, metadata.title)
            }
        }
    }

    private fun playVideo(streamUrl: String, title: String) {
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra(PlayerActivity.EXTRA_VIDEO_URL, streamUrl)
            putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, title)
        }
        startActivity(intent)
    }

    private fun updateUI() {
        binding.statusText.text = "Ready to receive videos"
        binding.instructionsText.text = """
            1. Open the video player app on your phone
            2. Make sure both devices are on the same WiFi
            3. Select this TV from the list
            4. Choose a video and cast it
        """.trimIndent()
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
                        return address.hostAddress ?: "Unknown"
                    }
                }
            }
        } catch (e: Exception) {
            return "Unknown"
        }
        return "Unknown"
    }

    override fun onDestroy() {
        super.onDestroy()
        discoveryService.stopBroadcast()
        
        if (isReceiverRunning) {
            val intent = Intent(this, ReceiverService::class.java)
            stopService(intent)
        }
    }
}
