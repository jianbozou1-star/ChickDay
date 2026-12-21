package com.example.oneclient.home

import androidx.compose.runtime.Composable
import kotlinx.browser.document
import org.w3c.dom.HTMLInputElement
import org.w3c.files.File

private fun uploadImage(file: File, onDone: (String) -> Unit): Boolean = js(
    """(() => {
        if (typeof window.chickDayUploadImage !== 'function') {
            onDone('');
            return false;
        }
        Promise.resolve(window.chickDayUploadImage(file)).then(name => {
            onDone(name && typeof window.chickDayImageUrl === 'function' ? window.chickDayImageUrl(name) : '');
        }).catch(() => onDone(''));
        return true;
    })()""",
)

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
