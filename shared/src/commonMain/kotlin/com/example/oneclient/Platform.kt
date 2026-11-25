package com.example.oneclient

/**
 * 平台标识（expect/actual 演示）：commonMain 声明，各平台源集补 actual。
 * 新增平台（如 iOS）时只需在 shared 加一份 actual，业务代码零改动。
 */
expect fun getPlatformName(): String
