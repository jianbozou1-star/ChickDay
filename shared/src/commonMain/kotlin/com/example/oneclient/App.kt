package com.example.oneclient

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec
import com.example.oneclient.core.ui.theme.OneClientTheme
import com.example.oneclient.core.ui.theme.VirtualCHomeUiSpecProvider
import com.example.oneclient.feature.home.ui.platformSafeDrawingPadding
import com.example.oneclient.feature.home.DemoViewModel
import com.example.oneclient.feature.home.createDemoHttpClient
import com.example.oneclient.navigation.AppNavHost
import com.example.oneclient.navigation.SystemBackHandler

/** 全应用入口：TopRemote 三端共用同一份首页、发布订单和订单列表 UI。 */
@Composable
fun App(
    onBrowserTitleChanged: (String) -> Unit = {},
    systemBackHandler: SystemBackHandler = { _, _ -> },
    appExitHandler: AppExitHandler? = null,
) {
    OneClientTheme {
        VirtualCHomeUiSpecProvider {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = LocalVirtualCHomeUiSpec.current.assets.homeBackground,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.FillBounds,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .platformSafeDrawingPadding(),
                ) {
                    AppNavHost(
                        onBrowserTitleChanged = onBrowserTitleChanged,
                        systemBackHandler = systemBackHandler,
                        appExitHandler = appExitHandler,
                    )
//                    TestHomeScreen(viewModel {
//                        DemoViewModel(AppGraph.examples, AppGraph.prefs, createDemoHttpClient())
//                    })
                }
            }
//            RemoteServiceApp(
//                viewModel = viewModel { RemoteServiceViewModel(AppGraph.orders) },
//                systemBackHandler = systemBackHandler,
//            )
        }
    }
}
