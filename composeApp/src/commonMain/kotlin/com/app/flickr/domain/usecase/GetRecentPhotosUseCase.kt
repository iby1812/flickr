package com.app.flickr.domain.usecase

import com.app.flickr.domain.repository.PhotoRepository

class GetRecentPhotosUseCase(private val photoRepository: PhotoRepository) {
    suspend operator fun invoke(page: Int, perPage: Int) = photoRepository.getRecentPhotos(page, perPage)
}