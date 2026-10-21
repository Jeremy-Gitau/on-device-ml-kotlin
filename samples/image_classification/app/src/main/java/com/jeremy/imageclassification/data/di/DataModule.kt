package com.jeremy.imageclassification.data.di

import com.jeremy.imageclassification.data.repository.ClassifierRepositoryImpl
import com.jeremy.imageclassification.domain.repository.ClassifierRepository
import com.jeremy.imageclassification.sources.local.LiteRtInference
import com.jeremy.imageclassification.sources.local.PredictionPostprocessor
import org.koin.dsl.module

val dataModule =
    module {
        factory<ClassifierRepository> {
            ClassifierRepositoryImpl(
                preprocess = get(),
                inference = lazy { get<LiteRtInference>() },
                postprocess = lazy { get<PredictionPostprocessor>() },
            )
        }
    }
