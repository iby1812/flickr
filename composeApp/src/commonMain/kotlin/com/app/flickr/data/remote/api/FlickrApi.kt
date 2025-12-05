package com.app.flickr.data.remote.api

import com.app.flickr.data.remote.dto.PhotoInfoResponse
import com.app.flickr.data.remote.dto.PhotosResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

private const val TAG = "FlickrApi"

class FlickrApi(private val client: HttpClient) {

    private val apiKey = "aabca25d8cd75f676d3a74a72dcebf21"

    suspend fun getRecentPhotos(page: Int, perPage: Int): PhotosResponse {
        println("$TAG: Fetching recent photos. Page: $page, PerPage: $perPage")
        try {
            val response = client.get("https://api.flickr.com/services/rest/") {
                parameter("method", "flickr.photos.getRecent")
                parameter("extras", "url_s,date_taken")
                parameter("api_key", apiKey)
                parameter("format", "json")
                parameter("nojsoncallback", "1")
                parameter("page", page)
                parameter("per_page", perPage)
            }.body<PhotosResponse>()
            println("$TAG: Successfully fetched ${response.photos.total} recent photos.")
            return response
        } catch (e: Exception) {
            println("$TAG: Error fetching recent photos: ${e.message}")
            throw e
        }
    }

    suspend fun searchPhotos(query: String, page: Int, perPage: Int): PhotosResponse {
        println("$TAG: Searching photos with query: '$query'. Page: $page, PerPage: $perPage")
        try {
            val response = client.get("https://api.flickr.com/services/rest/") {
                parameter("method", "flickr.photos.search")
                parameter("extras", "url_s,date_taken")
                parameter("api_key", apiKey)
                parameter("format", "json")
                parameter("nojsoncallback", "1")
                parameter("text", query)
                parameter("page", page)
                parameter("per_page", perPage)
            }.body<PhotosResponse>()
            println("$TAG: Successfully found ${response.photos.total} photos for query: '$query'.")
            return response
        } catch (e: Exception) {
            println("$TAG: Error searching photos for query '$query': ${e.message}")
            throw e
        }
    }

    suspend fun getPhotoInfo(photoId: String): PhotoInfoResponse {
        println("$TAG: Fetching info for photoId: $photoId")
        try {
            val response = client.get("https://api.flickr.com/services/rest/") {
                parameter("method", "flickr.photos.getInfo")
                parameter("api_key", apiKey)
                parameter("photo_id", photoId)
                parameter("format", "json")
                parameter("nojsoncallback", "1")
            }.body<PhotoInfoResponse>()
            println("$TAG: Successfully fetched info for photoId: $photoId")
            return response
        } catch (e: Exception) {
            println("$TAG: Error fetching info for photoId '$photoId': ${e.message}")
            throw e
        }
    }
}
