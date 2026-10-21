package com.jeremy.imageclassification.domain.models

data class PredictionDomain(
    val label: String,
    val confidence: Float, // 0 to 1
)
