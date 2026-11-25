package com.example.oneclient.feature.home.ui

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier

actual fun Modifier.platformSafeDrawingPadding(): Modifier = this.safeDrawingPadding()
