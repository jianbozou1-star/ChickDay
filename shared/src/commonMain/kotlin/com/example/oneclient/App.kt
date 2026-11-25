package com.example.oneclient

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.oneclient.core.ui.theme.OneClientTheme
import com.example.oneclient.feature.home.HomeViewModel
import com.example.oneclient.feature.home.ui.HomeScreen

/** 全应用入口：三端（Android / Desktop / Web）共用同一份 UI 与业务代码。 */
@Composable
fun App() {
    OneClientTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            HomeScreen(
                platformName = getPlatformName(),
                viewModel = viewModel { HomeViewModel(AppGraph.prefs) },
            )
        }
    }
}
