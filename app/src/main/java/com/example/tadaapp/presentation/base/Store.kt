package com.example.tadaapp.presentation.base

import kotlinx.coroutines.flow.StateFlow

interface Store<S, A> {
    val state: StateFlow<S>
    fun dispatch(action: A)
}