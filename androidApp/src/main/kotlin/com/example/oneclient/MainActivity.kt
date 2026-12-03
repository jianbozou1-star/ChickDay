package com.example.oneclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 注入 Android 上下文，供 shared 模块创建平台存储（SharedPreferences）使用
        AndroidPlatformContext.appContext = applicationContext

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(
                appExitHandler = AppExitHandler { finishAndRemoveTask() },
                systemBackHandler = { enabled, onBack ->
                    BackHandler(enabled = enabled, onBack = onBack)
                },
            )
        }
    }
}
