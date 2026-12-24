package com.typolock.common

/**
 * Unidirectional-data-flow state for every screen (Phase 2 shell).
 * ViewModels in later phases expose `StateFlow<UiState<T>>`; screens render
 * Loading / Content / Empty / Error explicitly instead of guessing.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    data class Content<T>(val data: T) : UiState<T>

    data object Empty : UiState<Nothing>

    data class Error(val message: String) : UiState<Nothing>

    val isLoading: Boolean get() = this is Loading

    fun dataOrNull(): T? = (this as? Content)?.data
}
