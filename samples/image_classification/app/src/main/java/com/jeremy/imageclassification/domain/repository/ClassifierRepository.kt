package com.jeremy.imageclassification.domain.repository

import android.graphics.Bitmap
import com.jeremy.imageclassification.domain.DataResult
import com.jeremy.imageclassification.domain.models.ClassificationDomain

interface ClassifierRepository {
    fun classify(
        bitmap: Bitmap,
        rotationDegrees: Int,
    ): DataResult<ClassificationDomain>

    fun close()
}
