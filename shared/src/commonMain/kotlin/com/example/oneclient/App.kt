package com.example.oneclient

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.oneclient.core.ui.theme.OneClientTheme
import com.example.oneclient.core.ui.theme.VirtualCHomeUiSpecProvider
import com.example.oneclient.feature.home.RemoteServiceViewModel
import com.example.oneclient.feature.home.ui.RemoteServiceApp
import com.example.oneclient.feature.home.ui.SystemBackHandler

/** 全应用入口：TopRemote 三端共用同一份首页、发布订单和订单列表 UI。 */
@Composable
fun App(systemBackHandler: SystemBackHandler = { _, _ -> }) {
    OneClientTheme {
        VirtualCHomeUiSpecProvider {
            RemoteServiceApp(
                viewModel = viewModel { RemoteServiceViewModel(AppGraph.orders) },
                systemBackHandler = systemBackHandler,
            )
        }
    }
}
