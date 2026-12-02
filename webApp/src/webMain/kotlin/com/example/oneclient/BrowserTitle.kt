package com.example.oneclient

/** 浏览器能力由 Web 入口注入，公共 UI 不直接依赖 DOM。 */
internal expect fun updateBrowserTitle(title: String)
