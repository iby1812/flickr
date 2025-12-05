package com.app.flickr.domain.repository

import com.app.flickr.domain.model.Photo
import com.app.flickr.domain.model.PhotoDetails

interface PhotoRepository {
    suspend fun getRecentPhotos(page: Int, perPage: Int): Result<List<Photo>>
    suspend fun searchPhotos(query: String, page: Int, perPage: Int): Result<List<Photo>>
    suspend fun getPhotoInfo(photoId: String): Result<PhotoDetails>
}