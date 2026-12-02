package com.example.oneclient

import kotlinx.browser.document

internal actual fun updateBrowserTitle(title: String) {
    document.title = title
}
