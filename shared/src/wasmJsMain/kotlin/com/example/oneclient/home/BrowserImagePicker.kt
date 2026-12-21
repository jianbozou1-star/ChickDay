package com.example.oneclient.home

import androidx.compose.runtime.Composable
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLInputElement

private fun uploadImage(file: dynamic, onDone: (String) -> Unit) {
    val uploader = window.asDynamic().chickDayUploadImage
    if (uploader == null) {
        onDone("")
        return
    }
    val urlBuilder = window.asDynamic().chickDayImageUrl
    val completed: (dynamic) -> Unit = { name ->
        val url = if (name != null && (name as String).isNotEmpty() && urlBuilder != null) {
            (urlBuilder(name) as String)
        } else {
            ""
        }
        onDone(url)
    }
    val promise = uploader(file)
    promise.asDynamic().then(completed, { _: dynamic -> onDone("") })
}

@Composable
actual fun rememberImagePicker(onImageSelected: (ImageSelection) -> Unit): () -> Unit {
    return {
        val input = document.createElement("input") as HTMLInputElement
        input.type = "file"
        input.accept = "image/*"
        input.onchange = {
            input.files?.item(0)?.let { file ->
                val name = file.name
                uploadImage(file) { url -> onImageSelected(ImageSelection(name, url)) }
            }
        }
        input.click()
    }
}
