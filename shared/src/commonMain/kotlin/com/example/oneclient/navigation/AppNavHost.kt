package com.example.oneclient.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.oneclient.AppGraph
import com.example.oneclient.AppExitHandler
import com.example.oneclient.core.model.RemoteDiagnosticsDemo
import com.example.oneclient.feature.home.TestHomeViewModel
import com.example.oneclient.feature.home.ui.carUi.CarUiScreen
import com.example.oneclient.feature.home.ui.carUi.CarUiViewModel
import com.example.oneclient.feature.home.ui.test.TestHomeScreen
import com.example.oneclient.getPlatformName

/** App 层装配路由与页面；feature 只接收参数和事件，不依赖具体导航实现。 */
@Composable
fun AppNavHost(
    onBrowserTitleChanged: (String) -> Unit,
    systemBackHandler: SystemBackHandler,
    appExitHandler: AppExitHandler?,
) {
    val router = viewModel { AppRouter() }
    val stateHolder = rememberSaveableStateHolder()
    val entry = router.currentEntry
    val onBack: () -> Unit = {
        router.goBack()?.let { stateHolder.removeState(it.id) }
    }

    // 首页不拦截系统返回，Android 宿主继续执行默认行为。
    systemBackHandler(router.canGoBack, onBack)
    stateHolder.SaveableStateProvider(entry.id) {
        when (val route = entry.route) {
            AppRoute.Home -> TestHomeScreen(
                viewModel = viewModel(viewModelStoreOwner = entry) { TestHomeViewModel(AppGraph.prefs) },
                platformName = getPlatformName(),
                onBrowserTitleChanged = onBrowserTitleChanged,
                onExitApp = appExitHandler?.let { it::exitApp },
                onOpenDiagnostics = { count ->
                    router.navigate(AppRoute.RemoteDiagnostics(RemoteDiagnosticsDemo.args(count)))
                },
            )
            is AppRoute.RemoteDiagnostics -> CarUiScreen(
                viewModel = viewModel(viewModelStoreOwner = entry) { CarUiViewModel(route.args) },
                onBack = onBack,
                onBrowserTitleChanged = onBrowserTitleChanged,
            )
        }
    }
}
