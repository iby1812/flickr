package com.app.flickr.domain.model

data class Photo(
    val id: String,
    val title: String,
    val owner: String,
    val url: String,
    val dateTaken: String
)