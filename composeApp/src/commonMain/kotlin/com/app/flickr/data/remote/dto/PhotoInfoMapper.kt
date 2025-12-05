package com.app.flickr.data.remote.dto

import com.app.flickr.domain.model.PhotoDetails

fun PhotoInfoDto.toDomain(): PhotoDetails {
    return PhotoDetails(
        id = id,
        title = title.content,
        owner = owner.username,
        dateTaken = dates.taken,
        largeUrl = "https://farm${farm}.staticflickr.com/${server}/${id}_${secret}_z.jpg"
    )
}