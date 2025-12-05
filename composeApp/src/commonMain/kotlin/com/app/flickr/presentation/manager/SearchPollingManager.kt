package com.app.flickr.presentation.manager

interface SearchPollingManager {
    fun startPolling(query: String, lastSeenPhotoId: String?)
    fun stopPolling()
}