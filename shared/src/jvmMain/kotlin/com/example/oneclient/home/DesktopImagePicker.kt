package com.example.oneclient.home

import androidx.compose.runtime.Composable

@Composable
actual fun rememberImagePicker(onImageSelected: (ImageSelection) -> Unit): () -> Unit = {}
