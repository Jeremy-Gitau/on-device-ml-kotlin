package com.jeremy.imageclassification.sources.local

import android.content.Context
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel

interface LiteRtInference : AutoCloseable {
    operator fun invoke(input: FloatArray): FloatArray
}

class LiteRtInferenceImpl(
    context: Context,
    modelPath: String,
) : LiteRtInference {
    private val model =
        CompiledModel.create(
            context.assets,
            modelPath,
            CompiledModel.Options(Accelerator.CPU),
        )
    private val inputBuffers = model.createInputBuffers()
    private val outputBuffers = model.createOutputBuffers()

    override fun invoke(input: FloatArray): FloatArray {
        inputBuffers[0].writeFloat(input)
        model.run(inputBuffers, outputBuffers)
        return outputBuffers[0].readFloat()
    }

    override fun close() {
        inputBuffers.forEach { it.close() }
        outputBuffers.forEach { it.close() }
        model.close()
    }
}
