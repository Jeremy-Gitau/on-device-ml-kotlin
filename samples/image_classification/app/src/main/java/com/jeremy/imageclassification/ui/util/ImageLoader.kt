package com.jeremy.imageclassification.ui.util

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import java.io.IOException

data class LoadedImage(
    val bitmap: Bitmap,
    val rotationDegrees: Int,
)

object ImageLoader {
    private const val MAX_IMAGE_SIDE = 1024

    @Throws(IOException::class)
    fun load(
        contentResolver: ContentResolver,
        uri: Uri,
    ): LoadedImage =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            LoadedImage(
                bitmap = loadWithImageDecoder(contentResolver, uri),
                rotationDegrees = 0,
            )
        } else {
            loadWithBitmapFactory(contentResolver, uri)
        }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.P)
    private fun loadWithImageDecoder(
        contentResolver: ContentResolver,
        uri: Uri,
    ): Bitmap {
        val source = ImageDecoder.createSource(contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val longestSide = maxOf(width, height)
            if (longestSide > MAX_IMAGE_SIDE) {
                val scale = MAX_IMAGE_SIDE.toFloat() / longestSide
                decoder.setTargetSize(
                    (width * scale).toInt().coerceAtLeast(1),
                    (height * scale).toInt().coerceAtLeast(1),
                )
            }
        }
    }

    private fun loadWithBitmapFactory(
        contentResolver: ContentResolver,
        uri: Uri,
    ): LoadedImage {
        val rotationDegrees =
            contentResolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).rotationDegrees
            } ?: throw IOException("Unable to read image orientation")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
        } ?: throw IOException("Unable to open selected image")

        val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
        val sampleSize =
            if (longestSide > MAX_IMAGE_SIDE) {
                (longestSide / MAX_IMAGE_SIDE).coerceAtLeast(1)
            } else {
                1
            }
        val options =
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        val bitmap =
            contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, options)
            } ?: throw IOException("Unable to decode selected image")

        val scaled =
            if (maxOf(bitmap.width, bitmap.height) > MAX_IMAGE_SIDE) {
                val scale = MAX_IMAGE_SIDE.toFloat() / maxOf(bitmap.width, bitmap.height)
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                bitmap
            }
        return LoadedImage(scaled, rotationDegrees)
    }
}
