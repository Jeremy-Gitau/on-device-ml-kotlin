package com.jeremy.imageclassification

import android.app.Application
import com.jeremy.imageclassification.data.di.dataModule
import com.jeremy.imageclassification.sources.local.di.localSourceModule
import com.jeremy.imageclassification.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ImageClassificationApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ImageClassificationApp)
            modules(
                localSourceModule,
                dataModule,
                uiModule,
            )
        }
    }
}
