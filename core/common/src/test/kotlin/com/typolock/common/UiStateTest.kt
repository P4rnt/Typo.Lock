package com.typolock.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiStateTest {

    @Test
    fun contentCarriesData() {
        val state: UiState<List<Int>> = UiState.Content(listOf(1, 2, 3))
        assertEquals(listOf(1, 2, 3), state.dataOrNull())
        assertTrue(!state.isLoading)
    }

    @Test
    fun loadingAndEmptyHaveNoData() {
        assertNull((UiState.Loading as UiState<Int>).dataOrNull())
        assertNull((UiState.Empty as UiState<Int>).dataOrNull())
        assertTrue(UiState.Loading.isLoading)
        assertTrue(!UiState.Empty.isLoading)
    }
}
