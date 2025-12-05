package com.app.flickr.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

abstract class BaseViewModel<E, S>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state

    protected fun setState(reducer: S.() -> S) {
        _state.value = reducer(_state.value)
    }

    abstract fun onEvent(event: E)
}