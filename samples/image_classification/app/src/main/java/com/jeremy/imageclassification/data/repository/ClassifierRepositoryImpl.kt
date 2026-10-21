package com.jeremy.imageclassification.data.repository

import android.graphics.Bitmap
import com.jeremy.imageclassification.domain.DataResult
import com.jeremy.imageclassification.domain.models.ClassificationDomain
import com.jeremy.imageclassification.domain.repository.ClassifierRepository
import com.jeremy.imageclassification.sources.local.ImagePreprocessor
import com.jeremy.imageclassification.sources.local.LiteRtInference
import com.jeremy.imageclassification.sources.local.PredictionPostprocessor
import kotlin.time.measureTimedValue

class ClassifierRepositoryImpl(
    private val preprocess: ImagePreprocessor,
    private val inference: Lazy<LiteRtInference>,
    private val postprocess: Lazy<PredictionPostprocessor>,
) : ClassifierRepository {
    override fun classify(
        bitmap: Bitmap,
        rotationDegrees: Int,
    ): DataResult<ClassificationDomain> =
        try {
            val input = preprocess(bitmap, rotationDegrees)
            val (logits, duration) = measureTimedValue { inference.value(input) }
            val predictions = postprocess.value(logits)
            DataResult.Success(
                ClassificationDomain(
                    predictions,
                    duration.inWholeMilliseconds,
                ),
            )
        } catch (e: Exception) {
            DataResult.Error(
                message = e.message ?: "Classification failed",
                cause = e,
            )
        }

    override fun close() {
        if (inference.isInitialized()) inference.value.close()
    }
}
