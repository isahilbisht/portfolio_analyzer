package com.sahil.portfolioanalyzer.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/** A base64 image ready to be sent as Gemini `inline_data`. */
data class EncodedImage(val mimeType: String, val base64: String)

/** Abstraction over image I/O so repositories can be tested on the JVM. */
interface ImageEncoder {
    /** Returns null if the image cannot be read or decoded. Must be called off the main thread. */
    fun encode(uri: String): EncodedImage?
}

/**
 * Reads a picked image, downsizes it so the long edge is at most [MAX_EDGE_PX], and encodes it
 * as JPEG base64. Downsizing keeps the request small and fast; 1600px is plenty for the model
 * to read screenshot text.
 */
class AndroidImageEncoder @Inject constructor(
    @ApplicationContext private val context: Context,
) : ImageEncoder {

    override fun encode(uri: String): EncodedImage? {
        val bitmap = try {
            decodeScaled(Uri.parse(uri))
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } ?: return null

        return try {
            val bytes = ByteArrayOutputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                out.toByteArray()
            }
            EncodedImage(mimeType = "image/jpeg", base64 = Base64.encodeToString(bytes, Base64.NO_WRAP))
        } finally {
            bitmap.recycle()
        }
    }

    private fun decodeScaled(uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val (width, height) = targetSize(info.size.width, info.size.height)
                decoder.setTargetSize(width, height)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }

        // API 26–27: measure first, decode with a power-of-two sample size, then scale exactly.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sampleSize * 2) >= MAX_EDGE_PX) sampleSize *= 2

        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
        } ?: return null

        val (width, height) = targetSize(decoded.width, decoded.height)
        if (width == decoded.width && height == decoded.height) return decoded
        val scaled = Bitmap.createScaledBitmap(decoded, width, height, true)
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }

    private fun targetSize(width: Int, height: Int): Pair<Int, Int> {
        val longEdge = max(width, height)
        if (longEdge <= MAX_EDGE_PX) return width to height
        val scale = MAX_EDGE_PX.toFloat() / longEdge
        return (width * scale).roundToInt().coerceAtLeast(1) to (height * scale).roundToInt().coerceAtLeast(1)
    }

    companion object {
        const val MAX_EDGE_PX = 1600
        private const val JPEG_QUALITY = 85
    }
}
