package com.chandilab.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ImageStorageManager(private val context: Context) {
    val imagesDir: File
        get() = File(context.filesDir, "sample_images").apply { if (!exists()) mkdirs() }

    val assetsDir: File
        get() = File(context.filesDir, "lab_assets").apply { if (!exists()) mkdirs() }

    private val cameraTempDir: File
        get() = File(context.cacheDir, "camera_temp").apply { if (!exists()) mkdirs() }

    fun createCameraTempUri(): Pair<Uri, File> {
        val file = File(cameraTempDir, "cap_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    suspend fun compressAndSaveFromUri(uri: Uri, targetDir: File = imagesDir, maxEdge: Int = 1280): String? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                while ((bounds.outWidth / sampleSize) > maxEdge * 2 || (bounds.outHeight / sampleSize) > maxEdge * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: return@withContext null

                val rotation = try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        when (ExifInterface(stream).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                    } ?: 0f
                } catch (_: Exception) {
                    0f
                }

                val oriented = if (rotation != 0f) {
                    val m = Matrix().apply { postRotate(rotation) }
                    val rot = Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, m, true)
                    if (rot !== rawBitmap) rawBitmap.recycle()
                    rot
                } else rawBitmap

                val finalBitmap = scaleDown(oriented, maxEdge)
                val outFile = File(targetDir, "img_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                }
                if (finalBitmap !== oriented) oriented.recycle()
                finalBitmap.recycle()
                outFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    suspend fun saveLogoFromUri(uri: Uri): String? =
        compressAndSaveFromUri(uri, targetDir = assetsDir, maxEdge = 512)

    private fun scaleDown(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxEdge) return bitmap
        val ratio = maxEdge.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(bitmap, (w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1), true)
    }

    fun clearAllImages() {
        imagesDir.listFiles()?.forEach { it.delete() }
    }
}
