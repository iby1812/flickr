package com.app.flickr

import android.app.Application
import com.app.flickr.di.androidModule
import com.app.flickr.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory

class FlickrApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(
            platformModules = listOf(androidModule)
        ) {
            androidLogger()
            androidContext(this@FlickrApplication)
            workManagerFactory()
        }
    }
}
