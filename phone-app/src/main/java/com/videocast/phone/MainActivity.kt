package com.videocast.phone

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.permissionx.guolindev.PermissionX
import com.videocast.phone.databinding.ActivityMainBinding
import com.videocast.phone.discovery.TVDiscoveryService
import com.videocast.phone.server.StreamingService
import com.videocast.shared.models.TVDevice
import com.videocast.shared.models.VideoMetadata
import com.videocast.shared.models.VideoSourceType
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var discoveryService: TVDiscoveryService
    private var selectedTV: TVDevice? = null
    private val discoveredTVs = mutableListOf<TVDevice>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestPermissions()
        setupDiscoveryService()
        setupUI()
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_MULTICAST_STATE,
            Manifest.permission.INTERNET
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_VIDEO)
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        PermissionX.init(this)
            .permissions(permissions)
            .onExplainRequestReason { scope, deniedList ->
                scope.showRequestReasonDialog(
                    deniedList,
                    "Required permissions for video casting",
                    "OK",
                    "Cancel"
                )
            }
            .request { allGranted, _, _ ->
                if (!allGranted) {
                    Toast.makeText(this, "Permissions required for app to work", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun setupDiscoveryService() {
        discoveryService = TVDiscoveryService(this)
        
        discoveryService.setOnTVDiscoveredListener { tvDevice ->
            lifecycleScope.launch {
                if (!discoveredTVs.any { it.id == tvDevice.id }) {
                    discoveredTVs.add(tvDevice)
                    updateTVList()
                }
            }
        }

        discoveryService.setOnTVLostListener { tvDevice ->
            lifecycleScope.launch {
                discoveredTVs.removeAll { it.id == tvDevice.id }
                updateTVList()
                if (selectedTV?.id == tvDevice.id) {
                    selectedTV = null
                    binding.selectedTvText.text = "No TV selected"
                }
            }
        }
    }

    private fun setupUI() {
        binding.btnDiscoverTv.setOnClickListener {
            discoverTVs()
        }

        binding.btnSelectLocalFile.setOnClickListener {
            // TODO: Implement file picker
            Toast.makeText(this, "Local file selection coming soon", Toast.LENGTH_SHORT).show()
        }

        binding.btnSelectWebUrl.setOnClickListener {
            showUrlInputDialog()
        }

        binding.btnSelectTelegram.setOnClickListener {
            // TODO: Implement Telegram browser
            Toast.makeText(this, "Telegram integration coming soon", Toast.LENGTH_SHORT).show()
        }

        binding.btnCastVideo.setOnClickListener {
            castCurrentVideo()
        }

        binding.btnStopCasting.setOnClickListener {
            stopCasting()
        }
    }

    private fun discoverTVs() {
        discoveredTVs.clear()
        binding.btnDiscoverTv.isEnabled = false
        binding.btnDiscoverTv.text = "Discovering..."
        
        discoveryService.startDiscovery()
        
        // Re-enable button after discovery timeout
        binding.root.postDelayed({
            binding.btnDiscoverTv.isEnabled = true
            binding.btnDiscoverTv.text = "Discover TVs"
            
            if (discoveredTVs.isEmpty()) {
                Toast.makeText(this, "No TVs found. Make sure TV app is running.", Toast.LENGTH_LONG).show()
            }
        }, 5000)
    }

    private fun updateTVList() {
        if (discoveredTVs.isEmpty()) {
            binding.discoveredTvsText.text = "No TVs discovered"
            return
        }

        val tvNames = discoveredTVs.map { it.name }
        binding.discoveredTvsText.text = "Found: ${tvNames.joinToString(", ")}"
        
        // Auto-select if only one TV found
        if (discoveredTVs.size == 1 && selectedTV == null) {
            selectedTV = discoveredTVs.first()
            binding.selectedTvText.text = "Selected: ${selectedTV?.name}"
        } else if (discoveredTVs.size > 1) {
            showTVSelectionDialog()
        }
    }

    private fun showTVSelectionDialog() {
        val tvNames = discoveredTVs.map { it.toString() }.toTypedArray()
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Select TV")
            .setItems(tvNames) { _, which ->
                selectedTV = discoveredTVs[which]
                binding.selectedTvText.text = "Selected: ${selectedTV?.name}"
            }
            .show()
    }

    private fun showUrlInputDialog() {
        val input = android.widget.EditText(this)
        input.hint = "Enter video URL"
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Web Video URL")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val url = input.text.toString()
                if (url.isNotBlank()) {
                    prepareWebVideo(url)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun prepareWebVideo(url: String) {
        val metadata = VideoMetadata(
            id = url.hashCode().toString(),
            title = "Web Video",
            sourceType = VideoSourceType.WEB_URL
        )
        
        binding.currentVideoText.text = "Ready: Web Video"
        binding.currentVideoUrl.text = url
        binding.currentVideoUrl.tag = metadata
    }

    private fun castCurrentVideo() {
        if (selectedTV == null) {
            Toast.makeText(this, "Please select a TV first", Toast.LENGTH_SHORT).show()
            return
        }

        val metadata = binding.currentVideoUrl.tag as? VideoMetadata
        if (metadata == null) {
            Toast.makeText(this, "Please select a video first", Toast.LENGTH_SHORT).show()
            return
        }

        val videoUrl = binding.currentVideoUrl.text.toString()
        startStreaming(videoUrl, metadata)
    }

    private fun startStreaming(videoUrl: String, metadata: VideoMetadata) {
        val intent = Intent(this, StreamingService::class.java).apply {
            action = StreamingService.ACTION_START_STREAMING
            putExtra(StreamingService.EXTRA_VIDEO_URL, videoUrl)
            putExtra(StreamingService.EXTRA_METADATA, metadata)
            putExtra(StreamingService.EXTRA_TV_DEVICE, selectedTV)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        Toast.makeText(this, "Casting to ${selectedTV?.name}", Toast.LENGTH_SHORT).show()
        binding.btnStopCasting.isEnabled = true
    }

    private fun stopCasting() {
        val intent = Intent(this, StreamingService::class.java)
        stopService(intent)
        binding.btnStopCasting.isEnabled = false
        Toast.makeText(this, "Casting stopped", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        discoveryService.stopDiscovery()
    }
}
