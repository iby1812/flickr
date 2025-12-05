package com.app.flickr.domain.model

data class PhotoDetails(
    val id: String,
    val title: String,
    val owner: String,
    val dateTaken: String,
    val largeUrl: String
)