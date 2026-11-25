package com.example.oneclient

import com.example.oneclient.core.data.InMemoryKeyValueStorage
import com.example.oneclient.core.data.KeyValueStorage

// TODO: 骨架阶段先用内存实现；接入持久化时改用 localStorage（jsMain 可直接
//  window.localStorage，需引入 kotlin-browser 依赖），UI 与业务代码零改动。
actual fun createKeyValueStorage(): KeyValueStorage = InMemoryKeyValueStorage()
