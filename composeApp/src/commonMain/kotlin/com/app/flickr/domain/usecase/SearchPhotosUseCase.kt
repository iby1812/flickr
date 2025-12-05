package com.app.flickr.domain.usecase

import com.app.flickr.domain.repository.PhotoRepository

class SearchPhotosUseCase(private val photoRepository: PhotoRepository) {
    suspend operator fun invoke(query: String, page: Int, perPage: Int) = photoRepository.searchPhotos(query, page, perPage)
}