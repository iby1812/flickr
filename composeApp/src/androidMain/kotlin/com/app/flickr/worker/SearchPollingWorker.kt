package com.app.flickr.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.app.flickr.domain.usecase.SearchPhotosUseCase
import com.app.flickr.presentation.notification.NotificationManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SearchPollingWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams), KoinComponent {

    private val searchPhotosUseCase: SearchPhotosUseCase by inject()
    private val notificationManager: NotificationManager by inject()

    override suspend fun doWork(): Result {
        val query = inputData.getString("query") ?: return Result.failure()
        val lastSeenPhotoId = inputData.getString("lastSeenPhotoId")

        return searchPhotosUseCase(query, 1, 1)
            .map {
                val latestPhotoId = it.firstOrNull()?.id
                if (latestPhotoId != null && latestPhotoId != lastSeenPhotoId) {
                    notificationManager.showNotification("New Photos!", "New photos for your search '$query' are available.")
                }
                Result.success()
            }
            .getOrElse { Result.failure() }
    }
}