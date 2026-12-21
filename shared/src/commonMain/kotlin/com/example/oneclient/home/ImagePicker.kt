package com.example.oneclient.home

import androidx.compose.runtime.Composable

data class ImageSelection(val name: String, val url: String = "")

@Composable
expect fun rememberImagePicker(onImageSelected: (ImageSelection) -> Unit): () -> Unit
