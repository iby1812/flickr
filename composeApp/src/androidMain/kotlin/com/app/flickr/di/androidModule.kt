package com.app.flickr.di

import com.app.flickr.data.notification.NotificationManagerImpl
import com.app.flickr.manager.SearchPollingManagerImpl
import com.app.flickr.presentation.manager.SearchPollingManager
import com.app.flickr.presentation.notification.NotificationManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single<SearchPollingManager> { SearchPollingManagerImpl(androidContext()) }
    single<NotificationManager> { NotificationManagerImpl(androidContext()) }
}