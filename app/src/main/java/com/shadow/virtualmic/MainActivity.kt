package com.shadow.virtualmic

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.shadow.virtualmic.audio.ShizukuAudioBridge
import com.shadow.virtualmic.audio.SoundEngine
import com.shadow.virtualmic.model.SoundItem
import com.shadow.virtualmic.service.FloatingBubbleService
import com.shadow.virtualmic.ui.MainScreen
import com.shadow.virtualmic.ui.theme.VirtualSoundTheme
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: SoundEngine
    private var isShizukuGrantedState by mutableStateOf(false)
    private var isOverlayRunningState by mutableStateOf(false)
    private val customSoundsList = mutableStateListOf<SoundItem>()

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        updateShizukuState()
    }

    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == 1001) {
                isShizukuGrantedState = grantResult == PackageManager.PERMISSION_GRANTED
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundEngine = SoundEngine(this)

        try {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
        } catch (_: Throwable) {}

        requestNotificationPermission()
        updateShizukuState()

        setContent {
            VirtualSoundTheme {
                val customAudioLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    if (uri != null) {
                        addCustomAudio(uri)
                    }
                }

                MainScreen(
                    soundEngine = soundEngine,
                    isShizukuGranted = isShizukuGrantedState,
                    onRequestShizuku = { handleShizukuRequest() },
                    isOverlayRunning = isOverlayRunningState,
                    onToggleOverlay = { handleOverlayToggle() },
                    onPickCustomAudio = { customAudioLauncher.launch("audio/*") },
                    customSounds = customSoundsList,
                    onOpenTelegram = { openTelegram() }
                )
            }
        }
    }

    private fun updateShizukuState() {
        isShizukuGrantedState = ShizukuAudioBridge.hasShizukuPermission()
    }

    private fun handleShizukuRequest() {
        if (!ShizukuAudioBridge.isShizukuRunning()) {
            Toast.makeText(this, "Please start Shizuku app first!", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ShizukuAudioBridge.hasShizukuPermission()) {
            ShizukuAudioBridge.requestPermission(1001)
        } else {
            Toast.makeText(this, "Shizuku permission already granted!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleOverlayToggle() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Allow 'Display over other apps' permission", Toast.LENGTH_LONG).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        val serviceIntent = Intent(this, FloatingBubbleService::class.java)
        if (isOverlayRunningState) {
            stopService(serviceIntent)
            isOverlayRunningState = false
        } else {
            ContextCompat.startForegroundService(this, serviceIntent)
            isOverlayRunningState = true
            Toast.makeText(this, "Floating bubble started!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addCustomAudio(uri: Uri) {
        var name = "Custom Sound"
        try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) name = cursor.getString(idx)
                }
            }
        } catch (_: Exception) {}

        val item = SoundItem(
            id = "custom_${System.currentTimeMillis()}",
            title = name.substringBeforeLast("."),
            fileName = name,
            category = "Custom",
            isCustom = true,
            customUri = uri.toString()
        )
        customSoundsList.add(item)
        Toast.makeText(this, "Added: $name", Toast.LENGTH_SHORT).show()
    }

    private fun openTelegram() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/mr_shadow23")))
        } catch (_: Exception) {}
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 102)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundEngine.stopSound()
        try {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        } catch (_: Throwable) {}
    }
}
