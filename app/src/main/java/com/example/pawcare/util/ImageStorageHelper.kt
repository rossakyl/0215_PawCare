package com.example.pawcare.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ImageStorageHelper {

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val directory = File(context.filesDir, "pet_photos")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val fileName = "pet_${System.currentTimeMillis()}.jpg"
            val destinationFile = File(directory, fileName)

            FileOutputStream(destinationFile).use { outputStream ->
                inputStream.use { input ->
                    input.copyTo(outputStream)
                }
            }
            destinationFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}