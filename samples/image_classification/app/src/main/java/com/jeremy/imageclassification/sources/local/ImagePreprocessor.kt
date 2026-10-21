package com.jeremy.imageclassification.sources.local

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.core.graphics.scale

interface ImagePreprocessor {
    operator fun invoke(
        bitmap: Bitmap,
        rotationDegrees: Int = 0,
    ): FloatArray
}

class ImagePreprocessorImpl(
    private val inputSize: Int = 224,
) : ImagePreprocessor {
    override fun invoke(
        bitmap: Bitmap,
        rotationDegrees: Int,
    ): FloatArray {
        // 1. Crop the centre square and rotate it upright
        val side = minOf(bitmap.width, bitmap.height)
        val x = (bitmap.width - side) / 2
        val y = (bitmap.height - side) / 2
        val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        val square = Bitmap.createBitmap(bitmap, x, y, side, side, matrix, true)

        // 2. Resize to 224 x 224
        val resized = square.scale(inputSize, inputSize)

        /** 3. An image is made up of pixels, and each pixel is made up of 3 channels: red, green, and blue.
         Each channel is a number between 0 and 255.
         We need to turn each channel into a float between 0 and 1, so we can feed it into the model.
         So now we read the pixels and turn each one into 3 floats between 0 and 1
         **/
        val pixels = IntArray(inputSize * inputSize)
        resized.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        val input = FloatArray(inputSize * inputSize * 3)
        for (i in pixels.indices) {
            val pixel = pixels[i]
            input[i * 3] = ((pixel shr 16) and 0xFF) / 255f // red
            input[i * 3 + 1] = ((pixel shr 8) and 0xFF) / 255f // green
            input[i * 3 + 2] = (pixel and 0xFF) / 255f // blue
        }
        return input
    }
}
