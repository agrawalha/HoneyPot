package com.example.honeypot

import android.content.Context
import android.os.Build
import java.security.MessageDigest

object DeviceFingerprintUtil {

    fun getDeviceFingerprint(context: Context): String {
        val raw = Build.BOARD +
                Build.BRAND +
                Build.DEVICE +
                Build.MODEL +
                Build.PRODUCT +
                Build.ID

        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun getDeviceInfo(): Map<String, String> {
        return mapOf(
            "deviceModel" to Build.MODEL,
            "manufacturer" to Build.MANUFACTURER,
            "androidVersion" to Build.VERSION.RELEASE
        )
    }
}
