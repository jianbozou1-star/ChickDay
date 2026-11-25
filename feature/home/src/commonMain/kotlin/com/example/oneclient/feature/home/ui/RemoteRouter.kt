package com.example.oneclient.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

typealias SystemBackHandler = @Composable (enabled: Boolean, onBack: () -> Unit) -> Unit

internal enum class RemoteScreen {
    HOME,
    PUBLISH,
    REVIEW,
    ORDERS,
}

internal sealed interface RemoteOverlay {
    enum class PublishPicker : RemoteOverlay { SERVICE, EXPERT, TIME }

    data class CancelOrder(val orderNo: String) : RemoteOverlay
}

internal class RemoteRouter {
    private var backStack by mutableStateOf(listOf(RemoteScreen.HOME))

    val screen: RemoteScreen
        get() = backStack.last()

    var overlay: RemoteOverlay? by mutableStateOf(null)
        private set

    val canGoBack: Boolean
        get() = overlay != null || backStack.size > 1

    fun navigate(screen: RemoteScreen) {
        if (screen == this.screen) return
        dismissOverlay()
        backStack = backStack + screen
    }

    fun showOverlay(overlay: RemoteOverlay) {
        this.overlay = overlay
    }

    fun dismissOverlay() {
        overlay = null
    }

    fun goBack() {
        if (overlay != null) {
            dismissOverlay()
        } else if (canGoBack) {
            backStack = backStack.dropLast(1)
        }
    }

    fun finishPublishing() {
        dismissOverlay()
        backStack = listOf(RemoteScreen.HOME, RemoteScreen.ORDERS)
    }
}
