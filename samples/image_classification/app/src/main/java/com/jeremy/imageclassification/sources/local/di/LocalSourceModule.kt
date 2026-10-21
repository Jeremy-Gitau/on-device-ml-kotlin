package com.jeremy.imageclassification.sources.local.di

import com.jeremy.imageclassification.sources.local.ImagePreprocessor
import com.jeremy.imageclassification.sources.local.ImagePreprocessorImpl
import com.jeremy.imageclassification.sources.local.LiteRtInference
import com.jeremy.imageclassification.sources.local.LiteRtInferenceImpl
import com.jeremy.imageclassification.sources.local.PredictionPostprocessor
import com.jeremy.imageclassification.sources.local.PredictionPostprocessorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val localSourceModule =
    module {
        factory<ImagePreprocessor> { ImagePreprocessorImpl() }
        factory<LiteRtInference> { LiteRtInferenceImpl(androidContext(), "mobilenet_v2.tflite") }
        factory<PredictionPostprocessor> { PredictionPostprocessorImpl(androidContext(), "labels.txt") }
    }
