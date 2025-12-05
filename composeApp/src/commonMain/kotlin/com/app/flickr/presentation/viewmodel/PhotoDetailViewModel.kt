package com.app.flickr.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.app.flickr.domain.usecase.GetPhotoInfoUseCase
import kotlinx.coroutines.launch

class PhotoDetailViewModel(
    private val getPhotoInfoUseCase: GetPhotoInfoUseCase
) : BaseViewModel<PhotoDetailEvent, PhotoDetailState>(PhotoDetailState()) {

    override fun onEvent(event: PhotoDetailEvent) {
        when (event) {
            is PhotoDetailEvent.LoadPhoto -> {
                loadPhoto(event.photoId)
            }
        }
    }

    private fun loadPhoto(photoId: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            getPhotoInfoUseCase(photoId)
                .onSuccess {
                    setState { copy(photo = it, isLoading = false) }
                }
                .onFailure {
                    setState { copy(error = it.message, isLoading = false) }
                }
        }
    }
}