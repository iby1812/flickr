package com.app.flickr.data.remote.dto

import com.app.flickr.domain.model.Photo

fun PhotoDto.toDomain(): Photo {
    return Photo(
        id = id,
        title = title,
        owner = owner,
        url = url ?: "",
        dateTaken = dateTaken
    )
}