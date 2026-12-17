package com.shadow.virtualmic.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.shadow.virtualmic.hook.Hook
import com.shadow.virtualmic.model.SoundItem
import java.io.File
import java.io.FileOutputStream

class SoundEngine(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    var currentlyPlayingId: String? = null
        private set

    fun playSound(sound: SoundItem, onComplete: () -> Unit = {}) {
        stopSound()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                if (sound.isCustom && sound.customUri != null) {
                    setDataSource(context, Uri.parse(sound.customUri))
                } else {
                    val afd = context.assets.openFd("sounds/${sound.fileName}")
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
                prepare()
                setOnCompletionListener {
                    currentlyPlayingId = null
                    onComplete()
                }
                start()
            }
            mediaPlayer = player
            currentlyPlayingId = sound.id
            notifyHookAudioActive(sound)
        } catch (e: Exception) {
            e.printStackTrace()
            currentlyPlayingId = null
            onComplete()
        }
    }

    fun stopSound() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
        currentlyPlayingId = null
        notifyHookAudioStopped()
    }

    private fun notifyHookAudioActive(sound: SoundItem) {
        try {
            val flagFile = File(context.cacheDir, "virtual_sound_active.pcm")
            flagFile.writeText("PLAYING:${sound.fileName}")
            Hook.isVirtualSoundActive = true
        } catch (_: Exception) {}
    }

    private fun notifyHookAudioStopped() {
        try {
            val flagFile = File(context.cacheDir, "virtual_sound_active.pcm")
            if (flagFile.exists()) flagFile.delete()
            Hook.isVirtualSoundActive = false
        } catch (_: Exception) {}
    }
}
