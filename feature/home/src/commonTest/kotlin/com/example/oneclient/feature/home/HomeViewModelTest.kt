package com.example.oneclient.feature.home

import com.example.oneclient.core.data.AppPrefs
import com.example.oneclient.core.data.InMemoryKeyValueStorage
import kotlin.test.Test
import kotlin.test.assertEquals

/** HomeViewModel + AppPrefs + 内存存储的端到端行为测试。 */
class HomeViewModelTest {

    private fun createViewModel(): HomeViewModel =
        HomeViewModel(AppPrefs(InMemoryKeyValueStorage()))

    @Test
    fun initialCountIsZero() {
        assertEquals(0, createViewModel().count.value)
    }

    @Test
    fun incrementPersistsToPrefs() {
        val prefs = AppPrefs(InMemoryKeyValueStorage())
        val vm = HomeViewModel(prefs)
        vm.increment()
        vm.increment()
        assertEquals(2, vm.count.value)
        assertEquals(2, prefs.launchCount)
    }

    @Test
    fun viewModelRestoresCountFromPrefs() {
        val prefs = AppPrefs(InMemoryKeyValueStorage())
        prefs.launchCount = 7
        assertEquals(7, HomeViewModel(prefs).count.value)
    }
}
