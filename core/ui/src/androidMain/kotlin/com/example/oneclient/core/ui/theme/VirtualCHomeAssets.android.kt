package com.example.oneclient.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.example.oneclient.core.ui.R

@Composable
actual fun rememberVirtualCHomeAssetSet(size: VirtualCHomeSize): VirtualCHomeAssetSet =
    VirtualCHomeAssetSet(
        // Android 根据 drawable-sw600dp、drawable-sw800dp 等限定目录自动选择实际文件。
        homeBackground = painterResource(R.drawable.topremote_home_background),
        connectionDiagram = painterResource(R.drawable.topremote_connection_diagram),
        connectionReload = painterResource(R.drawable.topremote_connection_reload),
        orderEmpty = painterResource(R.drawable.topremote_order_empty),
        orderMore = painterResource(R.drawable.topremote_order_more),
    )
