package com.jeremy.imageclassification.domain.models

data class ClassificationDomain(
    val predictions: List<PredictionDomain>,
    val inferenceTimeMillis: Long,
)
