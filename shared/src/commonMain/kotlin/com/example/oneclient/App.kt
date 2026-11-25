package com.example.oneclient

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.oneclient.core.ui.theme.OneClientTheme
import com.example.oneclient.feature.home.RemoteServiceViewModel
import com.example.oneclient.feature.home.ui.RemoteServiceApp

/** 全应用入口：TopRemote 三端共用同一份首页、发布订单和订单列表 UI。 */
@Composable
fun App() {
    OneClientTheme {
        RemoteServiceApp(viewModel { RemoteServiceViewModel(AppGraph.orders) })
    }
}
