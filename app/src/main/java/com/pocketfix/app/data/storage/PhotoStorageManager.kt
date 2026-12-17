package com.pocketfix.app.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PhotoStorageManager(private val context: Context) {

    private val photosDir: File by lazy {
        File(context.filesDir, "repair_photos").apply {
            if (!exists()) mkdirs()
        }
    }

    fun createTempCameraUri(prefix: String): Pair<File, Uri> {
        val tempFile = File(photosDir, "${prefix}_capture_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return tempFile to uri
    }

    suspend fun importFromUri(sourceUri: Uri, prefix: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val rawBitmap = BitmapFactory.decodeStream(input) ?: return@withContext null
                val scaledBitmap = downscaleIfNeeded(rawBitmap, maxDimension = 1600)
                val destFile = File(photosDir, "${prefix}_${UUID.randomUUID()}.jpg")
                FileOutputStream(destFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                if (scaledBitmap !== rawBitmap) {
                    scaledBitmap.recycle()
                }
                rawBitmap.recycle()
                destFile.absolutePath
            }
        }.getOrNull()
    }

    suspend fun finalizeCapturedFile(file: File, prefix: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.exists() || file.length() == 0L) return@withContext null
            val rawBitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return@withContext null
            val scaledBitmap = downscaleIfNeeded(rawBitmap, maxDimension = 1600)
            val finalFile = File(photosDir, "${prefix}_${UUID.randomUUID()}.jpg")
            FileOutputStream(finalFile).use { out ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            if (scaledBitmap !== rawBitmap) {
                scaledBitmap.recycle()
            }
            rawBitmap.recycle()
            if (file.exists()) file.delete()
            finalFile.absolutePath
        }.getOrNull()
    }

    fun deletePhotoIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile?.absolutePath == photosDir.absolutePath) {
                file.delete()
            }
        }
    }

    private fun downscaleIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / largest.toFloat()
        val newW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val newH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
