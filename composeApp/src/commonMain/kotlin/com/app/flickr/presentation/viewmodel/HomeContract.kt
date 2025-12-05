package com.app.flickr.presentation.viewmodel

import com.app.flickr.domain.model.Photo

sealed class HomeEvent {
    data class Search(val query: String) : HomeEvent()
    object LoadMore : HomeEvent()
    object ClearSearch : HomeEvent()
    object Retry : HomeEvent()
}

data class HomeState(
    val photos: List<Photo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val page: Int = 1,
    val endReached: Boolean = false,
)