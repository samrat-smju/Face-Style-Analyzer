package com.facestyle.analyzer

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface

/**
 * Loads a picker URI without decoding an unnecessarily huge source image.
 * The largest decoded dimension is kept at or below [MAX_IMAGE_DIMENSION].
 */
internal object PhotoBitmapDecoder {
    const val MAX_IMAGE_DIMENSION = 2048

    fun calculateSampleSize(
        sourceWidth: Int,
        sourceHeight: Int,
        maxDimension: Int = MAX_IMAGE_DIMENSION
    ): Int {
        require(sourceWidth > 0 && sourceHeight > 0) { "Image dimensions must be positive." }
        require(maxDimension > 0) { "Maximum image dimension must be positive." }

        val largestDimension = maxOf(sourceWidth, sourceHeight)
        var sampleSize = 1
        while (largestDimension.toLong() / sampleSize > maxDimension.toLong()) {
            sampleSize *= 2
        }
        return sampleSize
    }

    fun decode(contentResolver: ContentResolver, uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
        } ?: throw IllegalArgumentException("Could not open that image.")

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalArgumentException("That file is not a supported image.")
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, options)
        } ?: throw IllegalArgumentException("Could not decode that image.")

        // EXIF metadata is optional. If it is absent or unreadable, retain the decoded image.
        val orientation = runCatching {
            contentResolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).let { it.rotationDegrees to it.isFlipped }
            }
        }.getOrNull()

        val (rotationDegrees, isFlipped) = orientation ?: (0 to false)
        if (rotationDegrees == 0 && !isFlipped) return decoded

        val transform = Matrix().apply {
            if (isFlipped) postScale(-1f, 1f)
            if (rotationDegrees != 0) postRotate(rotationDegrees.toFloat())
        }
        val oriented = Bitmap.createBitmap(
            decoded, 0, 0, decoded.width, decoded.height, transform, true
        )
        if (oriented !== decoded) decoded.recycle()
        return oriented
    }
}
