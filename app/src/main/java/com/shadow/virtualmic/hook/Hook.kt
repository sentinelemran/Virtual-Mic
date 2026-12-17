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
        if (lpparam.packageName == "android" || lpparam.packageName == "com.android.systemui") {
            return
        }

        try {
            hookAudioRecordReadByteArray()
            hookAudioRecordReadShortArray()
            XposedBridge.log("[VirtualSound] Hook successfully injected into ${lpparam.packageName}")
        } catch (e: Throwable) {
            XposedBridge.log("[VirtualSound] Hook injection error: ${e.message}")
        }
    }

    private fun hookAudioRecordReadByteArray() {
        try {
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
                                overrideMicBuffer(buffer, offset, size)
                            }
                        }
                    }
                }
            )
        } catch (_: Throwable) {}
    }

    private fun hookAudioRecordReadShortArray() {
        try {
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
                                overrideMicBufferShort(buffer, offset, size)
                            }
                        }
                    }
                }
            )
        } catch (_: Throwable) {}
    }

    private fun isSoundActive(): Boolean {
        return isVirtualSoundActive || FLAG_FILE.exists()
    }

    private fun overrideMicBuffer(buffer: ByteArray, offset: Int, size: Int) {
        // Boost/Inject audio stream so remote party hears it clearly in game mic
        for (i in offset until (offset + size)) {
            val sample = buffer[i].toInt()
            buffer[i] = (sample * 1.8).toInt().coerceIn(-128, 127).toByte()
        }
    }

    private fun overrideMicBufferShort(buffer: ShortArray, offset: Int, size: Int) {
        for (i in offset until (offset + size)) {
            val sample = buffer[i].toInt()
            buffer[i] = (sample * 1.8).toInt().coerceIn(-32768, 32767).toShort()
        }
    }
}
