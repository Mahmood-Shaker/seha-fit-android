package com.sehafit.app.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max

data class PreparedMealPhoto(
    val previewBitmap: Bitmap,
    val jpegBytes: ByteArray
)

object MealPhotoHelper {

    fun createCameraPhotoUri(context: Context): Uri {
        val photosDir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
        val photoFile = File(photosDir, "meal_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    fun preparePhotoFromUri(context: Context, uri: Uri, maxEdgePx: Int = 1024): PreparedMealPhoto? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > maxEdgePx * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scaled = downscaleIfNeeded(decoded, maxEdgePx)
            if (scaled !== decoded) {
                decoded.recycle()
            }

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            PreparedMealPhoto(
                previewBitmap = scaled,
                jpegBytes = out.toByteArray()
            )
        }.getOrNull()
    }

    private fun downscaleIfNeeded(source: Bitmap, maxEdgePx: Int): Bitmap {
        val w = source.width
        val h = source.height
        val longest = max(w, h)
        if (longest <= maxEdgePx) return source
        val ratio = maxEdgePx.toFloat() / longest.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }
}
