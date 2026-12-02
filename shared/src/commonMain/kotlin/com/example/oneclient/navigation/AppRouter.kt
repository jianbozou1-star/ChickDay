package com.example.oneclient.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

typealias SystemBackHandler = @Composable (enabled: Boolean, onBack: () -> Unit) -> Unit

/** 每个栈项拥有独立的 ViewModel 生命周期，同一路由的不同参数不会串用状态。 */
class AppBackStackEntry internal constructor(val id: Int, val route: AppRoute) : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
}

/** 公共内存路由：跨平台复用；Android 配置变化时由宿主 ViewModelStore 保留。 */
class AppRouter : ViewModel() {
    private var nextEntryId = 0
    private var backStack by mutableStateOf(listOf(newEntry(AppRoute.Home)))

    val currentEntry: AppBackStackEntry
        get() = backStack.last()

    val canGoBack: Boolean
        get() = backStack.size > 1

    fun navigate(route: AppRoute) {
        if (currentEntry.route == route) return
        backStack = backStack + newEntry(route)
    }

    /** 返回被移除的栈项，供 UI 同步清理该页面的可保存状态。 */
    fun goBack(): AppBackStackEntry? {
        if (!canGoBack) return null
        val removed = currentEntry
        backStack = backStack.dropLast(1)
        removed.viewModelStore.clear()
        return removed
    }

    private fun newEntry(route: AppRoute) = AppBackStackEntry(nextEntryId++, route)

    override fun onCleared() {
        backStack.forEach { it.viewModelStore.clear() }
    }
}
