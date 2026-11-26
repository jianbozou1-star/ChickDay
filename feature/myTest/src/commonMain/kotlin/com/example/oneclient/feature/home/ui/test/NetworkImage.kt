package com.example.oneclient.feature.home.ui.test

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** 兼容旧调用点的图片入口；新页面直接使用 Coil 3 的 AsyncImage。 */
@Composable
expect fun NetworkImage(url: String, modifier: Modifier)
