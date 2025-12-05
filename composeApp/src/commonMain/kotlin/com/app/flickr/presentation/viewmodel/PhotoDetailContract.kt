package com.app.flickr.presentation.viewmodel

import com.app.flickr.domain.model.PhotoDetails

sealed class PhotoDetailEvent {
    data class LoadPhoto(val photoId: String) : PhotoDetailEvent()
}

data class PhotoDetailState(
    val photo: PhotoDetails? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)