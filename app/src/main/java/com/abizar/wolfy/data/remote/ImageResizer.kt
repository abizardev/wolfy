package com.abizar.wolfy.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class ResizedReceiptImage(
    val jpegBytes: ByteArray,
    val base64: String,
    val width: Int,
    val height: Int
)

/**
 * Resizes and compresses receipt photos before sending to Supabase Storage / Groq qwen/qwen3.8-27b.
 */
object ImageResizer {

    fun resizeUriToJpeg(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 1024,
        jpegQuality: Int = 80
    ): ResizedReceiptImage? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val sampled = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scaled = scaleBitmapDown(sampled, maxDimensionPx)
            if (scaled !== sampled) sampled.recycle()

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(40, 95), out)
            val bytes = out.toByteArray()
            val w = scaled.width
            val h = scaled.height
            scaled.recycle()

            ResizedReceiptImage(
                jpegBytes = bytes,
                base64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
                width = w,
                height = h
            )
        } catch (_: Exception) {
            null
        }
    }

    fun scaleBitmapDown(bitmap: Bitmap, maxDimensionPx: Int = 1024): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimensionPx && h <= maxDimensionPx) return bitmap
        val ratio = maxDimensionPx.toFloat() / max(w, h).toFloat()
        val newW = (w * ratio).roundToInt().coerceAtLeast(1)
        val newH = (h * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    fun bitmapToJpeg(
        bitmap: Bitmap,
        maxDimensionPx: Int = 1024,
        jpegQuality: Int = 80
    ): ResizedReceiptImage {
        val scaled = scaleBitmapDown(bitmap, maxDimensionPx)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(40, 95), out)
        val bytes = out.toByteArray()
        val w = scaled.width
        val h = scaled.height
        if (scaled !== bitmap) scaled.recycle()
        return ResizedReceiptImage(
            jpegBytes = bytes,
            base64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
            width = w,
            height = h
        )
    }
}
