package com.app.flickr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhotoInfoDto(
    val id: String,
    val secret: String,
    val server: String,
    val farm: String,
    val title: ContentDto,
    val owner: OwnerDto,
    val dates: DatesDto
)

@Serializable
data class ContentDto(
    @SerialName("_content")
    val content: String
)

@Serializable
data class OwnerDto(
    @SerialName("nsid")
    val nsid: String,
    val username: String,
    val realname: String
)

@Serializable
data class DatesDto(
    val taken: String
)
