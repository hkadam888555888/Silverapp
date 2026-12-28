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
            var rawBitmap: Bitmap? = null
            var oriented: Bitmap? = null
            var finalBitmap: Bitmap? = null
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                while ((bounds.outWidth / sampleSize) > maxEdge * 2 || (bounds.outHeight / sampleSize) > maxEdge * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val raw = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: return@withContext null
                rawBitmap = raw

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

                val orient = if (rotation != 0f) {
                    val m = Matrix().apply { postRotate(rotation) }
                    Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
                } else raw
                oriented = orient

                val scaled = scaleDown(orient, maxEdge)
                finalBitmap = scaled
                val outFile = File(targetDir, "img_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                }
                outFile.absolutePath
            } catch (_: OutOfMemoryError) {
                null
            } catch (_: Exception) {
                null
            } finally {
                if (finalBitmap != null && finalBitmap !== oriented && finalBitmap !== rawBitmap && !finalBitmap.isRecycled) finalBitmap.recycle()
                if (oriented != null && oriented !== rawBitmap && !oriented.isRecycled) oriented.recycle()
                if (rawBitmap != null && !rawBitmap.isRecycled) rawBitmap.recycle()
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
        cameraTempDir.listFiles()?.forEach { it.delete() }
    }
}
