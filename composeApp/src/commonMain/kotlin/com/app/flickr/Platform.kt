package com.app.flickr

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform