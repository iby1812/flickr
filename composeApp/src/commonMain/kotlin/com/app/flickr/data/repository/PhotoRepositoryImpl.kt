package com.app.flickr.data.repository

import com.app.flickr.data.remote.api.FlickrApi
import com.app.flickr.data.remote.dto.toDomain
import com.app.flickr.domain.model.Photo
import com.app.flickr.domain.model.PhotoDetails
import com.app.flickr.domain.repository.PhotoRepository

class PhotoRepositoryImpl(private val flickrApi: FlickrApi) : PhotoRepository {

    override suspend fun getRecentPhotos(page: Int, perPage: Int): Result<List<Photo>> {
        return try {
            val response = flickrApi.getRecentPhotos(page, perPage)
            Result.success(response.photos.photoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchPhotos(query: String, page: Int, perPage: Int): Result<List<Photo>> {
        return try {
            val response = flickrApi.searchPhotos(query, page, perPage)
            Result.success(response.photos.photoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPhotoInfo(photoId: String): Result<PhotoDetails> {
        return try {
            val response = flickrApi.getPhotoInfo(photoId)
            Result.success(response.photo.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}