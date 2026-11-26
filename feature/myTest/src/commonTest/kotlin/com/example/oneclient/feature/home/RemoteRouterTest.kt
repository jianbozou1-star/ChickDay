package com.example.oneclient.feature.home

import com.example.oneclient.feature.home.ui.RemoteOverlay
import com.example.oneclient.feature.home.ui.RemoteRouter
import com.example.oneclient.feature.home.ui.RemoteScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RemoteRouterTest {
    @Test
    fun backClosesPickerBeforeLeavingPublishPage() {
        val router = RemoteRouter()
        router.navigate(RemoteScreen.PUBLISH)
        router.showOverlay(RemoteOverlay.PublishPicker.SERVICE)

        router.goBack()

        assertNull(router.overlay)
        assertEquals(RemoteScreen.PUBLISH, router.screen)
        assertTrue(router.canGoBack)
        router.goBack()
        assertEquals(RemoteScreen.HOME, router.screen)
        assertFalse(router.canGoBack)
    }

    @Test
    fun backFromReviewReturnsToPublishPage() {
        val router = RemoteRouter()
        router.navigate(RemoteScreen.PUBLISH)
        router.navigate(RemoteScreen.REVIEW)

        router.goBack()

        assertEquals(RemoteScreen.PUBLISH, router.screen)
    }

    @Test
    fun backClosesCancellationBeforeLeavingOrderList() {
        val router = RemoteRouter()
        router.navigate(RemoteScreen.ORDERS)
        router.showOverlay(RemoteOverlay.CancelOrder("test-order"))

        router.goBack()

        assertNull(router.overlay)
        assertEquals(RemoteScreen.ORDERS, router.screen)
    }

    @Test
    fun backAfterPublishingSkipsSubmittedDraft() {
        val router = RemoteRouter()
        router.navigate(RemoteScreen.PUBLISH)
        router.navigate(RemoteScreen.REVIEW)

        router.finishPublishing()

        assertEquals(RemoteScreen.ORDERS, router.screen)
        router.goBack()
        assertEquals(RemoteScreen.HOME, router.screen)
        assertFalse(router.canGoBack)
    }
}
