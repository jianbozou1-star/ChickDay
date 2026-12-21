package com.example.oneclient.home

import androidx.compose.runtime.Composable
import kotlinx.browser.document

@Composable
actual fun rememberImagePicker(onImageSelected: (ImageSelection) -> Unit): () -> Unit {
    return {
        val input = document.createElement("input")
        input.setAttribute("type", "file")
        input.setAttribute("accept", "image/*")
        input.addEventListener("change", { event ->
            val file = event.target.asDynamic().files.item(0)
            if (file != null) onImageSelected(ImageSelection(file.name as String))
        })
        input.asDynamic().click()
    }
}
