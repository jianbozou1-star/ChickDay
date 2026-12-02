package com.example.oneclient.navigation

import com.example.oneclient.core.model.RemoteDiagnosticsArgs

/** 新增页面时扩展这里，调用方通过参数对象导航，不拼接字符串路由。 */
sealed interface AppRoute {
    data object Home : AppRoute

    data class RemoteDiagnostics(val args: RemoteDiagnosticsArgs) : AppRoute
}
