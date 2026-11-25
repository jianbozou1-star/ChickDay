package com.example.oneclient

import android.content.Context

/** Android 平台上下文，由 MainActivity 在 onCreate 里注入。 */
object AndroidPlatformContext {
    lateinit var appContext: Context
}

actual fun getPlatformName(): String = "Android"
