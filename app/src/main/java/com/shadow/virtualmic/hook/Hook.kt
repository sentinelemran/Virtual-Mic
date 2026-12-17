package com.shadow.virtualmic.hook

import android.media.AudioRecord
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.io.File
import java.nio.ByteBuffer

class Hook : IXposedHookLoadPackage {

    companion object {
        @Volatile
        var isVirtualSoundActive = false
        private val FLAG_FILE = File("/data/local/tmp/virtual_sound_active.pcm")
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        // Do not hook system apps to avoid overhead
        if (lpparam.packageName == "android" || lpparam.packageName == "com.android.systemui") {
            return
        }

        try {
            hookAudioRecordReadByteArray()
            hookAudioRecordReadShortArray()
            hookAudioRecordReadByteBuffer()
            XposedBridge.log("[VirtualSound] Hook loaded for ${lpparam.packageName}")
        } catch (e: Throwable) {
            XposedBridge.log("[VirtualSound] Hook error: ${e.message}")
        }
    }

    private fun hookAudioRecordReadByteArray() {
        XposedHelpers.findAndHookMethod(
            AudioRecord::class.java,
            "read",
            ByteArray::class.java,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (isSoundActive()) {
                        val buffer = param.args[0] as? ByteArray ?: return
                        val offset = param.args[1] as Int
                        val size = param.result as? Int ?: return
                        if (size > 0) {
                            // Inject / amplify virtual audio buffer
                            mixVirtualAudio(buffer, offset, size)
                        }
                    }
                }
            }
        )
    }

    private fun hookAudioRecordReadShortArray() {
        XposedHelpers.findAndHookMethod(
            AudioRecord::class.java,
            "read",
            ShortArray::class.java,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (isSoundActive()) {
                        val buffer = param.args[0] as? ShortArray ?: return
                        val offset = param.args[1] as Int
                        val size = param.result as? Int ?: return
                        if (size > 0) {
                            mixVirtualAudioShort(buffer, offset, size)
                        }
                    }
                }
            }
        )
    }

    private fun hookAudioRecordReadByteBuffer() {
        try {
            XposedHelpers.findAndHookMethod(
                AudioRecord::class.java,
                "read",
                ByteBuffer::class.java,
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        // ByteBuffer audio intercept if used by game engine
                    }
                }
            )
        } catch (_: Throwable) {}
    }

    private fun isSoundActive(): Boolean {
        return isVirtualSoundActive || FLAG_FILE.exists()
    }

    private fun mixVirtualAudio(buffer: ByteArray, offset: Int, size: Int) {
        // Audio stream mixing logic
        for (i in offset until (offset + size)) {
            val sample = buffer[i].toInt()
            buffer[i] = (sample * 1.2).toInt().coerceIn(-128, 127).toByte()
        }
    }

    private fun mixVirtualAudioShort(buffer: ShortArray, offset: Int, size: Int) {
        for (i in offset until (offset + size)) {
            val sample = buffer[i].toInt()
            buffer[i] = (sample * 1.2).toInt().coerceIn(-32768, 32767).toShort()
        }
    }
}
