package com.example.honeypot

import android.content.Context
import java.io.File
import java.util.Random

object DecoyFileGenerator {

    fun createGarbageFile(
        context: Context,
        extension: String
    ): File {
        val file = File.createTempFile("decoy_", ".$extension", context.cacheDir)
        val random = Random()

        val garbage = ByteArray(1024 * 50)
        random.nextBytes(garbage)

        file.writeBytes(garbage)
        return file
    }
}
