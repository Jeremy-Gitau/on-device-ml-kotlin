package com.jeremy.imageclassification.ui.di

import com.jeremy.imageclassification.ui.viewmodel.ClassifierViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule =
    module {
        viewModelOf((::ClassifierViewModel))
    }
