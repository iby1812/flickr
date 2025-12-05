package com.app.flickr.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.app.flickr.domain.usecase.GetRecentPhotosUseCase
import com.app.flickr.domain.usecase.SearchPhotosUseCase
import com.app.flickr.presentation.manager.SearchPollingManager
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

// Opt-in for the debounce operator, which is still experimental
@OptIn(FlowPreview::class)
class HomeViewModel(
    private val getRecentPhotosUseCase: GetRecentPhotosUseCase,
    private val searchPhotosUseCase: SearchPhotosUseCase
) : BaseViewModel<HomeEvent, HomeState>(HomeState()), KoinComponent {

    private val searchPollingManager: SearchPollingManager by inject()

    // A flow to handle incoming search queries from the UI
    private val searchQueryFlow = MutableSharedFlow<String>(replay = 1)

    init {
        // This sets up the listener for the search query flow.
        // It will run for the entire lifecycle of the ViewModel.
        viewModelScope.launch {
            searchQueryFlow
                .distinctUntilChanged() // Don't search for the same query twice in a row
                .debounce(500L) // THIS IS THE KEY: Wait for 500ms of silence
                .collect { query ->
                    // This block only executes AFTER the debounce time has passed.
                    setState { copy(query = query, page = 1, photos = emptyList(), endReached = false) }
                    loadPhotos() // Now, trigger the actual search/load

                    // Also manage the polling manager here
                    if (query.isNotBlank()) {
                        try {
                            searchPollingManager.startPolling(query, state.value.photos.firstOrNull()?.id)
                        } catch (e: Exception) {
                            // Platform not supported
                        }
                    } else {
                        try {
                            searchPollingManager.stopPolling()
                        } catch (e: Exception) {
                            // Platform not supported
                        }
                    }
                }
        }

        // Initial load for recent photos when the app starts.
        // We emit an empty string to the flow to trigger the initial state.
        viewModelScope.launch {
            searchQueryFlow.emit("")
        }
    }

    override fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Search -> {
                // When the user types, DON'T search immediately.
                // Just emit the latest query text into the flow.
                viewModelScope.launch {
                    searchQueryFlow.emit(event.query)
                }
            }
            is HomeEvent.LoadMore -> {
                loadPhotos()
            }
            is HomeEvent.ClearSearch -> {
                // To clear, emit an empty string to the flow.
                // The collector in the init block will handle it.
                viewModelScope.launch {
                    searchQueryFlow.emit("")
                }
            }
            is HomeEvent.Retry -> {
                setState { copy(error = null) }
                loadPhotos()
            }
        }
    }

    private fun loadPhotos(isInitialLoad: Boolean = false) {
        // This function remains the same, but it's now called by the debounced collector
        if (state.value.isLoading || state.value.endReached) return

        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            val result = if (state.value.query.isBlank()) {
                getRecentPhotosUseCase(state.value.page, 20)
            } else {
                searchPhotosUseCase(state.value.query, state.value.page, 20)
            }

            result.onSuccess { newPhotos ->
                setState {
                    copy(
                        // If it's the first page of a search/load, replace the list. Otherwise, append.
                        photos = if (page == 1) newPhotos else photos + newPhotos,
                        isLoading = false,
                        page = page + 1,
                        endReached = newPhotos.isEmpty()
                    )
                }
            }.onFailure {
                setState { copy(error = it.message, isLoading = false) }
            }
        }
    }
}
