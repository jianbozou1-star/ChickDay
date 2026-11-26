package com.example.oneclient

import com.example.oneclient.core.data.AppPrefs
import com.example.oneclient.core.data.ExampleRepository
import com.example.oneclient.core.data.InMemoryOrderRepository
import com.example.oneclient.core.data.KeyValueStorage
import com.example.oneclient.core.data.OrderRepository

/**
 * 平台存储工厂（expect/actual）：唯一允许感知平台实现的地方，集中在 shared。
 * - Android：SharedPreferences
 * - Desktop(JVM)：~/.oneclient/prefs.properties
 * - Web(js/wasmJs)：内存实现（TODO: 接入 localStorage）
 */
expect fun createKeyValueStorage(): KeyValueStorage

/**
 * 全应用依赖图（手写注入，最轻量方案）。
 * App 入口首次访问时惰性初始化；业务代码只依赖 core:data 的接口。
 */
object AppGraph {
    val storage: KeyValueStorage by lazy { createKeyValueStorage() }
    val prefs: AppPrefs by lazy { AppPrefs(storage) }
    val orders: OrderRepository by lazy { InMemoryOrderRepository() }
    val examples: ExampleRepository by lazy { createExampleRepository() }
}
