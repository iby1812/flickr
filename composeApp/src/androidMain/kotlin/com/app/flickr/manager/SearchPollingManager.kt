package com.app.flickr.manager

import android.content.Context
import androidx.work.*
import com.app.flickr.presentation.manager.SearchPollingManager
import com.app.flickr.worker.SearchPollingWorker
import java.util.concurrent.TimeUnit

class SearchPollingManagerImpl(private val context: Context) : SearchPollingManager {

    private val workManager = WorkManager.getInstance(context)

    override fun startPolling(query: String, lastSeenPhotoId: String?) {
        val workRequest = PeriodicWorkRequestBuilder<SearchPollingWorker>(15, TimeUnit.SECONDS)
            .setInputData(workDataOf("query" to query, "lastSeenPhotoId" to lastSeenPhotoId))
            .build()

        workManager.enqueueUniquePeriodicWork(
            "searchPolling",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    override fun stopPolling() {
        workManager.cancelUniqueWork("searchPolling")
    }
}