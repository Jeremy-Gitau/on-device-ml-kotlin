package com.jeremy.imageclassification.sources.local

import android.content.Context
import com.jeremy.imageclassification.domain.models.PredictionDomain
import kotlin.math.exp

interface PredictionPostprocessor {
    operator fun invoke(
        logits: FloatArray,
        topK: Int = 3,
    ): List<PredictionDomain>
}

class PredictionPostprocessorImpl(
    context: Context,
    labelsPath: String,
) : PredictionPostprocessor {
    private val labels: List<String> =
        context.assets
            .open(labelsPath)
            .bufferedReader()
            .use { it.readLines() }

    override fun invoke(
        logits: FloatArray,
        topK: Int,
    ): List<PredictionDomain> {
        require(logits.size == labels.size) {
            "Model returned ${logits.size} scores but labels.txt has ${labels.size} lines"
        }

        // 1. Softmax: turn logits into probabilities that add up to 1
        val max = logits.max()
        val exponential = FloatArray(logits.size) { exp(logits[it] - max) }
        val sum = exponential.sum()
        val probabilities = FloatArray(exponential.size) { exponential[it] / sum }

        // 2. Top K: the highest probabilities, paired with their labels
        return probabilities.indices
            .sortedByDescending { probabilities[it] }
            .take(topK)
            .map { PredictionDomain(label = labels[it], confidence = probabilities[it]) }
    }
}
