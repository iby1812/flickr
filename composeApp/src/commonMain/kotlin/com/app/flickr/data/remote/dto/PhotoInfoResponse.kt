package com.app.flickr.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PhotoInfoResponse(
    val photo: PhotoInfoDto
)