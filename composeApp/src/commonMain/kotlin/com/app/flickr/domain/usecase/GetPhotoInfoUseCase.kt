package com.app.flickr.domain.usecase

import com.app.flickr.domain.repository.PhotoRepository

class GetPhotoInfoUseCase(private val photoRepository: PhotoRepository) {
    suspend operator fun invoke(photoId: String) = photoRepository.getPhotoInfo(photoId)
}