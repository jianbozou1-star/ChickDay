package com.example.oneclient.home

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

@Composable
actual fun rememberImagePicker(onImageSelected: (ImageSelection) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        onImageSelected(ImageSelection(uri.lastPathSegment.orEmpty()))
    }
    return { launcher.launch("image/*") }
}
