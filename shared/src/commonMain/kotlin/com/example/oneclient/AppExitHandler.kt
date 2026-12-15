package com.example.oneclient

/** 宿主提供应用退出能力；未提供时，首页隐藏返回按钮。 */
fun interface AppExitHandler {
    fun exitApp()
}
